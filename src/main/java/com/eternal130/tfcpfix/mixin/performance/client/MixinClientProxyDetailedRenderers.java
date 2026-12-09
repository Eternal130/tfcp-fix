package com.eternal130.tfcpfix.mixin.performance.client;

import com.dunk.tfc.ClientProxy;
import com.dunk.tfc.api.TFCBlocks;
import com.eternal130.tfcpfix.client.DetailedRenderHandler;

import cpw.mods.fml.client.registry.RenderingRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Replaces TFC's renderer for detailed blocks and stairs once the proxy has
 * registered the originals. The render types keep their IDs; only the handler
 * in front of them changes to the annotated replacement.
 *
 * <p>Slabs stay on the original handler: the ore background needs a
 * {@code World}, while Angelica renders chunks against a read-only world
 * slice. Registering the slab ID would lose the rock background on worker
 * threads or force the client-world singleton onto them.
 */
@Mixin(value = ClientProxy.class, remap = false)
public class MixinClientProxyDetailedRenderers {
    @Inject(method = "registerRenderInformation()V", at = @At("TAIL"))
    private void tfcpfix$installDetailedRenderers(CallbackInfo ci) {
        DetailedRenderHandler handler = new DetailedRenderHandler();
        RenderingRegistry.registerBlockHandler(TFCBlocks.detailedRenderId, handler);
        RenderingRegistry.registerBlockHandler(TFCBlocks.stairRenderId, handler);
    }
}
