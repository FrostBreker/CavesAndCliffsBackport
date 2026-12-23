package fr.frostbreker.cavesandcliffs.item;

import fr.frostbreker.cavesandcliffs.init.ModSounds;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemShulkerBox;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.stats.StatList;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.translation.I18n;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/** The 1.17 bundle. A right click in an inventory puts items in or takes them out. */
public class BundleItem extends Item {
    public static final int MAX_WEIGHT = 64;
    private static final String TAG_ITEMS = "Items";
    private static final int BAR_COLOR = 0x6666FF;

    public BundleItem() {
        this.setMaxStackSize(1);
    }

    /** Bundle in the cursor, right click on a slot (vanilla {@code overrideStackedOnOther}). */
    public static void stackedOnOther(ItemStack bundle, Slot slot, EntityPlayer player) {
        ItemStack slotItem = slot.getStack();
        if (slotItem.isEmpty()) {
            ItemStack removed = removeOne(bundle);
            if (!removed.isEmpty()) {
                playSound(player, ModSounds.ITEM_BUNDLE_REMOVE_ONE);
                ItemStack rest = safeInsert(slot, removed);
                if (!rest.isEmpty()) add(bundle, rest);
            }
        } else if (canFitInside(slotItem)) {
            int space = (MAX_WEIGHT - getContentWeight(bundle)) / getWeight(slotItem);
            int taken = add(bundle, safeTake(slot, slotItem.getCount(), space, player));
            if (taken > 0) playSound(player, ModSounds.ITEM_BUNDLE_INSERT);
        }
    }

    /** Bundle in a slot, right clicked with the cursor stack (vanilla {@code overrideOtherStackedOnMe}). */
    public static void otherStackedOnMe(ItemStack bundle, ItemStack carried, Slot slot, EntityPlayer player) {
        if (!slot.canTakeStack(player)) {
            return;
        }
        if (carried.isEmpty()) {
            ItemStack removed = removeOne(bundle);
            if (!removed.isEmpty()) {
                playSound(player, ModSounds.ITEM_BUNDLE_REMOVE_ONE);
                player.inventory.setItemStack(removed);
            }
        } else {
            int added = add(bundle, carried);
            if (added > 0) {
                playSound(player, ModSounds.ITEM_BUNDLE_INSERT);
                carried.shrink(added);
                player.inventory.setItemStack(carried);
            }
        }
        slot.onSlotChanged();
    }

    private static boolean isSame(ItemStack a, ItemStack b) {
        return ItemStack.areItemsEqual(a, b) && ItemStack.areItemStackTagsEqual(a, b);
    }

    private static ItemStack safeInsert(Slot slot, ItemStack stack) {
        if (!stack.isEmpty() && slot.isItemValid(stack)) {
            int count = Math.min(stack.getCount(), Math.min(slot.getItemStackLimit(stack), stack.getMaxStackSize()));
            if (count > 0) {
                slot.putStack(stack.splitStack(count));
            }
        }
        return stack;
    }

    private static ItemStack safeTake(Slot slot, int count, int max, EntityPlayer player) {
        if (!slot.canTakeStack(player) || max <= 0) {
            return ItemStack.EMPTY;
        }
        ItemStack taken = slot.decrStackSize(Math.min(count, max));
        return taken.isEmpty() ? taken : slot.onTake(player, taken);
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        List<ItemStack> contents = getContents(stack);
        if (contents.isEmpty()) {
            return new ActionResult<>(EnumActionResult.FAIL, stack);
        }
        if (!world.isRemote) {
            for (ItemStack content : contents) {
                player.dropItem(content, true);
            }
        }
        stack.getTagCompound().removeTag(TAG_ITEMS);
        playSound(player, ModSounds.ITEM_BUNDLE_DROP_CONTENTS);
        player.addStat(StatList.getObjectUseStats(this));
        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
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

    /** Puts what fits of the stack into the bundle and returns the count. The stack itself does not change. */
    public static int add(ItemStack bundle, ItemStack stack) {
        if (stack.isEmpty() || !canFitInside(stack)) {
            return 0;
        }
        int count = Math.min(stack.getCount(), (MAX_WEIGHT - getContentWeight(bundle)) / getWeight(stack));
        if (count <= 0) {
            return 0;
        }
        NBTTagCompound tag = bundle.getTagCompound();
        if (tag == null) {
            tag = new NBTTagCompound();
            bundle.setTagCompound(tag);
        }
        NBTTagList old = tag.getTagList(TAG_ITEMS, 10);
        NBTTagList list = new NBTTagList();
        ItemStack first = stack.copy();
        first.setCount(count);
        int merged = -1;
        if (!(stack.getItem() instanceof BundleItem)) {
            for (int i = 0; i < old.tagCount() && merged < 0; i++) {
                ItemStack other = new ItemStack(old.getCompoundTagAt(i));
                if (isSame(other, stack) && other.getCount() < other.getMaxStackSize()) {
                    first.grow(other.getCount());
                    merged = i;
                }
            }
        }
        list.appendTag(first.writeToNBT(new NBTTagCompound()));
        for (int i = 0; i < old.tagCount(); i++) {
            if (i != merged) {
                list.appendTag(old.get(i));
            }
        }
        tag.setTag(TAG_ITEMS, list);
        return count;
    }

    private static int getWeight(ItemStack stack) {
        return stack.getItem() instanceof BundleItem ? 4 + getContentWeight(stack) : Math.max(1, MAX_WEIGHT / stack.getMaxStackSize());
    }

    public static int getContentWeight(ItemStack bundle) {
        int total = 0;
        for (ItemStack stack : getContents(bundle)) {
            total += getWeight(stack) * stack.getCount();
        }
        return total;
    }

    private static ItemStack removeOne(ItemStack bundle) {
        List<ItemStack> contents = getContents(bundle);
        if (contents.isEmpty()) {
            return ItemStack.EMPTY;
        }
        NBTTagList list = bundle.getTagCompound().getTagList(TAG_ITEMS, 10);
        list.removeTag(0);
        if (list.isEmpty()) {
            bundle.getTagCompound().removeTag(TAG_ITEMS);
        }
        return contents.get(0);
    }

    public static List<ItemStack> getContents(ItemStack bundle) {
        List<ItemStack> contents = new ArrayList<>();
        NBTTagCompound tag = bundle.getTagCompound();
        if (tag != null) {
            NBTTagList list = tag.getTagList(TAG_ITEMS, 10);
            for (int i = 0; i < list.tagCount(); i++) {
                contents.add(new ItemStack(list.getCompoundTagAt(i)));
            }
        }
        return contents;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
        tooltip.add(TextFormatting.GRAY + I18n.translateToLocalFormatted("item.cavesandcliffs.bundle.fullness", getContentWeight(stack), MAX_WEIGHT));
    }

    /** Vanilla {@code canFitInsideContainerItems}: everything except shulker boxes. */
    private static boolean canFitInside(ItemStack stack) {
        return !(stack.getItem() instanceof ItemShulkerBox);
    }

    private static void playSound(EntityPlayer player, SoundEvent sound) {
        player.playSound(sound, 0.8F, 0.8F + player.world.rand.nextFloat() * 0.4F);
    }
}
