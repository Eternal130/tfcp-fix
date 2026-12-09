package com.eternal130.tfcpfix.client;

import java.util.EnumSet;

import com.dunk.tfc.Render.RenderBlocksFixUV;
import com.eternal130.tfcpfix.core.FaceLightFallback;
import com.eternal130.tfcpfix.core.SubBlockFaces;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.util.IIcon;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * A renderer that captures the light and colour of a whole block before any of
 * its parts are drawn, then replays the four corner values of every face over
 * a smaller part. The captured data is kept per thread because Angelica builds
 * chunk meshes on several worker threads at the same time.
 */
@SideOnly(Side.CLIENT)
public class DetailedLightCache extends RenderBlocksFixUV {
    private EnumSet<ForgeDirection> facesToDraw = EnumSet.allOf(ForgeDirection.class);

    /**
     * True while the whole block is captured: a face that is not drawn then
     * saves its corner values, and a face skipped later cannot overwrite them.
     */
    private boolean caching;

    private final RenderFaceData[] sides = new RenderFaceData[6];

    private static final class RenderPointData {
        private int brightness;
        private float r;
        private float g;
        private float b;
    }

    private static final class RenderFaceData {
        private int cacheBrightnessTopLeft;
        private int cacheBrightnessBottomLeft;
        private int cacheBrightnessBottomRight;
        private int cacheBrightnessTopRight;

        private float cacheColorRedTopLeft;
        private float cacheColorRedBottomLeft;
        private float cacheColorRedBottomRight;
        private float cacheColorRedTopRight;

        private float cacheColorGreenTopLeft;
        private float cacheColorGreenBottomLeft;
        private float cacheColorGreenBottomRight;
        private float cacheColorGreenTopRight;

        private float cacheColorBlueTopLeft;
        private float cacheColorBlueBottomLeft;
        private float cacheColorBlueBottomRight;
        private float cacheColorBlueTopRight;

        private RenderFaceData(RenderBlocks renderer) {
            cacheBrightnessTopLeft = renderer.brightnessTopLeft;
            cacheBrightnessBottomLeft = renderer.brightnessBottomLeft;
            cacheBrightnessBottomRight = renderer.brightnessBottomRight;
            cacheBrightnessTopRight = renderer.brightnessTopRight;

            cacheColorRedTopLeft = renderer.colorRedTopLeft;
            cacheColorRedBottomLeft = renderer.colorRedBottomLeft;
            cacheColorRedBottomRight = renderer.colorRedBottomRight;
            cacheColorRedTopRight = renderer.colorRedTopRight;

            cacheColorGreenTopLeft = renderer.colorGreenTopLeft;
            cacheColorGreenBottomLeft = renderer.colorGreenBottomLeft;
            cacheColorGreenBottomRight = renderer.colorGreenBottomRight;
            cacheColorGreenTopRight = renderer.colorGreenTopRight;

            cacheColorBlueTopLeft = renderer.colorBlueTopLeft;
            cacheColorBlueBottomLeft = renderer.colorBlueBottomLeft;
            cacheColorBlueBottomRight = renderer.colorBlueBottomRight;
            cacheColorBlueTopRight = renderer.colorBlueTopRight;
        }

        /** A face with the same light and the same colour at all four corners. */
        private RenderFaceData(int brightness, float red, float green, float blue) {
            cacheBrightnessTopLeft = brightness;
            cacheBrightnessTopRight = brightness;
            cacheBrightnessBottomLeft = brightness;
            cacheBrightnessBottomRight = brightness;

            cacheColorRedTopLeft = red;
            cacheColorRedTopRight = red;
            cacheColorRedBottomLeft = red;
            cacheColorRedBottomRight = red;

            cacheColorGreenTopLeft = green;
            cacheColorGreenTopRight = green;
            cacheColorGreenBottomLeft = green;
            cacheColorGreenBottomRight = green;

            cacheColorBlueTopLeft = blue;
            cacheColorBlueTopRight = blue;
            cacheColorBlueBottomLeft = blue;
            cacheColorBlueBottomRight = blue;
        }

