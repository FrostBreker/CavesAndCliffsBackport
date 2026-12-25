package fr.frostbreker.cavesandcliffs.event;

import fr.frostbreker.cavesandcliffs.CavesAndCliffsMod;
import fr.frostbreker.cavesandcliffs.entity.EntityGoat;
import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import fr.frostbreker.cavesandcliffs.init.ModItems;
import net.minecraft.advancements.Advancement;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.monster.EntityGhast;
import net.minecraft.entity.passive.EntityParrot;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.inventory.ContainerMerchant;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.stats.StatList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** The 1.17 and 1.18 advancements. 1.12 has no trigger for them: the mod gives them itself. */
@Mod.EventBusSubscriber(modid = CavesAndCliffsMod.MOD_ID)
public final class AdvancementEvents {
    private static final String FALL_START = CavesAndCliffsMod.MOD_ID + "_fall";
    private static final String RIDE_X = CavesAndCliffsMod.MOD_ID + "_lava_ride_x";
    private static final String RIDE_Z = CavesAndCliffsMod.MOD_ID + "_lava_ride_z";
    private static final ResourceLocation STRIDER = new ResourceLocation("netherite", "strider");
    private static final String TRADES = CavesAndCliffsMod.MOD_ID + "_trades";

    private AdvancementEvents() {
    }

    public static void grant(EntityPlayer player, String name) {
        if (!(player instanceof EntityPlayerMP)) {
            return;
        }
        EntityPlayerMP receiver = (EntityPlayerMP) player;
        Advancement advancement = receiver.getServerWorld().getAdvancementManager().getAdvancement(new ResourceLocation(CavesAndCliffsMod.MOD_ID, name));
        if (advancement != null && !receiver.getAdvancements().getProgress(advancement).isDone()) {
            receiver.getAdvancements().grantCriterion(advancement, "done");
        }
    }

    @SubscribeEvent
    public static void onTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof EntityPlayerMP)) {
            return;
        }
        EntityPlayerMP player = (EntityPlayerMP) event.player;
        if (player.isHandActive() && player.getActiveItemStack().getItem() == ModItems.SPYGLASS) {
            lookThroughSpyglass(player);
        }
        if (player.ticksExisted % 20 == 0) {
            if (player.getItemStackFromSlot(EntityEquipmentSlot.FEET).getItem() == Items.LEATHER_BOOTS
                    && player.world.getBlockState(new BlockPos(player.posX, player.posY - 0.2D, player.posZ)).getBlock() == ModBlocks.POWDER_SNOW) {
                grant(player, "adventure/walk_on_powder_snow_with_leather_boots");
            }
            Entity vehicle = player.getRidingEntity();
            if (vehicle instanceof EntityBoat && vehicle.getPassengers().stream().anyMatch(EntityGoat.class::isInstance)) {
                grant(player, "husbandry/ride_a_boat_with_a_goat");
            }
        }
        rideInLava(player);
        fall(player);
        trade(player);
    }

    /** 50 blocks on a strider of the Nether mod, on lava, in the overworld. */
    private static void rideInLava(EntityPlayerMP player) {
        NBTTagCompound data = player.getEntityData();
        Entity vehicle = player.getRidingEntity();
        if (vehicle == null || player.dimension != 0 || !vehicle.isInLava() || !STRIDER.equals(EntityList.getKey(vehicle))) {
            data.removeTag(RIDE_X);
            return;
        }
        if (!data.hasKey(RIDE_X)) {
            data.setDouble(RIDE_X, player.posX);
            data.setDouble(RIDE_Z, player.posZ);
            return;
        }
        double dx = player.posX - data.getDouble(RIDE_X);
        double dz = player.posZ - data.getDouble(RIDE_Z);
        if (dx * dx + dz * dz >= 2500.0D) {
            grant(player, "nether/ride_strider_in_overworld_lava");
        }
    }

    private static void lookThroughSpyglass(EntityPlayerMP player) {
        Vec3d eye = player.getPositionEyes(1.0F);
        Vec3d look = player.getLook(1.0F).scale(100.0D);
        Vec3d end = eye.add(look);
        Entity seen = null;
        double best = Double.MAX_VALUE;
        for (Entity entity : player.world.getEntitiesInAABBexcluding(player, player.getEntityBoundingBox().expand(look.x, look.y, look.z).grow(1.0D), e -> e.canBeCollidedWith() || e instanceof EntityDragon)) {
            AxisAlignedBB box = entity.getEntityBoundingBox().grow(entity.getCollisionBorderSize());
            RayTraceResult hit = box.calculateIntercept(eye, end);
            double distance = hit == null ? Double.MAX_VALUE : hit.hitVec.squareDistanceTo(eye);
            if (distance < best) {
                best = distance;
                seen = entity;
            }
        }
        if (seen == null || !player.canEntityBeSeen(seen)) {
            return;
        }
        if (seen instanceof EntityParrot) {
            grant(player, "adventure/spyglass_at_parrot");
        } else if (seen instanceof EntityGhast) {
            grant(player, "adventure/spyglass_at_ghast");
        } else if (seen instanceof EntityDragon) {
            grant(player, "adventure/spyglass_at_dragon");
        }
    }

    /** From the build limit to the bedrock without dying. */
    private static void fall(EntityPlayerMP player) {
        NBTTagCompound data = player.getEntityData();
        if (player.fallDistance > 0.0F && !player.onGround && !player.isInWater()) {
            if (!data.hasKey(FALL_START)) {
                data.setDouble(FALL_START, player.posY);
            }
        } else if (data.hasKey(FALL_START)) {
            double start = data.getDouble(FALL_START);
            data.removeTag(FALL_START);
            if (player.isEntityAlive() && start >= 254.0D && player.posY <= 6.0D) {
                grant(player, "adventure/fall_from_world_height");
            }
        }
    }

    /** The game counts the trades of a player: a higher count at the build limit is a trade up there. */
    private static void trade(EntityPlayerMP player) {
        NBTTagCompound data = player.getEntityData();
        if (!(player.openContainer instanceof ContainerMerchant) || player.posY < 255.0D) {
            data.removeTag(TRADES);
            return;
        }
        int trades = player.getStatFile().readStat(StatList.TRADED_WITH_VILLAGER);
        if (data.hasKey(TRADES) && trades > data.getInteger(TRADES)) {
            grant(player, "adventure/trade_at_world_height");
        }
        data.setInteger(TRADES, trades);
    }

    /** A bolt that made no fire: a villager must be within 15 blocks and the player within 30. */
    public static void onHarmlessBolt(World world, BlockPos pos) {
        if (world.getEntitiesWithinAABB(EntityVillager.class, new AxisAlignedBB(pos).grow(15.0D)).isEmpty()) {
            return;
        }
        for (EntityPlayer player : world.playerEntities) {
            if (player.getDistanceSqToCenter(pos) <= 900.0D) {
                grant(player, "adventure/lightning_rod_with_villager_no_fire");
            }
        }
    }
}
