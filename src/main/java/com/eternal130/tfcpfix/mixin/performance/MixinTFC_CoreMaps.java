package com.eternal130.tfcpfix.mixin.performance;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.dunk.tfc.Chunkdata.ChunkDataManager;
import com.dunk.tfc.Core.TFC_Core;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * TFC+ keeps one chunk data manager per world in a plain hash map. The map is
 * written when a world loads or unloads, but climate lookups read it from the
 * client thread and from chunk builder workers at the same time. A concurrent
 * map keeps the read side safe without changing when entries are added or
 * removed.
 */
@Mixin(value = TFC_Core.class, remap = false)
public class MixinTFC_CoreMaps {
    @Shadow
    private static Map<Integer, ChunkDataManager> cdmMap;

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void tfcpfix$useConcurrentChunkDataMap(CallbackInfo ci) {
        cdmMap = new ConcurrentHashMap<Integer, ChunkDataManager>();
    }
}
