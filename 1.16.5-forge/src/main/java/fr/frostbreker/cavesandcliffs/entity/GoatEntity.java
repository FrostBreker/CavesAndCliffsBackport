package fr.frostbreker.cavesandcliffs.entity;

import fr.frostbreker.cavesandcliffs.init.ModEntities;
import net.minecraft.entity.AgeableEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import fr.frostbreker.cavesandcliffs.init.ModSounds;
import net.minecraft.block.BlockState;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.SpawnReason;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import javax.annotation.Nullable;

public class GoatEntity extends AnimalEntity {
    private static final DataParameter<Boolean> IS_SCREAMING_GOAT = EntityDataManager.defineId(GoatEntity.class, DataSerializers.BOOLEAN);

    public GoatEntity(EntityType<? extends AnimalEntity> type, World world) {
        super(type, world);
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MobEntity.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 10.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 2.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.4D));
        this.goalSelector.addGoal(2, new BreedGoal(this, 1.0D));
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.1D, Ingredient.of(Items.WHEAT), false));
        this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.1D));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomWalkingGoal(this, 1.0D));
        this.goalSelector.addGoal(6, new LookAtGoal(this, PlayerEntity.class, 6.0F));
        this.goalSelector.addGoal(7, new LookRandomlyGoal(this));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level.isClientSide && this.onGround && this.random.nextInt(400) == 0) {
            this.setDeltaMovement(this.getDeltaMovement().add(0, 0.72D, 0));
        }
    }

    @Override
    public boolean causeFallDamage(float dist, float mult) {
        return super.causeFallDamage(Math.max(0.0F, dist - 10.0F), mult);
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
            if (!player.abilities.instabuild) {
                stack.shrink(1);
                ItemStack milk = new ItemStack(Items.MILK_BUCKET);
                if (stack.isEmpty()) player.setItemInHand(hand, milk);
                else if (!player.inventory.add(milk)) player.drop(milk, false);
            }
            return ActionResultType.sidedSuccess(this.level.isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(IS_SCREAMING_GOAT, false);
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
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT nbt) {
        super.readAdditionalSaveData(nbt);
        this.setScreamingGoat(nbt.getBoolean("IsScreamingGoat"));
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

    @Override
    public SoundEvent getEatingSound(ItemStack stack) {
        return this.isScreamingGoat() ? ModSounds.GOAT_SCREAMING_EAT.get() : ModSounds.GOAT_EAT.get();
    }

    @Override
    protected void usePlayerItem(PlayerEntity player, ItemStack stack) {
        this.playSound(this.getEatingSound(stack), 1.0F, 1.0F);
        super.usePlayerItem(player, stack);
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
}
