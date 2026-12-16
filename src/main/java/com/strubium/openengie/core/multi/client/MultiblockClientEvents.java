package com.strubium.openengie.core.multi.client;

import com.strubium.openengie.Tags;
import com.strubium.openengie.core.ModBlocks;
import com.strubium.openengie.core.multi.MultiblockDefinition;
import com.strubium.openengie.core.multi.MultiblockRegistry;
import net.minecraft.client.renderer.block.model.ModelBakery;
import net.minecraft.item.Item;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

/**
 * Makes sure the machine models are loaded and baked even though no block/item uses them directly.
 * A model "openengie:multiblock/foo" is read from assets/openengie/models/item/multiblock/foo.json.
 */
@Mod.EventBusSubscriber(value = Side.CLIENT, modid = Tags.MOD_ID)
public class MultiblockClientEvents {

    @SubscribeEvent
    public static void registerModels(ModelRegistryEvent event) {
        Item carrier = Item.getItemFromBlock(ModBlocks.MULTIBLOCK_FORMED);
        for (MultiblockDefinition def : MultiblockRegistry.all()) {
            for (MultiblockDefinition.ModelPart part : def.getModelParts()) {
                ModelBakery.registerItemVariants(carrier, part.model);
                if (part.activeModel != null) {
                    ModelBakery.registerItemVariants(carrier, part.activeModel);
                }
            }
        }
    }
}
