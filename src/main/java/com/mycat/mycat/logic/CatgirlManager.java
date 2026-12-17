package com.mycat.mycat.logic;

import com.mycat.mycat.MyCatMod;
import com.mycat.mycat.data.CatgirlData;
import com.mycat.mycat.data.ModAttachments;
import com.mycat.mycat.network.ModNetwork;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Server-side manager for catgirl transformation, ownership, movement lock, sitting,
 * teleportation, proximity-checked headpat & hug animations, and kill-master-to-unbind.
 */
public final class CatgirlManager {
    public static final int HEADPAT_DURATION_TICKS = 36;
    public static final int HUG_DURATION_TICKS = 50;
    public static final double HEADPAT_MAX_DISTANCE = 3.5;
    public static final double HUG_MAX_DISTANCE = 3.5;
    /** Damage multiplier when a catgirl attacks her own master (25% damage resistance). */
    public static final float CAT_ATTACK_MASTER_DAMAGE_MULTIPLIER = 0.75F;

    private static final Identifier FREEZE_SPEED_MODIFIER_ID =
            Identifier.fromNamespaceAndPath(MyCatMod.MODID, "freeze_speed");
    private static final Identifier FREEZE_JUMP_MODIFIER_ID =
            Identifier.fromNamespaceAndPath(MyCatMod.MODID, "freeze_jump");

    private static final Map<UUID, Vec3> LOCK_ANCHORS = new ConcurrentHashMap<>();

    private CatgirlManager() {}

    public static CatgirlData getData(ServerPlayer player) {
        return player.getData(ModAttachments.CATGIRL_DATA);
    }

    public static void setDataAndSync(ServerPlayer player, CatgirlData data) {
        player.setData(ModAttachments.CATGIRL_DATA, data);
        updateFreezeAttributes(player, data.isMovementLocked());
        ModNetwork.syncPlayerToTrackingAndSelf(player);
    }

    /**
     * Transform a player into a catgirl (after drinking Cat Food Potion).
     */
    public static void transformIntoCatgirl(ServerPlayer player) {
        CatgirlData current = getData(player);
        CatgirlData updated = current.withCatgirl(true);
        setDataAndSync(player, updated);

        ServerLevel level = player.level();
        level.playSound(
                null,
                player.getX(), player.getY(), player.getZ(),
                SoundEvents.CAT_AMBIENT,
                SoundSource.PLAYERS,
                1.0F,
                1.2F
        );
        level.sendParticles(
                ParticleTypes.HEART,
                player.getX(), player.getY() + 1.2, player.getZ(),
                18,
                0.5, 0.6, 0.5,
                0.05
        );
        player.displayClientMessage(Component.translatable("message.mycat.transformed"), false);
    }

    /**
     * Revert a catgirl back to normal.
     */
    public static boolean cureCatgirl(ServerPlayer target, boolean bypassFreeze) {
        CatgirlData current = getData(target);
        if (!current.catgirl()) {
            target.displayClientMessage(Component.translatable("message.mycat.not_catgirl_self"), false);
            return false;
        }
        if (current.frozen() && !bypassFreeze) {
            target.displayClientMessage(Component.translatable("message.mycat.cannot_cure_while_frozen"), false);
            return false;
        }
        LOCK_ANCHORS.remove(target.getUUID());
        setDataAndSync(target, current.withCatgirl(false));
        target.level().playSound(
                null,
                target.getX(), target.getY(), target.getZ(),
                SoundEvents.GENERIC_DRINK.value(),
                SoundSource.PLAYERS,
                1.0F,
                1.0F
        );
        target.displayClientMessage(Component.translatable("message.mycat.cured"), false);
        return true;
    }

