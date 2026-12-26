package com.eternal130.tfcpfix.mixin.performance;

import com.dunk.tfc.Chunkdata.ChunkData;
import com.dunk.tfc.Core.TFC_Climate;
import com.dunk.tfc.Core.TFC_Core;
import com.dunk.tfc.WorldGen.DataLayer;
import com.dunk.tfc.WorldGen.WorldCacheManager;
import com.eternal130.tfcpfix.core.WorldGenCaches;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

/**
 * Removes repeated cache-manager and data-block lookups from the two climate
 * entry points used by world generation. On the server, repeated rainfall
 * queries for the same column are served from a per-thread single slot; the
 * slot is keyed by every input that can change the answer, so gamerule or
 * cache-manager changes invalidate it immediately.
 */
@Mixin(value = TFC_Climate.class, remap = false)
public class MixinTFC_ClimateWorldGen {
    @Shadow
    private static float[] X_FACTOR_CACHE;

    @Unique
    private static final ThreadLocal<RainMemo> RAIN = new ThreadLocal<RainMemo>() {
        @Override
        protected RainMemo initialValue() {
            return new RainMemo();
        }
    };

    private static final class RainMemo {
        World world;
        int x;
        int z;
        boolean adjust;
        WorldCacheManager manager;
        float value;
    }

    /**
     * @author TFCP Fix
     * @reason Avoids three cache-manager lookups and two DataCache lookups per call.
     */
    @Overwrite(remap = false)
    public static int getRegionLayer(World world, int x, int y, int z) {
        WorldCacheManager manager = TFC_Climate.getCacheManager(world);
        if (manager == null) {
            return 0;
        }
        DataLayer layer = WorldGenCaches.regionLayer(manager, x, z);
        return layer != null ? layer.data1 : 0;
    }

    /**
     * @author TFCP Fix
     * @reason Reuses the column's layer block and server-side rainfall result.
     */
    @Overwrite(remap = false)
    public static float getRainfall(World world, int x, int y, int z) {
        boolean adjust = TFC_Core.getAdjustRainfall(world);
        WorldCacheManager manager = TFC_Climate.getCacheManager(world);
        if (!world.isRemote) {
            RainMemo memo = RAIN.get();
            if (memo.world == world && memo.x == x && memo.z == z
                    && memo.adjust == adjust && memo.manager == manager) {
                return memo.value;
            }
            float value = tfcpfix$computeRainfall(world, x, z, adjust, manager);
            memo.world = world;
            memo.x = x;
            memo.z = z;
            memo.adjust = adjust;
            memo.manager = manager;
            memo.value = value;
            return value;
        }
        return tfcpfix$computeRainfall(world, x, z, adjust, manager);
    }

    private static float tfcpfix$computeRainfall(World world, int x, int z, boolean adjust,
            WorldCacheManager manager) {
        float rainZ = (float) z;
        if (adjust) {
            int latitude = x + TFC_Core.getRainfallLongitude(world);
            latitude %= 120000;
            latitude += 120000;
            latitude %= 120000;
            rainZ = (float) z + X_FACTOR_CACHE[latitude];
            rainZ = Math.min(30000.0F, Math.max(-30000.0F, rainZ));
        }

        float latitude1 = Math.abs(rainZ / 10000.0F);
        float latitudeAdjustment = (1.1F + MathHelper.cos(3.1415927F * latitude1))
                * (1.0F - latitude1 / 4.0F);
        if (world.isRemote && TFC_Core.getCDM(world) != null) {
            ChunkData data = TFC_Core.getCDM(world).getData(x >> 4, z >> 4);
            if (data != null) {
                return data.getRainfall(x & 15, z & 15) * latitudeAdjustment;
            }
        }

        if (manager != null) {
            DataLayer layer = WorldGenCaches.rainfallLayer(manager, x, z);
            return layer != null ? latitudeAdjustment * layer.floatdata1
                    : latitudeAdjustment * DataLayer.RAIN_500.floatdata1;
        }
        return latitudeAdjustment * DataLayer.RAIN_500.floatdata1;
    }
}
