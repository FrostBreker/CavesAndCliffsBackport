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
        GLOW_BERRIES = reg("glow_berries", new ItemFood(2, 0.1F, false) {
            /** Berries plant a cave vine under a block. Anywhere else they are eaten. */
            @Override public EnumActionResult onItemUse(EntityPlayer p, World w, BlockPos pos, EnumHand h, EnumFacing f, float x, float y, float z) {
                BlockPos tp = w.getBlockState(pos).getBlock().isReplaceable(w, pos) ? pos : pos.offset(f);
                ItemStack stack = p.getHeldItem(h);
                if (!p.canPlayerEdit(tp, f, stack) || !w.mayPlace(ModBlocks.CAVE_VINES, tp, false, f, null)) return EnumActionResult.PASS;
                if (!w.isRemote) {
                    w.setBlockState(tp, ModBlocks.CAVE_VINES.getDefaultState());
                    w.playSound(null, tp, SoundEvents.BLOCK_GRASS_PLACE, SoundCategory.BLOCKS, 1.0F, 0.8F);
                    if (!p.capabilities.isCreativeMode) stack.shrink(1);
                }
                return EnumActionResult.SUCCESS;
            }
        });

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
            private final String[] INSTRUMENTS = new String[]{
                    "ponder_goat_horn", "sing_goat_horn", "seek_goat_horn", "feel_goat_horn",
                    "admire_goat_horn", "call_goat_horn", "yearn_goat_horn", "dream_goat_horn"
            };

            @Override
            public net.minecraft.item.EnumAction getItemUseAction(ItemStack s) {
                return EnumAction.BOW;
            }

            @Override
            public int getMaxItemUseDuration(ItemStack s) {
                return 140;
            }

            @Override
            public ActionResult<ItemStack> onItemRightClick(World w, EntityPlayer p, EnumHand h) {
                ItemStack stack = p.getHeldItem(h);
                int idx = 0;
                if (stack.hasTagCompound() && stack.getTagCompound().hasKey("instrument")) {
                    String inst = stack.getTagCompound().getString("instrument");
                    for (int i = 0; i < INSTRUMENTS.length; i++) {
                        if (inst.endsWith(INSTRUMENTS[i])) {
                            idx = i;
                            break;
                        }
                    }
                }
                net.minecraft.util.SoundEvent sound = net.minecraftforge.fml.common.registry.ForgeRegistries.SOUND_EVENTS.getValue(
                        new net.minecraft.util.ResourceLocation("wildupdate", "item.goat_horn.sound." + idx));
                w.playSound(null, p.getPosition(), sound != null ? sound : ModSounds.GOAT_HORN_CALL, SoundCategory.RECORDS, 16.0F, 1.0F);
                p.setActiveHand(h);
                p.getCooldownTracker().setCooldown(this, 140);
                return new ActionResult<>(EnumActionResult.SUCCESS, stack);
            }

            @Override
            public void getSubItems(net.minecraft.creativetab.CreativeTabs tab, net.minecraft.util.NonNullList<ItemStack> items) {
                if (this.isInCreativeTab(tab)) {
                    for (String inst : INSTRUMENTS) {
                        ItemStack s = new ItemStack(this);
                        net.minecraft.nbt.NBTTagCompound tag = new net.minecraft.nbt.NBTTagCompound();
                        tag.setString("instrument", "minecraft:" + inst);
                        s.setTagCompound(tag);
                        items.add(s);
                    }
                }
            }

            @Override
            public void addInformation(ItemStack stack, @javax.annotation.Nullable World worldIn, java.util.List<String> tooltip, net.minecraft.client.util.ITooltipFlag flagIn) {
                String inst = stack.hasTagCompound() && stack.getTagCompound().hasKey("instrument")
                        ? stack.getTagCompound().getString("instrument")
                        : "minecraft:ponder_goat_horn";
                String name = inst.contains(":") ? inst.substring(inst.indexOf(':') + 1) : inst;
                String key = "instrument.minecraft." + name;
                tooltip.add(net.minecraft.util.text.TextFormatting.GRAY + net.minecraft.client.resources.I18n.format(key));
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