    /**
     * Catgirl voluntarily binds to a master.
     */
    public static boolean bindVoluntary(ServerPlayer cat, ServerPlayer master) {
        if (cat.getUUID().equals(master.getUUID())) {
            cat.displayClientMessage(Component.translatable("message.mycat.cannot_bind_self"), false);
            return false;
        }
        CatgirlData data = getData(cat);
        if (!data.catgirl()) {
            cat.displayClientMessage(Component.translatable("message.mycat.not_catgirl_self"), false);
            return false;
        }
        if (data.frozen() && data.hasMaster() && !data.isMaster(master.getUUID())) {
            cat.displayClientMessage(Component.translatable("message.mycat.cannot_change_master_frozen"), false);
            return false;
        }

        LOCK_ANCHORS.remove(cat.getUUID());
        setDataAndSync(cat, data.withMaster(master.getUUID(), master.getScoreboardName()).withFrozen(false).withSitting(false));

        cat.level().playSound(null, cat.getX(), cat.getY(), cat.getZ(), SoundEvents.CAT_PURREOW, SoundSource.PLAYERS, 1.0F, 1.15F);
        cat.level().sendParticles(ParticleTypes.HEART, cat.getX(), cat.getY() + 1.5, cat.getZ(), 12, 0.4, 0.4, 0.4, 0.02);

        cat.displayClientMessage(Component.translatable("message.mycat.bound_to_master", master.getDisplayName()), false);
        master.displayClientMessage(Component.translatable("message.mycat.new_catgirl", cat.getDisplayName()), false);
        return true;
    }

    /**
     * Master forcibly claims a catgirl.
     */
    public static boolean forceBind(ServerPlayer master, ServerPlayer cat) {
        if (cat.getUUID().equals(master.getUUID())) {
            master.displayClientMessage(Component.translatable("message.mycat.cannot_bind_self"), false);
            return false;
        }
        CatgirlData data = getData(cat);
        if (!data.catgirl()) {
            master.displayClientMessage(Component.translatable("message.mycat.target_not_catgirl", cat.getDisplayName()), false);
            return false;
        }

        LOCK_ANCHORS.remove(cat.getUUID());
        setDataAndSync(cat, data.withMaster(master.getUUID(), master.getScoreboardName()).withFrozen(false).withSitting(false));

        cat.level().playSound(null, cat.getX(), cat.getY(), cat.getZ(), SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.PLAYERS, 0.9F, 1.3F);
        cat.level().playSound(null, cat.getX(), cat.getY(), cat.getZ(), SoundEvents.CAT_HISS, SoundSource.PLAYERS, 0.8F, 1.15F);
        cat.level().sendParticles(ParticleTypes.ENCHANT, cat.getX(), cat.getY() + 1.2, cat.getZ(), 20, 0.5, 0.6, 0.5, 0.1);

        master.displayClientMessage(Component.translatable("message.mycat.force_bound_master", cat.getDisplayName()), false);
        cat.displayClientMessage(Component.translatable("message.mycat.force_bound_cat", master.getDisplayName()), false);
        return true;
    }

    /**
     * Master releases a bound catgirl.
     */
    public static boolean unbind(ServerPlayer master, ServerPlayer cat) {
        CatgirlData data = getData(cat);
        if (!data.catgirl() || !data.isMaster(master.getUUID())) {
            master.displayClientMessage(Component.translatable("message.mycat.not_your_catgirl", cat.getDisplayName()), false);
            return false;
        }
        LOCK_ANCHORS.remove(cat.getUUID());
        setDataAndSync(cat, data.withoutMaster());

        master.displayClientMessage(Component.translatable("message.mycat.unbound_master", cat.getDisplayName()), false);
        cat.displayClientMessage(Component.translatable("message.mycat.unbound_cat", master.getDisplayName()), false);
        return true;
    }

    /**
     * When a catgirl kills their own master, immediately break the master-catgirl bond!
     */
    public static void onMasterKilledByCatgirl(ServerPlayer master, ServerPlayer cat) {
        CatgirlData data = getData(cat);
        if (!data.catgirl() || !data.isMaster(master.getUUID())) {
            return;
        }
        LOCK_ANCHORS.remove(cat.getUUID());
        setDataAndSync(cat, data.withoutMaster());

        ServerLevel level = cat.level();
        level.playSound(null, cat.getX(), cat.getY(), cat.getZ(), SoundEvents.ITEM_BREAK.value(), SoundSource.PLAYERS, 1.0F, 0.9F);
        level.playSound(null, cat.getX(), cat.getY(), cat.getZ(), SoundEvents.CAT_HISS, SoundSource.PLAYERS, 1.0F, 1.1F);
        level.sendParticles(ParticleTypes.CRIT, cat.getX(), cat.getY() + 1.2, cat.getZ(), 24, 0.5, 0.6, 0.5, 0.15);

        cat.displayClientMessage(Component.translatable("message.mycat.killed_master_unbound", master.getDisplayName()), false);
        master.displayClientMessage(Component.translatable("message.mycat.master_killed_by_cat", cat.getDisplayName()), false);
    }

