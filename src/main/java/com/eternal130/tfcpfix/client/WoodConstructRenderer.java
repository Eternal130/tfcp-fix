package com.eternal130.tfcpfix.client;

import com.dunk.tfc.TileEntities.TEWoodConstruct;
import com.dunk.tfc.api.TFCBlocks;
import com.eternal130.tfcpfix.core.WoodConstructFaces;
import com.gtnewhorizons.angelica.api.ThreadSafeISBRH;

import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.world.IBlockAccess;

/**
 * Draws the wood construct block. It has no state of its own: the planks come
 * from the tile entity and every change is made to the RenderBlocks of the
 * call, so Angelica may mesh the block on its chunk builder workers.
 *
 * <p>A plank is drawn with the faces that can be seen only. The renderer puts
 * the plank's face mask on the calling thread for one draw call, and the
 * block's side check reads that mask while the draw runs.
 */
@SideOnly(Side.CLIENT)
@ThreadSafeISBRH(perThread = false)
public final class WoodConstructRenderer implements ISimpleBlockRenderingHandler {
    @Override
    public void renderInventoryBlock(Block block, int metadata, int modelID, RenderBlocks renderer) {
    }

    @Override
    public boolean renderWorldBlock(IBlockAccess world, int i, int j, int k, Block block, int modelId,
            RenderBlocks renderer) {
        renderPlanks(i, j, k, block, renderer);
        return true;
    }

