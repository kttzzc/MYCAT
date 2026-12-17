package com.mycat.mycat.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mycat.mycat.MyCatMod;
import com.mycat.mycat.client.model.CatEarsModel;
import com.mycat.mycat.client.model.CatRenderParams;
import com.mycat.mycat.client.model.CatTailModel;
import com.mycat.mycat.data.CatgirlData;
import com.mycat.mycat.data.ModAttachments;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/**
 * RenderLayer attached to AvatarRenderer that renders 3D rounded cat ears on the head
 * and an articulated 3D cat tail on the body for players who have transformed into catgirls.
 */
public class CatEarsTailLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private static final Identifier[] VARIANT_TEXTURES = new Identifier[] {
            Identifier.fromNamespaceAndPath(MyCatMod.MODID, "textures/entity/catgirl_orange.png"),
            Identifier.fromNamespaceAndPath(MyCatMod.MODID, "textures/entity/catgirl_white.png"),
            Identifier.fromNamespaceAndPath(MyCatMod.MODID, "textures/entity/catgirl_black.png"),
            Identifier.fromNamespaceAndPath(MyCatMod.MODID, "textures/entity/catgirl_pink.png"),
            Identifier.fromNamespaceAndPath(MyCatMod.MODID, "textures/entity/catgirl_calico.png")
    };

    private final CatEarsModel earsModel;
    private final CatTailModel tailModel;

    public CatEarsTailLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent, EntityModelSet modelSet) {
        super(parent);
        this.earsModel = new CatEarsModel(modelSet.bakeLayer(CatEarsModel.LAYER_LOCATION));
        this.tailModel = new CatTailModel(modelSet.bakeLayer(CatTailModel.LAYER_LOCATION));
    }

    @Override
    public void submit(
            PoseStack poseStack,
            SubmitNodeCollector collector,
            int packedLight,
            AvatarRenderState state,
            float yRot,
            float xRot
    ) {
        if (state.isInvisible) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        Entity entity = mc.level.getEntity(state.id);
        if (!(entity instanceof Player player)) {
            return;
        }
        CatgirlData data = player.getData(ModAttachments.CATGIRL_DATA);
        if (!data.catgirl()) {
            return;
        }

        Identifier texture = VARIANT_TEXTURES[CatgirlData.clampVariant(data.colorVariant())];
        CatRenderParams params = new CatRenderParams(
                state.ageInTicks,
                state.walkAnimationPos,
                state.walkAnimationSpeed,
                state.isCrouching,
                data.frozen(),
                data.sitting(),
                data.headpatTicks(),
                data.hugTicks()
        );

        // 1. Render 3D Rounded Cat Ears attached to the player's head
        poseStack.pushPose();
        this.getParentModel().head.translateAndRotate(poseStack);
        collector.submitModel(
                this.earsModel,
                params,
                poseStack,
                RenderTypes.entityCutout(texture),
                packedLight,
                OverlayTexture.NO_OVERLAY,
                -1,
                null,
                state.outlineColor,
                null
        );
        poseStack.popPose();

        // 2. Render 3D Articulated Cat Tail attached to the player's body
        poseStack.pushPose();
        this.getParentModel().body.translateAndRotate(poseStack);
        collector.submitModel(
                this.tailModel,
                params,
                poseStack,
                RenderTypes.entityCutout(texture),
                packedLight,
                OverlayTexture.NO_OVERLAY,
                -1,
                null,
                state.outlineColor,
                null
        );
        poseStack.popPose();
    }
}
