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
 * 3-segment articulated 3D Cat Tail attached to the player's lower back (body),
 * with dynamic swaying for walking, sitting, hugging, and headpatting.
 */
public class CatTailModel extends Model<CatRenderParams> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(Identifier.fromNamespaceAndPath(MyCatMod.MODID, "cat_tail"), "main");

    private final ModelPart tailBase;
    private final ModelPart tailMid;
    private final ModelPart tailTip;

    public CatTailModel(ModelPart root) {
        super(root, RenderTypes::entityCutout);
        this.tailBase = root.getChild("tail_base");
        this.tailMid = this.tailBase.getChild("tail_mid");
        this.tailTip = this.tailMid.getChild("tail_tip");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition tailBase = root.addOrReplaceChild(
                "tail_base",
                CubeListBuilder.create()
                        .texOffs(0, 16).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 6.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, 10.5F, 2.0F, -0.45F, 0.0F, 0.0F)
        );

        PartDefinition tailMid = tailBase.addOrReplaceChild(
                "tail_mid",
                CubeListBuilder.create()
                        .texOffs(16, 16).addBox(-0.85F, -0.85F, 0.0F, 1.7F, 1.7F, 6.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, 0.0F, 5.5F, 0.35F, 0.0F, 0.0F)
        );

        tailMid.addOrReplaceChild(
                "tail_tip",
                CubeListBuilder.create()
                        .texOffs(32, 16).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 5.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, 0.0F, 5.5F, 0.40F, 0.0F, 0.0F)
        );

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(CatRenderParams state) {
        super.setupAnim(state);
        float age = state.ageInTicks();
        float speed = state.walkAnimationSpeed();

        float wagFreq;
        float wagAmp;
        float basePitch;
        float midPitch = 0.35F;
        float tipPitch = 0.42F;

        if (state.isBeingHeadpatted() || state.isHugging()) {
            // Excited happy tail wagging!
            wagFreq = 0.42F;
            wagAmp = 0.38F;
            basePitch = state.sitting() ? 0.08F : -0.15F;
        } else if (state.sitting()) {
            // Tail rests horizontally and sweeps gracefully behind while sitting
            wagFreq = 0.14F;
            wagAmp = 0.24F;
            basePitch = 0.05F;
            midPitch = 0.10F;
            tipPitch = 0.18F;
        } else if (state.frozen()) {
            wagFreq = 0.06F;
            wagAmp = 0.06F;
            basePitch = -0.75F;
        } else {
            wagFreq = 0.12F + speed * 0.18F;
            wagAmp = 0.16F + speed * 0.16F;
            basePitch = state.crouching() ? -0.25F : -0.45F;
        }

        this.tailBase.xRot = basePitch + Mth.sin(age * 0.08F) * 0.05F;
        this.tailBase.yRot = Mth.sin(age * wagFreq) * wagAmp;

        this.tailMid.xRot = midPitch + Mth.cos(age * 0.1F) * 0.04F;
        this.tailMid.yRot = Mth.sin(age * wagFreq - 0.7F) * wagAmp * 1.15F;

        this.tailTip.xRot = tipPitch;
        this.tailTip.yRot = Mth.sin(age * wagFreq - 1.4F) * wagAmp * 1.3F;
    }
}
