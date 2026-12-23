package fr.frostbreker.cavesandcliffs.mixin;

import fr.frostbreker.cavesandcliffs.CaveConfig;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.LightType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Random;

/** Since 1.18 a monster needs a block light level of 0. The sky light rules do not change. */
@Mixin(MonsterEntity.class)
public abstract class MonsterEntityMixin {
    @Inject(method = "isDarkEnoughToSpawn", at = @At("HEAD"), cancellable = true)
    private static void cavesandcliffs$noBlockLight(IServerWorld world, BlockPos pos, Random random, CallbackInfoReturnable<Boolean> cir) {
        if (CaveConfig.MONSTERS_NEED_DARKNESS.get() && world.getBrightness(LightType.BLOCK, pos) > 0) {
            cir.setReturnValue(false);
        }
    }
}
