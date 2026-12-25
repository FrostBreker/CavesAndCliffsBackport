package fr.frostbreker.cavesandcliffs.event;

import fr.frostbreker.cavesandcliffs.init.ModSounds;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.monster.AbstractSkeletonEntity;
import net.minecraft.entity.monster.StrayEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.UUID;

/**
 * Vanilla 1.17 freezing, kept in the entity's persistent data:
 * 140 ticks in powder snow freeze an entity, then it takes 1 damage every 40 ticks
 * (5 for blazes, magma cubes and striders); it thaws 2 ticks per tick outside.
 */
public final class FreezeEvents {
    public static final DamageSource FREEZE = new DamageSource("freeze").bypassArmor();
    public static final int TICKS_TO_FREEZE = 140;
    private static final String IN_SNOW = "cavesandcliffs:in_powder_snow";
    private static final String FROZEN = "cavesandcliffs:ticks_frozen";
    private static final String SKELETON_IN_SNOW = "cavesandcliffs:in_powder_snow_time";
    private static final String SKELETON_CONVERSION = "cavesandcliffs:stray_conversion_time";
    private static final UUID SPEED_MODIFIER_POWDER_SNOW_UUID = UUID.fromString("1eaf83ff-7207-4596-b37a-d7a07b3ec4ce");

    private FreezeEvents() {
    }

    public static void setInPowderSnow(Entity entity) {
        entity.getPersistentData().putBoolean(IN_SNOW, true);
    }

    public static int getTicksFrozen(Entity entity) {
        return entity.getPersistentData().getInt(FROZEN);
    }

    public static float getPercentFrozen(Entity entity) {
        return Math.min(getTicksFrozen(entity), TICKS_TO_FREEZE) / (float) TICKS_TO_FREEZE;
    }

    public static boolean isFullyFrozen(Entity entity) {
        return getTicksFrozen(entity) >= TICKS_TO_FREEZE;
    }

    /** Vanilla {@code canFreeze}: freeze-immune types and any worn leather armour piece prevent freezing. */
    public static boolean canFreeze(LivingEntity entity) {
        if (entity.isSpectator()) return false;
        EntityType<?> type = entity.getType();
        if (type == EntityType.STRAY || type == EntityType.POLAR_BEAR || type == EntityType.SNOW_GOLEM || type == EntityType.WITHER) {
            return false;
        }
        for (EquipmentSlotType slot : new EquipmentSlotType[]{EquipmentSlotType.HEAD, EquipmentSlotType.CHEST, EquipmentSlotType.LEGS, EquipmentSlotType.FEET}) {
            Item item = entity.getItemBySlot(slot).getItem();
            if (item == Items.LEATHER_HELMET || item == Items.LEATHER_CHESTPLATE || item == Items.LEATHER_LEGGINGS || item == Items.LEATHER_BOOTS) {
                return false;
            }
        }
        return true;
    }

    private static boolean freezeHurtsExtra(EntityType<?> type) {
        return type == EntityType.STRIDER || type == EntityType.BLAZE || type == EntityType.MAGMA_CUBE;
    }

    @SubscribeEvent
    public static void onLivingUpdate(LivingEvent.LivingUpdateEvent event) {
        LivingEntity entity = event.getEntityLiving();
        CompoundNBT data = entity.getPersistentData();
        boolean inSnow = data.getBoolean(IN_SNOW);
        data.remove(IN_SNOW);
        // Vanilla updates the counter on the server; the local player also runs it on the client for the overlay.
        if (entity.level.isClientSide && !(entity instanceof PlayerEntity)) return;
        if (entity.isDeadOrDying()) return;

        int frozen = data.getInt(FROZEN);
        if (inSnow && canFreeze(entity)) {
            frozen = Math.min(TICKS_TO_FREEZE, frozen + 1);
        } else {
            frozen = Math.max(0, frozen - 2);
        }
        if (frozen == 0) data.remove(FROZEN); else data.putInt(FROZEN, frozen);

        if (!entity.level.isClientSide) {
            updateSlowness(entity, frozen);
            if (entity.tickCount % 40 == 0 && frozen >= TICKS_TO_FREEZE && canFreeze(entity)
                    && (!(entity instanceof PlayerEntity) || entity.level.getGameRules().getBoolean(WorldRules.FREEZE_DAMAGE))) {
                entity.hurt(FREEZE, freezeHurtsExtra(entity.getType()) ? 5.0F : 1.0F);
            }
            if (entity.getType() == EntityType.SKELETON && entity instanceof AbstractSkeletonEntity) {
                tickSkeletonConversion((AbstractSkeletonEntity) entity, data, inSnow);
            }
        }
    }

    /** Vanilla {@code tryAddFrost}: up to -0.05 movement speed while freezing. */
    private static void updateSlowness(LivingEntity entity, int frozen) {
        ModifiableAttributeInstance speed = entity.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null) return;
        if (speed.getModifier(SPEED_MODIFIER_POWDER_SNOW_UUID) != null) {
            speed.removeModifier(SPEED_MODIFIER_POWDER_SNOW_UUID);
        }
        if (frozen > 0 && !entity.level.getBlockState(new net.minecraft.util.math.BlockPos(entity.getX(), entity.getY() - 0.5000001D, entity.getZ())).isAir()) {
            float amount = -0.05F * Math.min(frozen, TICKS_TO_FREEZE) / TICKS_TO_FREEZE;
            speed.addTransientModifier(new AttributeModifier(SPEED_MODIFIER_POWDER_SNOW_UUID, "Powder snow slow", amount, AttributeModifier.Operation.ADDITION));
        }
    }

    /** Vanilla 1.17 skeleton: 140 ticks in powder snow start a 300 tick conversion into a stray. */
    private static void tickSkeletonConversion(AbstractSkeletonEntity skeleton, CompoundNBT data, boolean inSnow) {
        if (data.contains(SKELETON_CONVERSION)) {
            int time = data.getInt(SKELETON_CONVERSION) - 1;
            data.putInt(SKELETON_CONVERSION, time);
            if (time < 0) {
                StrayEntity stray = skeleton.convertTo(EntityType.STRAY, true);
                if (stray != null && !skeleton.isSilent()) {
                    skeleton.level.playSound(null, skeleton.blockPosition(), ModSounds.SKELETON_CONVERTED_TO_STRAY.get(), SoundCategory.HOSTILE, 2.0F, (skeleton.getRandom().nextFloat() - skeleton.getRandom().nextFloat()) * 0.2F + 1.0F);
                }
            }
        } else if (inSnow) {
            int time = data.getInt(SKELETON_IN_SNOW) + 1;
            data.putInt(SKELETON_IN_SNOW, time);
            if (time >= 140) {
                data.putInt(SKELETON_CONVERSION, 300);
            }
        } else {
            data.remove(SKELETON_IN_SNOW);
        }
    }
}
