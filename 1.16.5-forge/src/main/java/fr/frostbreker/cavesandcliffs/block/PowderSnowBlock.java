package fr.frostbreker.cavesandcliffs.block;

import fr.frostbreker.cavesandcliffs.event.FreezeEvents;
import fr.frostbreker.cavesandcliffs.init.ModParticles;
import fr.frostbreker.cavesandcliffs.init.ModSounds;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.item.FallingBlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.Items;
import net.minecraft.pathfinding.PathNodeType;
import net.minecraft.pathfinding.PathType;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.shapes.EntitySelectionContext;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.shapes.VoxelShapes;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.GameRules;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/** Vanilla 1.17 powder snow: entities sink in and freeze; leather boots let living entities walk on it. */
public class PowderSnowBlock extends Block {
    private static final VoxelShape FALLING_COLLISION_SHAPE = VoxelShapes.box(0.0D, 0.0D, 0.0D, 1.0D, 0.9F, 1.0D);

    public PowderSnowBlock(Properties props) {
        super(props);
    }

    @Override
    public boolean skipRendering(BlockState state, BlockState adjacent, Direction dir) {
        return adjacent.is(this) || super.skipRendering(state, adjacent, dir);
    }

    @Override
    public VoxelShape getOcclusionShape(BlockState state, IBlockReader world, BlockPos pos) {
        return VoxelShapes.empty();
    }

    @Override
    public void entityInside(BlockState state, World world, BlockPos pos, Entity entity) {
        if (!(entity instanceof LivingEntity) || entity.level.getBlockState(new BlockPos(entity.getX(), entity.getY() - 1.0E-5D, entity.getZ())).is(this) || entity.level.getBlockState(entity.blockPosition()).is(this)) {
            entity.makeStuckInBlock(state, new Vector3d(0.9D, 1.5D, 0.9D));
            if (world.isClientSide) {
                boolean moved = entity.xOld != entity.getX() || entity.zOld != entity.getZ();
                if (moved && world.random.nextBoolean()) {
                    world.addParticle(ModParticles.SNOWFLAKE.get(), entity.getX(), pos.getY() + 1, entity.getZ(),
                            (world.random.nextFloat() * 2.0F - 1.0F) * 0.083333336F, 0.05F, (world.random.nextFloat() * 2.0F - 1.0F) * 0.083333336F);
                }
            }
        }
        FreezeEvents.setInPowderSnow(entity);
        if (!world.isClientSide && entity.isOnFire()
                && (world.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING) || entity instanceof PlayerEntity)
                && (!(entity instanceof PlayerEntity) || world.mayInteract((PlayerEntity) entity, pos))) {
            world.destroyBlock(pos, false);
        }
        entity.clearFire();
    }

    @Override
    public void fallOn(World world, BlockPos pos, Entity entity, float distance) {
        if (distance >= 4.0F && entity instanceof LivingEntity) {
            entity.playSound(distance < 7.0F ? net.minecraft.util.SoundEvents.GENERIC_SMALL_FALL : net.minecraft.util.SoundEvents.GENERIC_BIG_FALL, 1.0F, 1.0F);
        }
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, IBlockReader world, BlockPos pos, ISelectionContext ctx) {
        Entity entity = ctx instanceof EntitySelectionContext ? ((EntitySelectionContext) ctx).getEntity() : null;
        if (entity != null) {
            if (entity.fallDistance > 2.5F) {
                return FALLING_COLLISION_SHAPE;
            }
            boolean falling = entity instanceof FallingBlockEntity;
            if (falling || canEntityWalkOnPowderSnow(entity) && ctx.isAbove(VoxelShapes.block(), pos, false) && !ctx.isDescending()) {
                return VoxelShapes.block();
            }
        }
        return VoxelShapes.empty();
    }

    @Override
    public VoxelShape getVisualShape(BlockState state, IBlockReader world, BlockPos pos, ISelectionContext ctx) {
        return VoxelShapes.empty();
    }

    /** Vanilla {@code powder_snow_walkable_mobs} tag (rabbit, endermite, silverfish, fox) or leather boots. */
    public static boolean canEntityWalkOnPowderSnow(Entity entity) {
        EntityType<?> type = entity.getType();
        if (type == EntityType.RABBIT || type == EntityType.ENDERMITE || type == EntityType.SILVERFISH || type == EntityType.FOX) {
            return true;
        }
        return entity instanceof LivingEntity && ((LivingEntity) entity).getItemBySlot(EquipmentSlotType.FEET).getItem() == Items.LEATHER_BOOTS;
    }

    @Override
    public boolean isPathfindable(BlockState state, IBlockReader world, BlockPos pos, PathType type) {
        return true;
    }

    /** Mobs do not walk into powder snow. */
    @Nullable
    @Override
    public PathNodeType getAiPathNodeType(BlockState state, IBlockReader world, BlockPos pos, @Nullable MobEntity entity) {
        return PathNodeType.DAMAGE_OTHER;
    }
}
