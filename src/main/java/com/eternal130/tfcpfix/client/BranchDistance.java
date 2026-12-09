package com.eternal130.tfcpfix.client;

import com.dunk.tfc.Blocks.Flora.BlockBranch;

import net.minecraft.world.IBlockAccess;

/**
 * Remembers the trunk distance computed for the branch block currently being
 * baked. The branch renderer asks for the distance several times in one
 * render, so the first query walks the branch chain and later queries reuse
 * the result.
 *
 * <p>The last key is per thread because Angelica can bake several branch
 * blocks on worker threads. A new block coordinate replaces the key.
 */
public final class BranchDistance {
    private static final ThreadLocal<Last> LAST = new ThreadLocal<Last>();

    private BranchDistance() {
    }

    /**
     * Drops the previous render's distance on this thread while keeping the
     * small holder object for reuse.
     */
    public static void begin() {
        Last last = LAST.get();
        if (last != null) {
            last.valid = false;
            last.world = null;
        }
    }

    /**
     * The trunk distance of the branch at this position. The first call for a
     * key delegates to {@link BlockBranch#getDistanceToTrunk(IBlockAccess, int,
     * int, int, float)}; later calls for the same world position return the
     * same value.
     */
    public static float get(BlockBranch branch, IBlockAccess world, int x, int y, int z) {
        Last last = LAST.get();
        if (last != null && last.valid && last.world == world
                && last.x == x && last.y == y && last.z == z) {
            return last.distance;
        }

        float distance = branch.getDistanceToTrunk(world, x, y, z, 0.0f);
        if (last == null) {
            last = new Last();
            LAST.set(last);
        }
        last.world = world;
        last.x = x;
        last.y = y;
        last.z = z;
        last.distance = distance;
        last.valid = true;
        return distance;
    }

    private static final class Last {
        private IBlockAccess world;
        private int x;
        private int y;
        private int z;
        private float distance;
        private boolean valid;
    }
}
