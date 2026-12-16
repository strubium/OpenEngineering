package com.strubium.openengie.core;

import com.strubium.openengie.core.multi.TileMultiblockMaster;
import com.strubium.openengie.core.multi.TileMultiblockPart;
import com.strubium.openengie.core.registry.Registry;

public class ModTileEntities {

    public static void init(){
        Registry.addTileEntity(TileMultiblockPart.class, "multiblock_part");
        Registry.addTileEntity(TileMultiblockMaster.class, "multiblock_master");
    }
}
