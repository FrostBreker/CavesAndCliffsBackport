package fr.frostbreker.cavesandcliffs.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.monster.ShulkerEntity;
import net.minecraft.entity.projectile.ShulkerBulletEntity;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.vector.Vector3d;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Vanilla 1.17: a shulker hit by a shulker bullet teleports and leaves a copy of itself behind. */
@Mixin(ShulkerEntity.class)
public abstract class ShulkerEntityMixin {
    @Shadow @Final protected static DataParameter<Byte> DATA_COLOR_ID;

    @Shadow protected abstract boolean teleportSomewhere();

    @Shadow private boolean isClosed() {
        throw new AssertionError();
    }

    @Inject(method = "hurt", at = @At("RETURN"))
    private void cavesandcliffs$duplicate(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        ShulkerEntity self = (ShulkerEntity) (Object) this;
        if (!cir.getReturnValueZ() || self.level.isClientSide || !self.isAlive() || !(source.getDirectEntity() instanceof ShulkerBulletEntity)) {
            return;
        }
        Vector3d position = self.position();
        AxisAlignedBB box = self.getBoundingBox();
        if (this.isClosed() || !this.teleportSomewhere()) {
            return;
        }
        int near = self.level.getEntities(EntityType.SHULKER, box.inflate(8.0D), Entity::isAlive).size();
        if (self.level.random.nextFloat() < (near - 1) / 5.0F) {
            return;
        }
        ShulkerEntity copy = EntityType.SHULKER.create(self.level);
        if (copy != null) {
            copy.getEntityData().set(DATA_COLOR_ID, self.getEntityData().get(DATA_COLOR_ID));
            copy.moveTo(position);
            self.level.addFreshEntity(copy);
        }
    }
}
