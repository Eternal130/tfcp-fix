package com.eternal130.tfcpfix.core;

/**
 * The short window after a road edit during which the tile entity still sends
 * a normal per-block description packet. Outside it the per-chunk batch
 * packet is the data source for existing roads.
 */
public final class RoadSyncWindow {
    public static final long SYNC_WINDOW_TICKS = 20L;

    private RoadSyncWindow() {
    }

    public static boolean isOpen(long now, long lastSync) {
        return now - lastSync <= SYNC_WINDOW_TICKS;
    }
}
