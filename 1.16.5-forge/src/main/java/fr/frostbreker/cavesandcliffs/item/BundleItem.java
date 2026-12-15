package fr.frostbreker.cavesandcliffs.item;

import fr.frostbreker.cavesandcliffs.init.ModSounds;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.inventory.container.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.stats.Stats;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Vanilla 1.17 bundle: holds up to 64 "weight" of items, managed by right clicks in inventories. */
public class BundleItem extends Item {
    public static final int MAX_WEIGHT = 64;
    private static final String TAG_ITEMS = "Items";
    private static final int BAR_COLOR = 0x6666FF;

    public BundleItem(Properties props) {
        super(props);
    }

    public static float getFullnessDisplay(ItemStack stack) {
        return getContentWeight(stack) / (float) MAX_WEIGHT;
    }

    /** Bundle in the cursor, right click on a slot (vanilla {@code overrideStackedOnOther}). */
    public static boolean stackedOnOther(ItemStack bundle, Slot slot, PlayerEntity player) {
        ItemStack slotItem = slot.getItem();
        if (slotItem.isEmpty()) {
            removeOne(bundle).ifPresent(removed -> {
                playRemoveOneSound(player);
                ItemStack rest = safeInsert(slot, removed);
                if (!rest.isEmpty()) add(bundle, rest);
            });
        } else if (canFitInside(slotItem)) {
            int space = (MAX_WEIGHT - getContentWeight(bundle)) / getWeight(slotItem);
            int taken = add(bundle, safeTake(slot, slotItem.getCount(), space, player));
            if (taken > 0) playInsertSound(player);
        }
        return true;
    }

    /** Bundle in a slot, right clicked with the cursor stack (vanilla {@code overrideOtherStackedOnMe}). */
    public static boolean otherStackedOnMe(ItemStack bundle, ItemStack carried, Slot slot, PlayerEntity player) {
        if (!slot.mayPickup(player)) {
            return false;
        }
        if (carried.isEmpty()) {
            removeOne(bundle).ifPresent(removed -> {
                playRemoveOneSound(player);
                player.inventory.setCarried(removed);
            });
        } else {
            int added = add(bundle, carried);
            if (added > 0) {
                playInsertSound(player);
                carried.shrink(added);
            }
        }
        slot.setChanged();
        return true;
    }

    private static ItemStack safeInsert(Slot slot, ItemStack stack) {
        if (!stack.isEmpty() && slot.mayPlace(stack)) {
            ItemStack current = slot.getItem();
            int count = Math.min(stack.getCount(), slot.getMaxStackSize(stack) - current.getCount());
            if (current.isEmpty()) {
                slot.set(stack.split(count));
            } else if (ItemStack.isSame(current, stack) && ItemStack.tagMatches(current, stack)) {
                stack.shrink(count);
                current.grow(count);
                slot.set(current);
            }
        }
        return stack;
    }

    private static ItemStack safeTake(Slot slot, int count, int max, PlayerEntity player) {
        if (!slot.mayPickup(player) || max <= 0) {
            return ItemStack.EMPTY;
        }
        ItemStack taken = slot.remove(Math.min(count, max));
        if (!taken.isEmpty()) {
            slot.onTake(player, taken);
        }
        return taken;
    }

