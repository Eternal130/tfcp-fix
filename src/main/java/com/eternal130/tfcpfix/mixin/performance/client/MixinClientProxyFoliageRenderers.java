package com.eternal130.tfcpfix.mixin.performance.client;

import com.dunk.tfc.ClientProxy;
import com.eternal130.tfcpfix.client.FoliageRenderers;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Replaces TFC's foliage block handlers once the proxy has registered the
 * originals. The render types keep their IDs; only the handler in front of
 * them changes to the annotated, thread-safe subclasses.
 */
@Mixin(value = ClientProxy.class, remap = false)
public class MixinClientProxyFoliageRenderers {
    @Inject(method = "registerRenderInformation()V", at = @At("TAIL"))
    private void tfcpfix$installFoliageRenderers(CallbackInfo ci) {
        FoliageRenderers.install();
    }
}
