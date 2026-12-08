package com.eternal130.tfcpfix.core;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.junit.Assert;
import org.junit.Test;

public class ColumnMemoTest {
    private static class CountingSource implements ColumnMemo.Source {
        int rainCalls;
        int bioCalls;
        int todayCalls;
        float rainValue = 1.5f;
        float bioValue = 22.5f;

        @Override
        public float rain(long chunkKey, int index) {
            rainCalls++;
            return rainValue;
        }

        @Override
        public float bio0(long chunkKey, int index) {
            bioCalls++;
            return bioValue;
        }

        @Override
        public float today(long chunkKey, int index, int day, int slot) {
            todayCalls++;
            return day + index * 0.01f + (slot == ColumnMemo.SLOT_12 ? 12.5f : -4.5f);
        }
    }

    @Test
    public void rainIsComputedOncePerColumn() {
        CountingSource source = new CountingSource();
        ColumnMemo memo = new ColumnMemo();
        Assert.assertEquals(1.5f, memo.rain(0L, 3, source), 0f);
        Assert.assertEquals(1.5f, memo.rain(0L, 3, source), 0f);
        Assert.assertEquals(1, source.rainCalls);
    }

    @Test
    public void bio0IsComputedOncePerColumn() {
        CountingSource source = new CountingSource();
        ColumnMemo memo = new ColumnMemo();
        Assert.assertEquals(22.5f, memo.bio0(0L, 3, source), 0f);
        Assert.assertEquals(22.5f, memo.bio0(0L, 3, source), 0f);
        Assert.assertEquals(1, source.bioCalls);
    }

    @Test
    public void columnsAreIndependent() {
        CountingSource source = new CountingSource();
        ColumnMemo memo = new ColumnMemo();
        memo.rain(0L, 0, source);
        memo.rain(0L, 1, source);
        memo.rain(1L, 0, source);
        Assert.assertEquals(3, source.rainCalls);
        memo.rain(0L, 0, source);
        memo.rain(0L, 1, source);
        memo.rain(1L, 0, source);
        Assert.assertEquals(3, source.rainCalls);
    }

    @Test
    public void todayKeepsOneDayPerChunk() {
        CountingSource source = new CountingSource();
        ColumnMemo memo = new ColumnMemo();
        memo.today(0L, 1, 7L, 10, ColumnMemo.SLOT_12, source);
        memo.today(0L, 1, 7L, 10, ColumnMemo.SLOT_12, source);
        Assert.assertEquals(1, source.todayCalls);
        memo.today(0L, 1, 7L, 11, ColumnMemo.SLOT_12, source);
        Assert.assertEquals(2, source.todayCalls);
        memo.today(0L, 1, 8L, 10, ColumnMemo.SLOT_12, source);
        Assert.assertEquals(3, source.todayCalls);
    }

    @Test
    public void todaySlotsAreIndependent() {
        CountingSource source = new CountingSource();
        ColumnMemo memo = new ColumnMemo();
        float day12 = memo.today(3L, 2, 7L, 10, ColumnMemo.SLOT_12, source);
        float bio = memo.today(3L, 2, 7L, 10, ColumnMemo.SLOT_0, source);
        Assert.assertEquals(2, source.todayCalls);
        Assert.assertEquals(10.02f + 12.5f, day12, 0f);
        Assert.assertEquals(10.02f - 4.5f, bio, 0f);
        Assert.assertEquals(day12, memo.today(3L, 2, 7L, 10, ColumnMemo.SLOT_12, source), 0f);
        Assert.assertEquals(bio, memo.today(3L, 2, 7L, 10, ColumnMemo.SLOT_0, source), 0f);
        Assert.assertEquals(2, source.todayCalls);
    }

    @Test
    public void todayReplacesOldDayAndStamp() {
        CountingSource source = new CountingSource();
        ColumnMemo memo = new ColumnMemo();
        memo.today(0L, 0, 7L, 10, ColumnMemo.SLOT_12, source);
        memo.today(0L, 0, 7L, 11, ColumnMemo.SLOT_12, source);
        memo.today(0L, 0, 8L, 11, ColumnMemo.SLOT_12, source);
        Assert.assertEquals(3, source.todayCalls);
        memo.today(0L, 0, 7L, 10, ColumnMemo.SLOT_12, source);
        Assert.assertEquals(4, source.todayCalls);
    }

