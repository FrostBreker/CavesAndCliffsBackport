package fr.frostbreker.cavesandcliffs.entity;

import fr.frostbreker.cavesandcliffs.entity.ai.LongJumpGoal;
import fr.frostbreker.cavesandcliffs.entity.ai.RamGoal;
import fr.frostbreker.cavesandcliffs.init.ModSounds;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIFollowParent;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMate;
import net.minecraft.entity.ai.EntityAIPanic;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAITempt;
import net.minecraft.entity.ai.EntityAIWanderAvoidWater;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.pathfinding.PathNodeType;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;

/** The 1.17 goat: it jumps from rock to rock and rams what stands still. */
public class EntityGoat extends EntityAnimal {
    private static final byte EVENT_LOWER_HEAD = 58;
    private static final byte EVENT_RAISE_HEAD = 59;
    private static final int FALL_DAMAGE_REDUCTION = 10;
    private static final int MAX_HEAD_YAW = 15;
    private static final DataParameter<Boolean> IS_SCREAMING_GOAT = EntityDataManager.createKey(EntityGoat.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> LONG_JUMPING = EntityDataManager.createKey(EntityGoat.class, DataSerializers.BOOLEAN);

    private boolean loweringHead;
    private int lowerHeadTick;
    private int ramCooldown;
    private int longJumpCooldown;

    public EntityGoat(World world) {
        super(world);
        this.setSize(0.9F, 1.3F);
        ((PathNavigateGround) this.getNavigator()).setCanSwim(true);
        // Goats avoid powder snow.
        this.setPathPriority(PathNodeType.DANGER_OTHER, -1.0F);
        this.ramCooldown = MathHelper.getInt(this.rand, 600, 6000);
        this.longJumpCooldown = MathHelper.getInt(this.rand, 600, 1200);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getAttributeMap().registerAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(2.0D);
        this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(10.0D);
        this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.2D);
    }

    @Override
    protected void initEntityAI() {
        this.tasks.addTask(0, new EntityAISwimming(this));
        this.tasks.addTask(1, new EntityAIPanic(this, 2.0D));
        this.tasks.addTask(2, new EntityAIMate(this, 1.0D));
        this.tasks.addTask(3, new EntityAITempt(this, 1.25D, Items.WHEAT, false));
        this.tasks.addTask(4, new RamGoal(this));
        this.tasks.addTask(5, new LongJumpGoal(this));
        this.tasks.addTask(6, new EntityAIFollowParent(this, 1.25D));
        this.tasks.addTask(7, new EntityAIWanderAvoidWater(this, 1.0D));
        this.tasks.addTask(8, new EntityAIWatchClosest(this, EntityPlayer.class, 6.0F));
        this.tasks.addTask(9, new EntityAILookIdle(this));
    }

