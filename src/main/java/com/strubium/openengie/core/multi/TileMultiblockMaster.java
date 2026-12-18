
package com.strubium.openengie.core.multi;

import com.strubium.openengie.core.multi.recipe.MultiblockRecipe;
import com.strubium.openengie.core.multi.recipe.MultiblockRecipeRegistry;
import net.minecraft.item.ItemStack;
import net.minecraft.block.state.IBlockState;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.inventory.InventoryHelper;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.fluids.FluidTank;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * The master block of a formed multiblock: owns the inventory, runs JSON recipes, is the GUI target
 * and the anchor for the custom renderer.
 *
 * Slot layout of {@link #getInventory()}: [inputs][outputs][fuel (optional)].
 */
public class TileMultiblockMaster extends TileMultiblockPart implements ITickable {

    private ItemStackHandler inventory = new ItemStackHandler(0);

    // Persistent slot for empty and filled fluid containers.
    private final ItemStackHandler fluidContainerInventory =
            new ItemStackHandler(1) {
                @Override
                protected void onContentsChanged(int slot) {
                    markDirty();
                }
            };

    private final ExternalHandler external = new ExternalHandler();

    private int inputCount, outputCount;
    private boolean hasFuel;

    private int progress, maxProgress, burnTime, maxBurnTime;

    @Nullable
    private MultiblockRecipe activeRecipe;

    @Nullable
    private FluidTank fluidTank;

    private boolean wasActive;

    private int clientFluidAmount = 0;
    private int clientFluidCapacity = 0;

    @Override
    protected void onDefinitionSet(MultiblockDefinition def) {
        this.inputCount = def.getInputSlots();
        this.outputCount = def.getOutputSlots();
        this.hasFuel = def.usesFuel();

        int totalSlots = inputCount + outputCount;

        if (hasFuel) {
            totalSlots++;
        }

        inventory = new ItemStackHandler(totalSlots) {
            @Override
            protected void onContentsChanged(int slot) {
                markDirty();
            }
        };

        fluidTank = def.hasFluidTank()
                ? new FluidTank(def.getFluidTankCapacity()) {
            @Override
            protected void onContentsChanged() {
                markDirty();
            }
        }
                : null;
    }

    @Nullable
    @Override
    public TileMultiblockMaster getMaster() {
        return this;
    }

    public boolean isActive() {
        return hasFuel
                ? burnTime > 0
                : activeRecipe != null && progress > 0;
    }

    public ItemStackHandler getInventory() {
        return inventory;
    }

    public ItemStackHandler getFluidContainerInventory() {
        return fluidContainerInventory;
    }

    public IItemHandler getExternalHandler() {
        return external;
    }

    public int getInputCount() {
        return inputCount;
    }

    public int getOutputCount() {
        return outputCount;
    }

    public boolean hasFuelSlot() {
        return hasFuel;
    }

    public int getFuelSlot() {
        return inputCount + outputCount;
    }

    public int getProgress() {
        return progress;
    }

    public int getMaxProgress() {
        return maxProgress;
    }

    public int getBurnTime() {
        return burnTime;
    }

    public int getMaxBurnTime() {
        return maxBurnTime;
    }

    public void setProgress(int v) {
        progress = v;
    }

    public void setMaxProgress(int v) {
        maxProgress = v;
    }

    public void setBurnTime(int v) {
        burnTime = v;
    }

    public void setMaxBurnTime(int v) {
        maxBurnTime = v;
    }

    public boolean hasFluidTank() {
        return fluidTank != null;
    }

    @Nullable
    public FluidTank getFluidTank() {
        return fluidTank;
    }

    @Nullable
    public IFluidHandler getFluidHandler() {
        return fluidTank;
    }

    public void setClientFluidAmount(int amount) {
        clientFluidAmount = amount;
    }

    public void setClientFluidCapacity(int capacity) {
        clientFluidCapacity = capacity;
    }

    public int getClientFluidAmount() {
        return clientFluidAmount;
    }

    public int getClientFluidCapacity() {
        return clientFluidCapacity;
    }

    // ------------------------------------------------------------------
    // Ticking
    // ------------------------------------------------------------------

    @Override
    public void update() {
        if (world == null || world.isRemote || getDefinition() == null) {
            return;
        }

        boolean changed = false;

        if (burnTime > 0) {
            burnTime--;
            changed = true;
        }

        MultiblockRecipe recipe = findRecipe();

        if (recipe == null) {
            activeRecipe = null;

            if (progress != 0 || maxProgress != 0) {
                progress = 0;
                maxProgress = 0;
                changed = true;
            }

            if (changed) {
                markDirty();
            }

            return;
        }

        if (recipe != activeRecipe) {
            activeRecipe = recipe;
            progress = 0;
            maxProgress = recipe.getTime();
            changed = true;
        }

        if (hasFuel && burnTime <= 0) {
            int fuel = consumeFuel();

            if (fuel > 0) {
                burnTime = fuel;
                maxBurnTime = fuel;
                changed = true;
            }
        }

        if (!hasFuel || burnTime > 0) {
            progress++;
            changed = true;

            if (progress >= maxProgress) {
                craft(recipe);
                progress = 0;
            }
        } else if (progress > 0) {
            progress = Math.max(0, progress - 2);
            changed = true;
        }

        boolean active = isActive();

        if (active != wasActive) {
            wasActive = active;
            changed = true;

            IBlockState state = world.getBlockState(pos);
            world.notifyBlockUpdate(pos, state, state, 3);
        }

        if (changed) {
            markDirty();
        }
    }

    @Nullable
    private MultiblockRecipe findRecipe() {
        MultiblockDefinition def = getDefinition();

        if (def == null) {
            return null;
        }

        if (activeRecipe != null
                && activeRecipe.matchSlots(inventory, 0, inputCount) != null
                && canFitOutputs(activeRecipe)) {
            return activeRecipe;
        }

        for (MultiblockRecipe recipe :
                MultiblockRecipeRegistry.getRecipes(def.getRecipeType())) {

            if (recipe.matchSlots(inventory, 0, inputCount) != null
                    && canFitOutputs(recipe)) {
                return recipe;
            }
        }

        return null;
    }

    private boolean canFitOutputs(MultiblockRecipe recipe) {
        ItemStackHandler tmp = new ItemStackHandler(outputCount);

        for (int i = 0; i < outputCount; i++) {
            tmp.setStackInSlot(
                    i,
                    inventory.getStackInSlot(inputCount + i).copy()
            );
        }

        for (ItemStack out : recipe.getOutputs()) {
            ItemStack rest = out.copy();

            for (int i = 0; i < outputCount && !rest.isEmpty(); i++) {
                rest = tmp.insertItem(i, rest, true);
            }

            if (!rest.isEmpty()) {
                return false;
            }
        }

        if (recipe.getFluidInputs().isEmpty()
                && recipe.getFluidOutputs().isEmpty()) {
            return true;
        }

        if (fluidTank == null) {
            return false;
        }

        FluidTank simulated = new FluidTank(fluidTank.getCapacity());

        FluidStack current = fluidTank.getFluid();

        if (current != null) {
            simulated.setFluid(current.copy());
        }

        // Simulate fluid input consumption.
        for (FluidStack input : recipe.getFluidInputs()) {
            FluidStack drained = simulated.drain(input.copy(), true);

            if (drained == null || drained.amount != input.amount) {
                return false;
            }

            // Actually modify the temporary tank after checking.
            simulated.drain(input.copy(), false);
        }

        // Check and apply outputs to the temporary tank.
        for (FluidStack output : recipe.getFluidOutputs()) {
            int filled = simulated.fill(output.copy(), true);

            if (filled != output.amount) {
                return false;
            }

            simulated.fill(output.copy(), false);
        }

        return true;
    }

    private void craft(MultiblockRecipe recipe) {
        int[] slots = recipe.matchSlots(inventory, 0, inputCount);

        if (slots == null || !canFitOutputs(recipe)) {
            return;
        }

        // Consume item inputs.
        for (int i = 0; i < slots.length; i++) {
            inventory.extractItem(
                    slots[i],
                    recipe.getInputs().get(i).count,
                    false
            );
        }

        // Consume fluid inputs.
        if (fluidTank != null) {
            for (FluidStack input : recipe.getFluidInputs()) {
                fluidTank.drain(input.copy(), true);
            }
        }

        // Produce item outputs.
        for (ItemStack out : recipe.getOutputs()) {
            ItemStack rest = out.copy();

            for (int i = 0; i < outputCount && !rest.isEmpty(); i++) {
                rest = inventory.insertItem(
                        inputCount + i,
                        rest,
                        false
                );
            }
        }

        // Produce fluid outputs.
        if (fluidTank != null) {
            for (FluidStack output : recipe.getFluidOutputs()) {
                fluidTank.fill(output.copy(), true);
            }
        }
    }

    private int consumeFuel() {
        int slot = getFuelSlot();

        if (slot < 0 || slot >= inventory.getSlots()) {
            return 0;
        }

        ItemStack stack = inventory.getStackInSlot(slot);

        if (stack.isEmpty()) {
            return 0;
        }

        int time = TileEntityFurnace.getItemBurnTime(stack);

        if (time <= 0) {
            return 0;
        }

        ItemStack taken = inventory.extractItem(slot, 1, false);

        if (inventory.getStackInSlot(slot).isEmpty()
                && taken.getItem().hasContainerItem(taken)) {
            inventory.setStackInSlot(
                    slot,
                    taken.getItem().getContainerItem(taken)
            );
        }

        return time;
    }

    // ------------------------------------------------------------------
    // Dropping contents
    // ------------------------------------------------------------------

    public void dropContents() {
        if (world == null || world.isRemote) {
            return;
        }

        for (int i = 0; i < inventory.getSlots(); i++) {
            ItemStack stack = inventory.getStackInSlot(i);

            if (!stack.isEmpty()) {
                InventoryHelper.spawnItemStack(
                        world,
                        pos.getX() + 0.5,
                        pos.getY() + 0.5,
                        pos.getZ() + 0.5,
                        stack
                );

                inventory.setStackInSlot(i, ItemStack.EMPTY);
            }
        }

        // Also drop any container left in the fluid-container slot.
        for (int i = 0; i < fluidContainerInventory.getSlots(); i++) {
            ItemStack stack = fluidContainerInventory.getStackInSlot(i);

            if (!stack.isEmpty()) {
                InventoryHelper.spawnItemStack(
                        world,
                        pos.getX() + 0.5,
                        pos.getY() + 0.5,
                        pos.getZ() + 0.5,
                        stack
                );

                fluidContainerInventory.setStackInSlot(i, ItemStack.EMPTY);
            }
        }
    }

    // ------------------------------------------------------------------
    // Miscellaneous and persistence
    // ------------------------------------------------------------------

    @Override
    public AxisAlignedBB getRenderBoundingBox() {
        MultiblockDefinition def = getDefinition();
        net.minecraft.util.math.BlockPos base = getBasePos();

        if (def == null || base == null) {
            return super.getRenderBoundingBox();
        }

        return def.getBounds(base, front);
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound c) {
        super.writeToNBT(c);

        c.setTag("Inventory", inventory.serializeNBT());
        c.setTag(
                "FluidContainerInventory",
                fluidContainerInventory.serializeNBT()
        );

        c.setInteger("Progress", progress);
        c.setInteger("MaxProgress", maxProgress);
        c.setInteger("Burn", burnTime);
        c.setInteger("MaxBurn", maxBurnTime);

        if (fluidTank != null) {
            c.setTag(
                    "FluidTank",
                    fluidTank.writeToNBT(new NBTTagCompound())
            );
        }

        return c;
    }

    @Override
    public void readFromNBT(NBTTagCompound c) {
        super.readFromNBT(c);

        if (c.hasKey("Inventory")) {
            // Load into a temporary handler so old NBT cannot shrink
            // the current inventory when the machine definition changes.
            ItemStackHandler loaded = new ItemStackHandler();
            loaded.deserializeNBT(c.getCompoundTag("Inventory"));

            int count = Math.min(loaded.getSlots(), inventory.getSlots());

            for (int i = 0; i < count; i++) {
                inventory.setStackInSlot(i, loaded.getStackInSlot(i));
            }
        }

        if (c.hasKey("FluidContainerInventory")) {
            fluidContainerInventory.deserializeNBT(
                    c.getCompoundTag("FluidContainerInventory")
            );
        }

        progress = c.getInteger("Progress");
        maxProgress = c.getInteger("MaxProgress");
        burnTime = c.getInteger("Burn");
        maxBurnTime = c.getInteger("MaxBurn");

        if (fluidTank != null && c.hasKey("FluidTank")) {
            fluidTank.readFromNBT(c.getCompoundTag("FluidTank"));
        }
    }

    // ------------------------------------------------------------------
    // External item capability
    // ------------------------------------------------------------------

    private final class ExternalHandler implements IItemHandler {

        @Override
        public int getSlots() {
            return inventory.getSlots();
        }

        @Nonnull
        @Override
        public ItemStack getStackInSlot(int slot) {
            return inventory.getStackInSlot(slot);
        }

        @Nonnull
        @Override
        public ItemStack insertItem(
                int slot,
                @Nonnull ItemStack stack,
                boolean simulate
        ) {
            if (slot < 0 || slot >= inventory.getSlots()) {
                return stack;
            }

            boolean isOutput =
                    slot >= inputCount && slot < inputCount + outputCount;

            if (isOutput) {
                return stack;
            }

            if (hasFuel
                    && slot == getFuelSlot()
                    && TileEntityFurnace.getItemBurnTime(stack) <= 0) {
                return stack;
            }

            return inventory.insertItem(slot, stack, simulate);
        }

        @Nonnull
        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (slot < 0 || slot >= inventory.getSlots()) {
                return ItemStack.EMPTY;
            }

            boolean isOutput =
                    slot >= inputCount && slot < inputCount + outputCount;

            return isOutput
                    ? inventory.extractItem(slot, amount, simulate)
                    : ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return inventory.getSlotLimit(slot);
        }
    }
}
