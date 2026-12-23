package fr.frostbreker.cavesandcliffs.entity;

import fr.frostbreker.cavesandcliffs.CavesAndCliffsMod;
import fr.frostbreker.cavesandcliffs.entity.ai.LongJumpGoal;
import fr.frostbreker.cavesandcliffs.entity.ai.RamGoal;
import fr.frostbreker.cavesandcliffs.init.ModEntities;
import fr.frostbreker.cavesandcliffs.init.ModSounds;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.AgeableEntity;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.Pose;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.BreedGoal;
import net.minecraft.entity.ai.goal.FollowParentGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.PanicGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.TemptGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.pathfinding.PathNodeType;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ITag;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.DamageSource;
import net.minecraft.util.DrinkHelper;
import net.minecraft.util.Hand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.IWorld;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import javax.annotation.Nullable;
import java.util.Random;

/** Vanilla 1.17 goat: rams, makes long jumps, gives milk, 2 % are screaming goats. */
public class GoatEntity extends AnimalEntity {
    public static final ITag.INamedTag<Block> SPAWNABLE_ON = BlockTags.createOptional(new ResourceLocation(CavesAndCliffsMod.MOD_ID, "goats_spawnable_on"));
    private static final byte EVENT_LOWER_HEAD = 58;
    private static final byte EVENT_RAISE_HEAD = 59;
    private static final DataParameter<Boolean> IS_SCREAMING_GOAT = EntityDataManager.defineId(GoatEntity.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> LONG_JUMPING = EntityDataManager.defineId(GoatEntity.class, DataSerializers.BOOLEAN);

    private boolean loweringHead;
    private int lowerHeadTick;
    private int ramCooldown;
    private int longJumpCooldown;

    public GoatEntity(EntityType<? extends AnimalEntity> type, World world) {
        super(type, world);
        this.getNavigation().setCanFloat(true);
        this.setPathfindingMalus(PathNodeType.DANGER_OTHER, -1.0F);
        this.ramCooldown = MathHelper.nextInt(this.random, 600, 6000);
        this.longJumpCooldown = MathHelper.nextInt(this.random, 600, 1200);
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MobEntity.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 10.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.2D)
                .add(Attributes.ATTACK_DAMAGE, 2.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 2.0D));
        this.goalSelector.addGoal(2, new BreedGoal(this, 1.0D));
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.25D, Ingredient.of(Items.WHEAT), false));
        this.goalSelector.addGoal(4, new RamGoal(this));
        this.goalSelector.addGoal(5, new LongJumpGoal(this));
        this.goalSelector.addGoal(6, new FollowParentGoal(this, 1.25D));
        this.goalSelector.addGoal(7, new WaterAvoidingRandomWalkingGoal(this, 1.0D));
        this.goalSelector.addGoal(8, new LookAtGoal(this, PlayerEntity.class, 6.0F));
        this.goalSelector.addGoal(9, new LookRandomlyGoal(this));
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.ramCooldown > 0) this.ramCooldown--;
        if (this.longJumpCooldown > 0) this.longJumpCooldown--;
    }

    public int getRamCooldown() {
        return this.ramCooldown;
    }

    public void setRamCooldown(int ticks) {
        this.ramCooldown = ticks;
    }

    public int getLongJumpCooldown() {
        return this.longJumpCooldown;
    }

    public void setLongJumpCooldown(int ticks) {
        this.longJumpCooldown = ticks;
    }

    // --- long jump -------------------------------------------------------------------------

    public boolean isLongJumping() {
        return this.entityData.get(LONG_JUMPING);
    }

    public void setLongJumping(boolean jumping) {
        this.entityData.set(LONG_JUMPING, jumping);
    }

    @Override
    public void onSyncedDataUpdated(DataParameter<?> key) {
        if (LONG_JUMPING.equals(key)) {
            this.refreshDimensions();
        }
        super.onSyncedDataUpdated(key);
    }

    @Override
    public EntitySize getDimensions(Pose pose) {
        EntitySize size = super.getDimensions(pose);
        return this.isLongJumping() ? size.scale(0.7F) : size;
    }

    /** A long jump keeps its horizontal speed: vanilla 1.17 {@code discardFriction}. */
    @Override
    public void travel(Vector3d input) {
        if (this.isLongJumping() && this.isEffectiveAi() && !this.isInWater() && !this.isInLava()) {
            this.move(MoverType.SELF, this.getDeltaMovement());
            Vector3d motion = this.getDeltaMovement();
            this.setDeltaMovement(motion.x, this.isNoGravity() ? motion.y : motion.y - 0.08D, motion.z);
            this.calculateEntityAnimation(this, false);
        } else {
            super.travel(input);
        }
    }

    // --- ram -------------------------------------------------------------------------------

    public void setLoweringHead(boolean lowering) {
        this.level.broadcastEntityEvent(this, lowering ? EVENT_LOWER_HEAD : EVENT_RAISE_HEAD);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_LOWER_HEAD) {
            this.loweringHead = true;
        } else if (id == EVENT_RAISE_HEAD) {
            this.loweringHead = false;
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override
    public void aiStep() {
        this.lowerHeadTick = MathHelper.clamp(this.lowerHeadTick + (this.loweringHead ? 1 : -2), 0, 20);
        super.aiStep();
    }

    /** Head pitch while the goat gets ready to ram, in radians. */
    public float getRammingXHeadRot() {
        return this.lowerHeadTick / 20.0F * 30.0F * ((float) Math.PI / 180.0F);
    }

    // --- body ------------------------------------------------------------------------------

    @Override
    protected void ageBoundaryReached() {
        super.ageBoundaryReached();
        this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(this.isBaby() ? 1.0D : 2.0D);
    }

    @Override
    protected int calculateFallDamage(float distance, float multiplier) {
        return super.calculateFallDamage(distance, multiplier) - 10;
    }

    @Override
    public int getMaxHeadYRot() {
        return 15;
    }

    @Override
    public void setYHeadRot(float rot) {
        int max = this.getMaxHeadYRot();
        float diff = MathHelper.wrapDegrees(rot - this.yBodyRot);
        super.setYHeadRot(this.yBodyRot + MathHelper.clamp(diff, -max, max));
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.getItem() == Items.WHEAT;
    }

    @Override
    public ActionResultType mobInteract(PlayerEntity player, Hand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.getItem() == Items.BUCKET && !this.isBaby()) {
            player.playSound(this.isScreamingGoat() ? ModSounds.GOAT_SCREAMING_MILK.get() : ModSounds.GOAT_MILK.get(), 1.0F, 1.0F);
            player.setItemInHand(hand, DrinkHelper.createFilledResult(stack, player, new ItemStack(Items.MILK_BUCKET)));
            return ActionResultType.sidedSuccess(this.level.isClientSide);
        }
        boolean food = this.isFood(stack);
        ActionResultType result = super.mobInteract(player, hand);
        if (food && result.consumesAction()) {
            this.level.playSound(null, this, this.isScreamingGoat() ? ModSounds.GOAT_SCREAMING_EAT.get() : ModSounds.GOAT_EAT.get(),
                    SoundCategory.NEUTRAL, 1.0F, MathHelper.nextFloat(this.random, 0.8F, 1.2F));
        }
        return result;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(IS_SCREAMING_GOAT, false);
        this.entityData.define(LONG_JUMPING, false);
    }

    public boolean isScreamingGoat() {
        return this.entityData.get(IS_SCREAMING_GOAT);
    }

    public void setScreamingGoat(boolean screaming) {
        this.entityData.set(IS_SCREAMING_GOAT, screaming);
    }

    /** Vanilla: 2 % of goats are screaming goats. */
    @Override
    public ILivingEntityData finalizeSpawn(IServerWorld world, DifficultyInstance diff, SpawnReason reason, @Nullable ILivingEntityData data, @Nullable CompoundNBT tag) {
        this.setScreamingGoat(world.getRandom().nextDouble() < 0.02D);
        return super.finalizeSpawn(world, diff, reason, data, tag);
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT nbt) {
        super.addAdditionalSaveData(nbt);
        nbt.putBoolean("IsScreamingGoat", this.isScreamingGoat());
        nbt.putInt("RamCooldown", this.ramCooldown);
        nbt.putInt("LongJumpCooldown", this.longJumpCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT nbt) {
        super.readAdditionalSaveData(nbt);
        this.setScreamingGoat(nbt.getBoolean("IsScreamingGoat"));
        if (nbt.contains("RamCooldown")) this.ramCooldown = nbt.getInt("RamCooldown");
        if (nbt.contains("LongJumpCooldown")) this.longJumpCooldown = nbt.getInt("LongJumpCooldown");
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.isScreamingGoat() ? ModSounds.GOAT_SCREAMING_AMBIENT.get() : ModSounds.GOAT_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return this.isScreamingGoat() ? ModSounds.GOAT_SCREAMING_HURT.get() : ModSounds.GOAT_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return this.isScreamingGoat() ? ModSounds.GOAT_SCREAMING_DEATH.get() : ModSounds.GOAT_DEATH.get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(ModSounds.GOAT_STEP.get(), 0.15F, 1.0F);
    }

    @Nullable
    @Override
    public AgeableEntity getBreedOffspring(ServerWorld world, AgeableEntity partner) {
        GoatEntity child = ModEntities.GOAT.get().create(world);
        if (child != null) {
            boolean screaming = partner instanceof GoatEntity && ((GoatEntity) partner).isScreamingGoat();
            child.setScreamingGoat(screaming || world.getRandom().nextDouble() < 0.02D);
        }
        return child;
    }

    public static boolean checkGoatSpawnRules(EntityType<GoatEntity> type, IWorld world, SpawnReason reason, BlockPos pos, Random rand) {
        return world.getBlockState(pos.below()).is(SPAWNABLE_ON) && world.getRawBrightness(pos, 0) > 8;
    }
}
