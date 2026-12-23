package fr.frostbreker.cavesandcliffs.event;

import fr.frostbreker.cavesandcliffs.CavesAndCliffsMod;
import fr.frostbreker.cavesandcliffs.entity.GoatEntity;
import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import fr.frostbreker.cavesandcliffs.init.ModItems;
import net.minecraft.advancements.Advancement;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.item.BoatEntity;
import net.minecraft.entity.merchant.villager.AbstractVillagerEntity;
import net.minecraft.entity.passive.StriderEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.projectile.ProjectileHelper;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.inventory.container.MerchantContainer;
import net.minecraft.item.Items;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.EntityRayTraceResult;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityMountEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;

/** The 1.17 and 1.18 advancements that need a trigger 1.16.5 does not have. */
public final class AdvancementEvents {
    private static final String STRIDER_START = CavesAndCliffsMod.MOD_ID + "_lava_ride";
    private static final String FALL_START = CavesAndCliffsMod.MOD_ID + "_fall";

    private AdvancementEvents() {
    }

    public static void grant(ServerPlayerEntity player, String name) {
        Advancement advancement = player.server.getAdvancements().getAdvancement(new ResourceLocation(CavesAndCliffsMod.MOD_ID, name));
        if (advancement != null && !player.getAdvancements().getOrStartProgress(advancement).isDone()) {
            player.getAdvancements().award(advancement, "done");
        }
    }

    @SubscribeEvent
    public static void onTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.side != LogicalSide.SERVER || !(event.player instanceof ServerPlayerEntity)) {
            return;
        }
        ServerPlayerEntity player = (ServerPlayerEntity) event.player;
        if (player.isUsingItem() && player.getUseItem().getItem() == ModItems.SPYGLASS.get()) {
            lookThroughSpyglass(player);
        }
        if (player.tickCount % 20 == 0 && player.getItemBySlot(EquipmentSlotType.FEET).getItem() == Items.LEATHER_BOOTS
                && player.level.getBlockState(new BlockPos(player.getX(), player.getY() - 0.2D, player.getZ())).is(ModBlocks.POWDER_SNOW.get())) {
            grant(player, "adventure/walk_on_powder_snow_with_leather_boots");
        }
        rideInLava(player);
        fall(player);
    }

    private static void lookThroughSpyglass(ServerPlayerEntity player) {
        Vector3d eye = player.getEyePosition(1.0F);
        Vector3d look = player.getViewVector(1.0F).scale(100.0D);
        EntityRayTraceResult hit = ProjectileHelper.getEntityHitResult(player.level, player, eye, eye.add(look), player.getBoundingBox().expandTowards(look).inflate(1.0D),
                entity -> !entity.isSpectator());
        if (hit == null || !player.canSee(hit.getEntity())) {
            return;
        }
        EntityType<?> type = hit.getEntity().getType();
        if (type == EntityType.PARROT) {
            grant(player, "adventure/spyglass_at_parrot");
        } else if (type == EntityType.GHAST) {
            grant(player, "adventure/spyglass_at_ghast");
        } else if (type == EntityType.ENDER_DRAGON) {
            grant(player, "adventure/spyglass_at_dragon");
        }
    }

    /** 50 blocks on a strider, on lava, in the overworld. */
    private static void rideInLava(ServerPlayerEntity player) {
        CompoundNBT data = player.getPersistentData();
        Entity strider = player.getVehicle();
        if (!(strider instanceof StriderEntity) || !strider.isInLava() || player.level.dimension() != World.OVERWORLD) {
            data.remove(STRIDER_START);
            return;
        }
        if (!data.contains(STRIDER_START)) {
            data.put(STRIDER_START, position(player));
            return;
        }
        CompoundNBT start = data.getCompound(STRIDER_START);
        double dx = player.getX() - start.getDouble("X");
        double dz = player.getZ() - start.getDouble("Z");
        if (dx * dx + dz * dz >= 2500.0D) {
            grant(player, "nether/ride_strider_in_overworld_lava");
        }
    }

    /** From the build limit to the bottom of the world without dying. The bottom of 1.16.5 is the bedrock at y 0 to 5. */
    private static void fall(ServerPlayerEntity player) {
        CompoundNBT data = player.getPersistentData();
        if (player.fallDistance > 0.0F && !player.isOnGround() && !player.isInWater()) {
            if (!data.contains(FALL_START)) {
                data.put(FALL_START, position(player));
            }
        } else if (data.contains(FALL_START)) {
            double start = data.getCompound(FALL_START).getDouble("Y");
            data.remove(FALL_START);
            if (player.isAlive() && start >= 254.0D && player.getY() <= 6.0D) {
                grant(player, "adventure/fall_from_world_height");
            }
        }
    }

    private static CompoundNBT position(Entity entity) {
        CompoundNBT nbt = new CompoundNBT();
        nbt.putDouble("X", entity.getX());
        nbt.putDouble("Y", entity.getY());
        nbt.putDouble("Z", entity.getZ());
        return nbt;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onMount(EntityMountEvent event) {
        if (event.isMounting() && !event.getWorldObj().isClientSide && event.getEntityBeingMounted() instanceof BoatEntity) {
            Entity other = event.getEntityBeingMounted().getPassengers().isEmpty() ? null : event.getEntityBeingMounted().getPassengers().get(0);
            boatWithGoat(event.getEntityMounting(), other);
            boatWithGoat(other, event.getEntityMounting());
        }
    }

    private static void boatWithGoat(Entity player, Entity goat) {
        if (player instanceof ServerPlayerEntity && goat instanceof GoatEntity) {
            grant((ServerPlayerEntity) player, "husbandry/ride_a_boat_with_a_goat");
        }
    }

    /** Called when a player takes the result of a trade. */
    public static void onTrade(PlayerEntity player) {
        if (player instanceof ServerPlayerEntity && player.getY() >= 255.0D && player.containerMenu instanceof MerchantContainer) {
            grant((ServerPlayerEntity) player, "adventure/trade_at_world_height");
        }
    }

    /** A bolt that made no fire: a villager must be within 15 blocks and the player within 30. */
    public static void onHarmlessBolt(World world, BlockPos pos) {
        boolean villager = !world.getEntitiesOfClass(AbstractVillagerEntity.class, new AxisAlignedBB(pos).inflate(15.0D), entity -> entity.getType() == EntityType.VILLAGER).isEmpty();
        if (!villager) {
            return;
        }
        for (PlayerEntity player : world.players()) {
            if (player instanceof ServerPlayerEntity && player.distanceToSqr(Vector3d.atCenterOf(pos)) <= 900.0D) {
                grant((ServerPlayerEntity) player, "adventure/lightning_rod_with_villager_no_fire");
            }
        }
    }
}
