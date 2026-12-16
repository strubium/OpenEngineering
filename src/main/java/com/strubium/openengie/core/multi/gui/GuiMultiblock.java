package com.strubium.openengie.core.multi.gui;

import com.strubium.openengie.core.multi.MultiblockDefinition;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.inventory.Slot;
import net.minecraft.entity.player.InventoryPlayer;

/**
 * Generic machine screen. Everything is drawn with plain rectangles so no texture assets are needed.
 */
public class GuiMultiblock extends GuiContainer {
    private final ContainerMultiblock container;

    public GuiMultiblock(ContainerMultiblock container) {
        super(container);
        this.container = container;
        this.xSize = MultiblockLayout.WIDTH;
        this.ySize = MultiblockLayout.HEIGHT;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        super.drawScreen(mouseX, mouseY, partialTicks);
        renderHoveredToolTip(mouseX, mouseY);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        int x = guiLeft, y = guiTop;
        // panel with bevel
        drawRect(x, y, x + xSize, y + ySize, 0xFF000000);
        drawRect(x + 1, y + 1, x + xSize - 1, y + ySize - 1, 0xFFFFFFFF);
        drawRect(x + 2, y + 2, x + xSize - 2, y + ySize - 2, 0xFFC6C6C6);

        for (Slot s : container.inventorySlots) {
            drawRect(x + s.xPos - 1, y + s.yPos - 1, x + s.xPos + 17, y + s.yPos + 17, 0xFF373737);
            drawRect(x + s.xPos, y + s.yPos, x + s.xPos + 16, y + s.yPos + 16, 0xFF8B8B8B);
        }

        // progress arrow
        int ax = x + MultiblockLayout.ARROW_X, ay = y + MultiblockLayout.ARROW_Y;
        drawRect(ax, ay, ax + MultiblockLayout.ARROW_W, ay + MultiblockLayout.ARROW_H, 0xFF555555);
        int max = container.getTile().getMaxProgress();
        if (max > 0) {
            int w = MultiblockLayout.ARROW_W * container.getTile().getProgress() / max;
            drawRect(ax, ay, ax + w, ay + MultiblockLayout.ARROW_H, 0xFF3FBF3F);
        }

        // flame
        if (container.getTile().hasFuelSlot()) {
            int fx = x + MultiblockLayout.FLAME_X, fy = y + MultiblockLayout.FLAME_Y;
            drawRect(fx, fy, fx + MultiblockLayout.FLAME_W, fy + MultiblockLayout.FLAME_H, 0xFF555555);
            int maxBurn = container.getTile().getMaxBurnTime();
            if (maxBurn > 0 && container.getTile().getBurnTime() > 0) {
                int h = MultiblockLayout.FLAME_H * container.getTile().getBurnTime() / maxBurn;
                drawRect(fx, fy + MultiblockLayout.FLAME_H - h, fx + MultiblockLayout.FLAME_W, fy + MultiblockLayout.FLAME_H, 0xFFE8761A);
            }
        }
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        MultiblockDefinition def = container.getTile().getDefinition();
        String title = def != null ? I18n.format(def.getTranslationKey()) : "";
        fontRenderer.drawString(title, 8, 6, 0x404040);
        fontRenderer.drawString(I18n.format("container.inventory"), 8, 72, 0x404040);
    }
}
