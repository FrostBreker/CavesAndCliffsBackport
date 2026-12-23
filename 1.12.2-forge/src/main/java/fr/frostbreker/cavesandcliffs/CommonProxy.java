package fr.frostbreker.cavesandcliffs;

import fr.frostbreker.cavesandcliffs.util.CaveParticle;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.function.Consumer;

/** What only the client can do. Nothing happens on a dedicated server. */
public class CommonProxy {
    public void preInit() {
    }

    public void init() {
    }

    public void spawnParticle(CaveParticle type, World world, double x, double y, double z, double dx, double dy, double dz) {
    }

    /** The picture of a light block, for a creative player who holds a light. */
    public void showLightMarker(World world, BlockPos pos, int level) {
    }

    /** Runs with the world of the client, on its main thread. */
    public void runOnClient(Consumer<World> action) {
    }
}
