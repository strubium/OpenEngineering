package com.strubium.openengie.core.multi;

import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import net.minecraftforge.items.CapabilityItemHandler;

import javax.annotation.Nullable;

/**
 * Tile entity placed at every position of a formed multiblock. It remembers which structure it belongs to,
 * where the master is and which block it replaced, so the structure can be dissolved again.
 * Item capabilities are forwarded to the master so hoppers/pipes work on any part.
 */
public class TileMultiblockPart extends TileEntity {

    @Nullable
    private ResourceLocation definitionId;
    protected BlockPos masterPos = BlockPos.ORIGIN;
    protected EnumFacing front = EnumFacing.NORTH;
    protected BlockPos local = BlockPos.ORIGIN;
    protected IBlockState original = Blocks.AIR.getDefaultState();

    /** Set while the structure is being taken apart, prevents recursive unforming. */
    boolean dissolving;

    public void init(MultiblockDefinition def, BlockPos masterPos, EnumFacing front, BlockPos local, IBlockState original) {
        this.definitionId = def.getId();
        this.masterPos = masterPos;
        this.front = front;
        this.local = local;
        this.original = original;
        onDefinitionSet(def);
        markDirty();
    }

    /** Hook for subclasses that need to build state from the definition (e.g. inventory size). */
    protected void onDefinitionSet(MultiblockDefinition def) {}

    @Nullable
    public MultiblockDefinition getDefinition() { return MultiblockRegistry.get(definitionId); }

    public BlockPos getMasterPos() { return masterPos; }
    public EnumFacing getFront() { return front; }
    public BlockPos getLocal() { return local; }
    public IBlockState getOriginalState() { return original; }

    @Nullable
    public TileMultiblockMaster getMaster() {
        if (world == null) return null;
        TileEntity te = world.getTileEntity(masterPos);
        return te instanceof TileMultiblockMaster ? (TileMultiblockMaster) te : null;
    }

    /** World position of local (0,0,0) of this structure. */
    @Nullable
    public BlockPos getBasePos() {
        MultiblockDefinition def = getDefinition();
        if (def == null) return null;
        return def.baseFromLocal(pos, front, local.getX(), local.getY(), local.getZ());
    }

    // ------------------------------------------------------------------ capabilities

    @Override
    public boolean hasCapability(Capability<?> capability, @Nullable EnumFacing facing) {
        if (capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY) {
            return getMaster() != null;
        }

        if (capability == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY) {
            TileMultiblockMaster master = getMaster();
            return master != null && master.hasFluidTank();
        }

        return super.hasCapability(capability, facing);
    }

    @Nullable
    @Override
    public <T> T getCapability(Capability<T> capability, @Nullable EnumFacing facing) {
        if (capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY) {
            TileMultiblockMaster master = getMaster();

            if (master != null) {
                return CapabilityItemHandler.ITEM_HANDLER_CAPABILITY.cast(
                        master.getExternalHandler()
                );
            }
        }

        if (capability == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY) {
            TileMultiblockMaster master = getMaster();

            if (master != null && master.hasFluidTank()) {
                return CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY.cast(
                        master.getFluidHandler()
                );
            }
        }

        return super.getCapability(capability, facing);
    }

    // ------------------------------------------------------------------ persistence / sync

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound c) {
        super.writeToNBT(c);
        if (definitionId != null) c.setString("Def", definitionId.toString());
        c.setLong("Master", masterPos.toLong());
        c.setByte("Front", (byte) front.getHorizontalIndex());
        c.setLong("Local", local.toLong());
        c.setTag("Orig", NBTUtil.writeBlockState(new NBTTagCompound(), original));
        return c;
    }

    @Override
    public void readFromNBT(NBTTagCompound c) {
        super.readFromNBT(c);
        definitionId = c.hasKey("Def") ? new ResourceLocation(c.getString("Def")) : null;
        masterPos = BlockPos.fromLong(c.getLong("Master"));
        front = EnumFacing.byHorizontalIndex(c.getByte("Front"));
        local = BlockPos.fromLong(c.getLong("Local"));
        original = NBTUtil.readBlockState(c.getCompoundTag("Orig"));
        MultiblockDefinition def = getDefinition();
        if (def != null) onDefinitionSet(def);
    }

    @Override
    public NBTTagCompound getUpdateTag() {
        return writeToNBT(new NBTTagCompound());
    }

    @Nullable
    @Override
    public SPacketUpdateTileEntity getUpdatePacket() {
        return new SPacketUpdateTileEntity(pos, 0, getUpdateTag());
    }

    @Override
    public void onDataPacket(NetworkManager net, SPacketUpdateTileEntity pkt) {
        readFromNBT(pkt.getNbtCompound());
    }
}
