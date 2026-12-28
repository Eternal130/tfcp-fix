package com.eternal130.tfcpfix.client;

import net.minecraft.init.Blocks;

import org.junit.Assert;
import org.junit.Test;

public class WaterMaterialCompatTest {
    @Test
    public void missingIrisDegradesQuietly() {
        Assert.assertFalse(WaterMaterialCompat.begin(null, 0));
        Assert.assertFalse(WaterMaterialCompat.begin(Blocks.stone, 0));
        WaterMaterialCompat.end();
        WaterMaterialCompat.end();
    }
}
