package fr.frostbreker.cavesandcliffs.client;

import com.google.common.collect.ImmutableList;
import fr.frostbreker.cavesandcliffs.entity.AxolotlEntity;
import net.minecraft.client.renderer.entity.model.AgeableModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.util.math.MathHelper;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Vanilla 1.17 axolotl. Each entity remembers the last rotation of every part, and each frame moves
 * the parts a little towards the pose of the current activity, so that the poses blend.
 */
public class AxolotlModel extends AgeableModel<AxolotlEntity> {
    private static final float RAD = (float) Math.PI / 180.0F;
    private static final float PI = (float) Math.PI;
    private final Map<String, ModelRenderer> parts = new LinkedHashMap<>();
    private final ModelRenderer body, head, topGills, leftGills, rightGills, tail;
    private final ModelRenderer leftHindLeg, rightHindLeg, leftFrontLeg, rightFrontLeg;

    public AxolotlModel() {
        super(true, 8.0F, 3.35F);
        this.texWidth = 64;
        this.texHeight = 64;

        this.body = new ModelRenderer(this, 0, 11);
        this.body.setPos(0.0F, 20.0F, 5.0F);
        this.body.addBox(-4.0F, -2.0F, -9.0F, 8.0F, 4.0F, 10.0F);
        this.body.texOffs(2, 17).addBox(0.0F, -3.0F, -8.0F, 0.0F, 5.0F, 9.0F);
        this.parts.put("body", this.body);

        this.head = part("head", this.body, 0.0F, 0.0F, -9.0F);
        this.head.texOffs(0, 1).addBox(-4.0F, -3.0F, -5.0F, 8.0F, 5.0F, 5.0F, 0.001F);
        this.topGills = part("top_gills", this.head, 0.0F, -3.0F, -1.0F);
        this.topGills.texOffs(3, 37).addBox(-4.0F, -3.0F, 0.0F, 8.0F, 3.0F, 0.0F, 0.001F);
        this.leftGills = part("left_gills", this.head, -4.0F, 0.0F, -1.0F);
        this.leftGills.texOffs(0, 40).addBox(-3.0F, -5.0F, 0.0F, 3.0F, 7.0F, 0.0F, 0.001F);
        this.rightGills = part("right_gills", this.head, 4.0F, 0.0F, -1.0F);
        this.rightGills.texOffs(11, 40).addBox(0.0F, -5.0F, 0.0F, 3.0F, 7.0F, 0.0F, 0.001F);

        this.rightHindLeg = leg("right_hind_leg", -3.5F, -1.0F, -2.0F);
        this.leftHindLeg = leg("left_hind_leg", 3.5F, -1.0F, -1.0F);
        this.rightFrontLeg = leg("right_front_leg", -3.5F, -8.0F, -2.0F);
        this.leftFrontLeg = leg("left_front_leg", 3.5F, -8.0F, -1.0F);

        this.tail = part("tail", this.body, 0.0F, 0.0F, 1.0F);
        this.tail.texOffs(2, 19).addBox(0.0F, -3.0F, 0.0F, 0.0F, 5.0F, 12.0F);
    }

    private ModelRenderer part(String name, ModelRenderer parent, float x, float y, float z) {
        ModelRenderer part = new ModelRenderer(this);
        part.setPos(x, y, z);
        parent.addChild(part);
        this.parts.put(name, part);
        return part;
    }

    private ModelRenderer leg(String name, float x, float z, float left) {
        ModelRenderer leg = part(name, this.body, x, 1.0F, z);
        leg.texOffs(2, 13).addBox(left, 0.0F, 0.0F, 3.0F, 5.0F, 0.0F, 0.001F);
        return leg;
    }

    @Override
    protected Iterable<ModelRenderer> headParts() {
        return ImmutableList.of();
    }

    @Override
    protected Iterable<ModelRenderer> bodyParts() {
        return ImmutableList.of(this.body);
    }

    @Override
    public void setupAnim(AxolotlEntity axolotl, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
        this.restore(axolotl, headYaw, headPitch);
        if (axolotl.isPlayingDead()) {
            this.playDead(headYaw);
        } else {
            boolean moving = axolotl.getDeltaMovement().x * axolotl.getDeltaMovement().x + axolotl.getDeltaMovement().z * axolotl.getDeltaMovement().z > 1.0E-7D
                    || axolotl.xRot != axolotl.xRotO || axolotl.yRot != axolotl.yRotO || axolotl.xOld != axolotl.getX() || axolotl.zOld != axolotl.getZ();
            if (axolotl.isInWaterOrBubble()) {
                if (moving) {
                    this.swim(age, headPitch);
                } else {
                    this.hover(age);
                }
            } else if (axolotl.isOnGround()) {
                if (moving) {
                    this.crawl(age, headYaw);
                } else {
                    this.lieStill(age, headYaw);
                }
            }
        }
        for (Map.Entry<String, ModelRenderer> entry : this.parts.entrySet()) {
            ModelRenderer part = entry.getValue();
            axolotl.modelRotations.put(entry.getKey(), new float[]{part.xRot, part.yRot, part.zRot});
        }
    }

    private void restore(AxolotlEntity axolotl, float headYaw, float headPitch) {
        this.body.x = 0.0F;
        this.head.y = 0.0F;
        this.body.y = 20.0F;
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
        part.xRot = x;
        part.yRot = y;
        part.zRot = z;
    }