    /**
     * Master toggles movement lock on a bound catgirl.
     */
    public static boolean toggleFreeze(ServerPlayer master, ServerPlayer cat) {
        CatgirlData data = getData(cat);
        if (!data.catgirl() || !data.isMaster(master.getUUID())) {
            master.displayClientMessage(Component.translatable("message.mycat.not_your_catgirl", cat.getDisplayName()), false);
            return false;
        }
        return setFrozen(master, cat, !data.frozen());
    }

    public static boolean setFrozen(ServerPlayer master, ServerPlayer cat, boolean frozen) {
        CatgirlData data = getData(cat);
        if (!data.catgirl() || !data.isMaster(master.getUUID())) {
            master.displayClientMessage(Component.translatable("message.mycat.not_your_catgirl", cat.getDisplayName()), false);
            return false;
        }
        CatgirlData updated = data.withFrozen(frozen);
        if (updated.isMovementLocked()) {
            LOCK_ANCHORS.put(cat.getUUID(), cat.position());
        } else {
            LOCK_ANCHORS.remove(cat.getUUID());
        }
        setDataAndSync(cat, updated);

        if (frozen) {
            master.displayClientMessage(Component.translatable("message.mycat.froze_cat", cat.getDisplayName()), false);
            cat.displayClientMessage(Component.translatable("message.mycat.frozen_by_master", master.getDisplayName()), false);
        } else {
            master.displayClientMessage(Component.translatable("message.mycat.unfroze_cat", cat.getDisplayName()), false);
            cat.displayClientMessage(Component.translatable("message.mycat.unfrozen_by_master", master.getDisplayName()), false);
        }
        return true;
    }

    /**
     * Master commands a bound catgirl to sit or stand up (with PAL keyframe animation).
     */
    public static boolean toggleSit(ServerPlayer master, ServerPlayer cat) {
        CatgirlData data = getData(cat);
        if (!data.catgirl() || !data.isMaster(master.getUUID())) {
            master.displayClientMessage(Component.translatable("message.mycat.not_your_catgirl", cat.getDisplayName()), false);
            return false;
        }
        return setSittingByMaster(master, cat, !data.sitting());
    }

    public static boolean setSittingByMaster(ServerPlayer master, ServerPlayer cat, boolean sitting) {
        CatgirlData data = getData(cat);
        if (!data.catgirl() || !data.isMaster(master.getUUID())) {
            master.displayClientMessage(Component.translatable("message.mycat.not_your_catgirl", cat.getDisplayName()), false);
            return false;
        }
        CatgirlData updated = data.withSitting(sitting);
        if (updated.isMovementLocked()) {
            LOCK_ANCHORS.put(cat.getUUID(), cat.position());
        } else {
            LOCK_ANCHORS.remove(cat.getUUID());
        }
        setDataAndSync(cat, updated);

        if (sitting) {
            master.displayClientMessage(Component.translatable("message.mycat.sat_cat", cat.getDisplayName()), false);
            cat.displayClientMessage(Component.translatable("message.mycat.sat_by_master", master.getDisplayName()), false);
        } else {
            master.displayClientMessage(Component.translatable("message.mycat.stood_cat", cat.getDisplayName()), false);
            cat.displayClientMessage(Component.translatable("message.mycat.stood_by_master", master.getDisplayName()), false);
        }
        return true;
    }

    /**
     * Catgirl sits or stands on their own (cannot stand if frozen by master).
     */
    public static boolean setSelfSitting(ServerPlayer cat, boolean sitting) {
        CatgirlData data = getData(cat);
        if (!data.catgirl()) {
            cat.displayClientMessage(Component.translatable("message.mycat.not_catgirl_self"), false);
            return false;
        }
        if (!sitting && data.frozen()) {
            cat.displayClientMessage(Component.translatable("message.mycat.cannot_stand_while_frozen"), false);
            return false;
        }
        CatgirlData updated = data.withSitting(sitting);
        if (updated.isMovementLocked()) {
            LOCK_ANCHORS.put(cat.getUUID(), cat.position());
        } else {
            LOCK_ANCHORS.remove(cat.getUUID());
        }
        setDataAndSync(cat, updated);
        cat.displayClientMessage(
                Component.translatable(sitting ? "message.mycat.self_sat" : "message.mycat.self_stood"),
                true
        );
        return true;
    }