        /** True when the priming left every corner of the face at light 0. */
        private boolean isUnlit() {
            return FaceLightFallback.isUnlit(cacheBrightnessTopLeft, cacheBrightnessTopRight,
                    cacheBrightnessBottomLeft, cacheBrightnessBottomRight);
        }

        private RenderPointData getCachedValue(double leftRight, double topBottom) {
            RenderPointData point = new RenderPointData();

            double redTop = cacheColorRedTopLeft * leftRight
                    + (1.0D - leftRight) * cacheColorRedTopRight;
            double redBottom = cacheColorRedBottomLeft * leftRight
                    + (1.0D - leftRight) * cacheColorRedBottomRight;
            point.r = (float) (redTop * topBottom + redBottom * (1.0D - topBottom));

            double greenTop = cacheColorGreenTopLeft * leftRight
                    + (1.0D - leftRight) * cacheColorGreenTopRight;
            double greenBottom = cacheColorGreenBottomLeft * leftRight
                    + (1.0D - leftRight) * cacheColorGreenBottomRight;
            point.g = (float) (greenTop * topBottom + greenBottom * (1.0D - topBottom));

            double blueTop = cacheColorBlueTopLeft * leftRight
                    + (1.0D - leftRight) * cacheColorBlueTopRight;
            double blueBottom = cacheColorBlueBottomLeft * leftRight
                    + (1.0D - leftRight) * cacheColorBlueBottomRight;
            point.b = (float) (blueTop * topBottom + blueBottom * (1.0D - topBottom));

            // Sky and block light are interpolated separately, then merged.
            double skyTop = (cacheBrightnessTopLeft >> 16 & 0xff) * leftRight
                    + (1.0D - leftRight) * (cacheBrightnessTopRight >> 16 & 0xff);
            double skyBottom = (cacheBrightnessBottomLeft >> 16 & 0xff) * leftRight
                    + (1.0D - leftRight) * (cacheBrightnessBottomRight >> 16 & 0xff);
            int sky = ((int) (skyTop * topBottom + skyBottom * (1.0D - topBottom))) & 0xff;

            double blockTop = (cacheBrightnessTopLeft & 0xff) * leftRight
                    + (1.0D - leftRight) * (cacheBrightnessTopRight & 0xff);
            double blockBottom = (cacheBrightnessBottomLeft & 0xff) * leftRight
                    + (1.0D - leftRight) * (cacheBrightnessBottomRight & 0xff);
            int block = ((int) (blockTop * topBottom + blockBottom * (1.0D - topBottom))) & 0xff;

            point.brightness = sky << 16 | block;
            return point;
        }
    }

    public DetailedLightCache(RenderBlocks old) {
        super(old);
    }

    private static final ThreadLocal<DetailedLightCache> PER_THREAD =
            new ThreadLocal<DetailedLightCache>();

    /**
     * The light cache of the calling thread, bound to the given renderer's
     * block access. A cache is never shared between the client thread and the
     * chunk builder workers.
     */
    public static DetailedLightCache forThread(RenderBlocks renderblocks) {
        DetailedLightCache renderer = PER_THREAD.get();
        if (renderer == null) {
            renderer = new DetailedLightCache(renderblocks);
            PER_THREAD.set(renderer);
        } else {
            renderer.update(renderblocks);
        }
        return renderer;
    }

    /**
     * Starts the whole-block capture: every face that the standard renderer
     * visits is saved instead of drawn.
     */
    public void disableRender() {
        caching = true;
        facesToDraw = EnumSet.noneOf(ForgeDirection.class);
    }

    /** Ends the capture and allows every face to be drawn again. */
    public void enableRender() {
        caching = false;
        facesToDraw = EnumSet.allOf(ForgeDirection.class);
    }

