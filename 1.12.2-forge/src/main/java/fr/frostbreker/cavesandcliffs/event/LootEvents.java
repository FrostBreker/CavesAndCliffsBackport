package fr.frostbreker.cavesandcliffs.event;

import fr.frostbreker.cavesandcliffs.CavesAndCliffsMod;
import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import fr.frostbreker.cavesandcliffs.init.ModItems;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.world.storage.loot.LootEntry;
import net.minecraft.world.storage.loot.LootEntryEmpty;
import net.minecraft.world.storage.loot.LootEntryItem;
import net.minecraft.world.storage.loot.LootPool;
import net.minecraft.world.storage.loot.LootTableList;
import net.minecraft.world.storage.loot.RandomValueRange;
import net.minecraft.world.storage.loot.conditions.LootCondition;
import net.minecraft.world.storage.loot.functions.LootFunction;
import net.minecraft.world.storage.loot.functions.SetCount;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.common.registry.VillagerRegistry;

/** New loot in the vanilla chests, with the vanilla weights, and the trade of the dripstone. */
@Mod.EventBusSubscriber(modid = CavesAndCliffsMod.MOD_ID)
public final class LootEvents {
    private static final LootCondition[] NO_CONDITION = new LootCondition[0];

    private LootEvents() {
    }

    @SubscribeEvent
    public static void onLoot(LootTableLoadEvent event) {
        ResourceLocation name = event.getName();
        if (name.equals(LootTableList.CHESTS_ABANDONED_MINESHAFT)) {
            event.getTable().addPool(pool("glow_berries", ModItems.GLOW_BERRIES, 2.0F, 4.0F, 15, 83, new SetCount(NO_CONDITION, new RandomValueRange(3.0F, 6.0F))));
        } else if (name.equals(LootTableList.CHESTS_SIMPLE_DUNGEON)) {
            event.getTable().addPool(pool("otherside", ModItems.MUSIC_DISC_OTHERSIDE, 1.0F, 3.0F, 2, 127));
        } else if (name.equals(LootTableList.CHESTS_STRONGHOLD_CORRIDOR)) {
            event.getTable().addPool(pool("otherside", ModItems.MUSIC_DISC_OTHERSIDE, 2.0F, 3.0F, 1, 100));
        }
    }

    private static LootPool pool(String name, Item item, float minRolls, float maxRolls, int weight, int empty, LootFunction... functions) {
        String id = CavesAndCliffsMod.MOD_ID + ":" + name;
        LootEntry[] entries = {new LootEntryItem(item, weight, 0, functions, NO_CONDITION, id), new LootEntryEmpty(empty, 0, NO_CONDITION, id + "_empty")};
        return new LootPool(entries, NO_CONDITION, new RandomValueRange(minRolls, maxRolls), new RandomValueRange(0.0F), CavesAndCliffsMod.MOD_ID + "_" + name);
    }

    /** 1.12 has no mason: the tool smith sells his dripstone. */
    public static void registerTrades() {
        VillagerRegistry.VillagerProfession smith = ForgeRegistries.VILLAGER_PROFESSIONS.getValue(new ResourceLocation("minecraft", "smith"));
        if (smith != null) {
            smith.getCareer(2).addTrade(3, (villager, recipes, random) ->
                    recipes.add(new MerchantRecipe(new ItemStack(Items.EMERALD), new ItemStack(ModBlocks.DRIPSTONE_BLOCK, 4))));
        }
    }
}
