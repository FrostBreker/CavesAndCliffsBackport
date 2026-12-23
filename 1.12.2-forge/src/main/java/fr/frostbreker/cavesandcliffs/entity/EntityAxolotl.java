package fr.frostbreker.cavesandcliffs.entity;

import fr.frostbreker.cavesandcliffs.world.CaveBiomes;
import fr.frostbreker.cavesandcliffs.entity.ai.AxolotlGoals;
import fr.frostbreker.cavesandcliffs.event.AdvancementEvents;
import fr.frostbreker.cavesandcliffs.init.ModEntities;
import fr.frostbreker.cavesandcliffs.init.ModItems;
import fr.frostbreker.cavesandcliffs.init.ModSounds;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIFollowParent;
import net.minecraft.entity.ai.EntityAIMate;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.ai.EntityLookHelper;
import net.minecraft.entity.ai.EntityMoveHelper;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.init.MobEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.pathfinding.PathNavigateSwimmer;
import net.minecraft.pathfinding.PathNodeType;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;

/**
 * The 1.17 axolotl. Tropical fish do not swim in 1.12 and have no bucket: the axolotl eats the tropical fish item.
 */
public class EntityAxolotl extends EntityAnimal {
    public static final int COMMON_VARIANTS = 4;
    public static final int BLUE = 4;
    public static final DamageSource DRY_OUT = new DamageSource("dryout");
    private static final int TROPICAL_FISH = 2;
    private static final int PLAY_DEAD_TICKS = 200;
    private static final int HUNTING_COOLDOWN = 2400;
    private static final int TOTAL_AIR = 6000;
    private static final int REGEN_MAX = 2400;
    private static final DataParameter<Integer> VARIANT = EntityDataManager.createKey(EntityAxolotl.class, DataSerializers.VARINT);
    private static final DataParameter<Boolean> PLAYING_DEAD = EntityDataManager.createKey(EntityAxolotl.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> FROM_BUCKET = EntityDataManager.createKey(EntityAxolotl.class, DataSerializers.BOOLEAN);

    /** Client only: the last pose of each model part, so that the animations blend into each other. */
    public final Map<String, float[]> modelRotations = new HashMap<>();
    private final PathNavigate waterNavigator;
    private final PathNavigate groundNavigator;
    private int playDeadTicks;
    private int huntingCooldown;
    private boolean keepAir;

    public EntityAxolotl(World world) {
        super(world);
        this.setSize(0.75F, 0.42F);
        this.setPathPriority(PathNodeType.WATER, 0.0F);
        this.moveHelper = new MoveHelper(this);
        this.stepHeight = 1.0F;
        this.waterNavigator = new PathNavigateSwimmer(this, world);
        this.groundNavigator = this.navigator;
        this.setAir(TOTAL_AIR);
        EntityLookHelper look = new LookHelper(this);
        ModEntities.setLookHelper(this, look);
    }

    @Override
    protected PathNavigate createNavigator(World world) {
        PathNavigateGround ground = new PathNavigateGround(this, world);
        ground.setCanSwim(true);
        return ground;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getAttributeMap().registerAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(2.0D);
        this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(14.0D);
        this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(1.0D);
    }

    @Override
    protected void initEntityAI() {
        this.tasks.addTask(0, new AxolotlGoals.PlayDead(this));
        this.tasks.addTask(1, new EntityAIMate(this, 0.2D));
        this.tasks.addTask(2, new AxolotlGoals.Tempt(this, 0.5D));
        this.tasks.addTask(3, new EntityAIFollowParent(this, 0.6D));
        this.tasks.addTask(4, new AxolotlGoals.Attack(this, 0.6D));
        this.tasks.addTask(5, new AxolotlGoals.FindWater(this, 0.15D));
        this.tasks.addTask(6, new AxolotlGoals.Swim(this, 0.5D));
        this.tasks.addTask(6, new AxolotlGoals.Crawl(this, 0.15D));
        this.tasks.addTask(7, new EntityAIWatchClosest(this, EntityPlayer.class, 6.0F));
        this.targetTasks.addTask(1, new AxolotlGoals.FindTarget(this));
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataManager.register(VARIANT, 0);
        this.dataManager.register(PLAYING_DEAD, false);
        this.dataManager.register(FROM_BUCKET, false);
    }

    public int getVariant() {
        return this.dataManager.get(VARIANT);
    }

    public void setVariant(int variant) {
        this.dataManager.set(VARIANT, MathHelper.clamp(variant, 0, BLUE));
    }

    public boolean isPlayingDead() {
        return this.dataManager.get(PLAYING_DEAD);
    }

    public boolean isFromBucket() {
        return this.dataManager.get(FROM_BUCKET);
    }

    public void setFromBucket(boolean fromBucket) {
        this.dataManager.set(FROM_BUCKET, fromBucket);
    }

    // --- spawning ----------------------------------------------------------------------------

    /** A group shares two common variants and its members after the second one are babies. */
    @Nullable
    @Override
    public IEntityLivingData onInitialSpawn(DifficultyInstance difficulty, @Nullable IEntityLivingData data) {
        data = super.onInitialSpawn(difficulty, data);
        if (data instanceof GroupData) {
            GroupData group = (GroupData) data;
            if (++group.size > 2) {
                this.setGrowingAge(-24000);
            }
        } else {
            data = new GroupData(this.rand.nextInt(COMMON_VARIANTS), this.rand.nextInt(COMMON_VARIANTS));
        }
        int[] variants = ((GroupData) data).variants;
        this.setVariant(variants[this.rand.nextInt(variants.length)]);
        return data;
    }

    @Override
    public boolean isCreatureType(EnumCreatureType type, boolean forSpawnCount) {
        return forSpawnCount ? type == ModEntities.AXOLOTLS : super.isCreatureType(type, false);
    }

    /** Lush caves: over clay, in water. */
    @Override
    public boolean getCanSpawnHere() {
        BlockPos pos = new BlockPos(this);
        return this.world.getBlockState(pos.down()).getBlock() == Blocks.CLAY && CaveBiomes.at(this.world, pos) == CaveBiomes.Kind.LUSH;
    }

    @Override
    public boolean isNotColliding() {
        return this.world.checkNoEntityCollision(this.getEntityBoundingBox(), this);
    }

    @Override
    public float getBlockPathWeight(BlockPos pos) {
        return 0.0F;
    }

    @Override
    protected boolean canDespawn() {
        return !this.isFromBucket() && !this.hasCustomName();
    }

    // --- air ---------------------------------------------------------------------------------

    @Override
    public void onEntityUpdate() {
        this.keepAir = true;
        super.onEntityUpdate();
        this.keepAir = false;
        if (this.world.isRemote || this.isAIDisabled()) {
            return;
        }
        if (this.isEntityAlive() && !this.isWet()) {
            this.setAir(this.getAir() - 1);
            if (this.getAir() == -20) {
                this.setAir(0);
                this.attackEntityFrom(DRY_OUT, 2.0F);
            }
        } else if (this.getAir() != TOTAL_AIR) {
            this.setAir(TOTAL_AIR);
        }
    }

    /** The game gives 300 ticks of air to every entity out of the water. */
    @Override
    public void setAir(int air) {
        if (!this.keepAir) {
            super.setAir(air);
        }
    }

    /** A splash water bottle gives back 90 seconds of air. */
    public void rehydrate() {
        this.setAir(Math.min(this.getAir() + 1800, TOTAL_AIR));
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public boolean isPushedByWater() {
        return false;
    }

    // --- fight -------------------------------------------------------------------------------

    public boolean canHunt() {
        return this.huntingCooldown <= 0;
    }

    /** Called when the axolotl stops fighting: a player that killed its target nearby gets help. */
    public void onStopAttacking(EntityLivingBase victim) {
        this.huntingCooldown = HUNTING_COOLDOWN;
        if (!victim.isEntityAlive()) {
            DamageSource source = victim.getLastDamageSource();
            Entity killer = source == null ? null : source.getTrueSource();
            if (killer instanceof EntityPlayer && this.getEntityBoundingBox().grow(20.0D).intersects(killer.getEntityBoundingBox())) {
                this.applySupportingEffects((EntityPlayer) killer);
            }
        }
    }

    public void applySupportingEffects(EntityPlayer player) {
        PotionEffect current = player.getActivePotionEffect(MobEffects.REGENERATION);
        int duration = current == null ? 0 : current.getDuration();
        if (duration < REGEN_MAX) {
            player.addPotionEffect(new PotionEffect(MobEffects.REGENERATION, Math.min(REGEN_MAX, 100 + duration), 0));
        }
        player.removePotionEffect(MobEffects.MINING_FATIGUE);
        if (player instanceof EntityPlayerMP) {
            AdvancementEvents.grant((EntityPlayerMP) player, "husbandry/kill_axolotl_target");
        }
    }

    @Override
    protected void updateAITasks() {
        PathNavigate wanted = this.isInWater() ? this.waterNavigator : this.groundNavigator;
        if (this.navigator != wanted) {
            this.navigator.clearPath();
            this.navigator = wanted;
        }
        super.updateAITasks();
        if (this.huntingCooldown > 0) this.huntingCooldown--;
        if (this.isInLove()) this.playDeadTicks = 0;
        if (this.playDeadTicks > 0) this.playDeadTicks--;
        boolean dead = this.playDeadTicks > 0;
        this.dataManager.set(PLAYING_DEAD, dead);
        if (dead && this.ticksExisted % 5 == 0) {
            for (EntityLiving mob : this.world.getEntitiesWithinAABB(EntityLiving.class, this.getEntityBoundingBox().grow(16.0D), m -> m.getAttackTarget() == this)) {
                mob.setAttackTarget(null);
            }
        }
    }

    /** One hit out of three, underwater, makes the axolotl play dead when it is weak enough. */
    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        float health = this.getHealth();
        if (!this.world.isRemote && !this.isAIDisabled() && this.rand.nextInt(3) == 0
                && (this.rand.nextInt(3) < amount || health / this.getMaxHealth() < 0.5F)
                && amount < health && this.isInWater()
                && (source.getTrueSource() != null || source.getImmediateSource() != null) && !this.isPlayingDead()) {
            this.playDead();
        }
        return super.attackEntityFrom(source, amount);
    }

    public void playDead() {
        this.playDeadTicks = PLAY_DEAD_TICKS;
        this.addPotionEffect(new PotionEffect(MobEffects.REGENERATION, PLAY_DEAD_TICKS, 0));
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        boolean hit = target.attackEntityFrom(DamageSource.causeMobDamage(this), (int) this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).getAttributeValue());
        if (hit) {
            this.applyEnchantments(this, target);
            this.playSound(ModSounds.AXOLOTL_ATTACK, 1.0F, 1.0F);
        }
        return hit;
    }

