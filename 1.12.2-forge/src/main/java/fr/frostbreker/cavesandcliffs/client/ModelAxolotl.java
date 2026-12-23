package fr.frostbreker.cavesandcliffs.client;

import fr.frostbreker.cavesandcliffs.entity.EntityAxolotl;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

import java.util.LinkedHashMap;
import java.util.Map;

/** The axolotl of 1.17. Each axolotl keeps the angles of its last picture, so that one pose turns into the next. */
public class ModelAxolotl extends ModelBase {
    private static final float RAD = (float) Math.PI / 180.0F;
    private static final float PI = (float) Math.PI;
    private final Map<String, ModelRenderer> parts = new LinkedHashMap<>();
    private final ModelRenderer body, head, topGills, leftGills, rightGills, tail;
    private final ModelRenderer leftHindLeg, rightHindLeg, leftFrontLeg, rightFrontLeg;

    public ModelAxolotl() {
        this.textureWidth = 64;
        this.textureHeight = 64;

        this.body = new ModelRenderer(this, 0, 11);
        this.body.setRotationPoint(0.0F, 20.0F, 5.0F);
        this.body.addBox(-4.0F, -2.0F, -9.0F, 8, 4, 10);
        this.body.setTextureOffset(2, 17).addBox(0.0F, -3.0F, -8.0F, 0, 5, 9);
        this.parts.put("body", this.body);

        this.head = part("head", this.body, 0.0F, 0.0F, -9.0F);
        this.head.setTextureOffset(0, 1).addBox(-4.0F, -3.0F, -5.0F, 8, 5, 5, 0.001F);
        this.topGills = part("top_gills", this.head, 0.0F, -3.0F, -1.0F);
        this.topGills.setTextureOffset(3, 37).addBox(-4.0F, -3.0F, 0.0F, 8, 3, 0, 0.001F);
        this.leftGills = part("left_gills", this.head, -4.0F, 0.0F, -1.0F);
        this.leftGills.setTextureOffset(0, 40).addBox(-3.0F, -5.0F, 0.0F, 3, 7, 0, 0.001F);
        this.rightGills = part("right_gills", this.head, 4.0F, 0.0F, -1.0F);
        this.rightGills.setTextureOffset(11, 40).addBox(0.0F, -5.0F, 0.0F, 3, 7, 0, 0.001F);

        this.rightHindLeg = leg("right_hind_leg", -3.5F, -1.0F, -2.0F);
        this.leftHindLeg = leg("left_hind_leg", 3.5F, -1.0F, -1.0F);
        this.rightFrontLeg = leg("right_front_leg", -3.5F, -8.0F, -2.0F);
        this.leftFrontLeg = leg("left_front_leg", 3.5F, -8.0F, -1.0F);

        this.tail = part("tail", this.body, 0.0F, 0.0F, 1.0F);
        this.tail.setTextureOffset(2, 19).addBox(0.0F, -3.0F, 0.0F, 0, 5, 12);
    }

    private ModelRenderer part(String name, ModelRenderer parent, float x, float y, float z) {
        ModelRenderer part = new ModelRenderer(this);
        part.setRotationPoint(x, y, z);
        parent.addChild(part);
        this.parts.put(name, part);
        return part;
    }

    private ModelRenderer leg(String name, float x, float z, float left) {
        ModelRenderer leg = part(name, this.body, x, 1.0F, z);
        leg.setTextureOffset(2, 13).addBox(left, 0.0F, 0.0F, 3, 5, 0, 0.001F);
        return leg;
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, float scale) {
        this.setRotationAngles(limbSwing, limbSwingAmount, age, headYaw, headPitch, scale, entity);
        if (!this.isChild) {
            this.body.render(scale);
            return;
        }
        GlStateManager.pushMatrix();
        GlStateManager.scale(0.5F, 0.5F, 0.5F);
        GlStateManager.translate(0.0F, 24.0F * scale, 0.0F);
        this.body.render(scale);
        GlStateManager.popMatrix();
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, float scale, Entity entity) {
        EntityAxolotl axolotl = (EntityAxolotl) entity;
        this.restore(axolotl, headYaw, headPitch);
        if (axolotl.isPlayingDead()) {
            this.playDead(headYaw);
        } else {
            boolean moving = axolotl.motionX * axolotl.motionX + axolotl.motionZ * axolotl.motionZ > 1.0E-7D || axolotl.rotationPitch != axolotl.prevRotationPitch
                    || axolotl.rotationYaw != axolotl.prevRotationYaw || axolotl.lastTickPosX != axolotl.posX || axolotl.lastTickPosZ != axolotl.posZ;
            if (axolotl.isInWater()) {
                if (moving) {
                    this.swim(age, headPitch);
                } else {
                    this.hover(age);
                }
            } else if (axolotl.onGround) {
                if (moving) {
                    this.crawl(age, headYaw);
                } else {
                    this.lieStill(age, headYaw);
                }
            }
        }
        for (Map.Entry<String, ModelRenderer> entry : this.parts.entrySet()) {
            ModelRenderer part = entry.getValue();
            axolotl.modelRotations.put(entry.getKey(), new float[]{part.rotateAngleX, part.rotateAngleY, part.rotateAngleZ});
        }
    }

