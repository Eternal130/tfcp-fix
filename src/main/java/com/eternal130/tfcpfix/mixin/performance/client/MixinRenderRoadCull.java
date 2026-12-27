package com.eternal130.tfcpfix.mixin.performance.client;

import com.dunk.tfc.Blocks.BlockRoad;
import com.dunk.tfc.Render.Blocks.RenderRoad;
import com.dunk.tfc.TileEntities.TERoad;
import com.dunk.tfc.api.TFCBlocks;
import com.eternal130.tfcpfix.core.RoadFaceCulling;
import com.eternal130.tfcpfix.core.RoadGeometry;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

/**
 * Draws each road layer as one box with its covered faces removed. The
 * original renderer drew all six faces of every dirt, gravel, mortar and
 * stone layer; an internal stone layer only needs its top face, and the
 * ground or a neighbouring road covers the rest.
 */
@Mixin(value = RenderRoad.class, remap = false)
public class MixinRenderRoadCull {
    /**
     * @author TFCP Fix
     * @reason Large road networks drew every face of every layer. Culling the
     *         covered faces and skipping fully hidden layers keeps the visible
     *         shape and cut the polygon count.
     */
    @Overwrite(remap = false)
    public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId,
            RenderBlocks renderer) {
        TileEntity te = world.getTileEntity(x, y, z);
        if (te instanceof TERoad) {
            TERoad road = (TERoad) te;
            int dirtId = road.getDirtId();
            int gravelId = road.getGravelId();
            int stoneId = road.getStoneId();
            float height = road.getHeight();
            boolean mortar = road.getMortar();

            // A road whose client data has not arrived yet draws nothing; skip
            // the neighbour lookups until the sync packet fills it in.
            if (RoadGeometry.top(dirtId, gravelId, stoneId, height, mortar) <= 0f) {
                return true;
            }

            if (block == TFCBlocks.dirtRoad || block == TFCBlocks.stoneRoad) {
                double dirtHeight = 0;
                double gravelHeight = 0;
                double mortarHeight = 0;
                double stoneHeight = 0;
                if (gravelId == -1) {
                    dirtHeight = 0.9;
                } else if (dirtId >= 0) {
                    dirtHeight = 0.5;
                    gravelHeight = 0.4;
                    if (mortar) {
                        dirtHeight = 0.45;
                        gravelHeight = 0.3;
                        mortarHeight = 0.1;
                        if (stoneId != -1) {
                            dirtHeight = 0.1;
                            gravelHeight = 0.2;
                            stoneHeight = 0.5;
                        }
                    }
                }
                if (height != 1f) {
                    double ratio = (height - 0.1) / 0.9;
                    if (stoneHeight > 0) {
                        stoneHeight = 0.9;
                        ratio = height / 0.9;
                        dirtHeight = gravelHeight = mortarHeight = 0;
                    }
                    dirtHeight *= ratio;
                    gravelHeight *= ratio;
                    mortarHeight *= ratio;
                    stoneHeight *= ratio;
                } else if (!(gravelId == -1 || stoneId == -1)) {
                    stoneHeight += 0.1;
                }

                double north = neighborTop(world, x, y, z - 1);
                double south = neighborTop(world, x, y, z + 1);
                double west = neighborTop(world, x - 1, y, z);
                double east = neighborTop(world, x + 1, y, z);
                double below = neighborTop(world, x, y - 1, z);

                boolean hasDirt = dirtId >= 0 && dirtHeight > 0;
                boolean hasGravel = gravelHeight > 0;
                boolean hasMortar = mortarHeight > 0;
                boolean hasStone = stoneHeight > 0;

                if (hasDirt) {
                    IIcon icon = dirtId > 15
                            ? TFCBlocks.dirt2.getIcon(0, dirtId - 16)
                            : TFCBlocks.dirt.getIcon(0, dirtId);
                    renderLayer(renderer, block, x, y, z, 0, dirtHeight,
                            !hasGravel && !hasMortar && !hasStone, icon,
                            below, north, south, west, east);
                }
                if (hasGravel) {
                    IIcon icon = gravelId > 15
                            ? TFCBlocks.gravel2.getIcon(0, gravelId - 16)
                            : TFCBlocks.gravel.getIcon(0, gravelId);
                    renderLayer(renderer, block, x, y, z, dirtHeight, dirtHeight + gravelHeight,
                            !hasMortar && !hasStone, icon, below, north, south, west, east);
                }
                if (hasMortar) {
                    double bottom = dirtHeight + gravelHeight;
                    renderLayer(renderer, block, x, y, z, bottom, bottom + mortarHeight, !hasStone,
                            TFCBlocks.stoneIgIn.getIcon(0, 0), below, north, south, west, east);
                }
                if (hasStone) {
                    double bottom = dirtHeight + gravelHeight + mortarHeight;
                    IIcon icon = stoneId >= 0 ? TFCBlocks.dirtRoad.getIcon(6, stoneId) : null;
                    renderLayer(renderer, block, x, y, z, bottom, bottom + stoneHeight, true, icon,
                            below, north, south, west, east);
                }
                renderer.clearOverrideBlockTexture();
            }
        }
        return true;
    }

    /**
     * Draw one road layer with the faces its neighbours cover removed. The
     * mask is active only around the standard-block pass and is always
     * restored.
     */
    private static void renderLayer(RenderBlocks renderer, Block block, int x, int y, int z,
            double bottom, double top, boolean topLayer, IIcon icon, double below,
            double north, double south, double west, double east) {
        if (top - bottom <= 0.00001 || top <= 0) {
            return;
        }

        int mask = RoadFaceCulling.layerMask(bottom, top, topLayer, below,
                north, south, west, east, renderer.renderAllFaces);
        if (mask == 63) {
            return;
        }

        renderer.setRenderBounds(0, bottom, 0, 1, top, 1);
        renderer.setOverrideBlockTexture(icon);
        int old = RoadFaceCulling.swap(mask);
        try {
            renderer.renderStandardBlock(block, x, y, z);
        } finally {
            RoadFaceCulling.swap(old);
        }
    }

    /**
     * A neighbour covers a side face up to its own rendered top; an opaque
     * full block covers all of it. Unknown road data counts as 0 so the face
     * stays visible until the client receives the real data.
     */
    private static float neighborTop(IBlockAccess world, int x, int y, int z) {
        Block block = world.getBlock(x, y, z);
        if (block instanceof BlockRoad) {
            TileEntity te = world.getTileEntity(x, y, z);
            if (te instanceof TERoad) {
                TERoad road = (TERoad) te;
                return RoadGeometry.top(road.getDirtId(), road.getGravelId(), road.getStoneId(),
                        road.getHeight(), road.getMortar());
            }
            return 0f;
        }
        return block.isOpaqueCube() ? 1f : 0f;
    }
}
