package com.eternal130.tfcpfix.mixin.performance.client;

import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import com.dunk.tfc.Render.TESR.TESRBellows;
import com.dunk.tfc.TileEntities.TEBellows;
import com.dunk.tfc.TileEntities.TECrankshaft;
import com.eternal130.tfcpfix.client.TesrLighting;
import com.eternal130.tfcpfix.core.TesrShade;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;

/**
 * Draws the bellows with the world light map instead of the GL state left by
 * the previous renderer. The panels, hinges and blow animation are unchanged;
 * each face now writes its brightness, shade and normal explicitly.
 */
@Mixin(value = TESRBellows.class, remap = false)
public abstract class MixinTESRBellows {
    @Shadow(remap = false)
    @Final
    private static ResourceLocation FRONT_TEXTURE;

    @Shadow(remap = false)
    @Final
    private static ResourceLocation BACK_TEXTURE;

    @Shadow(remap = false)
    @Final
    private static ResourceLocation SIDE1_TEXTURE;

    @Shadow(remap = false)
    @Final
    private static ResourceLocation SIDE2_TEXTURE;

    @Shadow(remap = false)
    @Final
    private static ResourceLocation SIDE3_TEXTURE;

    @Shadow(remap = false)
    @Final
    private static ResourceLocation SIDE4_TEXTURE;

    /**
     * @author TFCP Fix
     * @reason Write the light map and face shade per vertex rather than relying
     *         on leaked GL colour and lighting state.
     */
    @Overwrite(remap = true)
    public void renderTileEntityAt(TileEntity tileentity, double x, double y, double z, float f) {
        TEBellows bellows = (TEBellows) tileentity;
        if (bellows != null) {
            int meta = bellows.getWorldObj().getBlockMetadata(
                    bellows.xCoord, bellows.yCoord, bellows.zCoord);
            int brightness = bellows.getWorldObj().getLightBrightnessForSkyBlocks(
                    bellows.xCoord, bellows.yCoord, bellows.zCoord, 0);
            float pos = bellows.blowTimer * 0.1F;
            if (pos < 0) {
                pos = 0;
            }

            Tessellator t = Tessellator.instance;

            GL11.glPushMatrix();
            GL11.glTranslatef((float) x, (float) y, (float) z);
            GL11.glPushAttrib(GL11.GL_ENABLE_BIT);
            GL11.glDisable(GL11.GL_LIGHTING);

            if (bellows.shouldOverride) {
                TileEntity te = bellows.getWorldObj().getTileEntity(
                        bellows.crankX, bellows.crankY, bellows.crankZ);
                if (te != null && te instanceof TECrankshaft) {
                    pos = ((TECrankshaft) te).renderOffset;
                }
            }

            tfcpfix$renderBack(t, meta, pos, brightness);
            tfcpfix$renderBody(t, meta, pos, brightness);
            tfcpfix$renderFront(t, meta, brightness);

            GL11.glPopAttrib();
            GL11.glPopMatrix();
        }
    }

    @Unique
    private void tfcpfix$renderBack(Tessellator t, int meta, float pos, int brightness) {
        float i;
        float j;
        float l = 0.125F;
        float m = 1 - l;

        if (meta == 0) {
            i = pos;
            j = 0.1F + pos;

            TesrLighting.bindTesrTexture(BACK_TEXTURE);

            double u;
            double v;
            double U;
            double V;
            u = 0;
            v = 0;
            U = 1;
            V = 1;
            t.startDrawingQuads();
            // back
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_Z, 0.0F, 0.0F, -1.0F);
            t.addVertexWithUV(0, 0, i, u, v);
            t.addVertexWithUV(0, 1, i, u, V);
            t.addVertexWithUV(1, 1, i, U, V);
            t.addVertexWithUV(1, 0, i, U, v);
            // front
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_Z, 0.0F, 0.0F, 1.0F);
            t.addVertexWithUV(0, 0, j, u, v);
            t.addVertexWithUV(1, 0, j, u, V);
            t.addVertexWithUV(1, 1, j, U, V);
            t.addVertexWithUV(0, 1, j, U, v);

