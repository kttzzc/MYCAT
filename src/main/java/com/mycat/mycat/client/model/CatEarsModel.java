package com.mycat.mycat.client.model;

import com.mycat.mycat.MyCatMod;
import com.mycat.mycat.client.animation.KeyframeTrack;
import com.mycat.mycat.logic.CatgirlManager;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

/**
 * Soft, rounded 3D Cat Ears attached to the player's head,
 * using multi-tiered rounded voxel geometry and keyframe-driven ear animations.
 */
public class CatEarsModel extends Model<CatRenderParams> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(Identifier.fromNamespaceAndPath(MyCatMod.MODID, "cat_ears"), "main");

    // Keyframe curve for happy ear-flatten & rhythmic bounce during headpat
    private static final KeyframeTrack HEADPAT_EAR_TRACK = new KeyframeTrack(
            KeyframeTrack.kf(0.00F, 0.00F, 0.00F, 0.00F),
            KeyframeTrack.kf(0.15F, -0.26F, 0.00F, 0.52F),
            KeyframeTrack.kf(0.30F, -0.14F, 0.00F, 0.34F),
            KeyframeTrack.kf(0.45F, -0.28F, 0.00F, 0.56F),
            KeyframeTrack.kf(0.60F, -0.14F, 0.00F, 0.34F),
            KeyframeTrack.kf(0.75F, -0.26F, 0.00F, 0.52F),
            KeyframeTrack.kf(0.88F, -0.12F, 0.00F, 0.24F),
            KeyframeTrack.kf(1.00F, 0.00F, 0.00F, 0.00F)
    );

    // Keyframe curve for cozy ear droop during a hug
    private static final KeyframeTrack HUG_EAR_TRACK = new KeyframeTrack(
            KeyframeTrack.kf(0.00F, 0.00F, 0.00F, 0.00F),
            KeyframeTrack.kf(0.22F, -0.22F, 0.00F, 0.44F),
            KeyframeTrack.kf(0.55F, -0.26F, 0.00F, 0.50F),
            KeyframeTrack.kf(0.82F, -0.18F, 0.00F, 0.36F),
            KeyframeTrack.kf(1.00F, 0.00F, 0.00F, 0.00F)
    );

    private final ModelPart leftEar;
    private final ModelPart rightEar;

    public CatEarsModel(ModelPart root) {
        super(root, RenderTypes::entityCutout);
        this.leftEar = root.getChild("left_ear");
        this.rightEar = root.getChild("right_ear");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Rounded, fluffy cat ear silhouette (4 soft stepped tiers instead of a sharp spike)
        CubeListBuilder leftEarCubes = CubeListBuilder.create()
                // Wide plush base
                .texOffs(0, 0).addBox(-1.8F, -1.8F, -0.9F, 3.6F, 2.0F, 1.8F, CubeDeformation.NONE)
                // Soft rounded middle
                .texOffs(0, 0).addBox(-1.4F, -2.9F, -0.75F, 2.8F, 1.3F, 1.5F, CubeDeformation.NONE)
                // Gentle rounded crown (not pointy!)
                .texOffs(10, 0).addBox(-0.9F, -3.5F, -0.6F, 1.8F, 0.75F, 1.2F, CubeDeformation.NONE)
                // Side fluff cushion for extra softness
                .texOffs(0, 0).addBox(-2.0F, -1.4F, -0.7F, 4.0F, 1.2F, 1.4F, CubeDeformation.NONE)
                // Soft rounded inner pink ear
                .texOffs(0, 6).addBox(-1.1F, -2.5F, -1.0F, 2.2F, 1.9F, 0.4F, CubeDeformation.NONE)
                .texOffs(0, 6).addBox(-0.7F, -3.0F, -0.95F, 1.4F, 0.6F, 0.35F, CubeDeformation.NONE);

        CubeListBuilder rightEarCubes = CubeListBuilder.create()
                .texOffs(0, 0).mirror().addBox(-1.8F, -1.8F, -0.9F, 3.6F, 2.0F, 1.8F, CubeDeformation.NONE)
                .texOffs(0, 0).mirror().addBox(-1.4F, -2.9F, -0.75F, 2.8F, 1.3F, 1.5F, CubeDeformation.NONE)
                .texOffs(10, 0).mirror().addBox(-0.9F, -3.5F, -0.6F, 1.8F, 0.75F, 1.2F, CubeDeformation.NONE)
                .texOffs(0, 0).mirror().addBox(-2.0F, -1.4F, -0.7F, 4.0F, 1.2F, 1.4F, CubeDeformation.NONE)
                .texOffs(0, 6).mirror().addBox(-1.1F, -2.5F, -1.0F, 2.2F, 1.9F, 0.4F, CubeDeformation.NONE)
                .texOffs(0, 6).mirror().addBox(-0.7F, -3.0F, -0.95F, 1.4F, 0.6F, 0.35F, CubeDeformation.NONE);

        // Left ear (player's left = +X)
        root.addOrReplaceChild(
                "left_ear",
                leftEarCubes,
                PartPose.offsetAndRotation(2.65F, -7.6F, -0.4F, 0.06F, -0.14F, 0.24F)
        );

        // Right ear (player's right = -X)
        root.addOrReplaceChild(
                "right_ear",
                rightEarCubes,
                PartPose.offsetAndRotation(-2.65F, -7.6F, -0.4F, 0.06F, 0.14F, -0.24F)
        );

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(CatRenderParams state) {
        super.setupAnim(state);
        float age = state.ageInTicks();

        float leftZ = 0.24F;
        float rightZ = -0.24F;
        float earX = 0.06F;

        if (state.isBeingHeadpatted()) {
            float progress = 1.0F - ((float) state.headpatTicks() / (float) CatgirlManager.HEADPAT_DURATION_TICKS);
            KeyframeTrack.Sample s = HEADPAT_EAR_TRACK.sample(progress);
            leftZ += s.z();
            rightZ -= s.z();
            earX += s.x();
        } else if (state.isHugging()) {
            float progress = 1.0F - ((float) state.hugTicks() / (float) CatgirlManager.HUG_DURATION_TICKS);
            KeyframeTrack.Sample s = HUG_EAR_TRACK.sample(progress);
            leftZ += s.z();
            rightZ -= s.z();
            earX += s.x();
        } else if (state.frozen()) {
            leftZ = 0.46F;
            rightZ = -0.46F;
            earX = -0.14F;
        } else {
            // Subtle cute ear twitch every ~4 seconds
            float cycle = age % 85.0F;
            if (cycle < 8.0F) {
                float twitch = Mth.sin(cycle * (Mth.PI / 4.0F)) * 0.16F;
                leftZ += twitch;
            }
            float bounce = Mth.cos(state.walkAnimationPos() * 0.6662F) * 0.07F * state.walkAnimationSpeed();
            earX += bounce;
        }

        this.leftEar.xRot = earX;
        this.leftEar.zRot = leftZ;
        this.rightEar.xRot = earX;
        this.rightEar.zRot = rightZ;
    }
}
