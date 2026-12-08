package com.eternal130.tfcpfix.mixin.crash;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.dunk.tfc.Core.TFC_Climate;
import com.dunk.tfc.Core.TFC_Time;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * TFC+ caches bio-temperatures per world and column in plain hash maps. The
 * cache is read from the client thread and from map-mod worker threads while
 * grass and leaves are shaded. A hash map that is resized by one thread can
 * briefly report a key as present while another thread still sees no value for
 * it, which throws a null pointer exception from {@code getBioTemperature}.
 * The world cache and the per-world column cache use concurrent maps instead.
 */
@Mixin(value = TFC_Climate.class, remap = false)
public class MixinTFC_Climate {
    @Shadow
    private static Map<World, Map<String, Float>> bioTempCache;

    /**
     * Replaces the plain world cache created by the target's static
     * initializer with a concurrent one.
     */
    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void tfcpfix$useConcurrentCache(CallbackInfo ci) {
        bioTempCache = new ConcurrentHashMap<World, Map<String, Float>>();
    }

    /**
     * Returns the cached column temperature or computes and stores it. The
     * world map is installed with putIfAbsent so two threads that miss the same
     * world keep the first map instead of replacing each other's entries. The
     * column map is concurrent, so a key is either absent or has a value.
     *
     * @author TFCP Fix
     * @reason A plain hash map is not safe when render and map-mod threads
     *         read and write the cache at the same time.
     */
    @Overwrite
    public static float getBioTemperature(World world, int x, int z) {
        Map<String, Float> bioMap = bioTempCache.get(world);
        if (bioMap == null) {
            Map<String, Float> fresh = new ConcurrentHashMap<String, Float>();
            bioMap = bioTempCache.putIfAbsent(world, fresh);
            if (bioMap == null) {
                bioMap = fresh;
            }
        }
        String key = x + "," + z;
        Float cached = bioMap.get(key);
        if (cached != null) {
            return cached;
        }
        float temp = 0;
        for (int i = 0; i < 24; i++) {
            float t = getBioTemp(world, i * TFC_Time.daysInMonth / 2, x, z);
            temp += t;
        }
        bioMap.put(key, temp / 24);
        return temp / 24;
    }

    @Shadow
    protected static float getBioTemp(World world, int day, int x, int z) {
        throw new AbstractMethodError();
    }
}