    /**
     * A face whose four corners all have light 0 was given nothing usable: the
     * floor of a block that stands on the ground takes the light inside the
     * ground, and a face hidden by an opaque neighbour is not drawn at all.
     * Such a face is only ever seen from inside the block, so it takes the
     * light of the block's own position and the plain shade of its direction.
     * A face that has light keeps the values captured for the whole block.
     */
    public void useOwnLightWhereUnlit(Block block, int x, int y, int z) {
        int own = block.getMixedBrightnessForBlock(blockAccess, x, y, z);
        int multiplier = block.colorMultiplier(blockAccess, x, y, z);
        for (int face = 0; face < 6; face++) {
            RenderFaceData captured = sides[face];
            if (captured == null || captured.isUnlit()) {
                float[] colour = FaceLightFallback.colour(multiplier, face);
                sides[face] = new RenderFaceData(own, colour[0], colour[1], colour[2]);
            }
        }
    }

    /**
     * Draws only the given faces, as the bits of {@link SubBlockFaces}, until
     * the next call. The faces of a part that lie against solid matter of the
     * same block, or against an opaque neighbouring block, can never be seen.
     */
    public void drawOnly(int faces) {
        facesToDraw.clear();
        if ((faces & SubBlockFaces.XP) != 0) {
            facesToDraw.add(ForgeDirection.EAST);
        }
        if ((faces & SubBlockFaces.XN) != 0) {
            facesToDraw.add(ForgeDirection.WEST);
        }
        if ((faces & SubBlockFaces.YP) != 0) {
            facesToDraw.add(ForgeDirection.UP);
        }
        if ((faces & SubBlockFaces.YN) != 0) {
            facesToDraw.add(ForgeDirection.DOWN);
        }
        if ((faces & SubBlockFaces.ZP) != 0) {
            facesToDraw.add(ForgeDirection.SOUTH);
        }
        if ((faces & SubBlockFaces.ZN) != 0) {
            facesToDraw.add(ForgeDirection.NORTH);
        }
    }

    @Override
    public void renderFaceZNeg(Block block, double x, double y, double z, IIcon icon) {
        if (!facesToDraw.contains(ForgeDirection.NORTH)) {
            if (caching) {
                saveData(ForgeDirection.NORTH);
            }
            return;
        }
        super.renderFaceZNeg(block, x, y, z, icon);
    }

    @Override
    public void renderFaceXPos(Block block, double x, double y, double z, IIcon icon) {
        if (!facesToDraw.contains(ForgeDirection.EAST)) {
            if (caching) {
                saveData(ForgeDirection.EAST);
            }
            return;
        }
        super.renderFaceXPos(block, x, y, z, icon);
    }

    @Override
    public void renderFaceXNeg(Block block, double x, double y, double z, IIcon icon) {
        if (!facesToDraw.contains(ForgeDirection.WEST)) {
            if (caching) {
                saveData(ForgeDirection.WEST);
            }
            return;
        }
        super.renderFaceXNeg(block, x, y, z, icon);
    }

    @Override
    public void renderFaceYNeg(Block block, double x, double y, double z, IIcon icon) {
        if (!facesToDraw.contains(ForgeDirection.DOWN)) {
            if (caching) {
                saveData(ForgeDirection.DOWN);
            }
            return;
        }
        super.renderFaceYNeg(block, x, y, z, icon);
    }

    @Override
    public void renderFaceYPos(Block block, double x, double y, double z, IIcon icon) {
        if (!facesToDraw.contains(ForgeDirection.UP)) {
            if (caching) {
                saveData(ForgeDirection.UP);
            }
            return;
        }
        super.renderFaceYPos(block, x, y, z, icon);
    }

    @Override
    public void renderFaceZPos(Block block, double x, double y, double z, IIcon icon) {
        if (!facesToDraw.contains(ForgeDirection.SOUTH)) {
            if (caching) {
                saveData(ForgeDirection.SOUTH);
            }
            return;
        }
        super.renderFaceZPos(block, x, y, z, icon);
    }

    private void saveData(ForgeDirection side) {
        sides[side.ordinal()] = new RenderFaceData(this);
    }

