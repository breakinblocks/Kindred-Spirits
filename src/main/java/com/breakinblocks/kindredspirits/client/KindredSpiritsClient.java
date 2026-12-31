package com.breakinblocks.kindredspirits.client;

import com.breakinblocks.kindredspirits.KindredSpirits;
import com.breakinblocks.kindredspirits.client.render.CompanionRenderer;
import com.breakinblocks.kindredspirits.client.render.MeteorRenderer;
import com.breakinblocks.kindredspirits.client.render.MiniPlayerRenderer;
import com.breakinblocks.kindredspirits.client.render.SpiritArrowRenderer;
import com.breakinblocks.kindredspirits.client.screen.KindredStorageScreen;
import com.breakinblocks.kindredspirits.client.screen.StarterScreen;
import com.breakinblocks.kindredspirits.companion.CampBurrow;
import com.breakinblocks.kindredspirits.companion.CompanionSpecies;
import com.breakinblocks.kindredspirits.net.KindredNetworking;
import com.breakinblocks.kindredspirits.registry.KindredAttachments;
import com.breakinblocks.kindredspirits.registry.KindredBlocks;
import com.breakinblocks.kindredspirits.registry.KindredEntities;
import com.breakinblocks.kindredspirits.registry.KindredMenus;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = KindredSpirits.MOD_ID, value = Dist.CLIENT)
public final class KindredSpiritsClient {

    public static void init(IEventBus modEventBus) {
        NeoForge.EVENT_BUS.addListener(KindredSpiritsClient::renderBurrowingPlayer);
        modEventBus.addListener(KindredSpiritsClient::clientSetup);
        modEventBus.addListener(KindredSpiritsClient::registerRenderers);
        modEventBus.addListener(KindredKeyMappings::register);
        modEventBus.addListener(KindredParticle::register);
        modEventBus.addListener(KindredSpiritsClient::registerScreens);
        modEventBus.addListener(KindredSpiritsClient::registerReloadListeners);
        modEventBus.addListener(KindredSpiritsClient::registerBlockTints);
        modEventBus.addListener(KindredSpiritsClient::registerItemTints);
    }

    private static void registerBlockTints(RegisterColorHandlersEvent.Block event) {
        event.register(CushionTint::block, KindredBlocks.COMPANION_BED.get());
    }

    private static void registerItemTints(RegisterColorHandlersEvent.Item event) {
        event.register(CushionTint::item, KindredBlocks.COMPANION_BED.get());
    }

    private static void renderBurrowingPlayer(RenderPlayerEvent.Pre event) {
        var player = event.getEntity();
        if (!player.hasData(KindredAttachments.BURROW_PHASE_END)) return;
        long end = player.getData(KindredAttachments.BURROW_PHASE_END);
        double remaining =
                (Math.abs(end) - player.level().getGameTime() - event.getPartialTick()) / CampBurrow.PHASE_TICKS;
        if (remaining > 0 && remaining <= 1) {
            double depth = end > 0 ? 1 - remaining : remaining;
            event.getPoseStack().translate(0, -player.getBbHeight() * depth * depth * (3 - 2 * depth), 0);
        }
    }

    private static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> KindredSpirits.LOGGER.debug("Kindred Spirits client setup complete"));
    }

    private static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(KindredMenus.COMPANION_STORAGE.get(), KindredStorageScreen::new);
        event.register(KindredMenus.STARTER.get(), StarterScreen::new);
    }

    private static void registerReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((ResourceManagerReloadListener) resourceManager -> CompanionSkins.clear());
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        for (CompanionSpecies species : CompanionSpecies.values()) {
            event.registerEntityRenderer(
                    KindredEntities.type(species),
                    context -> species.usesPlayerSkin()
                            ? new MiniPlayerRenderer(context, species)
                            : new CompanionRenderer(context, species));
        }
        event.registerEntityRenderer(KindredEntities.METEOR.get(), MeteorRenderer::new);
        event.registerEntityRenderer(KindredEntities.SPIRIT_ARROW.get(), SpiritArrowRenderer::new);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        OreRevealOverlay.clientTick();
        PackGlowOverlay.clientTick();
        while (KindredKeyMappings.CYCLE_COMMAND.consumeClick()) {
            PacketDistributor.sendToServer(KindredNetworking.CycleCommandPayload.INSTANCE);
        }
        while (KindredKeyMappings.OPEN_CHARM.consumeClick()) {
            PacketDistributor.sendToServer(KindredNetworking.OpenCharmPayload.INSTANCE);
        }
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        OreRevealOverlay.render(event);
    }

    @SubscribeEvent
    public static void onCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        ScreenShake.apply(event);
    }

    private KindredSpiritsClient() {}
}
