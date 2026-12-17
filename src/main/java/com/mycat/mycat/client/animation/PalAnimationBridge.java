package com.mycat.mycat.client.animation;

import com.mycat.mycat.MyCatMod;
import com.mycat.mycat.data.CatgirlData;
import com.zigythebird.playeranim.animation.PlayerAnimationController;
import com.zigythebird.playeranim.api.PlayerAnimationAccess;
import com.zigythebird.playeranim.api.PlayerAnimationFactory;
import com.zigythebird.playeranimcore.animation.layered.IAnimation;
import com.zigythebird.playeranimcore.enums.PlayState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.player.Player;

/**
 * Bridge to Player Animation Library (PAL) for playing JSON keyframe animations
 * (headpat, hug, sit) on player models.
 */
public final class PalAnimationBridge {
    public static final Identifier ANIMATION_LAYER_ID =
            Identifier.fromNamespaceAndPath(MyCatMod.MODID, "catgirl_animations");

    public static final Identifier ANIM_HEADPAT_MASTER =
            Identifier.fromNamespaceAndPath(MyCatMod.MODID, "headpat_master");
    public static final Identifier ANIM_HEADPAT_CAT =
            Identifier.fromNamespaceAndPath(MyCatMod.MODID, "headpat_cat");
    public static final Identifier ANIM_HUG =
            Identifier.fromNamespaceAndPath(MyCatMod.MODID, "hug");
    public static final Identifier ANIM_SIT =
            Identifier.fromNamespaceAndPath(MyCatMod.MODID, "sit");

    private PalAnimationBridge() {}

    public static void registerFactory() {
        PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory(
                ANIMATION_LAYER_ID,
                1000,
                avatar -> new PlayerAnimationController(avatar, (controller, state, animSetter) -> PlayState.STOP)
        );
    }

    private static PlayerAnimationController getController(Player player) {
        if (!(player instanceof Avatar avatar)) {
            return null;
        }
        IAnimation anim = PlayerAnimationAccess.getPlayerAnimationLayer(avatar, ANIMATION_LAYER_ID);
        if (anim instanceof PlayerAnimationController controller) {
            return controller;
        }
        return null;
    }

    public static void playAnimation(Player player, Identifier animationId) {
        PlayerAnimationController controller = getController(player);
        if (controller != null) {
            controller.triggerAnimation(animationId);
        }
    }

    public static void stopAnimation(Player player) {
        PlayerAnimationController controller = getController(player);
        if (controller != null) {
            controller.stopTriggeredAnimation();
        }
    }

    /**
     * Synchronizes persistent posture animations (such as sitting) when CatgirlData updates on the client.
     */
    public static void syncPostureFromData(Player player, CatgirlData previous, CatgirlData current) {
        boolean wasSitting = previous != null && previous.catgirl() && previous.sitting();
        boolean isSitting = current.catgirl() && current.sitting();

        // Only update sit posture when no one-shot hug/headpat animation is currently playing
        if (current.hugTicks() > 0 || current.headpatTicks() > 0 || current.pattingTicks() > 0) {
            return;
        }

        if (isSitting && !wasSitting) {
            playAnimation(player, ANIM_SIT);
        } else if (!isSitting && wasSitting) {
            stopAnimation(player);
        }
    }

    /**
     * Restores sitting animation after a one-shot animation (like headpat or hug) finishes while still seated.
     */
    public static void onOneShotEnded(Player player, CatgirlData current) {
        if (current.catgirl() && current.sitting()) {
            playAnimation(player, ANIM_SIT);
        }
    }
}
