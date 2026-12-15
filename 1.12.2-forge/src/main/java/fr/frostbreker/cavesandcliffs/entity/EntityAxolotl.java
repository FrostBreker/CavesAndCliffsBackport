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
import net.minecraft.entity.ai.EntityAIAttackMelee;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMate;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAITempt;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.monster.EntityGuardian;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.init.MobEffects;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.List;

/**
 * Vanilla 1.17 Axolotl: 5 variants (1/1200 blue), tropical fish breeding, bucket NBT persistence,
 * play-dead regeneration when hurt in water, hunting aquatic mobs + player regeneration buff,
 * and 5-minute out-of-water dryness timer.
 */
public class EntityAxolotl extends EntityAnimal {
    private static final DataParameter<Integer> VARIANT = EntityDataManager.createKey(EntityAxolotl.class, DataSerializers.VARINT);
    private static final DataParameter<Boolean> PLAYING_DEAD = EntityDataManager.createKey(EntityAxolotl.class, DataSerializers.BOOLEAN);

    private static final int MAX_DRY_TICKS = 6000;
    private int playDeadTicks;
    private int dryTicks;
    private int huntCooldown;

    public EntityAxolotl(World world) {
        super(world);
        this.setSize(0.75F, 0.42F);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataManager.register(VARIANT, this.rand.nextInt(1200) == 0 ? 4 : this.rand.nextInt(4));
        this.dataManager.register(PLAYING_DEAD, false);
    }

    public int getVariant() { return this.dataManager.get(VARIANT); }
    public void setVariant(int v) { this.dataManager.set(VARIANT, Math.max(0, Math.min(4, v))); }

