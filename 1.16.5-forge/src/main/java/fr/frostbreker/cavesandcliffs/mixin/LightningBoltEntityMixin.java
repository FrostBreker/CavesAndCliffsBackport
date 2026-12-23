package fr.frostbreker.cavesandcliffs.mixin;

import fr.frostbreker.cavesandcliffs.event.AdvancementEvents;
import net.minecraft.block.BlockState;
import net.minecraft.entity.effect.LightningBoltEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Counts the fires of a lightning bolt for the "Surge Protector" advancement. */
@Mixin(LightningBoltEntity.class)
public abstract class LightningBoltEntityMixin {
    @Unique
    private int cavesandcliffs$fires;
    @Unique
    private boolean cavesandcliffs$done;

    @Redirect(method = "spawnFire", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;setBlockAndUpdate(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;)Z"))
    private boolean cavesandcliffs$countFire(World world, BlockPos pos, BlockState state) {
        this.cavesandcliffs$fires++;
        return world.setBlockAndUpdate(pos, state);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void cavesandcliffs$onGone(CallbackInfo ci) {
        LightningBoltEntity bolt = (LightningBoltEntity) (Object) this;
        if (!bolt.level.isClientSide && !bolt.isAlive() && !this.cavesandcliffs$done) {
            this.cavesandcliffs$done = true;
            if (this.cavesandcliffs$fires == 0) {
                AdvancementEvents.onHarmlessBolt(bolt.level, bolt.blockPosition());
            }
        }
    }
}
