package fr.frostbreker.cavesandcliffs.mixin;

import fr.frostbreker.cavesandcliffs.item.BundleItem;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.container.ClickType;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.Slot;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Vanilla 1.17 bundle clicks: a right click with or on a bundle moves items in or out of it. */
@Mixin(Container.class)
public abstract class ContainerMixin {
    @Inject(method = "clicked", at = @At("HEAD"), cancellable = true)
    private void cavesandcliffs$bundleClick(int slotId, int button, ClickType type, PlayerEntity player, CallbackInfoReturnable<ItemStack> cir) {
        if (type != ClickType.PICKUP || button != 1 || slotId < 0) {
            return;
        }
        Container self = (Container) (Object) this;
        if (slotId >= self.slots.size()) {
            return;
        }
        Slot slot = self.getSlot(slotId);
        ItemStack carried = player.inventory.getCarried();
        ItemStack slotItem = slot.getItem();
        boolean handled = false;
        if (carried.getItem() instanceof BundleItem) {
            handled = BundleItem.stackedOnOther(carried, slot, player);
        } else if (slotItem.getItem() instanceof BundleItem) {
            handled = BundleItem.otherStackedOnMe(slotItem, carried, slot, player);
        }
        if (handled) {
            cir.setReturnValue(ItemStack.EMPTY);
        }
    }
}
