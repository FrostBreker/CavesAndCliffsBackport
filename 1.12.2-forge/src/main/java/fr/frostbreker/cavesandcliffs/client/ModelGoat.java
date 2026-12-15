package fr.frostbreker.cavesandcliffs.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

/** Official vanilla 1.17 GoatModel geometry and UV mapping for goat.png (64x64). */
public class ModelGoat extends ModelBase {
    private final ModelRenderer body, head, nose, leg0, leg1, leg2, leg3;

    public ModelGoat() {
        textureWidth = 64;
        textureHeight = 64;

        body = new ModelRenderer(this, 1, 1);
        body.setRotationPoint(0.0F, 24.0F, 0.0F);
        body.addBox(-4.0F, -17.0F, -7.0F, 9, 11, 16);
        body.setTextureOffset(0, 28).addBox(-5.0F, -18.0F, -8.0F, 10, 11, 14);

        head = new ModelRenderer(this);
        head.setRotationPoint(1.0F, 14.0F, 0.0F);
        head.setTextureOffset(2, 61).addBox(-6.0F, -11.0F, -10.0F, 3, 2, 1);
        head.setTextureOffset(2, 61).addBox(2.0F, -11.0F, -10.0F, 3, 2, 1);
        head.setTextureOffset(23, 52).addBox(-0.5F, -3.0F, -14.0F, 0, 7, 5);
        head.setTextureOffset(12, 55).addBox(-0.01F, -16.0F, -10.0F, 2, 7, 2);
        head.setTextureOffset(12, 55).addBox(-2.99F, -16.0F, -10.0F, 2, 7, 2);

        nose = new ModelRenderer(this, 34, 46);
        nose.setRotationPoint(0.0F, -8.0F, -8.0F);
        nose.addBox(-3.0F, -4.0F, -8.0F, 5, 7, 10);
        nose.rotateAngleX = 0.9599F;
        head.addChild(nose);

        leg0 = new ModelRenderer(this, 36, 29);
        leg0.setRotationPoint(1.0F, 14.0F, 4.0F);
        leg0.addBox(0.0F, 4.0F, 0.0F, 3, 6, 3);

        leg1 = new ModelRenderer(this, 49, 29);
        leg1.setRotationPoint(-3.0F, 14.0F, 4.0F);
        leg1.addBox(0.0F, 4.0F, 0.0F, 3, 6, 3);

        leg2 = new ModelRenderer(this, 49, 2);
        leg2.setRotationPoint(1.0F, 14.0F, -6.0F);
        leg2.addBox(0.0F, 0.0F, 0.0F, 3, 10, 3);

        leg3 = new ModelRenderer(this, 35, 2);
        leg3.setRotationPoint(-3.0F, 14.0F, -6.0F);
        leg3.addBox(0.0F, 0.0F, 0.0F, 3, 10, 3);
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale, entity);
        body.render(scale);
        head.render(scale);
        leg0.render(scale);
        leg1.render(scale);
        leg2.render(scale);
        leg3.render(scale);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor, Entity entity) {
        head.rotateAngleY = netHeadYaw * 0.017453292F;
        head.rotateAngleX = headPitch * 0.017453292F;
        float swing = MathHelper.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
        leg0.rotateAngleX = swing;
        leg1.rotateAngleX = -swing;
        leg2.rotateAngleX = -swing;
        leg3.rotateAngleX = swing;
    }
}
