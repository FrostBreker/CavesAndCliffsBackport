package fr.frostbreker.cavesandcliffs.item;

import fr.frostbreker.cavesandcliffs.CavesAndCliffsMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

/** A right click with a bundle in an inventory. 1.12 does not let an item change such a click. */
public class BundleClick implements IMessage {
    private static final SimpleNetworkWrapper NETWORK = NetworkRegistry.INSTANCE.newSimpleChannel(CavesAndCliffsMod.MOD_ID + "_bundle");
    private int window;
    private int slot;

    public BundleClick() {
    }

    public BundleClick(int window, int slot) {
        this.window = window;
        this.slot = slot;
    }

    public static void registerMessages() {
        NETWORK.registerMessage(Handler.class, BundleClick.class, 0, Side.SERVER);
    }

    public void sendToServer() {
        NETWORK.sendToServer(this);
    }

    /** True when the click is one for a bundle. */
    public static boolean applies(Slot slot, ItemStack carried) {
        return carried.getItem() instanceof BundleItem || slot.getStack().getItem() instanceof BundleItem;
    }

    public static void click(Slot slot, EntityPlayer player) {
        ItemStack carried = player.inventory.getItemStack();
        ItemStack inside = slot.getStack();
        if (carried.getItem() instanceof BundleItem) {
            BundleItem.stackedOnOther(carried, slot, player);
        } else if (inside.getItem() instanceof BundleItem) {
            BundleItem.otherStackedOnMe(inside, carried, slot, player);
        }
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.window = buf.readInt();
        this.slot = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.window).writeInt(this.slot);
    }

    public static final class Handler implements IMessageHandler<BundleClick, IMessage> {
        @Override
        public IMessage onMessage(BundleClick message, MessageContext context) {
            EntityPlayerMP player = context.getServerHandler().player;
            player.getServerWorld().addScheduledTask(() -> {
                player.markPlayerActive();
                if (player.openContainer.windowId != message.window || player.isSpectator() || !player.openContainer.canInteractWith(player)
                        || message.slot < 0 || message.slot >= player.openContainer.inventorySlots.size()) {
                    return;
                }
                click(player.openContainer.getSlot(message.slot), player);
                player.openContainer.detectAndSendChanges();
                player.updateHeldItem();
            });
            return null;
        }
    }
}
