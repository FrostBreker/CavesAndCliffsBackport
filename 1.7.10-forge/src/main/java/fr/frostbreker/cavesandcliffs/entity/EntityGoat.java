package fr.frostbreker.cavesandcliffs.entity;

import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import fr.frostbreker.cavesandcliffs.init.ModItems;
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
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.List;

/**
 * Vanilla 1.17 Goat: 2% screaming variant, high jumping (-10 fall damage),
 * ram attack with prepare + charge + knockback + horn drop on hard blocks, and milking.
 */
public class EntityGoat extends EntityAnimal {
    public EntityGoat(World world) {
        super(world);
        this.setSize(0.9F, 1.3F);
        this.tasks.addTask(0, new EntityAISwimming(this));
        this.tasks.addTask(1, new EntityAIPanic(this, 1.4D));
        this.tasks.addTask(2, new EntityAIMate(this, 1.0D));
        this.tasks.addTask(3, new EntityAITempt(this, 1.1D, Items.wheat, false));
        this.tasks.addTask(4, new EntityAIFollowParent(this, 1.1D));
        this.tasks.addTask(5, new AIRamTarget(this));
        this.tasks.addTask(6, new EntityAIWander(this, 1.0D));
        this.tasks.addTask(7, new EntityAIWatchClosest(this, EntityPlayer.class, 6.0F));
        this.tasks.addTask(8, new EntityAILookIdle(this));
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(20, (byte) (this.rand.nextInt(50) == 0 ? 1 : 0));
        this.dataWatcher.addObject(21, (byte) 3); // bit 0 = left horn, bit 1 = right horn
    }

    public boolean isScreamingGoat() { return this.dataWatcher.getWatchableObjectByte(20) != 0; }
    public void setScreamingGoat(boolean screaming) { this.dataWatcher.updateObject(20, (byte) (screaming ? 1 : 0)); }
    public boolean hasLeftHorn() { return (this.dataWatcher.getWatchableObjectByte(21) & 1) != 0; }
    public boolean hasRightHorn() { return (this.dataWatcher.getWatchableObjectByte(21) & 2) != 0; }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(10.0D);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.25D);
    }

    @Override public boolean isAIEnabled() { return true; }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (!this.worldObj.isRemote && this.onGround && this.rand.nextInt(400) == 0) {
            this.motionY += 0.78D;
        }
    }

    @Override
    protected void fall(float distance) {
        super.fall(Math.max(0.0F, distance - 10.0F));
    }

    @Override
    public boolean isBreedingItem(ItemStack stack) {
        return stack != null && stack.getItem() == Items.wheat;
    }

    public boolean dropHorn() {
        byte flags = this.dataWatcher.getWatchableObjectByte(21);
        if (flags == 0) return false;
        if ((flags & 1) != 0) flags &= ~1;
        else flags &= ~2;
        this.dataWatcher.updateObject(21, flags);
        if (!this.worldObj.isRemote) {
            this.entityDropItem(new ItemStack(ModItems.GOAT_HORN), 0.5F);
            this.worldObj.playSoundAtEntity(this, "cavesandcliffs:item.goat_horn.sound.0", 0.8F, 1.2F);
        }
        return true;
    }

    static boolean isHardHornBlock(Block b) {
        return b == Blocks.stone || b == Blocks.coal_ore || b == Blocks.iron_ore || b == Blocks.emerald_ore
                || b == Blocks.packed_ice || b == Blocks.log || b == Blocks.log2
                || b == ModBlocks.COPPER_ORE || b == ModBlocks.DEEPSLATE_COPPER_ORE;
    }

    @Override
    public boolean interact(EntityPlayer player) {
        ItemStack stack = player.inventory.getCurrentItem();
        if (stack != null && stack.getItem() == Items.bucket && !this.isChild()) {
            if (!player.capabilities.isCreativeMode) {
                player.inventory.setInventorySlotContents(player.inventory.currentItem, new ItemStack(Items.milk_bucket));
            }
            return true;
        }
        return super.interact(player);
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
        if (tag.hasKey("HasLeftHorn") || tag.hasKey("HasRightHorn")) {
            byte flags = (byte) ((tag.getBoolean("HasLeftHorn") ? 1 : 0) | (tag.getBoolean("HasRightHorn") ? 2 : 0));
            this.dataWatcher.updateObject(21, flags);
        }
    }

    @Override
    public EntityAgeable createChild(EntityAgeable p) {
        EntityGoat child = new EntityGoat(this.worldObj);
        boolean p1 = this.isScreamingGoat();
        boolean p2 = (p instanceof EntityGoat) && ((EntityGoat) p).isScreamingGoat();
        boolean screaming = (p1 && p2) || ((p1 || p2) ? this.rand.nextBoolean() : this.rand.nextInt(50) == 0);
        child.setScreamingGoat(screaming);
        return child;
    }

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
        @SuppressWarnings("unchecked")
        public boolean shouldExecute() {
            if (cooldown > 0) {
                cooldown--;
                return false;
            }
            if (goat.isChild()) return false;
            List<EntityLivingBase> candidates = goat.worldObj.getEntitiesWithinAABB(EntityLivingBase.class,
                    goat.boundingBox.expand(16.0D, 4.0D, 16.0D));
            EntityLivingBase best = null;
            double bestDist = Double.MAX_VALUE;
            for (EntityLivingBase e : candidates) {
                if (e == goat || e instanceof EntityGoat || !e.isEntityAlive()) continue;
                if (e instanceof EntityPlayer && ((EntityPlayer) e).capabilities.disableDamage) continue;
                double d = goat.getDistanceSqToEntity(e);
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
            goat.getNavigator().clearPathEntity();
        }

        @Override
        public boolean continueExecuting() {
            return target != null && target.isEntityAlive() && (prepareTicks > 0 || chargeTicks > 0);
        }

        @Override
        public void updateTask() {
            if (target == null) return;
            if (prepareTicks > 0) {
                prepareTicks--;
                goat.getLookHelper().setLookPositionWithEntity(target, 30.0F, 30.0F);
                goat.getNavigator().clearPathEntity();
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
                goat.rotationYaw = (float) (Math.atan2(dirZ, dirX) * (180.0D / Math.PI)) - 90.0F;
                if (goat.getDistanceSqToEntity(target) < 2.5D) {
                    float dmg = goat.isChild() ? 1.0F : 2.0F;
                    target.attackEntityFrom(DamageSource.causeMobDamage(goat), dmg);
                    target.motionX += dirX * 1.4D;
                    target.motionY += 0.4D;
                    target.motionZ += dirZ * 1.4D;
                    target.velocityChanged = true;
                    chargeTicks = 0;
                } else if (goat.isCollidedHorizontally) {
                    int bx = MathHelper.floor_double(goat.posX + dirX * 0.8D);
                    int by = MathHelper.floor_double(goat.posY + 0.5D);
                    int bz = MathHelper.floor_double(goat.posZ + dirZ * 0.8D);
                    if (isHardHornBlock(goat.worldObj.getBlock(bx, by, bz))) {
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
