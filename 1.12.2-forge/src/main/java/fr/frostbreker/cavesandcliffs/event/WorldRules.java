package fr.frostbreker.cavesandcliffs.event;

import fr.frostbreker.cavesandcliffs.CavesAndCliffsMod;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.ArrayList;
import java.util.Map;
import java.util.WeakHashMap;

/** The game rules of 1.17: how many players must sleep to skip the night, and whether the cold hurts them. */
@Mod.EventBusSubscriber(modid = CavesAndCliffsMod.MOD_ID)
public final class WorldRules {
    public static final String SLEEPING_PERCENTAGE = "playersSleepingPercentage";
    public static final String FREEZE_DAMAGE = "freezeDamage";
    /** The players and the sleepers that each world had one tick earlier. */
    private static final Map<World, int[]> COUNTS = new WeakHashMap<>();

    private WorldRules() {
    }

    /** A world keeps the values that it was saved with, and it gets the usual ones for the rules that it does not know. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onLoad(WorldEvent.Load event) {
        if (!event.getWorld().isRemote) {
            GameRules rules = event.getWorld().getGameRules();
            rules.addGameRule(SLEEPING_PERCENTAGE, rules.hasRule(SLEEPING_PERCENTAGE) ? rules.getString(SLEEPING_PERCENTAGE) : "100", GameRules.ValueType.NUMERICAL_VALUE);
            rules.addGameRule(FREEZE_DAMAGE, rules.hasRule(FREEZE_DAMAGE) ? rules.getString(FREEZE_DAMAGE) : "true", GameRules.ValueType.BOOLEAN_VALUE);
        }
    }

    public static boolean freezingHurts(World world) {
        return !world.getGameRules().hasRule(FREEZE_DAMAGE) || world.getGameRules().getBoolean(FREEZE_DAMAGE);
    }

    private static int percentage(World world) {
        return world.getGameRules().hasRule(SLEEPING_PERCENTAGE) ? world.getGameRules().getInt(SLEEPING_PERCENTAGE) : 100;
    }

    @SubscribeEvent
    public static void onTick(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.START || !(event.world instanceof WorldServer)) {
            return;
        }
        WorldServer world = (WorldServer) event.world;
        int percentage = percentage(world);
        int players = 0;
        int sleepers = 0;
        int deep = 0;
        for (EntityPlayer player : world.playerEntities) {
            if (!player.isSpectator()) {
                players++;
                sleepers += player.isPlayerSleeping() ? 1 : 0;
                deep += player.isPlayerFullyAsleep() ? 1 : 0;
            }
        }
        int needed = Math.max(1, MathHelper.ceil(players * percentage / 100.0F));
        int[] before = COUNTS.put(world, new int[]{players, sleepers});
        if (before != null && (before[1] > 0 || sleepers > 0) && (before[0] != players || before[1] != sleepers)) {
            announce(world, percentage, sleepers, needed);
        }
        // The game itself waits for everyone, and nothing more is to be done with the usual value.
        if (percentage == 100) {
            return;
        }
        ObfuscationReflectionHelper.setPrivateValue(WorldServer.class, world, false, "field_73068_P");
        if (percentage < 100 && deep >= needed) {
            if (world.getGameRules().getBoolean("doDaylightCycle")) {
                long tomorrow = world.getWorldTime() + 24000L;
                world.setWorldTime(tomorrow - tomorrow % 24000L);
            }
            for (EntityPlayer player : new ArrayList<>(world.playerEntities)) {
                if (player.isPlayerSleeping()) {
                    player.wakeUpPlayer(false, false, true);
                }
            }
            if (world.getGameRules().getBoolean("doWeatherCycle")) {
                world.provider.resetRainAndThunder();
            }
        }
    }

    /** Alone, a player needs no message. */
    private static void announce(WorldServer world, int percentage, int sleepers, int needed) {
        MinecraftServer server = world.getMinecraftServer();
        if (percentage > 100 || server == null || server.isSinglePlayer() && !((IntegratedServer) server).getPublic()) {
            return;
        }
        ITextComponent message = sleepers >= needed ? new TextComponentTranslation("sleep.skipping_night") : new TextComponentTranslation("sleep.players_sleeping", sleepers, needed);
        for (EntityPlayer player : world.playerEntities) {
            player.sendStatusMessage(message, true);
        }
    }
}