    // --- movement ----------------------------------------------------------------------------

    @Override
    public void travel(float strafe, float vertical, float forward) {
        if (this.isServerWorld() && this.isInWater()) {
            this.moveRelative(strafe, vertical, forward, this.getAIMoveSpeed());
            this.move(MoverType.SELF, this.motionX, this.motionY, this.motionZ);
            this.motionX *= 0.9D;
            this.motionY *= 0.9D;
            this.motionZ *= 0.9D;
        } else {
            super.travel(strafe, vertical, forward);
        }
    }

    @Override
    public int getVerticalFaceSpeed() {
        return 1;
    }

    @Override
    public int getHorizontalFaceSpeed() {
        return 1;
    }

    @Override
    public float getEyeHeight() {
        return this.height * 0.655F;
    }

    // --- interactions ------------------------------------------------------------------------

    @Override
    public boolean isBreedingItem(ItemStack stack) {
        return stack.getItem() == Items.FISH && stack.getMetadata() == TROPICAL_FISH;
    }

    @Override
    public boolean processInteract(EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        if (stack.getItem() == Items.WATER_BUCKET && this.isEntityAlive()) {
            this.playSound(ModSounds.ITEM_BUCKET_FILL_AXOLOTL, 1.0F, 1.0F);
            ItemStack bucket = new ItemStack(ModItems.AXOLOTL_BUCKET);
            this.saveToBucket(bucket);
            // Like vanilla, a creative player keeps the water bucket and gets one axolotl bucket.
            if (player.capabilities.isCreativeMode) {
                if (!player.inventory.hasItemStack(bucket)) {
                    player.inventory.addItemStackToInventory(bucket.copy());
                }
            } else {
                stack.shrink(1);
                if (stack.isEmpty()) {
                    player.setHeldItem(hand, bucket);
                } else if (!player.inventory.addItemStackToInventory(bucket)) {
                    player.dropItem(bucket, false);
                }
            }
            if (player instanceof EntityPlayerMP) {
                AdvancementEvents.grant((EntityPlayerMP) player, "husbandry/axolotl_in_a_bucket");
            }
            this.setDead();
            return true;
        }
        return super.processInteract(player, hand);
    }

