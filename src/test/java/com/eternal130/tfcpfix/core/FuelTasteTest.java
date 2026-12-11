package com.eternal130.tfcpfix.core;

import com.dunk.tfc.api.Enums.EnumFuelMaterial;
import org.junit.Assert;
import org.junit.Test;

public class FuelTasteTest {
    @Test
    public void profileFollowsTheFuelTasteTables() {
        Assert.assertArrayEquals(EnumFuelMaterial.ASH.tasteProfile, FuelTaste.profile(0));
        Assert.assertArrayEquals(EnumFuelMaterial.OAK.tasteProfile, FuelTaste.profile(7));
        Assert.assertArrayEquals(EnumFuelMaterial.MAHOGANY.tasteProfile, FuelTaste.profile(24));
        Assert.assertArrayEquals(EnumFuelMaterial.STICKBUNDLE.tasteProfile, FuelTaste.profile(31));
        Assert.assertArrayEquals(EnumFuelMaterial.MAHOGANY.tasteProfile, FuelTaste.profile(32));
        Assert.assertArrayEquals(EnumFuelMaterial.ACACIA.tasteProfile, FuelTaste.profile(33));
        Assert.assertArrayEquals(EnumFuelMaterial.KAPOK.tasteProfile, FuelTaste.profile(34));
        Assert.assertArrayEquals(EnumFuelMaterial.TEAK.tasteProfile, FuelTaste.profile(35));
        Assert.assertArrayEquals(EnumFuelMaterial.PALM.tasteProfile, FuelTaste.profile(36));
        Assert.assertArrayEquals(EnumFuelMaterial.DOUGLASFIR.tasteProfile, FuelTaste.profile(37));
        Assert.assertArrayEquals(new int[] { 0, 0, 0, 0, 0 }, FuelTaste.profile(38));
        Assert.assertArrayEquals(new int[] { 0, 0, 0, 0, 0 }, FuelTaste.profile(-1));
    }
}
