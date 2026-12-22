package fr.frostbreker.cavesandcliffs.init;

import cpw.mods.fml.common.registry.GameRegistry;
import fr.frostbreker.cavesandcliffs.CavesAndCliffsMod;
import fr.frostbreker.cavesandcliffs.entity.EntityAxolotl;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.*;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public class ModItems {
    public static Item RAW_COPPER, RAW_IRON, RAW_GOLD, COPPER_INGOT, AMETHYST_SHARD, GLOW_INK_SAC;
    public static Item GLOW_BERRIES, SPYGLASS, GOAT_HORN, POWDER_SNOW_BUCKET, AXOLOTL_BUCKET, MUSIC_DISC_OTHERSIDE;

    public static void init() {
        RAW_COPPER = reg("raw_copper", new Item());
        RAW_IRON = reg("raw_iron", new Item());
        RAW_GOLD = reg("raw_gold", new Item());
        COPPER_INGOT = reg("copper_ingot", new Item());
        AMETHYST_SHARD = reg("amethyst_shard", new Item());
        GLOW_INK_SAC = reg("glow_ink_sac", new Item());
        GLOW_BERRIES = reg("glow_berries", new ItemFood(2, 0.1F, false));

        SPYGLASS = reg("spyglass", new Item() {
            @Override public int getMaxItemUseDuration(ItemStack s) { return 1200; }
            @Override public EnumAction getItemUseAction(ItemStack s) { return EnumAction.bow; }
            @Override public ItemStack onItemRightClick(ItemStack s, World w, EntityPlayer p) {
                w.playSoundAtEntity(p, CavesAndCliffsMod.MOD_ID + ":item.spyglass.use", 1.0F, 1.0F);
                p.setItemInUse(s, this.getMaxItemUseDuration(s));
                return s;
            }
        }.setMaxStackSize(1));

        GOAT_HORN = reg("goat_horn", new Item() {
            private final String[] INSTRUMENTS = new String[]{
                    "ponder_goat_horn", "sing_goat_horn", "seek_goat_horn", "feel_goat_horn",
                    "admire_goat_horn", "call_goat_horn", "yearn_goat_horn", "dream_goat_horn"
            };

            @Override
            public ItemStack onItemRightClick(ItemStack s, World w, EntityPlayer p) {
                int idx = 0;
                if (s.hasTagCompound() && s.getTagCompound().hasKey("instrument")) {
                    String inst = s.getTagCompound().getString("instrument");
                    for (int i = 0; i < INSTRUMENTS.length; i++) {
                        if (inst.endsWith(INSTRUMENTS[i])) {
                            idx = i;
                            break;
                        }
                    }
                }
                String sound = cpw.mods.fml.common.Loader.isModLoaded("wildupdate")
                        ? "wildupdate:item.goat_horn.sound." + idx
                        : CavesAndCliffsMod.MOD_ID + ":item.goat_horn.sound.0";
                w.playSoundAtEntity(p, sound, 16.0F, 1.0F);
                return s;
            }

            @Override
            @SuppressWarnings({"unchecked", "rawtypes"})
            public void getSubItems(Item item, net.minecraft.creativetab.CreativeTabs tab, java.util.List list) {
                for (String inst : INSTRUMENTS) {
                    ItemStack st = new ItemStack(item);
                    net.minecraft.nbt.NBTTagCompound tag = new net.minecraft.nbt.NBTTagCompound();
                    tag.setString("instrument", "minecraft:" + inst);
                    st.setTagCompound(tag);
                    list.add(st);
                }
            }

            @Override
            @SuppressWarnings({"unchecked", "rawtypes"})
            public void addInformation(ItemStack stack, EntityPlayer player, java.util.List tooltip, boolean adv) {
                String inst = stack.hasTagCompound() && stack.getTagCompound().hasKey("instrument")
                        ? stack.getTagCompound().getString("instrument")
                        : "minecraft:ponder_goat_horn";
                String name = inst.contains(":") ? inst.substring(inst.indexOf(':') + 1) : inst;
                tooltip.add(net.minecraft.util.EnumChatFormatting.GRAY + net.minecraft.util.StatCollector.translateToLocal("instrument.minecraft." + name));
            }
        }.setMaxStackSize(1));

        POWDER_SNOW_BUCKET = reg("powder_snow_bucket", new Item() {
            @Override public boolean onItemUse(ItemStack s, EntityPlayer p, World w, int x, int y, int z, int side, float hx, float hy, float hz) {
                if (side == 0) y--; else if (side == 1) y++; else if (side == 2) z--; else if (side == 3) z++; else if (side == 4) x--; else if (side == 5) x++;
                if (w.isAirBlock(x, y, z)) {
                    if (!w.isRemote) {
                        w.setBlock(x, y, z, ModBlocks.POWDER_SNOW);
                        if (!p.capabilities.isCreativeMode) p.inventory.setInventorySlotContents(p.inventory.currentItem, new ItemStack(Items.bucket));
                    }
                    return true;
                }
                return false;
            }
        }.setMaxStackSize(1));

        AXOLOTL_BUCKET = reg("axolotl_bucket", new Item() {
            @Override public boolean onItemUse(ItemStack s, EntityPlayer p, World w, int x, int y, int z, int side, float hx, float hy, float hz) {
                if (side == 0) y--; else if (side == 1) y++; else if (side == 2) z--; else if (side == 3) z++; else if (side == 4) x--; else if (side == 5) x++;
                if (!w.isRemote) {
                    if (w.isAirBlock(x, y, z)) w.setBlock(x, y, z, Blocks.water);
                    EntityAxolotl ax = new EntityAxolotl(w);
                    if (s != null && s.hasTagCompound()) {
                        ax.loadFromBucketTag(s.getTagCompound());
                        if (s.hasDisplayName()) ax.setCustomNameTag(s.getDisplayName());
                    }
                    ax.setPosition(x + 0.5, y + 0.1, z + 0.5);
                    w.spawnEntityInWorld(ax);
                    if (!p.capabilities.isCreativeMode) p.inventory.setInventorySlotContents(p.inventory.currentItem, new ItemStack(Items.bucket));
                }
                return true;
            }
        }.setMaxStackSize(1));

        MUSIC_DISC_OTHERSIDE = reg("music_disc_otherside", new ItemRecord("otherside") {
            @Override public ResourceLocation getRecordResource(String name) {
                return new ResourceLocation(CavesAndCliffsMod.MOD_ID, "music_disc.otherside");
            }
        });
    }

    public static void registerRecipes() {
        GameRegistry.addSmelting(RAW_COPPER, new ItemStack(COPPER_INGOT), 0.7F);
        GameRegistry.addSmelting(ModBlocks.COPPER_ORE, new ItemStack(COPPER_INGOT), 0.7F);
        GameRegistry.addSmelting(ModBlocks.DEEPSLATE_COPPER_ORE, new ItemStack(COPPER_INGOT), 0.7F);
        GameRegistry.addSmelting(RAW_IRON, new ItemStack(Items.iron_ingot), 0.7F);
        GameRegistry.addSmelting(RAW_GOLD, new ItemStack(Items.gold_ingot), 1.0F);
        GameRegistry.addSmelting(ModBlocks.COBBLED_DEEPSLATE, new ItemStack(ModBlocks.DEEPSLATE), 0.1F);
        GameRegistry.addSmelting(ModBlocks.DEEPSLATE_BRICKS, new ItemStack(ModBlocks.CRACKED_DEEPSLATE_BRICKS), 0.1F);
        GameRegistry.addSmelting(ModBlocks.DEEPSLATE_TILES, new ItemStack(ModBlocks.CRACKED_DEEPSLATE_TILES), 0.1F);

        GameRegistry.addShapedRecipe(new ItemStack(ModBlocks.COPPER_BLOCK), "###", "###", "###", '#', COPPER_INGOT);
        GameRegistry.addShapelessRecipe(new ItemStack(COPPER_INGOT, 9), ModBlocks.COPPER_BLOCK);
        GameRegistry.addShapedRecipe(new ItemStack(ModBlocks.RAW_COPPER_BLOCK), "###", "###", "###", '#', RAW_COPPER);
        GameRegistry.addShapelessRecipe(new ItemStack(RAW_COPPER, 9), ModBlocks.RAW_COPPER_BLOCK);
        GameRegistry.addShapedRecipe(new ItemStack(ModBlocks.RAW_IRON_BLOCK), "###", "###", "###", '#', RAW_IRON);
        GameRegistry.addShapelessRecipe(new ItemStack(RAW_IRON, 9), ModBlocks.RAW_IRON_BLOCK);
        GameRegistry.addShapedRecipe(new ItemStack(ModBlocks.RAW_GOLD_BLOCK), "###", "###", "###", '#', RAW_GOLD);
        GameRegistry.addShapelessRecipe(new ItemStack(RAW_GOLD, 9), ModBlocks.RAW_GOLD_BLOCK);

        GameRegistry.addShapedRecipe(new ItemStack(ModBlocks.LIGHTNING_ROD), "#", "#", "#", '#', COPPER_INGOT);
        GameRegistry.addShapedRecipe(new ItemStack(SPYGLASS), "A", "C", "C", 'A', AMETHYST_SHARD, 'C', COPPER_INGOT);
        GameRegistry.addShapedRecipe(new ItemStack(ModBlocks.TINTED_GLASS, 2), " A ", "AGA", " A ", 'A', AMETHYST_SHARD, 'G', Blocks.glass);
        GameRegistry.addShapedRecipe(new ItemStack(ModBlocks.AMETHYST_BLOCK), "##", "##", '#', AMETHYST_SHARD);
        GameRegistry.addShapedRecipe(new ItemStack(ModBlocks.CUT_COPPER, 4), "##", "##", '#', ModBlocks.COPPER_BLOCK);
        GameRegistry.addShapedRecipe(new ItemStack(ModBlocks.POLISHED_DEEPSLATE, 4), "##", "##", '#', ModBlocks.COBBLED_DEEPSLATE);
        GameRegistry.addShapedRecipe(new ItemStack(ModBlocks.DEEPSLATE_BRICKS, 4), "##", "##", '#', ModBlocks.POLISHED_DEEPSLATE);
        GameRegistry.addShapedRecipe(new ItemStack(ModBlocks.DEEPSLATE_TILES, 4), "##", "##", '#', ModBlocks.DEEPSLATE_BRICKS);
        GameRegistry.addShapedRecipe(new ItemStack(ModBlocks.MOSS_CARPET, 3), "##", '#', ModBlocks.MOSS_BLOCK);
        GameRegistry.addShapedRecipe(new ItemStack(ModBlocks.CANDLE), "S", "B", 'S', Items.string, 'B', Items.slime_ball);

        // Deepslate & Cut Copper slabs + waxed variants
        GameRegistry.addShapedRecipe(new ItemStack(ModBlocks.COBBLED_DEEPSLATE_SLAB, 6), "###", '#', ModBlocks.COBBLED_DEEPSLATE);
        GameRegistry.addShapedRecipe(new ItemStack(ModBlocks.POLISHED_DEEPSLATE_SLAB, 6), "###", '#', ModBlocks.POLISHED_DEEPSLATE);
        GameRegistry.addShapedRecipe(new ItemStack(ModBlocks.DEEPSLATE_BRICK_SLAB, 6), "###", '#', ModBlocks.DEEPSLATE_BRICKS);
        GameRegistry.addShapedRecipe(new ItemStack(ModBlocks.DEEPSLATE_TILE_SLAB, 6), "###", '#', ModBlocks.DEEPSLATE_TILES);
        GameRegistry.addShapedRecipe(new ItemStack(ModBlocks.CUT_COPPER_SLAB, 6), "###", '#', ModBlocks.CUT_COPPER);
        GameRegistry.addShapedRecipe(new ItemStack(ModBlocks.EXPOSED_CUT_COPPER_SLAB, 6), "###", '#', ModBlocks.EXPOSED_CUT_COPPER);
        GameRegistry.addShapedRecipe(new ItemStack(ModBlocks.WEATHERED_CUT_COPPER_SLAB, 6), "###", '#', ModBlocks.WEATHERED_CUT_COPPER);
        GameRegistry.addShapedRecipe(new ItemStack(ModBlocks.OXIDIZED_CUT_COPPER_SLAB, 6), "###", '#', ModBlocks.OXIDIZED_CUT_COPPER);
        GameRegistry.addShapedRecipe(new ItemStack(ModBlocks.WAXED_CUT_COPPER_SLAB, 6), "###", '#', ModBlocks.WAXED_CUT_COPPER);
        GameRegistry.addShapedRecipe(new ItemStack(ModBlocks.WAXED_EXPOSED_CUT_COPPER_SLAB, 6), "###", '#', ModBlocks.WAXED_EXPOSED_CUT_COPPER);
        GameRegistry.addShapedRecipe(new ItemStack(ModBlocks.WAXED_WEATHERED_CUT_COPPER_SLAB, 6), "###", '#', ModBlocks.WAXED_WEATHERED_CUT_COPPER);
        GameRegistry.addShapedRecipe(new ItemStack(ModBlocks.WAXED_OXIDIZED_CUT_COPPER_SLAB, 6), "###", '#', ModBlocks.WAXED_OXIDIZED_CUT_COPPER);
        GameRegistry.addShapedRecipe(new ItemStack(ModBlocks.WAXED_CUT_COPPER_STAIRS, 4), "#  ", "## ", "###", '#', ModBlocks.WAXED_CUT_COPPER);
        GameRegistry.addShapedRecipe(new ItemStack(ModBlocks.WAXED_EXPOSED_CUT_COPPER_STAIRS, 4), "#  ", "## ", "###", '#', ModBlocks.WAXED_EXPOSED_CUT_COPPER);
        GameRegistry.addShapedRecipe(new ItemStack(ModBlocks.WAXED_WEATHERED_CUT_COPPER_STAIRS, 4), "#  ", "## ", "###", '#', ModBlocks.WAXED_WEATHERED_CUT_COPPER);
        GameRegistry.addShapedRecipe(new ItemStack(ModBlocks.WAXED_OXIDIZED_CUT_COPPER_STAIRS, 4), "#  ", "## ", "###", '#', ModBlocks.WAXED_OXIDIZED_CUT_COPPER);
        GameRegistry.addShapelessRecipe(new ItemStack(ModBlocks.WAXED_CUT_COPPER), ModBlocks.CUT_COPPER, Items.slime_ball);
        GameRegistry.addShapelessRecipe(new ItemStack(ModBlocks.WAXED_EXPOSED_CUT_COPPER), ModBlocks.EXPOSED_CUT_COPPER, Items.slime_ball);
        GameRegistry.addShapelessRecipe(new ItemStack(ModBlocks.WAXED_WEATHERED_CUT_COPPER), ModBlocks.WEATHERED_CUT_COPPER, Items.slime_ball);
        GameRegistry.addShapelessRecipe(new ItemStack(ModBlocks.WAXED_OXIDIZED_CUT_COPPER), ModBlocks.OXIDIZED_CUT_COPPER, Items.slime_ball);
    }

    private static Item reg(String name, Item item) {
        item.setUnlocalizedName(CavesAndCliffsMod.MOD_ID + "." + name).setTextureName(CavesAndCliffsMod.MOD_ID + ":" + name).setCreativeTab(CavesAndCliffsMod.TAB);
        GameRegistry.registerItem(item, name);
        return item;
    }
}
