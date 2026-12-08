package com.eternal130.tfcpfix.core;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicIntegerArray;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Per-chunk column values for the climate lookups behind leaf and grass
 * colours. A chunk holds 256 columns; every column keeps its rainfall, its
 * day-0 bio temperature, and the temperature and bio temperature of one day.
 * Each value is computed once by the {@link Source} and read back afterwards;
 * the Source must answer the same number every time for the same arguments,
 * which is what makes the memo exact.
 *
 * <p>
 * Chunk meshes are built on worker threads and map mods read block colours on
 * their own threads, so every cell is written with one atomic store and a
 * reader sees either "unset" (the bit pattern of NaN) or a complete value. A
 * computed NaN is handed back but never memoised. The "today" holder is
 * replaced whenever its stamp or day differs, so one chunk keeps one day at a
 * time; a replaced holder may still be in use by a reader that read it a
 * moment ago and is valid for that reader's own day.
 */
public final class ColumnMemo {
    /** The climate values of one column; every method returns what a fresh computation would. */
    public interface Source {
        float rain(long chunkKey, int index);

        float bio0(long chunkKey, int index);

        /** slot 0: the day's temperature at hour 12; slot 1: the day's bio temperature. */
        float today(long chunkKey, int index, int day, int slot);
    }

    /** The day's temperature at hour 12. */
    public static final int SLOT_12 = 0;
    /** The day's bio temperature. */
    public static final int SLOT_0 = 1;

    private static final int UNSET = Float.floatToRawIntBits(Float.NaN);
    private static final int COLUMNS = 256;
    /** Beyond this many chunks the table is cleared; every value is recomputed on demand. */
    private static final int MAX_CHUNKS = 4096;

    private final ConcurrentHashMap<Long, Columns> chunks = new ConcurrentHashMap<Long, Columns>();

    /** A fresh table whose every cell reads as unset. */
    private static AtomicIntegerArray emptyCells() {
        AtomicIntegerArray cells = new AtomicIntegerArray(COLUMNS);
        for (int i = 0; i < COLUMNS; i++) {
            cells.set(i, UNSET);
        }
        return cells;
    }

    private static final class Columns {
        final AtomicIntegerArray rain = emptyCells();
        final AtomicIntegerArray bio0 = emptyCells();
        final AtomicReference<Day> today = new AtomicReference<Day>();
    }

    private static final class Day {
        final long stamp;
        final int day;
        final AtomicIntegerArray[] slots = { emptyCells(), emptyCells() };

        Day(long stamp, int day) {
            this.stamp = stamp;
            this.day = day;
        }
    }

    /** The rainfall of a column, computed by the source on the first read. */
    public float rain(long chunkKey, int index, Source source) {
        AtomicIntegerArray cells = columns(chunkKey).rain;
        int bits = cells.get(index);
        if (bits != UNSET) {
            return Float.intBitsToFloat(bits);
        }
        return store(cells, index, source.rain(chunkKey, index));
    }

    /** The day-0 bio temperature of a column, computed on the first read. */
    public float bio0(long chunkKey, int index, Source source) {
        AtomicIntegerArray cells = columns(chunkKey).bio0;
        int bits = cells.get(index);
        if (bits != UNSET) {
            return Float.intBitsToFloat(bits);
        }
        return store(cells, index, source.bio0(chunkKey, index));
    }

    /**
     * A value of one day for a column. The chunk keeps one (stamp, day) at a
     * time; a different one replaces it and starts over.
     */
    public float today(long chunkKey, int index, long stamp, int day, int slot, Source source) {
        Columns columns = columns(chunkKey);
        Day holder = columns.today.get();
        if (holder == null || holder.stamp != stamp || holder.day != day) {
            holder = new Day(stamp, day);
            columns.today.set(holder);
        }
        AtomicIntegerArray cells = holder.slots[slot];
        int bits = cells.get(index);
        if (bits != UNSET) {
            return Float.intBitsToFloat(bits);
        }
        return store(cells, index, source.today(chunkKey, index, day, slot));
    }

    private static float store(AtomicIntegerArray cells, int index, float value) {
        if (!Float.isNaN(value)) {
            cells.set(index, Float.floatToRawIntBits(value));
        }
        return value;
    }

    private Columns columns(long chunkKey) {
        Long key = Long.valueOf(chunkKey);
        Columns columns = chunks.get(key);
        if (columns != null) {
            return columns;
        }
        if (chunks.size() >= MAX_CHUNKS) {
            chunks.clear();
        }
        Columns fresh = new Columns();
        columns = chunks.putIfAbsent(key, fresh);
        return columns == null ? fresh : columns;
    }

    /** Number of chunks held at the moment. */
    public int chunks() {
        return chunks.size();
    }

    /** Forgets every value; each is computed again when next read. */
    public void clear() {
        chunks.clear();
    }
}