    private void restore(EntityAxolotl axolotl, float headYaw, float headPitch) {
        this.body.rotationPointX = 0.0F;
        this.head.rotationPointY = 0.0F;
        this.body.rotationPointY = 20.0F;
        for (Map.Entry<String, ModelRenderer> entry : this.parts.entrySet()) {
            float[] last = axolotl.modelRotations.get(entry.getKey());
            if (last != null) {
                rotate(entry.getValue(), last[0], last[1], last[2]);
            } else if (entry.getValue() == this.body) {
                rotate(this.body, headPitch * RAD, headYaw * RAD, 0.0F);
            } else {
                rotate(entry.getValue(), 0.0F, 0.0F, 0.0F);
            }
        }
    }

    private static void rotate(ModelRenderer part, float x, float y, float z) {
        part.rotateAngleX = x;
        part.rotateAngleY = y;
        part.rotateAngleZ = z;
    }

    private static float to(float current, float goal) {
        return to(0.05F, current, goal);
    }

    private static float to(float speed, float current, float goal) {
        return current + speed * MathHelper.wrapDegrees(goal - current);
    }

    private static void partTo(ModelRenderer part, float x, float y, float z) {
        rotate(part, to(part.rotateAngleX, x), to(part.rotateAngleY, y), to(part.rotateAngleZ, z));
    }

    private void mirrorLegs() {
        partTo(this.rightHindLeg, this.leftHindLeg.rotateAngleX, -this.leftHindLeg.rotateAngleY, -this.leftHindLeg.rotateAngleZ);
        partTo(this.rightFrontLeg, this.leftFrontLeg.rotateAngleX, -this.leftFrontLeg.rotateAngleY, -this.leftFrontLeg.rotateAngleZ);
    }

    private void bodyOnGround(float headYaw) {
        this.body.rotateAngleX = to(0.2F, this.body.rotateAngleX, 0.0F);
        this.body.rotateAngleY = to(this.body.rotateAngleY, headYaw * RAD);
        this.body.rotateAngleZ = to(this.body.rotateAngleZ, 0.0F);
    }

    private void sideGills(float left) {
        this.leftGills.rotateAngleY = to(this.leftGills.rotateAngleY, left);
        this.rightGills.rotateAngleY = to(this.rightGills.rotateAngleY, -this.leftGills.rotateAngleY);
    }

    private void lieStill(float age, float headYaw) {
        float sin = MathHelper.sin(age * 0.09F);
        float cos = MathHelper.cos(age * 0.09F);
        float breath = sin * sin - 2.0F * sin;
        partTo(this.head, -0.09F * breath, 0.0F, -0.2F);
        this.tail.rotateAngleY = to(this.tail.rotateAngleY, -0.1F + 0.1F * breath);
        this.topGills.rotateAngleX = to(this.topGills.rotateAngleX, 0.6F + 0.05F * (cos * cos - 3.0F * sin));
        this.sideGills(-this.topGills.rotateAngleX);
        partTo(this.leftHindLeg, 1.1F, 1.0F, 0.0F);
        partTo(this.leftFrontLeg, 0.8F, 2.3F, -0.5F);
        this.mirrorLegs();
        this.bodyOnGround(headYaw);
    }

