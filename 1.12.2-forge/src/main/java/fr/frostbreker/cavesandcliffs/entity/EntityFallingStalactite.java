package fr.frostbreker.cavesandcliffs.entity;

import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import fr.frostbreker.cavesandcliffs.init.ModSounds;
import io.netty.buffer.ByteBuf;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFalling;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.IEntityAdditionalSpawnData;

/** A piece of a stalactite that lost its support. It hurts what is under it, and it always breaks on the ground. */
public class EntityFallingStalactite extends EntityFallingBlock implements IEntityAdditionalSpawnData {
    public static final DamageSource DAMAGE = new DamageSource("fallingStalactite");
    private static final int MAX_DAMAGE = 40;
    /** The damage for each block of the fall. Only the tip hurts. */
    private float damagePerBlock;

    public EntityFallingStalactite(World world) {
        super(world);
        this.setState(ModBlocks.POINTED_DRIPSTONE.getDefaultState());
    }

    public EntityFallingStalactite(World world, BlockPos pos, IBlockState state, float damagePerBlock) {
        super(world, pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, state);
        this.damagePerBlock = damagePerBlock;
        this.fallTime = 1;
    }

    private void setState(IBlockState state) {
        NBTTagCompound nbt = new NBTTagCompound();
        nbt.setString("Block", Block.REGISTRY.getNameForObject(state.getBlock()).toString());
        nbt.setByte("Data", (byte) state.getBlock().getMetaFromState(state));
        super.readEntityFromNBT(nbt);
    }

    @Override
    public void onUpdate() {
        this.prevPosX = this.posX;
        this.prevPosY = this.posY;
        this.prevPosZ = this.posZ;
        this.fallTime++;
        this.motionY -= 0.04D;
        this.move(MoverType.SELF, this.motionX, this.motionY, this.motionZ);
        this.motionX *= 0.98D;
        this.motionY *= 0.98D;
        this.motionZ *= 0.98D;
        if (this.world.isRemote) {
            return;
        }
        BlockPos pos = new BlockPos(this);
        if (this.onGround && !BlockFalling.canFallThrough(this.world.getBlockState(new BlockPos(this.posX, this.posY - 0.01D, this.posZ)))) {
            this.world.playSound(null, pos, ModSounds.POINTED_DRIPSTONE_LAND, SoundCategory.BLOCKS, 1.0F, this.rand.nextFloat() * 0.1F + 0.9F);
            this.drop();
        } else if (this.fallTime > 100 && (pos.getY() < 1 || pos.getY() > 256) || this.fallTime > 600) {
            this.drop();
        }
    }

    private void drop() {
        if (this.shouldDropItem && this.world.getGameRules().getBoolean("doEntityDrops")) {
            this.entityDropItem(new ItemStack(ModBlocks.POINTED_DRIPSTONE), 0.0F);
        }
        this.setDead();
    }

    @Override
    public void fall(float distance, float multiplier) {
        int blocks = MathHelper.ceil(distance - 1.0F);
        if (this.damagePerBlock > 0.0F && blocks > 0) {
            float damage = Math.min(MathHelper.floor(blocks * this.damagePerBlock), MAX_DAMAGE);
            for (Entity entity : this.world.getEntitiesWithinAABBExcludingEntity(this, this.getEntityBoundingBox())) {
                entity.attackEntityFrom(DAMAGE, damage);
            }
        }
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound nbt) {
        super.writeEntityToNBT(nbt);
        nbt.setFloat("DamagePerBlock", this.damagePerBlock);
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound nbt) {
        super.readEntityFromNBT(nbt);
        this.damagePerBlock = nbt.getFloat("DamagePerBlock");
    }

    @Override
    public void writeSpawnData(ByteBuf buf) {
        IBlockState state = this.getBlock();
        buf.writeByte(state == null ? 0 : state.getBlock().getMetaFromState(state));
    }

    @Override
    @SuppressWarnings("deprecation")
    public void readSpawnData(ByteBuf buf) {
        this.setState(ModBlocks.POINTED_DRIPSTONE.getStateFromMeta(buf.readUnsignedByte()));
    }
}