    private static float to(float current, float goal) {
        return to(0.05F, current, goal);
    }

    private static float to(float speed, float current, float goal) {
        return MathHelper.rotLerp(speed, current, goal);
    }

    private static void partTo(ModelRenderer part, float x, float y, float z) {
        rotate(part, to(part.xRot, x), to(part.yRot, y), to(part.zRot, z));
    }

    private void mirrorLegs() {
        partTo(this.rightHindLeg, this.leftHindLeg.xRot, -this.leftHindLeg.yRot, -this.leftHindLeg.zRot);
        partTo(this.rightFrontLeg, this.leftFrontLeg.xRot, -this.leftFrontLeg.yRot, -this.leftFrontLeg.zRot);
    }

    private void bodyOnGround(float headYaw) {
        this.body.xRot = to(0.2F, this.body.xRot, 0.0F);
        this.body.yRot = to(this.body.yRot, headYaw * RAD);
        this.body.zRot = to(this.body.zRot, 0.0F);
    }

    private void sideGills(float left) {
        this.leftGills.yRot = to(this.leftGills.yRot, left);
        this.rightGills.yRot = to(this.rightGills.yRot, -this.leftGills.yRot);
    }

    private void lieStill(float age, float headYaw) {
        float sin = MathHelper.sin(age * 0.09F);
        float cos = MathHelper.cos(age * 0.09F);
        float breath = sin * sin - 2.0F * sin;
        partTo(this.head, -0.09F * breath, 0.0F, -0.2F);
        this.tail.yRot = to(this.tail.yRot, -0.1F + 0.1F * breath);
        this.topGills.xRot = to(this.topGills.xRot, 0.6F + 0.05F * (cos * cos - 3.0F * sin));
        this.sideGills(-this.topGills.xRot);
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
        this.tail.yRot = to(this.tail.yRot, this.head.yRot);
        this.topGills.xRot = to(this.topGills.xRot, 0.6F - 0.08F * (cos * cos + 2.0F * MathHelper.sin(age * 0.11F)));
        this.sideGills(-this.topGills.xRot);
        partTo(this.leftHindLeg, 0.3F * PI, 1.5F - hind, -0.1F);
        partTo(this.leftFrontLeg, 0.35F * PI, PI / 2.0F - front, 0.0F);
        partTo(this.rightHindLeg, this.leftHindLeg.xRot, -1.0F - hind, 0.0F);
        partTo(this.rightFrontLeg, this.leftFrontLeg.xRot, -PI / 2.0F - front, 0.0F);
        this.bodyOnGround(headYaw);
    }

    private void hover(float age) {
        float cos = MathHelper.cos(age * 0.075F);
        this.body.xRot = to(this.body.xRot, -0.15F + 0.075F * cos);
        this.body.y -= MathHelper.sin(age * 0.075F) * 0.15F;
        partTo(this.head, -this.body.xRot, 0.0F, 0.0F);
        this.topGills.xRot = to(this.topGills.xRot, 0.2F * cos);
        this.sideGills(-0.3F * cos - 0.19F);
        partTo(this.leftHindLeg, 0.75F * PI - cos * 0.11F, 0.15F * PI, 0.55F * PI);
        partTo(this.leftFrontLeg, PI / 4.0F - cos * 0.2F, 0.65F * PI, 0.0F);
        this.mirrorLegs();
        this.tail.yRot = to(this.tail.yRot, 0.5F * cos);
    }

    private void swim(float age, float headPitch) {
        float phase = age * 0.33F;
        float sin = MathHelper.sin(phase);
        float cos = MathHelper.cos(phase);
        float wave = 0.13F * sin;
        this.body.xRot = to(0.1F, this.body.xRot, headPitch * RAD + wave);
        this.head.xRot = -wave * 1.8F;
        this.body.y -= 0.45F * cos;
        this.topGills.xRot = to(this.topGills.xRot, -0.5F * sin - 0.8F);
        this.sideGills(0.3F * sin + 0.9F);
        this.tail.yRot = to(this.tail.yRot, 0.3F * MathHelper.cos(phase * 0.9F));
        partTo(this.leftHindLeg, 0.6F * PI, -0.4F * sin, PI / 2.0F);
        partTo(this.leftFrontLeg, 0.6F * PI, -0.2F * cos - 0.1F, PI / 2.0F);
        this.mirrorLegs();
        this.head.yRot = to(this.head.yRot, 0.0F);
        this.head.zRot = to(this.head.zRot, 0.0F);
    }

    private void playDead(float headYaw) {
        partTo(this.leftHindLeg, 0.45F * PI, 0.35F * PI, PI / 4.0F);
        partTo(this.leftFrontLeg, PI / 4.0F, 0.65F * PI, 0.0F);
        this.body.xRot = to(this.body.xRot, -0.15F);
        this.body.zRot = to(this.body.zRot, 0.35F);
        this.mirrorLegs();
        this.body.yRot = to(this.body.yRot, headYaw * RAD);
        partTo(this.head, 0.0F, 0.0F, 0.0F);
        this.tail.yRot = to(this.tail.yRot, 0.0F);
        partTo(this.topGills, 0.0F, 0.0F, 0.0F);
        partTo(this.leftGills, 0.0F, 0.0F, 0.0F);
        partTo(this.rightGills, 0.0F, 0.0F, 0.0F);
    }
}
