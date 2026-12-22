package fr.frostbreker.cavesandcliffs.item;

import fr.frostbreker.cavesandcliffs.init.ModSounds;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.List;

public class GoatHornItem extends Item {
    public static final String TAG_INSTRUMENT = "instrument";
    private static final String[] INSTRUMENTS = new String[]{
            "ponder_goat_horn", "sing_goat_horn", "seek_goat_horn", "feel_goat_horn",
            "admire_goat_horn", "call_goat_horn", "yearn_goat_horn", "dream_goat_horn"
    };

    public GoatHornItem(Properties props) {
        super(props);
    }

    public static int getInstrumentIndex(ItemStack stack) {
        CompoundNBT tag = stack.getTag();
        if (tag != null && tag.contains(TAG_INSTRUMENT, 8)) {
            String raw = tag.getString(TAG_INSTRUMENT);
            String path = raw.contains(":") ? raw.substring(raw.indexOf(':') + 1) : raw;
            for (int i = 0; i < INSTRUMENTS.length; i++) {
                if (INSTRUMENTS[i].equals(path)) {
                    return i;
                }
            }
        }
        return 0;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
        int idx = getInstrumentIndex(stack);
        tooltip.add(new TranslationTextComponent("instrument.wildupdate." + INSTRUMENTS[idx]).withStyle(TextFormatting.GRAY));
    }

    @Override
    public void fillItemCategory(ItemGroup group, NonNullList<ItemStack> items) {
        if (this.allowdedIn(group)) {
            for (String inst : INSTRUMENTS) {
                ItemStack stack = new ItemStack(this);
                stack.getOrCreateTag().putString(TAG_INSTRUMENT, "wildupdate:" + inst);
                items.add(stack);
            }
        }
    }

    @Override
    public ActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getItemInHand(hand);
        int idx = getInstrumentIndex(stack);
        SoundEvent sound = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("wildupdate", "item.goat_horn.sound." + idx));
        if (sound == null) {
            sound = ModSounds.GOAT_HORN_CALL.get();
        }
        world.playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundCategory.RECORDS, 16.0F, 1.0F);
        player.getCooldowns().addCooldown(this, 140);
        return ActionResult.sidedSuccess(stack, world.isClientSide);
    }
}
