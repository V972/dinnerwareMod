package net.v972.dinnerware.forge.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
//import net.minecraft.client.gui.LayeredDraw;
//import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterSpecialModelRendererEvent;
import net.v972.dinnerware.DinnerwareCommon;
//import net.v972.dinnerware.forge.client.hud.ForgeTrayItemHud;
import net.v972.dinnerware.DinnerwareConstants;
import net.v972.dinnerware.block.entity.renderer.*;
import net.v972.dinnerware.forge.registry.ForgeModBlockEntities;
import net.v972.dinnerware.client.animation.DinnerwareItemAnimations;
import net.v972.dinnerware.client.animation.TrayThirdPersonAnimationProvider;
import net.v972.dinnerware.forge.registry.ForgeModItems;
import net.v972.dinnerware.forge.registry.ForgeModMenuTypes;
import net.v972.dinnerware.screen.PlateScreen;


@EventBusSubscriber(modid = DinnerwareCommon.MOD_ID, value = Dist.CLIENT)
public final class DinnerwareForgeClientBootstrap {
    private DinnerwareForgeClientBootstrap() {
    }

    @SubscribeEvent
    public static void onClientSetup(final FMLClientSetupEvent event) {
        registerItemAnimations();
    }

    private static void registerItemAnimations() {
        TrayThirdPersonAnimationProvider trayAnimationProvider = new TrayThirdPersonAnimationProvider();

        ForgeModItems.getTrayItemsSet().forEach(item ->
            DinnerwareItemAnimations.registerThirdPerson(item.asItem(), trayAnimationProvider)
        );
    }

    @SubscribeEvent
    public static void registerBlockEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ForgeModBlockEntities.plateBlockEntityType(), PlateBlockBlockEntityRenderer::new);
    }

    @SubscribeEvent
    public static void registerSpecialModelRenderers(RegisterSpecialModelRendererEvent event) {
        event.register(DinnerwareConstants.id("plate_contents"),
            DinnerwarePlateContentsSpecialRenderer.Unbaked.MAP_CODEC
        );
        event.register(DinnerwareConstants.id("tray_contents"),
            DinnerwareTrayContentsSpecialRenderer.Unbaked.MAP_CODEC
        );
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ForgeModMenuTypes.plateMenu(), PlateScreen::new);
    }

//    @SubscribeEvent
//    public static void registerGuiLayers(RegisterGuiLayersEvent event) {
//        event.registerAboveAll(
//            DinnerwareConstants.id("tray_overlay"),
//            (guiGraphics, deltaTracker) ->
//                ForgeTrayItemHud.getInstance().render(
//                    guiGraphics,
//                    deltaTracker.getGameTimeDeltaPartialTick(false)
//                )
//        );
//    }
}