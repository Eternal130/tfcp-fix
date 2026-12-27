package com.eternal130.tfcpfix.core;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.BitSet;

import org.junit.Assert;
import org.junit.Test;

public class WoodConstructBoxesTest {
    @Test
    public void fullBlockGivesTheOldBoxesInAscendingNumber() {
        BitSet full = new BitSet(192);
        full.set(0, 192);
        float div = 1f / 8;
        float[] out = new float[6];
        for (int n = 0; n < 192; n++) {
            int rest = n & 63;
            int a = rest & 7;
            int b = rest >> 3;
            float[] expected;
            if (n < 64) {
                expected = new float[] {0, div * a, div * b, 1, div * a + div, div * b + div};
            } else if (n < 128) {
                expected = new float[] {div * a, 0, div * b, div * a + div, 1, div * b + div};
            } else {
                expected = new float[] {div * a, div * b, 0, div * a + div, div * b + div, 1};
            }
            Assert.assertTrue("plank " + n + " must have a box", WoodConstructBoxes.bounds(full, n, out));
            for (int i = 0; i < 6; i++) {
                Assert.assertEquals("plank " + n + " coordinate " + i, expected[i], out[i], 0.0f);
            }
        }
    }

    @Test
    public void sparsePlanksGiveTheirBoxesInAscendingNumber() {
        BitSet sparse = planks(5, 70, 191);
        float div = 1f / 8;
        float[][] expected = {
            {0, div * 5, 0, 1, div * 5 + div, div},
            {div * 6, 0, 0, div * 6 + div, 1, div},
            {div * 7, div * 7, 0, div * 7 + div, div * 7 + div, 1}
        };
        float[] out = new float[6];
        for (int n = 0; n < 3; n++) {
            Assert.assertTrue("sparse plank " + n, WoodConstructBoxes.bounds(sparse, n, out));
            for (int i = 0; i < 6; i++) {
                Assert.assertEquals("sparse plank " + n + " coordinate " + i, expected[n][i], out[i], 0.0f);
            }
        }
        fill(out, -7f);
        Assert.assertFalse("there is no fourth plank", WoodConstructBoxes.bounds(sparse, 3, out));
        assertUntouched(out, -7f);
    }

    @Test
    public void missingPlanksLeaveTheOutputUntouched() {
        BitSet sparse = planks(5, 70, 191);
        float untouched = -7f;
        float[] out = new float[6];
        fill(out, untouched);
        Assert.assertFalse(WoodConstructBoxes.bounds(sparse, 3, out));
        assertUntouched(out, untouched);

        fill(out, untouched);
        Assert.assertFalse(WoodConstructBoxes.bounds(sparse, -1, out));
        assertUntouched(out, untouched);

        fill(out, untouched);
        Assert.assertFalse(WoodConstructBoxes.bounds(new BitSet(192), 0, out));
        assertUntouched(out, untouched);
    }

    @Test
    public void bitsBeyondTheBlockGiveNoBox() {
        BitSet corrupt = planks(5);
        corrupt.set(200);
        float untouched = -7f;
        float[] out = new float[6];
        Assert.assertTrue(WoodConstructBoxes.bounds(corrupt, 0, out));
        Assert.assertEquals(0.0f, out[0], 0.0f);
        Assert.assertEquals(1f / 8 * 5, out[1], 0.0f);

        fill(out, untouched);
        Assert.assertFalse(WoodConstructBoxes.bounds(corrupt, 1, out));
        assertUntouched(out, untouched);

        BitSet onlyBeyond = new BitSet(192);
        onlyBeyond.set(200);
        fill(out, untouched);
        Assert.assertFalse(WoodConstructBoxes.bounds(onlyBeyond, 0, out));
        assertUntouched(out, untouched);
    }

    @Test
    public void planksOfTruncatesACopyAndLeavesTheOriginalAlone() {
        BitSet beyond = planks(5);
        beyond.set(200);
        BitSet limited = WoodConstructBoxes.planksOf(beyond);
        Assert.assertNotSame(beyond, limited);
        Assert.assertEquals(5, limited.nextSetBit(0));
        Assert.assertTrue(limited.nextSetBit(6) < 0);
        Assert.assertTrue("the original must keep its bit beyond the block", beyond.get(200));
        Assert.assertEquals(1, limited.cardinality());

        BitSet full = new BitSet(192);
        full.set(0, 192);
        BitSet empty = new BitSet(192);
        BitSet sparse = planks(5, 70, 191);
        Assert.assertTrue(WoodConstructBoxes.planksOf(empty).isEmpty());
        Assert.assertEquals(192, WoodConstructBoxes.planksOf(full).cardinality());
        Assert.assertEquals(3, WoodConstructBoxes.planksOf(sparse).cardinality());
    }

