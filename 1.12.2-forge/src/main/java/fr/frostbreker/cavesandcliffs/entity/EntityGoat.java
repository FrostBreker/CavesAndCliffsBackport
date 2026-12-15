package fr.frostbreker.cavesandcliffs.entity;

import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import fr.frostbreker.cavesandcliffs.init.ModItems;
import fr.frostbreker.cavesandcliffs.init.ModSounds;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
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
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

import java.util.List;

/**
 * Vanilla 1.17 Goat: 2% screaming variant, high jumping (-10 fall damage),
 * ram attack with prepare + charge + knockback + horn drop on hard blocks, and milking.
 */
public class EntityGoat extends EntityAnimal {
    private static final DataParameter<Boolean> SCREAMING = EntityDataManager.createKey(EntityGoat.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> LEFT_HORN = EntityDataManager.createKey(EntityGoat.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> RIGHT_HORN = EntityDataManager.createKey(EntityGoat.class, DataSerializers.BOOLEAN);

    public EntityGoat(World world) {
        super(world);
        this.setSize(0.9F, 1.3F);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataManager.register(SCREAMING, this.rand.nextInt(50) == 0);
        this.dataManager.register(LEFT_HORN, true);
        this.dataManager.register(RIGHT_HORN, true);
    }

    public boolean isScreamingGoat() { return this.dataManager.get(SCREAMING); }
    public void setScreamingGoat(boolean screaming) { this.dataManager.set(SCREAMING, screaming); }
    public boolean hasLeftHorn() { return this.dataManager.get(LEFT_HORN); }
    public boolean hasRightHorn() { return this.dataManager.get(RIGHT_HORN); }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(10.0D);
        this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.25D);
    }

    @Override
    protected void initEntityAI() {
        this.tasks.addTask(0, new EntityAISwimming(this));
        this.tasks.addTask(1, new EntityAIPanic(this, 1.4D));
        this.tasks.addTask(2, new EntityAIMate(this, 1.0D));
        this.tasks.addTask(3, new EntityAITempt(this, 1.1D, Items.WHEAT, false));
        this.tasks.addTask(4, new EntityAIFollowParent(this, 1.1D));
        this.tasks.addTask(5, new AIRamTarget(this));
        this.tasks.addTask(6, new EntityAIWanderAvoidWater(this, 1.0D));
        this.tasks.addTask(7, new EntityAIWatchClosest(this, EntityPlayer.class, 6.0F));
        this.tasks.addTask(8, new EntityAILookIdle(this));
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (!this.world.isRemote && this.onGround && this.rand.nextInt(400) == 0) {
            this.motionY += 0.78D;
        }
    }

    @Override
    public void fall(float distance, float damageMultiplier) {
        super.fall(Math.max(0.0F, distance - 10.0F), damageMultiplier);
    }

    @Override
    public boolean isBreedingItem(ItemStack stack) {
        return stack.getItem() == Items.WHEAT;
    }

    public boolean dropHorn() {
        boolean left = hasLeftHorn();
        boolean right = hasRightHorn();
        if (!left && !right) return false;
        if (left) this.dataManager.set(LEFT_HORN, false);
        else this.dataManager.set(RIGHT_HORN, false);
        if (!this.world.isRemote) {
            this.entityDropItem(new ItemStack(ModItems.GOAT_HORN), 0.5F);
            this.world.playSound(null, this.getPosition(), ModSounds.GOAT_HORN_CALL, SoundCategory.NEUTRAL, 0.8F, 1.2F);
        }
        return true;
    }

    static boolean isHardHornBlock(Block b) {
        return b == Blocks.STONE || b == Blocks.COAL_ORE || b == Blocks.IRON_ORE || b == Blocks.EMERALD_ORE
                || b == Blocks.PACKED_ICE || b == Blocks.LOG || b == Blocks.LOG2
                || b == ModBlocks.COPPER_ORE || b == ModBlocks.DEEPSLATE_COPPER_ORE;
    }

    @Override
    public boolean processInteract(EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        if (stack.getItem() == Items.BUCKET && !this.isChild()) {
            player.playSound(SoundEvents.ENTITY_COW_MILK, 1.0F, 1.0F);
            if (!player.capabilities.isCreativeMode) {
                stack.shrink(1);
                ItemStack milk = new ItemStack(Items.MILK_BUCKET);
                if (stack.isEmpty()) player.setHeldItem(hand, milk);
                else if (!player.inventory.addItemStackToInventory(milk)) player.dropItem(milk, false);
            }
            return true;
        }
        return super.processInteract(player, hand);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setBoolean("IsScreamingGoat", isScreamingGoat());
        tag.setBoolean("HasLeftHorn", hasLeftHorn());
        tag.setBoolean("HasRightHorn", hasRightHorn());
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        setScreamingGoat(tag.getBoolean("IsScreamingGoat"));
        if (tag.hasKey("HasLeftHorn")) this.dataManager.set(LEFT_HORN, tag.getBoolean("HasLeftHorn"));
        if (tag.hasKey("HasRightHorn")) this.dataManager.set(RIGHT_HORN, tag.getBoolean("HasRightHorn"));
    }

