package com.eternal130.tfcpfix.client;

import com.dunk.tfc.Render.TFC_CoreRender;
import com.dunk.tfc.TileEntities.TEPartial;
import com.dunk.tfc.api.TFCBlocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

/**
 * Draws chiseled slabs from the six bounds nibbles of their tile entity. Ore
 * slabs draw the surrounding rock layer first, then the ore overlay, as the
 * standard slab renderer does.
 *
 * <p>This renderer is not installed by the replacement handler. The rock
 * background of an ore slab comes from TFC's climate data and needs the
 * {@link World} that owns the block access, but Angelica builds chunk meshes
 * against a read-only world slice. Slabs therefore keep using TFC's original
 * client-thread handler instead of losing the rock background on workers.
 */
@SideOnly(Side.CLIENT)
public final class SlabRenderer {
    private SlabRenderer() {
    }

    /**
     * @return true when the block was drawn; false when the position has no
     *         usable slab tile entity.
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

        Block material = Block.getBlockById(te.typeID);
        if (material == null) {
            return false;
        }
        IIcon texture = material.getIcon(0, te.metaID);

        long extraX = te.extraData & 0xfL;
        long extraY = te.extraData >> 4 & 0xfL;
        long extraZ = te.extraData >> 8 & 0xfL;
        long extraX2 = te.extraData >> 12 & 0xfL;
        long extraY2 = te.extraData >> 16 & 0xfL;
        long extraZ2 = te.extraData >> 20 & 0xfL;
        float div = 1.0F / 8.0F;

        boolean breaking = renderblocks.overrideBlockTexture != null;
        IIcon previous = renderblocks.overrideBlockTexture;
        try {
            renderblocks.setRenderBounds(
                    0.0F + div * extraX, 0.0F + div * extraY, 0.0F + div * extraZ,
                    1.0F - div * extraX2, 1.0F - div * extraY2, 1.0F - div * extraZ2);

            // The rock behind an ore slab comes from the world the renderer is
            // bound to, never from the client world singleton: chunk meshes may
            // be built on worker threads for a dimension other than the one the
            // client thread is currently using.
            if (!breaking && isOre(material) && renderblocks.blockAccess instanceof World) {
                IIcon rock = TFC_CoreRender.getRockTexture(
                        (World) renderblocks.blockAccess, x, y, z);
                if (rock != null) {
                    renderblocks.overrideBlockTexture = rock;
                    renderblocks.renderStandardBlock(block, x, y, z);
                }
            }

            if (!breaking) {
                renderblocks.overrideBlockTexture = texture;
            }
            renderblocks.renderStandardBlock(block, x, y, z);
            return true;
        } finally {
            renderblocks.overrideBlockTexture = previous;
            renderblocks.setRenderBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    private static boolean isOre(Block block) {
        return block == TFCBlocks.ore
                || block == TFCBlocks.ore1b
                || block == TFCBlocks.ore2
                || block == TFCBlocks.ore3;
    }
}
