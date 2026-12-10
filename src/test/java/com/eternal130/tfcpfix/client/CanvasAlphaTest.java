package com.eternal130.tfcpfix.client;

import org.junit.Assert;
import org.junit.Test;

import java.awt.Transparency;
import java.awt.color.ColorSpace;
import java.awt.image.BufferedImage;
import java.awt.image.ComponentColorModel;
import java.awt.image.DataBuffer;
import java.awt.image.IndexColorModel;
import java.awt.image.WritableRaster;

public class CanvasAlphaTest {
    private static final int WIDTH = 4;
    private static final int HEIGHT = 3;

    @Test
    public void indexedImageWithTransparentPaletteEntriesUsesThePaletteAlpha() {
        IndexColorModel model = new IndexColorModel(2, 4,
                new byte[] { (byte) 0xFF, 0x00, 0x00, (byte) 0xFF },
                new byte[] { 0x00, (byte) 0xFF, 0x00, 0x00 },
                new byte[] { 0x00, 0x00, (byte) 0xFF, (byte) 0xFF },
                new byte[] { 0x00, (byte) 0xFF, (byte) 0x80, (byte) 0xFF });
        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_BYTE_INDEXED, model);
        Assert.assertTrue(image.getColorModel() instanceof IndexColorModel);
        WritableRaster raster = image.getRaster();
        int[][] indices = {
                { 1, 0, 2, 3 },
                { 0, 1, 3, 2 },
                { 3, 2, 0, 1 }
        };
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                raster.setSample(x, y, 0, indices[y][x]);
            }
        }
        boolean[][] expected = new boolean[WIDTH][HEIGHT];
        expected[0][0] = true;
        expected[3][0] = true;
        expected[1][1] = true;
        expected[2][1] = true;
        expected[0][2] = true;
        expected[3][2] = true;
        assertGrid(expected, CanvasAlpha.fixedAlpha(new boolean[WIDTH][HEIGHT], image));
    }

    @Test
    public void greyscaleImageWithAlphaChannelIsRead() {
        ColorSpace gray = ColorSpace.getInstance(ColorSpace.CS_GRAY);
        ComponentColorModel model = new ComponentColorModel(gray, true, false,
                Transparency.TRANSLUCENT, DataBuffer.TYPE_BYTE);
        WritableRaster raster = model.createCompatibleWritableRaster(WIDTH, HEIGHT);
        BufferedImage image = new BufferedImage(model, raster, false, null);
        int[][] grayValues = {
                { 20, 40, 60, 80 },
                { 100, 120, 140, 160 },
                { 180, 200, 220, 240 }
        };
        int[][] alpha = {
                { 255, 0, 128, 200 },
                { 255, 254, 255, 0 },
                { 1, 255, 0, 255 }
        };
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                raster.setSample(x, y, 0, grayValues[y][x]);
                raster.setSample(x, y, 1, alpha[y][x]);
            }
        }
        boolean[][] expected = new boolean[WIDTH][HEIGHT];
        expected[0][0] = true;
        expected[0][1] = true;
        expected[1][1] = false;
        expected[1][2] = true;
        expected[2][0] = false;
        expected[2][1] = true;
        expected[3][0] = false;
        expected[3][2] = true;
        assertGrid(expected, CanvasAlpha.fixedAlpha(new boolean[WIDTH][HEIGHT], image));
    }

    @Test
    public void rgbaImageUsesTheRealAlphaChannel() {
        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_ARGB);
        int[][] argb = {
                { 0xFFFFFFFF, 0x00FFFFFF, 0x80FF0000, 0xFF123456 },
                { 0x00000000, 0xFF000000, 0xFF00FF00, 0x7F0000FF },
                { 0xFEFFFFFF, 0xFFFFFFFF, 0x00000000, 0xFFABCDEF }
        };
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                image.setRGB(x, y, argb[y][x]);
            }
        }
        boolean[][] expected = new boolean[WIDTH][HEIGHT];
        expected[0][0] = true;
        expected[1][0] = false;
        expected[2][0] = false;
        expected[3][0] = true;
        expected[1][1] = true;
        expected[2][1] = true;
        expected[3][1] = false;
        expected[0][2] = false;
        expected[1][2] = true;
        expected[3][2] = true;
        assertGrid(expected, CanvasAlpha.fixedAlpha(new boolean[WIDTH][HEIGHT], image));
    }

    @Test
    public void alreadyCorrectGridIsReturnedUnchanged() {
        BufferedImage image = new BufferedImage(2, 2, BufferedImage.TYPE_INT_ARGB);
        image.setRGB(0, 0, 0xFFFFFFFF);
        image.setRGB(1, 0, 0x00FFFFFF);
        image.setRGB(0, 1, 0x00FFFFFF);
        image.setRGB(1, 1, 0xFFFFFFFF);
        boolean[][] existing = new boolean[2][2];
        existing[1][0] = true;
        Assert.assertSame(existing, CanvasAlpha.fixedAlpha(existing, image));
    }

    @Test
    public void nullGridStaysNull() {
        BufferedImage image = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
        Assert.assertNull(CanvasAlpha.fixedAlpha(null, image));
    }

    @Test
    public void nullImageLeavesTheGridAlone() {
        boolean[][] grid = new boolean[2][2];
        Assert.assertSame(grid, CanvasAlpha.fixedAlpha(grid, null));
    }

    private static void assertGrid(boolean[][] expected, boolean[][] actual) {
        Assert.assertNotNull(actual);
        Assert.assertEquals(expected.length, actual.length);
        for (int x = 0; x < expected.length; x++) {
            Assert.assertNotNull(actual[x]);
            Assert.assertEquals(expected[x].length, actual[x].length);
            for (int y = 0; y < expected[x].length; y++) {
                Assert.assertEquals("pixel (" + x + ", " + y + ")", expected[x][y], actual[x][y]);
            }
        }
    }
}