    @Override
    public EntityAgeable createChild(EntityAgeable ageable) {
        EntityGoat child = new EntityGoat(this.world);
        boolean p1 = this.isScreamingGoat();
        boolean p2 = (ageable instanceof EntityGoat) && ((EntityGoat) ageable).isScreamingGoat();
        boolean screaming = (p1 && p2) || ((p1 || p2) ? this.rand.nextBoolean() : this.rand.nextInt(50) == 0);
        child.setScreamingGoat(screaming);
        return child;
    }

    /** Vanilla-style goat ram attack: prepare, charge, knockback, and horn snap against hard blocks. */
    private static class AIRamTarget extends EntityAIBase {
        private final EntityGoat goat;
        private EntityLivingBase target;
        private int cooldown;
        private int prepareTicks;
        private int chargeTicks;
        private double dirX;
        private double dirZ;

        AIRamTarget(EntityGoat goat) {
            this.goat = goat;
            this.cooldown = 200 + goat.rand.nextInt(400);
            this.setMutexBits(3);
        }

        private int nextCooldown() {
            return goat.isScreamingGoat()
                    ? 100 + goat.rand.nextInt(201)
                    : 600 + goat.rand.nextInt(1801);
        }

        @Override
        public boolean shouldExecute() {
            if (cooldown > 0) {
                cooldown--;
                return false;
            }
            if (goat.isChild()) return false;
            List<EntityLivingBase> candidates = goat.world.getEntitiesWithinAABB(EntityLivingBase.class,
                    goat.getEntityBoundingBox().grow(16.0D, 4.0D, 16.0D),
                    e -> e != goat && !(e instanceof EntityGoat) && e.isEntityAlive()
                            && (!(e instanceof EntityPlayer) || !((EntityPlayer) e).capabilities.disableDamage));
            EntityLivingBase best = null;
            double bestDist = Double.MAX_VALUE;
            for (EntityLivingBase e : candidates) {
                double d = goat.getDistanceSq(e);
                if (d >= 16.0D && d <= 256.0D && d < bestDist && goat.getEntitySenses().canSee(e)) {
                    best = e;
                    bestDist = d;
                }
            }
            if (best == null) {
                cooldown = 60;
                return false;
            }
            this.target = best;
            return true;
        }

        @Override
        public void startExecuting() {
            prepareTicks = 20;
            chargeTicks = 0;
            goat.getNavigator().clearPath();
        }

        @Override
        public boolean shouldContinueExecuting() {
            return target != null && target.isEntityAlive() && (prepareTicks > 0 || chargeTicks > 0);
        }

        @Override
        public void updateTask() {
            if (target == null) return;
            if (prepareTicks > 0) {
                prepareTicks--;
                goat.getLookHelper().setLookPositionWithEntity(target, 30.0F, 30.0F);
                goat.getNavigator().clearPath();
                if (prepareTicks == 0) {
                    double dx = target.posX - goat.posX;
                    double dz = target.posZ - goat.posZ;
                    double len = Math.sqrt(dx * dx + dz * dz);
                    if (len > 1.0E-4D) {
                        dirX = dx / len;
                        dirZ = dz / len;
                        chargeTicks = 35;
                    }
                }
                return;
            }
            if (chargeTicks > 0) {
                chargeTicks--;
                goat.motionX = dirX * 0.55D;
                goat.motionZ = dirZ * 0.55D;
                goat.rotationYaw = (float) (MathHelper.atan2(dirZ, dirX) * (180.0D / Math.PI)) - 90.0F;
                if (goat.getDistanceSq(target) < 2.5D) {
                    float dmg = goat.isChild() ? 1.0F : 2.0F;
                    target.attackEntityFrom(DamageSource.causeMobDamage(goat), dmg);
                    target.motionX += dirX * 1.4D;
                    target.motionY += 0.4D;
                    target.motionZ += dirZ * 1.4D;
                    target.velocityChanged = true;
                    chargeTicks = 0;
                } else if (goat.collidedHorizontally) {
                    BlockPos ahead = new BlockPos(goat.posX + dirX * 0.8D, goat.posY + 0.5D, goat.posZ + dirZ * 0.8D);
                    if (isHardHornBlock(goat.world.getBlockState(ahead).getBlock())) {
                        goat.dropHorn();
                    }
                    chargeTicks = 0;
                }
            }
        }

        @Override
        public void resetTask() {
            target = null;
            prepareTicks = 0;
            chargeTicks = 0;
            cooldown = nextCooldown();
        }
    }
}
