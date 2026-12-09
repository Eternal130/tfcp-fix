package com.eternal130.tfcpfix.core;

import com.eternal130.tfcpfix.client.MossDirections;

import net.minecraft.util.Vec3;

import org.junit.Assert;
import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * The moss directions depend only on the two branch rotations. The expected
 * values are produced by running the same rotations on real vectors, so the
 * pure maths must stay bit-identical to the renderer's old loop.
 */
public class MossMathTest {
    private static final float[] ROTATIONS = {
            0.0f, 0.5f, -0.5f, (float) (Math.PI / 2.0d), -(float) Math.PI,
            1.2345f, -2.75f, 12.3f
    };

    private static final int TIMEOUT_SECONDS = 10;

    @Test
    public void matchesTheReferenceRotationLoopExactly() {
        for (float rotation : ROTATIONS) {
            for (float yRotation : ROTATIONS) {
                double[][] actual = MossMath.compute(rotation, yRotation);
                Vec3[] expected = reference(rotation, yRotation);
                Assert.assertEquals(expected.length, actual.length);
                for (int i = 0; i < expected.length; i++) {
                    Assert.assertEquals("x of vector " + i + " at " + rotation + "," + yRotation,
                            expected[i].xCoord, actual[i][0], 0.0d);
                    Assert.assertEquals("y of vector " + i + " at " + rotation + "," + yRotation,
                            expected[i].yCoord, actual[i][1], 0.0d);
                    Assert.assertEquals("z of vector " + i + " at " + rotation + "," + yRotation,
                            expected[i].zCoord, actual[i][2], 0.0d);
                }
            }
        }
    }

    @Test
    public void vectorsKeepTheirOrderAndLength() {
        double[][] vectors = MossMath.compute(0.37f, -1.13f);
        Assert.assertEquals(10, vectors.length);
        for (int i = 0; i < vectors.length; i++) {
            Assert.assertEquals(3, vectors[i].length);
            double length = Math.sqrt(vectors[i][0] * vectors[i][0]
                    + vectors[i][1] * vectors[i][1]
                    + vectors[i][2] * vectors[i][2]);
            double expected = i < 6 ? 1.0d : Math.sqrt(2.0d);
            // The game's sine table is not perfectly orthogonal.
            Assert.assertEquals("length of vector " + i, expected, length, 2.0e-4d);
        }
    }

    @Test
    public void directionCacheMatchesThePureMathsInOrder() {
        float rotation = 0.875f;
        float yRotation = -0.625f;
        Vec3[] directions = MossDirections.forRotation(rotation, yRotation);
        double[][] expected = MossMath.compute(rotation, yRotation);
        Assert.assertEquals(10, directions.length);
        for (int i = 0; i < directions.length; i++) {
            Assert.assertEquals(expected[i][0], directions[i].xCoord, 0.0d);
            Assert.assertEquals(expected[i][1], directions[i].yCoord, 0.0d);
            Assert.assertEquals(expected[i][2], directions[i].zCoord, 0.0d);
        }
    }

    @Test
    public void directionCacheHitsByRawFloatBits() {
        Vec3[] first = MossDirections.forRotation(1.5f, 0.25f);
        Vec3[] second = MossDirections.forRotation(1.5f, 0.25f);
        Assert.assertSame("the same rotation must reuse the cached array", first, second);

        Vec3[] positiveZero = MossDirections.forRotation(0.0f, 3.5f);
        Vec3[] negativeZero = MossDirections.forRotation(-0.0f, 3.5f);
        Assert.assertNotSame("0.0f and -0.0f have different bit patterns", positiveZero, negativeZero);
    }

