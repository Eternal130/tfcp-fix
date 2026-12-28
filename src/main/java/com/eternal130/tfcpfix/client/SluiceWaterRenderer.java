package com.eternal130.tfcpfix.client;

import com.dunk.tfc.Blocks.Devices.BlockSluice;
import com.dunk.tfc.api.TFCBlocks;
import com.dunk.tfc.api.TFCFluids;
import com.eternal130.tfcpfix.core.SluiceWaterGeometry;
import com.eternal130.tfcpfix.core.WaterColorFallback;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import net.minecraftforge.client.ForgeHooksClient;

import org.lwjgl.opengl.GL11;

/**
 * Draws a sluice in two passes: the wooden frame in the solid pass and a
 * continuous translucent water film in the translucent pass. Without a known
 * world pass (layer previews and direct renders) both parts are drawn in one
 * call.
 */
@SideOnly(Side.CLIENT)
public final class SluiceWaterRenderer {
    private static final float WATER_ALPHA = 0.65F;

    private SluiceWaterRenderer() {
    }

    public static boolean render(Block block, int x, int y, int z, RenderBlocks renderer) {
        int meta = renderer.blockAccess.getBlockMetadata(x, y, z);
        int pass = ForgeHooksClient.getWorldRenderPass();
        if (SluiceWaterGeometry.drawsWood(pass)) {
            renderWood(block, x, y, z, renderer, meta);
        }
        if (SluiceWaterGeometry.drawsWater(pass)
                && SluiceWaterGeometry.isFlowing(meta)
                && renderer.overrideBlockTexture == null) {
            renderWater(block, x, y, z, renderer, meta, pass);
        }
        return true;
    }

