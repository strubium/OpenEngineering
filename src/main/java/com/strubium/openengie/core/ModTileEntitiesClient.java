package com.strubium.openengie.core;

import com.strubium.openengie.core.multi.TileMultiblockMaster;
import com.strubium.openengie.core.multi.client.RenderMultiblock;
import net.minecraftforge.fml.client.registry.ClientRegistry;

public class ModTileEntitiesClient {

    public static void clientInit(){
        ClientRegistry.bindTileEntitySpecialRenderer(TileMultiblockMaster.class, new RenderMultiblock());
    }
}
