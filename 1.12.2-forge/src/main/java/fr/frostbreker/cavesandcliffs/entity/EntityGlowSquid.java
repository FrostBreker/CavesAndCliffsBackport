package fr.frostbreker.cavesandcliffs.entity;

import fr.frostbreker.cavesandcliffs.CavesAndCliffsMod;
import fr.frostbreker.cavesandcliffs.init.ModEntities;
import fr.frostbreker.cavesandcliffs.init.ModSounds;
import fr.frostbreker.cavesandcliffs.util.CaveParticle;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** The 1.17 glow squid. It goes dark for 100 ticks when something hurts it. */
public class EntityGlowSquid extends EntitySquid {
    public static final ResourceLocation LOOT = new ResourceLocation(CavesAndCliffsMod.MOD_ID, "entities/glow_squid");
    private static final DataParameter<Integer> DARK_TICKS = EntityDataManager.createKey(EntityGlowSquid.class, DataSerializers.VARINT);

    public EntityGlowSquid(World world) {
        super(world);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataManager.register(DARK_TICKS, 0);
    }

    public int getDarkTicksRemaining() {
        return this.dataManager.get(DARK_TICKS);
    }

    private void setDarkTicks(int ticks) {
        this.dataManager.set(DARK_TICKS, ticks);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        int dark = this.getDarkTicksRemaining();
        if (dark > 0 && !this.world.isRemote) {
            this.setDarkTicks(dark - 1);
        }
        CaveParticle.GLOW.spawn(this.world, this.posX + (this.rand.nextDouble() * 2.0D - 1.0D) * this.width * 0.6D, this.posY + this.rand.nextDouble() * this.height,
                this.posZ + (this.rand.nextDouble() * 2.0D - 1.0D) * this.width * 0.6D, 0.0D, 0.0D, 0.0D);
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        boolean hurt = super.attackEntityFrom(source, amount);
        if (hurt && !this.world.isRemote) {
            this.setDarkTicks(100);
            if (this.getRevengeTarget() != null) {
                this.squirt();
            }
        }
        return hurt;
    }

    private Vec3d turn(Vec3d vector) {
        return vector.rotatePitch(this.prevSquidPitch * ((float) Math.PI / 180.0F)).rotateYaw(-this.prevRenderYawOffset * ((float) Math.PI / 180.0F));
    }

    /** A cloud of glowing ink. */
    private void squirt() {
        this.playSound(ModSounds.GLOW_SQUID_SQUIRT, this.getSoundVolume(), this.getSoundPitch());
        Vec3d mouth = this.turn(new Vec3d(0.0D, -1.0D, 0.0D)).add(this.posX, this.posY + 0.5D, this.posZ);
        for (int i = 0; i < 30; i++) {
            Vec3d speed = this.turn(new Vec3d(this.rand.nextFloat() * 0.6D - 0.3D, -1.0D, this.rand.nextFloat() * 0.6D - 0.3D)).scale(0.03D + this.rand.nextFloat() * 0.2D);
            CaveParticle.GLOW_SQUID_INK.send(this.world, mouth.x, mouth.y, mouth.z, speed.x, speed.y, speed.z);
        }
    }

    /** Full light, except while it is dark. */
    @SideOnly(Side.CLIENT)
    @Override
    public int getBrightnessForRender() {
        int light = super.getBrightnessForRender();
        int own = (int) (MathHelper.clamp(1.0F - this.getDarkTicksRemaining() / 10.0F, 0.0F, 1.0F) * 15.0F);
        return Math.max(own << 4, light & 0xFFFF) | light & 0xFFFF0000;
    }

    @Override
    public boolean isCreatureType(EnumCreatureType type, boolean forSpawnCount) {
        return forSpawnCount ? type == ModEntities.UNDERGROUND_WATER_CREATURE : super.isCreatureType(type, false);
    }

    /** Vanilla: 33 blocks under the sea level or lower, in total darkness. */
    @Override
    public boolean getCanSpawnHere() {
        BlockPos pos = new BlockPos(this);
        return pos.getY() <= this.world.getSeaLevel() - 33 && this.world.getLight(pos) == 0 && this.world.getBlockState(pos).getMaterial() == Material.WATER;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nbt) {
        super.writeEntityToNBT(nbt);
        nbt.setInteger("DarkTicksRemaining", this.getDarkTicksRemaining());
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nbt) {
        super.readEntityFromNBT(nbt);
        this.setDarkTicks(nbt.getInteger("DarkTicksRemaining"));
    }

    @Override
    protected ResourceLocation getLootTable() {
        return LOOT;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.GLOW_SQUID_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.GLOW_SQUID_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.GLOW_SQUID_DEATH;
    }
}