    /**
     * Master summons catgirl to master's side (supports cross-dimension).
     */
    public static boolean summonCatToMaster(ServerPlayer master, ServerPlayer cat) {
        CatgirlData data = getData(cat);
        if (!data.catgirl() || !data.isMaster(master.getUUID())) {
            master.displayClientMessage(Component.translatable("message.mycat.not_your_catgirl", cat.getDisplayName()), false);
            return false;
        }
        ServerLevel targetLevel = master.level();
        Vec3 look = master.getLookAngle();
        double destX = master.getX() + look.x * 1.4;
        double destY = master.getY();
        double destZ = master.getZ() + look.z * 1.4;

        cat.teleportTo(targetLevel, destX, destY, destZ, Set.of(), master.getYRot() + 180.0F, 0.0F, true);
        if (data.isMovementLocked()) {
            LOCK_ANCHORS.put(cat.getUUID(), new Vec3(destX, destY, destZ));
        }

        targetLevel.playSound(null, destX, destY, destZ, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.8F, 1.3F);
        targetLevel.sendParticles(ParticleTypes.PORTAL, destX, destY + 1.0, destZ, 24, 0.4, 0.8, 0.4, 0.1);

        master.displayClientMessage(Component.translatable("message.mycat.summoned_cat", cat.getDisplayName()), false);
        cat.displayClientMessage(Component.translatable("message.mycat.summoned_by_master", master.getDisplayName()), false);
        return true;
    }

    /**
     * Master teleports to catgirl's side (supports cross-dimension).
     */
    public static boolean teleportMasterToCat(ServerPlayer master, ServerPlayer cat) {
        CatgirlData data = getData(cat);
        if (!data.catgirl() || !data.isMaster(master.getUUID())) {
            master.displayClientMessage(Component.translatable("message.mycat.not_your_catgirl", cat.getDisplayName()), false);
            return false;
        }
        ServerLevel targetLevel = cat.level();
        Vec3 look = cat.getLookAngle();
        double destX = cat.getX() + look.x * 1.4;
        double destY = cat.getY();
        double destZ = cat.getZ() + look.z * 1.4;

        master.teleportTo(targetLevel, destX, destY, destZ, Set.of(), cat.getYRot() + 180.0F, 0.0F, true);
        targetLevel.playSound(null, destX, destY, destZ, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.8F, 1.15F);
        targetLevel.sendParticles(ParticleTypes.PORTAL, destX, destY + 1.0, destZ, 24, 0.4, 0.8, 0.4, 0.1);

        master.displayClientMessage(Component.translatable("message.mycat.teleported_to_cat", cat.getDisplayName()), false);
        cat.displayClientMessage(Component.translatable("message.mycat.master_teleported_to_you", master.getDisplayName()), false);
        return true;
    }

    /**
     * Master pats the catgirl's head (ALWAYS requires being within close proximity!).
     */
    public static boolean performHeadpat(ServerPlayer master, ServerPlayer cat) {
        CatgirlData catData = getData(cat);
        if (!catData.catgirl() || !catData.isMaster(master.getUUID())) {
            master.displayClientMessage(Component.translatable("message.mycat.not_your_catgirl", cat.getDisplayName()), false);
            return false;
        }
        if (master.level() != cat.level() || master.distanceToSqr(cat) > HEADPAT_MAX_DISTANCE * HEADPAT_MAX_DISTANCE) {
            master.displayClientMessage(Component.translatable("message.mycat.too_far_to_pat", cat.getDisplayName()), false);
            return false;
        }

        alignPlayersForCg(master, cat, 1.05);

        setDataAndSync(cat, catData.withHeadpatTicks(HEADPAT_DURATION_TICKS));
        CatgirlData masterData = getData(master);
        setDataAndSync(master, masterData.withPattingTicks(HEADPAT_DURATION_TICKS));

        LOCK_ANCHORS.put(cat.getUUID(), cat.position());
        LOCK_ANCHORS.put(master.getUUID(), master.position());

        ModNetwork.broadcastHeadpatEffect(cat, master);

        master.displayClientMessage(Component.translatable("message.mycat.patted_cat", cat.getDisplayName()), true);
        cat.displayClientMessage(Component.translatable("message.mycat.patted_by_master", master.getDisplayName()), true);
        return true;
    }

