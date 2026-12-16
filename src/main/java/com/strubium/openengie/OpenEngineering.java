package com.strubium.openengie;

import com.strubium.openengie.assets.RuntimeAssets;
import com.strubium.openengie.core.*;
import com.strubium.openengie.core.generated.OreGenerator;
import com.strubium.openengie.core.multi.gui.MultiblockGuiHandler;
import com.strubium.openengie.core.multi.patch.PatchouliMultiblockCompat;
import com.strubium.openengie.core.multi.recipe.MultiblockRecipeRegistry;
import com.strubium.openengie.core.registry.Registry;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLConstructionEvent;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.registry.GameRegistry;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(modid = Tags.MOD_ID, name = Tags.MOD_NAME, version = Tags.VERSION)
@Mod.EventBusSubscriber
public class OpenEngineering {

    @Mod.Instance(Tags.MOD_ID)
    public static OpenEngineering instance;

    public static final Logger LOGGER = LogManager.getLogger(Tags.MOD_NAME);

    public static final CreativeTabs CREATIVE_TAB = new CreativeTabs("ie") {
        @Override
        @MethodsReturnNonnullByDefault
        public ItemStack createIcon() {
            return Registry.getItem("treated_wood").getDefaultInstance();
        }
    };

    @Mod.EventHandler
    public void construct(FMLConstructionEvent event){
        if (event.getSide().isClient()) {
            RuntimeAssets.checkAssets();
        }
    }

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        ModBlocks.init();
        ModTileEntities.init();
        ModItems.init();
        ModMultiblocks.init();
        NetworkRegistry.INSTANCE.registerGuiHandler(this, new MultiblockGuiHandler());

        if (event.getSide().isClient()) {
            ModTileEntitiesClient.clientInit();
            RuntimeAssets.registerGeneratedResourcePack();
        }

        Registry.registerTileEntities();

    }
    @Mod.EventHandler
    public void init(FMLInitializationEvent event){
        GameRegistry.registerWorldGenerator(new OreGenerator(), 0);


        GameRegistry.addSmelting(ModBlocks.ORE_ALUMINUM, new ItemStack(ModItems.INGOT_ALUMINUM), 0.4f);
        GameRegistry.addSmelting(ModBlocks.ORE_COPPER, new ItemStack(ModItems.INGOT_COPPER), 0.7f);
        GameRegistry.addSmelting(ModBlocks.ORE_LEAD, new ItemStack(ModItems.INGOT_LEAD), 1.9f);
        GameRegistry.addSmelting(ModBlocks.ORE_NICKEL, new ItemStack(ModItems.INGOT_NICKEL), 0.6f);
        GameRegistry.addSmelting(ModBlocks.ORE_SILVER, new ItemStack(ModItems.INGOT_SILVER), 0.8f);
        GameRegistry.addSmelting(ModBlocks.ORE_URANIUM, new ItemStack(ModItems.INGOT_URANIUM), 2.0f);

        GameRegistry.addSmelting(ModItems.COKE_KILN_BRICK_MIX, new ItemStack(ModItems.COKE_KILN_BRICK), 0.6f);


        Registry.registerOreDict();

        PatchouliMultiblockCompat.register();
        MultiblockRecipeRegistry.loadAll();

    }
}
