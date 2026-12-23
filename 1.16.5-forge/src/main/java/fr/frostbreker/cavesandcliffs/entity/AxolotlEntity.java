package fr.frostbreker.cavesandcliffs.entity;

import fr.frostbreker.cavesandcliffs.CavesAndCliffsMod;
import fr.frostbreker.cavesandcliffs.entity.ai.AxolotlGoals;
import fr.frostbreker.cavesandcliffs.event.AdvancementEvents;
import fr.frostbreker.cavesandcliffs.init.ModEntities;
import fr.frostbreker.cavesandcliffs.init.ModItems;
import fr.frostbreker.cavesandcliffs.init.ModSounds;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.block.Block;
import net.minecraft.entity.AgeableEntity;
import net.minecraft.entity.CreatureAttribute;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.Pose;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.controller.DolphinLookController;
import net.minecraft.entity.ai.controller.MovementController;
import net.minecraft.entity.ai.goal.BreedGoal;
import net.minecraft.entity.ai.goal.FollowParentGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.pathfinding.PathFinder;
import net.minecraft.pathfinding.PathNavigator;
import net.minecraft.pathfinding.PathNodeType;
import net.minecraft.pathfinding.SwimmerPathNavigator;
import net.minecraft.pathfinding.WalkAndSwimNodeProcessor;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.ITag;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.DamageSource;
import net.minecraft.util.DrinkHelper;
import net.minecraft.util.Hand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.IWorld;
import net.minecraft.world.IWorldReader;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/** Vanilla 1.17 axolotl: hunts underwater mobs, plays dead when hurt, helps the player that fights with it. */
public class AxolotlEntity extends AnimalEntity {
    public static final ITag.INamedTag<Block> SPAWNABLE_ON = BlockTags.createOptional(new ResourceLocation(CavesAndCliffsMod.MOD_ID, "axolotls_spawnable_on"));
    public static final ITag.INamedTag<EntityType<?>> ALWAYS_HOSTILES = EntityTypeTags.createOptional(new ResourceLocation(CavesAndCliffsMod.MOD_ID, "axolotl_always_hostiles"));
    public static final ITag.INamedTag<EntityType<?>> HUNT_TARGETS = EntityTypeTags.createOptional(new ResourceLocation(CavesAndCliffsMod.MOD_ID, "axolotl_hunt_targets"));
    public static final int COMMON_VARIANTS = 4;
    public static final int BLUE = 4;
    private static final int PLAY_DEAD_TICKS = 200;
    private static final int HUNTING_COOLDOWN = 2400;
    private static final int TOTAL_AIR = 6000;
    private static final int REGEN_MAX = 2400;
    private static final DataParameter<Integer> VARIANT = EntityDataManager.defineId(AxolotlEntity.class, DataSerializers.INT);
    private static final DataParameter<Boolean> PLAYING_DEAD = EntityDataManager.defineId(AxolotlEntity.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> FROM_BUCKET = EntityDataManager.defineId(AxolotlEntity.class, DataSerializers.BOOLEAN);

    /** Client only: the last pose of each model part, so that the animations blend into each other. */
    public final Map<String, float[]> modelRotations = new HashMap<>();
    private int playDeadTicks;
    private int huntingCooldown;

    public AxolotlEntity(EntityType<? extends AnimalEntity> type, World world) {
        super(type, world);
        this.setPathfindingMalus(PathNodeType.WATER, 0.0F);
        this.moveControl = new MoveController(this);
        this.lookControl = new LookController(this);
        this.maxUpStep = 1.0F;
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MobEntity.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 14.0D)
                .add(Attributes.MOVEMENT_SPEED, 1.0D)
                .add(Attributes.ATTACK_DAMAGE, 2.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new AxolotlGoals.PlayDead(this));
        this.goalSelector.addGoal(1, new BreedGoal(this, 0.2D));
        this.goalSelector.addGoal(2, new AxolotlGoals.Tempt(this, 0.5D));
        this.goalSelector.addGoal(3, new FollowParentGoal(this, 0.6D));
        this.goalSelector.addGoal(4, new AxolotlGoals.Attack(this, 0.6D));
        this.goalSelector.addGoal(5, new AxolotlGoals.FindWater(this, 0.15D));
        this.goalSelector.addGoal(6, new AxolotlGoals.Swim(this, 0.5D));
        this.goalSelector.addGoal(6, new AxolotlGoals.Crawl(this, 0.15D));
        this.goalSelector.addGoal(7, new LookAtGoal(this, PlayerEntity.class, 6.0F));
        this.targetSelector.addGoal(1, new AxolotlGoals.FindTarget(this));
    }