    @Test
    public void plankCacheRebuildsBeforeTheSnapshotAndSharesItsBoxes() throws Exception {
        String source = readSource(
                "src/main/java/com/eternal130/tfcpfix/mixin/performance/MixinTEWoodConstruct.java");
        Assert.assertTrue("the cache must rebuild when the planks change",
                source.contains("plankBoxesCache == null || plankBoxesData == null || !plankBoxesData.equals(data)"));
        Assert.assertTrue("the snapshot must be a truncated copy",
                source.contains("WoodConstructBoxes.planksOf(data)"));
        Assert.assertTrue("the cache must be sized from the snapshot",
                source.contains("new Object[snapshot.cardinality()][]"));
        Assert.assertTrue("the boxes must come from the box helper",
                source.contains("WoodConstructBoxes.bounds(snapshot, n, bounds)"));
        int cache = source.indexOf("plankBoxesCache = cache;");
        int snapshot = source.indexOf("plankBoxesData = snapshot;");
        Assert.assertTrue("the cache assignment is missing", cache >= 0);
        Assert.assertTrue("the snapshot must be assigned after the cache", snapshot > cache);
        Assert.assertTrue("the prefixed interface method is missing",
                source.contains("tfcpfix$planks$plankBoxes"));
    }

    @Test
    public void collisionMixinsCopyWorldBoxesAndShareTheRayBoxes() throws Exception {
        String source = readSource(
                "src/main/java/com/eternal130/tfcpfix/mixin/performance/MixinBlockWoodConstructCollision.java");
        String sevenSignature = "addCollisionBoxesToList(World world, int i, int j, int k, "
                + "AxisAlignedBB aabb, List list, Entity entity)";
        String fiveSignature = "addCollisionBoxesToList(World world, int i, int j, int k, List list)";
        int seven = source.indexOf(sevenSignature);
        int five = source.indexOf(fiveSignature);
        Assert.assertTrue("the seven-argument overload is missing", seven >= 0);
        Assert.assertTrue("the five-argument overload is missing", five >= 0);
        int sevenOverwrite = source.lastIndexOf("@Overwrite(remap = true)", seven);
        int fiveOverwrite = source.lastIndexOf("@Overwrite(remap = false)", five);
        Assert.assertTrue("the seven-argument overload must be a vanilla remapped overwrite",
                sevenOverwrite >= 0 && sevenOverwrite < seven);
        Assert.assertTrue("the five-argument overload must be an unremapped TFC overwrite",
                fiveOverwrite >= 0 && fiveOverwrite < five && sevenOverwrite < fiveOverwrite);

        String sevenBody = methodBody(source, seven);
        Assert.assertFalse("the seven-argument body must not delegate to the five-argument overload",
                sevenBody.contains("addCollisionBoxesToList("));
        Assert.assertTrue("the seven-argument body must build a world-coordinate copy",
                sevenBody.contains("AxisAlignedBB.getBoundingBox(box.minX + i, box.minY + j, box.minZ + k, "
                        + "box.maxX + i, box.maxY + j, box.maxZ + k)"));
        Assert.assertTrue("the seven-argument body must filter by the entity box",
                sevenBody.contains("aabb.intersectsWith(inWorld)"));
        Assert.assertTrue("the seven-argument body must add only intersecting copies",
                sevenBody.contains("list.add(inWorld)"));
        Assert.assertTrue("the seven-argument body must read the shared cache through PlankBoxes",
                sevenBody.contains("((PlankBoxes) te).plankBoxes()"));

        String fiveBody = methodBody(source, five);
        Assert.assertTrue("the five-argument body must add the shared boxes directly",
                fiveBody.contains("list.add(box)"));
        Assert.assertFalse("the five-argument body must not copy the boxes",
                fiveBody.contains("AxisAlignedBB.getBoundingBox"));
        Assert.assertTrue("the five-argument body must read the shared cache through PlankBoxes",
                fiveBody.contains("((PlankBoxes) te).plankBoxes()"));
        Assert.assertFalse("the addon must not call the interface method through the raw TFC type",
                source.contains("te.plankBoxes()"));
    }

