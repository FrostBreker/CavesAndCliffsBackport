package fr.frostbreker.cavesandcliffs.entity;

import fr.frostbreker.cavesandcliffs.init.ModItems;
import fr.frostbreker.cavesandcliffs.init.ModSounds;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.IEntityAdditionalSpawnData;

/** An item frame that shows its item at full light. */
public class EntityGlowItemFrame extends EntityItemFrame implements IEntityAdditionalSpawnData {
    public EntityGlowItemFrame(World world) {
        super(world);
        // Without a direction, a frame made by a command or by another mod would crash the game when it drops.
        this.facingDirection = EnumFacing.SOUTH;
    }

    public EntityGlowItemFrame(World world, BlockPos pos, EnumFacing facing) {
        super(world, pos, facing);
    }

    @Override
    public void playSound(SoundEvent sound, float volume, float pitch) {
        super.playSound(remap(sound), volume, pitch);
    }

    /** Vanilla uses its own sounds for this frame. */
    private static SoundEvent remap(SoundEvent sound) {
        if (sound == SoundEvents.ENTITY_ITEMFRAME_ADD_ITEM) return ModSounds.GLOW_ITEM_FRAME_ADD_ITEM;
        if (sound == SoundEvents.ENTITY_ITEMFRAME_BREAK) return ModSounds.GLOW_ITEM_FRAME_BREAK;
        if (sound == SoundEvents.ENTITY_ITEMFRAME_PLACE) return ModSounds.GLOW_ITEM_FRAME_PLACE;
        if (sound == SoundEvents.ENTITY_ITEMFRAME_REMOVE_ITEM) return ModSounds.GLOW_ITEM_FRAME_REMOVE_ITEM;
        if (sound == SoundEvents.ENTITY_ITEMFRAME_ROTATE_ITEM) return ModSounds.GLOW_ITEM_FRAME_ROTATE_ITEM;
        return sound;
    }

    @Override
    public EntityItem entityDropItem(ItemStack stack, float offsetY) {
        return super.entityDropItem(stack.getItem() == Items.ITEM_FRAME ? new ItemStack(ModItems.GLOW_ITEM_FRAME) : stack, offsetY);
    }

    @Override
    public ItemStack getPickedResult(RayTraceResult target) {
        ItemStack held = this.getDisplayedItem();
        return held.isEmpty() ? new ItemStack(ModItems.GLOW_ITEM_FRAME) : held.copy();
    }

    @Override
    public void writeSpawnData(ByteBuf buffer) {
        buffer.writeLong(this.hangingPosition.toLong());
        buffer.writeByte(this.facingDirection.getIndex());
    }

    @Override
    public void readSpawnData(ByteBuf buffer) {
        this.hangingPosition = BlockPos.fromLong(buffer.readLong());
        this.updateFacingWithBoundingBox(EnumFacing.byIndex(buffer.readByte()));
    }
}
