package fr.frostbreker.cavesandcliffs.mixin;

import fr.frostbreker.cavesandcliffs.block.PointedDripstoneBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.DamageSource;
import net.minecraft.world.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** A fall on a stalagmite has its own death message. */
@Mixin(LivingEntity.class)
public abstract class StalagmiteFallMixin {
    @ModifyArg(method = "causeFallDamage", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;hurt(Lnet/minecraft/util/DamageSource;F)Z"))
    private DamageSource cavesandcliffs$stalagmiteDamage(DamageSource source) {
        // The game rule only knows the vanilla source.
        return PointedDripstoneBlock.isFallingOnStalagmite((Entity) (Object) this) && ((Entity) (Object) this).level.getGameRules().getBoolean(GameRules.RULE_FALL_DAMAGE)
                ? PointedDripstoneBlock.STALAGMITE : source;
    }
}
