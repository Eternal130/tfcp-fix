package com.eternal130.tfcpfix.core;

import java.util.BitSet;
import java.util.Random;

import org.junit.Assert;
import org.junit.Test;

public class VoxelRunsTest {
    @Test
    public void randomMasksCoverExactlyTheSolidVoxelsOnce() {
        Random random = new Random(20261204L);
        for (int r = 0; r < 2000; r++) {
            BitSet data = new BitSet(512);
            double density = random.nextDouble();
            for (int i = 0; i < 512; i++) {
                if (random.nextDouble() < density) {
                    data.set(i);
                }
            }
            int x0 = random.nextInt(8);
            int y0 = random.nextInt(8);
            int z0 = random.nextInt(8);
            int x1 = x0 + random.nextInt(8 - x0);
            int y1 = y0 + random.nextInt(8 - y0);
            int z1 = z0 + random.nextInt(8 - z0);
            int[] boxes = VoxelRuns.boxes(data, x0, y0, z0, x1, y1, z1);
            Assert.assertEquals("boxes are six ints each", 0, boxes.length % 6);
            BitSet covered = new BitSet(512);
            for (int b = 0; b + 5 < boxes.length; b += 6) {
                Assert.assertTrue("x0 in range", boxes[b] >= x0 && boxes[b] <= x1);
                Assert.assertTrue("y0 in range", boxes[b + 1] >= y0 && boxes[b + 1] <= y1);
                Assert.assertTrue("z0 in range", boxes[b + 2] >= z0 && boxes[b + 2] <= z1);
                Assert.assertTrue("x1 in range", boxes[b + 3] >= x0 && boxes[b + 3] <= x1);
                Assert.assertTrue("y1 in range", boxes[b + 4] >= y0 && boxes[b + 4] <= y1);
                Assert.assertTrue("z1 in range", boxes[b + 5] >= z0 && boxes[b + 5] <= z1);
                Assert.assertTrue("ordered x", boxes[b] <= boxes[b + 3]);
                Assert.assertTrue("ordered y", boxes[b + 1] <= boxes[b + 4]);
                Assert.assertTrue("ordered z", boxes[b + 2] <= boxes[b + 5]);
                for (int x = boxes[b]; x <= boxes[b + 3]; x++) {
                    for (int z = boxes[b + 2]; z <= boxes[b + 5]; z++) {
                        for (int y = boxes[b + 1]; y <= boxes[b + 4]; y++) {
                            int index = (x * 8 + z) * 8 + y;
                            Assert.assertTrue("a box holds only solid voxels", data.get(index));
                            Assert.assertFalse("a box holds each voxel once", covered.get(index));
                            covered.set(index);
                        }
                    }
                }
            }
            for (int x = x0; x <= x1; x++) {
                for (int z = z0; z <= z1; z++) {
                    for (int y = y0; y <= y1; y++) {
                        int index = (x * 8 + z) * 8 + y;
                        Assert.assertEquals("the boxes cover every solid voxel of the range",
                                data.get(index), covered.get(index));
                    }
                }
            }
        }
    }

    @Test
    public void simpleShapesMergeIntoSingleBoxes() {
        BitSet all = new BitSet(512);
        all.set(0, 512);
        Assert.assertArrayEquals(new int[]{0, 0, 0, 7, 7, 7},
                VoxelRuns.boxes(all, 0, 0, 0, 7, 7, 7));

        BitSet column = new BitSet(512);
        for (int y = 0; y < 8; y++) {
            column.set((3 * 8 + 5) * 8 + y);
        }
        Assert.assertArrayEquals(new int[]{3, 0, 5, 3, 7, 5},
                VoxelRuns.boxes(column, 0, 0, 0, 7, 7, 7));

        BitSet cube = new BitSet(512);
        for (int x = 0; x < 2; x++) {
            for (int z = 0; z < 2; z++) {
                for (int y = 0; y < 2; y++) {
                    cube.set((x * 8 + z) * 8 + y);
                }
            }
        }
        Assert.assertArrayEquals(new int[]{0, 0, 0, 1, 1, 1},
                VoxelRuns.boxes(cube, 0, 0, 0, 7, 7, 7));
    }

    @Test
    public void checkerboardStaysUnmerged() {
        BitSet checker = new BitSet(512);
        for (int x = 0; x < 8; x++) {
            for (int z = 0; z < 8; z++) {
                for (int y = 0; y < 8; y++) {
                    if (((x + y + z) & 1) == 0) {
                        checker.set((x * 8 + z) * 8 + y);
                    }
                }
            }
        }
        int[] boxes = VoxelRuns.boxes(checker, 0, 0, 0, 7, 7, 7);
        Assert.assertEquals(256 * 6, boxes.length);
        for (int b = 0; b + 5 < boxes.length; b += 6) {
            Assert.assertEquals(boxes[b], boxes[b + 3]);
            Assert.assertEquals(boxes[b + 1], boxes[b + 4]);
            Assert.assertEquals(boxes[b + 2], boxes[b + 5]);
        }
    }

    @Test
    public void emptyAndSingleVoxelRanges() {
        BitSet column = new BitSet(512);
        for (int y = 0; y < 8; y++) {
            column.set((3 * 8 + 5) * 8 + y);
        }
        Assert.assertEquals(0, VoxelRuns.boxes(column, 0, 0, 0, 7, 7, 4).length);

        BitSet all = new BitSet(512);
        all.set(0, 512);
        Assert.assertArrayEquals(new int[]{2, 3, 4, 2, 3, 4},
                VoxelRuns.boxes(all, 2, 3, 4, 2, 3, 4));
    }
}
