package fr.frostbreker.cavesandcliffs.mixin;

import fr.frostbreker.cavesandcliffs.init.ModItems;
import net.minecraft.entity.passive.FoxEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Glow berries breed foxes. */
@Mixin(FoxEntity.class)
public abstract class FoxEntityMixin {
    @Inject(method = "isFood", at = @At("RETURN"), cancellable = true)
    private void cavesandcliffs$glowBerries(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (stack.getItem() == ModItems.GLOW_BERRIES.get()) {
            cir.setReturnValue(true);
        }
    }
}
