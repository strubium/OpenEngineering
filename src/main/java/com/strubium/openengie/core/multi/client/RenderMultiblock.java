package com.strubium.openengie.core.multi.client;

import com.strubium.openengie.core.multi.MultiblockDefinition;
import com.strubium.openengie.core.multi.TileMultiblockMaster;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockRendererDispatcher;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

/**
 * Draws the machine models of a formed multiblock at its master block, rotated to the structure's front.
 * Models are authored for front = NORTH, origin at the master block's min corner.
 */
public class RenderMultiblock extends TileEntitySpecialRenderer<TileMultiblockMaster> {

    @Override
    public void render(TileMultiblockMaster te, double x, double y, double z, float partialTicks, int destroyStage, float alpha) {
        MultiblockDefinition def = te.getDefinition();
        World world = te.getWorld();
        if (def == null || world == null || def.getModelParts().isEmpty()) return;

        BlockPos pos = te.getPos();
        IBlockState state = world.getBlockState(pos);
        BlockRendererDispatcher dispatcher = Minecraft.getMinecraft().getBlockRendererDispatcher();

        bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
        RenderHelper.disableStandardItemLighting();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        GlStateManager.disableCull();
        GlStateManager.shadeModel(Minecraft.isAmbientOcclusionEnabled() ? GL11.GL_SMOOTH : GL11.GL_FLAT);

        GlStateManager.pushMatrix();
        GlStateManager.translate(x + 0.5, y, z + 0.5);
        GlStateManager.rotate(180.0F - te.getFront().getHorizontalAngle(), 0, 1, 0);
        GlStateManager.translate(-0.5, 0, -0.5);

        Tessellator tess = Tessellator.getInstance();
        boolean active = te.isActive();

        for (MultiblockDefinition.ModelPart part : def.getModelParts()) {
            ResourceLocation modelLoc = (active && part.activeModel != null) ? part.activeModel : part.model;
            IBakedModel model = dispatcher.getBlockModelShapes().getModelManager()
                    .getModel(new ModelResourceLocation(modelLoc, "inventory"));
            BufferBuilder buf = tess.getBuffer();
            buf.begin(GL11.GL_QUADS, DefaultVertexFormats.BLOCK);
            // The block model renderer bakes the absolute world position into the vertices; cancel it out.
            buf.setTranslation(part.dx - pos.getX(), part.dy - pos.getY(), part.dz - pos.getZ());
            dispatcher.getBlockModelRenderer().renderModel(world, model, state, pos, buf, false);
            buf.setTranslation(0, 0, 0);
            tess.draw();
        }

        GlStateManager.popMatrix();
        GlStateManager.enableCull();
        RenderHelper.enableStandardItemLighting();
    }
}
