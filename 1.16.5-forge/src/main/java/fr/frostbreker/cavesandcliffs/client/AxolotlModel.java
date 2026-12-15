package fr.frostbreker.cavesandcliffs.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import fr.frostbreker.cavesandcliffs.entity.AxolotlEntity;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.util.math.MathHelper;

public class AxolotlModel extends EntityModel<AxolotlEntity> {
    private final ModelRenderer body, head, topGills, leftGills, rightGills, tail;
    private final ModelRenderer leftHindLeg, rightHindLeg, leftFrontLeg, rightFrontLeg;

    public AxolotlModel() {
        texWidth = 64;
        texHeight = 64;

        body = new ModelRenderer(this, 0, 11);
        body.setPos(0.0F, 20.0F, 0.0F);
        body.addBox(-4.0F, -2.0F, -5.0F, 8.0F, 4.0F, 10.0F);
        body.texOffs(2, 17).addBox(0.0F, -3.0F, -4.0F, 0.0F, 5.0F, 9.0F);

        head = new ModelRenderer(this, 0, 1);
        head.setPos(0.0F, 0.0F, -5.0F);
        head.addBox(-4.0F, -3.0F, -5.0F, 8.0F, 5.0F, 5.0F);
        body.addChild(head);

        topGills = new ModelRenderer(this, 3, 37);
        topGills.setPos(0.0F, -3.0F, -1.0F);
        topGills.addBox(-4.0F, -3.0F, 0.0F, 8.0F, 3.0F, 0.0F);
        head.addChild(topGills);

        leftGills = new ModelRenderer(this, 0, 40);
        leftGills.setPos(-4.0F, 0.0F, -1.0F);
        leftGills.addBox(-3.0F, -5.0F, 0.0F, 3.0F, 7.0F, 0.0F);
        head.addChild(leftGills);

        rightGills = new ModelRenderer(this, 11, 40);
        rightGills.setPos(4.0F, 0.0F, -1.0F);
        rightGills.addBox(0.0F, -5.0F, 0.0F, 3.0F, 7.0F, 0.0F);
        head.addChild(rightGills);

        tail = new ModelRenderer(this, 2, 19);
        tail.setPos(0.0F, 0.0F, 5.0F);
        tail.addBox(0.0F, -3.0F, 0.0F, 0.0F, 5.0F, 12.0F);
        body.addChild(tail);

        leftHindLeg = new ModelRenderer(this, 2, 13);
        leftHindLeg.setPos(-3.5F, 1.0F, 3.0F);
        leftHindLeg.addBox(-1.0F, 0.0F, 0.0F, 3.0F, 5.0F, 0.0F);
        body.addChild(leftHindLeg);

        rightHindLeg = new ModelRenderer(this, 2, 13);
        rightHindLeg.setPos(3.5F, 1.0F, 3.0F);
        rightHindLeg.addBox(-2.0F, 0.0F, 0.0F, 3.0F, 5.0F, 0.0F);
        body.addChild(rightHindLeg);

        leftFrontLeg = new ModelRenderer(this, 2, 13);
        leftFrontLeg.setPos(-3.5F, 1.0F, -4.0F);
        leftFrontLeg.addBox(-1.0F, 0.0F, 0.0F, 3.0F, 5.0F, 0.0F);
        body.addChild(leftFrontLeg);

        rightFrontLeg = new ModelRenderer(this, 2, 13);
        rightFrontLeg.setPos(3.5F, 1.0F, -4.0F);
        rightFrontLeg.addBox(-2.0F, 0.0F, 0.0F, 3.0F, 5.0F, 0.0F);
        body.addChild(rightFrontLeg);
    }

    @Override
    public void setupAnim(AxolotlEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        head.yRot = netHeadYaw * ((float) Math.PI / 180F);
        head.xRot = headPitch * ((float) Math.PI / 180F);
        tail.yRot = MathHelper.cos(ageInTicks * 0.25F) * 0.35F;
        float legSwing = MathHelper.cos(limbSwing * 0.8F) * 0.6F * limbSwingAmount;
        leftFrontLeg.xRot = legSwing;
        rightHindLeg.xRot = legSwing;
        rightFrontLeg.xRot = -legSwing;
        leftHindLeg.xRot = -legSwing;
    }

    @Override
    public void renderToBuffer(MatrixStack ms, IVertexBuilder vb, int light, int overlay, float r, float g, float b, float a) {
        body.render(ms, vb, light, overlay, r, g, b, a);
    }
}
