package com.eternal130.tfcpfix.client;

import com.dunk.tfc.Handlers.Client.BlockRenderHandler;
import com.dunk.tfc.api.TFCBlocks;
import com.gtnewhorizons.angelica.api.ThreadSafeISBRH;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.world.IBlockAccess;

/**
 * The world renderer for chiseled detailed blocks and stairs. It uses the
 * per-thread light cache and the face culling of the replacement renderers;
 * every other render type stays on TFC's handler.
 *
 * <p>Slabs are deliberately not installed here: their ore background asks TFC
 * for the rock layer of a {@link net.minecraft.world.World}, while Angelica
 * hands block renderers a read-only world slice. Slabs keep using TFC's
 * original client-thread handler.
 */
@SideOnly(Side.CLIENT)
@ThreadSafeISBRH(perThread = false)
public class DetailedRenderHandler extends BlockRenderHandler {
    @Override
    public boolean renderWorldBlock(IBlockAccess world, int i, int j, int k, Block block,
            int modelId, RenderBlocks renderer) {
        if (modelId == TFCBlocks.detailedRenderId) {
            return DetailedRenderer.render(block, i, j, k, renderer);
        }
        if (modelId == TFCBlocks.stairRenderId) {
            return StairRenderer.render(block, i, j, k, renderer);
        }
        return super.renderWorldBlock(world, i, j, k, block, modelId, renderer);
    }
}
