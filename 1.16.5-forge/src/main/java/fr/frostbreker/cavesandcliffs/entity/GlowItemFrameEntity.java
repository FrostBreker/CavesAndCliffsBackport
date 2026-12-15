package fr.frostbreker.cavesandcliffs.entity;

import fr.frostbreker.cavesandcliffs.init.ModEntities;
import fr.frostbreker.cavesandcliffs.init.ModItems;
import fr.frostbreker.cavesandcliffs.init.ModSounds;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.item.ItemFrameEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.IPacket;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.Direction;
import net.minecraft.util.IItemProvider;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.IEntityAdditionalSpawnData;
import net.minecraftforge.fml.network.NetworkHooks;

/** Vanilla 1.17 glow item frame: an item frame whose content renders at full brightness. */
public class GlowItemFrameEntity extends ItemFrameEntity implements IEntityAdditionalSpawnData {
    public GlowItemFrameEntity(EntityType<? extends GlowItemFrameEntity> type, World world) {
        super(type, world);
    }

    public GlowItemFrameEntity(World world, BlockPos pos, Direction dir) {
        super(ModEntities.GLOW_ITEM_FRAME.get(), world);
        this.pos = pos;
        this.setDirection(dir);
    }

    /** Vanilla uses the glow item frame sound events in place of the item frame ones. */
    @Override
    public void playSound(SoundEvent sound, float volume, float pitch) {
        super.playSound(remap(sound), volume, pitch);
    }

    private static SoundEvent remap(SoundEvent sound) {
        if (sound == SoundEvents.ITEM_FRAME_ADD_ITEM) return ModSounds.GLOW_ITEM_FRAME_ADD_ITEM.get();
        if (sound == SoundEvents.ITEM_FRAME_BREAK) return ModSounds.GLOW_ITEM_FRAME_BREAK.get();
        if (sound == SoundEvents.ITEM_FRAME_PLACE) return ModSounds.GLOW_ITEM_FRAME_PLACE.get();
        if (sound == SoundEvents.ITEM_FRAME_REMOVE_ITEM) return ModSounds.GLOW_ITEM_FRAME_REMOVE_ITEM.get();
        if (sound == SoundEvents.ITEM_FRAME_ROTATE_ITEM) return ModSounds.GLOW_ITEM_FRAME_ROTATE_ITEM.get();
        return sound;
    }

    @Override
    public ItemEntity spawnAtLocation(IItemProvider item, int offsetY) {
        return super.spawnAtLocation(item == Items.ITEM_FRAME ? ModItems.GLOW_ITEM_FRAME.get() : item, offsetY);
    }

    @Override
    public ItemStack getPickedResult(RayTraceResult target) {
        ItemStack held = this.getItem();
        return held.isEmpty() ? new ItemStack(ModItems.GLOW_ITEM_FRAME.get()) : held.copy();
    }

    @Override
    public IPacket<?> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    @Override
    public void writeSpawnData(PacketBuffer buffer) {
        buffer.writeBlockPos(this.pos);
        buffer.writeByte(this.direction.get3DDataValue());
    }

    @Override
    public void readSpawnData(PacketBuffer buffer) {
        this.pos = buffer.readBlockPos();
        this.setDirection(Direction.from3DDataValue(buffer.readByte()));
    }
}