    private void renderPlanks(int i, int j, int k, Block block, RenderBlocks renderer) {
        TEWoodConstruct te = (TEWoodConstruct) renderer.blockAccess.getTileEntity(i, j, k);

        int d = TEWoodConstruct.plankDetailLevel;
        int dd = d * d;
        int dd2 = dd * 2;
        float div = 1f / d;

        boolean breaking = renderer.overrideBlockTexture != null;
        // The breaking overlay, an all-faces request and the merged slabs draw
        // every face; otherwise each plank gets the faces that can be seen.
        // The number of the plank being drawn is -1 for the merged slabs the
        // solid check draws.
        boolean allFaces = breaking || renderer.renderAllFaces;
        int[] faces = allFaces ? null : WoodConstructFaces.visible(te.data, OpaqueNeighbours.opaqueNeighbours(renderer.blockAccess, i, j, k));
        int plank = -1;

        float minX = 0;
        float maxX = 1;
        float minY = 0;
        float maxY = 1;
        float minZ = 0;
        float maxZ = 1;
        boolean render = false;
        for (int index = 0; index < dd;) {
            int in3 = index >> 3;
            if (te.solidCheck[in3]) {
                plank = -1;
                minX = 0;
                maxX = 1;
                minY = 0;
                maxY = 1;
                minZ = div * in3;
                maxZ = minZ + div;
                if (!breaking) {
                    renderer.overrideBlockTexture = TFCBlocks.woodConstruct.getIcon(0, te.woodTypes[index]);
                }
                index++;
                render = true;
            } else if (te.solidCheck[in3 + 24]) {
                plank = -1;
                minX = 0;
                maxX = 1;
                minY = div * ((index & 7) + in3);
                maxY = minY + div;
                minZ = 0;
                maxZ = 1;
                if (!breaking) {
                    renderer.overrideBlockTexture = TFCBlocks.woodConstruct.getIcon(0, te.woodTypes[index]);
                }
                index += 8;
                render = true;
            } else if (te.data.get(index)) {
                plank = index;
                minX = 0;
                maxX = 1;
                minY = div * (index & 7);
                maxY = minY + div;
                minZ = div * in3;
                maxZ = minZ + div;
                if (!breaking) {
                    renderer.overrideBlockTexture = TFCBlocks.woodConstruct.getIcon(0, te.woodTypes[index]);
                }
                index++;
                render = true;
            } else {
                index++;
                render = false;
            }

            if (render) {
                int keep = faces == null || plank < 0 ? -1 : faces[plank];
                renderer.uvRotateTop = 3;
                renderer.uvRotateBottom = 3;
                renderer.setRenderBounds(minX + 0.00003f, minY + 0.00003f, minZ + 0.00003f,
                        maxX - 0.00003f, maxY - 0.00003f, maxZ - 0.00003f);
                if (keep != 0) {
                    WoodConstructFaces.setFaceMask(keep);
                    try {
                        renderer.renderStandardBlockWithColorMultiplier(block, i, j, k, 1, 1, 1);
                    } finally {
                        WoodConstructFaces.clearFaceMask();
                    }
                }
            }
        }
        // Fix the rotations between the three plank families.
        renderer.uvRotateTop = 0;
        renderer.uvRotateBottom = 0;

        for (int index = 0; index < dd;) {
            if (te.solidCheck[(dd + index) >> 3]) {
                plank = -1;
                minX = 0;
                maxX = 1;
                minY = 0;
                maxY = 1;
                minZ = div * (index >> 3);
                maxZ = minZ + div;
                if (!breaking) {
                    renderer.overrideBlockTexture = TFCBlocks.woodConstruct.getIcon(0, te.woodTypes[index + dd]);
                }
                index += 8;
                render = true;
            } else if (te.data.get(index + dd)) {
                plank = index + dd;
                minX = div * (index & 7);
                maxX = minX + div;
                minY = 0;
                maxY = 1;
                minZ = div * (index >> 3);
                maxZ = minZ + div;
                if (!breaking) {
                    renderer.overrideBlockTexture = TFCBlocks.woodConstruct.getIcon(0, te.woodTypes[index + dd]);
                }
                index++;
                render = true;
            } else {
                index++;
                render = false;
            }

            if (render) {
                int keep = faces == null || plank < 0 ? -1 : faces[plank];
                renderer.uvRotateNorth = 1;
                renderer.uvRotateSouth = 1;
                renderer.uvRotateEast = 1;
                renderer.uvRotateWest = 1;
                renderer.setRenderBounds(minX, minY, minZ, maxX, maxY, maxZ);
                if (keep != 0) {
                    WoodConstructFaces.setFaceMask(keep);
                    try {
                        renderer.renderStandardBlockWithColorMultiplier(block, i, j, k, 1, 1, 1);
                    } finally {
                        WoodConstructFaces.clearFaceMask();
                    }
                }
            }
        }

        // Fix the rotations between the three plank families.
        renderer.uvRotateNorth = 0;
        renderer.uvRotateSouth = 0;
        renderer.uvRotateEast = 0;
        renderer.uvRotateWest = 0;

        for (int index = 0; index < dd;) {
            if (te.solidCheck[(dd2 + index) >> 3]) {
                plank = -1;
                minX = 0;
                maxX = 1;
                minY = div * (index >> 3);
                maxY = minY + div;
                minZ = 0;
                maxZ = 1;
                if (!breaking) {
                    renderer.overrideBlockTexture = TFCBlocks.woodConstruct.getIcon(0, te.woodTypes[index + dd2]);
                }
                index += 8;
                render = true;
            } else if (te.data.get(index + dd2)) {
                plank = index + dd2;
                minX = div * (index & 7);
                maxX = minX + div;
                minY = div * (index >> 3);
                maxY = minY + div;
                minZ = 0;
                maxZ = 1;
                if (!breaking) {
                    renderer.overrideBlockTexture = TFCBlocks.woodConstruct.getIcon(0, te.woodTypes[index + dd2]);
                }
                index++;
                render = true;
            } else {
                index++;
                render = false;
            }

            if (render) {
                int keep = faces == null || plank < 0 ? -1 : faces[plank];
                renderer.uvRotateTop = 1;
                renderer.uvRotateBottom = 1;
                renderer.setRenderBounds(minX + 0.00001f, minY + 0.00001f, minZ + 0.00001f,
                        maxX - 0.00001f, maxY - 0.00001f, maxZ - 0.00001f);
                if (keep != 0) {
                    WoodConstructFaces.setFaceMask(keep);
                    try {
                        renderer.renderStandardBlockWithColorMultiplier(block, i, j, k, 1, 1, 1);
                    } finally {
                        WoodConstructFaces.clearFaceMask();
                    }
                }
            }
        }
        renderer.uvRotateTop = 0;
        renderer.uvRotateBottom = 0;
        renderer.clearOverrideBlockTexture();
    }

    @Override
    public boolean shouldRender3DInInventory(int modelId) {
        return false;
    }

    @Override
    public int getRenderId() {
        return 0;
    }
}