    @Override
    protected void updateAITasks() {
        super.updateAITasks();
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

    /** The scream of a screaming goat, or the other sound. */
    public SoundEvent pick(SoundEvent normal, SoundEvent screaming) {
        return this.isScreamingGoat() ? screaming : normal;
    }

    // --- long jump -------------------------------------------------------------------------

    public boolean isLongJumping() {
        return this.dataManager.get(LONG_JUMPING);
    }

    public void setLongJumping(boolean jumping) {
        this.dataManager.set(LONG_JUMPING, jumping);
        this.setScaleForAge(this.isChild());
    }

    @Override
    public void notifyDataManagerChange(DataParameter<?> key) {
        if (LONG_JUMPING.equals(key)) {
            this.setScaleForAge(this.isChild());
        }
        super.notifyDataManagerChange(key);
    }

    @Override
    public void setScaleForAge(boolean child) {
        this.setScale((child ? 0.5F : 1.0F) * (this.isLongJumping() ? 0.7F : 1.0F));
    }

    /** A long jump keeps its horizontal speed: vanilla 1.17 {@code discardFriction}. */
    @Override
    public void travel(float strafe, float vertical, float forward) {
        if (!this.isLongJumping() || !this.isServerWorld() || this.isInWater() || this.isInLava()) {
            super.travel(strafe, vertical, forward);
            return;
        }
        this.move(MoverType.SELF, this.motionX, this.motionY, this.motionZ);
        if (!this.hasNoGravity()) {
            this.motionY -= 0.08D;
        }
        this.prevLimbSwingAmount = this.limbSwingAmount;
        double dx = this.posX - this.prevPosX;
        double dz = this.posZ - this.prevPosZ;
        this.limbSwingAmount += (Math.min(MathHelper.sqrt(dx * dx + dz * dz) * 4.0F, 1.0F) - this.limbSwingAmount) * 0.4F;
        this.limbSwing += this.limbSwingAmount;
    }

    // --- ram -------------------------------------------------------------------------------

    public void setLoweringHead(boolean lowering) {
        this.world.setEntityState(this, lowering ? EVENT_LOWER_HEAD : EVENT_RAISE_HEAD);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void handleStatusUpdate(byte id) {
        if (id == EVENT_LOWER_HEAD) {
            this.loweringHead = true;
        } else if (id == EVENT_RAISE_HEAD) {
            this.loweringHead = false;
        } else {
            super.handleStatusUpdate(id);
        }
    }

    @Override
    public void onLivingUpdate() {
        this.lowerHeadTick = MathHelper.clamp(this.lowerHeadTick + (this.loweringHead ? 1 : -2), 0, 20);
        super.onLivingUpdate();
    }

    /** Head pitch while the goat gets ready to ram, in radians. */
    public float getRammingXHeadRot() {
        return this.lowerHeadTick / 20.0F * 30.0F * ((float) Math.PI / 180.0F);
    }

    // --- body ------------------------------------------------------------------------------

    @Override
    public void setGrowingAge(int age) {
        super.setGrowingAge(age);
        this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(age < 0 ? 1.0D : 2.0D);
    }

    @Override
    public void fall(float distance, float multiplier) {
        super.fall(multiplier > 0.0F ? distance - FALL_DAMAGE_REDUCTION / multiplier : distance, multiplier);
    }

    @Override
    public int getHorizontalFaceSpeed() {
        return MAX_HEAD_YAW;
    }

    @Override
    public void setRotationYawHead(float yaw) {
        super.setRotationYawHead(this.renderYawOffset + MathHelper.clamp(MathHelper.wrapDegrees(yaw - this.renderYawOffset), -MAX_HEAD_YAW, MAX_HEAD_YAW));
    }

    @Override
    public boolean processInteract(EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        if (stack.getItem() == Items.BUCKET && !this.isChild()) {
            player.playSound(this.pick(ModSounds.GOAT_MILK, ModSounds.GOAT_SCREAMING_MILK), 1.0F, 1.0F);
            ItemStack milk = new ItemStack(Items.MILK_BUCKET);
            if (player.capabilities.isCreativeMode) {
                if (!player.inventory.hasItemStack(milk)) {
                    player.inventory.addItemStackToInventory(milk);
                }
            } else {
                stack.shrink(1);
                if (stack.isEmpty()) {
                    player.setHeldItem(hand, milk);
                } else if (!player.inventory.addItemStackToInventory(milk)) {
                    player.dropItem(milk, false);
                }
            }
            return true;
        }
        boolean food = this.isBreedingItem(stack);
        boolean result = super.processInteract(player, hand);
        if (food && result && !this.world.isRemote) {
            this.world.playSound(null, this.posX, this.posY, this.posZ, this.pick(ModSounds.GOAT_EAT, ModSounds.GOAT_SCREAMING_EAT),
                    SoundCategory.NEUTRAL, 1.0F, MathHelper.nextFloat(this.rand, 0.8F, 1.2F));
        }
        return result;
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataManager.register(IS_SCREAMING_GOAT, false);
        this.dataManager.register(LONG_JUMPING, false);
    }

    public boolean isScreamingGoat() {
        return this.dataManager.get(IS_SCREAMING_GOAT);
    }

    public void setScreamingGoat(boolean screaming) {
        this.dataManager.set(IS_SCREAMING_GOAT, screaming);
    }

    /** Vanilla: 2 % of goats are screaming goats. */
    @Nullable
    @Override
    public IEntityLivingData onInitialSpawn(DifficultyInstance difficulty, @Nullable IEntityLivingData data) {
        this.setScreamingGoat(this.rand.nextDouble() < 0.02D);
        return super.onInitialSpawn(difficulty, data);
    }

    private static boolean canSpawnOn(Block block) {
        return block == Blocks.GRASS || block == Blocks.STONE || block == Blocks.SNOW || block == Blocks.SNOW_LAYER || block == Blocks.PACKED_ICE || block == Blocks.GRAVEL;
    }

    @Override
    public float getBlockPathWeight(BlockPos pos) {
        return canSpawnOn(this.world.getBlockState(pos.down()).getBlock()) ? 10.0F : this.world.getLightBrightness(pos) - 0.5F;
    }

    @Override
    public boolean getCanSpawnHere() {
        BlockPos pos = new BlockPos(this.posX, this.getEntityBoundingBox().minY, this.posZ);
        return canSpawnOn(this.world.getBlockState(pos.down()).getBlock()) && this.world.getLight(pos) > 8;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nbt) {
        super.writeEntityToNBT(nbt);
        nbt.setBoolean("IsScreamingGoat", this.isScreamingGoat());
        nbt.setInteger("RamCooldown", this.ramCooldown);
        nbt.setInteger("LongJumpCooldown", this.longJumpCooldown);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nbt) {
        super.readEntityFromNBT(nbt);
        this.setScreamingGoat(nbt.getBoolean("IsScreamingGoat"));
        if (nbt.hasKey("RamCooldown")) this.ramCooldown = nbt.getInteger("RamCooldown");
        if (nbt.hasKey("LongJumpCooldown")) this.longJumpCooldown = nbt.getInteger("LongJumpCooldown");
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.pick(ModSounds.GOAT_AMBIENT, ModSounds.GOAT_SCREAMING_AMBIENT);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.pick(ModSounds.GOAT_HURT, ModSounds.GOAT_SCREAMING_HURT);
    }

    @Override
    protected SoundEvent getDeathSound() {
        return this.pick(ModSounds.GOAT_DEATH, ModSounds.GOAT_SCREAMING_DEATH);
    }

    @Override
    protected void playStepSound(BlockPos pos, Block block) {
        this.playSound(ModSounds.GOAT_STEP, 0.15F, 1.0F);
    }

    @Nullable
    @Override
    public EntityAgeable createChild(EntityAgeable partner) {
        EntityGoat child = new EntityGoat(this.world);
        child.setScreamingGoat(partner instanceof EntityGoat && ((EntityGoat) partner).isScreamingGoat() || this.rand.nextDouble() < 0.02D);
        return child;
    }
}
