package com.strubium.openengie.core;

import com.strubium.openengie.Tags;
import com.strubium.openengie.core.multi.MultiblockDefinition;
import com.strubium.openengie.core.multi.MultiblockRegistry;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

/** All multiblock machine definitions. Adding a machine = one builder call here + a model + recipe JSONs. */
public class ModMultiblocks {

    public static MultiblockDefinition COKE_OVEN;
    public static MultiblockDefinition ALLOY_KILN;

    public static void init() {
        COKE_OVEN = MultiblockRegistry.register(
                MultiblockDefinition.builder(new ResourceLocation(Tags.MOD_ID, "coke_oven"), 3, 3, 3)
                        .matchBlock(ModBlocks.COKE_BRICK)
                        .master(1, 1, 1) // center
                        .slots(1, 1)
                        .fuel(true)
                        .fluidTank(16000)
                        .model(
                                new ResourceLocation(Tags.MOD_ID, "multiblock/coke_oven"),
                                new ResourceLocation(Tags.MOD_ID, "multiblock/coke_oven_on"),
                                0, 0, 0
                        )
                        .icon(() -> new ItemStack(ModBlocks.COKE_BRICK))
                        .build());

        ALLOY_KILN = MultiblockRegistry.register(
                MultiblockDefinition.builder(new ResourceLocation(Tags.MOD_ID, "alloy_kiln"), 2, 2, 2)
                        .matchBlock(ModBlocks.ALLOY_KILN_BRICK)
                        .master(1, 0, 0)            // front-right-bottom: structure extends +X/+Y/+Z from master in model space
                        .slots(2, 1)
                        .fuel(true)
                        .fluidTank(8000)
                        .model(
                                new ResourceLocation(Tags.MOD_ID, "multiblock/alloy_kiln"),
                                new ResourceLocation(Tags.MOD_ID, "multiblock/alloy_kiln_on"),
                                0, 0, 0
                        )
                        .icon(() -> new ItemStack(ModBlocks.ALLOY_KILN_BRICK))
                        .build());
    }
}
