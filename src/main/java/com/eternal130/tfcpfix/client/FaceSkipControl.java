package com.eternal130.tfcpfix.client;

/**
 * Render-time switch for the two vertical faces of a rotated branch segment.
 * The branch renderer sets it on one renderer instance for a single draw call
 * and clears it immediately afterwards.
 */
public interface FaceSkipControl {
    /**
     * Sets which vertical faces the next draw must skip.
     *
     * @param yNeg true to skip the -Y face
     * @param yPos true to skip the +Y face
     */
    void setSkipFaces(boolean yNeg, boolean yPos);
}
