package com.strubium.openengie.core;

import com.strubium.openengie.Tags;
import com.strubium.openengie.OpenEngineering;
import com.strubium.openengie.core.blocks.TransparentBlock;
import com.strubium.openengie.core.blocks.chute.BlockChute;
import com.strubium.openengie.core.blocks.alloy.BlockAlloyBrick;
import com.strubium.openengie.core.blocks.chute.BlockLadderChute;
import com.strubium.openengie.core.blocks.concrete.BlockConcreteLayer;
import com.strubium.openengie.core.blocks.ladder.BlockMetalLadder;
import com.strubium.openengie.core.multi.BlockMultiblockFormed;
import com.strubium.openengie.core.registry.Registry;
import net.minecraft.block.*;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;

public class ModBlocks {

    public static final Block TREATED_WOOD_PLANK = createBlockOre(Material.WOOD, "treated_wood", "plankTreatedWood");
   // public static final Block TREATED_WOOD_PLANK_SLAB = createSlab(TREATED_WOOD_PLANK);
    public static final Block TREATED_WOOD_PLANK_STAIRS = createStairs(TREATED_WOOD_PLANK);
    public static final Block TREATED_WOOD_FENCE = createFence(TREATED_WOOD_PLANK);

    public static final Block TREATED_WOOD_PLANK_VERTICAL = createBlockOre(Material.WOOD, "treated_wood_vertical", "plankTreatedWood");
    // public static final Block TREATED_WOOD_PLANK_SLAB = createSlab(TREATED_WOOD_PLANK_VERTICAL);
    public static final Block TREATED_WOOD_PLANK_VERTICAL_STAIRS = createStairs(TREATED_WOOD_PLANK_VERTICAL);

    public static final Block TREATED_WOOD_PLANK_PACKAGED = createBlockOre(Material.WOOD, "treated_wood_packaged", "plankTreatedWood");
    // public static final Block TREATED_WOOD_PLANK_SLAB = createSlab(TREATED_WOOD_PLANK_PACKAGED);
    public static final Block TREATED_WOOD_PLANK_PACKAGED_STAIRS = createStairs(TREATED_WOOD_PLANK_PACKAGED);


    public static final Block ORE_ALUMINUM = createBlock(Material.ROCK, "ore_aluminum");
    public static final Block ORE_COPPER = createBlock(Material.ROCK, "ore_copper");
    public static final Block ORE_LEAD = createBlock(Material.ROCK, "ore_lead");
    public static final Block ORE_NICKEL = createBlock(Material.ROCK, "ore_nickel");
    public static final Block ORE_SILVER = createBlock(Material.ROCK, "ore_silver");
    public static final Block ORE_URANIUM = createBlock(Material.ROCK, "ore_uranium");

    public static final Block SHEETMETAL_ALUMINUM = createBlockOre(Material.ANVIL, "sheetmetal_aluminum", "blockSheetmetalAluminum");
    public static final Block SHEETMETAL_STEEL = createBlockOre(Material.ANVIL, "sheetmetal_steel", "blockSheetmetalSteel");
    public static final Block SHEETMETAL_COPPER = createBlockOre(Material.ANVIL, "sheetmetal_copper", "blockSheetmetalCopper");
    public static final Block SHEETMETAL_IRON = createBlockOre(Material.ANVIL, "sheetmetal_iron", "blockSheetmetalIron");
    public static final Block SHEETMETAL_GOLD = createBlockOre(Material.ANVIL, "sheetmetal_gold", "blockSheetmetalGold");
    public static final Block SHEETMETAL_SILVER = createBlockOre(Material.ANVIL, "sheetmetal_silver", "blockSheetmetalSilver");
    public static final Block SHEETMETAL_NICKEL = createBlockOre(Material.ROCK, "sheetmetal_nickel", "blockSheetmetalNickel");
    public static final Block SHEETMETAL_LEAD = createBlockOre(Material.ANVIL, "sheetmetal_lead", "blockSheetmetalLead");
    public static final Block SHEETMETAL_URANIUM = createBlockOre(Material.ANVIL, "sheetmetal_uranium", "blockSheetmetalUranium");
    public static final Block SHEETMETAL_CONSTANTAN = createBlockOre(Material.ANVIL, "sheetmetal_constantan", "blockSheetmetalConstantan");
    public static final Block SHEETMETAL_ELECTRUM = createBlockOre(Material.ANVIL, "sheetmetal_electrum", "blockSheetmetalElectrum");

