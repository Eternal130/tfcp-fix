package com.eternal130.tfcpfix.core;

import org.junit.Assert;
import org.junit.Test;

public class MetalUnitMathTest {
    @Test
    public void unitsMatchTheReferenceMoldRows() {
        Assert.assertEquals(100, MetalUnitMath.units(0, 0, 1, 100, false));
        Assert.assertEquals(100, MetalUnitMath.units(1, 0, 1, 100, true)); // hot row -> full
        Assert.assertEquals(99, MetalUnitMath.units(1, 0, 1, 100, false)); // cold 99 stays 99
        Assert.assertEquals(0, MetalUnitMath.units(100, 0, 1, 100, false)); // empty
        Assert.assertEquals(0, MetalUnitMath.units(120, 0, 1, 100, false)); // clamp
    }

    @Test
    public void unitsUseBaseDamageAndCounter() {
        // A ceramic mold's rows start at damage 2; counter 1 is one damage per unit.
        Assert.assertEquals(100, MetalUnitMath.units(2, 2, 1, 100, false));
        Assert.assertEquals(99, MetalUnitMath.units(3, 2, 1, 100, false));
        Assert.assertEquals(100, MetalUnitMath.units(3, 2, 1, 100, true));
        Assert.assertEquals(0, MetalUnitMath.units(102, 2, 1, 100, false));
        // A sheet mold uses counter 5 and maxUnits 200.
        Assert.assertEquals(200, MetalUnitMath.units(2, 2, 5, 200, false));
        Assert.assertEquals(199, MetalUnitMath.units(7, 2, 5, 200, false));
        Assert.assertEquals(0, MetalUnitMath.units(1002, 2, 5, 200, false));
    }

    @Test
    public void hotFullOnlyShiftsItsOwnRow() {
        Assert.assertEquals(100, MetalUnitMath.units(1, 0, 1, 100, true));
        Assert.assertEquals(98, MetalUnitMath.units(2, 0, 1, 100, true));
        Assert.assertEquals(98, MetalUnitMath.units(2, 0, 1, 100, false));
    }

    @Test
    public void damageBelowTheBaseHasNoUnits() {
        Assert.assertEquals(0, MetalUnitMath.units(0, 2, 1, 100, false));
        Assert.assertEquals(0, MetalUnitMath.units(0, 2, 1, 100, true));
    }

    @Test
    public void maxDamageLeavesRoomForEveryMetalIndex() {
        Assert.assertEquals(201, MetalUnitMath.maxDamage(0, 2, 100));
        Assert.assertEquals(102, MetalUnitMath.maxDamage(2, 1, 100));
        Assert.assertEquals(100, MetalUnitMath.maxDamage(0, 1, 100));
    }

    @Test
    public void emptyDamageIsTheCanonicalZeroUnitRow() {
        Assert.assertEquals(200, MetalUnitMath.emptyDamage(0, 2, 100, 0));
        Assert.assertEquals(206, MetalUnitMath.emptyDamage(5, 2, 100, 1));
        Assert.assertEquals(102, MetalUnitMath.emptyDamage(2, 1, 100, 0));
    }

    @Test
    public void addedUnitsNeverExceedsFreeSpaceOrGoesNegative() {
        Assert.assertEquals(2, MetalUnitMath.addedUnits(2, 0, 1, 100, false, 3)); // only 2 free
        Assert.assertEquals(3, MetalUnitMath.addedUnits(100, 0, 1, 100, false, 3));
        Assert.assertEquals(0, MetalUnitMath.addedUnits(0, 0, 1, 100, false, 3));
        Assert.assertEquals(0, MetalUnitMath.addedUnits(1, 0, 1, 100, true, 3));
        Assert.assertEquals(0, MetalUnitMath.addedUnits(100, 0, 1, 100, false, -3));
    }

    @Test
    public void damageAfterAddRemovesOneRowPerUnit() {
        Assert.assertEquals(98, MetalUnitMath.damageAfterAdd(100, 1, 2));
        Assert.assertEquals(0, MetalUnitMath.damageAfterAdd(2, 1, 2));
    }

    @Test
    public void hotRowCoversOnlyTheRowAboveTheColdFullRow() {
        Assert.assertTrue(MetalUnitMath.isHotRow(1, 0, 1));
        Assert.assertFalse(MetalUnitMath.isHotRow(0, 0, 1));
        Assert.assertFalse(MetalUnitMath.isHotRow(2, 0, 1));
        Assert.assertTrue(MetalUnitMath.isHotRow(7, 2, 5));
        Assert.assertFalse(MetalUnitMath.isHotRow(6, 2, 5));
        Assert.assertFalse(MetalUnitMath.isHotRow(12, 2, 5));
    }
}
