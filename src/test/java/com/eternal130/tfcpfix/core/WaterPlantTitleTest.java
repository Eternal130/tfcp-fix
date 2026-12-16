package com.eternal130.tfcpfix.core;

import org.junit.Assert;
import org.junit.Test;

public class WaterPlantTitleTest {
    @Test
    public void freshShallowWaterUsesTheCattailsName() {
        Assert.assertEquals("tile.Flora.Cat Tails.name",
                WaterPlantTitle.languageKey(true, true));
    }

    @Test
    public void freshDeeperWaterUsesThePondWeedName() {
        Assert.assertEquals("tile.Flora.Pond Weed.name",
                WaterPlantTitle.languageKey(true, false));
    }

    @Test
    public void saltWaterKeepsTheDefaultSeagrassName() {
        Assert.assertNull(WaterPlantTitle.languageKey(false, true));
        Assert.assertNull(WaterPlantTitle.languageKey(false, false));
    }
}
