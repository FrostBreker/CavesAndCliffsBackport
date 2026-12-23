package fr.frostbreker.cavesandcliffs.mixin;

import fr.frostbreker.cavesandcliffs.block.CaveVines;
import net.minecraft.block.BlockState;
import net.minecraft.entity.CreatureEntity;
import net.minecraft.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.entity.passive.FoxEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IWorldReader;
import net.minecraftforge.event.ForgeEventFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Foxes pick the glow berries of cave vines. */
@Mixin(FoxEntity.EatBerriesGoal.class)
public abstract class FoxEatBerriesGoalMixin extends MoveToBlockGoal {
    private FoxEatBerriesGoalMixin(CreatureEntity mob, double speed, int range) {
        super(mob, speed, range);
    }

    @Inject(method = "isValidTarget", at = @At("RETURN"), cancellable = true)
    private void cavesandcliffs$caveVines(IWorldReader world, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ() && CaveVines.hasBerries(world.getBlockState(pos))) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "onReachedTarget", at = @At("HEAD"), cancellable = true)
    private void cavesandcliffs$pickGlowBerries(CallbackInfo ci) {
        BlockState state = this.mob.level.getBlockState(this.blockPos);
        if (CaveVines.hasBerries(state) && ForgeEventFactory.getMobGriefingEvent(this.mob.level, this.mob)) {
            CaveVines.use(state, this.mob.level, this.blockPos);
            ci.cancel();
        }
    }
}
