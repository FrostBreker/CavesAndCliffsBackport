package fr.frostbreker.cavesandcliffs.mixin;

import fr.frostbreker.cavesandcliffs.block.GlowingSign;
import net.minecraft.block.BlockState;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.tileentity.SignTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Stores the glowing text of a sign under the vanilla 1.17 name. */
@Mixin(SignTileEntity.class)
public abstract class SignTileEntityMixin extends TileEntity implements GlowingSign {
    @Unique
    private boolean cavesandcliffs$glowing;

    private SignTileEntityMixin(TileEntityType<?> type) {
        super(type);
    }

    @Inject(method = "save", at = @At("RETURN"))
    private void cavesandcliffs$saveGlowing(CompoundNBT nbt, CallbackInfoReturnable<CompoundNBT> cir) {
        nbt.putBoolean("GlowingText", this.cavesandcliffs$glowing);
    }

    @Inject(method = "load", at = @At("TAIL"))
    private void cavesandcliffs$loadGlowing(BlockState state, CompoundNBT nbt, CallbackInfo ci) {
        this.cavesandcliffs$glowing = nbt.getBoolean("GlowingText");
    }

    @Override
    public boolean cavesandcliffs$isGlowing() {
        return this.cavesandcliffs$glowing;
    }

    @Override
    public boolean cavesandcliffs$setGlowing(boolean glowing) {
        if (this.cavesandcliffs$glowing == glowing) {
            return false;
        }
        this.cavesandcliffs$glowing = glowing;
        this.setChanged();
        if (this.level != null) {
            this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
        }
        return true;
    }
}
