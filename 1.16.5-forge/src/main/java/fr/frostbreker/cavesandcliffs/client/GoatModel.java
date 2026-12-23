package fr.frostbreker.cavesandcliffs.client;

import com.google.common.collect.ImmutableList;
import fr.frostbreker.cavesandcliffs.entity.GoatEntity;
import net.minecraft.client.renderer.entity.model.AgeableModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.util.math.MathHelper;

/** Vanilla 1.17 goat geometry for goat.png (64x64). Kids have a big head and no horns. */
public class GoatModel extends AgeableModel<GoatEntity> {
    private static final float RAD = (float) Math.PI / 180.0F;
    private final ModelRenderer body;
    private final ModelRenderer head;
    private final ModelRenderer leftHorn;
    private final ModelRenderer rightHorn;
    private final ModelRenderer leftHindLeg;
    private final ModelRenderer rightHindLeg;
    private final ModelRenderer leftFrontLeg;
    private final ModelRenderer rightFrontLeg;

    public GoatModel() {
        super(true, 19.0F, 1.0F, 2.5F, 2.0F, 24.0F);
        this.texWidth = 64;
        this.texHeight = 64;

        this.head = new ModelRenderer(this);
        this.head.setPos(1.0F, 14.0F, 0.0F);
        this.head.texOffs(2, 61).addBox(-6.0F, -11.0F, -10.0F, 3.0F, 2.0F, 1.0F);
        this.head.mirror = true;
        this.head.texOffs(2, 61).addBox(2.0F, -11.0F, -10.0F, 3.0F, 2.0F, 1.0F);
        this.head.texOffs(23, 52).addBox(-0.5F, -3.0F, -14.0F, 0.0F, 7.0F, 5.0F);
        this.head.mirror = false;

        this.leftHorn = new ModelRenderer(this, 12, 55);
        this.leftHorn.addBox(-0.01F, -16.0F, -10.0F, 2.0F, 7.0F, 2.0F);
        this.head.addChild(this.leftHorn);
        this.rightHorn = new ModelRenderer(this, 12, 55);
        this.rightHorn.addBox(-2.99F, -16.0F, -10.0F, 2.0F, 7.0F, 2.0F);
        this.head.addChild(this.rightHorn);

        ModelRenderer nose = new ModelRenderer(this, 34, 46);
        nose.setPos(0.0F, -8.0F, -8.0F);
        nose.addBox(-3.0F, -4.0F, -8.0F, 5.0F, 7.0F, 10.0F);
        nose.xRot = 0.9599F;
        this.head.addChild(nose);

        this.body = new ModelRenderer(this, 1, 1);
        this.body.setPos(0.0F, 24.0F, 0.0F);
        this.body.addBox(-4.0F, -17.0F, -7.0F, 9.0F, 11.0F, 16.0F);
        this.body.texOffs(0, 28).addBox(-5.0F, -18.0F, -8.0F, 11.0F, 14.0F, 11.0F);

        this.leftHindLeg = leg(36, 29, 1.0F, 4.0F, 4.0F, 6.0F);
        this.rightHindLeg = leg(49, 29, -3.0F, 4.0F, 4.0F, 6.0F);
        this.leftFrontLeg = leg(49, 2, 1.0F, -6.0F, 0.0F, 10.0F);
        this.rightFrontLeg = leg(35, 2, -3.0F, -6.0F, 0.0F, 10.0F);
    }

    private ModelRenderer leg(int u, int v, float x, float z, float top, float height) {
        ModelRenderer leg = new ModelRenderer(this, u, v);
        leg.setPos(x, 14.0F, z);
        leg.addBox(0.0F, top, 0.0F, 3.0F, height, 3.0F);
        return leg;
    }

    @Override
    protected Iterable<ModelRenderer> headParts() {
        return ImmutableList.of(this.head);
    }

    @Override
    protected Iterable<ModelRenderer> bodyParts() {
        return ImmutableList.of(this.body, this.leftHindLeg, this.rightHindLeg, this.leftFrontLeg, this.rightFrontLeg);
    }

    @Override
    public void setupAnim(GoatEntity goat, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
        this.leftHorn.visible = !goat.isBaby();
        this.rightHorn.visible = !goat.isBaby();
        this.head.yRot = headYaw * RAD;
        this.head.xRot = headPitch * RAD;
        float swing = MathHelper.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
        this.rightHindLeg.xRot = swing;
        this.leftHindLeg.xRot = -swing;
        this.rightFrontLeg.xRot = -swing;
        this.leftFrontLeg.xRot = swing;
        float ram = goat.getRammingXHeadRot();
        if (ram != 0.0F) {
            this.head.xRot = ram;
        }
    }
}
