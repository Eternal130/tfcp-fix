package com.eternal130.tfcpfix.core;

import com.dunk.tfc.WorldGen.Data.DataCache;
import com.dunk.tfc.WorldGen.Data.DataCacheBlockTFC;
import com.dunk.tfc.WorldGen.DataLayer;
import com.dunk.tfc.WorldGen.GenLayers.GenLayerTFC;
import com.dunk.tfc.WorldGen.WorldCacheManager;
import com.eternal130.tfcpfix.mixin.performance.MixinWorldCacheManagerAccess;

/**
 * Thread-local last-block cache in front of TFC's DataCache. World-generation
 * layer loops frequently ask for adjacent columns in the same 16x16 data block;
 * the fast path reads that block directly without taking the DataCache monitor
 * or refreshing its cleanup timestamp. Misses call the original
 * getDataCacheBlock, so all cache population and cleanup behaviour stays with
 * TFC+ (and with the climate mixin when it is enabled).
 */
public final class WorldGenCaches {
    private static final ThreadLocal<LastBlock> LAST = new ThreadLocal<LastBlock>() {
        @Override
        protected LastBlock initialValue() {
            return new LastBlock();
        }
    };

    private static final class LastBlock {
        DataCache cache;
        int chunkX;
        int chunkZ;
        DataCacheBlockTFC block;
    }

    private WorldGenCaches() {
    }

    public static DataLayer regionLayer(WorldCacheManager manager, int x, int z) {
        if (manager == null) {
            return null;
        }
        MixinWorldCacheManagerAccess access = (MixinWorldCacheManagerAccess) (Object) manager;
        return layer(access.tfcpfix$regionCache(), access.tfcpfix$regionIndexLayer(), x, z);
    }

    public static DataLayer rainfallLayer(WorldCacheManager manager, int x, int z) {
        if (manager == null) {
            return null;
        }
        MixinWorldCacheManagerAccess access = (MixinWorldCacheManagerAccess) (Object) manager;
        return layer(access.tfcpfix$rainfallCache(), access.tfcpfix$rainfallIndexLayer(), x, z);
    }

    private static DataLayer layer(DataCache cache, GenLayerTFC layers, int x, int z) {
        if (cache == null || layers == null) {
            return null;
        }
        int chunkX = x >> 4;
        int chunkZ = z >> 4;
        LastBlock last = LAST.get();
        DataCacheBlockTFC block = last.block;
        if (last.cache != cache || last.chunkX != chunkX || last.chunkZ != chunkZ
                || block == null) {
            block = cache.getDataCacheBlock(layers, x, z);
            last.cache = cache;
            last.chunkX = chunkX;
            last.chunkZ = chunkZ;
            last.block = block;
        }
        return block == null ? null : block.getDataLayerAt(x, z);
    }
}
