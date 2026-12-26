package com.eternal130.tfcpfix.client;

import java.util.HashSet;
import java.util.Set;

import org.junit.Assert;
import org.junit.Test;

public class SolidSectionRulesTest {
    private static final class RecordingAccess implements SolidSectionRules.CubeAccess {
        final Set<String> seen = new HashSet<String>();
        final Set<String> disallowed = new HashSet<String>();
        final Set<String> absentChunks = new HashSet<String>();

        @Override
        public boolean isAllowed(int chunkX, int chunkZ, int localX, int worldY, int localZ) {
            String key = key(chunkX, chunkZ, localX, worldY, localZ);
            seen.add(key);
            return !absentChunks.contains(chunkKey(chunkX, chunkZ))
                    && !disallowed.contains(key);
        }
    }

    private static String key(int chunkX, int chunkZ, int localX, int worldY, int localZ) {
        return chunkKey(chunkX, chunkZ) + "|" + localX + "," + worldY + "," + localZ;
    }

    private static String chunkKey(int chunkX, int chunkZ) {
        return chunkX + "," + chunkZ;
    }

    private static void addYLayer(Set<String> expected, int chunkX, int chunkZ, int worldY) {
        for (int localZ = 0; localZ < 16; localZ++) {
            for (int localX = 0; localX < 16; localX++) {
                expected.add(key(chunkX, chunkZ, localX, worldY, localZ));
            }
        }
    }

    private static void addXLayer(Set<String> expected, int chunkX, int chunkZ, int localX,
            int startY) {
        for (int localY = 0; localY < 16; localY++) {
            for (int localZ = 0; localZ < 16; localZ++) {
                expected.add(key(chunkX, chunkZ, localX, startY + localY, localZ));
            }
        }
    }

    private static void addZLayer(Set<String> expected, int chunkX, int chunkZ, int localZ,
            int startY) {
        for (int localY = 0; localY < 16; localY++) {
            for (int localX = 0; localX < 16; localX++) {
                expected.add(key(chunkX, chunkZ, localX, startY + localY, localZ));
            }
        }
    }

    @Test
    public void allowRulesAcceptOnlyOpaqueStandardCubesAndTfcOres() {
        for (int mask = 0; mask < 128; mask++) {
            boolean normalRenderType = (mask & 1) != 0;
            boolean opaque = (mask & 2) != 0;
            boolean normalCube = (mask & 4) != 0;
            boolean lightZero = (mask & 8) != 0;
            boolean passZero = (mask & 16) != 0;
            boolean hasTileEntity = (mask & 32) != 0;
            boolean tfcOre = (mask & 64) != 0;
            boolean expected = opaque && normalCube && lightZero && passZero
                    && ((normalRenderType && !hasTileEntity) || tfcOre);
            Assert.assertEquals("mask=" + mask, expected,
                    SolidSectionRules.isAllowedSolidCube(normalRenderType, opaque, normalCube,
                            lightZero, passZero, hasTileEntity, tfcOre));
        }
        Assert.assertTrue(SolidSectionRules.isAllowedSolidCube(true, true, true, true, true, false, false));
        Assert.assertTrue(SolidSectionRules.isAllowedSolidCube(false, true, true, true, true, true, true));
        Assert.assertFalse(SolidSectionRules.isAllowedSolidCube(true, true, true, true, true, true, false));
        Assert.assertFalse(SolidSectionRules.isAllowedSolidCube(false, true, true, true, true, false, false));
        Assert.assertFalse(SolidSectionRules.isAllowedSolidCube(true, false, true, true, true, false, true));
        Assert.assertFalse(SolidSectionRules.isAllowedSolidCube(true, true, true, true, false, false, true));
    }

    @Test
    public void eligibilityRequiresUpdateWorldAlignmentBoundsAndNoOldTileEntityRenderers() {
        Assert.assertTrue(SolidSectionRules.isEligible(true, true, 16, 32, 48, false));
        Assert.assertTrue(SolidSectionRules.isEligible(true, true, 0, 0, 0, false));
        Assert.assertTrue(SolidSectionRules.isEligible(true, true, -16, 240, 48, false));
        Assert.assertFalse(SolidSectionRules.isEligible(false, true, 16, 32, 48, false));
        Assert.assertFalse(SolidSectionRules.isEligible(true, false, 16, 32, 48, false));
        Assert.assertFalse(SolidSectionRules.isEligible(true, true, 17, 32, 48, false));
        Assert.assertFalse(SolidSectionRules.isEligible(true, true, 16, 33, 48, false));
        Assert.assertFalse(SolidSectionRules.isEligible(true, true, 16, 32, 49, false));
        Assert.assertFalse(SolidSectionRules.isEligible(true, true, 16, -16, 48, false));
        Assert.assertFalse(SolidSectionRules.isEligible(true, true, 16, 256, 48, false));
        Assert.assertFalse(SolidSectionRules.isEligible(true, true, 16, 32, 48, true));
    }

