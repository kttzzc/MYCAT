package com.mycat.mycat.network;

import com.mycat.mycat.data.ModAttachments;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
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
            target.setData(ModAttachments.CATGIRL_DATA, payload.data());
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
            RandomSource random = level.getRandom();
            for (int i = 0; i < 10; i++) {
                double dx = (random.nextDouble() - 0.5) * 0.8;
                double dy = random.nextDouble() * 0.45 + 0.15;
                double dz = (random.nextDouble() - 0.5) * 0.8;
                level.addParticle(
                        ParticleTypes.HEART,
                        cat.getX() + dx,
                        cat.getY() + cat.getBbHeight() + 0.1 + dy,
                        cat.getZ() + dz,
                        0.0,
                        0.04,
                        0.0
                );
            }
            level.playLocalSound(
                    cat.getX(), cat.getY(), cat.getZ(),
                    SoundEvents.CAT_PURR,
                    SoundSource.PLAYERS,
                    0.9F,
                    1.15F + random.nextFloat() * 0.2F,
                    false
            );
        }

        Player master = level.getPlayerByUUID(payload.masterUuid());
        if (master != null) {
            master.swing(InteractionHand.MAIN_HAND);
        }
    }
}
