package com.eternal130.tfcpfix.client;

import java.awt.image.BufferedImage;
import java.awt.image.WritableRaster;

/**
 * Rebuilds the clothing-canvas opacity grid from the decoded image when the
 * indexed-color read produced no opaque pixels. The grid uses the same
 * {@code alpha[x][y]} layout as the canvas reader and marks only fully opaque
 * pixels, matching the original alpha rule.
 */
public final class CanvasAlpha {
    private CanvasAlpha() {}

    /**
     * Returns a grid rebuilt from the image's real alpha channel when
     * {@code alpha} is all transparent. A null grid stays null, and an image
     * that is null or empty leaves the supplied grid unchanged.
     */
    public static boolean[][] fixedAlpha(boolean[][] alpha, BufferedImage image) {
        if (alpha == null || image == null) {
            return alpha;
        }
        WritableRaster raster = image.getRaster();
        int width = raster.getWidth();
        int height = raster.getHeight();
        if (width <= 0 || height <= 0 || !isAllTransparent(alpha)) {
            return alpha;
        }
        int minX = raster.getMinX();
        int minY = raster.getMinY();
        boolean[][] fixed = new boolean[alpha.length][];
        for (int x = 0; x < alpha.length; x++) {
            int cells = alpha[x] == null ? 0 : alpha[x].length;
            boolean[] column = new boolean[cells];
            if (x < width) {
                for (int y = 0; y < cells && y < height; y++) {
                    column[y] = (image.getRGB(minX + x, minY + y) >>> 24) == 0xFF;
                }
            }
            fixed[x] = column;
        }
        return fixed;
    }

    private static boolean isAllTransparent(boolean[][] alpha) {
        for (boolean[] column : alpha) {
            if (column != null) {
                for (boolean opaque : column) {
                    if (opaque) {
                        return false;
                    }
                }
            }
        }
        return true;
    }
}
