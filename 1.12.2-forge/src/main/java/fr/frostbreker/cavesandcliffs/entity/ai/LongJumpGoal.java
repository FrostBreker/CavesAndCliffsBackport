package fr.frostbreker.cavesandcliffs.entity.ai;

import fr.frostbreker.cavesandcliffs.entity.EntityGoat;
import fr.frostbreker.cavesandcliffs.init.ModSounds;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/** Vanilla 1.17 long jump: a random place within 5 blocks, a wait of 40 ticks and a ballistic flight. */
public class LongJumpGoal extends EntityAIBase {
    private static final int RANGE = 5;
    private static final double MAX_VELOCITY = 1.5D;
    private static final int PREPARE_TICKS = 40;
    private static final double GRAVITY = 0.08D;

    private final EntityGoat goat;
    private final List<Jump> candidates = new ArrayList<>();
    @Nullable
    private Jump chosen;
    private Vec3d origin = Vec3d.ZERO;
    private int tries;
    private int prepareTicks;
    private int airTicks;

    public LongJumpGoal(EntityGoat goat) {
        this.goat = goat;
        this.setMutexBits(7);
    }

    @Override
    public boolean shouldExecute() {
        return this.goat.getLongJumpCooldown() <= 0 && this.goat.onGround && !this.goat.isInLove() && this.goat.getNavigator().noPath();
    }

    @Override
    public boolean shouldContinueExecuting() {
        if (this.goat.isLongJumping()) {
            return this.airTicks < 2 || !this.goat.onGround && this.airTicks < 100 && !this.goat.isInWater();
        }
        return this.origin.squareDistanceTo(this.goat.getPositionVector()) < 1.0E-4D && this.tries > 0 && (this.chosen != null || !this.candidates.isEmpty());
    }

    @Override
    public void startExecuting() {
        this.chosen = null;
        this.tries = 20;
        this.prepareTicks = 0;
        this.airTicks = 0;
        this.candidates.clear();
        this.origin = this.goat.getPositionVector();
        BlockPos here = new BlockPos(this.goat);
        for (BlockPos pos : BlockPos.getAllInBox(here.add(-RANGE, -RANGE, -RANGE), here.add(RANGE, RANGE, RANGE))) {
            if ((pos.getX() != here.getX() || pos.getZ() != here.getZ()) && RamGoal.isWalkable(this.goat, pos)) {
                Vec3d velocity = this.bestVelocity(new Vec3d(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D));
                if (velocity != null) {
                    this.candidates.add(new Jump(pos, velocity, MathHelper.ceil(pos.distanceSq(here))));
                }
            }
        }
    }

    private void lookAt(BlockPos pos) {
        this.goat.getLookHelper().setLookPosition(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, this.goat.getHorizontalFaceSpeed(), this.goat.getVerticalFaceSpeed());
    }

    @Override
    public void updateTask() {
        if (this.goat.isLongJumping()) {
            this.airTicks++;
        } else if (this.chosen != null) {
            this.lookAt(this.chosen.target);
            if (++this.prepareTicks >= PREPARE_TICKS) {
                this.goat.rotationYaw = this.goat.renderYawOffset;
                this.goat.setLongJumping(true);
                this.goat.motionX = this.chosen.velocity.x;
                this.goat.motionY = this.chosen.velocity.y;
                this.goat.motionZ = this.chosen.velocity.z;
                this.goat.isAirBorne = true;
                this.goat.world.playSound(null, this.goat.posX, this.goat.posY, this.goat.posZ, this.goat.pick(ModSounds.GOAT_LONG_JUMP, ModSounds.GOAT_SCREAMING_LONG_JUMP),
                        SoundCategory.NEUTRAL, 1.0F, 1.0F);
            }
        } else {
            this.tries--;
            Jump jump = this.pickCandidate();
            if (jump != null) {
                this.lookAt(jump.target);
                PathNavigate navigator = this.goat.getNavigator();
                Path path = navigator.getPathToPos(jump.target);
                // Only jump to places the goat cannot simply walk to.
                if (!RamGoal.reaches(path, jump.target)) {
                    this.chosen = jump;
                }
            }
        }
    }

