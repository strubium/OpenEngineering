package com.strubium.openengie.core.multi.gui;

import com.strubium.openengie.core.multi.TileMultiblockMaster;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.IGuiHandler;

import javax.annotation.Nullable;

/** Opens the generic machine GUI for the master tile at (x, y, z). */
public class MultiblockGuiHandler implements IGuiHandler {
    public static final int GUI_ID = 0;

    @Nullable
    @Override
    public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        TileEntity te = world.getTileEntity(new BlockPos(x, y, z));
        if (id == GUI_ID && te instanceof TileMultiblockMaster) {
            return new ContainerMultiblock(player.inventory, (TileMultiblockMaster) te);
        }
        return null;
    }

    @Nullable
    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        TileEntity te = world.getTileEntity(new BlockPos(x, y, z));
        if (id == GUI_ID && te instanceof TileMultiblockMaster) {
            return new GuiMultiblock(new ContainerMultiblock(player.inventory, (TileMultiblockMaster) te));
        }
        return null;
    }
}