    @Test
    public void nanIsReturnedButNotCached() {
        CountingSource source = new CountingSource();
        source.rainValue = Float.NaN;
        ColumnMemo memo = new ColumnMemo();
        Assert.assertTrue(Float.isNaN(memo.rain(0L, 0, source)));
        Assert.assertTrue(Float.isNaN(memo.rain(0L, 0, source)));
        Assert.assertEquals(2, source.rainCalls);
    }

    @Test
    public void todayNanIsReturnedButNotCached() {
        CountingSource source = new CountingSource() {
            @Override
            public float today(long chunkKey, int index, int day, int slot) {
                todayCalls++;
                return Float.NaN;
            }
        };
        ColumnMemo memo = new ColumnMemo();
        Assert.assertTrue(Float.isNaN(memo.today(0L, 0, 7L, 10, ColumnMemo.SLOT_12, source)));
        Assert.assertTrue(Float.isNaN(memo.today(0L, 0, 7L, 10, ColumnMemo.SLOT_12, source)));
        Assert.assertEquals(2, source.todayCalls);
    }

    @Test
    public void clearForgetsEveryValue() {
        CountingSource source = new CountingSource();
        ColumnMemo memo = new ColumnMemo();
        memo.rain(4L, 5, source);
        memo.today(4L, 5, 7L, 10, ColumnMemo.SLOT_12, source);
        Assert.assertEquals(1, memo.chunks());
        memo.clear();
        Assert.assertEquals(0, memo.chunks());
        memo.rain(4L, 5, source);
        memo.today(4L, 5, 7L, 10, ColumnMemo.SLOT_12, source);
        Assert.assertEquals(2, source.rainCalls);
        Assert.assertEquals(2, source.todayCalls);
    }

    @Test
    public void moreThan4096ChunksClearsTheTable() {
        CountingSource source = new CountingSource();
        ColumnMemo memo = new ColumnMemo();
        for (int i = 0; i < 4096; i++) {
            memo.rain(i, 0, source);
        }
        Assert.assertEquals(4096, memo.chunks());
        memo.rain(4096L, 0, source);
        Assert.assertEquals(1, memo.chunks());
        Assert.assertEquals(4097, source.rainCalls);
        memo.rain(0L, 0, source);
        Assert.assertEquals(4098, source.rainCalls);
    }

    @Test
    public void fourThreadsReadTheirOwnColumns() throws Exception {
        final ColumnMemo memo = new ColumnMemo();
        final ColumnMemo.Source source = new ColumnMemo.Source() {
            @Override
            public float rain(long chunkKey, int index) {
                return chunkKey * 1000f + index;
            }

            @Override
            public float bio0(long chunkKey, int index) {
                return -chunkKey * 1000f - index;
            }

            @Override
            public float today(long chunkKey, int index, int day, int slot) {
                return chunkKey * 1000f + index + day + slot * 10000f;
            }
        };
        ExecutorService pool = Executors.newFixedThreadPool(4);
        final CountDownLatch start = new CountDownLatch(1);
        List<Future<Boolean>> results = new ArrayList<Future<Boolean>>();
        try {
            for (int thread = 0; thread < 4; thread++) {
                final long key = thread;
                results.add(pool.submit(new Callable<Boolean>() {
                    @Override
                    public Boolean call() throws Exception {
                        start.await();
                        for (int i = 0; i < 1000; i++) {
                            int index = i & 255;
                            if (memo.rain(key, index, source) != key * 1000f + index) {
                                return Boolean.FALSE;
                            }
                            if (memo.bio0(key, index, source) != -key * 1000f - index) {
                                return Boolean.FALSE;
                            }
                            if (memo.today(key, index, 7L, 10, ColumnMemo.SLOT_12, source) != key * 1000f + index + 10f) {
                                return Boolean.FALSE;
                            }
                            if (memo.today(key, index, 7L, 10, ColumnMemo.SLOT_0, source) != key * 1000f + index + 10010f) {
                                return Boolean.FALSE;
                            }
                        }
                        return Boolean.TRUE;
                    }
                }));
            }
            start.countDown();
            for (Future<Boolean> result : results) {
                Assert.assertTrue(result.get(30, TimeUnit.SECONDS).booleanValue());
            }
        } finally {
            pool.shutdownNow();
        }
        Assert.assertEquals(4, memo.chunks());
    }
}
