package fr.frostbreker.cavesandcliffs.entity;

import fr.frostbreker.cavesandcliffs.init.ModItems;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class EntityGlowSquid extends EntitySquid {
    public EntityGlowSquid(World world) {
        super(world);
    }

    /** Vanilla: spawns in water at least 33 blocks below sea level, in complete darkness (no sky light). */
    @Override
    public boolean getCanSpawnHere() {
        BlockPos pos = new BlockPos(this.posX, this.posY, this.posZ);
        return this.posY <= this.world.getSeaLevel() - 33
                && this.world.getLight(pos) == 0
                && !this.world.canSeeSky(pos)
                && this.world.getBlockState(pos).getMaterial() == net.minecraft.block.material.Material.WATER;
    }

    /** Without this, the loot table of the squid is used and {@link #dropFewItems} never runs. */
    @Override
    protected ResourceLocation getLootTable() {
        return null;
    }

    @Override
    protected void dropFewItems(boolean wasRecentlyHit, int lootingModifier) {
        int count = 1 + this.rand.nextInt(3 + lootingModifier);
        this.dropItem(ModItems.GLOW_INK_SAC, count);
    }
}
