package com.eternal130.tfcpfix.core;

import org.junit.Assert;
import org.junit.Test;

public class BranchFaceCullingTest {
    @Test
    public void skipYNegOnlyWhenHandledAndNotUpward() {
        Assert.assertTrue(BranchFaceCulling.skipYNeg(true, -1));
        Assert.assertTrue(BranchFaceCulling.skipYNeg(true, 0));
        Assert.assertFalse(BranchFaceCulling.skipYNeg(true, 1));
        Assert.assertFalse(BranchFaceCulling.skipYNeg(false, -1));
        Assert.assertFalse(BranchFaceCulling.skipYNeg(false, 0));
        Assert.assertFalse(BranchFaceCulling.skipYNeg(false, 1));
    }

    @Test
    public void skipYPosOnlyWhenHandledAndUpward() {
        Assert.assertTrue(BranchFaceCulling.skipYPos(true, 1));
        Assert.assertFalse(BranchFaceCulling.skipYPos(true, -1));
        Assert.assertFalse(BranchFaceCulling.skipYPos(true, 0));
        Assert.assertFalse(BranchFaceCulling.skipYPos(false, 1));
    }

    @Test
    public void opaqueSourceAlwaysCovers() {
        Assert.assertTrue(BranchFaceCulling.coversEnd(true, false, false, false, false));
        Assert.assertTrue(BranchFaceCulling.coversEnd(true, true, true, true, false));
        Assert.assertTrue(BranchFaceCulling.coversEnd(true, false, true, true, false));
    }

    @Test
    public void nonBranchSourceNeverCovers() {
        Assert.assertFalse(BranchFaceCulling.coversEnd(false, false, false, false, true));
        Assert.assertFalse(BranchFaceCulling.coversEnd(false, false, true, false, true));
    }

    @Test
    public void thinnerSourceNeverCovers() {
        Assert.assertTrue(BranchFaceCulling.coversEnd(false, true, true, false, true));
        Assert.assertTrue(BranchFaceCulling.coversEnd(false, true, true, true, true));
        Assert.assertFalse(BranchFaceCulling.coversEnd(false, true, false, true, true));
        Assert.assertTrue(BranchFaceCulling.coversEnd(false, true, false, false, true));
    }

    @Test
    public void mismatchedDirectionOrMetadataDoesNotCover() {
        Assert.assertFalse(BranchFaceCulling.coversEnd(false, true, true, false, false));
        Assert.assertFalse(BranchFaceCulling.coversEnd(false, true, false, false, false));
    }
}
