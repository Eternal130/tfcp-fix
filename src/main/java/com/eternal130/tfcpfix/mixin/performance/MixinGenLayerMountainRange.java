package com.eternal130.tfcpfix.mixin.performance;

import com.dunk.tfc.Core.TFC_Climate;
import com.dunk.tfc.WorldGen.GenLayers.GenLayerTFC;
import com.dunk.tfc.WorldGen.GenLayers.Mountains.GenLayerMountainRangeTFC;
import com.dunk.tfc.WorldGen.TFCBiome;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.World;
import net.minecraft.world.gen.layer.GenLayer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Keeps the original mountain-range classification, but stores the already
 * transformed region widths while filling the parent cache. The 29x29 checks
 * then compare plain ints instead of calling calcWidth repeatedly.
 */
@Mixin(value = GenLayerMountainRangeTFC.class, remap = false)
public class MixinGenLayerMountainRange {
    @Unique
    private GenLayerTFC tfcpfix$parentLayer;

    @Inject(method = "<init>", at = @At("RETURN"), remap = false)
    private void tfcpfix$captureParent(long seed, GenLayer parent, CallbackInfo ci) {
        this.tfcpfix$parentLayer = (GenLayerTFC) parent;
    }

    /**
     * @author TFCP Fix
     * @reason Avoids repeated calcWidth calls in the 29x29 neighborhood scans.
     */
    @Overwrite(remap = true)
    public int[] getInts(int xCoord, int zCoord, int xSize, int zSize) {
        World world = null;
        if (MinecraftServer.getServer() != null && MinecraftServer.getServer().worldServers.length > 0) {
            world = MinecraftServer.getServer().getEntityWorld();
        } else if (GenLayerTFC.worldObj != null) {
            world = GenLayerTFC.worldObj;
        }

        int areaRadius = 14;
        int peakRadius = 2;
        int rangeRadius = 9;
        int parentXCoord = xCoord - areaRadius;
        int parentZCoord = zCoord - areaRadius;
        int parentXSize = xSize + 2 * areaRadius;
        int parentZSize = zSize + 2 * areaRadius;
        int[] parentCache = new int[parentXSize * parentZSize];
        GenLayerTFC parent = this.tfcpfix$parentLayer;
        int[] parentCache2 = parent.getInts(parentXCoord, parentZCoord, parentXSize, parentZSize);

        for (int z = 0; z < parentZSize; ++z) {
            for (int x = 0; x < parentXSize; ++x) {
                if (world != null) {
                    parentCache[x + z * parentZSize] = tfcpfix$calcWidth(
                            TFC_Climate.getRegionLayer(world, (parentXCoord + x) << 2, 144,
                                    (parentZCoord + z) << 2));
                } else {
                    parentCache[x + z * parentZSize] = 0;
                }
            }
        }

        int[] out = new int[xSize * zSize];
        for (int z = 0; z < zSize; ++z) {
            for (int x = 0; x < xSize; ++x) {
                int index = areaRadius + x + (z + areaRadius) * parentXSize;
                boolean canDoPeak = parentCache2[index] == 3;
                boolean canDoEdge = parentCache2[index] >= 2;
                boolean canDoFoothills = parentCache2[index] >= 1;
                boolean same = canDoFoothills;
                boolean same2 = canDoPeak;
                boolean same3 = canDoEdge;
                boolean initialVal = false;
                int initialValue = -1;
                boolean initialVal2 = false;
                int initialValue2 = -1;
                boolean initialVal3 = false;
                int initialValue3 = -1;

                for (int rX = 0; rX < areaRadius * 2 + 1 && (same || same2 || same3); ++rX) {
                    for (int rZ = 0; rZ < areaRadius * 2 + 1 && (same || same2 || same3); ++rZ) {
                        int cacheIndex = x + rX + (z + rZ) * parentXSize;
                        if (Math.abs(rX - areaRadius) + Math.abs(rZ - areaRadius) <= areaRadius
                                && same) {
                            if (!initialVal) {
                                initialValue = parentCache[cacheIndex];
                                initialVal = true;
                            } else {
                                same = parentCache[cacheIndex] == initialValue;
                            }
                        }

                        if (Math.abs(rX - areaRadius) + Math.abs(rZ - areaRadius) <= peakRadius
                                && same2) {
                            if (!initialVal2) {
                                initialValue2 = parentCache[cacheIndex];
                                initialVal2 = true;
                            } else {
                                same2 = parentCache[cacheIndex] == initialValue2;
                            }
                        }

                        if (Math.abs(rX - areaRadius) + Math.abs(rZ - areaRadius) <= rangeRadius
                                && same3) {
                            if (!initialVal3) {
                                initialValue3 = parentCache[cacheIndex];
                                initialVal3 = true;
                            } else {
                                same3 = parentCache[cacheIndex] == initialValue3;
                            }
                        }
                    }
                }

                if (!same && canDoFoothills) {
                    if (same3 && canDoFoothills && !same) {
                        out[x + z * xSize] = TFCBiome.FOOTHILLS.biomeID;
                    } else if (same2 && canDoEdge && !same) {
                        out[x + z * xSize] = TFCBiome.MOUNTAIN_RANGE_EDGE.biomeID;
                    } else if (canDoPeak && !same) {
                        out[x + z * xSize] = TFCBiome.MOUNTAIN_RANGE.biomeID;
                    } else {
                        out[x + z * xSize] = 0;
                    }
                } else {
                    out[x + z * xSize] = 0;
                }
            }
        }

        return out;
    }

    @Unique
    private int tfcpfix$calcWidth(int i) {
        return i >= 2 ? 2 + (i & 1) : i;
    }
}