    public boolean isPlayingDead() { return this.dataManager.get(PLAYING_DEAD); }
    public void setPlayingDead(boolean playingDead) { this.dataManager.set(PLAYING_DEAD, playingDead); }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(14.0D);
        this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.25D);
        this.getAttributeMap().registerAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(2.0D);
    }

    @Override
    protected void initEntityAI() {
        this.tasks.addTask(0, new EntityAISwimming(this));
        this.tasks.addTask(1, new EntityAIMate(this, 1.0D));
        this.tasks.addTask(2, new EntityAITempt(this, 1.1D, Items.FISH, false) {
            @Override
            protected boolean isTempting(ItemStack stack) {
                return isBreedingItem(stack);
            }
        });
        this.tasks.addTask(3, new EntityAIAttackMelee(this, 1.2D, false) {
            @Override
            public boolean shouldExecute() {
                return !isPlayingDead() && huntCooldown <= 0 && super.shouldExecute();
            }

            @Override
            public boolean shouldContinueExecuting() {
                return !isPlayingDead() && super.shouldContinueExecuting();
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

        this.targetTasks.addTask(1, new EntityAINearestAttackableTarget<>(this, EntityGuardian.class, 10, true, false,
                e -> !isPlayingDead() && huntCooldown <= 0));
        this.targetTasks.addTask(2, new EntityAINearestAttackableTarget<>(this, EntitySquid.class, 10, true, false,
                e -> !isPlayingDead() && huntCooldown <= 0));
        this.targetTasks.addTask(3, new EntityAINearestAttackableTarget<>(this, EntityGlowSquid.class, 10, true, false,
                e -> !isPlayingDead() && huntCooldown <= 0));
    }

    @Override
    public boolean isBreedingItem(ItemStack stack) {
        // Tropical Fish (Clownfish) is Items.FISH with metadata 2 in 1.12.2
        return !stack.isEmpty() && stack.getItem() == Items.FISH && stack.getMetadata() == 2;
    }

    @Override
    public boolean canBreatheUnderwater() { return true; }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (this.world.isRemote) return;

        if (huntCooldown > 0) huntCooldown--;

        // Play dead timer + mob de-aggro
        if (playDeadTicks > 0) {
            playDeadTicks--;
            this.getNavigator().clearPath();
            this.setAttackTarget(null);
            if (playDeadTicks % 10 == 0) {
                List<EntityLiving> mobs = this.world.getEntitiesWithinAABB(EntityLiving.class,
                        this.getEntityBoundingBox().grow(16.0D));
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

        // Drying out outside water/rain (vanilla: 6000 ticks = 5 minutes)
        if (this.isInWater() || this.world.isRainingAt(this.getPosition())) {
            dryTicks = 0;
        } else {
            dryTicks++;
            if (dryTicks > MAX_DRY_TICKS && dryTicks % 20 == 0) {
                this.attackEntityFrom(DamageSource.DROWN, 2.0F);
            }
        }
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        boolean hurt = super.attackEntityFrom(source, amount);
        if (hurt && !this.world.isRemote && this.isInWater() && !isPlayingDead() && this.isEntityAlive()) {
            if (this.getHealth() < this.getMaxHealth() * 0.5F || this.rand.nextInt(3) == 0) {
                playDeadTicks = 200;
                setPlayingDead(true);
                this.addPotionEffect(new PotionEffect(MobEffects.REGENERATION, 200, 0));
                this.setAttackTarget(null);
                this.getNavigator().clearPath();
            }
        }
        return hurt;
    }

    @Override
    public boolean attackEntityAsMob(Entity entityIn) {
        float dmg = (float) this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).getAttributeValue();
        boolean hit = entityIn.attackEntityFrom(DamageSource.causeMobDamage(this), dmg);
        if (hit && entityIn instanceof EntityLivingBase && !entityIn.isEntityAlive()) {
            huntCooldown = 2400; // Vanilla 2-minute cooldown after killing a non-hostile aquatic mob
            // Grant nearby players Regeneration I & clear Mining Fatigue
            List<EntityPlayer> players = this.world.getEntitiesWithinAABB(EntityPlayer.class,
                    this.getEntityBoundingBox().grow(10.0D));
            for (EntityPlayer p : players) {
                PotionEffect existing = p.getActivePotionEffect(MobEffects.REGENERATION);
                int dur = Math.min(2400, (existing != null ? existing.getDuration() : 0) + 100);
                p.addPotionEffect(new PotionEffect(MobEffects.REGENERATION, dur, 0));
                p.removePotionEffect(MobEffects.MINING_FATIGUE);
            }
        }
        return hit;
    }

    @Override
    public boolean getCanSpawnHere() {
        BlockPos pos = new BlockPos(this.posX, this.posY, this.posZ);
        if (this.posY >= this.world.getSeaLevel() || this.world.canSeeSky(pos)) return false;
        if (this.world.getBlockState(pos).getMaterial() != Material.WATER) return false;
        BlockPos floor = pos.down();
        while (floor.getY() > 0 && this.world.getBlockState(floor).getMaterial() == Material.WATER) floor = floor.down();
        Block below = this.world.getBlockState(floor).getBlock();
        return below == Blocks.CLAY || below == ModBlocks.MOSS_BLOCK;
    }

    public void saveToBucketTag(ItemStack bucket) {
        NBTTagCompound tag = bucket.hasTagCompound() ? bucket.getTagCompound() : new NBTTagCompound();
        tag.setInteger("Variant", this.getVariant());
        tag.setInteger("Age", this.getGrowingAge());
        tag.setFloat("Health", this.getHealth());
        if (this.hasCustomName()) {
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
    public boolean processInteract(EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        if (stack.getItem() == Items.WATER_BUCKET) {
            if (!this.world.isRemote) {
                ItemStack b = new ItemStack(ModItems.AXOLOTL_BUCKET);
                saveToBucketTag(b);
                if (!player.capabilities.isCreativeMode) {
                    stack.shrink(1);
                    if (stack.isEmpty()) player.setHeldItem(hand, b);
                    else if (!player.inventory.addItemStackToInventory(b)) player.dropItem(b, false);
                } else {
                    if (!player.inventory.hasItemStack(b)) player.inventory.addItemStackToInventory(b);
                }
                this.playSound(SoundEvents.ITEM_BUCKET_FILL, 1.0F, 1.0F);
                this.setDead();
            }
            return true;
        }
        return super.processInteract(player, hand);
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
    public EntityAgeable createChild(EntityAgeable ageable) {
        EntityAxolotl child = new EntityAxolotl(this.world);
        if (this.rand.nextInt(1200) == 0) {
            child.setVariant(4);
        } else if (ageable instanceof EntityAxolotl && this.rand.nextBoolean()) {
            child.setVariant(((EntityAxolotl) ageable).getVariant());
        } else {
            child.setVariant(this.getVariant());
        }
        return child;
    }
}
