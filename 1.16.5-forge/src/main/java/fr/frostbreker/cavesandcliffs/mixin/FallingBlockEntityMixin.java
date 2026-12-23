package fr.frostbreker.cavesandcliffs.mixin;

import fr.frostbreker.cavesandcliffs.block.PointedDripstoneBlock;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.item.FallingBlockEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** A falling stalactite has its own damage source, and so its own death message. */
@Mixin(FallingBlockEntity.class)
public abstract class FallingBlockEntityMixin {
    @Shadow
    private BlockState blockState;

    @Redirect(method = "causeFallDamage", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;hurt(Lnet/minecraft/util/DamageSource;F)Z"))
    private boolean cavesandcliffs$stalactiteDamage(Entity target, DamageSource source, float amount) {
        if (!(this.blockState.getBlock() instanceof PointedDripstoneBlock)) {
            return target.hurt(source, amount);
        }
        // The vanilla helmet protection only knows the anvil and the falling block.
        if (target instanceof LivingEntity && !target.level.isClientSide) {
            LivingEntity living = (LivingEntity) target;
            ItemStack helmet = living.getItemBySlot(EquipmentSlotType.HEAD);
            if (!helmet.isEmpty()) {
                helmet.hurtAndBreak((int) (amount * 4.0F + living.getRandom().nextFloat() * amount * 2.0F), living, wearer -> wearer.broadcastBreakEvent(EquipmentSlotType.HEAD));
                amount *= 0.75F;
            }
        }
        return target.hurt(PointedDripstoneBlock.FALLING_STALACTITE, amount);
    }
}