    private void crawl(float age, float headYaw) {
        float cos = MathHelper.cos(age * 0.11F);
        float hind = (cos * cos - 2.0F * cos) / 5.0F;
        float front = 0.7F * cos;
        partTo(this.head, 0.0F, 0.09F * cos, 0.0F);
        this.tail.rotateAngleY = to(this.tail.rotateAngleY, this.head.rotateAngleY);
        this.topGills.rotateAngleX = to(this.topGills.rotateAngleX, 0.6F - 0.08F * (cos * cos + 2.0F * MathHelper.sin(age * 0.11F)));
        this.sideGills(-this.topGills.rotateAngleX);
        partTo(this.leftHindLeg, 0.3F * PI, 1.5F - hind, -0.1F);
        partTo(this.leftFrontLeg, 0.35F * PI, PI / 2.0F - front, 0.0F);
        partTo(this.rightHindLeg, this.leftHindLeg.rotateAngleX, -1.0F - hind, 0.0F);
        partTo(this.rightFrontLeg, this.leftFrontLeg.rotateAngleX, -PI / 2.0F - front, 0.0F);
        this.bodyOnGround(headYaw);
    }

    private void hover(float age) {
        float cos = MathHelper.cos(age * 0.075F);
        this.body.rotateAngleX = to(this.body.rotateAngleX, -0.15F + 0.075F * cos);
        this.body.rotationPointY -= MathHelper.sin(age * 0.075F) * 0.15F;
        partTo(this.head, -this.body.rotateAngleX, 0.0F, 0.0F);
        this.topGills.rotateAngleX = to(this.topGills.rotateAngleX, 0.2F * cos);
        this.sideGills(-0.3F * cos - 0.19F);
        partTo(this.leftHindLeg, 0.75F * PI - cos * 0.11F, 0.15F * PI, 0.55F * PI);
        partTo(this.leftFrontLeg, PI / 4.0F - cos * 0.2F, 0.65F * PI, 0.0F);
        this.mirrorLegs();
        this.tail.rotateAngleY = to(this.tail.rotateAngleY, 0.5F * cos);
    }

    private void swim(float age, float headPitch) {
        float phase = age * 0.33F;
        float sin = MathHelper.sin(phase);
        float cos = MathHelper.cos(phase);
        float wave = 0.13F * sin;
        this.body.rotateAngleX = to(0.1F, this.body.rotateAngleX, headPitch * RAD + wave);
        this.head.rotateAngleX = -wave * 1.8F;
        this.body.rotationPointY -= 0.45F * cos;
        this.topGills.rotateAngleX = to(this.topGills.rotateAngleX, -0.5F * sin - 0.8F);
        this.sideGills(0.3F * sin + 0.9F);
        this.tail.rotateAngleY = to(this.tail.rotateAngleY, 0.3F * MathHelper.cos(phase * 0.9F));
        partTo(this.leftHindLeg, 0.6F * PI, -0.4F * sin, PI / 2.0F);
        partTo(this.leftFrontLeg, 0.6F * PI, -0.2F * cos - 0.1F, PI / 2.0F);
        this.mirrorLegs();
        this.head.rotateAngleY = to(this.head.rotateAngleY, 0.0F);
        this.head.rotateAngleZ = to(this.head.rotateAngleZ, 0.0F);
    }

    private void playDead(float headYaw) {
        partTo(this.leftHindLeg, 0.45F * PI, 0.35F * PI, PI / 4.0F);
        partTo(this.leftFrontLeg, PI / 4.0F, 0.65F * PI, 0.0F);
        this.body.rotateAngleX = to(this.body.rotateAngleX, -0.15F);
        this.body.rotateAngleZ = to(this.body.rotateAngleZ, 0.35F);
        this.mirrorLegs();
        this.body.rotateAngleY = to(this.body.rotateAngleY, headYaw * RAD);
        partTo(this.head, 0.0F, 0.0F, 0.0F);
        this.tail.rotateAngleY = to(this.tail.rotateAngleY, 0.0F);
        partTo(this.topGills, 0.0F, 0.0F, 0.0F);
        partTo(this.leftGills, 0.0F, 0.0F, 0.0F);
        partTo(this.rightGills, 0.0F, 0.0F, 0.0F);
    }
}