    public void saveToBucket(ItemStack bucket) {
        if (this.hasCustomName()) {
            bucket.setStackDisplayName(this.getCustomNameTag());
        }
        NBTTagCompound tag = bucket.hasTagCompound() ? bucket.getTagCompound() : new NBTTagCompound();
        if (this.isAIDisabled()) tag.setBoolean("NoAI", true);
        if (this.isSilent()) tag.setBoolean("Silent", true);
        if (this.hasNoGravity()) tag.setBoolean("NoGravity", true);
        if (this.isGlowing()) tag.setBoolean("Glowing", true);
        if (this.getIsInvulnerable()) tag.setBoolean("Invulnerable", true);
        tag.setFloat("Health", this.getHealth());
        tag.setInteger("Variant", this.getVariant());
        tag.setInteger("Age", this.getGrowingAge());
        if (this.huntingCooldown > 0) tag.setLong("HuntingCooldown", this.huntingCooldown);
        bucket.setTagCompound(tag);
    }

    public void loadFromBucket(NBTTagCompound tag) {
        if (tag.hasKey("NoAI")) this.setNoAI(tag.getBoolean("NoAI"));
        if (tag.hasKey("Silent")) this.setSilent(tag.getBoolean("Silent"));
        if (tag.hasKey("NoGravity")) this.setNoGravity(tag.getBoolean("NoGravity"));
        if (tag.hasKey("Glowing")) this.setGlowing(tag.getBoolean("Glowing"));
        if (tag.hasKey("Invulnerable")) this.setEntityInvulnerable(tag.getBoolean("Invulnerable"));
        if (tag.hasKey("Health", 99)) this.setHealth(tag.getFloat("Health"));
        this.setVariant(tag.getInteger("Variant"));
        if (tag.hasKey("Age")) this.setGrowingAge(tag.getInteger("Age"));
        if (tag.hasKey("HuntingCooldown")) this.huntingCooldown = (int) tag.getLong("HuntingCooldown");
    }