    public static final Block COIL_COPPER = createBlock(Material.ANVIL, "coil_lv");
    public static final Block COIL_ELECTRUM = createBlock(Material.ANVIL, "coil_mv");
    public static final Block COIL_HV = createBlock(Material.ANVIL, "coil_hv");

    public static final Block HEAVY_ENG = createBlock(Material.ANVIL, "heavy_engineering");
    public static final Block LIGHT_ENG = createBlock(Material.ANVIL, "light_engineering");
    public static final Block REDSTONE_ENG = createBlock(Material.ANVIL, "redstone_engineering");

    public static final Block GENERATOR = createBlock(Material.ANVIL, "generator");
    public static final Block RADIATOR = createBlock(Material.ANVIL, "radiator");

    public static final BlockAlloyBrick ALLOY_KILN_BRICK = new BlockAlloyBrick();
   // public static final Block ALLOY_KILN_BRICK_SLAB = createStairs(new BlockAlloyBrick());
    //public static final BlockAlloyKilnFormed ALLOY_KILN_FORMED = new BlockAlloyKilnFormed();

    public static final Block BLASTBRICK = createBlock(Material.ROCK, "blastbrick");
 //   public static final Block BLASTBRICK_SLAB = createSlab(BLASTBRICK);
    public static final Block BLASTBRICK_REINFORCED = createTransparentBlock(Material.ROCK, "leaded_blastbrick");
 //   public static final Block BLASTBRICK_REINFORCED_SLAB = createSlab(BLASTBRICK_REINFORCED);
    public static final Block COKE_BRICK = createBlock(Material.ROCK, "coke_brick");
   // public static final Block COKE_BRICK_SLAB = createSlab(COKE_BRICK);

    public static final Block INSULATED_GLASS = createTransparentBlock(Material.ROCK, "insulated_glass", BlockRenderLayer.TRANSLUCENT);

    public static final Block HEMP_CRETE = createBlock(Material.ROCK, "hemp_crete");
  //  public static final Block HEMP_CRETE_SLAB = createSlab(HEMP_CRETE);
    public static final Block HEMP_CRETE_STAIRS = createStairs(HEMP_CRETE);
    public static final Block CONCRETE = createBlock(Material.ROCK, "concrete");
   // public static final Block CONCRETE_SLAB = createSlab(CONCRETE);
    public static final Block CONCRETE_STAIRS = createStairs(CONCRETE);
    public static final Block CONCRETE_LAYER = new BlockConcreteLayer(Material.ROCK, "concrete_layer");
    public static final Block CONCRETE_TILE = createBlock(Material.ROCK, "concrete_tile");
    //public static final Block CONCRETE_TILE_SLAB = createBlock(Material.ROCK, "concrete_tile_slab");
    public static final Block CONCRETE_TILE_STAIRS = createStairs(CONCRETE_TILE);
    public static final Block LEADED_CONCRETE = createTransparentBlock(Material.ROCK, "leaded_concrete");
   // public static final Block LEADED_CONCRETE_SLAB = createSlab(LEADED_CONCRETE);
    public static final Block LEADED_CONCRETE_STAIRS = createStairs(LEADED_CONCRETE);

    public static final Block JUMP_CUSHION = createBlock(Material.CLOTH, "jump_cushion");

    public static final Block STORAGE_ALUMINUM = createBlockOre(Material.ANVIL, "storage_aluminum", "blockAluminum");
    public static final Block STORAGE_COPPER = createBlockOre(Material.ANVIL, "storage_copper", "blockCopper");
    public static final Block STORAGE_STEEL = createBlockOre(Material.ANVIL, "storage_steel", "blockSteel");
    public static final Block STORAGE_SILVER = createBlockOre(Material.ANVIL, "storage_silver", "blockSilver");
    public static final Block STORAGE_NICKEL = createBlockOre(Material.ANVIL, "storage_nickel", "blockNickel");
    public static final Block STORAGE_LEAD = createBlockOre(Material.ANVIL, "storage_lead", "blockLead");
    public static final Block STORAGE_URANIUM = createBlockOre(Material.ANVIL, "storage_uranium", "blockUranium");
    public static final Block STORAGE_CONSTANTAN = createBlockOre(Material.ANVIL, "storage_constantan", "blockConstantan");
    public static final Block STORAGE_ELECTRUM = createBlockOre(Material.ANVIL, "storage_electrum", "blockElectrum");
    public static final Block COKE = createBlockOre(Material.ROCK, "storage_coke", "blockFuelCoke");

