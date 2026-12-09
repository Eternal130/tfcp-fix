package com.eternal130.tfcpfix.client;

import com.eternal130.tfcpfix.config.FixConfig;
import net.minecraft.util.Vec3;

import org.junit.Assert;
import org.junit.Test;

import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * The rotated renderer keeps its scratch state in a thread local. These tests
 * run without a live client: they only exercise the state container and the
 * plain boolean seam the Mixins use to pass client-thread reads through.
 */
public class RotationStateTest {
    private static final int TIMEOUT_SECONDS = 10;

    @Test
    public void threadsKeepIndependentRotationState() throws Exception {
        final CyclicBarrier ready = new CyclicBarrier(2);
        final CyclicBarrier read = new CyclicBarrier(2);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Future<Snapshot> first = executor.submit(snapshotTask(1.5f, 2.5f, ready, read));
            Future<Snapshot> second = executor.submit(snapshotTask(11.5f, 12.5f, ready, read));

            Snapshot a = first.get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
            Snapshot b = second.get(TIMEOUT_SECONDS, TimeUnit.SECONDS);

            Assert.assertEquals(1.5f, a.rotation, 0.0f);
            Assert.assertEquals(2.5f, a.yRotation, 0.0f);
            Assert.assertEquals(0.5f, a.lastRotation, 0.0f);
            Assert.assertEquals(1.5f, a.lastYRotation, 0.0f);
            Assert.assertEquals(11.5f, b.rotation, 0.0f);
            Assert.assertEquals(12.5f, b.yRotation, 0.0f);
            Assert.assertEquals(10.5f, b.lastRotation, 0.0f);
            Assert.assertEquals(11.5f, b.lastYRotation, 0.0f);

            Assert.assertEquals(1.5d, a.unitX.xCoord, 0.0d);
            Assert.assertEquals(11.5d, b.unitX.xCoord, 0.0d);
            Assert.assertNotSame(a.unitX, b.unitX);
            Assert.assertNotSame(a.neighborVectors, b.neighborVectors);
            Assert.assertNotSame(a.scratch, b.scratch);
            Assert.assertEquals(1.5d, a.scratch.xCoord, 0.0d);
            Assert.assertEquals(11.5d, b.scratch.xCoord, 0.0d);
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    public void resetOnOneThreadDoesNotClearAnotherThread() throws Exception {
        final CyclicBarrier ready = new CyclicBarrier(2);
        final CyclicBarrier reset = new CyclicBarrier(2);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Future<Snapshot> resettled = executor.submit(new Callable<Snapshot>() {
                @Override
                public Snapshot call() throws Exception {
                    RotationState.resetForNewRenderer();
                    fillState(3.5f, 4.5f);
                    ready.await(TIMEOUT_SECONDS, TimeUnit.SECONDS);
                    RotationState.resetForNewRenderer();
                    reset.await(TIMEOUT_SECONDS, TimeUnit.SECONDS);
                    return snapshot();
                }
            });
            Future<Snapshot> untouched = executor.submit(new Callable<Snapshot>() {
                @Override
                public Snapshot call() throws Exception {
                    RotationState.resetForNewRenderer();
                    fillState(13.5f, 14.5f);
                    ready.await(TIMEOUT_SECONDS, TimeUnit.SECONDS);
                    reset.await(TIMEOUT_SECONDS, TimeUnit.SECONDS);
                    return snapshot();
                }
            });

            Snapshot cleared = resettled.get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
            Snapshot kept = untouched.get(TIMEOUT_SECONDS, TimeUnit.SECONDS);

            Assert.assertEquals(0.0f, cleared.rotation, 0.0f);
            Assert.assertEquals(0.0f, cleared.yRotation, 0.0f);
            Assert.assertEquals(0.0f, cleared.lastRotation, 0.0f);
            Assert.assertEquals(0.0f, cleared.lastYRotation, 0.0f);
            Assert.assertNull(cleared.unitX);
            Assert.assertNull(cleared.unitY);
            Assert.assertNull(cleared.unitZ);
            Assert.assertNull(cleared.neighborVectors);
            Assert.assertNull(cleared.scratch);

            Assert.assertEquals(13.5f, kept.rotation, 0.0f);
            Assert.assertEquals(14.5f, kept.yRotation, 0.0f);
            Assert.assertEquals(12.5f, kept.lastRotation, 0.0f);
            Assert.assertEquals(13.5f, kept.lastYRotation, 0.0f);
            Assert.assertNotNull(kept.unitX);
            Assert.assertNotNull(kept.unitY);
            Assert.assertNotNull(kept.unitZ);
            Assert.assertNotNull(kept.neighborVectors);
            Assert.assertNotNull(kept.scratch);
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    public void clientThreadPassThroughReturnsTheSuppliedValue() {
        RotationState.resetForNewRenderer();
        RotationState.setRotation(0.75f);
        RotationState.setUnitX(null);

        Assert.assertEquals(4.25f, RotationState.getRotation(true, 4.25f), 0.0f);
        Assert.assertEquals(0.75f, RotationState.getRotation(false, 4.25f), 0.0f);
        Assert.assertNull(RotationState.getUnitX(true, null));

        Vec3 supplied = Vec3.createVectorHelper(1, 2, 3);
        Assert.assertSame(supplied, RotationState.getUnitX(true, supplied));
        Assert.assertNull(RotationState.getUnitX(false, supplied));
    }

    @Test
    public void rotationStateFeatureIsRegistered() {
        FixConfig.load(null);
        Assert.assertTrue(RotationState.isAvailable());
    }

    private static Callable<Snapshot> snapshotTask(final float rotation, final float yRotation,
            final CyclicBarrier ready, final CyclicBarrier read) {
        return new Callable<Snapshot>() {
            @Override
            public Snapshot call() throws Exception {
                RotationState.resetForNewRenderer();
                fillState(rotation, yRotation);
                ready.await(TIMEOUT_SECONDS, TimeUnit.SECONDS);
                Snapshot result = snapshot();
                read.await(TIMEOUT_SECONDS, TimeUnit.SECONDS);
                return result;
            }
        };
    }

    private static void fillState(float rotation, float yRotation) {
        RotationState.setRotation(rotation);
        RotationState.setYRotation(yRotation);
        RotationState.setLastRotation(rotation - 1.0f);
        RotationState.setLastYRotation(yRotation - 1.0f);
        RotationState.setUnitX(Vec3.createVectorHelper(rotation, 0, 0));
        RotationState.setUnitY(Vec3.createVectorHelper(0, yRotation, 0));
        RotationState.setUnitZ(Vec3.createVectorHelper(0, 0, rotation + yRotation));
        RotationState.setNeighborVectors(new Vec3[3][3][3]);
        RotationState.setScratch(0, Vec3.createVectorHelper(rotation, 0, 0));
    }

    private static Snapshot snapshot() {
        return new Snapshot(
                RotationState.getRotation(),
                RotationState.getYRotation(),
                RotationState.getLastRotation(),
                RotationState.getLastYRotation(),
                RotationState.getUnitX(),
                RotationState.getUnitY(),
                RotationState.getUnitZ(),
                RotationState.getNeighborVectors(),
                RotationState.getScratch(0));
    }

    private static final class Snapshot {
        final float rotation;
        final float yRotation;
        final float lastRotation;
        final float lastYRotation;
        final Vec3 unitX;
        final Vec3 unitY;
        final Vec3 unitZ;
        final Vec3[][][] neighborVectors;
        final Vec3 scratch;

        Snapshot(float rotation, float yRotation, float lastRotation, float lastYRotation,
                Vec3 unitX, Vec3 unitY, Vec3 unitZ, Vec3[][][] neighborVectors, Vec3 scratch) {
            this.rotation = rotation;
            this.yRotation = yRotation;
            this.lastRotation = lastRotation;
            this.lastYRotation = lastYRotation;
            this.unitX = unitX;
            this.unitY = unitY;
            this.unitZ = unitZ;
            this.neighborVectors = neighborVectors;
            this.scratch = scratch;
        }
    }
}
