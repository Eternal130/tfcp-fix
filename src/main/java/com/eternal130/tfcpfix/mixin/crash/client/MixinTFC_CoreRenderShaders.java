package com.eternal130.tfcpfix.mixin.crash.client;

import com.dunk.tfc.Render.TFC_CoreRender;
import com.eternal130.tfcpfix.client.ShadersCompat;
import com.eternal130.tfcpfix.client.StairShadersFallback;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Chiseled stairs cannot use their cached lighting render path while shaders
 * are active; the cached vertices render black. Draw them with the standard
 * block renderer instead whenever a shader pack is in use.
 */
@Mixin(value = TFC_CoreRender.class, remap = false)
public class MixinTFC_CoreRenderShaders {
    @Inject(method = "renderBlockStairs", at = @At("HEAD"), cancellable = true)
    private static void tfcpfix$useStandardStairRenderWithShaders(Block block, int x, int y, int z,
            RenderBlocks renderblocks, CallbackInfoReturnable<Boolean> cir) {
        if (ShadersCompat.isShadersEnabled()) {
            cir.setReturnValue(StairShadersFallback.render(block, x, y, z, renderblocks));
        }
    }
}
