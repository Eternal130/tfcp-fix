package com.eternal130.tfcpfix.client;

import com.dunk.tfc.TileEntities.TEDetailed;
import com.eternal130.tfcpfix.core.SubBlockFaces;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;

/**
 * Draws chiseled detailed blocks from the per-thread light cache. Solid
 * octants are drawn as one cached part; carved octants walk their voxels and
 * skip the ones that no face can see.
 */
@SideOnly(Side.CLIENT)
public final class DetailedRenderer {
    private DetailedRenderer() {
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

        if (ShadersCompat.isShadersEnabled()) {
            return DetailedShadersFallback.render(block, i, j, k, renderblocks);
        }

        DetailedLightCache renderer = DetailedLightCache.forThread(renderblocks);
        try {
            renderer.disableRender();
            renderer.setRenderBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
            renderer.renderStandardBlock(block, i, j, k);
            renderer.useOwnLightWhereUnlit(block, i, j, k);
            renderer.enableRender();

            if (te.typeID <= 0) {
                return false;
            }

            Block material = Block.getBlockById(te.typeID);
            if (material == null) {
                return false;
            }

            IIcon texture = renderblocks.overrideBlockTexture == null
                    ? material.getIcon(0, te.metaID)
                    : renderblocks.overrideBlockTexture;

            // Faces between two parts of the block are never seen, and neither
            // are faces against an opaque neighbour when the material is opaque.
            boolean cull = material.isOpaqueCube();
            int opaque = cull && !renderblocks.renderAllFaces
                    ? OpaqueNeighbours.opaqueNeighbours(renderblocks.blockAccess, i, j, k)
                    : 0;

            for (int subX = 0; subX < 2; subX++) {
                for (int subZ = 0; subZ < 2; subZ++) {
                    for (int subY = 0; subY < 2; subY++) {
                        if (!te.isQuadSolid(subX, subY, subZ)) {
                            renderCarvedOctant(block, i, j, k, subX, subY, subZ, te,
                                    texture, cull, opaque, renderer);
                        } else {
                            float minX = 0.5F * subX;
                            float maxX = minX + 0.5F;
                            float minY = 0.5F * subY;
                            float maxY = minY + 0.5F;
                            float minZ = 0.5F * subZ;
                            float maxZ = minZ + 0.5F;

                            renderer.setRenderBounds(minX, minY, minZ, maxX, maxY, maxZ);
                            int faces = cull
                                    ? SubBlockFaces.octantFaces(te.data, subX, subY, subZ, opaque)
                                    : SubBlockFaces.ALL;
                            if (faces != 0) {
                                renderer.drawOnly(faces);
                                renderer.renderCachedBlock(block, i, j, k, texture);
                            }
                        }
                    }
                }
            }
            return true;
        } finally {
            renderer.enableRender();
            renderer.setRenderBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
            renderer.clearOverrideBlockTexture();
        }
    }

    private static void renderCarvedOctant(Block block, int i, int j, int k, int octantX,
            int octantY, int octantZ, TEDetailed te, IIcon texture, boolean cull, int opaque,
            DetailedLightCache renderer) {
        for (int subX = octantX * 4; subX < 4 + octantX * 4; subX++) {
            for (int subZ = octantZ * 4; subZ < 4 + octantZ * 4; subZ++) {
                for (int subY = octantY * 4; subY < 4 + octantY * 4; subY++) {
                    if (!isOpaque(te, subX, subY, subZ)) {
                        continue;
                    }

                    boolean visible = isTransparent(te, subX - 1, subY, subZ)
                            || isTransparent(te, subX + 1, subY, subZ)
                            || isTransparent(te, subX, subY - 1, subZ)
                            || isTransparent(te, subX, subY + 1, subZ)
                            || isTransparent(te, subX, subY, subZ - 1)
                            || isTransparent(te, subX, subY, subZ + 1);
                    if (!visible) {
                        continue;
                    }

                    float minX = 0.125F * subX;
                    float maxX = minX + 0.125F;
                    float minY = 0.125F * subY;
                    float maxY = minY + 0.125F;
                    float minZ = 0.125F * subZ;
                    float maxZ = minZ + 0.125F;

                    renderer.setRenderBounds(minX, minY, minZ, maxX, maxY, maxZ);
                    int faces = cull
                            ? SubBlockFaces.voxelFaces(te.data, subX, subY, subZ, opaque)
                            : SubBlockFaces.ALL;
                    if (faces != 0) {
                        renderer.drawOnly(faces);
                        renderer.renderCachedBlock(block, i, j, k, texture);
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