    @Override
    protected PathNavigator createNavigation(World world) {
        return new Navigator(this, world);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(VARIANT, 0);
        this.entityData.define(PLAYING_DEAD, false);
        this.entityData.define(FROM_BUCKET, false);
    }

    public int getVariant() {
        return this.entityData.get(VARIANT);
    }

    public void setVariant(int variant) {
        this.entityData.set(VARIANT, MathHelper.clamp(variant, 0, BLUE));
    }

    public boolean isPlayingDead() {
        return this.entityData.get(PLAYING_DEAD);
    }

    public boolean isFromBucket() {
        return this.entityData.get(FROM_BUCKET);
    }

    public void setFromBucket(boolean fromBucket) {
        this.entityData.set(FROM_BUCKET, fromBucket);
    }

    // --- spawning ----------------------------------------------------------------------------

    /** A group shares two common variants and its members after the second one are babies. */
    @Override
    public ILivingEntityData finalizeSpawn(IServerWorld world, DifficultyInstance diff, SpawnReason reason, @Nullable ILivingEntityData data, @Nullable CompoundNBT tag) {
        if (reason == SpawnReason.BUCKET) {
            return data;
        }
        boolean baby = false;
        if (data instanceof GroupData) {
            baby = ((GroupData) data).getGroupSize() >= 2;
        } else {
            data = new GroupData(this.random.nextInt(COMMON_VARIANTS), this.random.nextInt(COMMON_VARIANTS));
        }
        int[] variants = ((GroupData) data).variants;
        this.setVariant(variants[this.random.nextInt(variants.length)]);
        if (baby) {
            this.setAge(-24000);
        }
        return super.finalizeSpawn(world, diff, reason, data, tag);
    }

    public static boolean checkAxolotlSpawnRules(EntityType<AxolotlEntity> type, IWorld world, SpawnReason reason, BlockPos pos, Random rand) {
        return world.getBlockState(pos.below()).is(SPAWNABLE_ON);
    }

    @Override
    public boolean checkSpawnObstruction(IWorldReader world) {
        return world.isUnobstructed(this);
    }

    @Override
    public float getWalkTargetValue(BlockPos pos, IWorldReader world) {
        return 0.0F;
    }

    @Override
    public boolean requiresCustomPersistence() {
        return super.requiresCustomPersistence() || this.isFromBucket();
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return !this.isFromBucket() && !this.hasCustomName();
    }

    // --- air ---------------------------------------------------------------------------------

    @Override
    public void baseTick() {
        int air = this.getAirSupply();
        super.baseTick();
        if (!this.isNoAi()) {
            if (this.isAlive() && !this.isInWaterRainOrBubble()) {
                this.setAirSupply(air - 1);
                if (this.getAirSupply() == -20) {
                    this.setAirSupply(0);
                    this.hurt(DamageSource.DRY_OUT, 2.0F);
                }
            } else {
                this.setAirSupply(this.getMaxAirSupply());
            }
        }
    }

    /** A splash water bottle gives back 90 seconds of air. */
    public void rehydrate() {
        this.setAirSupply(Math.min(this.getAirSupply() + 1800, this.getMaxAirSupply()));
    }

