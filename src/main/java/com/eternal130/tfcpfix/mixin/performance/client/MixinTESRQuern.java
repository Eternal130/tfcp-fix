package com.eternal130.tfcpfix.mixin.performance.client;

import java.util.Random;

import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import com.dunk.tfc.Render.TESR.TESRQuern;
import com.dunk.tfc.TileEntities.TEAxleBearing;
import com.dunk.tfc.TileEntities.TEQuern;
import com.eternal130.tfcpfix.client.TesrLighting;
import com.eternal130.tfcpfix.core.TesrShade;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

/**
 * Draws the quern with the world light map instead of the GL state left by the
 * previous renderer. The geometry and the rotation/animation maths are the
 * same as the original TESR; only the per-face brightness, shade and normal
 * writes are new.
 */
@Mixin(value = TESRQuern.class, remap = false)
public abstract class MixinTESRQuern {
    @Shadow(remap = false)
    @Final
    private static ResourceLocation BASE_TEXTURE;

    @Shadow(remap = false)
    @Final
    private static ResourceLocation TOP1_TEXTURE;

    @Shadow(remap = false)
    @Final
    private static ResourceLocation TOP2_TEXTURE;

    @Shadow(remap = false)
    @Final
    private static ResourceLocation WOOD_TEXTURE;

