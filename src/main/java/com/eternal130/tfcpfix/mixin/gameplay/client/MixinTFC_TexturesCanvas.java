package com.eternal130.tfcpfix.mixin.gameplay.client;

import com.dunk.tfc.Core.TFC_Textures;
import com.eternal130.tfcpfix.client.CanvasAlpha;
import com.llamalad7.mixinextras.sugar.Local;

import net.minecraft.util.ResourceLocation;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.awt.image.BufferedImage;

/**
 * Repairs clothing canvases whose indexed-color read produced no opaque
 * pixels. The original reader samples four bands from the raster, but an
 * indexed image has only one band, so its grid ends up all transparent. The
 * successful return is replaced with a grid rebuilt from the decoded image's
 * real alpha channel. The missing-texture path returns null and is untouched.
 */
@Mixin(value = TFC_Textures.class, remap = false)
public class MixinTFC_TexturesCanvas {
    @Inject(method = "loadClothingPattern(Lnet/minecraft/util/ResourceLocation;)[[Z",
            at = @At(value = "RETURN", ordinal = 1),
            cancellable = true, remap = false)
    private static void tfcpfix$fixIndexedAlpha(ResourceLocation resource,
            CallbackInfoReturnable<boolean[][]> cir,
            @Local(name = "image") BufferedImage image) {
        boolean[][] alpha = cir.getReturnValue();
        if (alpha != null) {
            cir.setReturnValue(CanvasAlpha.fixedAlpha(alpha, image));
        }
    }
}
