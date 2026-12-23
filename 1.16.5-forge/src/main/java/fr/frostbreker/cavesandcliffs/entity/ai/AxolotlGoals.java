package fr.frostbreker.cavesandcliffs.entity.ai;

import fr.frostbreker.cavesandcliffs.entity.AxolotlEntity;
import net.minecraft.entity.EntityPredicate;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.entity.ai.goal.RandomWalkingGoal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.math.BlockPos;

import java.util.EnumSet;

/** The vanilla 1.17 axolotl brain activities, as goals. */
public final class AxolotlGoals {
    private AxolotlGoals() {
    }

    /** Holds every control while the axolotl plays dead. */
    public static class PlayDead extends Goal {
        private final AxolotlEntity axolotl;

        public PlayDead(AxolotlEntity axolotl) {
            this.axolotl = axolotl;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP, Flag.TARGET));
        }

        @Override
        public boolean canUse() {
            return this.axolotl.isPlayingDead();
        }

        @Override
        public void start() {
            this.axolotl.getNavigation().stop();
            this.axolotl.setTarget(null);
        }

        @Override
        public boolean isInterruptable() {
            return false;
        }
    }

    /** Follows a player that holds a tropical fish bucket, with a pause of 100 ticks between two tries. */
    public static class Tempt extends Goal {
        private static final EntityPredicate TEMPTING = new EntityPredicate().range(10.0D).allowInvulnerable().allowSameTeam().allowNonAttackable().allowUnseeable();
        private final AxolotlEntity axolotl;
        private final double speed;
        private PlayerEntity player;
        private int calmDown;

        public Tempt(AxolotlEntity axolotl, double speed) {
            this.axolotl = axolotl;
            this.speed = speed;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (this.calmDown > 0) {
                this.calmDown--;
                return false;
            }
            this.player = this.axolotl.level.getNearestPlayer(TEMPTING, this.axolotl);
            return this.player != null && (this.axolotl.isFood(this.player.getMainHandItem()) || this.axolotl.isFood(this.player.getOffhandItem()));
        }

        @Override
        public void stop() {
            this.player = null;
            this.axolotl.getNavigation().stop();
            this.calmDown = 100;
        }

        @Override
        public void tick() {
            this.axolotl.getLookControl().setLookAt(this.player, this.axolotl.getMaxHeadYRot() + 20, this.axolotl.getMaxHeadXRot());
            if (this.axolotl.distanceToSqr(this.player) < 6.25D) {
                this.axolotl.getNavigation().stop();
            } else {
                this.axolotl.getNavigation().moveTo(this.player, this.speed);
            }
        }
    }

    public static class Attack extends MeleeAttackGoal {
        private final AxolotlEntity axolotl;
        private LivingEntity victim;

        public Attack(AxolotlEntity axolotl, double speed) {
            super(axolotl, speed, true);
            this.axolotl = axolotl;
        }

        @Override
        public boolean canUse() {
            return !this.axolotl.isInLove() && super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            return !this.axolotl.isInLove() && super.canContinueToUse();
        }

        @Override
        public void start() {
            super.start();
            this.victim = this.axolotl.getTarget();
        }

        @Override
        public void stop() {
            super.stop();
            if (this.victim != null && !this.axolotl.isPlayingDead()) {
                this.axolotl.onStopAttacking(this.victim);
            }
            this.victim = null;
        }

        @Override
        protected double getAttackReachSqr(LivingEntity target) {
            return 1.5D + target.getBbWidth() * 2.0D;
        }
    }

    /** Drowned and guardians are always prey. Fish and squids are prey once the hunting cooldown is over. */
    public static class FindTarget extends NearestAttackableTargetGoal<LivingEntity> {
        private final AxolotlEntity axolotl;

        public FindTarget(AxolotlEntity axolotl) {
            super(axolotl, LivingEntity.class, 5, true, false, null);
            this.axolotl = axolotl;
            this.targetConditions = new EntityPredicate().range(this.getFollowDistance()).selector(this::isPrey);
        }

        private boolean isPrey(LivingEntity entity) {
            return entity.isInWaterOrBubble() && (entity.getType().is(AxolotlEntity.ALWAYS_HOSTILES)
                    || this.axolotl.canHunt() && entity.getType().is(AxolotlEntity.HUNT_TARGETS));
        }

        @Override
        protected double getFollowDistance() {
            return 8.0D;
        }

        @Override
        public boolean canUse() {
            return !this.axolotl.isInLove() && !this.axolotl.isPlayingDead() && super.canUse();
        }
    }

    /** On land, walks to water within 6 blocks. */
    public static class FindWater extends Goal {
        private static final int RANGE = 6;
        private final AxolotlEntity axolotl;
        private final double speed;
        private BlockPos water;
        private int cooldown;

        public FindWater(AxolotlEntity axolotl, double speed) {
            this.axolotl = axolotl;
            this.speed = speed;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (this.axolotl.isInWaterOrBubble() || --this.cooldown > 0) {
                return false;
            }
            this.cooldown = 40;
            BlockPos here = this.axolotl.blockPosition();
            this.water = null;
            double best = Double.MAX_VALUE;
            for (BlockPos pos : BlockPos.betweenClosed(here.offset(-RANGE, -RANGE, -RANGE), here.offset(RANGE, RANGE, RANGE))) {
                double distance = pos.distSqr(here);
                if (distance < best && this.axolotl.level.getFluidState(pos).is(FluidTags.WATER)) {
                    best = distance;
                    this.water = pos.immutable();
                }
            }
            return this.water != null;
        }

        @Override
        public void start() {
            this.axolotl.getNavigation().moveTo(this.water.getX() + 0.5D, this.water.getY(), this.water.getZ() + 0.5D, this.speed);
        }

        @Override
        public boolean canContinueToUse() {
            return !this.axolotl.isInWaterOrBubble() && !this.axolotl.getNavigation().isDone();
        }
    }

    public static class Swim extends RandomSwimmingGoal {
        public Swim(AxolotlEntity axolotl, double speed) {
            super(axolotl, speed, 40);
        }

        @Override
        public boolean canUse() {
            return this.mob.isInWaterOrBubble() && super.canUse();
        }
    }

    public static class Crawl extends RandomWalkingGoal {
        public Crawl(AxolotlEntity axolotl, double speed) {
            super(axolotl, speed, 200);
        }

        @Override
        public boolean canUse() {
            return !this.mob.isInWaterOrBubble() && super.canUse();
        }
    }
}
