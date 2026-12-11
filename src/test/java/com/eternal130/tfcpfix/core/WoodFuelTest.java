package com.eternal130.tfcpfix.core;

import com.dunk.tfc.api.Enums.EnumFuelMaterial;
import org.junit.Assert;
import org.junit.Test;

public class WoodFuelTest {
    @Test
    public void forWoodFollowsTheGlobalWoodOrder() {
        Assert.assertEquals(EnumFuelMaterial.OAK, WoodFuel.forWood(0));
        Assert.assertEquals(EnumFuelMaterial.ASH, WoodFuel.forWood(7));
        Assert.assertEquals(EnumFuelMaterial.MAHOGANY, WoodFuel.forWood(27));
        Assert.assertEquals(EnumFuelMaterial.ACACIA, WoodFuel.forWood(28));
        Assert.assertEquals(EnumFuelMaterial.KAPOK, WoodFuel.forWood(29));
        Assert.assertEquals(EnumFuelMaterial.TEAK, WoodFuel.forWood(30));
        Assert.assertEquals(EnumFuelMaterial.PALM, WoodFuel.forWood(31));
        Assert.assertEquals(EnumFuelMaterial.DOUGLASFIR, WoodFuel.forWood(32));
        Assert.assertEquals(EnumFuelMaterial.ASPEN, WoodFuel.forWood(-1));
        Assert.assertEquals(EnumFuelMaterial.ASPEN, WoodFuel.forWood(33));
    }
}
