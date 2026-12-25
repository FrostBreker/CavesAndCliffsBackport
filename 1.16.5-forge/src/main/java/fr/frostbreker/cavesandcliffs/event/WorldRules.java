package fr.frostbreker.cavesandcliffs.event;

import fr.frostbreker.cavesandcliffs.mixin.BooleanRuleInvoker;
import fr.frostbreker.cavesandcliffs.mixin.IntegerRuleInvoker;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.Map;
import java.util.WeakHashMap;

/** The game rules of 1.17: how many players must sleep to skip the night, and whether the cold hurts them. */
public final class WorldRules {
    public static final GameRules.RuleKey<GameRules.IntegerValue> SLEEPING_PERCENTAGE = GameRules.register("playersSleepingPercentage", GameRules.Category.PLAYER, IntegerRuleInvoker.create(100));
    public static final GameRules.RuleKey<GameRules.BooleanValue> FREEZE_DAMAGE = GameRules.register("freezeDamage", GameRules.Category.PLAYER, BooleanRuleInvoker.create(true));
    /** The players and the sleepers that each world had one tick earlier. */
    private static final Map<World, int[]> COUNTS = new WeakHashMap<>();

    private WorldRules() {
    }

    /** Calling this loads the class: a world only knows the rules that exist before it is opened. */
    public static void register() {
        MinecraftForge.EVENT_BUS.register(WorldRules.class);
    }

    /** With another value than the usual one, the game must not wait for everyone. */
    public static boolean decidesSleep(ServerWorld world) {
        return world.getGameRules().getInt(SLEEPING_PERCENTAGE) != 100;
    }

    @SubscribeEvent
    public static void onTick(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.START || !(event.world instanceof ServerWorld)) {
            return;
        }
        ServerWorld world = (ServerWorld) event.world;
        int percentage = world.getGameRules().getInt(SLEEPING_PERCENTAGE);
        int players = 0;
        int sleepers = 0;
        int deep = 0;
        for (PlayerEntity player : world.players()) {
            if (!player.isSpectator()) {
                players++;
                sleepers += player.isSleeping() ? 1 : 0;
                deep += player.isSleepingLongEnough() ? 1 : 0;
            }
        }
        int needed = Math.max(1, MathHelper.ceil(players * percentage / 100.0F));
        int[] before = COUNTS.put(world, new int[]{players, sleepers});
        if (before != null && (before[1] > 0 || sleepers > 0) && (before[0] != players || before[1] != sleepers)) {
            announce(world, percentage, sleepers, needed);
        }
        if (percentage < 100 && deep >= needed) {
            if (world.getGameRules().getBoolean(GameRules.RULE_DAYLIGHT)) {
                long tomorrow = world.getDayTime() + 24000L;
                world.setDayTime(ForgeEventFactory.onSleepFinished(world, tomorrow - tomorrow % 24000L, world.getDayTime()));
            }
            for (ServerPlayerEntity player : new ArrayList<>(world.players())) {
                if (player.isSleeping()) {
                    player.stopSleepInBed(false, false);
                }
            }
            if (world.getGameRules().getBoolean(GameRules.RULE_WEATHER_CYCLE)) {
                world.setWeatherParameters(0, 0, false, false);
            }
        }
    }

    /** Alone, a player needs no message. */
    private static void announce(ServerWorld world, int percentage, int sleepers, int needed) {
        MinecraftServer server = world.getServer();
        if (percentage > 100 || server.isSingleplayer() && !server.isPublished()) {
            return;
        }
        ITextComponent message = sleepers >= needed ? new TranslationTextComponent("sleep.skipping_night") : new TranslationTextComponent("sleep.players_sleeping", sleepers, needed);
        for (ServerPlayerEntity player : world.players()) {
            player.displayClientMessage(message, true);
        }
    }
}
