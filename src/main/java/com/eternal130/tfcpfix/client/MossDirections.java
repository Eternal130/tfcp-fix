package com.eternal130.tfcpfix.client;

import com.eternal130.tfcpfix.core.MossMath;

import net.minecraft.util.Vec3;

/**
 * A small cache of the ten moss directions used by the branch renderer. The
 * vectors depend only on the branch's (rotation, yRotation) pair, so a thread
 * computes each pair once and reuses it. Chunk meshes can run on Angelica
 * worker threads, so every thread owns its cache.
 *
 * <p>The array returned by {@link #forRotation} is read-only: it is shared by
 * every block on the same thread with the same rotation pair.
 */
public final class MossDirections {
    private static final int SLOTS = 16;

    private static final ThreadLocal<MossDirections> LOCAL = new ThreadLocal<MossDirections>() {
        @Override
        protected MossDirections initialValue() {
            return new MossDirections();
        }
    };

    private static final ThreadLocal<Session> SESSION = new ThreadLocal<Session>();

    /** The two angles of each slot as raw float bits. */
    private final int[] keysX = new int[SLOTS];
    private final int[] keysY = new int[SLOTS];
    private final Vec3[][] slots = new Vec3[SLOTS][];

    private MossDirections() {
    }

    /**
     * The ten cached directions for one rotation pair, in the order Y, y, X, x,
     * Z, z, Xy, xy, Zy, zy. Callers must only read the returned vectors.
     */
    public static Vec3[] forRotation(float rotation, float yRotation) {
        MossDirections cache = LOCAL.get();
        int keyX = Float.floatToIntBits(rotation);
        int keyY = Float.floatToIntBits(yRotation);
        int slot = (keyX ^ keyY) & (SLOTS - 1);
        Vec3[] directions = cache.slots[slot];
        if (directions == null || cache.keysX[slot] != keyX || cache.keysY[slot] != keyY) {
            directions = wrap(MossMath.compute(rotation, yRotation));
            cache.slots[slot] = directions;
            cache.keysX[slot] = keyX;
            cache.keysY[slot] = keyY;
        }
        return directions;
    }

    /**
     * Starts the direction sequence for one branch render on this thread.
     */
    public static void begin(float rotation, float yRotation) {
        Session session = SESSION.get();
        if (session == null) {
            session = new Session();
            SESSION.set(session);
        }
        session.directions = forRotation(rotation, yRotation);
        session.index = 0;
    }

    /**
     * Returns the next direction of the current render. The renderer always
     * creates the ten vectors in the documented order, so the sequence maps
     * one-to-one onto the cached entries.
     */
    public static Vec3 next() {
        Session session = SESSION.get();
        if (session == null || session.directions == null) {
            throw new IllegalStateException("Moss directions requested outside a branch render");
        }
        if (session.index >= session.directions.length) {
            throw new IllegalStateException("Too many moss directions requested in one branch render");
        }
        return session.directions[session.index++];
    }

    /**
     * Finishes the current sequence. The next render begins a new one.
     */
    public static void end() {
        SESSION.remove();
    }

    private static Vec3[] wrap(double[][] vectors) {
        Vec3[] directions = new Vec3[vectors.length];
        for (int i = 0; i < vectors.length; i++) {
            directions[i] = Vec3.createVectorHelper(vectors[i][0], vectors[i][1], vectors[i][2]);
        }
        return directions;
    }

    private static final class Session {
        private Vec3[] directions;
        private int index;
    }
}
