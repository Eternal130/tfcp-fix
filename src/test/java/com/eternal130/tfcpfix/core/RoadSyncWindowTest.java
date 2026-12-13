package com.eternal130.tfcpfix.core;

import org.junit.Assert;
import org.junit.Test;

/**
 * Pins the short edit window during which a road still sends a normal S35
 * description packet. Outside it the per-chunk batch packet is the only
 * data source for existing roads.
 */
public class RoadSyncWindowTest {
    @Test
    public void sameTickEditIsOpen() {
        Assert.assertTrue(RoadSyncWindow.isOpen(0, 0));
    }

    @Test
    public void lastTickOfTheWindowIsOpen() {
        Assert.assertTrue(RoadSyncWindow.isOpen(RoadSyncWindow.SYNC_WINDOW_TICKS, 0));
    }

    @Test
    public void firstTickAfterTheWindowIsClosed() {
        Assert.assertFalse(RoadSyncWindow.isOpen(RoadSyncWindow.SYNC_WINDOW_TICKS + 1, 0));
    }

    @Test
    public void neverEditedRoadIsClosed() {
        Assert.assertFalse(RoadSyncWindow.isOpen(0, -1000));
    }

    @Test
    public void windowConstantMatchesTheServerWindow() {
        Assert.assertEquals(20, RoadSyncWindow.SYNC_WINDOW_TICKS);
    }
}
