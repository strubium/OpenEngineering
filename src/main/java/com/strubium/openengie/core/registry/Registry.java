package com.strubium.openengie.core.registry;

import com.strubium.openengie.OpenEngineering;
import com.strubium.openengie.core.ModBlocks;
import com.strubium.openengie.core.blocks.treated.BlockTreatedWood;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.oredict.OreDictionary;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber
public class Registry {

    /** Holds all the to-be registered blocks */
    private static final List<Block> BLOCKS = new ArrayList<>();
    /** Holds all the to-be registered items */
    private static final List<Item> ITEMS = new ArrayList<>();
    /** Holds all the to-be registered tile entities */
    private static final List<TileEntry> TILE_ENTITIES = new ArrayList<>();
    /** Holds all the to-be applied oredict keys */
    private static final List<OreEntry> ORES = new ArrayList<>();

    /**
     * Add an already-constructed block to the registry list.
     * Call this during preInit or static initialization.
     */
    public static void addBlock(Block block) {
        BLOCKS.add(block);
    }

    /**
     * Add an already-constructed block to the registry list.
     * Call this during preInit or static initialization.
     */
    public static void addItem(Item item) {
        ITEMS.add(item);
    }

    /**
     * Add an already-constructed block to the registry list.
     * Call this during preInit or static initialization.
     */
    public static void addTileEntity(Class<? extends TileEntity> clazz, String id) {
        TILE_ENTITIES.add(new TileEntry(clazz, id));
    }
    /** Helper to get block by registry name */
    public static Block getBlock(String name) {
        return BLOCKS.stream()
                .filter(b -> b.getRegistryName().getPath().equals(name))
                .findFirst()
                .orElse(null);
    }

    /** Helper to get item from block name */
    public static Item getItem(String name) {
        Block block = getBlock(name);
        return block != null ? Item.getItemFromBlock(block) : null;
    }

    public static void addOre(String name, ResourceLocation regName) {
        ORES.add(new OreEntry(name, regName));
    }

    public static void registerOreDict() {
        for (OreEntry entry : ORES) {
            Item item = ForgeRegistries.ITEMS.getValue(entry.regName);
            OreDictionary.registerOre(entry.name, item);
        }
    }

    public static void registerTileEntities() {
        for (TileEntry entry : TILE_ENTITIES) {
            GameRegistry.registerTileEntity(entry.clazz, new ResourceLocation(com.strubium.openengie.Tags.MOD_ID, entry.id));
        }
    }

    @Mod.EventBusSubscriber
    public static class BlockRegistration {

        @SubscribeEvent
        public static void registerBlocks(RegistryEvent.Register<Block> event) {
            for (Block block : BLOCKS) {
                event.getRegistry().register(block);
                if(block instanceof BlockTreatedWood){
                    Blocks.FIRE.setFireInfo(ModBlocks.TREATED_WOOD_PLANK, 0, 0); // No chance to catch or spread fire
                }
            }
        }

        @SubscribeEvent
        public static void registerItems(RegistryEvent.Register<Item> event) {
            OpenEngineering.LOGGER.info("Starting to register with {} Blocks and {} Items", BLOCKS.size(), ITEMS.size());

            for (Block block : BLOCKS) {
                ItemBlock itemBlock = new ItemBlock(block);
                itemBlock.setRegistryName(block.getRegistryName());
                event.getRegistry().register(itemBlock);
            }
            for (Item item : ITEMS){
                event.getRegistry().register(item);
            }
        }

        @SideOnly(Side.CLIENT)
        @SubscribeEvent
        public static void registerModels(ModelRegistryEvent event) {
            for (Block block : BLOCKS) {
                ModelLoader.setCustomModelResourceLocation(
                        Item.getItemFromBlock(block),
                        0,
                        new net.minecraft.client.renderer.block.model.ModelResourceLocation(block.getRegistryName(), "inventory")
                );
            }
            for (Item item : ITEMS) {
                ModelLoader.setCustomModelResourceLocation(
                        item,
                        0,
                        new net.minecraft.client.renderer.block.model.ModelResourceLocation(item.getRegistryName(), "inventory")
                );
            }
        }

    }
}
