package com.eternal130.tfcpfix.core;

/**
 * Face-culling rules for branch segments. The chain box of a branch runs from
 * its centre to its source block's centre, so the face toward the source lies
 * in the source block's centre plane. That face and the matching face of the
 * small nub can be skipped when the source's own geometry covers the plane.
 *
 * <p>This class names no Minecraft class so the standalone checks can call it.
 */
public final class BranchFaceCulling {
    private BranchFaceCulling() {
    }

    /**
     * The chain box extends toward -Y for every branch direction except the
     * upward diagonal, whose box extends toward +Y instead.
     */
    public static boolean skipYNeg(boolean handled, int sourceY) {
        return handled && sourceY != 1;
    }

    /**
     * The upward diagonal is the only chain whose box extends toward +Y.
     */
    public static boolean skipYPos(boolean handled, int sourceY) {
        return handled && sourceY == 1;
    }

    /**
     * Whether the source block covers the end face of this branch. An opaque
     * source always covers it. A branch source covers only when it is the same
     * kind of branch and points the same way, and when it is not thinner: a
     * normal branch covers an end block's face, while an end block is drawn at
     * half width and never covers a normal block's face.
     *
     * @param sourceOpaque          the source is a full opaque cube
     * @param sourceIsSameBranch    same class and block number as this branch
     * @param targetIsEnd           this branch is an end block
     * @param sourceIsEnd           the source branch is an end block
     * @param sameDirectionAndMeta  same source direction and same metadata
     */
    public static boolean coversEnd(boolean sourceOpaque, boolean sourceIsSameBranch,
            boolean targetIsEnd, boolean sourceIsEnd, boolean sameDirectionAndMeta) {
        return sourceOpaque
                || (sourceIsSameBranch && (targetIsEnd || !sourceIsEnd) && sameDirectionAndMeta);
    }
}
