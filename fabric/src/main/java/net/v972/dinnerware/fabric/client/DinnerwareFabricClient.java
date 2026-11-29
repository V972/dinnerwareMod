package net.v972.dinnerware.fabric.client;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.special.SpecialModelRenderers;
import net.v972.dinnerware.DinnerwareConstants;
import net.v972.dinnerware.block.entity.renderer.DinnerwarePlateContentsSpecialRenderer;
import net.v972.dinnerware.block.entity.renderer.DinnerwareTrayContentsSpecialRenderer;
import net.v972.dinnerware.block.entity.renderer.PlateBlockBlockEntityRenderer;
import net.v972.dinnerware.client.animation.DinnerwareItemAnimations;
import net.v972.dinnerware.client.animation.TrayThirdPersonAnimationProvider;
import net.v972.dinnerware.fabric.client.network.FabricClientNetworkRequests;
import net.v972.dinnerware.fabric.registry.FabricModBlockEntities;
import net.v972.dinnerware.fabric.registry.FabricModItems;
import net.v972.dinnerware.fabric.registry.FabricModMenuTypes;
import net.v972.dinnerware.screen.PlateScreen;

public final class DinnerwareFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        FabricClientNetworkRequests.register();

        registerScreens();
        registerSpecialModelRenderers();
        registerBlockEntityRenderers();
        registerItemAnimations();
    }

    private static void registerScreens() {
        MenuScreens.register(FabricModMenuTypes.plateMenu(), PlateScreen::new);
    }

    private static void registerBlockEntityRenderers() {
        BlockEntityRenderers.register(
            FabricModBlockEntities.plateBlockEntityType(),
            PlateBlockBlockEntityRenderer::new
        );
    }

    private static void registerSpecialModelRenderers() {
        SpecialModelRenderers.ID_MAPPER.put(
            DinnerwareConstants.id("plate_contents"),
            DinnerwarePlateContentsSpecialRenderer.Unbaked.MAP_CODEC
        );
        SpecialModelRenderers.ID_MAPPER.put(
            DinnerwareConstants.id("tray_contents"),
            DinnerwareTrayContentsSpecialRenderer.Unbaked.MAP_CODEC
        );
    }

    private static void registerItemAnimations() {
        TrayThirdPersonAnimationProvider provider = new TrayThirdPersonAnimationProvider();

        FabricModItems.getTrayItemsSet().forEach(item ->
            DinnerwareItemAnimations.registerThirdPerson(item, provider)
        );
    }
}