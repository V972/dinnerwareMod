package net.v972.dinnerware.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.v972.dinnerware.DinnerwareConstants;
import net.v972.dinnerware.config.DinnerwareConfig;
import net.v972.dinnerware.config.DinnerwareEatingMode;
import org.jetbrains.annotations.NotNull;

public class PlateScreen extends AbstractContainerScreen<PlateMenu> {
    private static final Identifier TEXTURE = DinnerwareConstants.id("textures/gui/plate_block_gui.png");

    public PlateScreen(PlateMenu pMenu, Inventory pPlayerInventory, Component pTitle) {
        super(pMenu, pPlayerInventory, pTitle);
    }

    @Override
    protected void init() {
        super.init();
        this.titleLabelY = 10000;

    }

    @Override
    protected void renderBg(GuiGraphics pGuiGraphics, float pPartialTick, int pMouseX, int pMouseY) {
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;

        pGuiGraphics.blit(
            RenderPipelines.GUI_TEXTURED, TEXTURE,
            x, y, 0, 0,
            imageWidth, imageHeight, 256, 256);

        // slot selection
        if (DinnerwareConfig.eatingMode() == DinnerwareEatingMode.ROUND_ROBIN) {
            int selectedSlot = menu.getRoundRobinSelectedSlot();
            if (selectedSlot > -1) {
                Identifier widgets = Identifier.fromNamespaceAndPath(
                    "minecraft", "textures/gui/widgets.png");

                int xOffset = switch (selectedSlot) {
                  case 0 -> DinnerwareConfig.rightToLeft() ? 96 : 56;
                  case 1 -> DinnerwareConfig.rightToLeft() ? 56 : 96;
                  case 2 -> 76;
                  default -> throw new IllegalStateException("Unexpected value: " + selectedSlot);
                };

                int yOffset = switch (selectedSlot) {
                    case 0, 1 -> 45;
                    case 2 -> 27;
                    default -> throw new IllegalStateException("Unexpected value: " + selectedSlot);
                };

                pGuiGraphics.blit(
                    RenderPipelines.GUI_TEXTURED, widgets,
                    x + xOffset, y + yOffset, 0, 22,
                    24, 24, 256, 256
                );
            }
        }
    }

    @Override
    public void render(@NotNull GuiGraphics pGuiGraphics, int mouseX, int mouseY, float delta) {
        renderBackground(pGuiGraphics, mouseX, mouseY, delta);
        super.render(pGuiGraphics, mouseX, mouseY, delta);
        renderTooltip(pGuiGraphics, mouseX, mouseY);
    }
}
