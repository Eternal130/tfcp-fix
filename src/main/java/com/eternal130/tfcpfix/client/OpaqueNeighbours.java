package com.eternal130.tfcpfix.client;

import com.eternal130.tfcpfix.core.SubBlockFaces;

import net.minecraft.world.IBlockAccess;

/**
 * The sides of a block on which the neighbouring block is an opaque cube, as
 * the face bits of {@link SubBlockFaces}: a face there can never be seen. This
 * is the only part of the detailed-block geometry helpers that needs the
 * world.
 */
public final class OpaqueNeighbours {
    private OpaqueNeighbours() {
    }

    /** The six sides where the neighbour of (x, y, z) is an opaque cube. */
    public static int opaqueNeighbours(IBlockAccess access, int x, int y, int z) {
        int faces = 0;
        if (access.getBlock(x + 1, y, z).isOpaqueCube()) {
            faces |= SubBlockFaces.XP;
        }
        if (access.getBlock(x - 1, y, z).isOpaqueCube()) {
            faces |= SubBlockFaces.XN;
        }
        if (access.getBlock(x, y + 1, z).isOpaqueCube()) {
            faces |= SubBlockFaces.YP;
        }
        if (access.getBlock(x, y - 1, z).isOpaqueCube()) {
            faces |= SubBlockFaces.YN;
        }
        if (access.getBlock(x, y, z + 1).isOpaqueCube()) {
            faces |= SubBlockFaces.ZP;
        }
        if (access.getBlock(x, y, z - 1).isOpaqueCube()) {
            faces |= SubBlockFaces.ZN;
        }
        return faces;
    }
}