    /**
     * Master hugs the catgirl (requires close proximity, triggers PAL hug keyframe animation & CG camera on both players!).
     */
    public static boolean performHug(ServerPlayer master, ServerPlayer cat) {
        CatgirlData catData = getData(cat);
        if (!catData.catgirl() || !catData.isMaster(master.getUUID())) {
            master.displayClientMessage(Component.translatable("message.mycat.not_your_catgirl", cat.getDisplayName()), false);
            return false;
        }
        if (master.level() != cat.level() || master.distanceToSqr(cat) > HUG_MAX_DISTANCE * HUG_MAX_DISTANCE) {
            master.displayClientMessage(Component.translatable("message.mycat.too_far_to_hug", cat.getDisplayName()), false);
            return false;
        }

        alignPlayersForCg(master, cat, 0.78);

        setDataAndSync(cat, catData.withHugTicks(HUG_DURATION_TICKS));
        CatgirlData masterData = getData(master);
        setDataAndSync(master, masterData.withHugTicks(HUG_DURATION_TICKS));

        LOCK_ANCHORS.put(cat.getUUID(), cat.position());
        LOCK_ANCHORS.put(master.getUUID(), master.position());

        ModNetwork.broadcastHugEffect(cat, master);

        master.displayClientMessage(Component.translatable("message.mycat.hugged_cat", cat.getDisplayName()), true);
        cat.displayClientMessage(Component.translatable("message.mycat.hugged_by_master", master.getDisplayName()), true);
        return true;
    }

    /**
     * Smoothly aligns master and catgirl face-to-face at the ideal distance for the CG cutscene.
     */
    private static void alignPlayersForCg(ServerPlayer master, ServerPlayer cat, double targetDistance) {
        double dx = cat.getX() - master.getX();
        double dz = cat.getZ() - master.getZ();
        double horizDist = Math.sqrt(dx * dx + dz * dz);

        double dirX;
        double dirZ;
        if (horizDist < 0.05) {
            Vec3 look = master.getLookAngle();
            double len = Math.sqrt(look.x * look.x + look.z * look.z);
            dirX = len > 0.01 ? look.x / len : 0.0;
            dirZ = len > 0.01 ? look.z / len : 1.0;
        } else {
            dirX = dx / horizDist;
            dirZ = dz / horizDist;
        }

        float masterYaw = (float) (Math.toDegrees(Math.atan2(dirZ, dirX)) - 90.0);
        float catYaw = masterYaw + 180.0F;

        double catX = master.getX() + dirX * targetDistance;
        double catZ = master.getZ() + dirZ * targetDistance;

        master.connection.teleport(master.getX(), master.getY(), master.getZ(), masterYaw, 6.0F);
        cat.connection.teleport(catX, cat.getY(), catZ, catYaw, -4.0F);
    }

    /**
     * Set catgirl ear/tail fur color variant.
     */
    public static boolean setColorVariant(ServerPlayer player, int variant) {
        CatgirlData data = getData(player);
        if (!data.catgirl()) {
            player.displayClientMessage(Component.translatable("message.mycat.not_catgirl_self"), false);
            return false;
        }
        int clamped = CatgirlData.clampVariant(variant);
        setDataAndSync(player, data.withColorVariant(clamped));
        player.displayClientMessage(
                Component.translatable("message.mycat.color_changed", Component.translatable("mycat.color." + CatgirlData.variantName(clamped))),
                false
        );
        return true;
    }

