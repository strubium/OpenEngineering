package com.strubium.openengie.core;

import com.strubium.openengie.Tags;
import com.strubium.openengie.core.multi.MultiblockDefinition;
import com.strubium.openengie.core.multi.MultiblockRegistry;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

/** All multiblock machine definitions. Adding a machine = one builder call here + a model + recipe JSONs. */
public class ModMultiblocks {

    public static MultiblockDefinition ALLOY_KILN;

    public static void init() {
        ALLOY_KILN = MultiblockRegistry.register(
                MultiblockDefinition.builder(new ResourceLocation(Tags.MOD_ID, "alloy_kiln"), 2, 2, 2)
                        .matchBlock(ModBlocks.ALLOY_KILN_BRICK)
                        .master(1, 0, 0)            // front-right-bottom: structure extends +X/+Y/+Z from master in model space
                        .slots(2, 1)
                        .fuel(true)
                        .model(
                                new ResourceLocation(Tags.MOD_ID, "multiblock/alloy_kiln"),
                                new ResourceLocation(Tags.MOD_ID, "multiblock/alloy_kiln_on"),
                                0, 0, 0
                        )
                        .icon(() -> new ItemStack(ModBlocks.ALLOY_KILN_BRICK))
                        .build());
    }
}
