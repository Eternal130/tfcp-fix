package com.eternal130.tfcpfix.client;

/**
 * Conservative block and section classification for whole-section mesh
 * skipping. Only opaque full cubes rendered by the standard block renderer
 * with no tile entity, plus TFC's block-rendered ores, qualify; everything else
 * keeps the normal chunk meshing path. The guard decisions and boundary layer
 * scans live here so they can be unit tested without a live client.
 */
public final class SolidSectionRules {
    public interface CubeAccess {
        boolean isAllowed(int chunkX, int chunkZ, int localX, int worldY, int localZ);
    }

    private SolidSectionRules() {
    }

    public static boolean isAllowedSolidCube(boolean normalRenderType, boolean opaque,
            boolean normalCube, boolean lightZero, boolean passZero, boolean hasTileEntity,
            boolean tfcOre) {
        return opaque && normalCube && lightZero && passZero
                && ((normalRenderType && !hasTileEntity) || tfcOre);
    }

    public static boolean isEligible(boolean needsUpdate, boolean hasWorld, int posX, int posY,
            int posZ, boolean hasTileEntityRenderers) {
        return needsUpdate && hasWorld
                && (posX & 15) == 0 && (posY & 15) == 0 && (posZ & 15) == 0
                && posY >= 0 && posY < 256
                && !hasTileEntityRenderers;
    }

    public static boolean isPlayerInside(double eyeX, double eyeY, double eyeZ, int posX,
            int posY, int posZ) {
        return eyeX >= posX && eyeX < posX + 16
                && eyeY >= posY && eyeY < posY + 16
                && eyeZ >= posZ && eyeZ < posZ + 16;
    }

    public static boolean isSolidSection(int chunkX, int chunkZ, int posY, CubeAccess access) {
        for (int localY = 15; localY >= 0; --localY) {
            int worldY = posY + localY;
            for (int localZ = 0; localZ < 16; ++localZ) {
                for (int localX = 0; localX < 16; ++localX) {
                    if (!access.isAllowed(chunkX, chunkZ, localX, worldY, localZ)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    public static boolean areNeighborsSolid(int chunkX, int chunkZ, int posY, CubeAccess access) {
        if (posY == 0 || posY + 16 >= 256) {
            return false;
        }
        return allYLayer(access, chunkX, chunkZ, posY - 1)
                && allYLayer(access, chunkX, chunkZ, posY + 16)
                && allXLayer(access, chunkX - 1, chunkZ, 15, posY)
                && allXLayer(access, chunkX + 1, chunkZ, 0, posY)
                && allZLayer(access, chunkX, chunkZ - 1, 15, posY)
                && allZLayer(access, chunkX, chunkZ + 1, 0, posY);
    }

    private static boolean allYLayer(CubeAccess access, int chunkX, int chunkZ, int worldY) {
        for (int localZ = 0; localZ < 16; ++localZ) {
            for (int localX = 0; localX < 16; ++localX) {
                if (!access.isAllowed(chunkX, chunkZ, localX, worldY, localZ)) {
                    return false;
                }
            }
        }
        return true;
    }

    private static boolean allXLayer(CubeAccess access, int chunkX, int chunkZ, int localX,
            int posY) {
        for (int localY = 0; localY < 16; ++localY) {
            int worldY = posY + localY;
            for (int localZ = 0; localZ < 16; ++localZ) {
                if (!access.isAllowed(chunkX, chunkZ, localX, worldY, localZ)) {
                    return false;
                }
            }
        }
        return true;
    }

    private static boolean allZLayer(CubeAccess access, int chunkX, int chunkZ, int localZ,
            int posY) {
        for (int localY = 0; localY < 16; ++localY) {
            int worldY = posY + localY;
            for (int localX = 0; localX < 16; ++localX) {
                if (!access.isAllowed(chunkX, chunkZ, localX, worldY, localZ)) {
                    return false;
                }
            }
        }
        return true;
    }
}