   /* public static final Block STORAGE_ALUMINUM_SLAB = createSlab(STORAGE_ALUMINUM);
    public static final Block STORAGE_COPPER_SLAB = createSlab(STORAGE_COPPER);
    public static final Block STORAGE_STEEL_SLAB = createSlab(STORAGE_STEEL);
    public static final Block STORAGE_SILVER_SLAB = createSlab(STORAGE_SILVER);
    public static final Block STORAGE_NICKEL_SLAB = createSlab(STORAGE_NICKEL);
    public static final Block STORAGE_LEAD_SLAB = createSlab(STORAGE_LEAD);
    public static final Block STORAGE_URANIUM_SLAB = createSlab(STORAGE_URANIUM);
    public static final Block STORAGE_CONSTANTAN_SLAB = createSlab(STORAGE_CONSTANTAN);
    public static final Block STORAGE_ELECTRUM_SLAB = createSlab(STORAGE_ELECTRUM);
*/
    public static final Block SHEETMETAL_ALUMINUM_CHUTE = createChute(SHEETMETAL_ALUMINUM);
    public static final Block SHEETMETAL_STEEL_CHUTE = createChute(SHEETMETAL_STEEL);
    public static final Block SHEETMETAL_COPPER_CHUTE = createChute(SHEETMETAL_COPPER);
    public static final Block SHEETMETAL_IRON_CHUTE = createChute(SHEETMETAL_IRON);
    public static final Block SHEETMETAL_GOLD_CHUTE = createChute(SHEETMETAL_GOLD);
    public static final Block SHEETMETAL_SILVER_CHUTE = createChute(SHEETMETAL_SILVER);
    public static final Block SHEETMETAL_NICKEL_CHUTE = createChute(SHEETMETAL_NICKEL);
    public static final Block SHEETMETAL_LEAD_CHUTE = createChute(SHEETMETAL_LEAD);
    public static final Block SHEETMETAL_URANIUM_CHUTE = createChute(SHEETMETAL_URANIUM);
    public static final Block SHEETMETAL_CONSTANTAN_CHUTE = createChute(SHEETMETAL_CONSTANTAN);
    public static final Block SHEETMETAL_ELECTRUM_CHUTE = createChute(SHEETMETAL_ELECTRUM);

    public static final Block SHEETMETAL_ALUMINUM_LADDER_CHUTE = createChuteLadder(SHEETMETAL_ALUMINUM);
    public static final Block SHEETMETAL_STEEL_LADDER_CHUTE = createChuteLadder(SHEETMETAL_STEEL);
    public static final Block SHEETMETAL_COPPER_LADDER_CHUTE = createChuteLadder(SHEETMETAL_COPPER);
    public static final Block SHEETMETAL_IRON_LADDER_CHUTE = createChuteLadder(SHEETMETAL_IRON);
    public static final Block SHEETMETAL_GOLD_LADDER_CHUTE = createChuteLadder(SHEETMETAL_GOLD);
    public static final Block SHEETMETAL_SILVER_LADDER_CHUTE = createChuteLadder(SHEETMETAL_SILVER);
    public static final Block SHEETMETAL_NICKEL_LADDER_CHUTE = createChuteLadder(SHEETMETAL_NICKEL);
    public static final Block SHEETMETAL_LEAD_LADDER_CHUTE = createChuteLadder(SHEETMETAL_LEAD);
    public static final Block SHEETMETAL_URANIUM_LADDER_CHUTE = createChuteLadder(SHEETMETAL_URANIUM);
    public static final Block SHEETMETAL_CONSTANTAN_LADDER_CHUTE = createChuteLadder(SHEETMETAL_CONSTANTAN);
    public static final Block SHEETMETAL_ELECTRUM_LADDER_CHUTE = createChuteLadder(SHEETMETAL_ELECTRUM);