    /**
     * @author TFCP Fix
     * @reason Write the light map and face shade per vertex rather than relying
     *         on leaked GL colour and lighting state.
     */
    @Overwrite(remap = true)
    public void renderTileEntityAt(TileEntity te, double xDis, double yDis, double zDis, float f) {
        TEQuern teq = (TEQuern) te;
        int brightness = te.getWorldObj().getLightBrightnessForSkyBlocks(
                te.xCoord, te.yCoord, te.zCoord, 0);

        Tessellator tess = Tessellator.instance;
        GL11.glPushMatrix();
        GL11.glTranslatef((float) xDis, (float) yDis, (float) zDis);
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT);
        GL11.glDisable(GL11.GL_LIGHTING);
        tfcpfix$renderBase(tess, brightness);
        boolean handstone = teq.handstoneSlot == 1;
        if (handstone) {
            tfcpfix$renderRoundTop(tess, (int) teq.rotatetimer,
                    teq.getWorldObj().rand, 0.8, true, brightness);
            tfcpfix$renderWoodHandle(tess, (int) teq.rotatetimer,
                    teq.getWorldObj().rand, 0.8, brightness);
        } else if (teq.millstone != null) {
            TileEntity ter = te.getWorldObj().getTileEntity(
                    te.xCoord, te.yCoord + 1, te.zCoord);
            float rot = 0;
            if (ter != null && ter instanceof TEAxleBearing
                    && ((TEAxleBearing) ter).hasAxle()) {
                rot = ((TEAxleBearing) ter).rotation;
            }
            tfcpfix$renderMillstone(tess, rot, teq.getWorldObj().rand, 0.8, true, brightness);
        }
        GL11.glPopAttrib();
        if (handstone && teq.storage[0] != null) {
            tfcpfix$renderItem(teq.storage[0], te.getWorldObj());
        }
        GL11.glPopMatrix();
    }

    @Unique
    private void tfcpfix$renderItem(ItemStack is, World world) {
        TesrLighting.renderItem(is, world);
    }

    @Unique
    private void tfcpfix$renderMillstone(Tessellator t, float rotation, Random rand,
            double angle, Boolean renderSides, int brightness) {
        double sides = 8;
        double i = 0.625;
        double thickness = 0.3;
        double j = i + thickness;
        if (!renderSides) {
            j = i + 0.201;
        }
        double center = 0.5;
        double rad = 0.5;

        for (double m = 0; m < sides; m++) {
            double a = (m * (Math.PI * 2d) / sides) + rotation;
            double b = ((1 + m) * (Math.PI * 2d) / sides) + rotation;
            double x1 = Math.cos(a + angle) * rad + center;
            double y1 = Math.sin(a + angle) * rad + center;
            double x2 = Math.cos(b + angle) * rad + center;
            double y2 = Math.sin(b + angle) * rad + center;

            // Keep the texture coordinates fixed while the stone rotates.
            a = (m * (Math.PI * 2d) / sides);
            b = ((1 + m) * (Math.PI * 2d) / sides);
            double xx1 = Math.cos(a + angle) * rad + center;
            double yy1 = Math.sin(a + angle) * rad + center;
            double xx2 = Math.cos(b + angle) * rad + center;
            double yy2 = Math.sin(b + angle) * rad + center;

            TesrLighting.bindTesrTexture(TOP2_TEXTURE);
            t.startDrawing(GL11.GL_TRIANGLES);
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_TOP, 0.0F, 1.0F, 0.0F);
            t.addVertexWithUV(x1, j, y1, xx1, yy1);
            t.addVertexWithUV(center, j, center, center, center);
            t.addVertexWithUV(x2, j, y2, xx2, yy2);
            t.draw();
            double offset = 0.4 + sides > 4 ? 1d / sides : 0;
            if (renderSides) {
                double normalAngle = (m + 0.5) * (Math.PI * 2d) / sides + rotation + angle;
                float normalX = (float) Math.cos(normalAngle);
                float normalZ = (float) Math.sin(normalAngle);
                TesrLighting.bindTesrTexture(BASE_TEXTURE);
                t.startDrawingQuads();
                TesrLighting.beginFace(t, brightness,
                        TesrShade.shadeForXZ(normalX, normalZ), normalX, 0.0F, normalZ);
                t.addVertexWithUV(x1, i, y1, 0.5 + offset, thickness);
                t.addVertexWithUV(x1, j, y1, 0.5 + offset, 0);
                t.addVertexWithUV(x2, j, y2, 0.5 - offset, 0);
                t.addVertexWithUV(x2, i, y2, 0.5 - offset, thickness);
                t.draw();
            }
        }
    }

    @Unique
    private void tfcpfix$renderRoundTop(Tessellator t, int pos, Random rand,
            double angle, Boolean renderSides, int brightness) {
        int sides = 4;
        double speed = pos * 4;
        double i = 0.625;
        double j = i + 0.2;
        if (!renderSides) {
            j = i + 0.201;
        }
        double center = 0.5;
        double rad = 0.5;

        // A slight wobble while the stone turns, as in the original TESR.
        if (pos > 0) {
            center = 0.494 + (rand.nextDouble() * (0.003 - (-0.003))) + 0.003;
        }

        for (int l = 0; l < sides; l++) {
            double a = ((l * (360 / sides) + speed + (4 * pos)) * Math.PI) / 180;
            double b = (((1 + l) * (360 / sides) + speed + (4 * pos)) * Math.PI) / 180;
            double x1 = Math.cos(a + angle) * rad + center;
            double y1 = Math.sin(a + angle) * rad + center;
            double x2 = Math.cos(b + angle) * rad + center;
            double y2 = Math.sin(b + angle) * rad + center;

            // Keep the texture coordinates fixed while the stone rotates.
            a = ((l * (360 / sides)) * Math.PI) / 180;
            b = (((1 + l) * (360 / sides)) * Math.PI) / 180;
            double xx1 = Math.cos(a + angle) * rad + center;
            double yy1 = Math.sin(a + angle) * rad + center;
            double xx2 = Math.cos(b + angle) * rad + center;
            double yy2 = Math.sin(b + angle) * rad + center;

            TesrLighting.bindTesrTexture(TOP2_TEXTURE);
            t.startDrawing(GL11.GL_TRIANGLES);
            TesrLighting.beginFace(t, brightness, TesrShade.SHADE_TOP, 0.0F, 1.0F, 0.0F);
            t.addVertexWithUV(x1, j, y1, xx1, yy1);
            t.addVertexWithUV(center, j, center, center, center);
            t.addVertexWithUV(x2, j, y2, xx2, yy2);
            t.draw();

            if (renderSides) {
                double normalAngle = Math.toRadians(
                        (l + 0.5) * (360 / sides) + speed + (4 * pos)) + angle;
                float normalX = (float) Math.cos(normalAngle);
                float normalZ = (float) Math.sin(normalAngle);
                TesrLighting.bindTesrTexture(BASE_TEXTURE);
                t.startDrawingQuads();
                TesrLighting.beginFace(t, brightness,
                        TesrShade.shadeForXZ(normalX, normalZ), normalX, 0.0F, normalZ);
                t.addVertexWithUV(x1, i, y1, 1 - 0.27, 1 - j);
                t.addVertexWithUV(x1, j, y1, 1 - 0.27, 0);
                t.addVertexWithUV(x2, j, y2, 0, 0);
                t.addVertexWithUV(x2, i, y2, 0, 1 - j);
                t.draw();
            }
        }
    }

    @Unique
    private void tfcpfix$renderWoodHandle(Tessellator t, int pos, Random rand,
            double angle, int brightness) {
        double speed = pos * 4;
        double j = 0.825;
        double k = j + 0.175;
        double center = 0.5;
        double rad = 0.5;

        double a = ((pos * 4 - 5 + speed) * Math.PI) / 180;
        double a1 = ((pos * 4 - 5.7 + speed) * Math.PI) / 180;
        double b = ((pos * 4 + 5 + speed) * Math.PI) / 180;
        double b1 = ((pos * 4 + 5.7 + speed) * Math.PI) / 180;
        double x1 = Math.cos(a + angle) * (rad - 0.05) + center;
        double y1 = Math.sin(a + angle) * (rad - 0.05) + center;
        double xx1 = Math.cos(a1 + angle) * (rad - 0.125) + center;
        double yy1 = Math.sin(a1 + angle) * (rad - 0.125) + center;
        double x2 = Math.cos(b + angle) * (rad - 0.05) + center;
        double y2 = Math.sin(b + angle) * (rad - 0.05) + center;
        double xx2 = Math.cos(b1 + angle) * (rad - 0.125) + center;
        double yy2 = Math.sin(b1 + angle) * (rad - 0.125) + center;

        TesrLighting.bindTesrTexture(WOOD_TEXTURE);
        t.startDrawingQuads();
        TesrLighting.beginHandleFace(t, brightness, x1, y1, xx1, yy1, center);
        t.addVertexWithUV(x1, j, y1, 0, 0);
        t.addVertexWithUV(xx1, j, yy1, 0, 0.2);
        t.addVertexWithUV(xx1, k, yy1, 0.2, 0.2);
        t.addVertexWithUV(x1, k, y1, 0.2, 0);
        t.draw();

        t.startDrawingQuads();
        TesrLighting.beginHandleFace(t, brightness, xx1, yy1, xx2, yy2, center);
        t.addVertexWithUV(xx1, j, yy1, 0, 0);
        t.addVertexWithUV(xx2, j, yy2, 0, 0.2);
        t.addVertexWithUV(xx2, k, yy2, 0.2, 0.2);
        t.addVertexWithUV(xx1, k, yy1, 0.2, 0);
        t.draw();

        t.startDrawingQuads();
        TesrLighting.beginHandleFace(t, brightness, xx2, yy2, x2, y2, center);
        t.addVertexWithUV(xx2, j, yy2, 0, 0);
        t.addVertexWithUV(x2, j, y2, 0, 0.2);
        t.addVertexWithUV(x2, k, y2, 0.2, 0.2);
        t.addVertexWithUV(xx2, k, yy2, 0.2, 0);
        t.draw();

        t.startDrawingQuads();
        TesrLighting.beginHandleFace(t, brightness, x2, y2, x1, y1, center);
        t.addVertexWithUV(x2, j, y2, 0, 0);
        t.addVertexWithUV(x1, j, y1, 0, 0.2);
        t.addVertexWithUV(x1, k, y1, 0.2, 0.2);
        t.addVertexWithUV(x2, k, y2, 0.2, 0);
        t.draw();

        t.startDrawingQuads();
        TesrLighting.beginFace(t, brightness, TesrShade.SHADE_TOP, 0.0F, 1.0F, 0.0F);
        t.addVertexWithUV(x1, k, y1, 0, 0);
        t.addVertexWithUV(xx1, k, yy1, 0, 0.2);
        t.addVertexWithUV(xx2, k, yy2, 0.2, 0.2);
        t.addVertexWithUV(x2, k, y2, 0.2, 0);
        t.draw();
    }

    @Unique
    private void tfcpfix$renderBase(Tessellator t, int brightness) {
        double i = 0.625;
        TesrLighting.bindTesrTexture(BASE_TEXTURE);
        t.startDrawingQuads();
        // SOUTH
        TesrLighting.beginFace(t, brightness, TesrShade.SHADE_Z, 0.0F, 0.0F, -1.0F);
        t.addVertexWithUV(0, 0, 0, 1, 1);
        t.addVertexWithUV(0, i, 0, 1, 1 - i);
        t.addVertexWithUV(1, i, 0, 0, 1 - i);
        t.addVertexWithUV(1, 0, 0, 0, 1);
        // WEST
        TesrLighting.beginFace(t, brightness, TesrShade.SHADE_X, 1.0F, 0.0F, 0.0F);
        t.addVertexWithUV(1, 0, 0, 1, 1);
        t.addVertexWithUV(1, i, 0, 1, 1 - i);
        t.addVertexWithUV(1, i, 1, 0, 1 - i);
        t.addVertexWithUV(1, 0, 1, 0, 1);
        // NORTH
        TesrLighting.beginFace(t, brightness, TesrShade.SHADE_Z, 0.0F, 0.0F, 1.0F);
        t.addVertexWithUV(1, 0, 1, 1, 1);
        t.addVertexWithUV(1, i, 1, 1, 1 - i);
        t.addVertexWithUV(0, i, 1, 0, 1 - i);
        t.addVertexWithUV(0, 0, 1, 0, 1);
        // EAST
        TesrLighting.beginFace(t, brightness, TesrShade.SHADE_X, -1.0F, 0.0F, 0.0F);
        t.addVertexWithUV(0, 0, 1, 1, 1);
        t.addVertexWithUV(0, i, 1, 1, 1 - i);
        t.addVertexWithUV(0, i, 0, 0, 1 - i);
        t.addVertexWithUV(0, 0, 0, 0, 1);
        t.draw();
        // TOP
        TesrLighting.bindTesrTexture(TOP2_TEXTURE);
        t.startDrawingQuads();
        TesrLighting.beginFace(t, brightness, TesrShade.SHADE_TOP, 0.0F, 1.0F, 0.0F);
        t.addVertexWithUV(0, i, 0, 0, 0);
        t.addVertexWithUV(0, i, 1, 0, 1);
        t.addVertexWithUV(1, i, 1, 1, 1);
        t.addVertexWithUV(1, i, 0, 1, 0);
        t.draw();
        // BOTTOM
        TesrLighting.bindTesrTexture(TOP1_TEXTURE);
        t.startDrawingQuads();
        TesrLighting.beginFace(t, brightness, TesrShade.SHADE_BOTTOM, 0.0F, -1.0F, 0.0F);
        t.addVertexWithUV(0, 0, 0, 0, 0);
        t.addVertexWithUV(1, 0, 0, 0, 1);
        t.addVertexWithUV(1, 0, 1, 1, 1);
        t.addVertexWithUV(0, 0, 1, 1, 0);
        t.draw();
    }
}
