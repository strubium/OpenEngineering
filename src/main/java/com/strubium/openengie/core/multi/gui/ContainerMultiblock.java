
package com.strubium.openengie.core.multi.gui;

import com.strubium.openengie.core.multi.TileMultiblockMaster;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IContainerListener;
import net.minecraft.inventory.Slot;
import net.minecraft.inventory.ClickType;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.FluidActionResult;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;

public class ContainerMultiblock extends Container {

    private final TileMultiblockMaster tile;
    private final int machineSlots;
    private final int fluidContainerSlot;

    private int lastProgress = -1;
    private int lastMax = -1;
    private int lastBurn = -1;
    private int lastMaxBurn = -1;
    private int lastFluidAmount = -1;
    private int lastFluidCapacity = -1;

    public ContainerMultiblock(
            InventoryPlayer playerInv,
            TileMultiblockMaster tile
    ) {
        this.tile = tile;

        IItemHandler inv = tile.getInventory();

        int in = tile.getInputCount();
        int out = tile.getOutputCount();

        // Input slots.
        for (int i = 0; i < in; i++) {
            addSlotToContainer(new SlotItemHandler(
                    inv,
                    i,
                    MultiblockLayout.inputX(i),
                    MultiblockLayout.inputY(i)
            ));
        }

        // Output slots.
        for (int i = 0; i < out; i++) {
            addSlotToContainer(new SlotItemHandler(
                    inv,
                    in + i,
                    MultiblockLayout.outputX(i),
                    MultiblockLayout.outputY(i)
            ) {
                @Override
                public boolean isItemValid(ItemStack stack) {
                    return false;
                }
            });
        }

        // Fuel slot.
        if (tile.hasFuelSlot()) {
            int fuelSlot = tile.getFuelSlot();

            if (fuelSlot >= 0 && fuelSlot < inv.getSlots()) {
                addSlotToContainer(new SlotItemHandler(
                        inv,
                        fuelSlot,
                        MultiblockLayout.FUEL_X,
                        MultiblockLayout.FUEL_Y
                ) {
                    @Override
                    public boolean isItemValid(ItemStack stack) {
                        return TileEntityFurnace.isItemFuel(stack);
                    }
                });
            }
        }

        // Persistent fluid-container slot.
        fluidContainerSlot = inventorySlots.size();

        addSlotToContainer(new SlotItemHandler(
                tile.getFluidContainerInventory(),
                0,
                MultiblockLayout.FLUID_CONTAINER_X,
                MultiblockLayout.FLUID_CONTAINER_Y
        ) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return FluidUtil.getFluidHandler(stack) != null;
            }

            @Override
            public int getSlotStackLimit() {
                return 1;
            }
        });

        machineSlots = inventorySlots.size();

        // Player inventory.
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 9; c++) {
                addSlotToContainer(new Slot(
                        playerInv,
                        c + r * 9 + 9,
                        8 + c * 18,
                        84 + r * 18
                ));
            }
        }

        // Hotbar.
        for (int c = 0; c < 9; c++) {
            addSlotToContainer(new Slot(
                    playerInv,
                    c,
                    8 + c * 18,
                    142
            ));
        }
    }

    public TileMultiblockMaster getTile() {
        return tile;
    }

    public int getFluidContainerSlot() {
        return fluidContainerSlot;
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return !tile.isInvalid()
                && player.getDistanceSq(
                tile.getPos().getX() + 0.5,
                tile.getPos().getY() + 0.5,
                tile.getPos().getZ() + 0.5
        ) <= 64.0;
    }

    private int getFluidAmount() {
        if (!tile.hasFluidTank()) {
            return 0;
        }

        FluidStack fluid = tile.getFluidTank().getFluid();

        return fluid == null ? 0 : fluid.amount;
    }

    private int getFluidCapacity() {
        return tile.hasFluidTank()
                ? tile.getFluidTank().getCapacity()
                : 0;
    }

    /**
     * Attempts to fill the container in the machine's container slot.
     * This method must only execute on the logical server.
     */
    private void processFluidContainer(EntityPlayer player) {
        if (player.world.isRemote || !tile.hasFluidTank()) {
            return;
        }

        ItemStack container =
                tile.getFluidContainerInventory().getStackInSlot(0);

        if (container.isEmpty()) {
            return;
        }

        FluidStack tankFluid = tile.getFluidTank().getFluid();

        if (tankFluid == null || tankFluid.amount <= 0) {
            return;
        }

        FluidActionResult result = FluidUtil.tryFillContainer(
                container,
                tile.getFluidTank(),
                Integer.MAX_VALUE,
                player,
                true
        );

        if (result.isSuccess()) {
            tile.getFluidContainerInventory().setStackInSlot(
                    0,
                    result.getResult()
            );

            tile.markDirty();
        }
    }

    @Override
    public ItemStack slotClick(
            int slotId,
            int dragType,
            ClickType clickType,
            EntityPlayer player
    ) {
        ItemStack result = super.slotClick(
                slotId,
                dragType,
                clickType,
                player
        );

        if (slotId == fluidContainerSlot) {
            processFluidContainer(player);
        }

        return result;
    }

    @Override
    public void detectAndSendChanges() {
        super.detectAndSendChanges();

        int fluidAmount = getFluidAmount();
        int fluidCapacity = getFluidCapacity();

        for (IContainerListener listener : listeners) {
            if (lastProgress != tile.getProgress()) {
                listener.sendWindowProperty(this, 0, tile.getProgress());
            }

            if (lastMax != tile.getMaxProgress()) {
                listener.sendWindowProperty(this, 1, tile.getMaxProgress());
            }

            if (lastBurn != tile.getBurnTime()) {
                listener.sendWindowProperty(this, 2, tile.getBurnTime());
            }

            if (lastMaxBurn != tile.getMaxBurnTime()) {
                listener.sendWindowProperty(this, 3, tile.getMaxBurnTime());
            }

            if (lastFluidAmount != fluidAmount) {
                listener.sendWindowProperty(this, 4, fluidAmount);
            }

            if (lastFluidCapacity != fluidCapacity) {
                listener.sendWindowProperty(this, 5, fluidCapacity);
            }
        }

        lastProgress = tile.getProgress();
        lastMax = tile.getMaxProgress();
        lastBurn = tile.getBurnTime();
        lastMaxBurn = tile.getMaxBurnTime();
        lastFluidAmount = fluidAmount;
        lastFluidCapacity = fluidCapacity;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void updateProgressBar(int id, int data) {
        switch (id) {
            case 0:
                tile.setProgress(data);
                break;
            case 1:
                tile.setMaxProgress(data);
                break;
            case 2:
                tile.setBurnTime(data);
                break;
            case 3:
                tile.setMaxBurnTime(data);
                break;
            case 4:
                tile.setClientFluidAmount(data);
                break;
            case 5:
                tile.setClientFluidCapacity(data);
                break;
            default:
                break;
        }
    }

    @Override
    public ItemStack transferStackInSlot(
            EntityPlayer player,
            int index
    ) {
        if (index < 0 || index >= inventorySlots.size()) {
            return ItemStack.EMPTY;
        }

        Slot slot = inventorySlots.get(index);

        if (slot == null || !slot.getHasStack()) {
            return ItemStack.EMPTY;
        }

        ItemStack stack = slot.getStack();
        ItemStack original = stack.copy();

        if (index < machineSlots) {
            // Machine -> player inventory.
            if (!mergeItemStack(
                    stack,
                    machineSlots,
                    inventorySlots.size(),
                    true
            )) {
                return ItemStack.EMPTY;
            }
        } else {
            boolean merged = false;

            // Try the fluid-container slot first.
            if (FluidUtil.getFluidHandler(stack) != null) {
                merged = mergeItemStack(
                        stack,
                        fluidContainerSlot,
                        fluidContainerSlot + 1,
                        false
                );

                if (merged) {
                    processFluidContainer(player);
                }
            }

            // Try fuel slot.
            if (!merged
                    && tile.hasFuelSlot()
                    && TileEntityFurnace.isItemFuel(stack)) {

                int fuelSlot = tile.getFuelSlot();

                if (fuelSlot >= 0 && fuelSlot < machineSlots) {
                    merged = mergeItemStack(
                            stack,
                            fuelSlot,
                            fuelSlot + 1,
                            false
                    );
                }
            }

            // Otherwise try input slots.
            if (!merged) {
                merged = mergeItemStack(
                        stack,
                        0,
                        tile.getInputCount(),
                        false
                );
            }

            if (!merged) {
                return ItemStack.EMPTY;
            }
        }

        if (stack.isEmpty()) {
            slot.putStack(ItemStack.EMPTY);
        } else {
            slot.onSlotChanged();
        }

        if (stack.getCount() == original.getCount()) {
            return ItemStack.EMPTY;
        }

        slot.onTake(player, stack);

        return original;
    }
}