    public static final Block STEEL_FENCE = createFence(STORAGE_STEEL);
    public static final Block ALUMINUM_FENCE = createFence(STORAGE_ALUMINUM);

    public static final Block STEEL_SCAFFOLDING_1 = createTransparentBlock(Material.ROCK, "steel_scaffolding_1");
    public static final Block STEEL_SCAFFOLDING_1_STAIRS = createStairs(STEEL_SCAFFOLDING_1);

    public static final Block STEEL_SCAFFOLDING_2 = createTransparentBlock(Material.ROCK, "steel_scaffolding_2");
    public static final Block STEEL_SCAFFOLDING_2_STAIRS = createStairs(STEEL_SCAFFOLDING_2);

    public static final Block STEEL_SCAFFOLDING_3 = createTransparentBlock(Material.ROCK, "steel_scaffolding_3");
    public static final Block STEEL_SCAFFOLDING_3_STAIRS = createStairs(STEEL_SCAFFOLDING_3);



    public static final Block ALUMINUM_SCAFFOLDING_1 = createTransparentBlock(Material.ROCK, "aluminum_scaffolding_1");
    public static final Block ALUMINUM_SCAFFOLDING_1_STAIRS = createStairs(ALUMINUM_SCAFFOLDING_1);

    public static final Block ALUMINUM_SCAFFOLDING_2 = createTransparentBlock(Material.ROCK, "aluminum_scaffolding_2");
    public static final Block ALUMINUM_SCAFFOLDING_2_STAIRS = createStairs(ALUMINUM_SCAFFOLDING_2);

    public static final Block ALUMINUM_SCAFFOLDING_3 = createTransparentBlock(Material.ROCK, "aluminum_scaffolding_3");
    public static final Block ALUMINUM_SCAFFOLDING_3_STAIRS = createStairs(ALUMINUM_SCAFFOLDING_3);


    public static final Block TREATED_WOOD_SCAFFOLDING = createTransparentBlock(Material.ROCK, "treated_wood_scaffolding");
    public static final Block TREATED_WOOD_SCAFFOLDING_STAIRS = createStairs(TREATED_WOOD_SCAFFOLDING);

    public static final Block STEEL_LADDER = new BlockMetalLadder();


    public static final Block TREATED_WOOD_CHUTE = createChute(TREATED_WOOD_PLANK);

    public static final BlockMultiblockFormed MULTIBLOCK_FORMED = new BlockMultiblockFormed();


    public static Block createBlock(Material material, String name){
        Block block = new Block(material)
                .setCreativeTab(OpenEngineering.CREATIVE_TAB)
                .setRegistryName(Tags.MOD_ID, name)
                .setTranslationKey(Tags.MOD_ID + "." + name);

        return block;
    }

    public static Block createTransparentBlock(Material material, String name){
        return new TransparentBlock(material, name);
    }
    public static Block createTransparentBlock(Material material, String name, BlockRenderLayer renderLayer){
        return new TransparentBlock(material, name, renderLayer);
    }

    public static Block createBlockOre(Material material, String name, String oreName){
        Block block = createBlock(material, name);

        Registry.addOre(oreName, block.getRegistryName());

        return block;
    }

    public static Block createStairs(Block baseBlock) {
        String name = baseBlock.getRegistryName().getPath() + "_stairs";
        BlockStairs stairs = new BlockStairs(baseBlock.getDefaultState()) {
            {
                this.setCreativeTab(OpenEngineering.CREATIVE_TAB);
                this.setRegistryName(Tags.MOD_ID, name);
                this.setTranslationKey(Tags.MOD_ID + "." + name);
                this.useNeighborBrightness = true;
            }

            @Override
            public boolean doesSideBlockRendering(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing face) {
                return false;
            }
        };

        return stairs;
    }

    public static Block createChute(Block baseBlock) {
        String name = "chute_" + baseBlock.getRegistryName().getPath();

        return new BlockChute(baseBlock, name);
    }

    public static Block createChuteLadder(Block baseBlock) {
        String name = "chute_ladder_" + baseBlock.getRegistryName().getPath();

        return new BlockLadderChute(baseBlock, name);
    }

