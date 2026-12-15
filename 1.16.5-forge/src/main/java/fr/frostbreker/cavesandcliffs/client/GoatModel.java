package fr.frostbreker.cavesandcliffs.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import fr.frostbreker.cavesandcliffs.entity.GoatEntity;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.util.math.MathHelper;

/** Official vanilla 1.17 GoatModel geometry and UV mapping for goat.png (64x64). */
public class GoatModel extends EntityModel<GoatEntity> {
    private final ModelRenderer body, head, nose, leg0, leg1, leg2, leg3;

    public GoatModel() {
        texWidth = 64;
        texHeight = 64;

        body = new ModelRenderer(this, 1, 1);
        body.setPos(0.0F, 24.0F, 0.0F);
        body.addBox(-4.0F, -17.0F, -7.0F, 9.0F, 11.0F, 16.0F);
        body.texOffs(0, 28).addBox(-5.0F, -18.0F, -8.0F, 10.0F, 11.0F, 14.0F);

        head = new ModelRenderer(this);
        head.setPos(1.0F, 14.0F, 0.0F);
        // Ears
        head.texOffs(2, 61).addBox(-6.0F, -11.0F, -10.0F, 3.0F, 2.0F, 1.0F);
        head.mirror = true;
        head.texOffs(2, 61).addBox(2.0F, -11.0F, -10.0F, 3.0F, 2.0F, 1.0F);
        head.mirror = false;
        // Goatee (beard)
        head.texOffs(23, 52).addBox(-0.5F, -3.0F, -14.0F, 0.0F, 7.0F, 5.0F);
        // Left & right horns
        head.texOffs(12, 55).addBox(-0.01F, -16.0F, -10.0F, 2.0F, 7.0F, 2.0F);
        head.texOffs(12, 55).addBox(-2.99F, -16.0F, -10.0F, 2.0F, 7.0F, 2.0F);

        // Angled head/nose box (vanilla 55 deg = 0.9599 rad)
        nose = new ModelRenderer(this, 34, 46);
        nose.setPos(0.0F, -8.0F, -8.0F);
        nose.addBox(-3.0F, -4.0F, -8.0F, 5.0F, 7.0F, 10.0F);
        nose.xRot = 0.9599F;
        head.addChild(nose);

        leg0 = new ModelRenderer(this, 36, 29);
        leg0.setPos(1.0F, 14.0F, 4.0F);
        leg0.addBox(0.0F, 4.0F, 0.0F, 3.0F, 6.0F, 3.0F);

        leg1 = new ModelRenderer(this, 49, 29);
        leg1.setPos(-3.0F, 14.0F, 4.0F);
        leg1.addBox(0.0F, 4.0F, 0.0F, 3.0F, 6.0F, 3.0F);

        leg2 = new ModelRenderer(this, 49, 2);
        leg2.setPos(1.0F, 14.0F, -6.0F);
        leg2.addBox(0.0F, 0.0F, 0.0F, 3.0F, 10.0F, 3.0F);

        leg3 = new ModelRenderer(this, 35, 2);
        leg3.setPos(-3.0F, 14.0F, -6.0F);
        leg3.addBox(0.0F, 0.0F, 0.0F, 3.0F, 10.0F, 3.0F);
    }

    @Override
    public void setupAnim(GoatEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        head.yRot = netHeadYaw * ((float) Math.PI / 180F);
        head.xRot = headPitch * ((float) Math.PI / 180F);
        float swing = MathHelper.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
        leg0.xRot = swing;
        leg1.xRot = -swing;
        leg2.xRot = -swing;
        leg3.xRot = swing;
    }

    @Override
    public void renderToBuffer(MatrixStack ms, IVertexBuilder vb, int light, int overlay, float r, float g, float b, float a) {
        body.render(ms, vb, light, overlay, r, g, b, a);
        head.render(ms, vb, light, overlay, r, g, b, a);
        leg0.render(ms, vb, light, overlay, r, g, b, a);
        leg1.render(ms, vb, light, overlay, r, g, b, a);
        leg2.render(ms, vb, light, overlay, r, g, b, a);
        leg3.render(ms, vb, light, overlay, r, g, b, a);
    }
}
