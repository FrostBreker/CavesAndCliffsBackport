package fr.frostbreker.cavesandcliffs.block;

import fr.frostbreker.cavesandcliffs.event.Freezing;
import fr.frostbreker.cavesandcliffs.init.ModItems;
import fr.frostbreker.cavesandcliffs.init.ModSoundTypes;
import fr.frostbreker.cavesandcliffs.init.ModSounds;
import fr.frostbreker.cavesandcliffs.util.CaveParticle;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.entity.monster.EntityEndermite;
import net.minecraft.entity.monster.EntitySilverfish;
import net.minecraft.entity.passive.EntityRabbit;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.pathfinding.PathNodeType;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Random;

/** Entities sink in powder snow and freeze. Leather boots let them walk on it and climb out of it. */
public class PowderSnow extends ShapedBlock {
    private static final AxisAlignedBB FALLING_AABB = new AxisAlignedBB(0.0D, 0.0D, 0.0D, 1.0D, 0.9D, 1.0D);
    private static final Field JUMPING = ObfuscationReflectionHelper.findField(EntityLivingBase.class, "field_70703_bu");

    public PowderSnow() {
        super(Material.CRAFTED_SNOW, 0.25F, ModSoundTypes.POWDER_SNOW);
    }

    /** The mobs of the vanilla tag that exist in 1.12, and leather boots. */
    public static boolean canWalkOn(Entity entity) {
        return entity instanceof EntityRabbit || entity instanceof EntityEndermite || entity instanceof EntitySilverfish
                || entity instanceof EntityLivingBase && ((EntityLivingBase) entity).getItemStackFromSlot(EntityEquipmentSlot.FEET).getItem() == Items.LEATHER_BOOTS;
    }

    @Override
    public void addCollisionBoxToList(IBlockState state, World world, BlockPos pos, AxisAlignedBB entityBox, List<AxisAlignedBB> boxes, @Nullable Entity entity, boolean actual) {
        if (entity == null) {
            return;
        }
        if (entity.fallDistance > 2.5F) {
            addCollisionBoxToList(pos, entityBox, boxes, FALLING_AABB);
        } else if (entity instanceof EntityFallingBlock || canWalkOn(entity) && !entity.isSneaking() && entity.posY > pos.getY() + 1.0D - 1.0E-5D) {
            addCollisionBoxToList(pos, entityBox, boxes, FULL_BLOCK_AABB);
        }
    }

    @Nullable
    @Override
    public AxisAlignedBB getCollisionBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) {
        return NULL_AABB;
    }

    @Override
    public boolean isPassable(IBlockAccess world, BlockPos pos) {
        return true;
    }

    /** Mobs do not walk into powder snow. */
    @Override
    public PathNodeType getAiPathNodeType(IBlockState state, IBlockAccess world, BlockPos pos) {
        return PathNodeType.DAMAGE_OTHER;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public BlockRenderLayer getRenderLayer() {
        return BlockRenderLayer.SOLID;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public boolean shouldSideBeRendered(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing side) {
        return world.getBlockState(pos.offset(side)).getBlock() != this && super.shouldSideBeRendered(state, world, pos, side);
    }

    @Override
    public void onEntityCollision(World world, BlockPos pos, IBlockState state, Entity entity) {
        boolean stuck = !(entity instanceof EntityLivingBase)
                || world.getBlockState(new BlockPos(entity.posX, entity.posY - 1.0E-5D, entity.posZ)).getBlock() == this
                || world.getBlockState(new BlockPos(entity)).getBlock() == this;
        if (stuck) {
            slowDown(entity);
            if (world.isRemote && (entity.prevPosX != entity.posX || entity.prevPosZ != entity.posZ) && world.rand.nextBoolean()) {
                CaveParticle.SNOWFLAKE.spawn(world, entity.posX, pos.getY() + 1, entity.posZ,
                        (world.rand.nextFloat() * 2.0F - 1.0F) * 0.083333336F, 0.05D, (world.rand.nextFloat() * 2.0F - 1.0F) * 0.083333336F);
            }
        }
        Freezing.setInPowderSnow(entity);
        if (!world.isRemote && entity.isBurning()) {
            if (entity instanceof EntityPlayer ? world.isBlockModifiable((EntityPlayer) entity, pos) : world.getGameRules().getBoolean("mobGriefing")) {
                world.destroyBlock(pos, false);
            }
            entity.extinguish();
        }
    }

    /**
     * Vanilla multiplies each move by (0.9, 1.5, 0.9) and stops the entity after it. This runs at the end of a move:
     * the values take the gravity of 0.08 and the drag of 0.98 into account, which the game applies next.
     */
    private static void slowDown(Entity entity) {
        entity.fallDistance = 0.0F;
        entity.motionX = 0.0D;
        entity.motionZ = 0.0D;
        boolean climbs = entity instanceof EntityLivingBase && canWalkOn(entity) && (entity.collidedHorizontally || isJumping((EntityLivingBase) entity));
        entity.motionY = climbs ? 0.26D : entity.hasNoGravity() || entity instanceof EntityPlayer && ((EntityPlayer) entity).capabilities.isFlying ? 0.0D : -0.04D;
    }

    private static boolean isJumping(EntityLivingBase entity) {
        try {
            return JUMPING.getBoolean(entity);
        } catch (IllegalAccessException e) {
            return false;
        }
    }

    /** The snow takes the damage of the fall. */
    @Override
    public void onFallenUpon(World world, BlockPos pos, Entity entity, float distance) {
        if (distance >= 4.0F && entity instanceof EntityLivingBase) {
            entity.playSound(distance < 7.0F ? SoundEvents.ENTITY_GENERIC_SMALL_FALL : SoundEvents.ENTITY_GENERIC_BIG_FALL, 1.0F, 1.0F);
        }
    }

    @Override
    public int quantityDropped(Random random) {
        return 0;
    }

    @Override
    protected boolean canSilkHarvest() {
        return false;
    }

    @Override
    public ItemStack getItem(World world, BlockPos pos, IBlockState state) {
        return new ItemStack(ModItems.POWDER_SNOW_BUCKET);
    }

    /** Takes the snow into a bucket. */
    public static ItemStack scoop(World world, BlockPos pos, @Nullable EntityPlayer player) {
        world.playEvent(player, 2001, pos, net.minecraft.block.Block.getStateId(world.getBlockState(pos)));
        world.setBlockState(pos, net.minecraft.init.Blocks.AIR.getDefaultState(), 11);
        world.playSound(player, pos, ModSounds.ITEM_BUCKET_FILL_POWDER_SNOW, net.minecraft.util.SoundCategory.BLOCKS, 1.0F, 1.0F);
        return new ItemStack(ModItems.POWDER_SNOW_BUCKET);
    }
}
