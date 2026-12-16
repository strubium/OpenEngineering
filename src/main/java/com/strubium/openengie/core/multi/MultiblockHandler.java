package com.strubium.openengie.core.multi;

import com.strubium.openengie.core.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/** Forms and dissolves structures. Server side only. */
public final class MultiblockHandler {
    private MultiblockHandler() {}

    /** Tries to form {@code def} around {@code clicked}. */
    public static boolean tryForm(World world, BlockPos clicked, MultiblockDefinition def, @Nullable EnumFacing frontHint) {
        MultiblockDefinition.Match match = def.findMatch(world, clicked, frontHint);
        if (match == null) return false;

        BlockPos masterPos = def.masterWorldPos(match.base, match.front);
        Block formed = ModBlocks.MULTIBLOCK_FORMED;

        for (int x = 0; x < def.getSizeX(); x++) {
            for (int y = 0; y < def.getSizeY(); y++) {
                for (int z = 0; z < def.getSizeZ(); z++) {
                    BlockPos p = def.toWorld(match.base, match.front, x, y, z);
                    IBlockState original = world.getBlockState(p);
                    boolean isMaster = p.equals(masterPos);
                    world.setBlockState(p, formed.getDefaultState().withProperty(BlockMultiblockFormed.MASTER, isMaster), 2);
                    TileEntity te = world.getTileEntity(p);
                    if (te instanceof TileMultiblockPart) {
                        ((TileMultiblockPart) te).init(def, masterPos, match.front, new BlockPos(x, y, z), original);
                    }
                }
            }
        }
        return true;
    }

    /** Tries every registered definition. Returns the one that formed, or null. */
    @Nullable
    public static MultiblockDefinition tryFormAny(World world, BlockPos clicked, @Nullable EnumFacing frontHint) {
        for (MultiblockDefinition def : MultiblockRegistry.all()) {
            if (tryForm(world, clicked, def, frontHint)) return def;
        }
        return null;
    }

    /** True if some definition would accept the block at all (used for the "incorrect placement" hint). */
    public static boolean isPotentialPart(IBlockState state) {
        for (MultiblockDefinition def : MultiblockRegistry.all()) if (def.couldBePart(state)) return true;
        return false;
    }

    /**
     * Dissolves the structure that {@code anyPos} belongs to: drops the master's inventory and puts the original
     * blocks back.
     *
     * @param skipPos     position that is being destroyed right now and must not be restored (may be null)
     * @param dropSkipped drop the original block of {@code skipPos} as an item
     */
    public static void unform(World world, BlockPos anyPos, @Nullable BlockPos skipPos, boolean dropSkipped) {
        if (world.isRemote) return;
        TileEntity te = world.getTileEntity(anyPos);
        if (!(te instanceof TileMultiblockPart)) return;
        TileMultiblockPart start = (TileMultiblockPart) te;
        if (start.dissolving) return;

        MultiblockDefinition def = start.getDefinition();
        BlockPos base = start.getBasePos();
        if (def == null || base == null) {
            if (!anyPos.equals(skipPos)) world.setBlockToAir(anyPos);
            return;
        }

        List<TileMultiblockPart> parts = new ArrayList<>();
        for (int x = 0; x < def.getSizeX(); x++) {
            for (int y = 0; y < def.getSizeY(); y++) {
                for (int z = 0; z < def.getSizeZ(); z++) {
                    TileEntity t = world.getTileEntity(def.toWorld(base, start.getFront(), x, y, z));
                    if (t instanceof TileMultiblockPart
                            && ((TileMultiblockPart) t).getMasterPos().equals(start.getMasterPos())) {
                        parts.add((TileMultiblockPart) t);
                    }
                }
            }
        }

        for (TileMultiblockPart p : parts) p.dissolving = true;

        TileEntity masterTe = world.getTileEntity(start.getMasterPos());
        if (masterTe instanceof TileMultiblockMaster) ((TileMultiblockMaster) masterTe).dropContents();

        for (TileMultiblockPart p : parts) {
            BlockPos pos = p.getPos();
            IBlockState original = p.getOriginalState();
            if (pos.equals(skipPos)) {
                if (dropSkipped) {
                    NonNullList<ItemStack> drops = NonNullList.create();
                    original.getBlock().getDrops(drops, world, pos, original, 0);
                    for (ItemStack s : drops) Block.spawnAsEntity(world, pos, s);
                }
            } else {
                world.setBlockState(pos, original, 3);
            }
        }
    }
}