    @Override
    public int getMaxAirSupply() {
        return TOTAL_AIR;
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public CreatureAttribute getMobType() {
        return CreatureAttribute.WATER;
    }

    // --- fight -------------------------------------------------------------------------------

    public boolean canHunt() {
        return this.huntingCooldown <= 0;
    }

    /** Called when the axolotl stops fighting: a player that killed its target nearby gets help. */
    public void onStopAttacking(LivingEntity victim) {
        this.huntingCooldown = HUNTING_COOLDOWN;
        if (victim.isDeadOrDying()) {
            DamageSource source = victim.getLastDamageSource();
            Entity killer = source == null ? null : source.getEntity();
            if (killer instanceof PlayerEntity && this.getBoundingBox().inflate(20.0D).intersects(killer.getBoundingBox())) {
                this.applySupportingEffects((PlayerEntity) killer);
            }
        }
    }

    public void applySupportingEffects(PlayerEntity player) {
        EffectInstance current = player.getEffect(Effects.REGENERATION);
        int duration = current == null ? 0 : current.getDuration();
        if (duration < REGEN_MAX) {
            player.addEffect(new EffectInstance(Effects.REGENERATION, Math.min(REGEN_MAX, 100 + duration), 0));
        }
        player.removeEffect(Effects.DIG_SLOWDOWN);
        if (player instanceof ServerPlayerEntity) {
            AdvancementEvents.grant((ServerPlayerEntity) player, "husbandry/kill_axolotl_target");
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.huntingCooldown > 0) this.huntingCooldown--;
        if (this.isInLove()) this.playDeadTicks = 0;
        if (this.playDeadTicks > 0) this.playDeadTicks--;
        boolean dead = this.playDeadTicks > 0;
        this.entityData.set(PLAYING_DEAD, dead);
        if (dead && this.tickCount % 5 == 0) {
            for (MobEntity mob : this.level.getEntitiesOfClass(MobEntity.class, this.getBoundingBox().inflate(16.0D), m -> m.getTarget() == this)) {
                mob.setTarget(null);
            }
        }
    }

    /** One hit out of three, underwater, makes the axolotl play dead when it is weak enough. */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        float health = this.getHealth();
        if (!this.level.isClientSide && !this.isNoAi() && this.random.nextInt(3) == 0
                && (this.random.nextInt(3) < amount || health / this.getMaxHealth() < 0.5F)
                && amount < health && this.isInWater()
                && (source.getEntity() != null || source.getDirectEntity() != null) && !this.isPlayingDead()) {
            this.playDead();
        }
        return super.hurt(source, amount);
    }

    public void playDead() {
        this.playDeadTicks = PLAY_DEAD_TICKS;
        this.addEffect(new EffectInstance(Effects.REGENERATION, PLAY_DEAD_TICKS, 0));
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = target.hurt(DamageSource.mobAttack(this), (int) this.getAttributeValue(Attributes.ATTACK_DAMAGE));
        if (hit) {
            this.doEnchantDamageEffects(this, target);
            this.playSound(ModSounds.AXOLOTL_ATTACK.get(), 1.0F, 1.0F);
        }
        return hit;
    }

    // --- movement ----------------------------------------------------------------------------