    /**
     * Draws the cached faces of the part inside the current render bounds.
     * Each face keeps its own four corner values from the whole-block capture
     * and only interpolates them over the smaller part.
     */
    public void renderCachedBlock(Block block, int x, int y, int z, IIcon icon) {
        enableAO = Minecraft.isAmbientOcclusionEnabled();
        RenderPointData point;

        if (facesToDraw.contains(ForgeDirection.EAST)) {
            point = sides[ForgeDirection.EAST.ordinal()].getCachedValue(
                    1.0D - renderMaxY, renderMaxZ);
            colorRedTopLeft = point.r;
            colorGreenTopLeft = point.g;
            colorBlueTopLeft = point.b;
            brightnessTopLeft = point.brightness;

            point = sides[ForgeDirection.EAST.ordinal()].getCachedValue(
                    1.0D - renderMinY, renderMaxZ);
            colorRedTopRight = point.r;
            colorGreenTopRight = point.g;
            colorBlueTopRight = point.b;
            brightnessTopRight = point.brightness;

            point = sides[ForgeDirection.EAST.ordinal()].getCachedValue(
                    1.0D - renderMinY, renderMinZ);
            colorRedBottomRight = point.r;
            colorGreenBottomRight = point.g;
            colorBlueBottomRight = point.b;
            brightnessBottomRight = point.brightness;

            point = sides[ForgeDirection.EAST.ordinal()].getCachedValue(
                    1.0D - renderMaxY, renderMinZ);
            colorRedBottomLeft = point.r;
            colorGreenBottomLeft = point.g;
            colorBlueBottomLeft = point.b;
            brightnessBottomLeft = point.brightness;

            renderFaceXPos(block, x, y, z, icon);
        }

        if (facesToDraw.contains(ForgeDirection.WEST)) {
            point = sides[ForgeDirection.WEST.ordinal()].getCachedValue(
                    renderMaxY, renderMaxZ);
            colorRedTopLeft = point.r;
            colorGreenTopLeft = point.g;
            colorBlueTopLeft = point.b;
            brightnessTopLeft = point.brightness;

            point = sides[ForgeDirection.WEST.ordinal()].getCachedValue(
                    renderMaxY, renderMinZ);
            colorRedBottomLeft = point.r;
            colorGreenBottomLeft = point.g;
            colorBlueBottomLeft = point.b;
            brightnessBottomLeft = point.brightness;

            point = sides[ForgeDirection.WEST.ordinal()].getCachedValue(
                    renderMinY, renderMinZ);
            colorRedBottomRight = point.r;
            colorGreenBottomRight = point.g;
            colorBlueBottomRight = point.b;
            brightnessBottomRight = point.brightness;

            point = sides[ForgeDirection.WEST.ordinal()].getCachedValue(
                    renderMinY, renderMaxZ);
            colorRedTopRight = point.r;
            colorGreenTopRight = point.g;
            colorBlueTopRight = point.b;
            brightnessTopRight = point.brightness;

            renderFaceXNeg(block, x, y, z, icon);
        }

        if (facesToDraw.contains(ForgeDirection.SOUTH)) {
            point = sides[ForgeDirection.SOUTH.ordinal()].getCachedValue(
                    1.0D - renderMinX, renderMaxY);
            colorRedTopLeft = point.r;
            colorGreenTopLeft = point.g;
            colorBlueTopLeft = point.b;
            brightnessTopLeft = point.brightness;

            point = sides[ForgeDirection.SOUTH.ordinal()].getCachedValue(
                    1.0D - renderMinX, renderMinY);
            colorRedBottomLeft = point.r;
            colorGreenBottomLeft = point.g;
            colorBlueBottomLeft = point.b;
            brightnessBottomLeft = point.brightness;

            point = sides[ForgeDirection.SOUTH.ordinal()].getCachedValue(
                    1.0D - renderMaxX, renderMinY);
            colorRedBottomRight = point.r;
            colorGreenBottomRight = point.g;
            colorBlueBottomRight = point.b;
            brightnessBottomRight = point.brightness;

            point = sides[ForgeDirection.SOUTH.ordinal()].getCachedValue(
                    1.0D - renderMaxX, renderMaxY);
            colorRedTopRight = point.r;
            colorGreenTopRight = point.g;
            colorBlueTopRight = point.b;
            brightnessTopRight = point.brightness;

            renderFaceZPos(block, x, y, z, icon);
        }

        if (facesToDraw.contains(ForgeDirection.NORTH)) {
            point = sides[ForgeDirection.NORTH.ordinal()].getCachedValue(
                    renderMaxY, 1.0D - renderMinX);
            colorRedTopLeft = point.r;
            colorGreenTopLeft = point.g;
            colorBlueTopLeft = point.b;
            brightnessTopLeft = point.brightness;

            point = sides[ForgeDirection.NORTH.ordinal()].getCachedValue(
                    renderMaxY, 1.0D - renderMaxX);
            colorRedTopRight = point.r;
            colorGreenTopRight = point.g;
            colorBlueTopRight = point.b;
            brightnessTopRight = point.brightness;

            point = sides[ForgeDirection.NORTH.ordinal()].getCachedValue(
                    renderMinY, 1.0D - renderMaxX);
            colorRedBottomRight = point.r;
            colorGreenBottomRight = point.g;
            colorBlueBottomRight = point.b;
            brightnessBottomRight = point.brightness;

            point = sides[ForgeDirection.NORTH.ordinal()].getCachedValue(
                    renderMinY, 1.0D - renderMinX);
            colorRedBottomLeft = point.r;
            colorGreenBottomLeft = point.g;
            colorBlueBottomLeft = point.b;
            brightnessBottomLeft = point.brightness;

            renderFaceZNeg(block, x, y, z, icon);
        }

        if (facesToDraw.contains(ForgeDirection.UP)) {
            point = sides[ForgeDirection.UP.ordinal()].getCachedValue(
                    renderMaxX, renderMaxZ);
            colorRedTopLeft = point.r;
            colorGreenTopLeft = point.g;
            colorBlueTopLeft = point.b;
            brightnessTopLeft = point.brightness;

            point = sides[ForgeDirection.UP.ordinal()].getCachedValue(
                    renderMaxX, renderMinZ);
            colorRedBottomLeft = point.r;
            colorGreenBottomLeft = point.g;
            colorBlueBottomLeft = point.b;
            brightnessBottomLeft = point.brightness;

            point = sides[ForgeDirection.UP.ordinal()].getCachedValue(
                    renderMinX, renderMinZ);
            colorRedBottomRight = point.r;
            colorGreenBottomRight = point.g;
            colorBlueBottomRight = point.b;
            brightnessBottomRight = point.brightness;

            point = sides[ForgeDirection.UP.ordinal()].getCachedValue(
                    renderMinX, renderMaxZ);
            colorRedTopRight = point.r;
            colorGreenTopRight = point.g;
            colorBlueTopRight = point.b;
            brightnessTopRight = point.brightness;

            renderFaceYPos(block, x, y, z, icon);
        }

        if (facesToDraw.contains(ForgeDirection.DOWN)) {
            point = sides[ForgeDirection.DOWN.ordinal()].getCachedValue(
                    1.0D - renderMinX, renderMaxZ);
            colorRedTopLeft = point.r;
            colorGreenTopLeft = point.g;
            colorBlueTopLeft = point.b;
            brightnessTopLeft = point.brightness;

            point = sides[ForgeDirection.DOWN.ordinal()].getCachedValue(
                    1.0D - renderMinX, renderMinZ);
            colorRedBottomLeft = point.r;
            colorGreenBottomLeft = point.g;
            colorBlueBottomLeft = point.b;
            brightnessBottomLeft = point.brightness;

            point = sides[ForgeDirection.DOWN.ordinal()].getCachedValue(
                    1.0D - renderMaxX, renderMinZ);
            colorRedBottomRight = point.r;
            colorGreenBottomRight = point.g;
            colorBlueBottomRight = point.b;
            brightnessBottomRight = point.brightness;

            point = sides[ForgeDirection.DOWN.ordinal()].getCachedValue(
                    1.0D - renderMaxX, renderMaxZ);
            colorRedTopRight = point.r;
            colorGreenTopRight = point.g;
            colorBlueTopRight = point.b;
            brightnessTopRight = point.brightness;

            renderFaceYNeg(block, x, y, z, icon);
        }

        enableAO = false;
    }
}
