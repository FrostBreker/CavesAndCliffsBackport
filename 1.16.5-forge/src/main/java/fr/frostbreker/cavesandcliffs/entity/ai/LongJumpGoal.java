package fr.frostbreker.cavesandcliffs.entity.ai;

import fr.frostbreker.cavesandcliffs.entity.GoatEntity;
import fr.frostbreker.cavesandcliffs.init.ModSounds;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.Pose;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathNavigator;
import net.minecraft.pathfinding.WalkNodeProcessor;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

/**
 * Vanilla 1.17 goat long jump: every 30 to 60 seconds the goat looks at a block within 5 blocks that it
 * cannot walk to, crouches for 40 ticks and jumps there in one arc.
 */
public class LongJumpGoal extends Goal {
    private static final int RANGE = 5;
    private static final double MAX_VELOCITY = 1.5D;
    private static final int PREPARE_TICKS = 40;
    private static final double GRAVITY = 0.08D;

    private final GoatEntity goat;
    private final List<Jump> candidates = new ArrayList<>();
    @Nullable
    private Jump chosen;
    private Vector3d origin = Vector3d.ZERO;
    private int tries;
    private int prepareTicks;
    private int airTicks;

    public LongJumpGoal(GoatEntity goat) {
        this.goat = goat;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        return this.goat.getLongJumpCooldown() <= 0 && this.goat.isOnGround() && !this.goat.isInLove() && this.goat.getNavigation().isDone()
                && !this.goat.level.getBlockState(this.goat.blockPosition()).is(Blocks.HONEY_BLOCK);
    }

    @Override
    public boolean canContinueToUse() {
        if (this.goat.isLongJumping()) {
            return this.airTicks < 2 || !this.goat.isOnGround() && this.airTicks < 100 && !this.goat.isInWater();
        }
        return this.origin.equals(this.goat.position()) && this.tries > 0 && (this.chosen != null || !this.candidates.isEmpty());
    }

    @Override
    public void start() {
        this.chosen = null;
        this.tries = 20;
        this.prepareTicks = 0;
        this.airTicks = 0;
        this.candidates.clear();
        this.origin = this.goat.position();
        BlockPos here = this.goat.blockPosition();
        PathNavigator navigation = this.goat.getNavigation();
        for (BlockPos pos : BlockPos.betweenClosed(here.offset(-RANGE, -RANGE, -RANGE), here.offset(RANGE, RANGE, RANGE))) {
            if ((pos.getX() != here.getX() || pos.getZ() != here.getZ()) && navigation.isStableDestination(pos)
                    && this.goat.getPathfindingMalus(WalkNodeProcessor.getBlockPathTypeStatic(this.goat.level, pos.mutable())) == 0.0F) {
                Vector3d velocity = this.bestVelocity(Vector3d.atCenterOf(pos));
                if (velocity != null) {
                    this.candidates.add(new Jump(pos.immutable(), velocity, MathHelper.ceil(pos.distSqr(here))));
                }
            }
        }
    }

    @Override
    public void tick() {
        if (this.goat.isLongJumping()) {
            this.airTicks++;
        } else if (this.chosen != null) {
            this.goat.getLookControl().setLookAt(Vector3d.atCenterOf(this.chosen.target));
            if (++this.prepareTicks >= PREPARE_TICKS) {
                this.goat.yRot = this.goat.yBodyRot;
                this.goat.setLongJumping(true);
                this.goat.setDeltaMovement(this.chosen.velocity);
                this.goat.hasImpulse = true;
                this.goat.level.playSound(null, this.goat, this.goat.isScreamingGoat() ? ModSounds.GOAT_SCREAMING_LONG_JUMP.get() : ModSounds.GOAT_LONG_JUMP.get(),
                        SoundCategory.NEUTRAL, 1.0F, 1.0F);
            }
        } else {
            this.tries--;
            Jump jump = this.pickCandidate();
            if (jump != null) {
                this.goat.getLookControl().setLookAt(Vector3d.atCenterOf(jump.target));
                Path path = this.goat.getNavigation().createPath(jump.target, 0);
                // Only jump to places the goat cannot simply walk to.
                if (path == null || !path.canReach()) {
                    this.chosen = jump;
                }
            }
        }
    }

    @Override
    public void stop() {
        int next = MathHelper.nextInt(this.goat.getRandom(), 600, 1200);
        if (this.goat.isLongJumping()) {
            if (this.goat.isOnGround()) {
                this.goat.setDeltaMovement(this.goat.getDeltaMovement().scale(0.1D));
                this.goat.level.playSound(null, this.goat, ModSounds.GOAT_STEP.get(), SoundCategory.NEUTRAL, 2.0F, 1.0F);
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
        int roll = this.goat.getRandom().nextInt(total);
        for (int i = 0; i < this.candidates.size(); i++) {
            roll -= this.candidates.get(i).weight;
            if (roll < 0) return this.candidates.remove(i);
        }
        return null;
    }

    @Nullable
    private Vector3d bestVelocity(Vector3d target) {
        Vector3d best = null;
        for (int angle = 65; angle < 85; angle += 5) {
            Vector3d velocity = this.velocityForAngle(target, angle * Math.PI / 180.0D);
            if (velocity != null && (best == null || velocity.lengthSqr() < best.lengthSqr())) {
                best = velocity;
            }
        }
        return best;
    }

    /** Ballistic launch speed that reaches the target at this angle, or null when too fast or blocked. */
    @Nullable
    private Vector3d velocityForAngle(Vector3d target, double angle) {
        Vector3d from = this.goat.position();
        Vector3d flat = new Vector3d(target.x - from.x, 0.0D, target.z - from.z).normalize();
        Vector3d delta = target.subtract(flat.scale(0.5D)).subtract(from);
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
        Vector3d previous = null;
        for (int i = 1; i < steps; i++) {
            double travelled = distance * i / steps;
            double height = sin / cos * travelled - travelled * travelled * GRAVITY / (2.0D * speedSqr * cos * cos);
            Vector3d point = new Vector3d(from.x + travelled * dirX, from.y + height, from.z + travelled * dirZ);
            if (previous != null && !this.isClear(previous, point)) return null;
            previous = point;
        }
        return new Vector3d(horizontal * dirX, speed * sin, horizontal * dirZ).scale(0.95D);
    }

    private boolean isClear(Vector3d from, Vector3d to) {
        EntitySize size = this.goat.getDimensions(Pose.STANDING).scale(0.7F);
        Vector3d delta = to.subtract(from);
        double step = Math.min(size.width, size.height) * 0.9D;
        int count = MathHelper.ceil(delta.length() / Math.min(size.width, size.height));
        Vector3d direction = delta.normalize();
        Vector3d at = from;
        for (int i = 0; i < count; i++) {
            at = i == count - 1 ? to : at.add(direction.scale(step));
            if (!this.goat.level.noCollision(this.goat, size.makeBoundingBox(at))) return false;
        }
        return true;
    }

    private static final class Jump {
        final BlockPos target;
        final Vector3d velocity;
        final int weight;

        Jump(BlockPos target, Vector3d velocity, int weight) {
            this.target = target;
            this.velocity = velocity;
            this.weight = weight;
        }
    }
}
