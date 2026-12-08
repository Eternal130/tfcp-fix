package com.eternal130.tfcpfix.client;

import com.dunk.tfc.TileEntities.TEDetailed;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;

/**
 * Renders chiseled detailed blocks with the standard block renderer instead
 * of the cached render path, keeping them visible while shaders are active.
 */
@SideOnly(Side.CLIENT)
public final class DetailedShadersFallback {
    private DetailedShadersFallback() {
    }

    /**
     * @return true when the block was drawn; false when the position has no
     *         usable detailed-block tile entity.
     */
    public static boolean render(Block block, int i, int j, int k, RenderBlocks renderblocks) {
        TileEntity tile = renderblocks.blockAccess.getTileEntity(i, j, k);
        if (!(tile instanceof TEDetailed)) {
            return false;
        }
        TEDetailed te = (TEDetailed) tile;
        if (te.typeID <= 0) {
            return false;
        }

        IIcon myTexture = renderblocks.overrideBlockTexture == null
                ? Block.getBlockById(te.typeID).getIcon(0, te.metaID)
                : renderblocks.overrideBlockTexture;

        boolean hadOverride = renderblocks.overrideBlockTexture != null;
        IIcon prevOverride = renderblocks.overrideBlockTexture;
        if (!hadOverride) {
            renderblocks.overrideBlockTexture = myTexture;
        }

        for (int subX = 0; subX < 2; subX++) {
            for (int subZ = 0; subZ < 2; subZ++) {
                for (int subY = 0; subY < 2; subY++) {
                    if (!te.isQuadSolid(subX, subY, subZ)) {
                        renderMiniBlock(block, i, j, k, subX, subY, subZ, te, renderblocks);
                    } else {
                        float minX = 0.5F * subX;
                        float maxX = minX + 0.5F;
                        float minY = 0.5F * subY;
                        float maxY = minY + 0.5F;
                        float minZ = 0.5F * subZ;
                        float maxZ = minZ + 0.5F;

                        renderblocks.setRenderBounds(minX, minY, minZ, maxX, maxY, maxZ);
                        renderblocks.renderStandardBlock(block, i, j, k);
                    }
                }
            }
        }

        if (!hadOverride) {
            renderblocks.overrideBlockTexture = prevOverride;
        }
        renderblocks.clearOverrideBlockTexture();
        renderblocks.setRenderBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        return true;
    }

    private static void renderMiniBlock(Block block, int i, int j, int k, int x, int y, int z,
            TEDetailed te, RenderBlocks renderblocks) {
        for (int subX = x * 4; subX < 4 + x * 4; subX++) {
            for (int subZ = z * 4; subZ < 4 + z * 4; subZ++) {
                for (int subY = y * 4; subY < 4 + y * 4; subY++) {
                    if (isOpaque(te, subX, subY, subZ)) {
                        boolean isVisible = isTransparent(te, subX - 1, subY, subZ)
                                || isTransparent(te, subX + 1, subY, subZ)
                                || isTransparent(te, subX, subY - 1, subZ)
                                || isTransparent(te, subX, subY + 1, subZ)
                                || isTransparent(te, subX, subY, subZ - 1)
                                || isTransparent(te, subX, subY, subZ + 1);

                        if (isVisible) {
                            float minX = 0.125F * subX;
                            float maxX = minX + 0.125F;
                            float minY = 0.125F * subY;
                            float maxY = minY + 0.125F;
                            float minZ = 0.125F * subZ;
                            float maxZ = minZ + 0.125F;

                            renderblocks.setRenderBounds(minX, minY, minZ, maxX, maxY, maxZ);
                            renderblocks.renderStandardBlock(block, i, j, k);
                        }
                    }
                }
            }
        }
    }

    private static boolean isOpaque(TEDetailed te, int x, int y, int z) {
        return te.data.get((x * 8 + z) * 8 + y);
    }

    private static boolean isTransparent(TEDetailed te, int x, int y, int z) {
        if (x < 0 || x >= 8 || y < 0 || y >= 8 || z < 0 || z >= 8) {
            return true;
        }

        return !te.data.get((x * 8 + z) * 8 + y);
    }
}
