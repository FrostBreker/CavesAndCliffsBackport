package fr.frostbreker.cavesandcliffs.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

public class ModelAxolotl extends ModelBase {
    private final ModelRenderer body, head, topGills, leftGills, rightGills, tail;
    private final ModelRenderer leftHindLeg, rightHindLeg, leftFrontLeg, rightFrontLeg;

    public ModelAxolotl() {
        textureWidth = 64;
        textureHeight = 64;

        body = new ModelRenderer(this, 0, 11);
        body.setRotationPoint(0.0F, 20.0F, 0.0F);
        body.addBox(-4.0F, -2.0F, -5.0F, 8, 4, 10);

        head = new ModelRenderer(this, 0, 1);
        head.setRotationPoint(0.0F, 0.0F, -5.0F);
        head.addBox(-4.0F, -3.0F, -5.0F, 8, 5, 5);
        body.addChild(head);

        topGills = new ModelRenderer(this, 3, 37);
        topGills.setRotationPoint(0.0F, -3.0F, -1.0F);
        topGills.addBox(-4.0F, -3.0F, 0.0F, 8, 3, 0);
        head.addChild(topGills);

        leftGills = new ModelRenderer(this, 0, 40);
        leftGills.setRotationPoint(-4.0F, 0.0F, -1.0F);
        leftGills.addBox(-3.0F, -5.0F, 0.0F, 3, 7, 0);
        head.addChild(leftGills);

        rightGills = new ModelRenderer(this, 11, 40);
        rightGills.setRotationPoint(4.0F, 0.0F, -1.0F);
        rightGills.addBox(0.0F, -5.0F, 0.0F, 3, 7, 0);
        head.addChild(rightGills);

        tail = new ModelRenderer(this, 2, 19);
        tail.setRotationPoint(0.0F, 0.0F, 5.0F);
        tail.addBox(0.0F, -3.0F, 0.0F, 0, 5, 12);
        body.addChild(tail);

        leftHindLeg = new ModelRenderer(this, 2, 13);
        leftHindLeg.setRotationPoint(-3.5F, 1.0F, 3.0F);
        leftHindLeg.addBox(-1.0F, 0.0F, 0.0F, 3, 5, 0);
        body.addChild(leftHindLeg);

        rightHindLeg = new ModelRenderer(this, 2, 13);
        rightHindLeg.setRotationPoint(3.5F, 1.0F, 3.0F);
        rightHindLeg.addBox(-2.0F, 0.0F, 0.0F, 3, 5, 0);
        body.addChild(rightHindLeg);

        leftFrontLeg = new ModelRenderer(this, 2, 13);
        leftFrontLeg.setRotationPoint(-3.5F, 1.0F, -4.0F);
        leftFrontLeg.addBox(-1.0F, 0.0F, 0.0F, 3, 5, 0);
        body.addChild(leftFrontLeg);

        rightFrontLeg = new ModelRenderer(this, 2, 13);
        rightFrontLeg.setRotationPoint(3.5F, 1.0F, -4.0F);
        rightFrontLeg.addBox(-2.0F, 0.0F, 0.0F, 3, 5, 0);
        body.addChild(rightFrontLeg);
    }

    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        setRotationAngles(f, f1, f2, f3, f4, f5, entity);
        body.render(f5);
    }

    @Override
    public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5, Entity entity) {
        head.rotateAngleY = f3 * 0.017453292F;
        head.rotateAngleX = f4 * 0.017453292F;
        tail.rotateAngleY = MathHelper.cos(f2 * 0.25F) * 0.35F;
        float leg = MathHelper.cos(f * 0.8F) * 0.6F * f1;
        leftFrontLeg.rotateAngleX = leg;
        rightHindLeg.rotateAngleX = leg;
        rightFrontLeg.rotateAngleX = -leg;
        leftHindLeg.rotateAngleX = -leg;
    }
}
