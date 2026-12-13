package com.eternal130.tfcpfix.core;

/**
 * Implemented by the road tile-entity Mixin so the edit call sites and the
 * description-packet window share one piece of state without adding a public
 * class to TFC+.
 */
public interface RoadSyncAccess {
    /**
     * Queues the normal update for this road. The server also opens the short
     * window during which a per-block description packet is sent.
     */
    void tfcpfix$sync();

    /**
     * True while the short edit window is open. Chunk-watch synchronization
     * uses the per-chunk batch packet instead.
     */
    boolean tfcpfix$isSyncWindowOpen();
}
