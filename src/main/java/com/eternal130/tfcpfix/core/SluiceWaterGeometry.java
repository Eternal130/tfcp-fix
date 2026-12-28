package com.eternal130.tfcpfix.core;

/**
 * The sluice water film is one continuous slope across the head and foot
 * blocks: 1.0 down to 0.5 in the head, then 0.5 down to 0.0 in the foot.
 * A small clearance keeps the film above the wooden ribs.
 */
public final class SluiceWaterGeometry {
    public static final float CLEARANCE = 0.03125F;

    /** Horizontal unit vector of the flow direction, index is meta & 3. */
    private static final float[] FLOW_X = {0F, -1F, 0F, 1F};
    private static final float[] FLOW_Z = {1F, 0F, -1F, 0F};

    private SluiceWaterGeometry() {
    }

    public static boolean isFlowing(int meta) {
        return (meta & 4) != 0;
    }

    public static boolean isFoot(int meta) {
        return (meta & 8) != 0;
    }

    public static int direction(int meta) {
        return meta & 3;
    }

    public static float highY(boolean foot) {
        return (foot ? 0.5F : 1.0F) + CLEARANCE;
    }

    public static float lowY(boolean foot) {
        return (foot ? 0.0F : 0.5F) + CLEARANCE;
    }

    /**
     * Writes the four local corners of the film as x, y, z triples into
     * {@code out}. The order is low/-width, low/+width, high/+width,
     * high/-width, which gives an upward-facing normal tilted downstream.
     */
    public static void topCorners(int meta, float[] out) {
        int dir = meta & 3;
        boolean foot = (meta & 8) != 0;
        float fx = FLOW_X[dir];
        float fz = FLOW_Z[dir];
        float px = fz;
        float pz = -fx;
        float low = lowY(foot);
        float high = highY(foot);

        set(out, 0, 0.5F + 0.5F * fx - 0.5F * px, low, 0.5F + 0.5F * fz - 0.5F * pz);
        set(out, 3, 0.5F + 0.5F * fx + 0.5F * px, low, 0.5F + 0.5F * fz + 0.5F * pz);
        set(out, 6, 0.5F - 0.5F * fx + 0.5F * px, high, 0.5F - 0.5F * fz + 0.5F * pz);
        set(out, 9, 0.5F - 0.5F * fx - 0.5F * px, high, 0.5F - 0.5F * fz - 0.5F * pz);
    }

    public static boolean drawsWood(int worldRenderPass) {
        return worldRenderPass != 1;
    }

    public static boolean drawsWater(int worldRenderPass) {
        return worldRenderPass != 0;
    }

    /**
     * Only direct renders outside the world pass pipeline may need to turn on
     * blending themselves. During chunk meshing the render pass display list
     * records GL state, so the real pass 0/1 pipeline must stay untouched.
     */
    public static boolean needsBlendFallback(int worldRenderPass, boolean blendEnabled) {
        return !blendEnabled && worldRenderPass != 0 && worldRenderPass != 1;
    }

    private static void set(float[] out, int offset, float x, float y, float z) {
        out[offset] = x;
        out[offset + 1] = y;
        out[offset + 2] = z;
    }
}
