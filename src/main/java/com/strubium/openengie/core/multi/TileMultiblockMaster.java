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
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;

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
    private final ExternalHandler external = new ExternalHandler();
    private int inputCount, outputCount;
    private boolean hasFuel;

    private int progress, maxProgress, burnTime, maxBurnTime;
    @Nullable
    private MultiblockRecipe activeRecipe;
    private boolean wasActive;

    @Override
    protected void onDefinitionSet(MultiblockDefinition def) {
        inputCount = def.getInputSlots();
        outputCount = def.getOutputSlots();
        hasFuel = def.usesFuel();
        inventory = new ItemStackHandler(inputCount + outputCount + (hasFuel ? 1 : 0)) {
            @Override
            protected void onContentsChanged(int slot) {
                markDirty();
            }
        };
    }

    @Nullable
    @Override
    public TileMultiblockMaster getMaster() { return this; }

    /** True when the multiblock is actively burning fuel or processing a recipe. */
    public boolean isActive() {
        return hasFuel ? burnTime > 0 : (activeRecipe != null && progress > 0);
    }

    public ItemStackHandler getInventory() { return inventory; }
    public IItemHandler getExternalHandler() { return external; }
    public int getInputCount() { return inputCount; }
    public int getOutputCount() { return outputCount; }
    public boolean hasFuelSlot() { return hasFuel; }
    public int getFuelSlot() { return inputCount + outputCount; }

    public int getProgress() { return progress; }
    public int getMaxProgress() { return maxProgress; }
    public int getBurnTime() { return burnTime; }
    public int getMaxBurnTime() { return maxBurnTime; }
    // client-side display setters (synced through the container)
    public void setProgress(int v) { progress = v; }
    public void setMaxProgress(int v) { maxProgress = v; }
    public void setBurnTime(int v) { burnTime = v; }
    public void setMaxBurnTime(int v) { maxBurnTime = v; }

    // ------------------------------------------------------------------ ticking

    @Override
    public void update() {
        if (world == null || world.isRemote || getDefinition() == null) return;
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
            if (changed) markDirty();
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
            progress = Math.max(0, progress - 2); // cool down
            changed = true;
        }

        boolean active = isActive();
        if (active != wasActive) {
            wasActive = active;
            changed = true;
            IBlockState state = world.getBlockState(pos);
            world.notifyBlockUpdate(pos, state, state, 3);
        }

        if (changed) markDirty();
    }

    @Nullable
    private MultiblockRecipe findRecipe() {
        MultiblockDefinition def = getDefinition();
        if (def == null) return null;
        if (activeRecipe != null
                && activeRecipe.matchSlots(inventory, 0, inputCount) != null
                && canFitOutputs(activeRecipe)) {
            return activeRecipe;
        }
        for (MultiblockRecipe r : MultiblockRecipeRegistry.getRecipes(def.getRecipeType())) {
            if (r.matchSlots(inventory, 0, inputCount) != null && canFitOutputs(r)) return r;
        }
        return null;
    }

    private boolean canFitOutputs(MultiblockRecipe recipe) {
        ItemStackHandler tmp = new ItemStackHandler(outputCount);
        for (int i = 0; i < outputCount; i++) {
            tmp.setStackInSlot(i, inventory.getStackInSlot(inputCount + i).copy());
        }
        for (ItemStack out : recipe.getOutputs()) {
            ItemStack rest = out.copy();
            for (int i = 0; i < outputCount && !rest.isEmpty(); i++) rest = tmp.insertItem(i, rest, false);
            if (!rest.isEmpty()) return false;
        }
        return true;
    }

    private void craft(MultiblockRecipe recipe) {
        int[] slots = recipe.matchSlots(inventory, 0, inputCount);
        if (slots == null) return;
        for (int i = 0; i < slots.length; i++) {
            inventory.extractItem(slots[i], recipe.getInputs().get(i).count, false);
        }
        for (ItemStack out : recipe.getOutputs()) {
            ItemStack rest = out.copy();
            for (int i = 0; i < outputCount && !rest.isEmpty(); i++) {
                rest = inventory.insertItem(inputCount + i, rest, false);
            }
        }
    }

    private int consumeFuel() {
        int slot = getFuelSlot();
        ItemStack stack = inventory.getStackInSlot(slot);
        if (stack.isEmpty()) return 0;
        int time = TileEntityFurnace.getItemBurnTime(stack);
        if (time <= 0) return 0;
        ItemStack taken = inventory.extractItem(slot, 1, false);
        if (inventory.getStackInSlot(slot).isEmpty() && taken.getItem().hasContainerItem(taken)) {
            inventory.setStackInSlot(slot, taken.getItem().getContainerItem(taken));
        }
        return time;
    }

    /** Spills the inventory into the world (called when the structure is dissolved). */
    public void dropContents() {
        if (world == null || world.isRemote) return;
        for (int i = 0; i < inventory.getSlots(); i++) {
            ItemStack s = inventory.getStackInSlot(i);
            if (!s.isEmpty()) {
                InventoryHelper.spawnItemStack(world, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, s);
                inventory.setStackInSlot(i, ItemStack.EMPTY);
            }
        }
    }

    // ------------------------------------------------------------------ misc

    @Override
    public AxisAlignedBB getRenderBoundingBox() {
        MultiblockDefinition def = getDefinition();
        net.minecraft.util.math.BlockPos base = getBasePos();
        if (def == null || base == null) return super.getRenderBoundingBox();
        return def.getBounds(base, front);
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound c) {
        super.writeToNBT(c);
        c.setTag("Inventory", inventory.serializeNBT());
        c.setInteger("Progress", progress);
        c.setInteger("MaxProgress", maxProgress);
        c.setInteger("Burn", burnTime);
        c.setInteger("MaxBurn", maxBurnTime);
        return c;
    }

    @Override
    public void readFromNBT(NBTTagCompound c) {
        super.readFromNBT(c); // rebuilds the inventory through onDefinitionSet
        if (c.hasKey("Inventory")) inventory.deserializeNBT(c.getCompoundTag("Inventory"));
        progress = c.getInteger("Progress");
        maxProgress = c.getInteger("MaxProgress");
        burnTime = c.getInteger("Burn");
        maxBurnTime = c.getInteger("MaxBurn");
    }

    /** What hoppers and pipes see: insert into inputs/fuel only, extract from outputs only. */
    private final class ExternalHandler implements IItemHandler {
        @Override public int getSlots() { return inventory.getSlots(); }

        @Nonnull @Override
        public ItemStack getStackInSlot(int slot) { return inventory.getStackInSlot(slot); }

        @Nonnull @Override
        public ItemStack insertItem(int slot, @Nonnull ItemStack stack, boolean simulate) {
            boolean isOutput = slot >= inputCount && slot < inputCount + outputCount;
            if (isOutput) return stack;
            if (hasFuel && slot == getFuelSlot() && TileEntityFurnace.getItemBurnTime(stack) <= 0) return stack;
            return inventory.insertItem(slot, stack, simulate);
        }

        @Nonnull @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            boolean isOutput = slot >= inputCount && slot < inputCount + outputCount;
            return isOutput ? inventory.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
        }

        @Override public int getSlotLimit(int slot) { return inventory.getSlotLimit(slot); }
    }
}
