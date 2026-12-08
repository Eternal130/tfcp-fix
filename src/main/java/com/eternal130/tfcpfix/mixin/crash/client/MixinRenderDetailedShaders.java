package com.eternal130.tfcpfix.mixin.crash.client;

import com.dunk.tfc.Render.Blocks.RenderDetailed;
import com.eternal130.tfcpfix.client.DetailedShadersFallback;
import com.eternal130.tfcpfix.client.ShadersCompat;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Chiseled detailed blocks cannot use their cached lighting render path while
 * shaders are active; the cached vertices render black. Draw them with the
 * standard block renderer instead whenever a shader pack is in use.
 */
@Mixin(value = RenderDetailed.class, remap = false)
public class MixinRenderDetailedShaders {
    @Inject(method = "renderBlockDetailed", at = @At("HEAD"), cancellable = true)
    private static void tfcpfix$useStandardDetailedRenderWithShaders(Block block, int i, int j, int k,
            RenderBlocks renderblocks, CallbackInfoReturnable<Boolean> cir) {
        if (ShadersCompat.isShadersEnabled()) {
            cir.setReturnValue(DetailedShadersFallback.render(block, i, j, k, renderblocks));
        }
    }
}
