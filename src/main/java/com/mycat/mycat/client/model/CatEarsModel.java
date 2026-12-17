package com.mycat.mycat.client.model;

import com.mycat.mycat.MyCatMod;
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
 * 3D Cat Ears model attached to the player's head, with idle ear twitch and happy headpat flatten/bob animations.
 */
public class CatEarsModel extends Model<CatRenderParams> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(Identifier.fromNamespaceAndPath(MyCatMod.MODID, "cat_ears"), "main");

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

        // Left ear (player's left = +X)
        PartDefinition leftEar = root.addOrReplaceChild(
                "left_ear",
                CubeListBuilder.create()
                        // Outer fur base
                        .texOffs(0, 0).addBox(-1.5F, -3.5F, -1.0F, 3.0F, 3.5F, 2.0F, CubeDeformation.NONE)
                        // Outer fur tip
                        .texOffs(10, 0).addBox(-1.0F, -5.0F, -0.5F, 2.0F, 1.5F, 1.5F, CubeDeformation.NONE)
                        // Inner pink ear
                        .texOffs(0, 6).addBox(-1.0F, -3.0F, -1.15F, 2.0F, 2.5F, 0.5F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(2.7F, -7.8F, -0.5F, 0.08F, -0.15F, 0.22F)
        );

        // Right ear (player's right = -X)
        PartDefinition rightEar = root.addOrReplaceChild(
                "right_ear",
                CubeListBuilder.create()
                        // Outer fur base
                        .texOffs(0, 0).mirror().addBox(-1.5F, -3.5F, -1.0F, 3.0F, 3.5F, 2.0F, CubeDeformation.NONE)
                        // Outer fur tip
                        .texOffs(10, 0).mirror().addBox(-1.0F, -5.0F, -0.5F, 2.0F, 1.5F, 1.5F, CubeDeformation.NONE)
                        // Inner pink ear
                        .texOffs(0, 6).mirror().addBox(-1.0F, -3.0F, -1.15F, 2.0F, 2.5F, 0.5F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(-2.7F, -7.8F, -0.5F, 0.08F, 0.15F, -0.22F)
        );

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(CatRenderParams state) {
        super.setupAnim(state);
        float age = state.ageInTicks();

        // Base poses
        float leftZ = 0.22F;
        float rightZ = -0.22F;
        float earX = 0.08F;

        if (state.isBeingHeadpatted()) {
            // Happy headpat animation: ears gently flatten outward and bob rhythmically with each pat!
            float patWave = Mth.sin(age * 0.55F);
            float flatten = 0.42F + 0.14F * patWave;
            leftZ = 0.22F + flatten;
            rightZ = -0.22F - flatten;
            earX = -0.22F + 0.08F * patWave;
        } else if (state.frozen()) {
            // Slightly droopy ears when frozen by master
            leftZ = 0.45F;
            rightZ = -0.45F;
            earX = -0.15F;
        } else {
            // Subtle periodic cat-ear twitch every ~4 seconds
            float cycle = age % 85.0F;
            if (cycle < 8.0F) {
                float twitch = Mth.sin(cycle * (Mth.PI / 4.0F)) * 0.18F;
                leftZ += twitch;
            }
            // Gentle bounce while running
            float bounce = Mth.cos(state.walkAnimationPos() * 0.6662F) * 0.08F * state.walkAnimationSpeed();
            earX += bounce;
        }

        this.leftEar.xRot = earX;
        this.leftEar.zRot = leftZ;
        this.rightEar.xRot = earX;
        this.rightEar.zRot = rightZ;
    }
}
