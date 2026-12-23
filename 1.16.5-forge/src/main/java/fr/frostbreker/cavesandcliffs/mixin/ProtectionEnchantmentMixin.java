package fr.frostbreker.cavesandcliffs.mixin;

import fr.frostbreker.cavesandcliffs.block.PointedDripstoneBlock;
import net.minecraft.enchantment.ProtectionEnchantment;
import net.minecraft.util.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Feather Falling also protects from a stalagmite. */
@Mixin(ProtectionEnchantment.class)
public abstract class ProtectionEnchantmentMixin {
    @ModifyVariable(method = "getDamageProtection", at = @At("HEAD"), argsOnly = true)
    private DamageSource cavesandcliffs$stalagmiteIsAFall(DamageSource source) {
        return source == PointedDripstoneBlock.STALAGMITE ? DamageSource.FALL : source;
    }
}
