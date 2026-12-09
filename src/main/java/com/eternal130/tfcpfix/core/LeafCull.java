package com.eternal130.tfcpfix.core;

/**
 * Face-culling rules for leaf blocks in Fast graphics. It names no Minecraft
 * class so that the standalone checks can call it.
 */
public final class LeafCull {
    private LeafCull() {
    }

    /**
     * A leaf-to-leaf face is hidden only in Fast graphics, when both ends are
     * the same block and both Fast textures are fully opaque. Fancy graphics
     * leaves every face in place.
     */
    public static boolean shouldCull(boolean fancy, boolean sameBlock,
            boolean selfOpaque, boolean neighbourOpaque) {
        return !fancy && sameBlock && selfOpaque && neighbourOpaque;
    }

    /**
     * Whether this metadata's Fast texture is fully opaque. An unknown
     * metadata reads as 0, like the block's own icon lookup. A name listed in
     * holeNames has transparent pixels in its Fast texture and never counts
     * as opaque.
     */
    public static boolean fastTextureIsOpaque(String[] woodNames, int meta, String[] holeNames) {
        if (woodNames == null || woodNames.length == 0) {
            return false;
        }
        if (meta < 0 || meta > woodNames.length - 1) {
            meta = 0;
        }
        String woodName = woodNames[meta];
        if (holeNames != null) {
            for (String holeName : holeNames) {
                if (holeName != null && holeName.equals(woodName)) {
                    return false;
                }
            }
        }
        return true;
    }
}
