package com.eternal130.tfcpfix.client;

import net.minecraft.block.Block;
import net.minecraft.world.IBlockAccess;

/**
 * Early-out decisions for hidden standard cube blocks. A block is skipped only
 * when it is a full opaque, non-emissive cube and every one of its six faces
 * is hidden by an opaque neighbour. All other blocks keep the vanilla path.
 */
public final class SolidMeshing {
    private SolidMeshing() {
    }

    public static boolean shouldSkip(boolean renderAllFaces, boolean lightZero, boolean opaqueCube,
            boolean normalCube, int visibleFaceMask) {
        return !renderAllFaces && lightZero && opaqueCube && normalCube && visibleFaceMask == 0;
    }

    public static boolean isHiddenSolidCube(IBlockAccess access, Block block, int x, int y, int z,
            boolean renderAllFaces) {
        if (access == null || block == null || renderAllFaces) {
            return false;
        }
        if (!(block.getLightValue() == 0) || !block.isOpaqueCube() || !block.renderAsNormalBlock()) {
            return false;
        }
        int visibleFaceMask = 0;
        if (block.shouldSideBeRendered(access, x, y - 1, z, 0)) {
            visibleFaceMask |= 1;
        }
        if (block.shouldSideBeRendered(access, x, y + 1, z, 1)) {
            visibleFaceMask |= 2;
        }
        if (block.shouldSideBeRendered(access, x, y, z - 1, 2)) {
            visibleFaceMask |= 4;
        }
        if (block.shouldSideBeRendered(access, x, y, z + 1, 3)) {
            visibleFaceMask |= 8;
        }
        if (block.shouldSideBeRendered(access, x - 1, y, z, 4)) {
            visibleFaceMask |= 16;
        }
        if (block.shouldSideBeRendered(access, x + 1, y, z, 5)) {
            visibleFaceMask |= 32;
        }
        return visibleFaceMask == 0;
    }
}
