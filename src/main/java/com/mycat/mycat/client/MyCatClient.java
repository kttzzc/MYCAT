package com.mycat.mycat.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mycat.mycat.MyCatMod;
import com.mycat.mycat.client.animation.PalAnimationBridge;
import com.mycat.mycat.client.model.CatEarsModel;
import com.mycat.mycat.client.model.CatTailModel;
import com.mycat.mycat.client.render.CatEarsTailLayer;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerModelType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.common.util.Lazy;
import org.lwjgl.glfw.GLFW;

@Mod(value = MyCatMod.MODID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = MyCatMod.MODID, value = Dist.CLIENT)
public class MyCatClient {
    public static final KeyMapping.Category MYCAT_KEY_CATEGORY = new KeyMapping.Category(
            Identifier.fromNamespaceAndPath(MyCatMod.MODID, "general")
    );

    public static final Lazy<KeyMapping> OPEN_CONTROL_GUI_KEY = Lazy.of(() -> new KeyMapping(
            "key.mycat.open_control_gui",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_K,
            MYCAT_KEY_CATEGORY
    ));

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(PalAnimationBridge::registerFactory);
    }

    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(CatEarsModel.LAYER_LOCATION, CatEarsModel::createBodyLayer);
        event.registerLayerDefinition(CatTailModel.LAYER_LOCATION, CatTailModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (PlayerModelType skin : event.getSkins()) {
            AvatarRenderer<AbstractClientPlayer> renderer = event.getPlayerRenderer(skin);
            if (renderer != null) {
                renderer.addLayer(new CatEarsTailLayer(renderer, event.getEntityModels()));
            }
        }
    }

    @SubscribeEvent
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.registerCategory(MYCAT_KEY_CATEGORY);
        event.register(OPEN_CONTROL_GUI_KEY.get());
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        CinematicCameraController.tickClient();
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null || CinematicCameraController.isActive()) {
            return;
        }
        while (OPEN_CONTROL_GUI_KEY.get().consumeClick()) {
            ClientScreenOpener.openMasterControlScreen();
        }
    }

    @SubscribeEvent
    public static void onComputeCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        CinematicCameraController.onComputeCameraAngles(event);
    }

    @SubscribeEvent
    public static void onComputeFov(ViewportEvent.ComputeFov event) {
        CinematicCameraController.onComputeFov(event);
    }

    @SubscribeEvent
    public static void onRenderGuiPost(RenderGuiEvent.Post event) {
        CinematicCameraController.onRenderGuiPost(event);
    }
}