    @Override
    public ActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (dropContents(stack, player)) {
            playDropContentsSound(player);
            player.awardStat(Stats.ITEM_USED.get(this));
            return ActionResult.sidedSuccess(stack, world.isClientSide());
        }
        return ActionResult.fail(stack);
    }

    @Override
    public boolean showDurabilityBar(ItemStack stack) {
        return getContentWeight(stack) > 0;
    }

    @Override
    public double getDurabilityForDisplay(ItemStack stack) {
        // Vanilla bar width: min(1 + 12 * weight / 64, 13) of 13 pixels.
        return 1.0D - Math.min(1 + 12 * getContentWeight(stack) / MAX_WEIGHT, 13) / 13.0D;
    }

    @Override
    public int getRGBDurabilityForDisplay(ItemStack stack) {
        return BAR_COLOR;
    }

    private static int add(ItemStack bundle, ItemStack stack) {
        if (stack.isEmpty() || !canFitInside(stack)) {
            return 0;
        }
        CompoundNBT tag = bundle.getOrCreateTag();
        if (!tag.contains(TAG_ITEMS)) {
            tag.put(TAG_ITEMS, new ListNBT());
        }
        int weight = getContentWeight(bundle);
        int itemWeight = getWeight(stack);
        int count = Math.min(stack.getCount(), (MAX_WEIGHT - weight) / itemWeight);
        if (count == 0) {
            return 0;
        }
        ListNBT list = tag.getList(TAG_ITEMS, 10);
        Optional<CompoundNBT> match = getMatchingItem(stack, list);
        if (match.isPresent()) {
            CompoundNBT found = match.get();
            ItemStack merged = ItemStack.of(found);
            merged.grow(count);
            merged.save(found);
            list.remove(found);
            list.add(0, found);
        } else {
            ItemStack copy = stack.copy();
            copy.setCount(count);
            CompoundNBT saved = new CompoundNBT();
            copy.save(saved);
            list.add(0, saved);
        }
        return count;
    }

    private static Optional<CompoundNBT> getMatchingItem(ItemStack stack, ListNBT list) {
        if (stack.getItem() instanceof BundleItem) {
            return Optional.empty();
        }
        for (int i = 0; i < list.size(); i++) {
            CompoundNBT tag = list.getCompound(i);
            ItemStack other = ItemStack.of(tag);
            if (ItemStack.isSame(other, stack) && ItemStack.tagMatches(other, stack) && other.getCount() < other.getMaxStackSize()) {
                return Optional.of(tag);
            }
        }
        return Optional.empty();
    }

    private static int getWeight(ItemStack stack) {
        if (stack.getItem() instanceof BundleItem) {
            return 4 + getContentWeight(stack);
        }
        return MAX_WEIGHT / stack.getMaxStackSize();
    }

    public static int getContentWeight(ItemStack bundle) {
        int total = 0;
        for (ItemStack stack : getContents(bundle)) {
            total += getWeight(stack) * stack.getCount();
        }
        return total;
    }

    private static Optional<ItemStack> removeOne(ItemStack bundle) {
        CompoundNBT tag = bundle.getOrCreateTag();
        if (!tag.contains(TAG_ITEMS)) {
            return Optional.empty();
        }
        ListNBT list = tag.getList(TAG_ITEMS, 10);
        if (list.isEmpty()) {
            return Optional.empty();
        }
        ItemStack removed = ItemStack.of(list.getCompound(0));
        list.remove(0);
        if (list.isEmpty()) {
            bundle.removeTagKey(TAG_ITEMS);
        }
        return Optional.of(removed);
    }

    private static boolean dropContents(ItemStack bundle, PlayerEntity player) {
        CompoundNBT tag = bundle.getOrCreateTag();
        if (!tag.contains(TAG_ITEMS)) {
            return false;
        }
        if (player instanceof net.minecraft.entity.player.ServerPlayerEntity) {
            ListNBT list = tag.getList(TAG_ITEMS, 10);
            for (int i = 0; i < list.size(); i++) {
                player.drop(ItemStack.of(list.getCompound(i)), true);
            }
        }
        bundle.removeTagKey(TAG_ITEMS);
        return true;
    }

    public static List<ItemStack> getContents(ItemStack bundle) {
        List<ItemStack> out = new ArrayList<>();
        CompoundNBT tag = bundle.getTag();
        if (tag == null) return out;
        ListNBT list = tag.getList(TAG_ITEMS, 10);
        for (int i = 0; i < list.size(); i++) {
            out.add(ItemStack.of(list.getCompound(i)));
        }
        return out;
    }

    @Override
    public void appendHoverText(ItemStack stack, World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
        tooltip.add(new TranslationTextComponent("item.minecraft.bundle.fullness", getContentWeight(stack), MAX_WEIGHT).withStyle(TextFormatting.GRAY));
    }

    /** Vanilla {@code canFitInsideContainerItems}: everything except shulker boxes. */
    private static boolean canFitInside(ItemStack stack) {
        return !(stack.getItem() instanceof net.minecraft.item.BlockItem && ((net.minecraft.item.BlockItem) stack.getItem()).getBlock() instanceof net.minecraft.block.ShulkerBoxBlock);
    }

    private static void playRemoveOneSound(PlayerEntity player) {
        player.playSound(ModSounds.ITEM_BUNDLE_REMOVE_ONE.get(), 0.8F, 0.8F + player.level.random.nextFloat() * 0.4F);
    }

    private static void playInsertSound(PlayerEntity player) {
        player.playSound(ModSounds.ITEM_BUNDLE_INSERT.get(), 0.8F, 0.8F + player.level.random.nextFloat() * 0.4F);
    }

    private static void playDropContentsSound(PlayerEntity player) {
        player.playSound(ModSounds.ITEM_BUNDLE_DROP_CONTENTS.get(), 0.8F, 0.8F + player.level.random.nextFloat() * 0.4F);
    }
}
