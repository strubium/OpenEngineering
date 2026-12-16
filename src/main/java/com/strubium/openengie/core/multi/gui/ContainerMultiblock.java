package com.strubium.openengie.core.multi.gui;

import com.strubium.openengie.core.multi.TileMultiblockMaster;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IContainerListener;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;

public class ContainerMultiblock extends Container {
    private final TileMultiblockMaster tile;
    private final int machineSlots;
    private int lastProgress = -1, lastMax = -1, lastBurn = -1, lastMaxBurn = -1;

    public ContainerMultiblock(InventoryPlayer playerInv, TileMultiblockMaster tile) {
        this.tile = tile;
        IItemHandler inv = tile.getInventory();
        int in = tile.getInputCount(), out = tile.getOutputCount();

        for (int i = 0; i < in; i++) {
            addSlotToContainer(new SlotItemHandler(inv, i, MultiblockLayout.inputX(i), MultiblockLayout.inputY(i)));
        }
        for (int i = 0; i < out; i++) {
            addSlotToContainer(new SlotItemHandler(inv, in + i, MultiblockLayout.outputX(i), MultiblockLayout.outputY(i)) {
                @Override
                public boolean isItemValid(ItemStack stack) { return false; }
            });
        }
        if (tile.hasFuelSlot()) {
            addSlotToContainer(new SlotItemHandler(inv, tile.getFuelSlot(), MultiblockLayout.FUEL_X, MultiblockLayout.FUEL_Y) {
                @Override
                public boolean isItemValid(ItemStack stack) { return TileEntityFurnace.isItemFuel(stack); }
            });
        }
        machineSlots = inventorySlots.size();

        for (int r = 0; r < 3; r++)
            for (int c = 0; c < 9; c++)
                addSlotToContainer(new Slot(playerInv, c + r * 9 + 9, 8 + c * 18, 84 + r * 18));
        for (int c = 0; c < 9; c++)
            addSlotToContainer(new Slot(playerInv, c, 8 + c * 18, 142));
    }

    public TileMultiblockMaster getTile() { return tile; }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return !tile.isInvalid()
                && player.getDistanceSq(tile.getPos().getX() + 0.5, tile.getPos().getY() + 0.5, tile.getPos().getZ() + 0.5) <= 64.0;
    }

    @Override
    public void detectAndSendChanges() {
        super.detectAndSendChanges();
        for (IContainerListener l : listeners) {
            if (lastProgress != tile.getProgress()) l.sendWindowProperty(this, 0, tile.getProgress());
            if (lastMax != tile.getMaxProgress()) l.sendWindowProperty(this, 1, tile.getMaxProgress());
            if (lastBurn != tile.getBurnTime()) l.sendWindowProperty(this, 2, tile.getBurnTime());
            if (lastMaxBurn != tile.getMaxBurnTime()) l.sendWindowProperty(this, 3, tile.getMaxBurnTime());
        }
        lastProgress = tile.getProgress();
        lastMax = tile.getMaxProgress();
        lastBurn = tile.getBurnTime();
        lastMaxBurn = tile.getMaxBurnTime();
    }

    /** Note: the vanilla window property packet carries a short, so values must stay below 32768. */
    @Override
    @SideOnly(Side.CLIENT)
    public void updateProgressBar(int id, int data) {
        switch (id) {
            case 0: tile.setProgress(data); break;
            case 1: tile.setMaxProgress(data); break;
            case 2: tile.setBurnTime(data); break;
            case 3: tile.setMaxBurnTime(data); break;
            default: break;
        }
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        Slot slot = inventorySlots.get(index);
        if (slot == null || !slot.getHasStack()) return ItemStack.EMPTY;
        ItemStack stack = slot.getStack();
        ItemStack copy = stack.copy();

        if (index < machineSlots) {
            if (!mergeItemStack(stack, machineSlots, inventorySlots.size(), true)) return ItemStack.EMPTY;
        } else if (!mergeItemStack(stack, 0, machineSlots, false)) { // output slots reject items via isItemValid
            return ItemStack.EMPTY;
        }

        if (stack.isEmpty()) slot.putStack(ItemStack.EMPTY); else slot.onSlotChanged();
        if (stack.getCount() == copy.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, stack);
        return copy;
    }
}
