package fr.frostbreker.cavesandcliffs.client;

import fr.frostbreker.cavesandcliffs.entity.EntityGoat;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

/** The goat of 1.17. The horns are parts of their own: a kid has none. */
public class ModelGoat extends ModelBase {
    private static final float RAD = (float) Math.PI / 180.0F;
    private final ModelRenderer body;
    private final ModelRenderer head;
    private final ModelRenderer leftHorn;
    private final ModelRenderer rightHorn;
    private final ModelRenderer leftHindLeg;
    private final ModelRenderer rightHindLeg;
    private final ModelRenderer leftFrontLeg;
    private final ModelRenderer rightFrontLeg;

    public ModelGoat() {
        this.textureWidth = 64;
        this.textureHeight = 64;

        this.head = new ModelRenderer(this);
        this.head.setRotationPoint(1.0F, 14.0F, 0.0F);
        this.head.setTextureOffset(2, 61).addBox(-6.0F, -11.0F, -10.0F, 3, 2, 1);
        this.head.mirror = true;
        this.head.setTextureOffset(2, 61).addBox(2.0F, -11.0F, -10.0F, 3, 2, 1);
        this.head.setTextureOffset(23, 52).addBox(-0.5F, -3.0F, -14.0F, 0, 7, 5);
        this.head.mirror = false;

        this.leftHorn = new ModelRenderer(this, 12, 55);
        this.leftHorn.addBox(-0.01F, -16.0F, -10.0F, 2, 7, 2);
        this.head.addChild(this.leftHorn);
        this.rightHorn = new ModelRenderer(this, 12, 55);
        this.rightHorn.addBox(-2.99F, -16.0F, -10.0F, 2, 7, 2);
        this.head.addChild(this.rightHorn);

        ModelRenderer nose = new ModelRenderer(this, 34, 46);
        nose.setRotationPoint(0.0F, -8.0F, -8.0F);
        nose.addBox(-3.0F, -4.0F, -8.0F, 5, 7, 10);
        nose.rotateAngleX = 0.9599F;
        this.head.addChild(nose);

        this.body = new ModelRenderer(this, 1, 1);
        this.body.setRotationPoint(0.0F, 24.0F, 0.0F);
        this.body.addBox(-4.0F, -17.0F, -7.0F, 9, 11, 16);
        this.body.setTextureOffset(0, 28).addBox(-5.0F, -18.0F, -8.0F, 11, 14, 11);

        this.leftHindLeg = this.leg(36, 29, 1.0F, 4.0F, 4.0F, 6);
        this.rightHindLeg = this.leg(49, 29, -3.0F, 4.0F, 4.0F, 6);
        this.leftFrontLeg = this.leg(49, 2, 1.0F, -6.0F, 0.0F, 10);
        this.rightFrontLeg = this.leg(35, 2, -3.0F, -6.0F, 0.0F, 10);
    }

    private ModelRenderer leg(int u, int v, float x, float z, float top, int height) {
        ModelRenderer leg = new ModelRenderer(this, u, v);
        leg.setRotationPoint(x, 14.0F, z);
        leg.addBox(0.0F, top, 0.0F, 3, height, 3);
        return leg;
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, float scale) {
        this.setRotationAngles(limbSwing, limbSwingAmount, age, headYaw, headPitch, scale, entity);
        if (!this.isChild) {
            this.head.render(scale);
            this.renderBody(scale);
            return;
        }
        // A kid has a large head on a body of half the size.
        GlStateManager.pushMatrix();
        GlStateManager.scale(0.6F, 0.6F, 0.6F);
        GlStateManager.translate(0.0F, 19.0F * scale, scale);
        this.head.render(scale);
        GlStateManager.popMatrix();
        GlStateManager.pushMatrix();
        GlStateManager.scale(0.5F, 0.5F, 0.5F);
        GlStateManager.translate(0.0F, 24.0F * scale, 0.0F);
        this.renderBody(scale);
        GlStateManager.popMatrix();
    }

    private void renderBody(float scale) {
        this.body.render(scale);
        this.leftHindLeg.render(scale);
        this.rightHindLeg.render(scale);
        this.leftFrontLeg.render(scale);
        this.rightFrontLeg.render(scale);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, float scale, Entity entity) {
        this.leftHorn.showModel = !this.isChild;
        this.rightHorn.showModel = !this.isChild;
        this.head.rotateAngleY = headYaw * RAD;
        this.head.rotateAngleX = headPitch * RAD;
        float swing = MathHelper.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
        this.rightHindLeg.rotateAngleX = swing;
        this.leftHindLeg.rotateAngleX = -swing;
        this.rightFrontLeg.rotateAngleX = -swing;
        this.leftFrontLeg.rotateAngleX = swing;
        float ram = ((EntityGoat) entity).getRammingXHeadRot();
        if (ram != 0.0F) {
            this.head.rotateAngleX = ram;
        }
    }
}
