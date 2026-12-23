package fr.frostbreker.cavesandcliffs.entity;

import fr.frostbreker.cavesandcliffs.init.ModParticles;
import fr.frostbreker.cavesandcliffs.init.ModSounds;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.passive.SquidEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IWorld;
import net.minecraft.world.World;

import java.util.Random;

/** Vanilla 1.17 glow squid: a squid that shines, and goes dark for 100 ticks when it is hurt. */
public class GlowSquidEntity extends SquidEntity {
    private static final DataParameter<Integer> DARK_TICKS = EntityDataManager.defineId(GlowSquidEntity.class, DataSerializers.INT);

    public GlowSquidEntity(EntityType<? extends SquidEntity> type, World world) {
        super(type, world);
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return SquidEntity.createAttributes();
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DARK_TICKS, 0);
    }

    public int getDarkTicksRemaining() {
        return this.entityData.get(DARK_TICKS);
    }

    private void setDarkTicks(int ticks) {
        this.entityData.set(DARK_TICKS, ticks);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        int dark = this.getDarkTicksRemaining();
        if (dark > 0 && !this.level.isClientSide) {
            this.setDarkTicks(dark - 1);
        }
        this.level.addParticle(ModParticles.GLOW.get(), this.getRandomX(0.6D), this.getRandomY(), this.getRandomZ(0.6D), 0.0D, 0.0D, 0.0D);
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        boolean hurt = super.hurt(src, amount);
        if (hurt) {
            this.setDarkTicks(100);
        }
        return hurt;
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT nbt) {
        super.addAdditionalSaveData(nbt);
        nbt.putInt("DarkTicksRemaining", this.getDarkTicksRemaining());
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT nbt) {
        super.readAdditionalSaveData(nbt);
        this.setDarkTicks(nbt.getInt("DarkTicksRemaining"));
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

    /** Vanilla: 33 blocks under the sea level or lower, in total darkness. */
    public static boolean checkGlowSquidSpawnRules(EntityType<GlowSquidEntity> type, IWorld world, SpawnReason reason, BlockPos pos, Random rand) {
        return pos.getY() <= world.getSeaLevel() - 33 && world.getRawBrightness(pos, 0) == 0 && world.getBlockState(pos).is(Blocks.WATER);
    }
}
