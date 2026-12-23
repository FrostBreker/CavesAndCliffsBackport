package fr.frostbreker.cavesandcliffs.entity.ai;

import fr.frostbreker.cavesandcliffs.entity.GoatEntity;
import fr.frostbreker.cavesandcliffs.init.ModSounds;
import net.minecraft.entity.EntityPredicate;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathNavigator;
import net.minecraft.pathfinding.WalkNodeProcessor;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Direction;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.Difficulty;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;

/**
 * Vanilla 1.17 goat ram. The goat walks to a spot 4 to 7 blocks away in a straight line from a still
 * target, lowers its head for 20 ticks, then charges.
 */
public class RamGoal extends Goal {
    private static final int MIN_DISTANCE = 4;
    private static final int MAX_DISTANCE = 7;
    private static final int PREPARE_TICKS = 20;
    private static final int PREPARE_TIMEOUT = 160;
    private static final int RAM_TIMEOUT = 200;

    private final GoatEntity goat;
    private final EntityPredicate targeting;
    private LivingEntity target;
    private BlockPos start;
    private BlockPos targetPos;
    private int ticks;
    private int readyTicks;
    @Nullable
    private Vector3d ramTarget;
    private Vector3d ramDirection = Vector3d.ZERO;
    private boolean finished;

    public RamGoal(GoatEntity goat) {
        this.goat = goat;
        this.targeting = new EntityPredicate().selector(this::canRam);
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    private boolean canRam(LivingEntity entity) {
        if (entity instanceof GoatEntity || !entity.level.getWorldBorder().isWithinBounds(entity.getBoundingBox())) {
            return false;
        }
        return !(entity instanceof PlayerEntity) || !((PlayerEntity) entity).abilities.invulnerable && entity.level.getDifficulty() != Difficulty.PEACEFUL;
    }

    private int minCooldown() {
        return this.goat.isScreamingGoat() ? 100 : 600;
    }

    private int maxCooldown() {
        return this.goat.isScreamingGoat() ? 300 : 6000;
    }

    @Override
    public boolean canUse() {
        if (this.goat.getRamCooldown() > 0 || this.goat.isInLove() || this.goat.isLongJumping() || !this.goat.isOnGround()) {
            return false;
        }
        List<LivingEntity> near = this.goat.level.getEntitiesOfClass(LivingEntity.class, this.goat.getBoundingBox().inflate(16.0D), e -> this.targeting.test(this.goat, e));
        near.stream().min(Comparator.comparingDouble(this.goat::distanceToSqr)).ifPresent(this::chooseStart);
        if (this.start == null) {
            this.goat.setRamCooldown(this.minCooldown());
            return false;
        }
        return true;
    }

    @Override
    public void start() {
        this.ticks = 0;
        this.finished = false;
        this.ramTarget = null;
    }

    @Override
    public boolean canContinueToUse() {
        if (this.finished || this.goat.isInLove()) return false;
        if (this.ramTarget != null) return this.ticks < RAM_TIMEOUT;
        return this.start != null && this.target.isAlive() && this.ticks < PREPARE_TIMEOUT;
    }

    @Override
    public void stop() {
        if (!this.finished) {
            this.goat.setRamCooldown(this.minCooldown());
        }
        this.goat.setLoweringHead(false);
        this.goat.getNavigation().stop();
        this.start = null;
        this.target = null;
        this.ramTarget = null;
    }

    @Override
    public void tick() {
        this.ticks++;
        if (this.ramTarget == null) {
            this.tickPrepare();
        } else {
            this.tickRam();
        }
    }

    private void tickPrepare() {
        if (!this.target.blockPosition().equals(this.targetPos)) {
            this.goat.setLoweringHead(false);
            this.goat.getNavigation().stop();
            this.chooseStart(this.target);
            return;
        }
        this.goat.getLookControl().setLookAt(this.target, 30.0F, 30.0F);
        if (!this.goat.blockPosition().equals(this.start)) {
            this.goat.getNavigation().moveTo(this.goat.getNavigation().createPath(this.start, 0), 1.25D);
            return;
        }
        if (this.readyTicks == 0) {
            this.goat.setLoweringHead(true);
        }
        if (this.readyTicks++ >= PREPARE_TICKS) {
            this.ramTarget = edgeOfBlock(this.start, this.targetPos);
            this.ramDirection = new Vector3d(this.start.getX() - this.ramTarget.x, 0.0D, this.start.getZ() - this.ramTarget.z).normalize();
            this.goat.level.playSound(null, this.goat, this.goat.isScreamingGoat() ? ModSounds.GOAT_SCREAMING_PREPARE_RAM.get() : ModSounds.GOAT_PREPARE_RAM.get(),
                    SoundCategory.HOSTILE, 1.0F, this.goat.isBaby() ? 1.5F : 1.0F);
            this.goat.getNavigation().moveTo(this.ramTarget.x, this.ramTarget.y, this.ramTarget.z, 3.0D);
            this.ticks = 0;
        }
    }

    private void tickRam() {
        List<LivingEntity> hit = this.goat.level.getEntitiesOfClass(LivingEntity.class, this.goat.getBoundingBox(), e -> this.targeting.test(this.goat, e));
        if (!hit.isEmpty()) {
            LivingEntity victim = hit.get(0);
            DamageSource source = DamageSource.mobAttack(this.goat);
            boolean blocked = ((fr.frostbreker.cavesandcliffs.mixin.LivingEntityInvoker) victim).cavesandcliffs$isDamageSourceBlocked(source);
            LivingEntity previousAttacker = victim.getLastHurtByMob();
            victim.hurt(source, (float) this.goat.getAttributeValue(Attributes.ATTACK_DAMAGE));
            // A ram does not make its victim angry at the goat.
            victim.setLastHurtByMob(previousAttacker);
            int speed = this.goat.hasEffect(Effects.MOVEMENT_SPEED) ? this.goat.getEffect(Effects.MOVEMENT_SPEED).getAmplifier() + 1 : 0;
            int slow = this.goat.hasEffect(Effects.MOVEMENT_SLOWDOWN) ? this.goat.getEffect(Effects.MOVEMENT_SLOWDOWN).getAmplifier() + 1 : 0;
            float force = MathHelper.clamp(this.goat.getSpeed() * 1.65F, 0.2F, 3.0F) + 0.25F * (speed - slow);
            victim.knockback((blocked ? 0.5F : 1.0F) * force * (this.goat.isBaby() ? 1.0F : 2.5F), this.ramDirection.x, this.ramDirection.z);
            this.finishRam();
            this.goat.level.playSound(null, this.goat, this.goat.isScreamingGoat() ? ModSounds.GOAT_SCREAMING_RAM_IMPACT.get() : ModSounds.GOAT_RAM_IMPACT.get(),
                    SoundCategory.HOSTILE, 1.0F, 1.0F);
        } else if (this.goat.getNavigation().isDone() || this.goat.position().distanceTo(this.ramTarget) < 0.25D) {
            this.finishRam();
        }
    }

    private void finishRam() {
        this.finished = true;
        this.goat.setRamCooldown(MathHelper.nextInt(this.goat.getRandom(), this.minCooldown(), this.maxCooldown()));
    }

    private static Vector3d edgeOfBlock(BlockPos from, BlockPos to) {
        double dx = 0.5D * Integer.signum(to.getX() - from.getX());
        double dz = 0.5D * Integer.signum(to.getZ() - from.getZ());
        return Vector3d.atBottomCenterOf(to).add(dx, 0.0D, dz);
    }

    private void chooseStart(LivingEntity victim) {
        this.readyTicks = 0;
        this.target = victim;
        this.targetPos = victim.blockPosition();
        this.start = this.findStart(this.targetPos);
    }

    @Nullable
    private BlockPos findStart(BlockPos around) {
        if (!this.isWalkable(around)) {
            return null;
        }
        List<BlockPos> candidates = new ArrayList<>();
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            BlockPos end = around;
            for (int i = 0; i < MAX_DISTANCE && this.isWalkable(end.relative(dir)); i++) {
                end = end.relative(dir);
            }
            if (end.distManhattan(around) >= MIN_DISTANCE) {
                candidates.add(end);
            }
        }
        BlockPos here = this.goat.blockPosition();
        candidates.sort(Comparator.comparingDouble(here::distSqr));
        PathNavigator navigation = this.goat.getNavigation();
        for (BlockPos candidate : candidates) {
            Path path = navigation.createPath(candidate, 0);
            if (path != null && path.canReach()) {
                return candidate;
            }
        }
        return null;
    }

    private boolean isWalkable(BlockPos pos) {
        return this.goat.getNavigation().isStableDestination(pos)
                && this.goat.getPathfindingMalus(WalkNodeProcessor.getBlockPathTypeStatic(this.goat.level, pos.mutable())) == 0.0F;
    }
}
