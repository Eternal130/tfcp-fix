package com.eternal130.tfcpfix.climate;

import java.util.concurrent.ConcurrentHashMap;

import com.dunk.tfc.Chunkdata.ChunkDataManager;
import com.dunk.tfc.Core.ColorizerFoliageTFC;
import com.dunk.tfc.Core.TFC_Climate;
import com.dunk.tfc.Core.TFC_Core;
import com.dunk.tfc.Core.TFC_Time;
import com.dunk.tfc.Core.WeatherManager;
import com.eternal130.tfcpfix.core.ClimateMath;
import com.eternal130.tfcpfix.core.ColumnMemo;
import com.eternal130.tfcpfix.mixin.performance.MixinTFC_ClimateAccess;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.world.World;

/**
 * The climate lookups behind leaf and grass colours, memoised per column. A
 * session lives for one colour computation: it reads the world-wide state the
 * memo depends on once, and then every column only re-checks that its chunk
 * data is still in the chunk data manager. A value is memoised only with the
 * chunk data present and the rainfall adjustment on; whatever does not hold is
 * computed by the original functions, so every method answers exactly what
 * {@link TFC_Climate} answered before.
 *
 * <p>
 * Sessions are made on the client thread, on chunk builder workers and on map
 * mods' threads at once, so the per-world {@link ColumnMemo} is built for
 * that. This class is only referenced by client mixins.
 */
@SideOnly(Side.CLIENT)
public final class ClimateMemo implements ColumnMemo.Source {
    private static final ConcurrentHashMap<World, ColumnMemo> WORLDS = new ConcurrentHashMap<World, ColumnMemo>();

    private static final int TEMP12 = 0;
    private static final int BIO = 1;

    static {
        // The living foliage colour is a 256x256 temperature/rainfall table.
        // Install it once, before any colour is computed, so the shared
        // climate maths returns the real colour instead of the fallback green.
        ClimateMath.setFoliageColorSource(new ClimateMath.FoliageColorSource() {
            @Override
            public int color(double temperature, double rainfall) {
                return ColorizerFoliageTFC.getFoliageColor(temperature, rainfall);
            }
        });
    }

    private final World world;
    private final ColumnMemo memo;
    /** Null when nothing can be memoised in this session. */
    private final ChunkDataManager cdm;

    private ClimateMemo(World world) {
        this.world = world;
        this.memo = memo(world);
        // A memoised value was computed with the chunk data present and the
        // rainfall adjustment on; any other state is computed as before.
        this.cdm = world.isRemote
                && TFC_Climate.getCacheManager(world) != null
                && TFC_Core.getAdjustRainfall(world)
                ? TFC_Core.getCDM(world)
                : null;
    }

    /** A session for one colour computation. */
    public static ClimateMemo forWorld(World world) {
        return new ClimateMemo(world);
    }

    /** Forgets the memo of a world; it is built again on demand. */
    public static void forget(World world) {
        WORLDS.remove(world);
    }

    private static ColumnMemo memo(World world) {
        ColumnMemo memo = WORLDS.get(world);
        if (memo == null) {
            // two threads can arrive here together; both keep whichever memo was stored first
            ColumnMemo fresh = new ColumnMemo();
            memo = WORLDS.putIfAbsent(world, fresh);
            if (memo == null) {
                memo = fresh;
            }
        }
        return memo;
    }

    /** True when the chunk data of this column is in the chunk data manager now. */
    private boolean columnPresent(int x, int z) {
        return cdm != null && cdm.getData(x >> 4, z >> 4) != null;
    }

    /** The rainfall of a column, from the memo when it can be memoised. */
    public float rainfall(int x, int z) {
        if (columnPresent(x, z)) {
            float value = memo.rain(ClimateMath.chunkKey(x, z), ClimateMath.index(x, z), this);
            if (!Float.isNaN(value)) {
                return value;
            }
        }
        return TFC_Climate.getRainfall(world, x, 0, z);
    }

    /** The temperature of the day at hour 12, from the memo when it can be memoised. */
    private float temperature(int day, int x, int z) {
        if (columnPresent(x, z)) {
            float value = memo.today(ClimateMath.chunkKey(x, z), ClimateMath.index(x, z),
                    WeatherManager.getInstance().seed, day, TEMP12, this);
            if (!Float.isNaN(value)) {
                return value;
            }
        }
        return MixinTFC_ClimateAccess.tfcpfix$getTemp0(world, day, 12, x, z, false);
    }

    /** The bio temperature of the day, from the memo when it can be memoised. */
    private float bioTemperature(int day, int x, int z) {
        if (columnPresent(x, z)) {
            long key = ClimateMath.chunkKey(x, z);
            int index = ClimateMath.index(x, z);
            float value = day == 0
                    ? memo.bio0(key, index, this)
                    : memo.today(key, index, WeatherManager.getInstance().seed, day, BIO, this);
            if (!Float.isNaN(value)) {
                return value;
            }
        }
        return MixinTFC_ClimateAccess.tfcpfix$getTemp0(world, day, 0, x, z, true);
    }

    /** The height-adjusted temperature of a day: TFC_Climate.getHeightAdjustedTempSpecificDay. */
    public float temperatureAdjusted(int day, int x, int y, int z) {
        return TFC_Climate.adjustHeightToTemp(world, x, y, z, temperature(day, x, z));
    }

    /** The height-adjusted bio temperature of a day: TFC_Climate.getHeightAdjustedBioTemp. */
    public float bioTempAdjusted(int day, int x, int y, int z) {
        return TFC_Climate.adjustHeightToTemp(world, x, y, z, bioTemperature(day, x, z));
    }

    /** The foliage colour: TFC_Climate.getFoliageColor. */
    public int foliageColor(int x, int y, int z) {
        int day = TFC_Time.getDayOfYear();
        return ClimateMath.foliageColorOf(temperatureAdjusted(day, x, y, z), rainfall(x, z));
    }

    /** The evergreen foliage colour: TFC_Climate.getFoliageColorEvergreen. */
    public int foliageColorEvergreen(int x, int y, int z) {
        float rainfall = rainfall(x, z);
        // below the threshold the colour is the dead one; the original read
        // the live temperature only above it, so neither is it read here
        float liveTemp = rainfall > 100f ? MixinTFC_ClimateAccess.tfcpfix$getTemp(world, x, z) : 0f;
        return ClimateMath.evergreenColorOf(rainfall, liveTemp);
    }

    @Override
    public float rain(long chunkKey, int index) {
        int x = ClimateMath.x(chunkKey, index);
        int z = ClimateMath.z(chunkKey, index);
        if (!columnPresent(x, z)) {
            // not memoised: the caller computes with the original function
            return Float.NaN;
        }
        return TFC_Climate.getRainfall(world, x, 0, z);
    }

    @Override
    public float bio0(long chunkKey, int index) {
        int x = ClimateMath.x(chunkKey, index);
        int z = ClimateMath.z(chunkKey, index);
        if (!columnPresent(x, z)) {
            return Float.NaN;
        }
        return MixinTFC_ClimateAccess.tfcpfix$getTemp0(world, 0, 0, x, z, true);
    }

    @Override
    public float today(long chunkKey, int index, int day, int slot) {
        int x = ClimateMath.x(chunkKey, index);
        int z = ClimateMath.z(chunkKey, index);
        if (!columnPresent(x, z)) {
            return Float.NaN;
        }
        return MixinTFC_ClimateAccess.tfcpfix$getTemp0(world, day,
                slot == TEMP12 ? 12 : 0, x, z, slot != TEMP12);
    }
}
