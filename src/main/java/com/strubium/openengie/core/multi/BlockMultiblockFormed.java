package com.strubium.openengie.core.multi;

import com.strubium.openengie.OpenEngineering;
import com.strubium.openengie.Tags;
import com.strubium.openengie.core.multi.gui.MultiblockGuiHandler;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.Random;

/**
 * The single block that fills every position of every formed multiblock. It is invisible; the master's
 * tile entity renderer draws the machine model. Which machine it is lives in the tile entity.
 */
public class BlockMultiblockFormed extends Block {

    public static final PropertyBool MASTER = PropertyBool.create("master");

    public BlockMultiblockFormed() {
        super(Material.IRON);
        setRegistryName(Tags.MOD_ID, "multiblock_formed");
        setTranslationKey(Tags.MOD_ID + ".multiblock_formed");
        setHardness(3.0F);
        setResistance(10.0F);
        setSoundType(SoundType.METAL);
        setDefaultState(blockState.getBaseState().withProperty(MASTER, false));
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, MASTER);
    }

    @Override
    public int getMetaFromState(IBlockState state) { return state.getValue(MASTER) ? 1 : 0; }

    @Override
    public IBlockState getStateFromMeta(int meta) { return getDefaultState().withProperty(MASTER, meta == 1); }

    @Override
    public boolean hasTileEntity(IBlockState state) { return true; }

    @Nullable
    @Override
    public TileEntity createTileEntity(World world, IBlockState state) {
        return state.getValue(MASTER) ? new TileMultiblockMaster() : new TileMultiblockPart();
    }

    // ------------------------------------------------------------------ rendering / shape

    @Override
    @SuppressWarnings("deprecation")
    public EnumBlockRenderType getRenderType(IBlockState state) { return EnumBlockRenderType.INVISIBLE; }

    @Override
    @SuppressWarnings("deprecation")
    public boolean isOpaqueCube(IBlockState state) { return false; }

    @Override
    @SuppressWarnings("deprecation")
    public boolean isFullCube(IBlockState state) { return false; }

    // ------------------------------------------------------------------ interaction

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand,
                                    EnumFacing facing, float hitX, float hitY, float hitZ) {
        TileEntity te = world.getTileEntity(pos);
        if (!(te instanceof TileMultiblockPart)) return false;

        if (player.isSneaking()) return false;

        TileMultiblockMaster master = ((TileMultiblockPart) te).getMaster();
        if (master == null) return false;
        if (!world.isRemote) {
            BlockPos m = master.getPos();
            player.openGui(OpenEngineering.instance, MultiblockGuiHandler.GUI_ID, world, m.getX(), m.getY(), m.getZ());
        }
        return true;
    }

    @Override
    public void onBlockHarvested(World world, BlockPos pos, IBlockState state, EntityPlayer player) {
        // Restore the neighbours now; the broken position drops its original block instead of "formed" junk.
        MultiblockHandler.unform(world, pos, pos, !player.capabilities.isCreativeMode);
    }

    @Override
    public void breakBlock(World world, BlockPos pos, IBlockState state) {
        // Fallback for explosions, pistons, commands...
        MultiblockHandler.unform(world, pos, pos, false);
        super.breakBlock(world, pos, state);
    }

    @Override
    public void getDrops(NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune) {
        // intentionally empty
    }

    @Override
    public Item getItemDropped(IBlockState state, Random rand, int fortune) { return Items.AIR; }

    @Override
    public ItemStack getPickBlock(IBlockState state, net.minecraft.util.math.RayTraceResult target, World world,
                                  BlockPos pos, EntityPlayer player) {
        TileEntity te = world.getTileEntity(pos);
        if (te instanceof TileMultiblockPart) {
            IBlockState orig = ((TileMultiblockPart) te).getOriginalState();
            return orig.getBlock().getPickBlock(orig, target, world, pos, player);
        }
        return ItemStack.EMPTY;
    }
}
