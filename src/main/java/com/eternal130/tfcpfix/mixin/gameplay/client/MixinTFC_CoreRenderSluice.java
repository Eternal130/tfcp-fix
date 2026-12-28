package com.eternal130.tfcpfix.mixin.gameplay.client;

import com.dunk.tfc.Render.TFC_CoreRender;
import com.eternal130.tfcpfix.client.SluiceWaterRenderer;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Routes sluice rendering through the pass-aware wood and water film
 * renderer. When gameplay.sluiceWater is disabled this Mixin is not applied
 * and TFC_CoreRender.renderSluice keeps its original behaviour.
 */
@Mixin(value = TFC_CoreRender.class, remap = false)
public class MixinTFC_CoreRenderSluice {
    @Inject(
            method = "renderSluice(Lnet/minecraft/block/Block;IIILnet/minecraft/client/renderer/RenderBlocks;)Z",
            at = @At("HEAD"),
            cancellable = true,
            remap = false)
    private static void tfcpfix$renderSluice(Block block, int x, int y, int z, RenderBlocks renderer,
            CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(SluiceWaterRenderer.render(block, x, y, z, renderer));
    }
}
