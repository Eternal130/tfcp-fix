package com.eternal130.tfcpfix.mixin.gameplay.client;

import com.dunk.tfc.Handlers.Client.PlayerRenderHandler;

import net.minecraft.client.renderer.RenderHelper;

import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The 180-degree avatar branch leaves standard item lighting off and disables
 * face culling for the avatar pass. Use the same standard lighting pair as the
 * inventory avatar, then restore culling at the end of the branch.
 */
@Mixin(value = PlayerRenderHandler.class, remap = false)
public class MixinPlayerRenderHandlerLighting {
    @Inject(method = "onPlayerRenderTickPost",
            at = @At(value = "INVOKE",
                    target = "Lorg/lwjgl/opengl/GL11;glEnable(I)V",
                    ordinal = 0, shift = At.Shift.BEFORE, remap = false),
            require = 1, remap = false)
    private void tfcpfix$enableStandardLighting(CallbackInfo ci) {
        RenderHelper.enableStandardItemLighting();
    }

    @Inject(method = "onPlayerRenderTickPost",
            at = @At(value = "INVOKE",
                    target = "Lorg/lwjgl/opengl/GL11;glDisable(I)V",
                    ordinal = 1, shift = At.Shift.AFTER, remap = false),
            require = 1, remap = false)
    private void tfcpfix$restoreCullFace(CallbackInfo ci) {
        GL11.glEnable(GL11.GL_CULL_FACE);
    }
}
