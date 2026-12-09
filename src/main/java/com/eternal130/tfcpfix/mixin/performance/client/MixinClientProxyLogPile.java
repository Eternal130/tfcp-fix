package com.eternal130.tfcpfix.mixin.performance.client;

import com.dunk.tfc.ClientProxy;
import com.dunk.tfc.api.TFCBlocks;
import com.eternal130.tfcpfix.client.LogPileRenderer;
import com.eternal130.tfcpfix.client.RotationState;
import com.eternal130.tfcpfix.client.ThreadSafeLogPileRenderer;

import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import cpw.mods.fml.client.registry.RenderingRegistry;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Replaces the log-pile renderer after the proxy has registered the original.
 * The render type keeps its ID; only the handler in front of it changes. The
 * thread-safe subclass is used only when the rotated-renderer state has been
 * made per thread, because the replacement draws through that state.
 */
@Mixin(value = ClientProxy.class, remap = false)
public class MixinClientProxyLogPile {
    @Inject(method = "registerRenderInformation()V", at = @At("TAIL"))
    private void tfcpfix$installLogPileRenderer(CallbackInfo ci) {
        ISimpleBlockRenderingHandler handler = RotationState.isAvailable()
                ? new ThreadSafeLogPileRenderer() : new LogPileRenderer();
        RenderingRegistry.registerBlockHandler(TFCBlocks.logPileRenderId, handler);
    }
}
