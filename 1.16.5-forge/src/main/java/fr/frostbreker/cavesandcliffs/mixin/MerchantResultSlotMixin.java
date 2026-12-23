package fr.frostbreker.cavesandcliffs.mixin;

import fr.frostbreker.cavesandcliffs.event.AdvancementEvents;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.container.MerchantResultSlot;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Tells the "Star Trader" advancement about a trade. */
@Mixin(MerchantResultSlot.class)
public abstract class MerchantResultSlotMixin {
    @Inject(method = "onTake", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/merchant/IMerchant;notifyTrade(Lnet/minecraft/item/MerchantOffer;)V"))
    private void cavesandcliffs$onTrade(PlayerEntity player, ItemStack stack, CallbackInfoReturnable<ItemStack> cir) {
        AdvancementEvents.onTrade(player);
    }
}
