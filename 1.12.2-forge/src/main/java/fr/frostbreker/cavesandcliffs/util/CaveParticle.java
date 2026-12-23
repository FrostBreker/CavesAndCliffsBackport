package fr.frostbreker.cavesandcliffs.util;

import fr.frostbreker.cavesandcliffs.CavesAndCliffsMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

import java.util.Random;

/** The particles of 1.17. The server can spawn them too: it sends them to the players around. */
public enum CaveParticle {
    WAX_ON, WAX_OFF, SCRAPE, ELECTRIC_SPARK, SNOWFLAKE, GLOW, GLOW_SQUID_INK, DRIPPING_DRIPSTONE_WATER, DRIPPING_DRIPSTONE_LAVA,
    FALLING_SPORE_BLOSSOM, SPORE_BLOSSOM_AIR, SMALL_FLAME;

    private static final SimpleNetworkWrapper NETWORK = NetworkRegistry.INSTANCE.newSimpleChannel(CavesAndCliffsMod.MOD_ID);
    private static final int ON_FACES = 3;

    public static void registerMessages() {
        NETWORK.registerMessage(Handler.class, Message.class, 0, Side.CLIENT);
    }

    /** One particle, on a client. Nothing happens on the server. */
    public void spawn(World world, double x, double y, double z, double dx, double dy, double dz) {
        if (world.isRemote) {
            CavesAndCliffsMod.proxy.spawnParticle(this, world, x, y, z, dx, dy, dz);
        }
    }

    /** One particle for all the players in 32 blocks, from the server. */
    public void send(World world, double x, double y, double z, double dx, double dy, double dz) {
        send(world, new Message(this, Message.SINGLE, x, y, z, 1, 1, dx, dy, dz));
    }

    /** Particles in a box of the given half size, with a random speed of the given size (like the /particle command). */
    public void cloud(World world, double x, double y, double z, int count, double spreadXZ, double spreadY, double speed) {
        if (world.isRemote) {
            Random rand = world.rand;
            for (int i = 0; i < count; i++) {
                this.spawn(world, x + rand.nextGaussian() * spreadXZ, y + rand.nextGaussian() * spreadY, z + rand.nextGaussian() * spreadXZ,
                        rand.nextGaussian() * speed, rand.nextGaussian() * speed, rand.nextGaussian() * speed);
            }
        } else {
            send(world, new Message(this, Message.CLOUD, x, y, z, count, count, spreadXZ, spreadY, speed));
        }
    }

    /** Between min and max particles on each face of a block. */
    public static void onFaces(World world, BlockPos pos, CaveParticle particle, int min, int max) {
        if (!world.isRemote) {
            send(world, new Message(particle, ON_FACES, pos.getX(), pos.getY(), pos.getZ(), min, max, 0.0D, 0.0D, 0.0D));
            return;
        }
        Random rand = world.rand;
        for (EnumFacing face : EnumFacing.values()) {
            int count = MathHelper.getInt(rand, min, max);
            int fx = face.getXOffset();
            int fy = face.getYOffset();
            int fz = face.getZOffset();
            for (int i = 0; i < count; i++) {
                particle.spawn(world,
                        pos.getX() + 0.5D + (fx == 0 ? spread(rand, 0.5D) : fx * 0.55D),
                        pos.getY() + 0.5D + (fy == 0 ? spread(rand, 0.5D) : fy * 0.55D),
                        pos.getZ() + 0.5D + (fz == 0 ? spread(rand, 0.5D) : fz * 0.55D),
                        fx == 0 ? spread(rand, 1.0D) : 0.0D, fy == 0 ? spread(rand, 1.0D) : 0.0D, fz == 0 ? spread(rand, 1.0D) : 0.0D);
            }
        }
    }

    /** Between min and max particles along the middle of a block. */
    public static void alongAxis(World world, BlockPos pos, EnumFacing.Axis axis, double width, CaveParticle particle, int min, int max) {
        if (!world.isRemote) {
            send(world, new Message(particle, axis.ordinal(), pos.getX(), pos.getY(), pos.getZ(), min, max, width, 0.0D, 0.0D));
            return;
        }
        Random rand = world.rand;
        int count = MathHelper.getInt(rand, min, max);
        for (int i = 0; i < count; i++) {
            particle.spawn(world,
                    pos.getX() + 0.5D + spread(rand, axis == EnumFacing.Axis.X ? 0.5D : width),
                    pos.getY() + 0.5D + spread(rand, axis == EnumFacing.Axis.Y ? 0.5D : width),
                    pos.getZ() + 0.5D + spread(rand, axis == EnumFacing.Axis.Z ? 0.5D : width),
                    axis == EnumFacing.Axis.X ? spread(rand, 1.0D) : 0.0D, axis == EnumFacing.Axis.Y ? spread(rand, 1.0D) : 0.0D, axis == EnumFacing.Axis.Z ? spread(rand, 1.0D) : 0.0D);
        }
    }

    private static double spread(Random rand, double range) {
        return (rand.nextDouble() * 2.0D - 1.0D) * range;
    }

    private static void send(World world, Message message) {
        NETWORK.sendToAllAround(message, new NetworkRegistry.TargetPoint(world.provider.getDimension(), message.x, message.y, message.z, 32.0D));
    }

    public static final class Message implements IMessage {
        static final int CLOUD = 4;
        static final int SINGLE = 5;
        private int particle;
        private int shape;
        private double x;
        private double y;
        private double z;
        private int min;
        private int max;
        private float a;
        private float b;
        private float c;

        public Message() {
        }

        Message(CaveParticle particle, int shape, double x, double y, double z, int min, int max, double a, double b, double c) {
            this.particle = particle.ordinal();
            this.shape = shape;
            this.x = x;
            this.y = y;
            this.z = z;
            this.min = min;
            this.max = max;
            this.a = (float) a;
            this.b = (float) b;
            this.c = (float) c;
        }

        @Override
        public void fromBytes(ByteBuf buf) {
            this.particle = buf.readUnsignedByte();
            this.shape = buf.readUnsignedByte();
            this.x = buf.readDouble();
            this.y = buf.readDouble();
            this.z = buf.readDouble();
            this.min = buf.readUnsignedByte();
            this.max = buf.readUnsignedByte();
            this.a = buf.readFloat();
            this.b = buf.readFloat();
            this.c = buf.readFloat();
        }

        @Override
        public void toBytes(ByteBuf buf) {
            buf.writeByte(this.particle).writeByte(this.shape).writeDouble(this.x).writeDouble(this.y).writeDouble(this.z);
            buf.writeByte(this.min).writeByte(this.max).writeFloat(this.a).writeFloat(this.b).writeFloat(this.c);
        }

        private void show(World world) {
            CaveParticle type = values()[MathHelper.clamp(this.particle, 0, values().length - 1)];
            BlockPos pos = new BlockPos(this.x, this.y, this.z);
            if (this.shape == CLOUD) {
                type.cloud(world, this.x, this.y, this.z, this.min, this.a, this.b, this.c);
            } else if (this.shape == SINGLE) {
                type.spawn(world, this.x, this.y, this.z, this.a, this.b, this.c);
            } else if (this.shape == ON_FACES) {
                onFaces(world, pos, type, this.min, this.max);
            } else {
                alongAxis(world, pos, EnumFacing.Axis.values()[this.shape], this.a, type, this.min, this.max);
            }
        }
    }

    public static final class Handler implements IMessageHandler<Message, IMessage> {
        @Override
        public IMessage onMessage(Message message, MessageContext context) {
            CavesAndCliffsMod.proxy.runOnClient(message::show);
            return null;
        }
    }
}
