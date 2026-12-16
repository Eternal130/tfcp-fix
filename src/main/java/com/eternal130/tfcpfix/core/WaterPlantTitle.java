package com.eternal130.tfcpfix.core;

/** Selects the translated name TFC's WAILA water-plant head uses. */
public final class WaterPlantTitle {
    public static final String CAT_TAILS_KEY = "tile.Flora.Cat Tails.name";
    public static final String POND_WEED_KEY = "tile.Flora.Pond Weed.name";

    private WaterPlantTitle() {
    }

    public static String languageKey(boolean freshWater, boolean airTwoAbove) {
        if (!freshWater) {
            return null;
        }
        return airTwoAbove ? CAT_TAILS_KEY : POND_WEED_KEY;
    }
}
