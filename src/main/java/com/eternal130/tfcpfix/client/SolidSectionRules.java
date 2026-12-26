package com.eternal130.tfcpfix.client;

/**
 * Conservative block classification for whole-section mesh skipping. Only
 * opaque full cubes rendered by the standard block renderer with no tile
 * entity, plus TFC's block-rendered ores, qualify; everything else keeps the
 * normal chunk meshing path.
 */
public final class SolidSectionRules {
    private SolidSectionRules() {
    }

    public static boolean isAllowedSolidCube(boolean normalRenderType, boolean opaque,
            boolean normalCube, boolean lightZero, boolean passZero, boolean hasTileEntity,
            boolean tfcOre) {
        return opaque && normalCube && lightZero && passZero
                && ((normalRenderType && !hasTileEntity) || tfcOre);
    }
}
