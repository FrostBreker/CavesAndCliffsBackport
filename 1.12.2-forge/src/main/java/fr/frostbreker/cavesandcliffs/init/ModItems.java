package fr.frostbreker.cavesandcliffs.init;

import fr.frostbreker.cavesandcliffs.CavesAndCliffsMod;
import fr.frostbreker.cavesandcliffs.entity.EntityAxolotl;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.*;
import net.minecraft.util.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.GameRegistry;

import java.util.ArrayList;
import java.util.List;

public class ModItems {
    public static final List<Item> ALL_ITEMS = new ArrayList<>();

    public static Item RAW_COPPER, RAW_IRON, RAW_GOLD, COPPER_INGOT, AMETHYST_SHARD, GLOW_INK_SAC;
    public static Item GLOW_BERRIES, SPYGLASS, GOAT_HORN, POWDER_SNOW_BUCKET, AXOLOTL_BUCKET, MUSIC_DISC_OTHERSIDE;

    public static void init() {
        for (Block b : ModBlocks.ITEM_BLOCKS) {
            Item bi = new ItemBlock(b).setRegistryName(b.getRegistryName());
            ALL_ITEMS.add(bi);
        }
        RAW_COPPER = reg("raw_copper", new Item());
        RAW_IRON = reg("raw_iron", new Item());
        RAW_GOLD = reg("raw_gold", new Item());
        COPPER_INGOT = reg("copper_ingot", new Item());
        AMETHYST_SHARD = reg("amethyst_shard", new Item());
        GLOW_INK_SAC = reg("glow_ink_sac", new Item());
        GLOW_BERRIES = reg("glow_berries", new ItemFood(2, 0.1F, false));

        SPYGLASS = reg("spyglass", new Item() {
            @Override public int getMaxItemUseDuration(ItemStack s) { return 1200; }
            @Override public EnumAction getItemUseAction(ItemStack s) { return EnumAction.BOW; }
            @Override public ActionResult<ItemStack> onItemRightClick(World w, EntityPlayer p, EnumHand h) {
                w.playSound(null, p.getPosition(), ModSounds.SPYGLASS_USE, SoundCategory.PLAYERS, 1.0F, 1.0F);
                p.setActiveHand(h);
                return new ActionResult<>(EnumActionResult.SUCCESS, p.getHeldItem(h));
            }
        }.setMaxStackSize(1));

        GOAT_HORN = reg("goat_horn", new Item() {
            @Override public ActionResult<ItemStack> onItemRightClick(World w, EntityPlayer p, EnumHand h) {
                w.playSound(null, p.getPosition(), ModSounds.GOAT_HORN_CALL, SoundCategory.RECORDS, 16.0F, 1.0F);
                p.getCooldownTracker().setCooldown(this, 140);
                return new ActionResult<>(EnumActionResult.SUCCESS, p.getHeldItem(h));
            }
        }.setMaxStackSize(1));

        POWDER_SNOW_BUCKET = reg("powder_snow_bucket", new Item() {
            @Override public EnumActionResult onItemUse(EntityPlayer p, World w, BlockPos pos, EnumHand h, EnumFacing f, float x, float y, float z) {
                BlockPos tp = pos.offset(f);
                if (w.isAirBlock(tp)) {
                    if (!w.isRemote) {
                        w.setBlockState(tp, ModBlocks.POWDER_SNOW.getDefaultState());
                        if (!p.capabilities.isCreativeMode) p.setHeldItem(h, new ItemStack(Items.BUCKET));
                    }
                    return EnumActionResult.SUCCESS;
                }
                return EnumActionResult.PASS;
            }
        }.setMaxStackSize(1));

        AXOLOTL_BUCKET = reg("axolotl_bucket", new Item() {
            @Override public EnumActionResult onItemUse(EntityPlayer p, World w, BlockPos pos, EnumHand h, EnumFacing f, float x, float y, float z) {
                BlockPos tp = pos.offset(f);
                if (!w.isRemote) {
                    if (w.isAirBlock(tp)) w.setBlockState(tp, Blocks.WATER.getDefaultState());
                    EntityAxolotl ax = new EntityAxolotl(w);
                    ItemStack held = p.getHeldItem(h);
                    if (held.hasTagCompound()) {
                        ax.loadFromBucketTag(held.getTagCompound());
                        if (held.hasDisplayName()) ax.setCustomNameTag(held.getDisplayName());
                    }
                    ax.setPosition(tp.getX() + 0.5, tp.getY() + 0.1, tp.getZ() + 0.5);
                    w.spawnEntity(ax);
                    w.playSound(null, tp, SoundEvents.ITEM_BUCKET_EMPTY, SoundCategory.NEUTRAL, 1.0F, 1.0F);
                    if (!p.capabilities.isCreativeMode) p.setHeldItem(h, new ItemStack(Items.BUCKET));
                }
                return EnumActionResult.SUCCESS;
            }
        }.setMaxStackSize(1));

        MUSIC_DISC_OTHERSIDE = reg("music_disc_otherside", new ModRecord("otherside", ModSounds.MUSIC_DISC_OTHERSIDE));
    }

    public static void registerSmelting() {
        GameRegistry.addSmelting(RAW_COPPER, new ItemStack(COPPER_INGOT), 0.7F);
        GameRegistry.addSmelting(ModBlocks.COPPER_ORE, new ItemStack(COPPER_INGOT), 0.7F);
        GameRegistry.addSmelting(ModBlocks.DEEPSLATE_COPPER_ORE, new ItemStack(COPPER_INGOT), 0.7F);
        GameRegistry.addSmelting(RAW_IRON, new ItemStack(Items.IRON_INGOT), 0.7F);
        GameRegistry.addSmelting(RAW_GOLD, new ItemStack(Items.GOLD_INGOT), 1.0F);
        GameRegistry.addSmelting(ModBlocks.COBBLED_DEEPSLATE, new ItemStack(ModBlocks.DEEPSLATE), 0.1F);
        GameRegistry.addSmelting(ModBlocks.DEEPSLATE_BRICKS, new ItemStack(ModBlocks.CRACKED_DEEPSLATE_BRICKS), 0.1F);
        GameRegistry.addSmelting(ModBlocks.DEEPSLATE_TILES, new ItemStack(ModBlocks.CRACKED_DEEPSLATE_TILES), 0.1F);
    }

    private static Item reg(String name, Item item) {
        item.setRegistryName(CavesAndCliffsMod.MOD_ID, name).setTranslationKey(CavesAndCliffsMod.MOD_ID + "." + name).setCreativeTab(CavesAndCliffsMod.TAB);
        ALL_ITEMS.add(item);
        return item;
    }

    private static class ModRecord extends ItemRecord {
        ModRecord(String name, SoundEvent sound) { super(name, sound); }
    }
}
