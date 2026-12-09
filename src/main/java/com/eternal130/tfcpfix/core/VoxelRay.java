package com.eternal130.tfcpfix.core;

/**
 * Decides which voxels of an 8x8x8 carved block a segment can touch. A
 * detailed block's ray trace runs its exact per-voxel test only on the voxels
 * admitted here, so this test must admit every voxel that the exact test
 * could hit. It is a segment against the closed box of a voxel with slack,
 * never stricter than an exact closed-slab intersection.
 */
public final class VoxelRay {
    /**
     * Slack, both as a share of the segment along a moving axis and as a
     * distance along a still one. It covers the rounding of a point computed
     * for a segment a few dozen blocks long, along its slowest moving axis.
     */
    private static final double SLACK = 1e-7;

    /** An axis along which the segment moves less than this counts as still. */
    private static final double STILL = 1e-6;

    private VoxelRay() {
    }

    /**
     * True when the segment from (ox, oy, oz) to (ox + dx, oy + dy, oz + dz),
     * in block-local coordinates, touches the closed box of voxel (x, y, z).
     * An axis the segment barely moves along is judged by distance: the whole
     * stretch has to lie outside the voxel's range on it, by more than the
     * slack.
     */
    public static boolean touches(int x, int y, int z, double ox, double oy, double oz,
            double dx, double dy, double dz) {
        double lo = 0.0d;
        double hi = 1.0d;
        double min = x * 0.125d;
        double t;
        if (Math.abs(dx) < STILL) {
            if (beside(ox, ox + dx, min)) {
                return false;
            }
        } else {
            double t1 = (min - ox) / dx;
            double t2 = (min + 0.125d - ox) / dx;
            if (t1 > t2) {
                t = t1;
                t1 = t2;
                t2 = t;
            }
            lo = Math.max(lo, t1);
            hi = Math.min(hi, t2);
        }
        min = y * 0.125d;
        if (Math.abs(dy) < STILL) {
            if (beside(oy, oy + dy, min)) {
                return false;
            }
        } else {
            double t1 = (min - oy) / dy;
            double t2 = (min + 0.125d - oy) / dy;
            if (t1 > t2) {
                t = t1;
                t1 = t2;
                t2 = t;
            }
            lo = Math.max(lo, t1);
            hi = Math.min(hi, t2);
        }
        min = z * 0.125d;
        if (Math.abs(dz) < STILL) {
            if (beside(oz, oz + dz, min)) {
                return false;
            }
        } else {
            double t1 = (min - oz) / dz;
            double t2 = (min + 0.125d - oz) / dz;
            if (t1 > t2) {
                t = t1;
                t1 = t2;
                t2 = t;
            }
            lo = Math.max(lo, t1);
            hi = Math.min(hi, t2);
        }
        return lo <= hi + SLACK;
    }

    /**
     * True when the whole stretch from one coordinate to the other lies more
     * than the slack outside the voxel's range, which starts at min and is
     * one voxel wide.
     */
    private static boolean beside(double from, double to, double min) {
        return (from < to ? from : to) > min + 0.125d + SLACK
                || (from < to ? to : from) < min - SLACK;
    }
}
