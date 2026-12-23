package fr.frostbreker.cavesandcliffs.mixin;

import net.minecraft.entity.item.FallingBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(FallingBlockEntity.class)
public interface FallingBlockEntityAccessor {
    @Accessor("fallDamageAmount")
    void cavesandcliffs$setFallDamageAmount(float amount);
}
