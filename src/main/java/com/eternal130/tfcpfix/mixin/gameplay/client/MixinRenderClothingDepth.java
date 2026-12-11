package com.eternal130.tfcpfix.mixin.gameplay.client;

import com.dunk.tfc.Render.RenderClothing;

import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Clothing and the armor beneath it draw at nearly the same depth, so the two
 * z-fight. Push the clothing slightly away from the camera so armor, the outer
 * layer, wins the depth samples. The polygon-offset state is saved before the
 * draw and restored around it.
 */
@Mixin(value = RenderClothing.class, remap = false)
public class MixinRenderClothingDepth {
    private static final String DO_RENDER =
            "doRender(Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/item/ItemStack;FLnet/minecraft/client/renderer/entity/RenderPlayer;[Lnet/minecraft/item/ItemStack;)V";

    @Inject(method = DO_RENDER, at = @At("HEAD"), remap = false, require = 1)
    private void tfcpfix$pushPolygonOffset(CallbackInfo ci) {
        GL11.glPushAttrib(GL11.GL_POLYGON_BIT);
        GL11.glEnable(GL11.GL_POLYGON_OFFSET_FILL);
        GL11.glPolygonOffset(1.0F, 1.0F);
    }

    @Inject(method = DO_RENDER, at = @At("RETURN"), remap = false, require = 1)
    private void tfcpfix$popPolygonOffset(CallbackInfo ci) {
        GL11.glPopAttrib();
    }
}