    public static Block createFence(Block baseBlock) {
        final Material material = baseBlock.getDefaultState().getMaterial();
        final MapColor mapColor = material.getMaterialMapColor();
        String name = baseBlock.getRegistryName().getPath() + "_fence";

        Block fence = new BlockFence(material, mapColor) {
            {
                this.setCreativeTab(OpenEngineering.CREATIVE_TAB);
                this.setRegistryName(Tags.MOD_ID, name);
                this.setTranslationKey(Tags.MOD_ID + "." + name);
                this.useNeighborBrightness = true;
            }
        };

        return fence;
    }

    public static Block createSlab(Block baseBlock) {
        String name = baseBlock.getRegistryName().getPath() + "_slab";
        BlockSlab slab  = new BlockSlab( baseBlock.getDefaultState().getMaterial()) {
            {
                this.setCreativeTab(OpenEngineering.CREATIVE_TAB);
                this.setRegistryName(Tags.MOD_ID, name);
                this.setTranslationKey(Tags.MOD_ID + "." + name);
                this.setSoundType(SoundType.WOOD);
                this.useNeighborBrightness = true;
            }

            @Override
            public String getTranslationKey(int meta) {
                return "";
            }

            @Override
            public boolean isDouble() {
                return false;
            }

            @Override
            public IProperty<?> getVariantProperty() {
                return null;
            }

            @Override
            public Comparable<?> getTypeForItem(ItemStack stack) {
                return null;
            }
        };

        return slab;
    }


