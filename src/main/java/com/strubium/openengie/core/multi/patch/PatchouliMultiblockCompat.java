package com.strubium.openengie.core.multi.patch;

import com.strubium.openengie.OpenEngineering;
import com.strubium.openengie.core.multi.MultiblockDefinition;
import com.strubium.openengie.core.multi.MultiblockRegistry;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.Loader;
import vazkii.patchouli.api.IMultiblock;
import vazkii.patchouli.api.PatchouliAPI;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class PatchouliMultiblockCompat {

    private PatchouliMultiblockCompat() {}

    public static void register() {
        if (!Loader.isModLoaded("patchouli")) {
            return;
        }

        for (MultiblockDefinition def : MultiblockRegistry.all()) {
            register(def);
        }
    }

    private static void register(MultiblockDefinition def) {
        int sizeX = def.getSizeX();
        int sizeY = def.getSizeY();
        int sizeZ = def.getSizeZ();
        BlockPos master = def.getMasterLocal();

        Map<Block, Character> blockToChar = new LinkedHashMap<>();
        char nextChar = 'A';
        Block masterBlock = Blocks.AIR;

        // Patchouli expects String[y][z] ordered top-to-bottom for Y
        String[][] pattern = new String[sizeY][sizeZ];

        for (int y = 0; y < sizeY; y++) {
            int worldY = (sizeY - 1) - y; // Patchouli layer 0 = top; local Y=0 = bottom

            for (int z = 0; z < sizeZ; z++) {
                StringBuilder row = new StringBuilder(sizeX);

                for (int x = 0; x < sizeX; x++) {
                    Block matched = findMatchingBlock(def, x, worldY, z);

                    if (x == master.getX() && worldY == master.getY() && z == master.getZ()) {
                        masterBlock = matched;
                        row.append('0');
                    } else if (matched == Blocks.AIR) {
                        row.append(' '); // Patchouli air wildcard
                    } else {
                        Character symbol = blockToChar.get(matched);
                        if (symbol == null) {
                            if (nextChar > 'Z') {
                                throw new IllegalStateException("Too many distinct blocks in multiblock: " + def.getId());
                            }
                            symbol = nextChar++;
                            blockToChar.put(matched, symbol);
                        }
                        row.append(symbol);
                    }
                }
                pattern[y][z] = row.toString();
            }
        }

        List<Object> mapping = new ArrayList<>();
        mapping.add('0');
        mapping.add(masterBlock);
        mapping.add(' ');
        mapping.add(PatchouliAPI.instance.airMatcher());

        for (Map.Entry<Block, Character> entry : blockToChar.entrySet()) {
            mapping.add(entry.getValue());
            mapping.add(entry.getKey());
        }

        IMultiblock multiblock = PatchouliAPI.instance.makeMultiblock(pattern, mapping.toArray());

        ResourceLocation patchouliId = new ResourceLocation(
                def.getId().getNamespace(),
                def.getId().getPath() + "_multiblock"
        );
        OpenEngineering.LOGGER.debug("Loaded multiblock into patchouli: {}", patchouliId.toString());
        PatchouliAPI.instance.registerMultiblock(patchouliId, multiblock);
    }

    /** Finds the first registered Block whose default state satisfies the matcher at (x, y, z). */
    private static Block findMatchingBlock(MultiblockDefinition def, int x, int y, int z) {
        if (def.matches(x, y, z, Blocks.AIR.getDefaultState())) {
            return Blocks.AIR;
        }

        // Fast-path: check the multiblock's icon block first (covers single-block machines immediately)
        Block iconBlock = Block.getBlockFromItem(def.getIcon().getItem());
        if (iconBlock != Blocks.AIR && matchesAnyState(def, x, y, z, iconBlock)) {
            return iconBlock;
        }

        for (Block block : Block.REGISTRY) {
            if (block != Blocks.AIR && matchesAnyState(def, x, y, z, block)) {
                return block;
            }
        }

        throw new IllegalStateException(
                "No registered block matched " + def.getId() + " at (" + x + ", " + y + ", " + z + ")"
        );
    }

    private static boolean matchesAnyState(MultiblockDefinition def, int x, int y, int z, Block block) {
        if (def.matches(x, y, z, block.getDefaultState())) {
            return true;
        }
        for (IBlockState state : block.getBlockState().getValidStates()) {
            if (def.matches(x, y, z, state)) {
                return true;
            }
        }
        return false;
    }
}