package com.eternal130.tfcpfix.mixin.performance;

import java.util.List;

import com.dunk.tfc.WorldGen.Data.DataCache;
import com.dunk.tfc.WorldGen.Data.DataCacheBlockTFC;
import com.dunk.tfc.WorldGen.GenLayers.GenLayerTFC;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.LongHashMap;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

/**
 * TFC+'s world generation cache is filled on chunk builder workers, but the
 * original map and list are plain collections with no locking. Two workers can
 * also generate the same chunk at once, and the generation layers share
 * JVM-wide scratch buffers. The map and list are now touched only under the
 * cache's monitor, and generation is serialised across every cache so the
 * scratch buffers are never used by two threads at the same time.
 */
@Mixin(value = DataCache.class, remap = false)
public class MixinDataCache {
    @Shadow
    private LongHashMap cacheMap;

    @Shadow
    private List<DataCacheBlockTFC> cache;

    @Shadow
    private long lastCleanupTime;

    @Shadow
    private int index;

    /**
     * Returns the cached block for a chunk, generating it exactly once. The
     * first lookup is outside the generation lock so the client thread keeps
     * finding existing blocks while a worker builds a new one.
     *
     * @author TFCP Fix
     * @reason The map and list are read and written from several worker
     *         threads, and generation must not share the layer scratch buffers.
     */
    @Overwrite(remap = false)
    public DataCacheBlockTFC getDataCacheBlock(GenLayerTFC indexLayers, int x, int y) {
        x >>= 4;
        y >>= 4;
        long key = x & 4294967295L | (y & 4294967295L) << 32;
        DataCacheBlockTFC block;
        synchronized (this) {
            block = (DataCacheBlockTFC) cacheMap.getValueByKey(key);
        }
        if (block == null) {
            synchronized (DataCache.class) {
                synchronized (this) {
                    block = (DataCacheBlockTFC) cacheMap.getValueByKey(key);
                }
                if (block == null) {
                    DataCache self = (DataCache) (Object) this;
                    block = new DataCacheBlockTFC(self, indexLayers, x, y, index);
                    synchronized (this) {
                        cacheMap.add(key, block);
                        cache.add(block);
                    }
                }
            }
        }
        block.lastAccessTime = MinecraftServer.getSystemTimeMillis();
        return block;
    }

    /**
     * Drops the blocks that have not been read for 30 seconds. The whole sweep
     * holds the cache's monitor so a worker cannot add a block to the list
     * while it is being compacted.
     *
     * @author TFCP Fix
     * @reason The list and map are shared with chunk builder workers.
     */
    @Overwrite(remap = false)
    public synchronized void cleanupCache() {
        long now = MinecraftServer.getSystemTimeMillis();
        long sinceLastCleanup = now - lastCleanupTime;
        if (sinceLastCleanup > 7500L || sinceLastCleanup < 0L) {
            lastCleanupTime = now;
            for (int i = 0; i < cache.size(); i++) {
                DataCacheBlockTFC block = cache.get(i);
                if (block != null) {
                    long idle = now - block.lastAccessTime;
                    if (idle > 30000L || idle < 0L) {
                        cache.remove(i--);
                        long key = block.xPosition & 4294967295L | (block.zPosition & 4294967295L) << 32;
                        cacheMap.remove(key);
                    }
                }
            }
        }
    }
}