    @Override
    public void resetTask() {
        int next = MathHelper.getInt(this.goat.getRNG(), 600, 1200);
        if (this.goat.isLongJumping()) {
            if (this.goat.onGround) {
                this.goat.motionX *= 0.1D;
                this.goat.motionY *= 0.1D;
                this.goat.motionZ *= 0.1D;
                this.goat.world.playSound(null, this.goat.posX, this.goat.posY, this.goat.posZ, ModSounds.GOAT_STEP, SoundCategory.NEUTRAL, 2.0F, 1.0F);
            }
            this.goat.setLongJumping(false);
            this.goat.setLongJumpCooldown(next);
        } else {
            this.goat.setLongJumpCooldown(next / 2);
        }
        this.candidates.clear();
        this.chosen = null;
    }

    /** Takes a random candidate out of the list, weighted by its squared distance. */
    @Nullable
    private Jump pickCandidate() {
        int total = 0;
        for (Jump jump : this.candidates) total += jump.weight;
        if (total <= 0) return null;
        int roll = this.goat.getRNG().nextInt(total);
        for (int i = 0; i < this.candidates.size(); i++) {
            roll -= this.candidates.get(i).weight;
            if (roll < 0) return this.candidates.remove(i);
        }
        return null;
    }

    @Nullable
    private Vec3d bestVelocity(Vec3d target) {
        Vec3d best = null;
        for (int angle = 65; angle < 85; angle += 5) {
            Vec3d velocity = this.velocityForAngle(target, angle * Math.PI / 180.0D);
            if (velocity != null && (best == null || velocity.lengthSquared() < best.lengthSquared())) {
                best = velocity;
            }
        }
        return best;
    }

    /** Ballistic launch speed that reaches the target at this angle, or null when too fast or blocked. */
    @Nullable
    private Vec3d velocityForAngle(Vec3d target, double angle) {
        Vec3d from = this.goat.getPositionVector();
        Vec3d flat = new Vec3d(target.x - from.x, 0.0D, target.z - from.z).normalize();
        Vec3d delta = target.subtract(flat.scale(0.5D)).subtract(from);
        double distance = Math.sqrt(delta.x * delta.x + delta.z * delta.z);
        double sin = Math.sin(angle);
        double cos = Math.cos(angle);
        double speedSqr = distance * distance * GRAVITY / (distance * Math.sin(2.0D * angle) - 2.0D * delta.y * cos * cos);
        if (!(speedSqr >= 0.0D)) return null;
        double speed = Math.sqrt(speedSqr);
        if (speed > MAX_VELOCITY) return null;
        double dirX = delta.x / distance;
        double dirZ = delta.z / distance;
        double horizontal = speed * cos;
        int steps = MathHelper.ceil(distance / horizontal) * 2;
        Vec3d previous = null;
        for (int i = 1; i < steps; i++) {
            double travelled = distance * i / steps;
            double height = sin / cos * travelled - travelled * travelled * GRAVITY / (2.0D * speedSqr * cos * cos);
            Vec3d point = new Vec3d(from.x + travelled * dirX, from.y + height, from.z + travelled * dirZ);
            if (previous != null && !this.isClear(previous, point)) return null;
            previous = point;
        }
        return new Vec3d(horizontal * dirX, speed * sin, horizontal * dirZ).scale(0.95D);
    }

    private boolean isClear(Vec3d from, Vec3d to) {
        double width = this.goat.width * 0.7D;
        double height = this.goat.height * 0.7D;
        Vec3d delta = to.subtract(from);
        double step = Math.min(width, height) * 0.9D;
        int count = MathHelper.ceil(delta.length() / Math.min(width, height));
        Vec3d direction = delta.normalize();
        Vec3d at = from;
        for (int i = 0; i < count; i++) {
            at = i == count - 1 ? to : at.add(direction.scale(step));
            AxisAlignedBB box = new AxisAlignedBB(at.x - width / 2.0D, at.y, at.z - width / 2.0D, at.x + width / 2.0D, at.y + height, at.z + width / 2.0D);
            if (!this.goat.world.getCollisionBoxes(this.goat, box).isEmpty()) return false;
        }
        return true;
    }

    private static final class Jump {
        final BlockPos target;
        final Vec3d velocity;
        final int weight;

        Jump(BlockPos target, Vec3d velocity, int weight) {
            this.target = target;
            this.velocity = velocity;
            this.weight = weight;
        }
    }
}
