package com.eternal130.tfcpfix.core;

import org.junit.Assert;
import org.junit.Test;

public class LeafCullTest {
    @Test
    public void onlyFastSameOpaqueLeavesCull() {
        Assert.assertTrue(LeafCull.shouldCull(false, true, true, true));
        Assert.assertFalse(LeafCull.shouldCull(true, true, true, true));
        Assert.assertFalse(LeafCull.shouldCull(false, false, true, true));
        Assert.assertFalse(LeafCull.shouldCull(false, true, false, true));
        Assert.assertFalse(LeafCull.shouldCull(false, true, true, false));
    }

    @Test
    public void joshuaIsNotTreatedAsOpaque() {
        String[] woods = {"Oak", "Joshua", "Yew"};
        Assert.assertTrue(LeafCull.fastTextureIsOpaque(woods, 0, new String[]{"Joshua"}));
        Assert.assertFalse(LeafCull.fastTextureIsOpaque(woods, 1, new String[]{"Joshua"}));
        Assert.assertTrue(LeafCull.fastTextureIsOpaque(woods, 99, new String[]{"Joshua"}));
    }

    @Test
    public void outOfRangeMetadataFallsBackToZero() {
        String[] woods = {"Oak", "Joshua"};
        String[] holes = {"Joshua"};
        Assert.assertTrue(LeafCull.fastTextureIsOpaque(woods, -1, holes));
        Assert.assertTrue(LeafCull.fastTextureIsOpaque(woods, Integer.MIN_VALUE, holes));
        Assert.assertTrue(LeafCull.fastTextureIsOpaque(woods, Integer.MAX_VALUE, holes));
    }

    @Test
    public void noHoleListMeansEveryTextureIsOpaque() {
        Assert.assertTrue(LeafCull.fastTextureIsOpaque(new String[]{"Oak", "Joshua"}, 1, new String[0]));
    }
}
