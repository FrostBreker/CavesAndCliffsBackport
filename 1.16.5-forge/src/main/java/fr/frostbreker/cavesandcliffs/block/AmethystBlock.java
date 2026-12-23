package fr.frostbreker.cavesandcliffs.block;

import fr.frostbreker.cavesandcliffs.init.ModSounds;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.world.World;

/** Amethyst chimes when a projectile hits it. */
public class AmethystBlock extends Block {
    public AmethystBlock(Properties props) {
        super(props);
    }

    @Override
    public void onProjectileHit(World world, BlockState state, BlockRayTraceResult hit, ProjectileEntity projectile) {
        if (!world.isClientSide) {
            BlockPos pos = hit.getBlockPos();
            world.playSound(null, pos, ModSounds.AMETHYST_HIT.get(), SoundCategory.BLOCKS, 1.0F, 0.5F + world.random.nextFloat() * 1.2F);
            world.playSound(null, pos, ModSounds.AMETHYST_CHIME.get(), SoundCategory.BLOCKS, 1.0F, 0.5F + world.random.nextFloat() * 1.2F);
        }
    }
}
