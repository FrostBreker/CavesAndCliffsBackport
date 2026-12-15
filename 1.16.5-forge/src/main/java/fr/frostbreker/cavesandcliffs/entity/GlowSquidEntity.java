package fr.frostbreker.cavesandcliffs.entity;

import fr.frostbreker.cavesandcliffs.init.ModItems;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.passive.SquidEntity;
import fr.frostbreker.cavesandcliffs.init.ModSounds;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IWorld;
import net.minecraft.world.World;

import java.util.Random;

public class GlowSquidEntity extends SquidEntity {
    public GlowSquidEntity(EntityType<? extends SquidEntity> type, World world) {
        super(type, world);
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return SquidEntity.createAttributes();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.GLOW_SQUID_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return ModSounds.GLOW_SQUID_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.GLOW_SQUID_DEATH.get();
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        boolean hurt = super.hurt(src, amount);
        if (hurt && !this.level.isClientSide) {
            this.playSound(ModSounds.GLOW_SQUID_SQUIRT.get(), this.getSoundVolume(), this.getVoicePitch());
        }
        return hurt;
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource src, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(src, looting, recentlyHit);
        int count = 1 + this.random.nextInt(3 + looting);
        this.spawnAtLocation(ModItems.GLOW_INK_SAC.get(), count);
    }

    public static boolean checkGlowSquidSpawnRules(EntityType<GlowSquidEntity> type, IWorld world, SpawnReason reason, BlockPos pos, Random rand) {
        return pos.getY() <= 40 && world.getFluidState(pos).isSource();
    }
}
