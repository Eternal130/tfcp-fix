package com.eternal130.tfcpfix.mixin.performance;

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
import org.spongepowered.asm.mixin.Unique;

/**
 * Replaces the low-half per-block rock conversion with one plan per column and
 * contiguous Arrays.fill calls. The plan consumes the same nextInt(3) calls in
 * the same height order and records isolated bedrock layers at B+1/B+2, while
 * the ocean/beach sand override below reproduces the original metadata reset
 * and bedrock overwrite at height 126.
 */
@Mixin(value = TFCChunkProviderGenerate.class, remap = false)
public class MixinTFCChunkProviderGenerateFastLow {
    @Unique
    private static final RockColumnFill.Lookup TFC_LOOKUP = new RockColumnFill.Lookup() {
        @Override
        public float bioTemperature(Object world, int worldX, int worldZ) {
            return TFC_Climate.getBioTemperature((World) world, worldX, worldZ);
        }

        @Override
        public Object sandBlock(int sandId) {
            return TFC_Core.getTypeForSand(sandId);
        }

        @Override
        public byte sandMeta(int sandId) {
            return (byte) TFC_Core.getSoilMeta(sandId);
        }
    };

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
                boolean beachOrOcean = TFC_Core.isBeachBiome(biome.biomeID)
                        || TFC_Core.isOceanicBiome(biome.biomeID);
                RockColumnFill.fillColumn(idsBig, metaBig, base, rand, offset,
                        TFCOptions.rockLayer2Height, TFCOptions.rockLayer3Height, Blocks.bedrock,
                        rock1.block, rock2 == null ? null : rock2.block, rock3.block,
                        (byte) rock1.data2, rock2 == null ? (byte) 0 : (byte) rock2.data2,
                        (byte) rock3.data2, beachOrOcean, idsBig[base + 128],
                        TFCBlocks.saltWaterStationary, rock1.data1, worldObj, par1 * 16 + xCoord,
                        par2 * 16 + zCoord, TFC_LOOKUP);
            }
        }
    }
}
