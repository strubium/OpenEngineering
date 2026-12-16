package com.strubium.openengie.core.blocks.alloy;

import com.strubium.openengie.core.blocks.BaseOpenEngieBlock;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;

/** Plain building block; the Alloy Kiln itself is defined in ModMultiblocks and formed with the hammer. */
public class BlockAlloyBrick extends BaseOpenEngieBlock {

    public BlockAlloyBrick() {
        super(Material.ROCK, "alloy_kiln_brick");
        setSoundType(SoundType.STONE);
        setHardness(2.0F);
        setResistance(10.0F);
    }
}
