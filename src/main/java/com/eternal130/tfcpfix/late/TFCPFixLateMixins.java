package com.eternal130.tfcpfix.late;

import com.eternal130.tfcpfix.config.FixConfig;
import com.gtnewhorizon.gtnhmixins.ILateMixinLoader;
import com.gtnewhorizon.gtnhmixins.LateMixin;

import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * WDMla is a regular mod, so its classes are not available when the early
 * mixin config is prepared. GTNHMixins calls this loader after the mod jars
 * are on the class path; only then can the WDMla title mixin target WDMla.
 * Returning nothing when WDMla is absent or the feature is off keeps the
 * optional target out of the mixin configuration entirely.
 *
 * <p>This class must stay outside the early mixin package
 * {@code com.eternal130.tfcpfix.mixin}: Mixin forbids directly referencing a
 * class in a configured mixin package.</p>
 */
@LateMixin
public class TFCPFixLateMixins implements ILateMixinLoader {
    @Override
    public String getMixinConfig() {
        return "mixins.tfcpfix.late.json";
    }

    @Override
    public List<String> getMixins(Set<String> loadedMods) {
        if (!loadedMods.contains("wdmla")
                || !FixConfig.isFeatureEnabled("gameplay.wdmlaWaterPlantTitle")) {
            return Collections.emptyList();
        }
        return Collections.singletonList("MixinWDMlaWaterPlantTitle");
    }
}
