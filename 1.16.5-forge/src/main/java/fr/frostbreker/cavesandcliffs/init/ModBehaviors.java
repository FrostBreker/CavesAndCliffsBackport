package fr.frostbreker.cavesandcliffs.init;

import fr.frostbreker.cavesandcliffs.block.CandleBlock;
import fr.frostbreker.cavesandcliffs.block.CandleCakeBlock;
import fr.frostbreker.cavesandcliffs.block.WeatheringCopper;
import fr.frostbreker.cavesandcliffs.mixin.DispenserBlockAccessor;
import fr.frostbreker.cavesandcliffs.mixin.FireBlockInvoker;
import fr.frostbreker.cavesandcliffs.util.BlockParticles;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ComposterBlock;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.FireBlock;
import net.minecraft.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.dispenser.IDispenseItemBehavior;
import net.minecraft.dispenser.OptionalDispenseBehavior;
import net.minecraft.item.BucketItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.tileentity.DispenserTileEntity;
import net.minecraft.util.IItemProvider;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Dispensers, composters and fire: the vanilla lists that 1.17 made longer. */
public final class ModBehaviors {
    private ModBehaviors() {
    }

    public static void register() {
        registerDispensers();
        registerCompost();
        registerFlammable();
    }

    private static void registerDispensers() {
        DispenserBlock.registerBehavior(ModItems.AXOLOTL_BUCKET.get(), new DefaultDispenseItemBehavior() {
            private final DefaultDispenseItemBehavior drop = new DefaultDispenseItemBehavior();

            @Override
            public ItemStack execute(IBlockSource source, ItemStack stack) {
                BucketItem bucket = (BucketItem) stack.getItem();
                BlockPos pos = front(source);
                World world = source.getLevel();
                if (bucket.emptyBucket(null, world, pos, null)) {
                    bucket.checkExtraContent(world, stack, pos);
                    return new ItemStack(Items.BUCKET);
                }
                return this.drop.dispense(source, stack);
            }
        });
        DispenserBlock.registerBehavior(ModItems.POWDER_SNOW_BUCKET.get(), new DefaultDispenseItemBehavior() {
            private final DefaultDispenseItemBehavior drop = new DefaultDispenseItemBehavior();

            @Override
            public ItemStack execute(IBlockSource source, ItemStack stack) {
                BlockPos pos = front(source);
                World world = source.getLevel();
                if (!world.isEmptyBlock(pos)) {
                    return this.drop.dispense(source, stack);
                }
                world.setBlock(pos, ModBlocks.POWDER_SNOW.get().defaultBlockState(), 3);
                world.playSound(null, pos, ModSounds.ITEM_BUCKET_EMPTY_POWDER_SNOW.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
                return new ItemStack(Items.BUCKET);
            }
        });
        // An empty bucket also takes powder snow.
        wrap(Items.BUCKET, (source, stack, old) -> {
            BlockPos pos = front(source);
            World world = source.getLevel();
            if (!world.getBlockState(pos).is(ModBlocks.POWDER_SNOW.get())) {
                return old.dispense(source, stack);
            }
            world.setBlock(pos, Blocks.AIR.defaultBlockState(), 11);
            world.playSound(null, pos, ModSounds.ITEM_BUCKET_FILL_POWDER_SNOW.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
            ItemStack filled = new ItemStack(ModItems.POWDER_SNOW_BUCKET.get());
            stack.shrink(1);
            if (stack.isEmpty()) {
                return filled;
            }
            if (source.<DispenserTileEntity>getEntity().addItem(filled) < 0) {
                new DefaultDispenseItemBehavior().dispense(source, filled);
            }
            return stack;
        });
        // Flint and steel lights candles.
        wrap(Items.FLINT_AND_STEEL, (source, stack, old) -> {
            BlockPos pos = front(source);
            World world = source.getLevel();
            BlockState state = world.getBlockState(pos);
            boolean candle = state.getBlock() instanceof CandleBlock && CandleBlock.canLight(state);
            if (!candle && !(state.getBlock() instanceof CandleCakeBlock && !state.getValue(CandleCakeBlock.LIT))) {
                return old.dispense(source, stack);
            }
            world.setBlock(pos, state.setValue(CandleBlock.LIT, true), 11);
            world.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundCategory.BLOCKS, 1.0F, 1.0F);
            if (stack.hurt(1, world.random, null)) {
                stack.setCount(0);
            }
            return stack;
        });
        // A honeycomb waxes copper.
        wrap(Items.HONEYCOMB, (source, stack, old) -> new OptionalDispenseBehavior() {
            @Override
            public ItemStack execute(IBlockSource from, ItemStack honeycomb) {
                BlockPos pos = front(from);
                BlockState waxed = WeatheringCopper.waxed(from.getLevel().getBlockState(pos));
                if (waxed == null) {
                    return super.execute(from, honeycomb);
                }
                wax(from.getLevel(), pos, waxed);
                honeycomb.shrink(1);
                this.setSuccess(true);
                return honeycomb;
            }
        }.dispense(source, stack));
    }

    public static void wax(World world, BlockPos pos, BlockState waxed) {
        world.setBlock(pos, waxed, 11);
        world.playSound(null, pos, ModSounds.ITEM_HONEYCOMB_WAX_ON.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
        BlockParticles.onFaces(world, pos, ModParticles.WAX_ON.get(), 3, 5);
    }

    private static BlockPos front(IBlockSource source) {
        return source.getPos().relative(source.getBlockState().getValue(DispenserBlock.FACING));
    }

    private interface Wrapped {
        ItemStack dispense(IBlockSource source, ItemStack stack, IDispenseItemBehavior old);
    }

    /** Keeps the behavior that vanilla or another mod gave to the item. */
    private static void wrap(Item item, Wrapped behavior) {
        IDispenseItemBehavior old = DispenserBlockAccessor.cavesandcliffs$getBehaviors().get(item);
        DispenserBlock.registerBehavior(item, (source, stack) -> behavior.dispense(source, stack, old));
    }

    private static void compost(float chance, IItemProvider... items) {
        for (IItemProvider item : items) {
            ComposterBlock.COMPOSTABLES.put(item.asItem(), chance);
        }
    }

    private static void registerCompost() {
        compost(0.3F, ModBlocks.AZALEA_LEAVES.get(), ModItems.GLOW_BERRIES.get(), ModBlocks.MOSS_CARPET.get(), ModBlocks.SMALL_DRIPLEAF.get(), ModBlocks.HANGING_ROOTS.get());
        compost(0.5F, ModBlocks.FLOWERING_AZALEA_LEAVES.get(), ModBlocks.GLOW_LICHEN.get());
        compost(0.65F, ModBlocks.SPORE_BLOSSOM.get(), ModBlocks.AZALEA.get(), ModBlocks.MOSS_BLOCK.get(), ModBlocks.BIG_DRIPLEAF.get());
        compost(0.85F, ModBlocks.FLOWERING_AZALEA.get());
    }

    private static void registerFlammable() {
        burn(30, 60, ModBlocks.AZALEA_LEAVES.get(), ModBlocks.FLOWERING_AZALEA_LEAVES.get(), ModBlocks.AZALEA.get(), ModBlocks.FLOWERING_AZALEA.get(), ModBlocks.HANGING_ROOTS.get());
        burn(60, 100, ModBlocks.SPORE_BLOSSOM.get(), ModBlocks.BIG_DRIPLEAF.get(), ModBlocks.BIG_DRIPLEAF_STEM.get(), ModBlocks.SMALL_DRIPLEAF.get());
        burn(15, 100, ModBlocks.GLOW_LICHEN.get());
    }

    private static void burn(int encouragement, int flammability, Block... blocks) {
        FireBlockInvoker fire = (FireBlockInvoker) (FireBlock) Blocks.FIRE;
        for (Block block : blocks) {
            fire.cavesandcliffs$setFlammable(block, encouragement, flammability);
        }
    }
}
