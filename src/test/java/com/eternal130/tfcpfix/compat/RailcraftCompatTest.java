package com.eternal130.tfcpfix.compat;

import net.minecraft.init.Blocks;

import org.junit.Assert;
import org.junit.Test;

public class RailcraftCompatTest {
    @Test
    public void absentRailcraftBlocksAreNotHiddenHeatBlocks() {
        Assert.assertFalse(RailcraftCompat.isHiddenHeatBlock(null));
        Assert.assertFalse(RailcraftCompat.isHiddenHeatBlock(Blocks.stone));
    }
}
