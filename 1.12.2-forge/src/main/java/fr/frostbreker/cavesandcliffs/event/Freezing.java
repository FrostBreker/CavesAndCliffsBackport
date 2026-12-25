package fr.frostbreker.cavesandcliffs.event;

import fr.frostbreker.cavesandcliffs.CavesAndCliffsMod;
import fr.frostbreker.cavesandcliffs.init.ModSounds;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.entity.monster.EntityBlaze;
import net.minecraft.entity.monster.EntityMagmaCube;
import net.minecraft.entity.monster.EntityPolarBear;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntitySnowman;
import net.minecraft.entity.monster.EntityStray;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.UUID;

/** The 1.17 freezing in powder snow. */
@Mod.EventBusSubscriber(modid = CavesAndCliffsMod.MOD_ID)
public final class Freezing {
    public static final DamageSource FREEZE = new DamageSource("freeze").setDamageBypassesArmor();
    public static final int TICKS_TO_FREEZE = 140;
    private static final String IN_SNOW = "cavesandcliffs:in_powder_snow";
    private static final String FROZEN = "cavesandcliffs:ticks_frozen";
    private static final String SKELETON_IN_SNOW = "cavesandcliffs:in_powder_snow_time";
    private static final String SKELETON_CONVERSION = "cavesandcliffs:stray_conversion_time";
    private static final UUID SPEED_MODIFIER = UUID.fromString("1eaf83ff-7207-4596-b37a-d7a07b3ec4ce");

    private Freezing() {
    }

    public static void setInPowderSnow(Entity entity) {
        entity.getEntityData().setBoolean(IN_SNOW, true);
    }

    public static int getTicksFrozen(Entity entity) {
        return entity.getEntityData().getInteger(FROZEN);
    }

    public static float getPercentFrozen(Entity entity) {
        return Math.min(getTicksFrozen(entity), TICKS_TO_FREEZE) / (float) TICKS_TO_FREEZE;
    }

    public static boolean isFullyFrozen(Entity entity) {
        return getTicksFrozen(entity) >= TICKS_TO_FREEZE;
    }

    /** Some mobs never freeze, and one piece of leather armour is enough to stop it. */
    public static boolean canFreeze(EntityLivingBase entity) {
        if (entity instanceof EntityPlayer && ((EntityPlayer) entity).isSpectator() || entity instanceof EntityStray || entity instanceof EntityPolarBear
                || entity instanceof EntitySnowman || entity instanceof EntityWither) {
            return false;
        }
        for (EntityEquipmentSlot slot : EntityEquipmentSlot.values()) {
            Item item = entity.getItemStackFromSlot(slot).getItem();
            if (slot.getSlotType() == EntityEquipmentSlot.Type.ARMOR
                    && (item == Items.LEATHER_HELMET || item == Items.LEATHER_CHESTPLATE || item == Items.LEATHER_LEGGINGS || item == Items.LEATHER_BOOTS)) {
                return false;
            }
        }
        return true;
    }

    @SubscribeEvent
    public static void onLivingUpdate(LivingEvent.LivingUpdateEvent event) {
        EntityLivingBase entity = event.getEntityLiving();
        NBTTagCompound data = entity.getEntityData();
        boolean inSnow = data.getBoolean(IN_SNOW);
        data.removeTag(IN_SNOW);
        // The server counts. The client also counts for its players, for the picture of the frost.
        if (entity.world.isRemote && !(entity instanceof EntityPlayer) || !entity.isEntityAlive()) {
            return;
        }
        int before = data.getInteger(FROZEN);
        int frozen = inSnow && canFreeze(entity) ? Math.min(TICKS_TO_FREEZE, before + 1) : Math.max(0, before - 2);
        if (frozen == 0) {
            data.removeTag(FROZEN);
        } else {
            data.setInteger(FROZEN, frozen);
        }
        if (entity.world.isRemote) {
            return;
        }
        if (frozen != 0 || before != 0) {
            updateSlowness(entity, frozen);
        }
        if (entity.ticksExisted % 40 == 0 && frozen >= TICKS_TO_FREEZE && canFreeze(entity)
                && (!(entity instanceof EntityPlayer) || WorldRules.freezingHurts(entity.world))) {
            entity.attackEntityFrom(FREEZE, entity instanceof EntityBlaze || entity instanceof EntityMagmaCube ? 5.0F : 1.0F);
        }
        if (entity instanceof EntitySkeleton) {
            tickSkeleton((EntitySkeleton) entity, data, inSnow);
        }
    }

    /** Up to 0.05 less speed. */
    private static void updateSlowness(EntityLivingBase entity, int frozen) {
        IAttributeInstance speed = entity.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED);
        if (speed.getModifier(SPEED_MODIFIER) != null) {
            speed.removeModifier(SPEED_MODIFIER);
        }
        if (frozen > 0 && !entity.world.isAirBlock(new BlockPos(entity.posX, entity.posY - 0.5000001D, entity.posZ))) {
            speed.applyModifier(new AttributeModifier(SPEED_MODIFIER, "Powder snow slow", -0.05D * frozen / TICKS_TO_FREEZE, 0).setSaved(false));
        }
    }

    /** After 140 ticks in the snow, a skeleton needs 300 ticks more to become a stray. */
    private static void tickSkeleton(EntitySkeleton skeleton, NBTTagCompound data, boolean inSnow) {
        if (data.hasKey(SKELETON_CONVERSION)) {
            int time = data.getInteger(SKELETON_CONVERSION) - 1;
            data.setInteger(SKELETON_CONVERSION, time);
            if (time < 0) {
                convert(skeleton);
            }
        } else if (inSnow) {
            int time = data.getInteger(SKELETON_IN_SNOW) + 1;
            data.setInteger(SKELETON_IN_SNOW, time);
            if (time >= 140) {
                data.setInteger(SKELETON_CONVERSION, 300);
            }
        } else {
            data.removeTag(SKELETON_IN_SNOW);
        }
    }

    private static void convert(EntitySkeleton skeleton) {
        EntityStray stray = new EntityStray(skeleton.world);
        NBTTagCompound nbt = skeleton.writeToNBT(new NBTTagCompound());
        UUID id = stray.getUniqueID();
        stray.readFromNBT(nbt);
        stray.setUniqueId(id);
        stray.getEntityData().removeTag(SKELETON_CONVERSION);
        stray.getEntityData().removeTag(SKELETON_IN_SNOW);
        for (EntityEquipmentSlot slot : EntityEquipmentSlot.values()) {
            skeleton.setItemStackToSlot(slot, ItemStack.EMPTY);
        }
        stray.rotationYawHead = skeleton.rotationYawHead;
        stray.renderYawOffset = MathHelper.wrapDegrees(skeleton.renderYawOffset);
        skeleton.world.spawnEntity(stray);
        if (!skeleton.isSilent()) {
            skeleton.world.playSound(null, skeleton.posX, skeleton.posY, skeleton.posZ, ModSounds.SKELETON_CONVERTED_TO_STRAY, SoundCategory.HOSTILE, 2.0F,
                    (skeleton.getRNG().nextFloat() - skeleton.getRNG().nextFloat()) * 0.2F + 1.0F);
        }
        skeleton.setDead();
    }
}
