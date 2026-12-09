package com.eternal130.tfcpfix.mixin.performance;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.dunk.tfc.Core.TFC_Climate;
import com.dunk.tfc.WorldGen.WorldCacheManager;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * TFC+ keeps one world cache manager per world in a plain hash map. The map is
 * written when a world loads or unloads, but it is read from the client thread
 * and from chunk builder workers at the same time. A concurrent map keeps the
 * read side safe without changing when entries are added or removed.
 */
@Mixin(value = TFC_Climate.class, remap = false)
public class MixinTFC_ClimateMaps {
    @Shadow
    private static Map<World, WorldCacheManager> worldPair;

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void tfcpfix$useConcurrentWorldMap(CallbackInfo ci) {
        worldPair = new ConcurrentHashMap<World, WorldCacheManager>();
    }
}