    public static void init() {
        Registry.addBlock(ORE_COPPER);
        Registry.addBlock(ORE_ALUMINUM);
        Registry.addBlock(ORE_LEAD);
        Registry.addBlock(ORE_SILVER);
        Registry.addBlock(ORE_NICKEL);
        Registry.addBlock(ORE_URANIUM);
        Registry.addBlock(STORAGE_COPPER);
        Registry.addBlock(STORAGE_ALUMINUM);
        Registry.addBlock(STORAGE_LEAD);
        //
        Registry.addBlock(STORAGE_SILVER);
        Registry.addBlock(STORAGE_NICKEL);
        Registry.addBlock(STORAGE_URANIUM);
        Registry.addBlock(STORAGE_CONSTANTAN);
        Registry.addBlock(STORAGE_ELECTRUM);
        Registry.addBlock(STORAGE_STEEL);
       // Registry.addBlock(STORAGE_COPPER_SLAB);
        //Registry.addBlock(STORAGE_ALUMINUM_SLAB);
        //Registry.addBlock(STORAGE_LEAD_SLAB);
        //
       //  Registry.addBlock(STORAGE_SILVER_SLAB);
        //Registry.addBlock(STORAGE_NICKEL_SLAB);
        //Registry.addBlock(STORAGE_URANIUM_SLAB);
        //Registry.addBlock(STORAGE_CONSTANTAN_SLAB);
        //Registry.addBlock(STORAGE_ELECTRUM_SLAB);
        //Registry.addBlock(STORAGE_STEEL_SLAB);
        Registry.addBlock(COKE_BRICK);
        Registry.addOre("blockBrick", COKE_BRICK.getRegistryName());
        Registry.addBlock(BLASTBRICK);
        Registry.addOre("blockBrick", BLASTBRICK.getRegistryName());
        Registry.addBlock(BLASTBRICK_REINFORCED);
        Registry.addOre("blockBrick", BLASTBRICK_REINFORCED.getRegistryName());
        Registry.addOre("blockBrickReinforced", BLASTBRICK_REINFORCED.getRegistryName());
        Registry.addOre("blockBrick", new ResourceLocation("minecraft:brick_block"));


        //
        Registry.addBlock(COKE);
        Registry.addBlock(HEMP_CRETE);
        Registry.addOre("concrete", HEMP_CRETE.getRegistryName());
        Registry.addBlock(CONCRETE);
        Registry.addOre("concrete", CONCRETE.getRegistryName());
        Registry.addBlock(CONCRETE_TILE);
        Registry.addOre("concrete", CONCRETE_TILE.getRegistryName());
        Registry.addOre("concreteTile", CONCRETE_TILE.getRegistryName());
        Registry.addBlock(LEADED_CONCRETE);
        Registry.addOre("concrete", LEADED_CONCRETE.getRegistryName());
        Registry.addOre("concreteReinforced", LEADED_CONCRETE.getRegistryName());

        Registry.addBlock(INSULATED_GLASS);
        Registry.addBlock(ALLOY_KILN_BRICK);
        Registry.addOre("blockBrick", ALLOY_KILN_BRICK.getRegistryName());


        //   Registry.addBlock(COKE_BRICK_SLAB);
       // Registry.addBlock(BLASTBRICK_SLAB);
        //
        // Registry.addBlock(BLASTBRICK_REINFORCED_SLAB);
       // Registry.addBlock(HEMP_CRETE_SLAB);
        //Registry.addBlock(CONCRETE_SLAB);
        //Registry.addBlock(CONCRETE_TILE_SLAB);
        //Registry.addBlock(LEADED_CONCRETE_SLAB);
        //Registry.addBlock(ALLOY_KILN_BRICK_SLAB);
        Registry.addBlock(HEMP_CRETE_STAIRS);
        Registry.addBlock(CONCRETE_STAIRS);
        Registry.addBlock(CONCRETE_TILE_STAIRS);
        //
        Registry.addBlock(LEADED_CONCRETE_STAIRS);
        Registry.addBlock(CONCRETE_LAYER);
        Registry.addBlock(TREATED_WOOD_PLANK);//horizontal
        Registry.addBlock(TREATED_WOOD_PLANK_VERTICAL);//vertical
        Registry.addBlock(TREATED_WOOD_PLANK_PACKAGED);//packaged
       // Registry.addBlock(TREATED_WOOD_PLANK_SLAB);//horizontal
        //Registry.addBlock(TREATED_WOOD_PLANK_SLAB);//vertical
        //
        //Registry.addBlock(TREATED_WOOD_PLANK_SLAB);//packaged
        Registry.addBlock(TREATED_WOOD_PLANK_STAIRS);//horizontal
        Registry.addBlock(TREATED_WOOD_PLANK_VERTICAL_STAIRS);//vertical
        Registry.addBlock(TREATED_WOOD_PLANK_PACKAGED_STAIRS);//packaged
        Registry.addBlock(TREATED_WOOD_FENCE); Registry.addOre("fenceTreatedWood", TREATED_WOOD_FENCE.getRegistryName());

        Registry.addBlock(JUMP_CUSHION);

        Registry.addBlock(SHEETMETAL_COPPER);
        Registry.addBlock(SHEETMETAL_ALUMINUM);
        Registry.addBlock(SHEETMETAL_LEAD);
        Registry.addBlock(SHEETMETAL_SILVER);
        Registry.addBlock(SHEETMETAL_NICKEL);
        Registry.addBlock(SHEETMETAL_URANIUM);
        Registry.addBlock(SHEETMETAL_CONSTANTAN);
        Registry.addBlock(SHEETMETAL_ELECTRUM);
        Registry.addBlock(SHEETMETAL_STEEL);
        Registry.addBlock(SHEETMETAL_IRON);
        Registry.addBlock(SHEETMETAL_GOLD);

        Registry.addBlock(COIL_COPPER);
        Registry.addBlock(COIL_ELECTRUM);
        Registry.addBlock(COIL_HV);

        Registry.addBlock(REDSTONE_ENG);
        Registry.addBlock(LIGHT_ENG);
        Registry.addBlock(HEAVY_ENG);

        Registry.addBlock(GENERATOR);
        Registry.addBlock(RADIATOR);

        Registry.addBlock(STEEL_FENCE); Registry.addOre("fenceSteel", STEEL_FENCE.getRegistryName());
        Registry.addBlock(ALUMINUM_FENCE); Registry.addOre("fenceAluminum", ALUMINUM_FENCE.getRegistryName());

        Registry.addBlock(STEEL_SCAFFOLDING_1); Registry.addOre("scaffoldingSteel", STEEL_SCAFFOLDING_1.getRegistryName());
        Registry.addBlock(STEEL_SCAFFOLDING_1_STAIRS); Registry.addOre("scaffoldingSteelStairs", STEEL_SCAFFOLDING_1_STAIRS.getRegistryName());
        Registry.addBlock(STEEL_SCAFFOLDING_2); Registry.addOre("scaffoldingSteel", STEEL_SCAFFOLDING_2.getRegistryName());
        Registry.addBlock(STEEL_SCAFFOLDING_2_STAIRS); Registry.addOre("scaffoldingSteelStairs", STEEL_SCAFFOLDING_2_STAIRS.getRegistryName());
        Registry.addBlock(STEEL_SCAFFOLDING_3); Registry.addOre("scaffoldingSteel", STEEL_SCAFFOLDING_3.getRegistryName());
        Registry.addBlock(STEEL_SCAFFOLDING_3_STAIRS); Registry.addOre("scaffoldingSteelStairs", STEEL_SCAFFOLDING_3_STAIRS.getRegistryName());

        Registry.addBlock(ALUMINUM_SCAFFOLDING_1); Registry.addOre("scaffoldingAluminum", ALUMINUM_SCAFFOLDING_1.getRegistryName());
        Registry.addBlock(ALUMINUM_SCAFFOLDING_1_STAIRS); Registry.addOre("scaffoldingAluminumStairs", ALUMINUM_SCAFFOLDING_1_STAIRS.getRegistryName());
        Registry.addBlock(ALUMINUM_SCAFFOLDING_2); Registry.addOre("scaffoldingAluminum", ALUMINUM_SCAFFOLDING_2.getRegistryName());
        Registry.addBlock(ALUMINUM_SCAFFOLDING_2_STAIRS); Registry.addOre("scaffoldingAluminumStairs", ALUMINUM_SCAFFOLDING_2_STAIRS.getRegistryName());
        Registry.addBlock(ALUMINUM_SCAFFOLDING_3); Registry.addOre("scaffoldingAluminum", ALUMINUM_SCAFFOLDING_3.getRegistryName());
        Registry.addBlock(ALUMINUM_SCAFFOLDING_3_STAIRS); Registry.addOre("scaffoldingAluminumStairs", ALUMINUM_SCAFFOLDING_3_STAIRS.getRegistryName());

        Registry.addBlock(TREATED_WOOD_SCAFFOLDING); Registry.addOre("scaffoldingTreatedWood", TREATED_WOOD_SCAFFOLDING.getRegistryName());
        Registry.addBlock(TREATED_WOOD_SCAFFOLDING_STAIRS); Registry.addOre("scaffoldingTreatedWoodStairs", TREATED_WOOD_SCAFFOLDING_STAIRS.getRegistryName());

        Registry.addBlock(STEEL_LADDER);

        Registry.addBlock(SHEETMETAL_ALUMINUM_LADDER_CHUTE);
        Registry.addBlock(SHEETMETAL_STEEL_LADDER_CHUTE);
        Registry.addBlock(SHEETMETAL_COPPER_LADDER_CHUTE);
        Registry.addBlock(SHEETMETAL_IRON_LADDER_CHUTE);
        Registry.addBlock(SHEETMETAL_GOLD_LADDER_CHUTE);
        Registry.addBlock(SHEETMETAL_SILVER_LADDER_CHUTE);
        Registry.addBlock(SHEETMETAL_NICKEL_LADDER_CHUTE);
        Registry.addBlock(SHEETMETAL_LEAD_LADDER_CHUTE);
        Registry.addBlock(SHEETMETAL_URANIUM_LADDER_CHUTE);
        Registry.addBlock(SHEETMETAL_CONSTANTAN_LADDER_CHUTE);
        Registry.addBlock(SHEETMETAL_ELECTRUM_LADDER_CHUTE);

        Registry.addBlock(TREATED_WOOD_CHUTE);
        Registry.addBlock(MULTIBLOCK_FORMED);

        Registry.addBlock(SHEETMETAL_ALUMINUM_CHUTE);
        Registry.addBlock(SHEETMETAL_STEEL_CHUTE);
        Registry.addBlock(SHEETMETAL_COPPER_CHUTE);
        Registry.addBlock(SHEETMETAL_IRON_CHUTE);
        Registry.addBlock(SHEETMETAL_GOLD_CHUTE);
        Registry.addBlock(SHEETMETAL_SILVER_CHUTE);
        Registry.addBlock(SHEETMETAL_NICKEL_CHUTE);
        Registry.addBlock(SHEETMETAL_LEAD_CHUTE);
        Registry.addBlock(SHEETMETAL_URANIUM_CHUTE);
        Registry.addBlock(SHEETMETAL_CONSTANTAN_CHUTE);
        Registry.addBlock(SHEETMETAL_ELECTRUM_CHUTE);




    }
}