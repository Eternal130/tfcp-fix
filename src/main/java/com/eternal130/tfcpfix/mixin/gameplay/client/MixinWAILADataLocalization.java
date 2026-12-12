package com.eternal130.tfcpfix.mixin.gameplay.client;

import com.eternal130.tfcpfix.core.TooltipLocalization;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * WAILA's soil body adds the raw stone name. Translate it when WAILA is
 * installed; the mixin plugin skips this class entirely when the WAILA API is
 * absent, so the optional dependency cannot break startup.
 */
@Mixin(targets = "com.dunk.tfc.WAILA.WAILAData", remap = false)
public class MixinWAILADataLocalization {
    @Redirect(method = "soilBody",
            at = @At(value = "INVOKE",
                    target = "Ljava/util/List;add(Ljava/lang/Object;)Z",
                    remap = false),
            require = 1)
    private boolean tfcpfix$localizeSoilBody(List list, Object value) {
        return list.add(value instanceof String
                ? TooltipLocalization.localizePlain((String) value)
                : value);
    }
}
