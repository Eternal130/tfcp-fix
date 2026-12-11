package com.eternal130.tfcpfix.core;

import com.dunk.tfc.api.Enums.EnumFuelMaterial;

/**
 * Maps the global wood index used by TFC's tree and fuel code onto the fuel
 * material TFC uses for that wood. The table follows the {@code Global.WOOD_ALL}
 * order, so the entries at 27 and above are the extra wood types appended after
 * the original set.
 *
 * <p>An index outside the table has no wood, so the helper returns the cheapest
 * neutral wood material, {@link EnumFuelMaterial#ASPEN}.
 */
public final class WoodFuel {
    private static final EnumFuelMaterial[] WOODS = new EnumFuelMaterial[] {
        EnumFuelMaterial.OAK, EnumFuelMaterial.ASPEN, EnumFuelMaterial.BIRCH, EnumFuelMaterial.CHESTNUT,
        EnumFuelMaterial.DOUGLASFIR, EnumFuelMaterial.HICKORY, EnumFuelMaterial.MAPLE, EnumFuelMaterial.ASH,
        EnumFuelMaterial.PINE, EnumFuelMaterial.REDWOOD, EnumFuelMaterial.SPRUCE, EnumFuelMaterial.SYCAMORE,
        EnumFuelMaterial.WHITECEDAR, EnumFuelMaterial.WHITEELM, EnumFuelMaterial.WILLOW, EnumFuelMaterial.KAPOK,
        EnumFuelMaterial.ACACIA, EnumFuelMaterial.PALM, EnumFuelMaterial.EBONY, EnumFuelMaterial.FEVER,
        EnumFuelMaterial.BAOBAB, EnumFuelMaterial.LIMBA, EnumFuelMaterial.MAHOGANY, EnumFuelMaterial.TEAK,
        EnumFuelMaterial.BAMBOO, EnumFuelMaterial.GINGKO, EnumFuelMaterial.FRUITWOOD, EnumFuelMaterial.MAHOGANY,
        EnumFuelMaterial.ACACIA, EnumFuelMaterial.KAPOK, EnumFuelMaterial.TEAK, EnumFuelMaterial.PALM,
        EnumFuelMaterial.DOUGLASFIR
    };

    private WoodFuel() {
    }

    public static EnumFuelMaterial forWood(int woodIndex) {
        if (woodIndex < 0 || woodIndex >= WOODS.length) {
            return EnumFuelMaterial.ASPEN;
        }
        return WOODS[woodIndex];
    }
}
