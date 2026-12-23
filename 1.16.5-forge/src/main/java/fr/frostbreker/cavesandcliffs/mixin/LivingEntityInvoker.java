package fr.frostbreker.cavesandcliffs.mixin;

import net.minecraft.entity.LivingEntity;
import net.minecraft.util.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(LivingEntity.class)
public interface LivingEntityInvoker {
    @Invoker("isDamageSourceBlocked")
    boolean cavesandcliffs$isDamageSourceBlocked(DamageSource source);
}
