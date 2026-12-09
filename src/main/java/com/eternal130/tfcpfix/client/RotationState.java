package com.eternal130.tfcpfix.client;

import com.eternal130.tfcpfix.config.FixConfig;
import com.eternal130.tfcpfix.config.ToggleRegistry;
import net.minecraft.util.Vec3;

/**
 * Per-thread copy of the rotation scratch state of TFC's rotated block
 * renderer. The client thread keeps using the renderer's original static
 * fields; chunk-builder workers use the state stored here so two blocks being
 * meshed at the same time cannot overwrite each other's vectors.
 */
public final class RotationState {
    private static final String FEATURE_KEY = "performance.renderRotationState";

    /** Number of scratch vectors in {@code RenderBlocksWithRotation}. */
    public static final int SCRATCH_COUNT = 22;

    private static final ThreadLocal<RotationState> STATE = new ThreadLocal<RotationState>() {
        @Override
        protected RotationState initialValue() {
            return new RotationState();
        }
    };

    private float rotation;
    private float yRotation;
    private float lastRotation;
    private float lastYRotation;
    private Vec3 unitX;
    private Vec3 unitY;
    private Vec3 unitZ;
    private Vec3[][][] neighborVectors;
    private final Vec3[] scratch = new Vec3[SCRATCH_COUNT];

    private RotationState() {}

    /**
     * True only while the rotation-state feature is registered and enabled.
     * The foliage and log-pile registrations must not install a thread-safe
     * renderer when this is false.
     */
    public static boolean isAvailable() {
        return ToggleRegistry.byKey(FEATURE_KEY) != null
                && FixConfig.isFeatureEnabled(FEATURE_KEY);
    }

    /**
     * Mirrors the renderer constructor reset on a worker. It is called after
     * the constructor has written its zero rotations into this thread's state.
     * The unit vectors and neighbour table are recomputed by
     * {@code setupRotationUnits} on first use.
     */
    public static void resetForNewRenderer() {
        RotationState state = STATE.get();
        state.rotation = 0.0f;
        state.yRotation = 0.0f;
        state.lastRotation = 0.0f;
        state.lastYRotation = 0.0f;
        state.unitX = null;
        state.unitY = null;
        state.unitZ = null;
        state.neighborVectors = null;
        for (int i = 0; i < state.scratch.length; i++) {
            state.scratch[i] = null;
        }
    }

    public static float getRotation() {
        return STATE.get().rotation;
    }

    public static void setRotation(float value) {
        STATE.get().rotation = value;
    }

    /**
     * Client-thread pass-through: on the client thread the caller's real static
     * field wins, on a worker the thread-local value does.
     */
    public static float getRotation(boolean clientThread, float clientValue) {
        return clientThread ? clientValue : STATE.get().rotation;
    }

    public static float getYRotation() {
        return STATE.get().yRotation;
    }

    /**
     * Client-thread pass-through for the y rotation.
     */
    public static float getYRotation(boolean clientThread, float clientValue) {
        return clientThread ? clientValue : STATE.get().yRotation;
    }

    public static void setYRotation(float value) {
        STATE.get().yRotation = value;
    }

    public static float getLastRotation() {
        return STATE.get().lastRotation;
    }

    public static void setLastRotation(float value) {
        STATE.get().lastRotation = value;
    }

    public static float getLastYRotation() {
        return STATE.get().lastYRotation;
    }

    public static void setLastYRotation(float value) {
        STATE.get().lastYRotation = value;
    }

    public static Vec3 getUnitX() {
        return STATE.get().unitX;
    }

    public static void setUnitX(Vec3 value) {
        STATE.get().unitX = value;
    }

    /**
     * Client-thread pass-through for the first unit vector.
     */
    public static Vec3 getUnitX(boolean clientThread, Vec3 clientValue) {
        return clientThread ? clientValue : STATE.get().unitX;
    }

    public static Vec3 getUnitY() {
        return STATE.get().unitY;
    }

    public static void setUnitY(Vec3 value) {
        STATE.get().unitY = value;
    }

    public static Vec3 getUnitZ() {
        return STATE.get().unitZ;
    }

    public static void setUnitZ(Vec3 value) {
        STATE.get().unitZ = value;
    }

    public static Vec3[][][] getNeighborVectors() {
        return STATE.get().neighborVectors;
    }

    /**
     * Returns this thread's neighbour table, allocating the empty table on
     * first use. The target's own allocation is guarded by a null check on the
     * field; a non-null worker table makes that write unreachable, so the
     * client thread's neighbour table is never replaced by a worker.
     */
    public static Vec3[][][] getOrCreateNeighborVectors() {
        RotationState state = STATE.get();
        if (state.neighborVectors == null) {
            state.neighborVectors = new Vec3[3][3][3];
        }
        return state.neighborVectors;
    }

    public static void setNeighborVectors(Vec3[][][] value) {
        STATE.get().neighborVectors = value;
    }

    /**
     * Returns one of the twenty-two scratch vectors used by the face renderers.
     * The vectors stay null until the target code allocates them.
     */
    public static Vec3 getScratch(int index) {
        return STATE.get().scratch[index];
    }

    public static void setScratch(int index, Vec3 value) {
        STATE.get().scratch[index] = value;
    }
}