    /**
     * Called every server tick for each player to maintain movement lock/sitting and tick down animations.
     */
    public static void tickServerPlayer(ServerPlayer player) {
        CatgirlData data = getData(player);
        boolean syncNow = false;
        CatgirlData updated = data;

        // 1. Movement lock / sitting / active CG cutscene anchor enforcement
        boolean inCutscene = data.headpatTicks() > 0 || data.pattingTicks() > 0 || data.hugTicks() > 0;
        if (data.isMovementLocked() || inCutscene) {
            updateFreezeAttributes(player, true);
            Vec3 anchor = LOCK_ANCHORS.computeIfAbsent(player.getUUID(), id -> player.position());
            Vec3 pos = player.position();
            double horizDistSq = (pos.x - anchor.x) * (pos.x - anchor.x) + (pos.z - anchor.z) * (pos.z - anchor.z);
            double dy = pos.y - anchor.y;

            player.setDeltaMovement(0.0, Math.min(0.0, player.getDeltaMovement().y), 0.0);
            player.hurtMarked = true;

            if (horizDistSq > 0.04 || dy > 0.25) {
                player.connection.teleport(anchor.x, anchor.y, anchor.z, player.getYRot(), player.getXRot());
            }
        } else {
            LOCK_ANCHORS.remove(player.getUUID());
            updateFreezeAttributes(player, false);
        }

        // 2. Tick down headpat receiving timer (on catgirl)
        if (updated.headpatTicks() > 0) {
            int next = updated.headpatTicks() - 1;
            updated = updated.withHeadpatTicks(next);
            if (next % 10 == 0 && next > 0) {
                player.level().sendParticles(
                        ParticleTypes.HEART,
                        player.getX(),
                        player.getY() + player.getBbHeight() + 0.25,
                        player.getZ(),
                        2,
                        0.3, 0.2, 0.3,
                        0.02
                );
            }
            if (next == 0) {
                syncNow = true;
            }
        }

        // 3. Tick down patting hand timer (on master)
        if (updated.pattingTicks() > 0) {
            int next = updated.pattingTicks() - 1;
            updated = updated.withPattingTicks(next);
            if (next == 0) {
                syncNow = true;
            }
        }

        // 4. Tick down hug timer (on both master and catgirl)
        if (updated.hugTicks() > 0) {
            int next = updated.hugTicks() - 1;
            updated = updated.withHugTicks(next);
            if (next % 12 == 0 && next > 0 && updated.catgirl()) {
                player.level().sendParticles(
                        ParticleTypes.HEART,
                        player.getX(),
                        player.getY() + 1.3,
                        player.getZ(),
                        3,
                        0.4, 0.3, 0.4,
                        0.02
                );
            }
            if (next == 0) {
                syncNow = true;
            }
        }

        if (updated != data) {
            player.setData(ModAttachments.CATGIRL_DATA, updated);
            if (syncNow) {
                ModNetwork.syncPlayerToTrackingAndSelf(player);
            }
        }
    }

    public static void updateFreezeAttributes(ServerPlayer player, boolean locked) {
        AttributeInstance moveSpeed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (moveSpeed != null) {
            if (locked) {
                if (!moveSpeed.hasModifier(FREEZE_SPEED_MODIFIER_ID)) {
                    moveSpeed.addTransientModifier(new AttributeModifier(
                            FREEZE_SPEED_MODIFIER_ID,
                            -1.0,
                            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
                    ));
                }
            } else if (moveSpeed.hasModifier(FREEZE_SPEED_MODIFIER_ID)) {
                moveSpeed.removeModifier(FREEZE_SPEED_MODIFIER_ID);
            }
        }

        AttributeInstance jumpStrength = player.getAttribute(Attributes.JUMP_STRENGTH);
        if (jumpStrength != null) {
            if (locked) {
                if (!jumpStrength.hasModifier(FREEZE_JUMP_MODIFIER_ID)) {
                    jumpStrength.addTransientModifier(new AttributeModifier(
                            FREEZE_JUMP_MODIFIER_ID,
                            -1.0,
                            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
                    ));
                }
            } else if (jumpStrength.hasModifier(FREEZE_JUMP_MODIFIER_ID)) {
                jumpStrength.removeModifier(FREEZE_JUMP_MODIFIER_ID);
            }
        }
    }

    public static void clearPlayerCache(UUID uuid) {
        LOCK_ANCHORS.remove(uuid);
    }
}
