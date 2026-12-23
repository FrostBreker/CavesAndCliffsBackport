package fr.frostbreker.cavesandcliffs.entity.ai;

import fr.frostbreker.cavesandcliffs.entity.EntityAxolotl;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIAttackMelee;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.monster.EntityGuardian;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EntitySelectors;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

/** What an axolotl does. Every speed is the vanilla one. */
public final class AxolotlGoals {
    private static final int MOVE = 1;
    private static final int LOOK = 2;
    private static final int JUMP = 4;

    private AxolotlGoals() {
    }

    /** Holds every control while the axolotl plays dead. */
    public static class PlayDead extends EntityAIBase {
        private final EntityAxolotl axolotl;

        public PlayDead(EntityAxolotl axolotl) {
            this.axolotl = axolotl;
            this.setMutexBits(MOVE | LOOK | JUMP);
        }

        @Override
        public boolean shouldExecute() {
            return this.axolotl.isPlayingDead();
        }

        @Override
        public void startExecuting() {
            this.axolotl.getNavigator().clearPath();
            this.axolotl.setAttackTarget(null);
        }

        @Override
        public boolean isInterruptible() {
            return false;
        }
    }

    /** Follows a player that holds a tropical fish, with a pause of 100 ticks between two tries. */
    public static class Tempt extends EntityAIBase {
        private final EntityAxolotl axolotl;
        private final double speed;
        private EntityPlayer player;
        private int calmDown;

        public Tempt(EntityAxolotl axolotl, double speed) {
            this.axolotl = axolotl;
            this.speed = speed;
            this.setMutexBits(MOVE | LOOK);
        }

        private boolean isTempting() {
            this.player = this.axolotl.world.getClosestPlayer(this.axolotl.posX, this.axolotl.posY, this.axolotl.posZ, 10.0D, EntitySelectors.NOT_SPECTATING::apply);
            return this.player != null && (this.axolotl.isBreedingItem(this.player.getHeldItemMainhand()) || this.axolotl.isBreedingItem(this.player.getHeldItemOffhand()));
        }

        @Override
        public boolean shouldExecute() {
            if (this.calmDown > 0) {
                this.calmDown--;
                return false;
            }
            return this.isTempting();
        }

        @Override
        public boolean shouldContinueExecuting() {
            return this.isTempting();
        }

        @Override
        public void resetTask() {
            this.player = null;
            this.axolotl.getNavigator().clearPath();
            this.calmDown = 100;
        }

        @Override
        public void updateTask() {
            this.axolotl.getLookHelper().setLookPositionWithEntity(this.player, this.axolotl.getHorizontalFaceSpeed() + 20, this.axolotl.getVerticalFaceSpeed());
            if (this.axolotl.getDistanceSq(this.player) < 6.25D) {
                this.axolotl.getNavigator().clearPath();
            } else {
                this.axolotl.getNavigator().tryMoveToEntityLiving(this.player, this.speed);
            }
        }
    }

    public static class Attack extends EntityAIAttackMelee {
        private final EntityAxolotl axolotl;
        private EntityLivingBase victim;

        public Attack(EntityAxolotl axolotl, double speed) {
            super(axolotl, speed, true);
            this.axolotl = axolotl;
        }

        @Override
        public boolean shouldExecute() {
            return !this.axolotl.isInLove() && super.shouldExecute();
        }

        @Override
        public boolean shouldContinueExecuting() {
            return !this.axolotl.isInLove() && super.shouldContinueExecuting();
        }

        @Override
        public void startExecuting() {
            super.startExecuting();
            this.victim = this.axolotl.getAttackTarget();
        }

        @Override
        public void resetTask() {
            super.resetTask();
            if (this.victim != null && !this.axolotl.isPlayingDead()) {
                this.axolotl.onStopAttacking(this.victim);
            }
            this.victim = null;
        }

        @Override
        protected double getAttackReachSqr(EntityLivingBase target) {
            return 1.5D + target.width * 2.0D;
        }
    }

    /** Guardians are always prey. Squids are prey once the hunting cooldown is over. The water mobs of other mods count by their vanilla names. */
    public static class FindTarget extends EntityAINearestAttackableTarget<EntityLivingBase> {
        private static final Set<String> ALWAYS_HOSTILES = new HashSet<>(Arrays.asList("drowned", "guardian", "elder_guardian"));
        private static final Set<String> HUNT_TARGETS = new HashSet<>(Arrays.asList("tropical_fish", "pufferfish", "salmon", "cod", "squid", "glow_squid", "tadpole"));
        private final EntityAxolotl axolotl;

