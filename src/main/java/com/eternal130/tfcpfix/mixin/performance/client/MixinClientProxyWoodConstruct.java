package com.eternal130.tfcpfix.mixin.performance.client;

import com.dunk.tfc.ClientProxy;
import com.dunk.tfc.api.TFCBlocks;
import com.eternal130.tfcpfix.client.WoodConstructRenderer;

import cpw.mods.fml.client.registry.RenderingRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Replaces TFC's wood-construct renderer after the proxy has registered the
 * original. The render type keeps its ID; only the handler in front of it
 * changes to the annotated replacement.
 */
@Mixin(value = ClientProxy.class, remap = false)
public class MixinClientProxyWoodConstruct {
    @Inject(method = "registerRenderInformation()V", at = @At("TAIL"))
    private void tfcpfix$installWoodConstructRenderer(CallbackInfo ci) {
        WoodConstructRenderer handler = new WoodConstructRenderer();
        RenderingRegistry.registerBlockHandler(TFCBlocks.woodConstructRenderId, handler);
    }
}
