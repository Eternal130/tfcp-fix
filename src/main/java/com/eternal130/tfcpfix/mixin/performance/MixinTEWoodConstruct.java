package com.eternal130.tfcpfix.mixin.performance;

import java.util.BitSet;

import com.dunk.tfc.TileEntities.TEWoodConstruct;
import com.eternal130.tfcpfix.core.PlankBoxes;
import com.eternal130.tfcpfix.core.WoodConstructBoxes;

import net.minecraft.util.AxisAlignedBB;

import org.spongepowered.asm.mixin.Implements;
import org.spongepowered.asm.mixin.Interface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

/**
 * Keeps the collision boxes of the planks on the tile entity. The cache is
 * shared by the collision and ray-trace callers, which only read it, and is
 * rebuilt whenever the planks no longer match the ones it was built from.
 */
@Mixin(value = TEWoodConstruct.class, remap = false)
@Implements(@Interface(iface = PlankBoxes.class, prefix = "tfcpfix$planks$"))
public class MixinTEWoodConstruct {
    @Shadow
    public BitSet data;

    @Unique
    private Object[][] plankBoxesCache;

    @Unique
    private BitSet plankBoxesData;

    /**
     * The box of every set plank in ascending number, each wrapped in an
     * Object[1] for the ray trace. The cache is assigned before its snapshot
     * so a concurrent reader never sees a snapshot without a matching cache.
     */
    @Unique
    public Object[][] tfcpfix$planks$plankBoxes() {
        if (plankBoxesCache == null || plankBoxesData == null || !plankBoxesData.equals(data)) {
            BitSet snapshot = WoodConstructBoxes.planksOf(data);
            Object[][] cache = new Object[snapshot.cardinality()][];
            float[] bounds = new float[6];
            for (int n = 0; n < cache.length && WoodConstructBoxes.bounds(snapshot, n, bounds); n++) {
                cache[n] = new Object[] {
                        AxisAlignedBB.getBoundingBox(bounds[0], bounds[1], bounds[2],
                                bounds[3], bounds[4], bounds[5]) };
            }
            plankBoxesCache = cache;
            plankBoxesData = snapshot;
        }
        return plankBoxesCache;
    }
}
