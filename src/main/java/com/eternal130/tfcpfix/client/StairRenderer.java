package com.eternal130.tfcpfix.client;

import com.dunk.tfc.TileEntities.TEPartial;
import com.eternal130.tfcpfix.core.SubBlockFaces;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;

/**
 * Draws chiseled stairs from the per-thread light cache, one solid octant at a
 * time, skipping the octants that were carved away and the faces that cannot
 * be seen.
 */
@SideOnly(Side.CLIENT)
public final class StairRenderer {
    private StairRenderer() {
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

        if (ShadersCompat.isShadersEnabled()) {
            return StairShadersFallback.render(block, x, y, z, renderblocks);
        }

        DetailedLightCache renderer = DetailedLightCache.forThread(renderblocks);
        try {
            renderer.disableRender();
            renderer.setRenderAllFaces(true);
            renderer.setRenderBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
            renderer.renderStandardBlock(block, x, y, z);
            renderer.setRenderAllFaces(false);
            renderer.useOwnLightWhereUnlit(block, x, y, z);
            renderer.enableRender();

            if (te.typeID <= 0) {
                return false;
            }

            Block material = Block.getBlockById(te.typeID);
            if (material == null) {
                return false;
            }

            long carved = te.extraData;
            IIcon texture = renderblocks.overrideBlockTexture == null
                    ? material.getIcon(0, te.metaID)
                    : renderblocks.overrideBlockTexture;

            // Faces between two octants are never seen, and neither are faces
            // against an opaque neighbour when the material is opaque.
            boolean cull = material.isOpaqueCube();
            int opaque = cull && !renderblocks.renderAllFaces
                    ? OpaqueNeighbours.opaqueNeighbours(renderblocks.blockAccess, x, y, z)
                    : 0;

            for (int octant = 0; octant < 8; octant++) {
                if ((carved & 1L << octant) != 0) {
                    continue;
                }

                renderer.setRenderBounds(
                        SubBlockFaces.STAIR_BOUNDS[octant * 6],
                        SubBlockFaces.STAIR_BOUNDS[octant * 6 + 1],
                        SubBlockFaces.STAIR_BOUNDS[octant * 6 + 2],
                        SubBlockFaces.STAIR_BOUNDS[octant * 6 + 3],
                        SubBlockFaces.STAIR_BOUNDS[octant * 6 + 4],
                        SubBlockFaces.STAIR_BOUNDS[octant * 6 + 5]);

                int faces = cull
                        ? SubBlockFaces.stairOctantFaces(carved, octant, opaque)
                        : SubBlockFaces.ALL;
                if (faces != 0) {
                    renderer.drawOnly(faces);
                    renderer.renderCachedBlock(block, x, y, z, texture);
                }
            }
            return true;
        } finally {
            renderer.setRenderAllFaces(false);
            renderer.enableRender();
            renderer.setRenderBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
            renderer.clearOverrideBlockTexture();
        }
    }
}
