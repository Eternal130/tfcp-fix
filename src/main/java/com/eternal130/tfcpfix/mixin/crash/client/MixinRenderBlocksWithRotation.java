package com.eternal130.tfcpfix.mixin.crash.client;

import com.dunk.tfc.Render.RenderBlocksWithRotation;
import com.eternal130.tfcpfix.core.IconSourceRenderer;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

import org.spongepowered.asm.mixin.Implements;
import org.spongepowered.asm.mixin.Interface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/**
 * Lets the roof renderer draw a supporting block at the roof position while
 * reading the icon from the supporting block's real position.
 */
@Mixin(value = RenderBlocksWithRotation.class, remap = false)
@Implements(@Interface(iface = IconSourceRenderer.class, prefix = "tfcpfix$"))
public class MixinRenderBlocksWithRotation extends RenderBlocks {
    @Unique
    private Block tfcpfix$iconSourceBlock;

    @Unique
    private int tfcpfix$iconSourceX;

    @Unique
    private int tfcpfix$iconSourceRenderY;

    @Unique
    private int tfcpfix$iconSourceZ;

    @Unique
    private int tfcpfix$iconSourceLookupY;

    /**
     * Renders the block at the render position and overrides the icon lookup
     * position for the duration of the call.
     */
    public boolean tfcpfix$renderStandardBlockWithIconSource(Block block, int x, int y, int z, int iconY) {
        this.tfcpfix$iconSourceBlock = block;
        this.tfcpfix$iconSourceX = x;
        this.tfcpfix$iconSourceRenderY = y;
        this.tfcpfix$iconSourceZ = z;
        this.tfcpfix$iconSourceLookupY = iconY;
        try {
            return this.renderStandardBlock(block, x, y, z);
        } finally {
            this.tfcpfix$iconSourceBlock = null;
        }
    }

    /**
     * Uses the supporting block's real y position for the icon when an icon
     * source is active. Otherwise the normal lookup is unchanged.
     */
    @Override
    public IIcon getBlockIcon(Block block, IBlockAccess world, int x, int y, int z, int side) {
        if (this.tfcpfix$iconSourceBlock != null
                && block == this.tfcpfix$iconSourceBlock
                && x == this.tfcpfix$iconSourceX
                && y == this.tfcpfix$iconSourceRenderY
                && z == this.tfcpfix$iconSourceZ) {
            return getIconSafe(block.getIcon(world, x, this.tfcpfix$iconSourceLookupY, z, side));
        }
        return super.getBlockIcon(block, world, x, y, z, side);
    }
}
