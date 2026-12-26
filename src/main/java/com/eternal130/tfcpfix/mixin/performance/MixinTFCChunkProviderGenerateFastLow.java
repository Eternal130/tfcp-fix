package com.eternal130.tfcpfix.mixin.performance;

import java.util.Arrays;
import java.util.Random;

import com.dunk.tfc.Core.TFC_Climate;
import com.dunk.tfc.Core.TFC_Core;
import com.dunk.tfc.WorldGen.DataLayer;
import com.dunk.tfc.WorldGen.TFCBiome;
import com.dunk.tfc.WorldGen.TFCChunkProviderGenerate;
import com.dunk.tfc.api.TFCBlocks;
import com.dunk.tfc.api.TFCOptions;
import com.eternal130.tfcpfix.core.RockColumnFill;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

/**
 * Replaces the low-half per-block rock conversion with one plan per column and
 * contiguous Arrays.fill calls. The plan consumes the same nextInt(3) calls in
 * the same height order and records isolated bedrock layers at B+1/B+2, while
 * the ocean/beach sand override below reproduces the original metadata reset
 * and bedrock overwrite at height 126.
 */
@Mixin(value = TFCChunkProviderGenerate.class, remap = false)
public class MixinTFCChunkProviderGenerateFastLow {
    @Shadow
    private World worldObj;

    @Shadow
    private DataLayer[] rockLayer1;

    @Shadow
    private DataLayer[] rockLayer2;

    @Shadow
    private DataLayer[] rockLayer3;

    @Shadow
    private int[] seaLevelOffsetMap;

    @Shadow
    private BiomeGenBase getBiome(int x, int z) {
        throw new AbstractMethodError();
    }

    /**
     * @author TFCP Fix
     * @reason Fills solid rock layers in bulk instead of calling convertStone
     *         and writing both arrays for every block.
     */
    @Overwrite(remap = false)
    private void replaceBlocksForBiomeLow(int par1, int par2, Random rand, Block[] idsBig,
            byte[] metaBig) {
        for (int xCoord = 0; xCoord < 16; ++xCoord) {
            for (int zCoord = 0; zCoord < 16; ++zCoord) {
                int arrayIndex = xCoord + zCoord * 16;
                int arrayIndexDL = zCoord + xCoord * 16;
                DataLayer rock1 = this.rockLayer1[arrayIndexDL];
                DataLayer rock2 = this.rockLayer2[arrayIndexDL];
                DataLayer rock3 = this.rockLayer3[arrayIndexDL];
                TFCBiome biome = (TFCBiome) this.getBiome(xCoord, zCoord);
                int offset = this.seaLevelOffsetMap[arrayIndex];
                int base = arrayIndex * 256;
                byte[] layers = RockColumnFill.plan(rand, offset, TFCOptions.rockLayer2Height,
                        TFCOptions.rockLayer3Height, rock2 != null);

                int height = 0;
                while (height < 128) {
                    int code = layers[height];
                    int end = height + 1;
                    while (end < 128 && layers[end] == code) {
                        ++end;
                    }
                    Block block;
                    byte meta;
                    if (code == RockColumnFill.BEDROCK) {
                        block = Blocks.bedrock;
                        meta = 0;
                    } else if (code == RockColumnFill.ROCK_2) {
                        block = rock2.block;
                        meta = (byte) rock2.data2;
                    } else if (code == RockColumnFill.ROCK_3) {
                        block = rock3.block;
                        meta = (byte) rock3.data2;
                    } else {
                        block = rock1.block;
                        meta = (byte) rock1.data2;
                    }
                    Arrays.fill(idsBig, base + height, base + end, block);
                    Arrays.fill(metaBig, base + height, base + end, meta);
                    height = end;
                }

                if ((TFC_Core.isBeachBiome(biome.biomeID)
                        || TFC_Core.isOceanicBiome(biome.biomeID))
                        && idsBig[base + 128] == TFCBlocks.saltWaterStationary
                        && layers[127] != RockColumnFill.BEDROCK) {
                    float bioTemp = TFC_Climate.getBioTemperature(worldObj, par1 * 16 + xCoord,
                            par2 * 16 + zCoord);
                    int sandId;
                    if (bioTemp <= 25.0F && bioTemp > 5.0F) {
                        sandId = 15;
                    } else if (bioTemp > 25.0F) {
                        sandId = 10;
                    } else {
                        sandId = rock1.data1;
                    }
                    Block sand = TFC_Core.getTypeForSand(sandId);
                    byte sandMeta = (byte) TFC_Core.getSoilMeta(sandId);
                    idsBig[base + 127] = sand;
                    metaBig[base + 127] = sandMeta;
                    idsBig[base + 126] = sand;
                    metaBig[base + 126] = 0;
                    if (layers[126] == RockColumnFill.BEDROCK) {
                        idsBig[base + 126] = Blocks.bedrock;
                    }
                }
            }
        }
    }
}
