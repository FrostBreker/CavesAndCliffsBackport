package fr.frostbreker.cavesandcliffs.item;

import fr.frostbreker.cavesandcliffs.entity.EntityAxolotl;
import fr.frostbreker.cavesandcliffs.entity.EntityGlowItemFrame;
import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import fr.frostbreker.cavesandcliffs.init.ModSounds;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBucket;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemRecord;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.translation.I18n;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

public final class CaveItems {
    private CaveItems() {
    }

    /** Berries plant a cave vine under a block. Anywhere else they are eaten. */
    public static class GlowBerries extends ItemFood {
        public GlowBerries() {
            super(2, 0.1F, false);
        }

        @Override
        public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
            BlockPos target = world.getBlockState(pos).getBlock().isReplaceable(world, pos) ? pos : pos.offset(facing);
            ItemStack stack = player.getHeldItem(hand);
            if (!player.canPlayerEdit(target, facing, stack) || !world.mayPlace(ModBlocks.CAVE_VINES, target, false, facing, null)) {
                return EnumActionResult.PASS;
            }
            IBlockState vine = ModBlocks.CAVE_VINES.getStateForPlacement(world, target, facing, hitX, hitY, hitZ, 0, player, hand);
            if (world.setBlockState(target, vine, 11)) {
                world.playSound(player, target, ModSounds.CAVE_VINES_PLACE, SoundCategory.BLOCKS, 1.0F, 0.8F);
                if (player instanceof EntityPlayerMP) {
                    CriteriaTriggers.PLACED_BLOCK.trigger((EntityPlayerMP) player, target, stack);
                }
                stack.shrink(1);
            }
            return EnumActionResult.SUCCESS;
        }
    }

    public static class Spyglass extends Item {
        public Spyglass() {
            this.setMaxStackSize(1);
        }

        @Override
        public int getMaxItemUseDuration(ItemStack stack) {
            return 1200;
        }

        @Override
        public EnumAction getItemUseAction(ItemStack stack) {
            return EnumAction.BOW;
        }

        @Override
        public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
            world.playSound(null, player.posX, player.posY, player.posZ, ModSounds.SPYGLASS_USE, SoundCategory.PLAYERS, 1.0F, 1.0F);
            player.setActiveHand(hand);
            return new ActionResult<>(EnumActionResult.SUCCESS, player.getHeldItem(hand));
        }

        @Override
        public void onPlayerStoppedUsing(ItemStack stack, World world, EntityLivingBase entity, int timeLeft) {
            world.playSound(null, entity.posX, entity.posY, entity.posZ, ModSounds.SPYGLASS_STOP, SoundCategory.PLAYERS, 1.0F, 1.0F);
        }

        @Override
        public ItemStack onItemUseFinish(ItemStack stack, World world, EntityLivingBase entity) {
            this.onPlayerStoppedUsing(stack, world, entity, 0);
            return stack;
        }
    }

    public static class GoatHorn extends Item {
        private static final String TAG_INSTRUMENT = "instrument";
        private static final String[] INSTRUMENTS = {"ponder_goat_horn", "sing_goat_horn", "seek_goat_horn", "feel_goat_horn",
                "admire_goat_horn", "call_goat_horn", "yearn_goat_horn", "dream_goat_horn"};
        private static final int USE_TICKS = 140;

        public GoatHorn() {
            this.setMaxStackSize(1);
        }

        private static int instrument(ItemStack stack) {
            NBTTagCompound tag = stack.getTagCompound();
            String name = tag == null ? "" : tag.getString(TAG_INSTRUMENT);
            for (int i = 0; i < INSTRUMENTS.length; i++) {
                if (name.endsWith(INSTRUMENTS[i])) {
                    return i;
                }
            }
            return 0;
        }

        @Override
        public EnumAction getItemUseAction(ItemStack stack) {
            return EnumAction.BOW;
        }

        @Override
        public int getMaxItemUseDuration(ItemStack stack) {
            return USE_TICKS;
        }

        @Override
        public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
            ItemStack stack = player.getHeldItem(hand);
            // The eight calls come from the Wild Update mod when it is there.
            SoundEvent sound = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("wildupdate", "item.goat_horn.sound." + instrument(stack)));
            world.playSound(null, player.posX, player.posY, player.posZ, sound == null ? ModSounds.GOAT_HORN_CALL : sound, SoundCategory.RECORDS, 16.0F, 1.0F);
            player.setActiveHand(hand);
            player.getCooldownTracker().setCooldown(this, USE_TICKS);
            return new ActionResult<>(EnumActionResult.SUCCESS, stack);
        }

        @Override
        public void getSubItems(CreativeTabs tab, NonNullList<ItemStack> items) {
            if (this.isInCreativeTab(tab)) {
                for (String instrument : INSTRUMENTS) {
                    ItemStack stack = new ItemStack(this);
                    NBTTagCompound tag = new NBTTagCompound();
                    tag.setString(TAG_INSTRUMENT, "minecraft:" + instrument);
                    stack.setTagCompound(tag);
                    items.add(stack);
                }
            }
        }

        @SideOnly(Side.CLIENT)
        @Override
        public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
            tooltip.add(TextFormatting.GRAY + I18n.translateToLocal("instrument.minecraft." + INSTRUMENTS[instrument(stack)]));
        }
    }

    /** Places powder snow like a block and leaves an empty bucket. */
    public static class PowderSnowBucket extends Item {
        public PowderSnowBucket() {
            this.setMaxStackSize(1);
            this.setContainerItem(Items.BUCKET);
        }

        @Override
        public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
            BlockPos target = world.getBlockState(pos).getBlock().isReplaceable(world, pos) ? pos : pos.offset(facing);
            ItemStack stack = player.getHeldItem(hand);
            if (!player.canPlayerEdit(target, facing, stack) || !world.mayPlace(ModBlocks.POWDER_SNOW, target, false, facing, null)
                    || !world.setBlockState(target, ModBlocks.POWDER_SNOW.getDefaultState(), 11)) {
                return EnumActionResult.FAIL;
            }
            world.playSound(player, target, ModSounds.ITEM_BUCKET_EMPTY_POWDER_SNOW, SoundCategory.BLOCKS, 1.0F, 1.0F);
            if (player instanceof EntityPlayerMP) {
                CriteriaTriggers.PLACED_BLOCK.trigger((EntityPlayerMP) player, target, stack);
            }
            if (!player.capabilities.isCreativeMode) {
                player.setHeldItem(hand, new ItemStack(Items.BUCKET));
            }
            return EnumActionResult.SUCCESS;
        }
    }

    /** A water bucket with an axolotl in it. */
    public static class AxolotlBucket extends ItemBucket {
        /** Where the server has just poured the water. */
        private BlockPos poured;

        public AxolotlBucket() {
            super(Blocks.FLOWING_WATER);
            this.setMaxStackSize(1);
            this.setContainerItem(Items.BUCKET);
        }

        @Override
        public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
            ItemStack bucket = player.getHeldItem(hand).copy();
            if (world.isRemote) {
                return super.onItemRightClick(world, player, hand);
            }
            this.poured = null;
            ActionResult<ItemStack> result = super.onItemRightClick(world, player, hand);
            if (this.poured != null) {
                release(world, bucket, this.poured);
            }
            return result;
        }

        @Override
        public boolean tryPlaceContainedLiquid(@Nullable EntityPlayer player, World world, BlockPos pos) {
            IBlockState state = world.getBlockState(pos);
            Material material = state.getMaterial();
            boolean washable = !material.isSolid() || state.getBlock().isReplaceable(world, pos);
            if (!world.isAirBlock(pos) && !washable) {
                return false;
            }
            if (world.provider.doesWaterVaporize()) {
                world.playSound(player, pos, SoundEvents.BLOCK_FIRE_EXTINGUISH, SoundCategory.BLOCKS, 0.5F, 2.6F + (world.rand.nextFloat() - world.rand.nextFloat()) * 0.8F);
                for (int i = 0; i < 8; i++) {
                    world.spawnParticle(EnumParticleTypes.SMOKE_LARGE, pos.getX() + Math.random(), pos.getY() + Math.random(), pos.getZ() + Math.random(), 0.0D, 0.0D, 0.0D);
                }
            } else {
                if (!world.isRemote && washable && !material.isLiquid()) {
                    world.destroyBlock(pos, true);
                }
                world.playSound(player, pos, ModSounds.ITEM_BUCKET_EMPTY_AXOLOTL, SoundCategory.NEUTRAL, 1.0F, 1.0F);
                world.setBlockState(pos, Blocks.FLOWING_WATER.getDefaultState(), 11);
            }
            if (!world.isRemote) {
                this.poured = pos;
            }
            return true;
        }

        public static void release(World world, ItemStack bucket, BlockPos pos) {
            EntityAxolotl axolotl = new EntityAxolotl(world);
            axolotl.setLocationAndAngles(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, world.rand.nextFloat() * 360.0F, 0.0F);
            axolotl.rotationYawHead = axolotl.rotationYaw;
            axolotl.renderYawOffset = axolotl.rotationYaw;
            if (bucket.hasTagCompound() && bucket.getTagCompound().hasKey("Variant")) {
                axolotl.loadFromBucket(bucket.getTagCompound());
            } else {
                axolotl.setVariant(world.rand.nextInt(EntityAxolotl.COMMON_VARIANTS));
            }
            if (bucket.hasDisplayName()) {
                axolotl.setCustomNameTag(bucket.getDisplayName());
            }
            axolotl.setFromBucket(true);
            world.spawnEntity(axolotl);
            axolotl.playLivingSound();
        }
    }

    public static class GlowItemFrame extends Item {
        @Override
        public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
            ItemStack stack = player.getHeldItem(hand);
            BlockPos target = pos.offset(facing);
            if (facing.getAxis() == EnumFacing.Axis.Y || !player.canPlayerEdit(target, facing, stack)) {
                return EnumActionResult.FAIL;
            }
            EntityGlowItemFrame frame = new EntityGlowItemFrame(world, target, facing);
            if (frame.onValidSurface()) {
                if (!world.isRemote) {
                    frame.playPlaceSound();
                    world.spawnEntity(frame);
                }
                stack.shrink(1);
            }
            return EnumActionResult.SUCCESS;
        }
    }

    public static class Record extends ItemRecord {
        public Record(String name, SoundEvent sound) {
            super(name, sound);
        }
    }
}
