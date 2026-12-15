package fr.frostbreker.cavesandcliffs.entity;

import fr.frostbreker.cavesandcliffs.init.ModEntities;
import fr.frostbreker.cavesandcliffs.init.ModItems;
import fr.frostbreker.cavesandcliffs.init.ModSounds;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.monster.DrownedEntity;
import net.minecraft.entity.monster.GuardianEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.SquidEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.IWorld;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import javax.annotation.Nullable;
import java.util.Random;

public class AxolotlEntity extends AnimalEntity {
    private static final DataParameter<Integer> VARIANT = EntityDataManager.defineId(AxolotlEntity.class, DataSerializers.INT);

    public AxolotlEntity(EntityType<? extends AnimalEntity> type, World world) {
        super(type, world);
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MobEntity.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 14.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 2.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(VARIANT, 0);
    }

    public int getVariant() {
        return this.entityData.get(VARIANT);
    }

    public void setVariant(int v) {
        this.entityData.set(VARIANT, Math.max(0, Math.min(4, v)));
    }

    @Override
    public ILivingEntityData finalizeSpawn(IServerWorld world, DifficultyInstance diff, SpawnReason reason, @Nullable ILivingEntityData data, @Nullable CompoundNBT tag) {
        if (this.random.nextInt(1200) == 0) {
            this.setVariant(4); // Rare Blue
        } else {
            this.setVariant(this.random.nextInt(4));
        }
        return super.finalizeSpawn(world, diff, reason, data, tag);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new BreatheAirGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.2D, true));
        this.goalSelector.addGoal(2, new BreedGoal(this, 1.0D));
        this.goalSelector.addGoal(3, new RandomSwimmingGoal(this, 1.0D, 10));
        this.goalSelector.addGoal(4, new RandomWalkingGoal(this, 0.8D));
        this.goalSelector.addGoal(5, new LookAtGoal(this, PlayerEntity.class, 6.0F));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, DrownedEntity.class, true));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, GuardianEntity.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, SquidEntity.class, true));
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.getItem() == Items.TROPICAL_FISH_BUCKET;
    }

    @Override
    public ActionResultType mobInteract(PlayerEntity player, Hand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.getItem() == Items.WATER_BUCKET) {
            if (!this.level.isClientSide) {
                ItemStack bucket = new ItemStack(ModItems.AXOLOTL_BUCKET.get());
                bucket.getOrCreateTag().putInt("Variant", this.getVariant());
                if (!player.abilities.instabuild) {
                    stack.shrink(1);
                    if (stack.isEmpty()) player.setItemInHand(hand, bucket);
                    else if (!player.inventory.add(bucket)) player.drop(bucket, false);
                } else {
                    if (!player.inventory.contains(bucket)) {
                        player.inventory.add(bucket);
                    }
                }
                this.playSound(ModSounds.ITEM_BUCKET_FILL_AXOLOTL.get(), 1.0F, 1.0F);
                this.remove();
            }
            return ActionResultType.sidedSuccess(this.level.isClientSide);
        }
        return super.mobInteract(player, hand);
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

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit) {
            this.playSound(ModSounds.AXOLOTL_ATTACK.get(), 1.0F, 1.0F);
        }
        return hit;
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT nbt) {
        super.addAdditionalSaveData(nbt);
        nbt.putInt("Variant", this.getVariant());
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT nbt) {
        super.readAdditionalSaveData(nbt);
        this.setVariant(nbt.getInt("Variant"));
    }

    @Nullable
    @Override
    public AgeableEntity getBreedOffspring(ServerWorld world, AgeableEntity partner) {
        AxolotlEntity child = ModEntities.AXOLOTL.get().create(world);
        if (child != null) {
            child.setVariant(this.random.nextBoolean() ? this.getVariant() : ((AxolotlEntity) partner).getVariant());
        }
        return child;
    }

    public static boolean checkAxolotlSpawnRules(EntityType<AxolotlEntity> type, IWorld world, SpawnReason reason, BlockPos pos, Random rand) {
        return pos.getY() <= 60 && world.getFluidState(pos).isSource();
    }
}
