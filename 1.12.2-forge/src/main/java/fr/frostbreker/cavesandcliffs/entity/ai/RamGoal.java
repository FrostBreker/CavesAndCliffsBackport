package fr.frostbreker.cavesandcliffs.entity.ai;

import fr.frostbreker.cavesandcliffs.entity.EntityGoat;
import fr.frostbreker.cavesandcliffs.init.ModSounds;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.pathfinding.WalkNodeProcessor;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.EnumDifficulty;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;

import javax.annotation.Nullable;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Vanilla 1.17 ram: the goat goes 4 to 7 blocks away in a straight line, lowers its head and charges. */
public class RamGoal extends EntityAIBase {
    private static final int MIN_DISTANCE = 4;
    private static final int MAX_DISTANCE = 7;
    private static final int PREPARE_TICKS = 20;
    private static final int PREPARE_TIMEOUT = 160;
    private static final int RAM_TIMEOUT = 200;
    private static final Method CAN_BLOCK = ObfuscationReflectionHelper.findMethod(EntityLivingBase.class, "func_184583_d", boolean.class, DamageSource.class);
    private static final WalkNodeProcessor NODES = new WalkNodeProcessor();

    private final EntityGoat goat;
    private EntityLivingBase target;
    private BlockPos start;
    private BlockPos targetPos;
    private int ticks;
    private int readyTicks;
    @Nullable
    private Vec3d ramTarget;
    private Vec3d ramDirection = Vec3d.ZERO;
    private boolean finished;

    public RamGoal(EntityGoat goat) {
        this.goat = goat;
        this.setMutexBits(3);
    }

    static boolean isWalkable(EntityGoat goat, BlockPos pos) {
        return goat.getNavigator().canEntityStandOnPos(pos)
                && goat.getPathPriority(NODES.getPathNodeType(goat.world, pos.getX(), pos.getY(), pos.getZ())) == 0.0F;
    }

    static boolean reaches(@Nullable Path path, BlockPos pos) {
        PathPoint end = path == null ? null : path.getFinalPathPoint();
        return end != null && end.x == pos.getX() && end.y == pos.getY() && end.z == pos.getZ();
    }

