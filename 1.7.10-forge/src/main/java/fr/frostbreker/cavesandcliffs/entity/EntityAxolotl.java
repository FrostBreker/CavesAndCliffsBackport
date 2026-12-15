package fr.frostbreker.cavesandcliffs.entity;

import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import fr.frostbreker.cavesandcliffs.init.ModItems;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMate;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAITempt;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.List;

/**
 * Vanilla 1.17 Axolotl: 5 variants (1/1200 blue), tropical fish breeding, bucket NBT persistence,
 * play-dead regeneration when hurt in water, hunting aquatic mobs + player regeneration buff,
 * and 5-minute out-of-water dryness timer.
 */
public class EntityAxolotl extends EntityAnimal {
    private static final int MAX_DRY_TICKS = 6000;
    private int playDeadTicks;
    private int dryTicks;
    private int huntCooldown;

    public EntityAxolotl(World world) {
        super(world);
        this.setSize(0.75F, 0.42F);
        this.tasks.addTask(0, new EntityAISwimming(this));
        this.tasks.addTask(1, new EntityAIMate(this, 1.0D));
        this.tasks.addTask(2, new EntityAITempt(this, 1.1D, Items.fish, false));
        this.tasks.addTask(3, new EntityAIAttackOnCollide(this, 1.2D, false) {
            @Override
            public boolean shouldExecute() {
                return !isPlayingDead() && huntCooldown <= 0 && super.shouldExecute();
            }

            @Override
            public boolean continueExecuting() {
                return !isPlayingDead() && super.continueExecuting();
            }
        });
        this.tasks.addTask(4, new EntityAIWander(this, 0.8D) {
            @Override
            public boolean shouldExecute() {
                return !isPlayingDead() && super.shouldExecute();
            }
        });
        this.tasks.addTask(5, new EntityAIWatchClosest(this, EntityPlayer.class, 6.0F));
        this.tasks.addTask(6, new EntityAILookIdle(this));

        this.targetTasks.addTask(1, new EntityAINearestAttackableTarget(this, EntitySquid.class, 10, true) {
            @Override
            public boolean shouldExecute() {
                return !isPlayingDead() && huntCooldown <= 0 && super.shouldExecute();
            }
        });
        this.targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityGlowSquid.class, 10, true) {
            @Override
            public boolean shouldExecute() {
                return !isPlayingDead() && huntCooldown <= 0 && super.shouldExecute();
            }
        });
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(20, this.rand.nextInt(1200) == 0 ? 4 : this.rand.nextInt(4));
        this.dataWatcher.addObject(21, (byte) 0);
    }

    public int getVariant() { return this.dataWatcher.getWatchableObjectInt(20); }
    public void setVariant(int v) { this.dataWatcher.updateObject(20, Math.max(0, Math.min(4, v))); }

    public boolean isPlayingDead() { return this.dataWatcher.getWatchableObjectByte(21) != 0; }
    public void setPlayingDead(boolean playingDead) { this.dataWatcher.updateObject(21, (byte) (playingDead ? 1 : 0)); }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(14.0D);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.25D);
        this.getAttributeMap().registerAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(2.0D);
    }

    @Override public boolean isAIEnabled() { return true; }
    @Override public boolean canBreatheUnderwater() { return true; }

    @Override
    public boolean isBreedingItem(ItemStack stack) {
        // Clownfish / Tropical Fish is Items.fish metadata 2 in 1.7.10
        return stack != null && stack.getItem() == Items.fish && stack.getItemDamage() == 2;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (this.worldObj.isRemote) return;

        if (huntCooldown > 0) huntCooldown--;

        if (playDeadTicks > 0) {
            playDeadTicks--;
            this.getNavigator().clearPathEntity();
            this.setAttackTarget(null);
            if (playDeadTicks % 10 == 0) {
                List<EntityLiving> mobs = this.worldObj.getEntitiesWithinAABB(EntityLiving.class,
                        this.boundingBox.expand(16.0D, 16.0D, 16.0D));
                for (EntityLiving m : mobs) {
                    if (m.getAttackTarget() == this) {
                        m.setAttackTarget(null);
                    }
                }
            }
            if (playDeadTicks == 0) {
                setPlayingDead(false);
            }
        }

        int bx = MathHelper.floor_double(this.posX);
        int by = MathHelper.floor_double(this.posY);
        int bz = MathHelper.floor_double(this.posZ);
        if (this.isInWater() || this.worldObj.canLightningStrikeAt(bx, by, bz)) {
            dryTicks = 0;
        } else {
            dryTicks++;
            if (dryTicks > MAX_DRY_TICKS && dryTicks % 20 == 0) {
                this.attackEntityFrom(DamageSource.drown, 2.0F);
            }
        }
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        boolean hurt = super.attackEntityFrom(source, amount);
        if (hurt && !this.worldObj.isRemote && this.isInWater() && !isPlayingDead() && this.isEntityAlive()) {
            if (this.getHealth() < this.getMaxHealth() * 0.5F || this.rand.nextInt(3) == 0) {
                playDeadTicks = 200;
                setPlayingDead(true);
                this.addPotionEffect(new PotionEffect(Potion.regeneration.id, 200, 0));
                this.setAttackTarget(null);
                this.getNavigator().clearPathEntity();
            }
        }
        return hurt;
    }

    @Override
    @SuppressWarnings("unchecked")
    public boolean attackEntityAsMob(Entity entityIn) {
        float dmg = (float) this.getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue();
        boolean hit = entityIn.attackEntityFrom(DamageSource.causeMobDamage(this), dmg);
        if (hit && entityIn instanceof EntityLivingBase && !entityIn.isEntityAlive()) {
            huntCooldown = 2400;
            List<EntityPlayer> players = this.worldObj.getEntitiesWithinAABB(EntityPlayer.class,
                    this.boundingBox.expand(10.0D, 10.0D, 10.0D));
            for (EntityPlayer p : players) {
                PotionEffect existing = p.getActivePotionEffect(Potion.regeneration);
                int dur = Math.min(2400, (existing != null ? existing.getDuration() : 0) + 100);
                p.addPotionEffect(new PotionEffect(Potion.regeneration.id, dur, 0));
                p.removePotionEffect(Potion.digSlowdown.id);
            }
        }
        return hit;
    }

    @Override
    public boolean getCanSpawnHere() {
        int x = MathHelper.floor_double(this.posX);
        int y = MathHelper.floor_double(this.boundingBox.minY);
        int z = MathHelper.floor_double(this.posZ);
        if (y >= 63 || this.worldObj.canBlockSeeTheSky(x, y, z)) return false;
        if (this.worldObj.getBlock(x, y, z).getMaterial() != Material.water) return false;
        int fy = y - 1;
        while (fy > 0 && this.worldObj.getBlock(x, fy, z).getMaterial() == Material.water) fy--;
        Block below = this.worldObj.getBlock(x, fy, z);
        return below == Blocks.clay || below == ModBlocks.MOSS_BLOCK;
    }

    public void saveToBucketTag(ItemStack bucket) {
        NBTTagCompound tag = bucket.hasTagCompound() ? bucket.getTagCompound() : new NBTTagCompound();
        tag.setInteger("Variant", this.getVariant());
        tag.setInteger("Age", this.getGrowingAge());
        tag.setFloat("Health", this.getHealth());
        if (this.hasCustomNameTag()) {
            bucket.setStackDisplayName(this.getCustomNameTag());
        }
        bucket.setTagCompound(tag);
    }

    public void loadFromBucketTag(NBTTagCompound tag) {
        if (tag == null) return;
        if (tag.hasKey("Variant")) this.setVariant(tag.getInteger("Variant"));
        if (tag.hasKey("Age")) this.setGrowingAge(tag.getInteger("Age"));
        if (tag.hasKey("Health")) this.setHealth(Math.max(1.0F, Math.min(this.getMaxHealth(), tag.getFloat("Health"))));
    }

    @Override
    public boolean interact(EntityPlayer player) {
        ItemStack stack = player.inventory.getCurrentItem();
        if (stack != null && stack.getItem() == Items.water_bucket) {
            if (!this.worldObj.isRemote) {
                ItemStack b = new ItemStack(ModItems.AXOLOTL_BUCKET);
                saveToBucketTag(b);
                if (!player.capabilities.isCreativeMode) {
                    player.inventory.setInventorySlotContents(player.inventory.currentItem, b);
                } else {
                    player.inventory.addItemStackToInventory(b);
                }
                this.setDead();
            }
            return true;
        }
        return super.interact(player);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger("Variant", getVariant());
        tag.setInteger("PlayDeadTicks", playDeadTicks);
        tag.setInteger("DryTicks", dryTicks);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        setVariant(tag.getInteger("Variant"));
        playDeadTicks = tag.getInteger("PlayDeadTicks");
        setPlayingDead(playDeadTicks > 0);
        dryTicks = tag.getInteger("DryTicks");
    }

    @Override
    public EntityAgeable createChild(EntityAgeable p) {
        EntityAxolotl child = new EntityAxolotl(this.worldObj);
        if (this.rand.nextInt(1200) == 0) {
            child.setVariant(4);
        } else if (p instanceof EntityAxolotl && this.rand.nextBoolean()) {
            child.setVariant(((EntityAxolotl) p).getVariant());
        } else {
            child.setVariant(this.getVariant());
        }
        return child;
    }
}
