package fr.frostbreker.cavesandcliffs.mixin;

import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.BushBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockReader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Moss and rooted dirt are in the vanilla 1.17 dirt tag, so plants and saplings grow on them. */
@Mixin(BushBlock.class)
public abstract class BushBlockMixin {
    @Inject(method = "mayPlaceOn", at = @At("RETURN"), cancellable = true)
    private void cavesandcliffs$dirt(BlockState ground, IBlockReader world, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ() && (ground.is(ModBlocks.MOSS_BLOCK.get()) || ground.is(ModBlocks.ROOTED_DIRT.get()))) {
            cir.setReturnValue(true);
        }
    }
}