    private boolean canRam(EntityLivingBase entity) {
        if (entity instanceof EntityGoat || !entity.isEntityAlive() || !entity.world.getWorldBorder().contains(entity.getEntityBoundingBox())
                || !this.goat.getEntitySenses().canSee(entity) || this.goat.isOnSameTeam(entity)) {
            return false;
        }
        if (entity instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) entity;
            return !player.capabilities.disableDamage && !player.isSpectator() && entity.world.getDifficulty() != EnumDifficulty.PEACEFUL;
        }
        return !(entity instanceof EntityArmorStand) || !((EntityArmorStand) entity).hasMarker();
    }

    private int minCooldown() {
        return this.goat.isScreamingGoat() ? 100 : 600;
    }

    private int maxCooldown() {
        return this.goat.isScreamingGoat() ? 300 : 6000;
    }

    @Override
    public boolean shouldExecute() {
        if (this.goat.getRamCooldown() > 0 || this.goat.isInLove() || this.goat.isLongJumping() || !this.goat.onGround) {
            return false;
        }
        this.start = null;
        List<EntityLivingBase> near = this.goat.world.getEntitiesWithinAABB(EntityLivingBase.class, this.goat.getEntityBoundingBox().grow(16.0D), this::canRam);
        near.stream().min(Comparator.comparingDouble(this.goat::getDistanceSq)).ifPresent(this::chooseStart);
        if (this.start == null) {
            this.goat.setRamCooldown(this.minCooldown());
            return false;
        }
        return true;
    }

    @Override
    public void startExecuting() {
        this.ticks = 0;
        this.finished = false;
        this.ramTarget = null;
    }

    @Override
    public boolean shouldContinueExecuting() {
        if (this.finished || this.goat.isInLove()) return false;
        if (this.ramTarget != null) return this.ticks < RAM_TIMEOUT;
        return this.start != null && this.target.isEntityAlive() && this.ticks < PREPARE_TIMEOUT;
    }

    @Override
    public void resetTask() {
        if (!this.finished) {
            this.goat.setRamCooldown(this.minCooldown());
        }
        this.goat.setLoweringHead(false);
        this.goat.getNavigator().clearPath();
        this.start = null;
        this.target = null;
        this.ramTarget = null;
    }

    @Override
    public void updateTask() {
        this.ticks++;
        if (this.ramTarget == null) {
            this.updatePrepare();
        } else {
            this.updateRam();
        }
    }

    private void playSound(net.minecraft.util.SoundEvent sound, float pitch) {
        this.goat.world.playSound(null, this.goat.posX, this.goat.posY, this.goat.posZ, sound, SoundCategory.HOSTILE, 1.0F, pitch);
    }

    private void updatePrepare() {
        if (!new BlockPos(this.target).equals(this.targetPos)) {
            this.goat.setLoweringHead(false);
            this.goat.getNavigator().clearPath();
            this.chooseStart(this.target);
            return;
        }
        this.goat.getLookHelper().setLookPositionWithEntity(this.target, 30.0F, 30.0F);
        if (!new BlockPos(this.goat).equals(this.start)) {
            this.goat.getNavigator().tryMoveToXYZ(this.start.getX() + 0.5D, this.start.getY(), this.start.getZ() + 0.5D, 1.25D);
            return;
        }
        if (this.readyTicks == 0) {
            this.goat.setLoweringHead(true);
        }
        if (this.readyTicks++ >= PREPARE_TICKS) {
            this.ramTarget = edgeOfBlock(this.start, this.targetPos);
            this.ramDirection = new Vec3d(this.start.getX() - this.ramTarget.x, 0.0D, this.start.getZ() - this.ramTarget.z).normalize();
            this.playSound(this.goat.pick(ModSounds.GOAT_PREPARE_RAM, ModSounds.GOAT_SCREAMING_PREPARE_RAM), this.goat.isChild() ? 1.5F : 1.0F);
            this.goat.getNavigator().tryMoveToXYZ(this.ramTarget.x, this.ramTarget.y, this.ramTarget.z, 3.0D);
            this.ticks = 0;
        }
    }

    private static boolean isBlocked(EntityLivingBase victim, DamageSource source) {
        try {
            return (Boolean) CAN_BLOCK.invoke(victim, source);
        } catch (ReflectiveOperationException e) {
            return false;
        }
    }

    private int level(net.minecraft.potion.Potion effect) {
        return this.goat.isPotionActive(effect) ? this.goat.getActivePotionEffect(effect).getAmplifier() + 1 : 0;
    }

    private void updateRam() {
        List<EntityLivingBase> hit = this.goat.world.getEntitiesWithinAABB(EntityLivingBase.class, this.goat.getEntityBoundingBox(), this::canRam);
        if (!hit.isEmpty()) {
            EntityLivingBase victim = hit.get(0);
            DamageSource source = DamageSource.causeMobDamage(this.goat);
            boolean blocked = isBlocked(victim, source);
            EntityLivingBase previousAttacker = victim.getRevengeTarget();
            victim.attackEntityFrom(source, (float) this.goat.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).getAttributeValue());
            // A ram does not make its victim angry at the goat.
            victim.setRevengeTarget(previousAttacker);
            float force = MathHelper.clamp(this.goat.getAIMoveSpeed() * 1.65F, 0.2F, 3.0F) + 0.25F * (this.level(MobEffects.SPEED) - this.level(MobEffects.SLOWNESS));
            victim.knockBack(this.goat, (blocked ? 0.5F : 1.0F) * force * (this.goat.isChild() ? 1.0F : 2.5F), this.ramDirection.x, this.ramDirection.z);
            victim.velocityChanged = true;
            this.finishRam();
            this.playSound(this.goat.pick(ModSounds.GOAT_RAM_IMPACT, ModSounds.GOAT_SCREAMING_RAM_IMPACT), 1.0F);
        } else if (this.goat.getNavigator().noPath() || this.goat.getPositionVector().distanceTo(this.ramTarget) < 0.25D) {
            this.finishRam();
        }
    }

    private void finishRam() {
        this.finished = true;
        this.goat.setRamCooldown(MathHelper.getInt(this.goat.getRNG(), this.minCooldown(), this.maxCooldown()));
    }

    private static Vec3d edgeOfBlock(BlockPos from, BlockPos to) {
        double dx = 0.5D * Integer.signum(to.getX() - from.getX());
        double dz = 0.5D * Integer.signum(to.getZ() - from.getZ());
        return new Vec3d(to.getX() + 0.5D + dx, to.getY(), to.getZ() + 0.5D + dz);
    }

    private void chooseStart(EntityLivingBase victim) {
        this.readyTicks = 0;
        this.target = victim;
        this.targetPos = new BlockPos(victim);
        this.start = this.findStart(this.targetPos);
    }

    @Nullable
    private BlockPos findStart(BlockPos around) {
        if (!isWalkable(this.goat, around)) {
            return null;
        }
        List<BlockPos> candidates = new ArrayList<>();
        for (EnumFacing dir : EnumFacing.HORIZONTALS) {
            int length = 0;
            while (length < MAX_DISTANCE && isWalkable(this.goat, around.offset(dir, length + 1))) {
                length++;
            }
            if (length >= MIN_DISTANCE) {
                candidates.add(around.offset(dir, length));
            }
        }
        BlockPos here = new BlockPos(this.goat);
        candidates.sort(Comparator.comparingDouble(here::distanceSq));
        PathNavigate navigator = this.goat.getNavigator();
        for (BlockPos candidate : candidates) {
            if (candidate.equals(here) || reaches(navigator.getPathToPos(candidate), candidate)) {
                return candidate;
            }
        }
        return null;
    }
}
