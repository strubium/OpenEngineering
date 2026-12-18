
package com.strubium.openengie.core.multi.gui;

import com.strubium.openengie.core.multi.MultiblockDefinition;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.inventory.Slot;

public class GuiMultiblock extends GuiContainer {

    private final ContainerMultiblock container;

    public GuiMultiblock(ContainerMultiblock container) {
        super(container);

        this.container = container;
        this.xSize = MultiblockLayout.WIDTH;
        this.ySize = MultiblockLayout.HEIGHT;
    }

    @Override
    public void drawScreen(
            int mouseX,
            int mouseY,
            float partialTicks
    ) {
        drawDefaultBackground();
        super.drawScreen(mouseX, mouseY, partialTicks);
        renderHoveredToolTip(mouseX, mouseY);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(
            float partialTicks,
            int mouseX,
            int mouseY
    ) {
        int x = guiLeft;
        int y = guiTop;

        // Main panel.
        drawRect(x, y, x + xSize, y + ySize, 0xFF000000);
        drawRect(x + 1, y + 1, x + xSize - 1, y + ySize - 1, 0xFFFFFFFF);
        drawRect(x + 2, y + 2, x + xSize - 2, y + ySize - 2, 0xFFC6C6C6);

        // Slot backgrounds.
        for (Slot slot : container.inventorySlots) {
            drawRect(
                    x + slot.xPos - 1,
                    y + slot.yPos - 1,
                    x + slot.xPos + 17,
                    y + slot.yPos + 17,
                    0xFF373737
            );

            drawRect(
                    x + slot.xPos,
                    y + slot.yPos,
                    x + slot.xPos + 16,
                    y + slot.yPos + 16,
                    0xFF8B8B8B
            );
        }

        // Progress arrow.
        int ax = x + MultiblockLayout.ARROW_X;
        int ay = y + MultiblockLayout.ARROW_Y;

        drawRect(
                ax,
                ay,
                ax + MultiblockLayout.ARROW_W,
                ay + MultiblockLayout.ARROW_H,
                0xFF555555
        );

        int max = container.getTile().getMaxProgress();

        if (max > 0) {
            int width = MultiblockLayout.ARROW_W
                    * container.getTile().getProgress() / max;

            drawRect(
                    ax,
                    ay,
                    ax + width,
                    ay + MultiblockLayout.ARROW_H,
                    0xFF3FBF3F
            );
        }

        // Fuel indicator.
        if (container.getTile().hasFuelSlot()) {
            int fx = x + MultiblockLayout.FLAME_X;
            int fy = y + MultiblockLayout.FLAME_Y;

            drawRect(
                    fx,
                    fy,
                    fx + MultiblockLayout.FLAME_W,
                    fy + MultiblockLayout.FLAME_H,
                    0xFF555555
            );

            int maxBurn = container.getTile().getMaxBurnTime();

            if (maxBurn > 0 && container.getTile().getBurnTime() > 0) {
                int height = MultiblockLayout.FLAME_H
                        * container.getTile().getBurnTime() / maxBurn;

                drawRect(
                        fx,
                        fy + MultiblockLayout.FLAME_H - height,
                        fx + MultiblockLayout.FLAME_W,
                        fy + MultiblockLayout.FLAME_H,
                        0xFFE8761A
                );
            }
        }

        // Fluid tank gauge.
        drawFluidGauge(x, y);
    }

    private void drawFluidGauge(int x, int y) {
        int gx = x + MultiblockLayout.FLUID_GAUGE_X;
        int gy = y + MultiblockLayout.FLUID_GAUGE_Y;

        int width = MultiblockLayout.FLUID_GAUGE_W;
        int height = MultiblockLayout.FLUID_GAUGE_H;

        // Gauge background and border.
        drawRect(
                gx - 1,
                gy - 1,
                gx + width + 1,
                gy + height + 1,
                0xFF373737
        );

        drawRect(
                gx,
                gy,
                gx + width,
                gy + height,
                0xFF222222
        );

        int amount = container.getTile().getClientFluidAmount();
        int capacity = container.getTile().getClientFluidCapacity();

        if (capacity <= 0 || amount <= 0) {
            return;
        }

        int filledHeight = Math.min(
                height,
                height * amount / capacity
        );

        drawRect(
                gx + 1,
                gy + height - filledHeight + 1,
                gx + width - 1,
                gy + height - 1,
                0xFF9B6335
        );
    }

    @Override
    protected void drawGuiContainerForegroundLayer(
            int mouseX,
            int mouseY
    ) {
        MultiblockDefinition def = container.getTile().getDefinition();

        String title = def != null
                ? I18n.format(def.getTranslationKey())
                : "";

        fontRenderer.drawString(title, 8, 6, 0x404040);

        fontRenderer.drawString(
                I18n.format("container.inventory"),
                8,
                72,
                0x404040
        );

        // Fluid amount tooltip when hovering over the gauge.
        int gaugeX = MultiblockLayout.FLUID_GAUGE_X;
        int gaugeY = MultiblockLayout.FLUID_GAUGE_Y;

        if (mouseX >= guiLeft + gaugeX
                && mouseX < guiLeft + gaugeX + MultiblockLayout.FLUID_GAUGE_W
                && mouseY >= guiTop + gaugeY
                && mouseY < guiTop + gaugeY + MultiblockLayout.FLUID_GAUGE_H) {

            int amount = container.getTile().getClientFluidAmount();
            int capacity = container.getTile().getClientFluidCapacity();

            String fluidText = amount + " / " + capacity + " mB";

            drawHoveringText(
                    fluidText,
                    mouseX - guiLeft,
                    mouseY - guiTop
            );
        }
    }
}
