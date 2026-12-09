package com.eternal130.tfcpfix.core;

/**
 * Pure face-shading maths shared by the quern and bellows TESRs. The values
 * mirror the shading that RenderBlocks gives the six cube faces, so geometry
 * drawn outside RenderBlocks does not inherit the previous renderer's colour.
 */
public final class TesrShade {
    public static final float SHADE_TOP = 1.0F;
    public static final float SHADE_Z = 0.8F;
    public static final float SHADE_X = 0.6F;
    public static final float SHADE_BOTTOM = 0.5F;

    private static final float FLAT_EPSILON = 1.0E-4F;

    private TesrShade() {}

    /**
     * Returns the RenderBlocks shade for a horizontal normal. The axis-aligned
     * cases stay at 0.6/0.8; everything else is interpolated by the relative
     * size of the X and Z components so round stones do not pop between them.
     */
    public static float shadeForXZ(float normalX, float normalZ) {
        float x = Math.abs(normalX);
        float z = Math.abs(normalZ);
        if (x + z < FLAT_EPSILON) {
            return SHADE_TOP;
        }
        return SHADE_X + (SHADE_Z - SHADE_X) * (z / (x + z));
    }

    /**
     * Returns the outward unit normal of the handle face between two points of
     * the rotating segment, using the segment midpoint relative to the centre.
     * A segment whose midpoint sits on the centre has no outward direction and
     * returns the zero vector.
     */
    public static float[] handleNormal(double xA, double zA, double xB, double zB, double center) {
        double normalX = (xA + xB) * 0.5D - center;
        double normalZ = (zA + zB) * 0.5D - center;
        double length = Math.sqrt(normalX * normalX + normalZ * normalZ);
        if (length < 1.0E-4D) {
            return new float[] {0.0F, 0.0F, 0.0F};
        }
        return new float[] {(float) (normalX / length), 0.0F, (float) (normalZ / length)};
    }
}
