package fr.frostbreker.cavesandcliffs.event;

import fr.frostbreker.cavesandcliffs.CaveConfig;
import fr.frostbreker.cavesandcliffs.CavesAndCliffsMod;
import fr.frostbreker.cavesandcliffs.block.PointedDripstone;
import fr.frostbreker.cavesandcliffs.entity.EntityAxolotl;
import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.monster.EntityBlaze;
import net.minecraft.entity.monster.EntityEndermite;
import net.minecraft.entity.monster.EntityGuardian;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.EntityShulker;
import net.minecraft.entity.projectile.EntityPotion;
import net.minecraft.entity.projectile.EntityShulkerBullet;
import net.minecraft.init.PotionTypes;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionUtils;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.EnumSkyBlock;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.lang.reflect.Method;

@Mod.EventBusSubscriber(modid = CavesAndCliffsMod.MOD_ID)
public final class MobEvents {
    private static final Method TELEPORT = ObfuscationReflectionHelper.findMethod(EntityShulker.class, "func_184689_o", boolean.class);

    private MobEvents() {
    }

    /** Guardians attack axolotls. */
    @SubscribeEvent
    public static void onJoin(EntityJoinWorldEvent event) {
        if (!event.getWorld().isRemote && event.getEntity() instanceof EntityGuardian) {
            EntityGuardian guardian = (EntityGuardian) event.getEntity();
            guardian.targetTasks.addTask(1, new EntityAINearestAttackableTarget<>(guardian, EntityAxolotl.class, 10, true, false,
                    target -> target.getDistanceSq(guardian) > 9.0D));
        }
    }

    /** A splash water bottle gives air to the axolotls around it. */
    @SubscribeEvent
    public static void onPotion(ProjectileImpactEvent.Throwable event) {
        Entity entity = event.getEntity();
        if (entity.world.isRemote || !(entity instanceof EntityPotion)) {
            return;
        }
        EntityPotion potion = (EntityPotion) entity;
        if (PotionUtils.getPotionFromItem(potion.getPotion()) == PotionTypes.WATER && PotionUtils.getEffectsFromStack(potion.getPotion()).isEmpty()) {
            for (EntityAxolotl axolotl : potion.world.getEntitiesWithinAABB(EntityAxolotl.class, potion.getEntityBoundingBox().grow(4.0D, 2.0D, 4.0D))) {
                axolotl.rehydrate();
            }
        }
    }

    /** Since 1.18, one level of light from a block is enough to stop the monsters. */
    @SubscribeEvent
    public static void onSpawnCheck(LivingSpawnEvent.CheckSpawn event) {
        EntityLivingBase mob = event.getEntityLiving();
        if (!CaveConfig.monstersNeedDarkness || !(mob instanceof EntityMob) || mob instanceof EntityBlaze || mob instanceof EntityGuardian || mob instanceof EntityEndermite
                || mob.world.provider.isNether()) {
            return;
        }
        BlockPos pos = new BlockPos(mob.posX, mob.getEntityBoundingBox().minY, mob.posZ);
        if (mob.world.getLightFor(EnumSkyBlock.BLOCK, pos) > 0) {
            event.setResult(Event.Result.DENY);
        }
    }

    /**
     * The tip of a stalagmite has its own damage and its own death message. 1.12 applies Feather Falling to its own fall damage only:
     * the amount changes so that the enchantment protects here as in the modern game.
     */
    @SubscribeEvent
    public static void onAttack(LivingAttackEvent event) {
        EntityLivingBase victim = event.getEntityLiving();
        if (event.getSource() != DamageSource.FALL || !PointedDripstone.isImpaled(victim)) {
            return;
        }
        event.setCanceled(true);
        float all = 1.0F - Math.min(20, EnchantmentHelper.getEnchantmentModifierDamage(victim.getArmorInventoryList(), DamageSource.FALL)) / 25.0F;
        float general = 1.0F - Math.min(20, EnchantmentHelper.getEnchantmentModifierDamage(victim.getArmorInventoryList(), PointedDripstone.STALAGMITE)) / 25.0F;
        victim.attackEntityFrom(PointedDripstone.STALAGMITE, event.getAmount() * all / general);
    }

    /** Vanilla 1.17: a shulker hit by the bullet of a shulker teleports and leaves a copy of itself behind. */
    @SubscribeEvent
    public static void onDamage(LivingDamageEvent event) {
        if (!(event.getEntityLiving() instanceof EntityShulker) || !(event.getSource().getImmediateSource() instanceof EntityShulkerBullet)) {
            return;
        }
        EntityShulker shulker = (EntityShulker) event.getEntityLiving();
        if (shulker.world.isRemote || shulker.getHealth() <= event.getAmount() || shulker.getPeekTick() == 0) {
            return;
        }
        BlockPos old = shulker.getAttachmentPos();
        AxisAlignedBB box = shulker.getEntityBoundingBox();
        NBTTagCompound colour = new NBTTagCompound();
        shulker.writeEntityToNBT(colour);
        if (old == null || !teleport(shulker)) {
            return;
        }
        int near = shulker.world.getEntitiesWithinAABB(EntityShulker.class, box.grow(8.0D), EntityLivingBase::isEntityAlive).size();
        if (shulker.world.rand.nextFloat() < (near - 1) / 5.0F) {
            return;
        }
        EntityShulker copy = new EntityShulker(shulker.world);
        NBTTagCompound nbt = new NBTTagCompound();
        copy.writeEntityToNBT(nbt);
        nbt.setByte("Color", colour.getByte("Color"));
        copy.readEntityFromNBT(nbt);
        copy.setLocationAndAngles(old.getX() + 0.5D, old.getY(), old.getZ() + 0.5D, 0.0F, 0.0F);
        copy.setAttachmentPos(old);
        shulker.world.spawnEntity(copy);
    }

    private static boolean teleport(EntityShulker shulker) {
        try {
            return (Boolean) TELEPORT.invoke(shulker);
        } catch (ReflectiveOperationException e) {
            return false;
        }
    }

    /** The jump out of the powder snow. */
    @SubscribeEvent
    public static void onJump(LivingEvent.LivingJumpEvent event) {
        EntityLivingBase entity = event.getEntityLiving();
        if (entity.world.getBlockState(new BlockPos(entity)).getBlock() == ModBlocks.POWDER_SNOW) {
            entity.motionY *= 1.5D;
        }
    }
}