    @Override
    public void travel(Vector3d input) {
        if (this.isEffectiveAi() && this.isInWater()) {
            this.moveRelative(this.getSpeed(), input);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.9D));
        } else {
            super.travel(input);
        }
    }

    @Override
    public int getMaxHeadXRot() {
        return 1;
    }

    @Override
    public int getMaxHeadYRot() {
        return 1;
    }

    @Override
    protected float getStandingEyeHeight(Pose pose, EntitySize size) {
        return size.height * 0.655F;
    }

    @Override
    public boolean canBeLeashed(PlayerEntity player) {
        return true;
    }

    // --- interactions ------------------------------------------------------------------------

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.getItem() == Items.TROPICAL_FISH_BUCKET;
    }

    @Override
    public ActionResultType mobInteract(PlayerEntity player, Hand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.getItem() == Items.WATER_BUCKET && this.isAlive()) {
            this.playSound(ModSounds.ITEM_BUCKET_FILL_AXOLOTL.get(), 1.0F, 1.0F);
            ItemStack bucket = new ItemStack(ModItems.AXOLOTL_BUCKET.get());
            this.saveToBucket(bucket);
            player.setItemInHand(hand, DrinkHelper.createFilledResult(stack, player, bucket, false));
            if (!this.level.isClientSide) {
                CriteriaTriggers.FILLED_BUCKET.trigger((ServerPlayerEntity) player, bucket);
            }
            this.remove();
            return ActionResultType.sidedSuccess(this.level.isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    /** Feeding from a tropical fish bucket leaves the water bucket. */
    @Override
    protected void usePlayerItem(PlayerEntity player, ItemStack stack) {
        if (stack.getItem() == Items.TROPICAL_FISH_BUCKET) {
            Hand hand = player.getItemInHand(Hand.MAIN_HAND) == stack ? Hand.MAIN_HAND : Hand.OFF_HAND;
            player.setItemInHand(hand, new ItemStack(Items.WATER_BUCKET));
        } else {
            super.usePlayerItem(player, stack);
        }
    }

    public void saveToBucket(ItemStack bucket) {
        if (this.hasCustomName()) {
            bucket.setHoverName(this.getCustomName());
        }
        CompoundNBT tag = bucket.getOrCreateTag();
        if (this.isNoAi()) tag.putBoolean("NoAI", true);
        if (this.isSilent()) tag.putBoolean("Silent", true);
        if (this.isNoGravity()) tag.putBoolean("NoGravity", true);
        if (this.isGlowing()) tag.putBoolean("Glowing", true);
        if (this.isInvulnerable()) tag.putBoolean("Invulnerable", true);
        tag.putFloat("Health", this.getHealth());
        tag.putInt("Variant", this.getVariant());
        tag.putInt("Age", this.getAge());
        if (this.huntingCooldown > 0) tag.putLong("HuntingCooldown", this.huntingCooldown);
    }

    public void loadFromBucket(CompoundNBT tag) {
        if (tag.contains("NoAI")) this.setNoAi(tag.getBoolean("NoAI"));
        if (tag.contains("Silent")) this.setSilent(tag.getBoolean("Silent"));
        if (tag.contains("NoGravity")) this.setNoGravity(tag.getBoolean("NoGravity"));
        if (tag.contains("Glowing")) this.setGlowing(tag.getBoolean("Glowing"));
        if (tag.contains("Invulnerable")) this.setInvulnerable(tag.getBoolean("Invulnerable"));
        if (tag.contains("Health", 99)) this.setHealth(tag.getFloat("Health"));
        this.setVariant(tag.getInt("Variant"));
        if (tag.contains("Age")) this.setAge(tag.getInt("Age"));
        if (tag.contains("HuntingCooldown")) this.huntingCooldown = (int) tag.getLong("HuntingCooldown");
    }

    /** One baby out of 1200 is blue, the others take the variant of one parent. */
    @Nullable
    @Override
    public AgeableEntity getBreedOffspring(ServerWorld world, AgeableEntity partner) {
        AxolotlEntity child = ModEntities.AXOLOTL.get().create(world);
        if (child != null) {
            if (this.random.nextInt(1200) == 0) {
                child.setVariant(BLUE);
            } else {
                child.setVariant(this.random.nextBoolean() ? this.getVariant() : ((AxolotlEntity) partner).getVariant());
            }
            child.setPersistenceRequired();
        }
        return child;
    }

    // --- save and sounds ---------------------------------------------------------------------

    @Override
    public void addAdditionalSaveData(CompoundNBT nbt) {
        super.addAdditionalSaveData(nbt);
        nbt.putInt("Variant", this.getVariant());
        nbt.putBoolean("FromBucket", this.isFromBucket());
        nbt.putInt("PlayDeadTicks", this.playDeadTicks);
        nbt.putInt("HuntingCooldown", this.huntingCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT nbt) {
        super.readAdditionalSaveData(nbt);
        this.setVariant(nbt.getInt("Variant"));
        this.setFromBucket(nbt.getBoolean("FromBucket"));
        this.playDeadTicks = nbt.getInt("PlayDeadTicks");
        this.huntingCooldown = nbt.getInt("HuntingCooldown");
    }

    @Override
    public void playAmbientSound() {
        if (!this.isPlayingDead()) {
            super.playAmbientSound();
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.isInWater() ? ModSounds.AXOLOTL_IDLE_WATER.get() : ModSounds.AXOLOTL_IDLE_AIR.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return ModSounds.AXOLOTL_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.AXOLOTL_DEATH.get();
    }

    @Override
    protected SoundEvent getSwimSound() {
        return ModSounds.AXOLOTL_SWIM.get();
    }

    @Override
    protected SoundEvent getSwimSplashSound() {
        return ModSounds.AXOLOTL_SPLASH.get();
    }

    private static final class GroupData extends AgeableData {
        final int[] variants;

        GroupData(int... variants) {
            super(false);
            this.variants = variants;
        }
    }

    private static final class LookController extends DolphinLookController {
        private final AxolotlEntity axolotl;

        LookController(AxolotlEntity axolotl) {
            super(axolotl, 20);
            this.axolotl = axolotl;
        }

        @Override
        public void tick() {
            if (!this.axolotl.isPlayingDead()) {
                super.tick();
            }
        }
    }

    /** Vanilla 1.17 smooth swimming: the body turns slowly and pitches towards its goal. */
    private static final class MoveController extends MovementController {
        /** Vanilla uses 0.15 for every walk on land. */
        private static final double MAX_LAND_SPEED = 0.15D;
        private final AxolotlEntity axolotl;

        MoveController(AxolotlEntity axolotl) {
            super(axolotl);
            this.axolotl = axolotl;
        }

        @Override
        public void tick() {
            if (this.axolotl.isPlayingDead()) {
                return;
            }
            if (this.operation != Action.MOVE_TO || this.mob.getNavigation().isDone()) {
                this.mob.setSpeed(0.0F);
                this.mob.setXxa(0.0F);
                this.mob.setYya(0.0F);
                this.mob.setZza(0.0F);
                return;
            }
            double dx = this.wantedX - this.mob.getX();
            double dy = this.wantedY - this.mob.getY();
            double dz = this.wantedZ - this.mob.getZ();
            if (dx * dx + dy * dy + dz * dz < 2.5000003E-7D) {
                this.mob.setZza(0.0F);
                return;
            }
            float yaw = (float) (MathHelper.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
            this.mob.yRot = this.rotlerp(this.mob.yRot, yaw, 10.0F);
            this.mob.yBodyRot = this.mob.yRot;
            this.mob.yHeadRot = this.mob.yRot;
            double attribute = this.mob.getAttributeValue(Attributes.MOVEMENT_SPEED);
            if (this.mob.isInWater()) {
                float speed = (float) (this.speedModifier * attribute);
                this.mob.setSpeed(speed * 0.1F);
                double horizontal = Math.sqrt(dx * dx + dz * dz);
                float pitch = -((float) (MathHelper.atan2(dy, horizontal) * (180.0D / Math.PI)));
                this.mob.xRot = this.rotlerp(this.mob.xRot, MathHelper.clamp(MathHelper.wrapDegrees(pitch), -85.0F, 85.0F), 5.0F);
                float radians = this.mob.xRot * ((float) Math.PI / 180.0F);
                this.mob.zza = MathHelper.cos(radians) * speed;
                this.mob.yya = -MathHelper.sin(radians) * speed;
            } else {
                this.mob.setSpeed((float) (Math.min(this.speedModifier, MAX_LAND_SPEED) * attribute * 0.5D));
            }
        }
    }

    private static final class Navigator extends SwimmerPathNavigator {
        Navigator(AxolotlEntity axolotl, World world) {
            super(axolotl, world);
        }

        @Override
        protected boolean canUpdatePath() {
            return true;
        }

        @Override
        protected PathFinder createPathFinder(int nodes) {
            this.nodeEvaluator = new WalkAndSwimNodeProcessor();
            return new PathFinder(this.nodeEvaluator, nodes);
        }

        @Override
        public boolean isStableDestination(BlockPos pos) {
            return !this.level.getBlockState(pos.below()).isAir();
        }
    }
}