            // top
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_TOP, 0.0F, 1.0F, 0.0F);
            t.addVertexWithUV(0, 1, i, u, m);
            t.addVertexWithUV(0, 1, j, u, V);
            t.addVertexWithUV(1, 1, j, U, V);
            t.addVertexWithUV(1, 1, i, U, m);
            // right
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_X, -1.0F, 0.0F, 0.0F);
            t.addVertexWithUV(0, 0, i, u, m);
            t.addVertexWithUV(0, 0, j, u, V);
            t.addVertexWithUV(0, 1, j, U, V);
            t.addVertexWithUV(0, 1, i, U, m);
            // left
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_X, 1.0F, 0.0F, 0.0F);
            t.addVertexWithUV(1, 1, i, u, m);
            t.addVertexWithUV(1, 1, j, u, V);
            t.addVertexWithUV(1, 0, j, U, V);
            t.addVertexWithUV(1, 0, i, U, m);
            // bottom
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_BOTTOM, 0.0F, -1.0F, 0.0F);
            t.addVertexWithUV(0, 0, i, u, m);
            t.addVertexWithUV(1, 0, i, u, V);
            t.addVertexWithUV(1, 0, j, U, V);
            t.addVertexWithUV(0, 0, j, U, m);
            t.draw();
        } else if (meta == 1) {
            i = 0.9F - pos;
            j = 1.0F - pos;

            TesrLighting.bindTesrTexture(BACK_TEXTURE);
            t.startDrawingQuads();
            // front
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_X, -1.0F, 0.0F, 0.0F);
            t.addVertexWithUV(i, 0, 0, 0, 0);
            t.addVertexWithUV(i, 0, 1, 0, 1);
            t.addVertexWithUV(i, 1, 1, 1, 1);
            t.addVertexWithUV(i, 1, 0, 1, 0);
            // back
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_X, 1.0F, 0.0F, 0.0F);
            t.addVertexWithUV(j, 0, 0, 0, 0);
            t.addVertexWithUV(j, 1, 0, 0, 1);
            t.addVertexWithUV(j, 1, 1, 1, 1);
            t.addVertexWithUV(j, 0, 1, 1, 0);

            // top
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_TOP, 0.0F, 1.0F, 0.0F);
            t.addVertexWithUV(i, 1, 0, m, 0);
            t.addVertexWithUV(i, 1, 1, m, 1);
            t.addVertexWithUV(j, 1, 1, 1, 1);
            t.addVertexWithUV(j, 1, 0, 1, 0);
            // right
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_Z, 0.0F, 0.0F, -1.0F);
            t.addVertexWithUV(i, 0, 0, m, 0);
            t.addVertexWithUV(i, 1, 0, m, 1);
            t.addVertexWithUV(j, 1, 0, 1, 1);
            t.addVertexWithUV(j, 0, 0, 1, 0);
            // bottom
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_BOTTOM, 0.0F, -1.0F, 0.0F);
            t.addVertexWithUV(i, 0, 1, m, 0);
            t.addVertexWithUV(i, 0, 0, m, 1);
            t.addVertexWithUV(j, 0, 0, 1, 1);
            t.addVertexWithUV(j, 0, 1, 1, 0);
            // left
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_Z, 0.0F, 0.0F, 1.0F);
            t.addVertexWithUV(i, 1, 1, m, 0);
            t.addVertexWithUV(i, 0, 1, m, 1);
            t.addVertexWithUV(j, 0, 1, 1, 1);
            t.addVertexWithUV(j, 1, 1, 1, 0);
            t.draw();
        } else if (meta == 2) {
            i = 0.9F - pos;
            j = 1.0F - pos;

            TesrLighting.bindTesrTexture(BACK_TEXTURE);
            t.startDrawingQuads();
            // back
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_Z, 0.0F, 0.0F, -1.0F);
            t.addVertexWithUV(0, 0, i, 0, 0);
            t.addVertexWithUV(0, 1, i, 0, 1);
            t.addVertexWithUV(1, 1, i, 1, 1);
            t.addVertexWithUV(1, 0, i, 1, 0);
            // front
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_Z, 0.0F, 0.0F, 1.0F);
            t.addVertexWithUV(0, 0, j, 0, 0);
            t.addVertexWithUV(1, 0, j, 0, 1);
            t.addVertexWithUV(1, 1, j, 1, 1);
            t.addVertexWithUV(0, 1, j, 1, 0);

            // top
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_TOP, 0.0F, 1.0F, 0.0F);
            t.addVertexWithUV(0, 1, i, 0, m);
            t.addVertexWithUV(0, 1, j, 0, 1);
            t.addVertexWithUV(1, 1, j, 1, 1);
            t.addVertexWithUV(1, 1, i, 1, m);
            // right
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_X, -1.0F, 0.0F, 0.0F);
            t.addVertexWithUV(0, 0, i, 0, 0);
            t.addVertexWithUV(0, 0, j, 0, l);
            t.addVertexWithUV(0, 1, j, 1, l);
            t.addVertexWithUV(0, 1, i, 1, 0);
            // left
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_X, 1.0F, 0.0F, 0.0F);
            t.addVertexWithUV(1, 1, i, 0, 0);
            t.addVertexWithUV(1, 1, j, 0, l);
            t.addVertexWithUV(1, 0, j, 1, l);
            t.addVertexWithUV(1, 0, i, 1, 0);
            // bottom
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_BOTTOM, 0.0F, -1.0F, 0.0F);
            t.addVertexWithUV(0, 0, i, 0, 0);
            t.addVertexWithUV(1, 0, i, 0, 1);
            t.addVertexWithUV(1, 0, j, l, 1);
            t.addVertexWithUV(0, 0, j, l, 0);
            t.draw();
        } else if (meta == 3) {
            i = pos;
            j = 0.1F + pos;

            TesrLighting.bindTesrTexture(BACK_TEXTURE);
            t.startDrawingQuads();
            // front
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_X, -1.0F, 0.0F, 0.0F);
            t.addVertexWithUV(i, 0, 0, 0, 0);
            t.addVertexWithUV(i, 0, 1, 0, 1);
            t.addVertexWithUV(i, 1, 1, 1, 1);
            t.addVertexWithUV(i, 1, 0, 1, 0);
            // back
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_X, 1.0F, 0.0F, 0.0F);
            t.addVertexWithUV(j, 0, 0, 0, 0);
            t.addVertexWithUV(j, 1, 0, 0, 1);
            t.addVertexWithUV(j, 1, 1, 1, 1);
            t.addVertexWithUV(j, 0, 1, 1, 0);

            // top
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_TOP, 0.0F, 1.0F, 0.0F);
            t.addVertexWithUV(i, 1, 0, 0, 0);
            t.addVertexWithUV(i, 1, 1, 0, 1);
            t.addVertexWithUV(j, 1, 1, l, 1);
            t.addVertexWithUV(j, 1, 0, l, 0);
            // right
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_Z, 0.0F, 0.0F, -1.0F);
            t.addVertexWithUV(i, 0, 0, 0, 0);
            t.addVertexWithUV(i, 1, 0, 0, 1);
            t.addVertexWithUV(j, 1, 0, l, 1);
            t.addVertexWithUV(j, 0, 0, l, 0);
            // bottom
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_BOTTOM, 0.0F, -1.0F, 0.0F);
            t.addVertexWithUV(i, 0, 1, 0, 0);
            t.addVertexWithUV(i, 0, 0, 0, 1);
            t.addVertexWithUV(j, 0, 0, l, 1);
            t.addVertexWithUV(j, 0, 1, l, 0);
            // left
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_Z, 0.0F, 0.0F, 1.0F);
            t.addVertexWithUV(i, 1, 1, 0, 0);
            t.addVertexWithUV(i, 0, 1, 0, 1);
            t.addVertexWithUV(j, 0, 1, l, 1);
            t.addVertexWithUV(j, 1, 1, l, 0);
            t.draw();
        }
    }

    @Unique
    private void tfcpfix$renderBody(Tessellator t, int meta, float pos, int brightness) {
        float i;
        float j;
        float k = 0.9F;
        float l = 0.1F;

        if (meta == 0 || meta == 2) {
            if (meta == 0) {
                TesrLighting.bindTesrTexture(SIDE1_TEXTURE);
                i = 0.05F + pos;
                j = 0.95F;
            } else {
                TesrLighting.bindTesrTexture(SIDE4_TEXTURE);
                i = 0.05F;
                j = 0.95F - pos;
            }
            t.startDrawingQuads();
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_X, 1.0F, 0.0F, 0.0F);
            t.addVertexWithUV(k, k, i, 0, 0);
            t.addVertexWithUV(k, k, j, 0, 1);
            t.addVertexWithUV(k, l, j, 1, 1);
            t.addVertexWithUV(k, l, i, 1, 0);
            t.draw();

            t.startDrawingQuads();
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_TOP, 0.0F, 1.0F, 0.0F);
            t.addVertexWithUV(l, k, i, 0, 0);
            t.addVertexWithUV(l, k, j, 0, 1);
            t.addVertexWithUV(k, k, j, 1, 1);
            t.addVertexWithUV(k, k, i, 1, 0);
            t.draw();

            t.startDrawingQuads();
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_X, -1.0F, 0.0F, 0.0F);
            t.addVertexWithUV(l, l, i, 0, 0);
            t.addVertexWithUV(l, l, j, 0, 1);
            t.addVertexWithUV(l, k, j, 1, 1);
            t.addVertexWithUV(l, k, i, 1, 0);
            t.draw();

            t.startDrawingQuads();
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_BOTTOM, 0.0F, -1.0F, 0.0F);
            t.addVertexWithUV(k, l, i, 0, 0);
            t.addVertexWithUV(k, l, j, 0, 1);
            t.addVertexWithUV(l, l, j, 1, 1);
            t.addVertexWithUV(l, l, i, 1, 0);
            t.draw();
        } else if (meta == 1 || meta == 3) {
            if (meta == 3) {
                TesrLighting.bindTesrTexture(SIDE3_TEXTURE);
                i = 0.05F + pos;
                j = 0.95F;
            } else {
                TesrLighting.bindTesrTexture(SIDE2_TEXTURE);
                i = 0.05F;
                j = 0.95F - pos;
            }
            t.startDrawingQuads();
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_Z, 0.0F, 0.0F, -1.0F);
            t.addVertexWithUV(i, l, l, 0, 0);
            t.addVertexWithUV(i, k, l, 0, 1);
            t.addVertexWithUV(j, k, l, 1, 1);
            t.addVertexWithUV(j, l, l, 1, 0);
            t.draw();

            t.startDrawingQuads();
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_BOTTOM, 0.0F, -1.0F, 0.0F);
            t.addVertexWithUV(i, l, k, 0, 0);
            t.addVertexWithUV(i, l, l, 0, 1);
            t.addVertexWithUV(j, l, l, 1, 1);
            t.addVertexWithUV(j, l, k, 1, 0);
            t.draw();

            t.startDrawingQuads();
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_Z, 0.0F, 0.0F, 1.0F);
            t.addVertexWithUV(i, k, k, 0, 0);
            t.addVertexWithUV(i, l, k, 0, 1);
            t.addVertexWithUV(j, l, k, 1, 1);
            t.addVertexWithUV(j, k, k, 1, 0);
            t.draw();

            t.startDrawingQuads();
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_TOP, 0.0F, 1.0F, 0.0F);
            t.addVertexWithUV(i, k, l, 0, 0);
            t.addVertexWithUV(i, k, k, 0, 1);
            t.addVertexWithUV(j, k, k, 1, 1);
            t.addVertexWithUV(j, k, l, 1, 0);
            t.draw();
        }
    }

    @Unique
    private void tfcpfix$renderFront(Tessellator t, int meta, int brightness) {
        float i = 0.9F;
        float j = 0.1F;
        float l = 0.125F;
        float m = 1 - l;

        if (meta == 0) {
            TesrLighting.bindTesrTexture(FRONT_TEXTURE);
            t.startDrawingQuads();
            // front
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_Z, 0.0F, 0.0F, 1.0F);
            t.addVertexWithUV(0, 0, 1, 0, 0);
            t.addVertexWithUV(1, 0, 1, 0, 1);
            t.addVertexWithUV(1, 1, 1, 1, 1);
            t.addVertexWithUV(0, 1, 1, 1, 0);
            t.draw();

            TesrLighting.bindTesrTexture(BACK_TEXTURE);
            t.startDrawingQuads();
            // back
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_Z, 0.0F, 0.0F, 1.0F);
            t.addVertexWithUV(0, 0, i, 0, 0);
            t.addVertexWithUV(0, 1, i, 0, 1);
            t.addVertexWithUV(1, 1, i, 1, 1);
            t.addVertexWithUV(1, 0, i, 1, 0);

            // top
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_TOP, 0.0F, 1.0F, 0.0F);
            t.addVertexWithUV(0, 1, i, 0, m);
            t.addVertexWithUV(0, 1, 1, 0, 1);
            t.addVertexWithUV(1, 1, 1, 1, 1);
            t.addVertexWithUV(1, 1, i, 1, m);
            // right
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_X, -1.0F, 0.0F, 0.0F);
            t.addVertexWithUV(0, 0, i, 0, m);
            t.addVertexWithUV(0, 0, 1, 0, 1);
            t.addVertexWithUV(0, 1, 1, 1, 1);
            t.addVertexWithUV(0, 1, i, 1, m);
            // left
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_X, 1.0F, 0.0F, 0.0F);
            t.addVertexWithUV(1, 1, i, 0, m);
            t.addVertexWithUV(1, 1, 1, 0, 1);
            t.addVertexWithUV(1, 0, 1, 1, 1);
            t.addVertexWithUV(1, 0, i, 1, m);
            // bottom
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_BOTTOM, 0.0F, -1.0F, 0.0F);
            t.addVertexWithUV(0, 0, i, m, 0);
            t.addVertexWithUV(1, 0, i, m, 1);
            t.addVertexWithUV(1, 0, 1, 1, 1);
            t.addVertexWithUV(0, 0, 1, 1, 0);
            t.draw();
        } else if (meta == 1) {
            TesrLighting.bindTesrTexture(FRONT_TEXTURE);
            t.startDrawingQuads();
            // front
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_X, -1.0F, 0.0F, 0.0F);
            t.addVertexWithUV(0, 0, 0, 0, 0);
            t.addVertexWithUV(0, 0, 1, 0, 1);
            t.addVertexWithUV(0, 1, 1, 1, 1);
            t.addVertexWithUV(0, 1, 0, 1, 0);
            t.draw();

            TesrLighting.bindTesrTexture(BACK_TEXTURE);
            t.startDrawingQuads();
            // back
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_X, -1.0F, 0.0F, 0.0F);
            t.addVertexWithUV(j, 0, 0, 0, 0);
            t.addVertexWithUV(j, 1, 0, 0, 1);
            t.addVertexWithUV(j, 1, 1, 1, 1);
            t.addVertexWithUV(j, 0, 1, 1, 0);

            // top
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_TOP, 0.0F, 1.0F, 0.0F);
            t.addVertexWithUV(0, 1, 0, 0, 0);
            t.addVertexWithUV(0, 1, 1, 0, 1);
            t.addVertexWithUV(j, 1, 1, l, 1);
            t.addVertexWithUV(j, 1, 0, l, 0);
            // right
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_Z, 0.0F, 0.0F, -1.0F);
            t.addVertexWithUV(0, 0, 0, 0, 0);
            t.addVertexWithUV(0, 1, 0, 0, 1);
            t.addVertexWithUV(j, 1, 0, l, 1);
            t.addVertexWithUV(j, 0, 0, l, 0);
            // bottom
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_BOTTOM, 0.0F, -1.0F, 0.0F);
            t.addVertexWithUV(0, 0, 1, 0, 0);
            t.addVertexWithUV(0, 0, 0, 0, 1);
            t.addVertexWithUV(j, 0, 0, l, 1);
            t.addVertexWithUV(j, 0, 1, l, 0);
            // left
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_Z, 0.0F, 0.0F, 1.0F);
            t.addVertexWithUV(0, 1, 1, 0, 0);
            t.addVertexWithUV(0, 0, 1, 0, 1);
            t.addVertexWithUV(j, 0, 1, l, 1);
            t.addVertexWithUV(j, 1, 1, l, 0);
            t.draw();
        } else if (meta == 2) {
            TesrLighting.bindTesrTexture(FRONT_TEXTURE);
            t.startDrawingQuads();
            // back
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_Z, 0.0F, 0.0F, -1.0F);
            t.addVertexWithUV(0, 0, 0, 0, 0);
            t.addVertexWithUV(0, 1, 0, 0, 1);
            t.addVertexWithUV(1, 1, 0, 1, 1);
            t.addVertexWithUV(1, 0, 0, 1, 0);
            t.draw();

            TesrLighting.bindTesrTexture(BACK_TEXTURE);
            t.startDrawingQuads();
            // front
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_Z, 0.0F, 0.0F, 1.0F);
            t.addVertexWithUV(0, 0, j, 0, 0);
            t.addVertexWithUV(1, 0, j, 0, 1);
            t.addVertexWithUV(1, 1, j, 1, 1);
            t.addVertexWithUV(0, 1, j, 1, 0);

            // top
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_TOP, 0.0F, 1.0F, 0.0F);
            t.addVertexWithUV(0, 1, 0, 0, 0);
            t.addVertexWithUV(0, 1, j, 0, l);
            t.addVertexWithUV(1, 1, j, 1, l);
            t.addVertexWithUV(1, 1, 0, 1, 0);
            // right
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_X, -1.0F, 0.0F, 0.0F);
            t.addVertexWithUV(0, 0, 0, 0, 0);
            t.addVertexWithUV(0, 0, j, 0, l);
            t.addVertexWithUV(0, 1, j, 1, l);
            t.addVertexWithUV(0, 1, 0, 1, 0);
            // left
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_X, 1.0F, 0.0F, 0.0F);
            t.addVertexWithUV(1, 1, 0, 0, 0);
            t.addVertexWithUV(1, 1, j, 0, l);
            t.addVertexWithUV(1, 0, j, 1, l);
            t.addVertexWithUV(1, 0, 0, 1, 0);
            // bottom
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_BOTTOM, 0.0F, -1.0F, 0.0F);
            t.addVertexWithUV(0, 0, 0, 0, 0);
            t.addVertexWithUV(1, 0, 0, 0, 1);
            t.addVertexWithUV(1, 0, j, l, 1);
            t.addVertexWithUV(0, 0, j, l, 0);
            t.draw();
        } else if (meta == 3) {
            TesrLighting.bindTesrTexture(FRONT_TEXTURE);
            t.startDrawingQuads();
            // back
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_X, 1.0F, 0.0F, 0.0F);
            t.addVertexWithUV(1.0F, 0, 0, 0, 0);
            t.addVertexWithUV(1.0F, 1, 0, 0, 1);
            t.addVertexWithUV(1.0F, 1, 1, 1, 1);
            t.addVertexWithUV(1.0F, 0, 1, 1, 0);
            t.draw();

            TesrLighting.bindTesrTexture(BACK_TEXTURE);
            t.startDrawingQuads();
            // front
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_X, 1.0F, 0.0F, 0.0F);
            t.addVertexWithUV(i, 0, 0, 0, 0);
            t.addVertexWithUV(i, 0, 1, 0, 1);
            t.addVertexWithUV(i, 1, 1, 1, 1);
            t.addVertexWithUV(i, 1, 0, 1, 0);

            // top
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_TOP, 0.0F, 1.0F, 0.0F);
            t.addVertexWithUV(i, 1, 0, m, 0);
            t.addVertexWithUV(i, 1, 1, m, 1);
            t.addVertexWithUV(1, 1, 1, 1, 1);
            t.addVertexWithUV(1, 1, 0, 1, 0);
            // right
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_Z, 0.0F, 0.0F, -1.0F);
            t.addVertexWithUV(i, 0, 0, m, 0);
            t.addVertexWithUV(i, 1, 0, m, 1);
            t.addVertexWithUV(1, 1, 0, 1, 1);
            t.addVertexWithUV(1, 0, 0, 1, 0);
            // bottom
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_BOTTOM, 0.0F, -1.0F, 0.0F);
            t.addVertexWithUV(i, 0, 1, m, 0);
            t.addVertexWithUV(i, 0, 0, m, 1);
            t.addVertexWithUV(1, 0, 0, 1, 1);
            t.addVertexWithUV(1, 0, 1, 1, 0);
            // left
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_Z, 0.0F, 0.0F, 1.0F);
            t.addVertexWithUV(i, 1, 1, m, 0);
            t.addVertexWithUV(i, 0, 1, m, 1);
            t.addVertexWithUV(1, 0, 1, 1, 1);
            t.addVertexWithUV(1, 1, 1, 1, 0);
            t.draw();
        }
    }
}
