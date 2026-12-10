package com.eternal130.tfcpfix.core;

import org.junit.Assert;
import org.junit.Test;

public class DrinkSipsTest {
    @Test
    public void partDrinkSipsComeFromTheRemainingDurability() {
        Assert.assertEquals(100, DrinkSips.sips(100, 0, -1, true, 1000f));
        Assert.assertEquals(40, DrinkSips.sips(100, 60, -1, true, 1000f));
    }

    @Test
    public void partDrinkSipsAreCappedAtTheRequestedAndRemainingSips() {
        Assert.assertEquals(3, DrinkSips.sips(100, 95, 3, true, 1000f));
        Assert.assertEquals(5, DrinkSips.sips(100, 95, 30, true, 1000f));
    }

    @Test
    public void nonPartDrinksAlwaysConsumeTheWholeVolume() {
        Assert.assertEquals(20, DrinkSips.sips(100, 0, -1, false, 1000f));
        Assert.assertEquals(20, DrinkSips.sips(100, 60, 3, false, 1000f));
    }

    @Test
    public void alcoholCapIsTheSmallerOfTheAlcoholLimitAndTheBottle() {
        Assert.assertEquals(5, DrinkSips.cap(0.4f, 1000f));
        Assert.assertEquals(15, DrinkSips.cap(0.13f, 1000f));
        Assert.assertEquals(20, DrinkSips.cap(0.000001f, 1000f));
    }

    @Test
    public void zeroAndNegativeInputsConsumeNoSips() {
        Assert.assertEquals(0, DrinkSips.sips(0, 0, -1, true, 1000f));
        Assert.assertEquals(0, DrinkSips.sips(-10, 0, -1, true, 1000f));
        Assert.assertEquals(0, DrinkSips.sips(100, 100, -1, true, 1000f));
        Assert.assertEquals(0, DrinkSips.sips(100, 120, -1, true, 1000f));
        Assert.assertEquals(0, DrinkSips.sips(100, 0, -2, true, 1000f));
        Assert.assertEquals(0, DrinkSips.sips(100, 0, 3, false, 0f));
        Assert.assertEquals(0, DrinkSips.sips(100, 0, 3, false, -50f));
        Assert.assertEquals(0, DrinkSips.cap(0.4f, 0f));
        Assert.assertEquals(0, DrinkSips.cap(0.4f, -100f));
    }

    @Test
    public void nonPositiveAlcoholKeepsTheWholeBottleAllowed() {
        Assert.assertEquals(20, DrinkSips.cap(0f, 1000f));
        Assert.assertEquals(20, DrinkSips.cap(-0.4f, 1000f));
    }
}
