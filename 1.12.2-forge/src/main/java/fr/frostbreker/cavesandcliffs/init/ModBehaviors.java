package fr.frostbreker.cavesandcliffs.init;

import fr.frostbreker.cavesandcliffs.block.Candle;
import fr.frostbreker.cavesandcliffs.block.Copper;
import fr.frostbreker.cavesandcliffs.block.PowderSnow;
import fr.frostbreker.cavesandcliffs.item.CaveItems;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDispenser;
import net.minecraft.block.state.IBlockState;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBehaviorDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityDispenser;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;

/** What the dispensers do with the new items, and what burns. */
public final class ModBehaviors {
    private ModBehaviors() {
    }

    public static void register() {
        BlockDispenser.DISPENSE_BEHAVIOR_REGISTRY.putObject(ModItems.AXOLOTL_BUCKET, new BehaviorDefaultDispenseItem() {
            private final BehaviorDefaultDispenseItem drop = new BehaviorDefaultDispenseItem();

            @Override
            public ItemStack dispenseStack(IBlockSource source, ItemStack stack) {
                BlockPos pos = front(source);
                if (!((CaveItems.AxolotlBucket) stack.getItem()).tryPlaceContainedLiquid(null, source.getWorld(), pos)) {
                    return this.drop.dispense(source, stack);
                }
                CaveItems.AxolotlBucket.release(source.getWorld(), stack, pos);
                return new ItemStack(Items.BUCKET);
            }
        });
        BlockDispenser.DISPENSE_BEHAVIOR_REGISTRY.putObject(ModItems.POWDER_SNOW_BUCKET, new BehaviorDefaultDispenseItem() {
            private final BehaviorDefaultDispenseItem drop = new BehaviorDefaultDispenseItem();

            @Override
            public ItemStack dispenseStack(IBlockSource source, ItemStack stack) {
                BlockPos pos = front(source);
                World world = source.getWorld();
                if (!world.isAirBlock(pos)) {
                    return this.drop.dispense(source, stack);
                }
                world.setBlockState(pos, ModBlocks.POWDER_SNOW.getDefaultState(), 3);
                world.playSound(null, pos, ModSounds.ITEM_BUCKET_EMPTY_POWDER_SNOW, SoundCategory.BLOCKS, 1.0F, 1.0F);
                return new ItemStack(Items.BUCKET);
            }
        });
        // An empty bucket also takes powder snow.
        wrap(Items.BUCKET, (source, stack, old) -> {
            BlockPos pos = front(source);
            if (source.getWorld().getBlockState(pos).getBlock() != ModBlocks.POWDER_SNOW) {
                return old.dispense(source, stack);
            }
            ItemStack filled = PowderSnow.scoop(source.getWorld(), pos, null);
            stack.shrink(1);
            if (stack.isEmpty()) {
                return filled;
            }
            if (source.<TileEntityDispenser>getBlockTileEntity().addItemStack(filled) < 0) {
                new BehaviorDefaultDispenseItem().dispense(source, filled);
            }
            return stack;
        });
        // Flint and steel lights candles.
        wrap(Items.FLINT_AND_STEEL, (source, stack, old) -> {
            BlockPos pos = front(source);
            World world = source.getWorld();
            if (!Candle.light(world, pos)) {
                return old.dispense(source, stack);
            }
            world.playSound(null, pos, SoundEvents.ITEM_FLINTANDSTEEL_USE, SoundCategory.BLOCKS, 1.0F, 1.0F);
            if (stack.attemptDamageItem(1, world.rand, null)) {
                stack.setCount(0);
            }
            return stack;
        });
        registerWax(Items.SLIME_BALL);
        registerFire();
    }

    /** The honeycomb of other mods waxes too: their names are known after the items are registered. */
    public static void registerHoneycombs() {
        for (ItemStack honeycomb : OreDictionary.getOres("honeycomb", false)) {
            if (honeycomb.getItem() != Items.SLIME_BALL) {
                registerWax(honeycomb.getItem());
            }
        }
    }

    private static void registerWax(Item wax) {
        wrap(wax, (source, stack, old) -> {
            BlockPos pos = front(source);
            IBlockState waxed = Copper.isWax(stack) ? Copper.waxed(source.getWorld().getBlockState(pos)) : null;
            if (waxed == null) {
                return old.dispense(source, stack);
            }
            Copper.applyWax(source.getWorld(), pos, waxed);
            source.getWorld().playEvent(1000, source.getBlockPos(), 0);
            source.getWorld().playEvent(2000, source.getBlockPos(), smokeDirection(source));
            stack.shrink(1);
            return stack;
        });
    }

    private static int smokeDirection(IBlockSource source) {
        net.minecraft.util.EnumFacing facing = source.getBlockState().getValue(BlockDispenser.FACING);
        return facing.getXOffset() + 1 + (facing.getZOffset() + 1) * 3;
    }

    private static BlockPos front(IBlockSource source) {
        return source.getBlockPos().offset(source.getBlockState().getValue(BlockDispenser.FACING));
    }

    private interface Wrapped {
        ItemStack dispense(IBlockSource source, ItemStack stack, IBehaviorDispenseItem old);
    }

    /** Keeps the behaviour that vanilla or another mod gave to the item. */
    private static void wrap(Item item, Wrapped behavior) {
        IBehaviorDispenseItem old = BlockDispenser.DISPENSE_BEHAVIOR_REGISTRY.getObject(item);
        BlockDispenser.DISPENSE_BEHAVIOR_REGISTRY.putObject(item, (source, stack) -> behavior.dispense(source, stack, old));
    }

    private static void registerFire() {
        burn(30, 60, ModBlocks.AZALEA_LEAVES, ModBlocks.FLOWERING_AZALEA_LEAVES, ModBlocks.AZALEA, ModBlocks.FLOWERING_AZALEA, ModBlocks.HANGING_ROOTS);
        burn(60, 100, ModBlocks.SPORE_BLOSSOM, ModBlocks.BIG_DRIPLEAF, ModBlocks.BIG_DRIPLEAF_STEM, ModBlocks.SMALL_DRIPLEAF);
        burn(15, 100, ModBlocks.GLOW_LICHENS);
        burn(15, 60, ModBlocks.CAVE_VINES, ModBlocks.CAVE_VINES_PLANT);
    }

    private static void burn(int encouragement, int flammability, Block... blocks) {
        for (Block block : blocks) {
            Blocks.FIRE.setFireInfo(block, encouragement, flammability);
        }
    }
}
