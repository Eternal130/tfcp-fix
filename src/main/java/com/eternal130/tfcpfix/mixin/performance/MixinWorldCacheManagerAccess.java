package com.eternal130.tfcpfix.mixin.performance;

import com.dunk.tfc.WorldGen.Data.DataCache;
import com.dunk.tfc.WorldGen.GenLayers.GenLayerTFC;
import com.dunk.tfc.WorldGen.WorldCacheManager;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Exposes the region and rainfall data caches to the fast world-generation
 * lookup helper. The target fields are protected in TFC+ 0.89.1.
 */
@Mixin(value = WorldCacheManager.class, remap = false)
public interface MixinWorldCacheManagerAccess {
    @Accessor("regionCache")
    DataCache tfcpfix$regionCache();

    @Accessor("regionIndexLayer")
    GenLayerTFC tfcpfix$regionIndexLayer();

    @Accessor("rainfallCache")
    DataCache tfcpfix$rainfallCache();

    @Accessor("rainfallIndexLayer")
    GenLayerTFC tfcpfix$rainfallIndexLayer();
}