        public FindTarget(EntityAxolotl axolotl) {
            super(axolotl, EntityLivingBase.class, 5, true, false, entity -> isPrey(axolotl, entity));
            this.axolotl = axolotl;
        }

        private static boolean isPrey(EntityAxolotl axolotl, EntityLivingBase entity) {
            if (!entity.isInWater()) {
                return false;
            }
            ResourceLocation id = EntityList.getKey(entity);
            String name = id == null ? "" : id.getPath();
            return entity instanceof EntityGuardian || ALWAYS_HOSTILES.contains(name)
                    || axolotl.canHunt() && (entity instanceof EntitySquid || HUNT_TARGETS.contains(name));
        }

        @Override
        protected double getTargetDistance() {
            return 8.0D;
        }

        @Override
        public boolean shouldExecute() {
            return !this.axolotl.isInLove() && !this.axolotl.isPlayingDead() && super.shouldExecute();
        }
    }

    /** On land, walks to water within 6 blocks. */
    public static class FindWater extends EntityAIBase {
        private static final int RANGE = 6;
        private final EntityAxolotl axolotl;
        private final double speed;
        private BlockPos water;
        private int cooldown;

        public FindWater(EntityAxolotl axolotl, double speed) {
            this.axolotl = axolotl;
            this.speed = speed;
            this.setMutexBits(MOVE);
        }

        @Override
        public boolean shouldExecute() {
            if (this.axolotl.isInWater() || --this.cooldown > 0) {
                return false;
            }
            this.cooldown = 14;
            BlockPos here = new BlockPos(this.axolotl);
            this.water = null;
            double best = Double.MAX_VALUE;
            for (BlockPos.MutableBlockPos pos : BlockPos.getAllInBoxMutable(here.add(-RANGE, -RANGE, -RANGE), here.add(RANGE, RANGE, RANGE))) {
                double distance = pos.distanceSq(here);
                if (distance < best && this.axolotl.world.getBlockState(pos).getMaterial() == Material.WATER) {
                    best = distance;
                    this.water = pos.toImmutable();
                }
            }
            return this.water != null;
        }

        @Override
        public void startExecuting() {
            this.axolotl.getNavigator().tryMoveToXYZ(this.water.getX() + 0.5D, this.water.getY(), this.water.getZ() + 0.5D, this.speed);
        }

        @Override
        public boolean shouldContinueExecuting() {
            return !this.axolotl.isInWater() && !this.axolotl.getNavigator().noPath();
        }
    }

    /** Swims to a random place in the water around. */
    public static class Swim extends EntityAIBase {
        private static final int CHANCE = 40;
        private final EntityAxolotl axolotl;
        private final double speed;
        private BlockPos goal;

        public Swim(EntityAxolotl axolotl, double speed) {
            this.axolotl = axolotl;
            this.speed = speed;
            this.setMutexBits(MOVE);
        }

        @Override
        public boolean shouldExecute() {
            Random random = this.axolotl.getRNG();
            if (!this.axolotl.isInWater() || random.nextInt(CHANCE) != 0) {
                return false;
            }
            BlockPos here = new BlockPos(this.axolotl);
            for (int i = 0; i < 20; i++) {
                BlockPos pos = here.add(random.nextInt(21) - 10, random.nextInt(15) - 7, random.nextInt(21) - 10);
                if (this.axolotl.world.isBlockLoaded(pos) && this.axolotl.world.getBlockState(pos).getMaterial() == Material.WATER) {
                    this.goal = pos;
                    return true;
                }
            }
            return false;
        }

        @Override
        public void startExecuting() {
            this.axolotl.getNavigator().tryMoveToXYZ(this.goal.getX() + 0.5D, this.goal.getY(), this.goal.getZ() + 0.5D, this.speed);
        }

        @Override
        public boolean shouldContinueExecuting() {
            return this.axolotl.isInWater() && !this.axolotl.getNavigator().noPath();
        }
    }

    public static class Crawl extends EntityAIWander {
        public Crawl(EntityAxolotl axolotl, double speed) {
            super(axolotl, speed, 200);
        }

        @Override
        public boolean shouldExecute() {
            return !this.entity.isInWater() && super.shouldExecute();
        }
    }
}
