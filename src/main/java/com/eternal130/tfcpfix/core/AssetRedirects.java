package com.eternal130.tfcpfix.core;

/**
 * Rewrites the asset names TFC renamed between releases so that requests for
 * the old names still resolve.
 *
 * <p>Both helpers are deliberately exact-match only: any name they do not know
 * about is returned unchanged, and {@code null} stays {@code null}.
 */
public final class AssetRedirects {
    private static final String COCONUT_SHELL = "terrafirmacraftplus:coconutShell";
    private static final String GLASS = "terrafirmacraftplus:Glass";

    private static final String CLOTHING_PREFIX = "textures/items/armor/clothing/";
    private static final String FLAT_FUR_SCRAP = CLOTHING_PREFIX + "Flat Fur Scrap.png";
    private static final String FLAT_BEAR_FUR_SCRAP = CLOTHING_PREFIX + "Flat Bear Fur Scrap.png";
    private static final String FLAT_WOLF_FUR_SCRAP = CLOTHING_PREFIX + "Flat Wolf Fur Scrap.png";

    private AssetRedirects() {
    }

    public static String iconName(String requested) {
        if (COCONUT_SHELL.equals(requested)) {
            return "terrafirmacraftplus:CoconutShell";
        }
        if (GLASS.equals(requested)) {
            return "terrafirmacraftplus:Solid Glass";
        }
        return requested;
    }

    public static String patternPath(String path) {
        if (FLAT_FUR_SCRAP.equals(path)) {
            return CLOTHING_PREFIX + "Flat Fur.png";
        }
        if (FLAT_BEAR_FUR_SCRAP.equals(path)) {
            return CLOTHING_PREFIX + "Flat Bear Fur.png";
        }
        if (FLAT_WOLF_FUR_SCRAP.equals(path)) {
            return CLOTHING_PREFIX + "Flat Wolf Fur.png";
        }
        return path;
    }
}