    @Test
    public void woodConstructRendererDrawsEachKeptPlankUnderItsOwnMask() throws Exception {
        String source = readSource("src/main/java/com/eternal130/tfcpfix/client/WoodConstructRenderer.java");
        Assert.assertTrue("the renderer is not client-only", source.contains("@SideOnly(Side.CLIENT)"));
        Assert.assertTrue("the renderer is not annotated thread-safe",
                source.contains("@ThreadSafeISBRH(perThread = false)"));
        Assert.assertTrue("the renderer must not hold static state", !source.contains(" static "));
        Assert.assertTrue("the hidden faces do not come from the face helper",
                source.contains("WoodConstructFaces.visible(te.data, "
                        + "OpaqueNeighbours.opaqueNeighbours(renderer.blockAccess, i, j, k))"));
        Assert.assertTrue("the renderer does not honor an all-faces request",
                source.contains("breaking || renderer.renderAllFaces"));
        Assert.assertTrue("the per-plank mask expression is missing",
                source.contains("int keep = faces == null || plank < 0 ? -1 : faces[plank];"));
        Assert.assertTrue("the override texture is not cleared",
                source.contains("renderer.clearOverrideBlockTexture();"));

        String set = "WoodConstructFaces.setFaceMask(keep);";
        String draw = "renderer.renderStandardBlockWithColorMultiplier(block, i, j, k, 1, 1, 1);";
        String clear = "WoodConstructFaces.clearFaceMask();";
        Assert.assertEquals("the mask must be set for all three plank loops", 3, count(source, set));
        Assert.assertEquals("all three plank loops must draw once", 3, count(source, draw));
        Assert.assertEquals("the mask must be cleared for all three plank loops", 3, count(source, clear));
        int from = 0;
        for (int scope = 0; scope < 3; scope++) {
            int setAt = source.indexOf(set, from);
            int drawAt = source.indexOf(draw, setAt);
            int clearAt = source.indexOf(clear, drawAt);
            Assert.assertTrue("mask scope " + scope + " has no draw", setAt >= 0 && drawAt > setAt);
            Assert.assertTrue("mask scope " + scope + " has no clear", clearAt > drawAt);
            Assert.assertTrue("mask scope " + scope + " must open a try block",
                    source.substring(setAt, drawAt).contains("try {"));
            Assert.assertTrue("mask scope " + scope + " must clear in finally",
                    source.substring(drawAt, clearAt).contains("finally {"));
            from = clearAt + clear.length();
        }
    }

    @Test
    public void renderingMixinAnswersFromTheThreadMask() throws Exception {
        String source = readSource(
                "src/main/java/com/eternal130/tfcpfix/mixin/performance/client/"
                        + "MixinBlockWoodConstructRendering.java");
        Assert.assertTrue("the side check is not a remapped overwrite",
                source.contains("@Overwrite(remap = true)"));
        Assert.assertTrue("the thread mask is not read",
                source.contains("int mask = WoodConstructFaces.faceMask();"));
        Assert.assertTrue("the exact mask expression is missing",
                source.contains("return mask < 0 || ((mask >> side) & 1) != 0;"));
    }

    @Test
    public void registrationReplacesTheRendererByTfcRenderId() throws Exception {
        String source = readSource(
                "src/main/java/com/eternal130/tfcpfix/mixin/performance/client/MixinClientProxyWoodConstruct.java");
        Assert.assertTrue("registration must be injected at the proxy tail",
                source.contains("@Inject(method = \"registerRenderInformation()V\", at = @At(\"TAIL\"))"));
        Assert.assertTrue("the new renderer is not constructed",
                source.contains("new WoodConstructRenderer()"));
        Assert.assertTrue("the TFC render id is not used",
                source.contains("RenderingRegistry.registerBlockHandler(TFCBlocks.woodConstructRenderId"));
        Assert.assertFalse("the render id must not be hard-coded",
                source.matches("(?s).*registerBlockHandler\\(\\s*[0-9].*"));
    }

    private static String readSource(String path) throws IOException {
        Path source = Paths.get(path);
        Assert.assertTrue(source + " is missing", Files.exists(source));
        return new String(Files.readAllBytes(source), StandardCharsets.UTF_8);
    }

    private static String methodBody(String source, int signature) {
        int open = source.indexOf('{', signature);
        Assert.assertTrue("the method has no body", open >= 0);
        int depth = 0;
        for (int i = open; i < source.length(); i++) {
            char c = source.charAt(i);
            if (c == '{') {
                depth++;
            } else if (c == '}') {
                depth--;
                if (depth == 0) {
                    return source.substring(open + 1, i);
                }
            }
        }
        Assert.fail("the method body is not closed");
        return "";
    }

    private static int count(String source, String needle) {
        int count = 0;
        int from = source.indexOf(needle);
        while (from >= 0) {
            count++;
            from = source.indexOf(needle, from + needle.length());
        }
        return count;
    }

    private static BitSet planks(int... indices) {
        BitSet data = new BitSet(192);
        for (int index : indices) {
            data.set(index);
        }
        return data;
    }

    private static void fill(float[] out, float value) {
        for (int i = 0; i < out.length; i++) {
            out[i] = value;
        }
    }

    private static void assertUntouched(float[] out, float value) {
        for (int i = 0; i < out.length; i++) {
            Assert.assertEquals("coordinate " + i + " must not change", value, out[i], 0.0f);
        }
    }
}
