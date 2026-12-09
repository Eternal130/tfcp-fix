package com.eternal130.tfcpfix.mixin.performance.client;

import com.dunk.tfc.Render.RenderClothing;
import com.eternal130.tfcpfix.client.RenderThreads;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The clothing draw enables normal rescaling before {@code switchRender} and
 * leaves it on afterwards. Clear it once the draw finishes.
 */
@Mixin(value = RenderClothing.class, remap = false)
public class MixinRenderClothingRescale {
    @Inject(
            method = "doRender(Lnet/minecraft/entity/EntityLivingBase;"
                    + "Lnet/minecraft/item/ItemStack;F"
                    + "Lnet/minecraft/client/renderer/entity/RenderPlayer;"
                    + "[Lnet/minecraft/item/ItemStack;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/dunk/tfc/Render/RenderClothing;switchRender("
                            + "Lnet/minecraft/entity/EntityLivingBase;"
                            + "Lnet/minecraft/item/ItemStack;"
                            + "Lnet/minecraft/client/renderer/entity/RenderPlayer;F"
                            + "[Lnet/minecraft/item/ItemStack;)V",
                    shift = At.Shift.AFTER,
                    remap = false),
            require = 1,
            expect = 1,
            remap = false)
    private void tfcpfix$restoreRescaleNormal(CallbackInfo ci) {
        if (RenderThreads.isClientThread()) {
            GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        }
    }
}