    private static void renderWood(Block block, int x, int y, int z, RenderBlocks renderer, int meta) {
        int dir = BlockSluice.getDirectionFromMetadata(meta);
        boolean foot = BlockSluice.isBlockFootOfBed(meta);
        if (!foot) {
            if (dir == 0) {
                for (int count = 0; count < 4; count++) {
                    renderer.setRenderBounds(0, 0.0F, 0.0F + (0.25 * count), 1,
                            1.0F - (0.125 * count), 0.05F + (0.25 * count));
                    renderer.renderStandardBlock(block, x, y, z);
                    renderer.setRenderBounds(0, 0.0F, 0.05F + (0.25 * count), 1,
                            0.8125 - (0.125 * count), 0.25F + (0.25 * count));
                    renderer.renderStandardBlock(block, x, y, z);
                }
            } else if (dir == 1) {
                if ((meta & 4) != 0) {
                    renderer.uvRotateTop = 1;
                }
                for (int count = 0; count < 4; count++) {
                    renderer.setRenderBounds(0.95F - (0.25 * count), 0.0F, 0,
                            1.0F - (0.25 * count), 1.0F - (0.125 * count), 1);
                    renderer.renderStandardBlock(block, x, y, z);
                    renderer.setRenderBounds(0.75F - (0.25 * count), 0.0F, 0,
                            0.95F - (0.25 * count), 0.8125 - (0.125 * count), 1);
                    renderer.renderStandardBlock(block, x, y, z);
                }
            } else if (dir == 2) {
                if ((meta & 4) != 0) {
                    renderer.uvRotateTop = 3;
                }
                for (int count = 0; count < 4; count++) {
                    renderer.setRenderBounds(0.0F, 0.0F, 0.95F - (0.25 * count), 1F,
                            1.0F - (0.125 * count), 1.0F - (0.25 * count));
                    renderer.renderStandardBlock(block, x, y, z);
                    renderer.setRenderBounds(0.0F, 0.0F, 0.75F - (0.25 * count), 1F,
                            0.8125F - (0.125 * count), 0.95F - (0.25 * count));
                    renderer.renderStandardBlock(block, x, y, z);
                }
            } else if (dir == 3) {
                if ((meta & 4) != 0) {
                    renderer.uvRotateTop = 2;
                }
                for (int count = 0; count < 4; count++) {
                    renderer.setRenderBounds(0.0F + (0.25 * count), 0.0F, 0,
                            0.05F + (0.25 * count), 1.0F - (0.125 * count), 1);
                    renderer.renderStandardBlock(block, x, y, z);
                    renderer.setRenderBounds(0.05F + (0.25 * count), 0.0F, 0,
                            0.25F + (0.25 * count), 0.8125 - (0.125 * count), 1);
                    renderer.renderStandardBlock(block, x, y, z);
                }
            }
        } else {
            if (dir == 0) {
                for (int count = 0; count < 4; count++) {
                    renderer.setRenderBounds(0, 0.0F, 0.0F + (0.25 * count), 1,
                            0.5F - (0.125 * count), 0.05F + (0.25 * count));
                    renderer.renderStandardBlock(block, x, y, z);
                    renderer.setRenderBounds(0, 0.0F, 0.05F + (0.25 * count), 1,
                            Math.max(0.3125 - (0.125 * count), 0.01), 0.25F + (0.25 * count));
                    renderer.renderStandardBlock(block, x, y, z);
                }
            }
            if (dir == 1) {
                if ((meta & 4) != 0) {
                    renderer.uvRotateTop = 1;
                }
                for (int count = 0; count < 4; count++) {
                    renderer.setRenderBounds(0.95F - (0.25 * count), 0.0F, 0,
                            1.0F - (0.25 * count), 0.5F - (0.125 * count), 1);
                    renderer.renderStandardBlock(block, x, y, z);
                    renderer.setRenderBounds(0.75F - (0.25 * count), 0.0F, 0,
                            0.95F - (0.25 * count), Math.max(0.3125 - (0.125 * count), 0.01), 1);
                    renderer.renderStandardBlock(block, x, y, z);
                }
            }
            if (dir == 2) {
                if ((meta & 4) != 0) {
                    renderer.uvRotateTop = 3;
                }
                for (int count = 0; count < 4; count++) {
                    renderer.setRenderBounds(0.0F, 0.0F, 0.95F - (0.25 * count), 1F,
                            0.5F - (0.125 * count), 1.0F - (0.25 * count));
                    renderer.renderStandardBlock(block, x, y, z);
                    renderer.setRenderBounds(0.0F, 0.0F, 0.75F - (0.25 * count), 1F,
                            Math.max(0.3125 - (0.125 * count), 0.01), 0.95F - (0.25 * count));
                    renderer.renderStandardBlock(block, x, y, z);
                }
            }
            if (dir == 3) {
                if ((meta & 4) != 0) {
                    renderer.uvRotateTop = 2;
                }
                for (int count = 0; count < 4; count++) {
                    renderer.setRenderBounds(0.0F + (0.25 * count), 0.0F, 0,
                            0.05F + (0.25 * count), 0.5F - (0.125 * count), 1);
                    renderer.renderStandardBlock(block, x, y, z);
                    renderer.setRenderBounds(0.05F + (0.25 * count), 0.0F, 0,
                            0.25F + (0.25 * count), Math.max(0.3125 - (0.125 * count), 0.01), 1);
                    renderer.renderStandardBlock(block, x, y, z);
                }
            }
        }
        renderer.uvRotateTop = 0;
        renderer.setRenderBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    private static void renderWater(Block block, int x, int y, int z, RenderBlocks renderer, int meta,
            int pass) {
        IIcon icon = TFCFluids.FRESHWATER.getFlowingIcon();
        if (icon == null) {
            return;
        }
        float[] quad = new float[12];
        SluiceWaterGeometry.topCorners(meta, quad);

        int colour = WaterColorFallback.resolve(
                TFCBlocks.freshWaterStationary.colorMultiplier(renderer.blockAccess, x, y, z));
        float red = (colour >> 16 & 255) / 255.0F;
        float green = (colour >> 8 & 255) / 255.0F;
        float blue = (colour & 255) / 255.0F;
        int brightness = block.getMixedBrightnessForBlock(renderer.blockAccess, x, y, z);

        boolean shaderOverride = WaterMaterialCompat.begin(TFCBlocks.freshWaterStationary, 0);
        boolean changedBlend = false;
        try {
            if (SluiceWaterGeometry.needsBlendFallback(pass, GL11.glIsEnabled(GL11.GL_BLEND))) {
                GL11.glEnable(GL11.GL_BLEND);
                OpenGlHelper.glBlendFunc(770, 771, 1, 0);
                changedBlend = true;
            }
            Tessellator tessellator = Tessellator.instance;
            tessellator.setBrightness(brightness);
            tessellator.setColorRGBA_F(red, green, blue, WATER_ALPHA);
            float minU = icon.getMinU();
            float maxU = icon.getMaxU();
            float minV = icon.getMinV();
            float maxV = icon.getMaxV();
            tessellator.addVertexWithUV(x + quad[0], y + quad[1], z + quad[2], minU, maxV);
            tessellator.addVertexWithUV(x + quad[3], y + quad[4], z + quad[5], maxU, maxV);
            tessellator.addVertexWithUV(x + quad[6], y + quad[7], z + quad[8], maxU, minV);
            tessellator.addVertexWithUV(x + quad[9], y + quad[10], z + quad[11], minU, minV);
            tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
        } finally {
            if (shaderOverride) {
                WaterMaterialCompat.end();
            }
            if (changedBlend) {
                GL11.glDisable(GL11.GL_BLEND);
            }
        }
    }
}