    @Test
    public void playerInsideUsesHalfOpenSectionBounds() {
        Assert.assertTrue(SolidSectionRules.isPlayerInside(16.0D, 32.0D, 48.0D, 16, 32, 48));
        Assert.assertTrue(SolidSectionRules.isPlayerInside(31.999D, 47.999D, 63.999D, 16, 32, 48));
        Assert.assertFalse(SolidSectionRules.isPlayerInside(15.999D, 32.0D, 48.0D, 16, 32, 48));
        Assert.assertFalse(SolidSectionRules.isPlayerInside(32.0D, 32.0D, 48.0D, 16, 32, 48));
        Assert.assertFalse(SolidSectionRules.isPlayerInside(16.0D, 31.999D, 48.0D, 16, 32, 48));
        Assert.assertFalse(SolidSectionRules.isPlayerInside(16.0D, 48.0D, 48.0D, 16, 32, 48));
        Assert.assertFalse(SolidSectionRules.isPlayerInside(16.0D, 32.0D, 47.999D, 16, 32, 48));
        Assert.assertFalse(SolidSectionRules.isPlayerInside(16.0D, 32.0D, 64.0D, 16, 32, 48));
    }

    @Test
    public void solidSectionChecksEveryCellInTheSection() {
        RecordingAccess all = new RecordingAccess();
        Assert.assertTrue(SolidSectionRules.isSolidSection(2, -3, 64, all));
        Set<String> expected = new HashSet<String>();
        for (int localY = 0; localY < 16; localY++) {
            for (int localZ = 0; localZ < 16; localZ++) {
                for (int localX = 0; localX < 16; localX++) {
                    expected.add(key(2, -3, localX, 64 + localY, localZ));
                }
            }
        }
        Assert.assertEquals(4096, expected.size());
        Assert.assertEquals(expected, all.seen);

        RecordingAccess hole = new RecordingAccess();
        hole.disallowed.add(key(2, -3, 7, 64 + 9, 11));
        Assert.assertFalse(SolidSectionRules.isSolidSection(2, -3, 64, hole));
    }

    @Test
    public void neighborCheckCoversSixBoundaryLayersAndYBounds() {
        int posY = 64;
        RecordingAccess all = new RecordingAccess();
        Assert.assertTrue(SolidSectionRules.areNeighborsSolid(2, -3, posY, all));
        Set<String> expected = new HashSet<String>();
        addYLayer(expected, 2, -3, posY - 1);
        addYLayer(expected, 2, -3, posY + 16);
        addXLayer(expected, 1, -3, 15, posY);
        addXLayer(expected, 3, -3, 0, posY);
        addZLayer(expected, 2, -4, 15, posY);
        addZLayer(expected, 2, -2, 0, posY);
        Assert.assertEquals(1536, expected.size());
        Assert.assertEquals(expected, all.seen);

        String[] boundaryCells = {
                key(2, -3, 0, posY - 1, 0),
                key(2, -3, 15, posY + 16, 15),
                key(1, -3, 15, posY + 3, 9),
                key(3, -3, 0, posY + 12, 4),
                key(2, -4, 7, posY + 5, 15),
                key(2, -2, 11, posY + 14, 0)
        };
        for (String cell : boundaryCells) {
            RecordingAccess blocked = new RecordingAccess();
            blocked.disallowed.add(cell);
            Assert.assertFalse("boundary cell should fail: " + cell,
                    SolidSectionRules.areNeighborsSolid(2, -3, posY, blocked));
        }

        RecordingAccess missingChunk = new RecordingAccess();
        missingChunk.absentChunks.add(chunkKey(1, -3));
        Assert.assertFalse(SolidSectionRules.areNeighborsSolid(2, -3, posY, missingChunk));

        RecordingAccess untouched = new RecordingAccess();
        Assert.assertFalse(SolidSectionRules.areNeighborsSolid(2, -3, 0, untouched));
        Assert.assertFalse(SolidSectionRules.areNeighborsSolid(2, -3, 240, untouched));
        Assert.assertEquals(0, untouched.seen.size());
    }
}
