package com.eternal130.tfcpfix.mixin.performance;

import com.dunk.tfc.WorldGen.GenLayers.GenLayerTFC;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Exposes the parent layer field inherited by TFC's generation layer
 * subclasses; Mixin's @Shadow only sees fields declared on the target class.
 */
@Mixin(value = GenLayerTFC.class, remap = false)
public interface MixinGenLayerTFCAccess {
    @Accessor("parent")
    GenLayerTFC tfcpfix$parent();
}
