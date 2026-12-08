package com.eternal130.tfcpfix.client;

import com.dunk.tfc.TileEntities.TEPartial;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;

/**
 * Renders chiseled stairs one octant at a time with the standard block
 * renderer. Unlike the cached render path, the standard path supplies the
 * per-vertex data that shader mods need.
 */
@SideOnly(Side.CLIENT)
public final class StairShadersFallback {
    private StairShadersFallback() {
    }

    /**
     * @return true when the block was drawn; false when the position has no
     *         usable stair tile entity.
     */
    public static boolean render(Block block, int x, int y, int z, RenderBlocks renderblocks) {
        TileEntity tile = renderblocks.blockAccess.getTileEntity(x, y, z);
        if (!(tile instanceof TEPartial)) {
            return false;
        }
        TEPartial te = (TEPartial) tile;
        if (te.typeID <= 0) {
            return false;
        }

        long rvmeta = te.extraData;
        int type = te.typeID;
        int temeta = te.metaID;
        IIcon myTexture = renderblocks.overrideBlockTexture == null
                ? Block.getBlockById(type).getIcon(0, temeta)
                : renderblocks.overrideBlockTexture;

        boolean hadOverride = renderblocks.overrideBlockTexture != null;
        IIcon prevOverride = renderblocks.overrideBlockTexture;
        if (!hadOverride) {
            renderblocks.overrideBlockTexture = myTexture;
        }

        if ((rvmeta & 1) == 0) {
            renderblocks.setRenderBounds(0.0F, 0.5F, 0.5F, 0.5F, 1.0F, 1.0F);
            renderblocks.renderStandardBlock(block, x, y, z);
        }
        if ((rvmeta & 2) == 0) {
            renderblocks.setRenderBounds(0.5F, 0.5F, 0.0F, 1.0F, 1.0F, 0.5F);
            renderblocks.renderStandardBlock(block, x, y, z);
        }
        if ((rvmeta & 4) == 0) {
            renderblocks.setRenderBounds(0.0F, 0.5F, 0.0F, 0.5F, 1.0F, 0.5F);
            renderblocks.renderStandardBlock(block, x, y, z);
        }
        if ((rvmeta & 8) == 0) {
            renderblocks.setRenderBounds(0.5F, 0.5F, 0.5F, 1.0F, 1.0F, 1.0F);
            renderblocks.renderStandardBlock(block, x, y, z);
        }
        if ((rvmeta & 16) == 0) {
            renderblocks.setRenderBounds(0.0F, 0.0F, 0.5F, 0.5F, 0.5F, 1.0F);
            renderblocks.renderStandardBlock(block, x, y, z);
        }
        if ((rvmeta & 32) == 0) {
            renderblocks.setRenderBounds(0.5F, 0.0F, 0.0F, 1.0F, 0.5F, 0.5F);
            renderblocks.renderStandardBlock(block, x, y, z);
        }
        if ((rvmeta & 64) == 0) {
            renderblocks.setRenderBounds(0.0F, 0.0F, 0.0F, 0.5F, 0.5F, 0.5F);
            renderblocks.renderStandardBlock(block, x, y, z);
        }
        if ((rvmeta & 128) == 0) {
            renderblocks.setRenderBounds(0.5F, 0.0F, 0.5F, 1.0F, 0.5F, 1.0F);
            renderblocks.renderStandardBlock(block, x, y, z);
        }

        if (!hadOverride) {
            renderblocks.overrideBlockTexture = prevOverride;
        }
        renderblocks.clearOverrideBlockTexture();
        renderblocks.setRenderBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        return true;
    }
}
