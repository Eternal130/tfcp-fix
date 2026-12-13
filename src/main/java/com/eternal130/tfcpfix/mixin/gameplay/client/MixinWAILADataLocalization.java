package com.eternal130.tfcpfix.mixin.gameplay.client;

import com.eternal130.tfcpfix.core.TooltipLocalization;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * WAILA's soil body adds the raw stone name. TFC+ only loads this class when
 * WAILA registers it through IMC, so the mixin stays dormant when WAILA is
 * absent. Do not probe the WAILA API from the mixin config plugin: that runs
 * before FML adds mod jars to the class loader, and the failed lookup poisons
 * LaunchClassLoader's invalid-class cache for later mods.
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