    /** One baby out of 1200 is blue, the others take the variant of one parent. */
    @Nullable
    @Override
    public EntityAgeable createChild(EntityAgeable partner) {
        EntityAxolotl child = new EntityAxolotl(this.world);
        if (this.rand.nextInt(1200) == 0) {
            child.setVariant(BLUE);
        } else {
            child.setVariant(this.rand.nextBoolean() || !(partner instanceof EntityAxolotl) ? this.getVariant() : ((EntityAxolotl) partner).getVariant());
        }
        child.enablePersistence();
        return child;
    }

    // --- save and sounds ---------------------------------------------------------------------

    @Override
    public void writeEntityToNBT(NBTTagCompound nbt) {
        super.writeEntityToNBT(nbt);
        nbt.setInteger("Variant", this.getVariant());
        nbt.setBoolean("FromBucket", this.isFromBucket());
        nbt.setInteger("PlayDeadTicks", this.playDeadTicks);
        nbt.setInteger("HuntingCooldown", this.huntingCooldown);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nbt) {
        super.readEntityFromNBT(nbt);
        this.setVariant(nbt.getInteger("Variant"));
        this.setFromBucket(nbt.getBoolean("FromBucket"));
        this.playDeadTicks = nbt.getInteger("PlayDeadTicks");
        this.huntingCooldown = nbt.getInteger("HuntingCooldown");
    }

