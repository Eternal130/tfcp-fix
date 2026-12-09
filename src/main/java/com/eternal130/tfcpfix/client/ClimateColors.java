package com.eternal130.tfcpfix.client;

import com.dunk.tfc.Blocks.Terrain.BlockDryGrass;
import com.dunk.tfc.Blocks.Vanilla.BlockCustomTallGrass;
import com.dunk.tfc.Core.ColorizerFoliageTFC;
import com.dunk.tfc.Core.TFC_Climate;
import com.dunk.tfc.Core.TFC_Time;
import com.dunk.tfc.api.Enums.EnumTree;
import com.dunk.tfc.api.TFCBlocks;
import com.dunk.tfc.api.TFCFluids;
import com.dunk.tfc.api.Util.Helper;
import com.eternal130.tfcpfix.climate.ClimateMemo;
import com.eternal130.tfcpfix.core.ClimateMath;
import com.eternal130.tfcpfix.mixin.performance.MixinTFC_ClimateAccess;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fluids.IFluidBlock;

/**
 * The client grass and leaf colour paths. Block and metadata lookups come from
 * the passed {@link IBlockAccess} so chunk builder workers can colour a world
 * slice instead of the live world; the climate still comes from the passed
 * {@link World}. The colour maths is the original TFC+ maths, with the column
 * values read through {@link ClimateMemo} and the nine-column averages done by
 * {@link ClimateMath}.
 */
@SideOnly(Side.CLIENT)
public final class ClimateColors {
    private ClimateColors() {
    }

    /** The grass colour of a block: TFC_Climate.getGrassColor. */
    public static int grassColor(World world, IBlockAccess blocks, int x, int y, int z) {
        ClimateMemo memo = ClimateMemo.forWorld(world);
        float temp = (memo.bioTempAdjusted(0, x, y, z) + 10) / 40f;
        Block bl = blocks.getBlock(x, y, z);
        int meta = blocks.getBlockMetadata(x, y, z);

        boolean dryTallGrass = bl instanceof BlockCustomTallGrass && meta == 2;
        boolean tallGrass = bl instanceof BlockCustomTallGrass;

        boolean dry = blocks.getBlock(x, y, z) instanceof BlockDryGrass
                || (blocks.getBlock(x, y - 1, z) instanceof BlockDryGrass || dryTallGrass);

        float rain = 0f;
        int dryCount = 0;
        int wetCount = 0;

        int radius = 4;
        boolean testColor = false;
        float rsq = (radius + radius + 1) * (radius + radius + 1);
        if (Minecraft.getMinecraft().gameSettings.fancyGraphics) {
            Block bb;
            for (int i = -radius; i <= radius; i++) {
                for (int j = -radius; j <= radius; j++) {
                    float r = testColor
                            ? Math.abs((z % 64) * 30)
                            : memo.rainfall(x + i, z + j);
                    r = Math.max(0, r - 150);
                    bb = blocks.getBlock(x + i, y + (bl instanceof BlockCustomTallGrass ? -1 : 0), z + j);
                    if (bb instanceof IFluidBlock && ((IFluidBlock) bb).getFluid() == TFCFluids.FRESHWATER) {
                        r = r + 750;
                    }
                    r *= 1f + (Math.min(Math.max(r - 350, 0), 850f) / 850f);
                    rain += r / 4000f;
                }
            }
            rain /= rsq;
        } else {
            float r = memo.rainfall(x, z);
            r = Math.max(0, r - 150);
            r *= 1f + (Math.min(Math.max(r - 350, 0), 850f) / 850f);
            rain = r / 4000f;
        }
        temp = testColor ? Math.abs((x % 64) / 32f) : temp;

        double var1 = Helper.clampFloat(temp, 0.0F, 1.0F);
        double var3 = Helper.clampFloat(rain, 0.0F, 1.0F);
        var3 = Math.sqrt(var3);

        double colorDarkening = 1d - (var3 * 0.25);

        int green = 150 + (int) (var1 * 70) + (int) Math.max(0, Math.min(25, 25 * var3));
        green *= 0.9f;

        int red = (int) ((green * 1.1f) - (var3 * 100));
        int blue = 75;
        blue = Math.min(blue, red);
        red *= ((1.2f + var1 / 5f) - var3);
        green *= ((1.4f - var1 / 5f) - var3 / 3f);

        int avg = (blue + red + green) / 3;
        if (var3 <= 10.5) {
            double grayValue = Math.min(0.3, var3);
            float apx = (float) ((float) (0.5f - (grayValue * 1f)) - (0.5f * (1f - var1)));
            apx = Math.max(Math.min(1f, apx), 0f);
            float apx1 = 1f - apx;
            blue = (int) ((blue * apx1) + avg * apx);
            red = (int) ((red * apx1) + avg * apx);
            green = (int) ((green * apx1) + avg * apx);
        }

        red = (int) ((red * (var1 * 0.2f * var3 + 1f - (0.2f * var1)) + green * var3) / (0.8f + var3));

        float grassMod = tallGrass ? 1 : 2f;
        int seedOffset = (int) Math.abs(world.getSeed() % 32);
        byte[][][][] variation = MixinTFC_ClimateAccess.tfcpfix$getPrecalcGrassVariation();
        int redAdj = (int) (variation[Math.abs(x % 256)][Math.abs(y % 256)][Math.abs(z % 256)]
                [seedOffset % 32] / grassMod);
        if (redAdj < 0) {
            colorDarkening += 0.005f * redAdj;
        }
        redAdj *= ((float) red / 180f);
        red += redAdj;
        int greenAdj = (int) (variation[Math.abs(x % 256)][Math.abs(y % 256)][Math.abs(z % 256)]
                [(1 + seedOffset) % 32] / grassMod);
        greenAdj *= ((float) green / 180f);
        if (greenAdj > 0) {
            colorDarkening -= 0.005f * greenAdj;
        }
        if ((var1 * (greenAdj - redAdj)) / 10f > var3) {
            greenAdj = (int) Math.min(greenAdj, redAdj + var3 * 10);
        }
        green += greenAdj;
        int blueAdj = (int) (variation[Math.abs(x % 256)][Math.abs(y % 256)][Math.abs(z % 256)]
                [(2 + seedOffset) % 32] / grassMod);
        blueAdj *= ((float) blue / 180f);
        blue += blueAdj;

        red = (int) Math.min(255, Math.max(0, red * colorDarkening));
        green = (int) Math.min(255, Math.max(0, green * colorDarkening));
        blue = (int) Math.min(255, Math.max(0, blue * colorDarkening));
        return (red << 16) + (green << 8) + blue;
    }

