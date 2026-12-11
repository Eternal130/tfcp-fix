package com.eternal130.tfcpfix.mixin.assets.client;

import com.dunk.tfc.Items.ItemLeather;
import com.eternal130.tfcpfix.core.AssetRedirects;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Leather clothing builds its flat canvas path and its alpha grid in
 * {@code registerIcons}. The scrap items ask for their own canvas, which does
 * not exist, so route the three fur scrap paths through the shared redirect.
 *
 * <p>Changing the path at the {@code ResourceLocation} constructor keeps both
 * users consistent: the stored resource (GUI background) and the alpha grid
 * loaded from it both come from the matching material canvas. Every other
 * leather canvas keeps its original path.
 */
@Mixin(value = ItemLeather.class, remap = false)
public class MixinItemLeatherScrapCanvas {
    @ModifyArg(
            method = "registerIcons",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/util/ResourceLocation;<init>(Ljava/lang/String;Ljava/lang/String;)V",
                    remap = true),
            index = 1,
            require = 1,
            remap = true)
    private String tfcpfix$scrapCanvas(String path) {
        return AssetRedirects.patternPath(path);
    }
}
