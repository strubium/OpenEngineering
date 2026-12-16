package com.strubium.openengie.core.items;

import com.strubium.openengie.OpenEngineering;
import com.strubium.openengie.Tags;
import com.strubium.openengie.core.multi.BlockMultiblockFormed;
import com.strubium.openengie.core.multi.MultiblockHandler;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

/**
 * The Engineer's Hammer. Forms multiblocks (use on a structure) and dissolves them (sneak + use on a formed one).
 * Uses onItemUseFirst, which runs on both sides, so client and server agree on the result and the
 * stack is damaged through the normal item path.
 */
public class ItemHammer extends Item {

    public ItemHammer(String name) {
        setCreativeTab(OpenEngineering.CREATIVE_TAB);
        setRegistryName(Tags.MOD_ID, name);
        setTranslationKey(Tags.MOD_ID + "." + name);
    }

    @Override
    public EnumActionResult onItemUseFirst(EntityPlayer player, World world, BlockPos pos, EnumFacing side,
                                           float hitX, float hitY, float hitZ, EnumHand hand) {
        IBlockState state = world.getBlockState(pos);

        if (state.getBlock() instanceof BlockMultiblockFormed) {
            if (!player.isSneaking()) return EnumActionResult.PASS; // let the block open its GUI
            if (!world.isRemote) {
                MultiblockHandler.unform(world, pos, null, false);
                damage(player, hand);
            }
            return EnumActionResult.SUCCESS;
        }

        if (!MultiblockHandler.isPotentialPart(state)) return EnumActionResult.PASS;
        if (world.isRemote) return EnumActionResult.SUCCESS;

        if (MultiblockHandler.tryFormAny(world, pos, player.getHorizontalFacing().getOpposite()) != null) {
            damage(player, hand);
            player.sendStatusMessage(new TextComponentTranslation("message.openengie.multiblock.formed"), true);
        } else {
            player.sendStatusMessage(new TextComponentTranslation("message.openengie.multiblock.incorrect"), true);
        }
        return EnumActionResult.SUCCESS;
    }

    private static void damage(EntityPlayer player, EnumHand hand) {
        player.getHeldItem(hand).damageItem(1, player);
    }

    /** Sneaking must not skip the item's use, otherwise Shift+hammer could never dissolve a structure. */
    @Override
    public boolean doesSneakBypassUse(ItemStack stack, IBlockAccess world, BlockPos pos, EntityPlayer player) {
        return true;
    }
}
