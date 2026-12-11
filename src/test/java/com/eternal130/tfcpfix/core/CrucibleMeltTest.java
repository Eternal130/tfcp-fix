package com.eternal130.tfcpfix.core;

import org.junit.Assert;
import org.junit.Test;

public class CrucibleMeltTest {
    @Test
    public void resolvePrefersCookableThenSmeltableThenNothing() {
        Assert.assertEquals(500.0F, CrucibleMelt.resolve(500.0F, false, 1000.0F), 0.0F);
        Assert.assertEquals(1085.0F, CrucibleMelt.resolve(-1.0F, true, 1085.0F), 0.0F);
        Assert.assertEquals(-1.0F, CrucibleMelt.resolve(-1.0F, false, 1085.0F), 0.0F);
        Assert.assertEquals(-1.0F, CrucibleMelt.resolve(-1.0F, true, 0.0F), 0.0F);
    }
}
