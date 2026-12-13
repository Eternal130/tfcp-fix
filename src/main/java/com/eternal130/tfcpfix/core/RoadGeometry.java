package com.eternal130.tfcpfix.core;

/**
 * Pure geometry helpers for road rendering, kept out of the client-only
 * renderer so the tests can exercise every material/height combination.
 */
public final class RoadGeometry {
    private RoadGeometry() {
    }

    /**
     * Height of the top face the road renderer draws for this road state. 0
     * when the road has no dirt layer and therefore draws nothing. Must match
     * the stacked dirt/gravel/mortar/stone boxes in the renderer.
     */
    public static float top(int dirtId, int gravelId, int stoneId, float height, boolean mortar) {
        if (height != 1f) {
            // The renderer draws nothing without the bottom dirt layer.
            if (dirtId < 0) {
                return 0f;
            }
            // A half-height stone road collapses to one stone box; a mortar
            // stack scales 0.85 of its 0.9 full-height thickness; dirt/gravel
            // scales to height - 0.1.
            boolean stoneLayer = gravelId != -1 && mortar && stoneId != -1;
            if (stoneLayer) {
                return height;
            }
            if (gravelId != -1 && mortar) {
                return 0.85f * (height - 0.1f) / 0.9f;
            }
            return height - 0.1f;
        }
        // The final +0.1 applies whenever gravel and stone are both present,
        // even without mortar. With dirt the cap sits on the 0.9 dirt/gravel
        // stack; without dirt it is a 0.1 floating cap.
        if (gravelId != -1 && stoneId != -1) {
            return dirtId < 0 ? 0.1f : 1f;
        }
        if (dirtId < 0) {
            return 0f;
        }
        if (gravelId == -1) {
            return 0.9f;
        }
        if (!mortar) {
            return 0.9f;
        }
        return 0.85f;
    }
}