    /** The grass colour multiplier: ClientProxy.grassColorMultiplier. */
    public static int grassColorMultiplier(World world, IBlockAccess blocks, int x, int y, int z) {
        int red = 0;
        int green = 0;
        int blue = 0;
        int meta = blocks.getBlockMetadata(x, y, z);
        boolean tallGrass = blocks.getBlock(x, y, z) == TFCBlocks.tallGrass;
        int numGrass = 0;

        int color = grassColor(world, blocks, x, y, z);
        red += (color & 16711680) >> 16;
        green += (color & 65280) >> 8;
        blue += color & 255;

        if (numGrass == 0) {
            numGrass = 1;
        }
        float bright = tallGrass ? 1.05f : 1f;

        blue = Math.max(0, blue);
        green = Math.max(0, green);
        red = Math.max(0, red);

        return Math.min((int) (1f * (red / numGrass)), 255) << 16
                | Math.min((int) (bright * (green / numGrass)), 255) << 8
                | Math.min((int) (bright * (blue / numGrass)), 255);
    }

    /** The leaf colour multiplier: ClientProxy.foliageColorMultiplier. */
    public static int foliageColorMultiplier(World world, IBlockAccess blocks, int x, int y, int z) {
        // One ClimateMemo session per call: the temperature and rainfall of a
        // column are the same for every leaf that reads them on the same day.
        ClimateMemo memo = ClimateMemo.forWorld(world);
        Block block = blocks.getBlock(x, y, z);
        int meta = blocks.getBlockMetadata(x, y, z);
        if (block == TFCBlocks.fruitTreeLeaves) {
            return averageFoliageColor(memo, x, y, z);
        } else if (block == TFCBlocks.vine) {
            if (TFC_Time.getSeasonAdjustedMonth(z) >= 6 && TFC_Time.getSeasonAdjustedMonth(z) < 9
                    && TFC_Climate.getCacheManager(world).getEVTLayerAt(x, z).floatdata1 >= 0.8
                    && TFC_Climate.getHeightAdjustedTemp(world, x, y, z) < 30) {
                return averageFoliageColor(memo, x, y, z);
            } else if (TFC_Time.getSeasonAdjustedMonth(z) >= 11 || TFC_Time.getSeasonAdjustedMonth(z) <= 0
                    && TFC_Climate.getCacheManager(world).getEVTLayerAt(x, z).floatdata1 >= 0.8
                    && TFC_Climate.getHeightAdjustedTemp(world, x, y, z) < 30) {
                return averageFoliageColor(memo, x, y, z);
            } else if (TFC_Time.getSeasonAdjustedMonth(z) >= 9
                    && TFC_Climate.getCacheManager(world).getEVTLayerAt(x, z).floatdata1 >= 0.8
                    && TFC_Climate.getHeightAdjustedTemp(world, x, y, z) < 30) {
                // nine times the dead colour, averaged, is the dead colour
                return ColorizerFoliageTFC.getFoliageDead();
            } else {
                return averageFoliageColor(memo, x, y, z);
            }
        } else if (Evergreens.FLAGS[meta]) {
            // the evergreen colour is computed nine times around the block, as before
            int[] colors = new int[9];
            int n = 0;
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    colors[n++] = memo.foliageColorEvergreen(x + dx, y, z + dz);
                }
            }
            return ClimateMath.averageColor(colors);
        }
        // Only the branches below read this temperature; the fruit leaves, the
        // vines and the evergreens above never did
        float temperature = memo.bioTempAdjusted(TFC_Time.getDayOfYear(), x, y, z);
        if (temperature <= 10 && TFC_Time.getSeasonAdjustedMonth(z) >= 6
                && TFC_Time.getSeasonAdjustedMonth(z) < 9
                && (meta == 4 || meta == 7 || meta == 5 || meta == 14)) {
            return ColorizerFoliageTFC.getFoliageYellow();
        } else if (temperature <= 10 && TFC_Time.getSeasonAdjustedMonth(z) >= 6
                && TFC_Time.getSeasonAdjustedMonth(z) < 9 && meta == 6) {
            return ColorizerFoliageTFC.getFoliageRed();
        } else if (temperature <= 10 && TFC_Time.getSeasonAdjustedMonth(z) >= 6
                && TFC_Time.getSeasonAdjustedMonth(z) < 9 && meta != 15) {
            return ColorizerFoliageTFC.getFoliageOrange();
        } else if (temperature <= 8 && TFC_Time.getSeasonAdjustedMonth(z) >= 6 && meta != 15) {
            return ColorizerFoliageTFC.getFoliageOrange();
        } else {
            return averageFoliageColor(memo, x, y, z);
        }
    }

    /**
     * The average of the foliage colours of the nine columns around a block.
     * Integer sums and the same shifts and masks as the original rgb array, so
     * the result is bit for bit the same.
     */
    private static int averageFoliageColor(ClimateMemo memo, int x, int y, int z) {
        int[] colors = new int[9];
        int n = 0;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                colors[n++] = memo.foliageColor(x + dx, y, z + dz);
            }
        }
        return ClimateMath.averageColor(colors);
    }

    /**
     * {@link EnumTree#values()} clones its array on every call; these flags
     * are read instead. Built once, on first use, when every enum is loaded.
     */
    private static final class Evergreens {
        static final boolean[] FLAGS = flags();

        private static boolean[] flags() {
            EnumTree[] trees = EnumTree.values();
            boolean[] flags = new boolean[trees.length];
            for (int i = 0; i < trees.length; i++) {
                flags[i] = trees[i].isEvergreen;
            }
            return flags;
        }
    }
}
