package fr.frostbreker.cavesandcliffs.event;

import fr.frostbreker.cavesandcliffs.CavesAndCliffsMod;
import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import fr.frostbreker.cavesandcliffs.init.ModItems;
import net.minecraft.entity.merchant.villager.VillagerProfession;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.loot.ConstantRange;
import net.minecraft.loot.EmptyLootEntry;
import net.minecraft.loot.IRandomRange;
import net.minecraft.loot.ItemLootEntry;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.LootTables;
import net.minecraft.loot.RandomValueRange;
import net.minecraft.loot.functions.SetCount;
import net.minecraft.util.IItemProvider;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.BasicTrade;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.event.village.VillagerTradesEvent;
import net.minecraftforge.event.village.WandererTradesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Chest loot and trades of 1.17 and 1.18. */
public final class LootEvents {
    private LootEvents() {
    }

    @SubscribeEvent
    public static void onLoot(LootTableLoadEvent event) {
        ResourceLocation name = event.getName();
        if (name.equals(LootTables.ABANDONED_MINESHAFT)) {
            event.getTable().addPool(pool("glow_berries", ModItems.GLOW_BERRIES.get(), RandomValueRange.between(2.0F, 4.0F), 15, 83, RandomValueRange.between(3.0F, 6.0F)));
        } else if (name.equals(LootTables.SIMPLE_DUNGEON)) {
            event.getTable().addPool(pool("otherside", ModItems.MUSIC_DISC_OTHERSIDE.get(), RandomValueRange.between(1.0F, 3.0F), 2, 127, ConstantRange.exactly(1)));
        } else if (name.equals(LootTables.STRONGHOLD_CORRIDOR)) {
            event.getTable().addPool(pool("otherside", ModItems.MUSIC_DISC_OTHERSIDE.get(), RandomValueRange.between(2.0F, 3.0F), 1, 100, ConstantRange.exactly(1)));
        }
    }

    private static LootPool pool(String name, Item item, RandomValueRange rolls, int weight, int empty, IRandomRange count) {
        return LootPool.lootPool().name(CavesAndCliffsMod.MOD_ID + "_" + name).setRolls(rolls)
                .add(ItemLootEntry.lootTableItem(item).setWeight(weight).apply(SetCount.setCount(count)))
                .add(EmptyLootEntry.emptyItem().setWeight(empty)).build();
    }

    @SubscribeEvent
    public static void onTrades(VillagerTradesEvent event) {
        if (event.getType() == VillagerProfession.MASON) {
            event.getTrades().get(3).add(sell(ModBlocks.DRIPSTONE_BLOCK.get(), 1, 4, 16, 10));
        }
    }

    @SubscribeEvent
    public static void onWandererTrades(WandererTradesEvent event) {
        event.getGenericTrades().add(sell(ModBlocks.SMALL_DRIPLEAF.get(), 1, 2, 5, 1));
        event.getGenericTrades().add(sell(ModBlocks.POINTED_DRIPSTONE.get(), 1, 2, 5, 1));
        event.getGenericTrades().add(sell(ModBlocks.ROOTED_DIRT.get(), 1, 2, 5, 1));
        event.getGenericTrades().add(sell(ModBlocks.MOSS_BLOCK.get(), 1, 2, 5, 1));
    }

    private static BasicTrade sell(IItemProvider item, int emeralds, int count, int uses, int xp) {
        return new BasicTrade(new ItemStack(Items.EMERALD, emeralds), new ItemStack(item, count), uses, xp, 0.05F);
    }
}
