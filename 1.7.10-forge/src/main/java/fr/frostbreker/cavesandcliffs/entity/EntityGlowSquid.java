package fr.frostbreker.cavesandcliffs.entity;

import fr.frostbreker.cavesandcliffs.init.ModItems;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.world.World;

public class EntityGlowSquid extends EntitySquid {
    public EntityGlowSquid(World world) {
        super(world);
    }

    /** Vanilla: spawns in water at least 33 blocks below sea level (y 30), in complete darkness. */
    @Override
    public boolean getCanSpawnHere() {
        int x = net.minecraft.util.MathHelper.floor_double(this.posX);
        int y = net.minecraft.util.MathHelper.floor_double(this.boundingBox.minY);
        int z = net.minecraft.util.MathHelper.floor_double(this.posZ);
        return y <= 30 && this.worldObj.getBlockLightValue(x, y, z) == 0 && !this.worldObj.canBlockSeeTheSky(x, y, z)
                && this.worldObj.checkNoEntityCollision(this.boundingBox);
    }

    @Override
    protected void dropFewItems(boolean wasRecentlyHit, int looting) {
        int count = 1 + this.rand.nextInt(3 + looting);
        this.dropItem(ModItems.GLOW_INK_SAC, count);
    }
}
