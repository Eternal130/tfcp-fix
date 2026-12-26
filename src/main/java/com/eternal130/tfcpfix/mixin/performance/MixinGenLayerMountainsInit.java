package com.eternal130.tfcpfix.mixin.performance;

import java.util.Arrays;

import com.dunk.tfc.WorldGen.GenLayers.Mountains.GenLayerMountainsInitTFC;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

/**
 * TFC+ fills this layer with a 29x29 nested loop whose legality flags are
 * always true (the real checks are commented out in 0.89.1), so every output
 * is 3. The parent layer is also queried but never used. Return the constant
 * result directly.
 */
@Mixin(value = GenLayerMountainsInitTFC.class, remap = false)
public class MixinGenLayerMountainsInit {
    /**
     * @author TFCP Fix
     * @reason The original loop always produces 3 and its parent result is unused.
     */
    @Overwrite(remap = false)
    public int[] getInts(int xCoord, int zCoord, int xSize, int zSize) {
        int[] out = new int[xSize * zSize];
        Arrays.fill(out, 3);
        return out;
    }
}
