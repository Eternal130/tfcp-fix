package com.eternal130.tfcpfix.core;

import net.minecraft.block.Block;

/**
 * Renders a block at a different position than the position its icon is read
 * from. The roof renderer uses this to draw a supporting block at the roof
 * position while keeping the supporting block's own metadata for the icon.
 */
public interface IconSourceRenderer {
    /**
     * Renders {@code block} at {@code (x, y, z)} but looks the icon up at
     * {@code (x, iconY, z)}.
     *
     * @param block the block to render
     * @param x     render x position
     * @param y     render y position
     * @param z     render z position
     * @param iconY y position used for the icon lookup
     * @return whether the renderer drew the block
     */
    boolean renderStandardBlockWithIconSource(Block block, int x, int y, int z, int iconY);
}
