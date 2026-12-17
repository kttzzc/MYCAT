package com.mycat.mycat.network;

import com.mycat.mycat.client.CinematicCameraController;
import com.mycat.mycat.client.animation.PalAnimationBridge;
import com.mycat.mycat.data.CatgirlData;
import com.mycat.mycat.data.ModAttachments;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;

/**
 * Client-only packet handlers, isolated from dedicated server classloading.
 */
public final class ClientPacketHandlers {
    private ClientPacketHandlers() {}

    public static void handleCatgirlSync(CatgirlSyncPayload payload) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null) {
            return;
        }
        Player target = level.getPlayerByUUID(payload.playerUuid());
        if (target != null) {
            CatgirlData previous = target.getData(ModAttachments.CATGIRL_DATA);
            CatgirlData current = payload.data();
            target.setData(ModAttachments.CATGIRL_DATA, current);

            boolean endedOneShot =
                    (previous.headpatTicks() > 0 && current.headpatTicks() == 0)
                            || (previous.hugTicks() > 0 && current.hugTicks() == 0);
            if (endedOneShot) {
                PalAnimationBridge.onOneShotEnded(target, current);
            } else {
                PalAnimationBridge.syncPostureFromData(target, previous, current);
            }
        }
    }

    public static void handleHeadpatEffect(HeadpatEffectPayload payload) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null) {
            return;
        }
        Player cat = level.getPlayerByUUID(payload.catUuid());
        if (cat != null) {
            PalAnimationBridge.playAnimation(cat, PalAnimationBridge.ANIM_HEADPAT_CAT);
            spawnHearts(level, cat, 10, 0.15);
            level.playLocalSound(
                    cat.getX(), cat.getY(), cat.getZ(),
                    SoundEvents.CAT_PURR,
                    SoundSource.PLAYERS,
                    0.9F,
                    1.15F + level.getRandom().nextFloat() * 0.2F,
                    false
            );
        }

        Player master = level.getPlayerByUUID(payload.masterUuid());
        if (master != null) {
            PalAnimationBridge.playAnimation(master, PalAnimationBridge.ANIM_HEADPAT_MASTER);
        }
        CinematicCameraController.startCutscene(CinematicCameraController.Mode.HEADPAT, master, cat);
    }

    public static void handleHugEffect(HugEffectPayload payload) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null) {
            return;
        }
        Player cat = level.getPlayerByUUID(payload.catUuid());
        if (cat != null) {
            PalAnimationBridge.playAnimation(cat, PalAnimationBridge.ANIM_HUG);
            spawnHearts(level, cat, 16, -0.3);
            level.playLocalSound(
                    cat.getX(), cat.getY(), cat.getZ(),
                    SoundEvents.CAT_PURREOW,
                    SoundSource.PLAYERS,
                    0.95F,
                    1.1F + level.getRandom().nextFloat() * 0.15F,
                    false
            );
        }

        Player master = level.getPlayerByUUID(payload.masterUuid());
        if (master != null) {
            PalAnimationBridge.playAnimation(master, PalAnimationBridge.ANIM_HUG);
        }
        CinematicCameraController.startCutscene(CinematicCameraController.Mode.HUG, master, cat);
    }

    private static void spawnHearts(ClientLevel level, Player player, int count, double yOffset) {
        RandomSource random = level.getRandom();
        for (int i = 0; i < count; i++) {
            double dx = (random.nextDouble() - 0.5) * 0.9;
            double dy = random.nextDouble() * 0.5;
            double dz = (random.nextDouble() - 0.5) * 0.9;
            level.addParticle(
                    ParticleTypes.HEART,
                    player.getX() + dx,
                    player.getY() + player.getBbHeight() + yOffset + dy,
                    player.getZ() + dz,
                    0.0,
                    0.04,
                    0.0
            );
        }
    }
}