    @Override
    public void playLivingSound() {
        if (!this.isPlayingDead()) {
            super.playLivingSound();
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.isInWater() ? ModSounds.AXOLOTL_IDLE_WATER : ModSounds.AXOLOTL_IDLE_AIR;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.AXOLOTL_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.AXOLOTL_DEATH;
    }

    @Override
    protected SoundEvent getSwimSound() {
        return ModSounds.AXOLOTL_SWIM;
    }

    @Override
    protected SoundEvent getSplashSound() {
        return ModSounds.AXOLOTL_SPLASH;
    }

    private static final class GroupData implements IEntityLivingData {
        final int[] variants;
        int size = 1;

        GroupData(int... variants) {
            this.variants = variants;
        }
    }

    /** Vanilla {@code SmoothSwimmingLookControl}: the head keeps the pitch of the body while it swims. */
    private static final class LookHelper extends EntityLookHelper {
        private static final int MAX_YAW = 20;
        private final EntityAxolotl axolotl;
        private double x;
        private double y;
        private double z;
        private float yawSpeed;
        private float pitchSpeed;
        private boolean looking;

        LookHelper(EntityAxolotl axolotl) {
            super(axolotl);
            this.axolotl = axolotl;
        }

        @Override
        public void setLookPositionWithEntity(Entity entity, float yaw, float pitch) {
            double height = entity instanceof EntityLivingBase ? entity.posY + entity.getEyeHeight() : (entity.getEntityBoundingBox().minY + entity.getEntityBoundingBox().maxY) / 2.0D;
            this.setLookPosition(entity.posX, height, entity.posZ, yaw, pitch);
        }

        @Override
        public void setLookPosition(double x, double y, double z, float yaw, float pitch) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.yawSpeed = yaw;
            this.pitchSpeed = pitch;
            this.looking = true;
        }

        @Override
        public boolean getIsLooking() {
            return this.looking;
        }

        @Override
        public void onUpdateLook() {
            EntityAxolotl mob = this.axolotl;
            if (mob.isPlayingDead()) {
                return;
            }
            if (this.looking) {
                this.looking = false;
                double dx = this.x - mob.posX;
                double dy = this.y - (mob.posY + mob.getEyeHeight());
                double dz = this.z - mob.posZ;
                float yaw = (float) (MathHelper.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
                float pitch = (float) -(MathHelper.atan2(dy, MathHelper.sqrt(dx * dx + dz * dz)) * (180.0D / Math.PI));
                mob.rotationYawHead = turn(mob.rotationYawHead, yaw + 20.0F, this.yawSpeed);
                mob.rotationPitch = turn(mob.rotationPitch, pitch + 10.0F, this.pitchSpeed);
            } else {
                if (mob.getNavigator().noPath()) {
                    mob.rotationPitch = turn(mob.rotationPitch, 0.0F, 5.0F);
                }
                mob.rotationYawHead = turn(mob.rotationYawHead, mob.renderYawOffset, 10.0F);
            }
            float difference = MathHelper.wrapDegrees(mob.rotationYawHead - mob.renderYawOffset);
            if (difference < -MAX_YAW) {
                mob.renderYawOffset -= 4.0F;
            } else if (difference > MAX_YAW) {
                mob.renderYawOffset += 4.0F;
            }
        }
    }

    static float turn(float from, float to, float max) {
        return from + MathHelper.clamp(MathHelper.wrapDegrees(to - from), -max, max);
    }

    /** Vanilla 1.17 smooth swimming: the body turns slowly and pitches towards its goal. */
    private static final class MoveHelper extends EntityMoveHelper {
        /** Vanilla uses 0.15 for every walk on land. */
        private static final double MAX_LAND_SPEED = 0.15D;
        private final EntityAxolotl axolotl;

        MoveHelper(EntityAxolotl axolotl) {
            super(axolotl);
            this.axolotl = axolotl;
        }

        @Override
        public void onUpdateMoveHelper() {
            EntityAxolotl mob = this.axolotl;
            if (mob.isPlayingDead()) {
                return;
            }
            if (this.action != Action.MOVE_TO || mob.getNavigator().noPath()) {
                mob.setAIMoveSpeed(0.0F);
                mob.setMoveStrafing(0.0F);
                mob.setMoveVertical(0.0F);
                mob.setMoveForward(0.0F);
                return;
            }
            double dx = this.posX - mob.posX;
            double dy = this.posY - mob.posY;
            double dz = this.posZ - mob.posZ;
            if (dx * dx + dy * dy + dz * dz < 2.5000003E-7D) {
                mob.setMoveForward(0.0F);
                return;
            }
            float yaw = (float) (MathHelper.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
            mob.rotationYaw = this.limitAngle(mob.rotationYaw, yaw, 10.0F);
            mob.renderYawOffset = mob.rotationYaw;
            mob.rotationYawHead = mob.rotationYaw;
            double attribute = mob.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).getAttributeValue();
            if (mob.isInWater()) {
                float speed = (float) (this.speed * attribute);
                mob.setAIMoveSpeed(speed * 0.1F);
                float pitch = -((float) (MathHelper.atan2(dy, MathHelper.sqrt(dx * dx + dz * dz)) * (180.0D / Math.PI)));
                mob.rotationPitch = turn(mob.rotationPitch, MathHelper.clamp(MathHelper.wrapDegrees(pitch), -85.0F, 85.0F), 5.0F);
                float radians = mob.rotationPitch * ((float) Math.PI / 180.0F);
                mob.setMoveForward(MathHelper.cos(radians) * speed);
                mob.setMoveVertical(-MathHelper.sin(radians) * speed);
            } else {
                mob.setMoveVertical(0.0F);
                mob.setAIMoveSpeed((float) (Math.min(this.speed, MAX_LAND_SPEED) * attribute * 0.5D));
            }
        }
    }
}
