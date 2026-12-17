package com.mycat.mycat.client;

import com.mycat.mycat.logic.CatgirlManager;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

/**
 * Hard-locked cinematic CG camera controller for Headpat and Hug cutscenes.
 * Automatically switches to 3rd-person orbit camera with smooth FOV zoom and cinema letterbox bars,
 * then restores the player's original perspective when the CG finishes.
 */
public final class CinematicCameraController {
    public enum Mode {
        NONE,
        HEADPAT,
        HUG
    }

    private static Mode activeMode = Mode.NONE;
    private static int totalTicks = 0;
    private static int remainingTicks = 0;
    private static float baseYaw = 0.0F;
    private static CameraType savedCameraType = null;

    private CinematicCameraController() {}

    public static boolean isActive() {
        return activeMode != Mode.NONE && remainingTicks > 0;
    }

    public static void startCutscene(Mode mode, Player master, Player cat) {
        Minecraft mc = Minecraft.getInstance();
        Player self = mc.player;
        if (self == null) {
            return;
        }
        // Only lock camera for the two participants (master & catgirl)
        boolean isParticipant = (master != null && self.getUUID().equals(master.getUUID()))
                || (cat != null && self.getUUID().equals(cat.getUUID()));
        if (!isParticipant) {
            return;
        }

        if (savedCameraType == null) {
            savedCameraType = mc.options.getCameraType();
        }
        mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);

        activeMode = mode;
        totalTicks = (mode == Mode.HUG) ? CatgirlManager.HUG_DURATION_TICKS : CatgirlManager.HEADPAT_DURATION_TICKS;
        remainingTicks = totalTicks;

        // Compute facing axis between master and catgirl so the camera frames both from a flattering side angle
        if (master != null && cat != null) {
            double dx = cat.getX() - master.getX();
            double dz = cat.getZ() - master.getZ();
            if (dx * dx + dz * dz > 0.001) {
                baseYaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
            } else {
                baseYaw = self.getYRot();
            }
        } else {
            baseYaw = self.getYRot();
        }
    }

    public static void tickClient() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            reset();
            return;
        }
        if (!isActive()) {
            return;
        }
        // Hard-lock third-person perspective during CG
        if (mc.options.getCameraType() != CameraType.THIRD_PERSON_BACK) {
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        }
        remainingTicks--;
        if (remainingTicks <= 0) {
            reset();
        }
    }

    public static void reset() {
        Minecraft mc = Minecraft.getInstance();
        if (savedCameraType != null) {
            mc.options.setCameraType(savedCameraType);
            savedCameraType = null;
        }
        activeMode = Mode.NONE;
        totalTicks = 0;
        remainingTicks = 0;
    }

    private static float getProgress(float partialTick) {
        if (totalTicks <= 0) {
            return 1.0F;
        }
        float elapsed = (totalTicks - remainingTicks) + partialTick;
        return Mth.clamp(elapsed / (float) totalTicks, 0.0F, 1.0F);
    }

    private static float smoothstep(float t) {
        float c = Mth.clamp(t, 0.0F, 1.0F);
        return c * c * (3.0F - 2.0F * c);
    }

    /**
     * Envelope that smoothly ramps 0 -> 1 in the first 15% and 1 -> 0 in the last 15%.
     */
    private static float envelope(float progress) {
        if (progress < 0.15F) {
            return smoothstep(progress / 0.15F);
        }
        if (progress > 0.85F) {
            return smoothstep((1.0F - progress) / 0.15F);
        }
        return 1.0F;
    }

    public static void onComputeCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        if (!isActive()) {
            return;
        }
        float progress = getProgress((float) event.getPartialTick());
        float eased = smoothstep(progress);
        float env = envelope(progress);

        if (activeMode == Mode.HUG) {
            // Sweep smoothly around the embracing couple from +50 deg to +130 deg side view
            float orbitYaw = baseYaw + Mth.lerp(eased, 50.0F, 130.0F);
            float pitch = Mth.lerp(eased, 10.0F, 5.0F);
            float roll = Mth.sin(progress * Mth.PI * 2.0F) * 1.8F * env;
            event.setYaw(orbitYaw);
            event.setPitch(pitch);
            event.setRoll(roll);
        } else {
            // Headpat close-up: gentle 3/4 side orbit focusing on the patting hand & flattened cat ears
            float orbitYaw = baseYaw + Mth.lerp(eased, 62.0F, 118.0F);
            float pitch = Mth.lerp(eased, 13.0F, 8.0F);
            float roll = Mth.sin(progress * Mth.PI) * 1.4F * env;
            event.setYaw(orbitYaw);
            event.setPitch(pitch);
            event.setRoll(roll);
        }
    }

    public static void onComputeFov(ViewportEvent.ComputeFov event) {
        if (!isActive()) {
            return;
        }
        float progress = getProgress((float) event.getPartialTick());
        float env = envelope(progress);
        float targetFov = (activeMode == Mode.HUG) ? 50.0F : 54.0F;
        float currentFov = event.getFOV();
        event.setFOV(Mth.lerp(env, currentFov, Math.min(currentFov, targetFov)));
    }

    public static void onRenderGuiPost(RenderGuiEvent.Post event) {
        if (!isActive()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(true);
        float progress = getProgress(partialTick);
        float env = envelope(progress);

        GuiGraphics graphics = event.getGuiGraphics();
        int width = graphics.guiWidth();
        int height = graphics.guiHeight();

        // Smooth cinema letterbox bars (12% top and bottom)
        int maxBarHeight = Math.max(22, (int) (height * 0.12F));
        int barHeight = (int) (maxBarHeight * env);

        if (barHeight > 0) {
            int barColor = 0xE6000000;
            graphics.fill(0, 0, width, barHeight, barColor);
            graphics.fill(0, height - barHeight, width, height, barColor);
        }

        // Subtle CG caption centered in the bottom bar
        if (env > 0.35F) {
            Component caption = Component.translatable(
                    activeMode == Mode.HUG ? "cg.mycat.hug" : "cg.mycat.headpat"
            );
            int alpha = (int) (Mth.clamp((env - 0.35F) / 0.65F, 0.0F, 1.0F) * 255.0F);
            int color = (alpha << 24) | 0xFFD1E3;
            int textY = height - (barHeight / 2) - 4;
            graphics.drawCenteredString(mc.font, caption, width / 2, textY, color);
        }
    }
}