    @Test
    public void directionCacheIsPerThread() throws Exception {
        final float rotation = 2.25f;
        final float yRotation = -0.75f;
        final Vec3[][] results = new Vec3[2][];
        final CyclicBarrier ready = new CyclicBarrier(2);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Future<?> first = executor.submit(new Runnable() {
                @Override
                public void run() {
                    try {
                        ready.await(TIMEOUT_SECONDS, TimeUnit.SECONDS);
                    } catch (Exception e) {
                        throw new IllegalStateException(e);
                    }
                    results[0] = MossDirections.forRotation(rotation, yRotation);
                }
            });
            Future<?> second = executor.submit(new Runnable() {
                @Override
                public void run() {
                    try {
                        ready.await(TIMEOUT_SECONDS, TimeUnit.SECONDS);
                    } catch (Exception e) {
                        throw new IllegalStateException(e);
                    }
                    results[1] = MossDirections.forRotation(rotation, yRotation);
                }
            });
            first.get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
            second.get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } finally {
            executor.shutdownNow();
        }
        Assert.assertNotSame("each thread owns its cache slot", results[0], results[1]);
        for (int i = 0; i < results[0].length; i++) {
            Assert.assertEquals(results[0][i].xCoord, results[1][i].xCoord, 0.0d);
            Assert.assertEquals(results[0][i].yCoord, results[1][i].yCoord, 0.0d);
            Assert.assertEquals(results[0][i].zCoord, results[1][i].zCoord, 0.0d);
        }
    }

    @Test
    public void sessionReturnsTheCachedDirectionsInRendererOrder() {
        Vec3[] expected = MossDirections.forRotation(0.25f, 0.75f);
        MossDirections.begin(0.25f, 0.75f);
        try {
            for (int i = 0; i < expected.length; i++) {
                Assert.assertSame("direction " + i, expected[i], MossDirections.next());
            }
            try {
                MossDirections.next();
                Assert.fail("an eleventh direction must be rejected");
            } catch (IllegalStateException expectedFailure) {
                // The renderer creates exactly ten vectors.
            }
        } finally {
            MossDirections.end();
        }

        try {
            MossDirections.next();
            Assert.fail("directions outside a render must be rejected");
        } catch (IllegalStateException expectedFailure) {
            // The session ended.
        }
    }

    @Test
    public void directionsAreCachedByBitsAndTheCacheStaysPrivate() throws Exception {
        Path source = Paths.get("src/main/java/com/eternal130/tfcpfix/client/MossDirections.java");
        Assert.assertTrue(source + " is missing", Files.exists(source));
        String text = new String(Files.readAllBytes(source), StandardCharsets.UTF_8);
        Assert.assertTrue("cache keys must use the raw float bits",
                text.contains("Float.floatToIntBits(rotation)"));
        Assert.assertTrue("cache keys must use the raw float bits",
                text.contains("Float.floatToIntBits(yRotation)"));
        Assert.assertTrue("the cache must be per thread", text.contains("ThreadLocal<MossDirections>"));
        Assert.assertTrue("the cache slots must stay private",
                text.contains("private final Vec3[][] slots"));
        Assert.assertTrue("the shared array must be documented as read-only",
                text.contains("read-only"));
    }

    /**
     * The 0.89.1 renderer loop: ten identity vectors, each rotated around X
     * and then around Y.
     */
    private static Vec3[] reference(float rotation, float yRotation) {
        Vec3 Y = Vec3.createVectorHelper(0, 1, 0);
        Vec3 y = Vec3.createVectorHelper(0, -1, 0);
        Vec3 X = Vec3.createVectorHelper(1, 0, 0);
        Vec3 x = Vec3.createVectorHelper(-1, 0, 0);
        Vec3 Z = Vec3.createVectorHelper(0, 0, 1);
        Vec3 z = Vec3.createVectorHelper(0, 0, -1);
        Vec3 Xy = Vec3.createVectorHelper(1, -1, 0);
        Vec3 xy = Vec3.createVectorHelper(-1, -1, 0);
        Vec3 Zy = Vec3.createVectorHelper(0, -1, 1);
        Vec3 zy = Vec3.createVectorHelper(0, -1, -1);

        Vec3[] vectors = { Y, y, X, x, Z, z, Xy, xy, Zy, zy };
        for (Vec3 vector : vectors) {
            vector.rotateAroundX(rotation);
            vector.rotateAroundY(yRotation);
        }
        return vectors;
    }
}
