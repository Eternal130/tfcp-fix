package com.eternal130.tfcpfix.mixin.gameplay.client;

import com.dunk.tfc.Handlers.Client.PlayerRenderHandler;

import net.minecraftforge.client.event.RenderPlayerEvent;

import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Clothing shoes and armor boots each raise the player model by half a pixel
 * (+0.5/16). The stock handler then lowers the clothing shoes by a full pixel
 * (-1/16), which is why shoes alone sink. The armor boots raise has no matching
 * undo. Undo both raises separately with the same half-pixel step, so the world
 * matrix stays neutral in every combination of shoes and boots and third-person
 * ground items keep their world alignment.
 */
@Mixin(value = PlayerRenderHandler.class, remap = false)
public class MixinPlayerRenderHandlerMatrix {
    @ModifyArg(method = "onPlayerRenderTickPost",
            at = @At(value = "INVOKE",
                    target = "Lorg/lwjgl/opengl/GL11;glTranslatef(FFF)V",
                    ordinal = 5, remap = false),
            index = 1, remap = false, require = 1)
    private float tfcpfix$lowerShoes(float y) {
        return -0.5F / 16F;
    }

    @Inject(method = "onPlayerRenderTickPost",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/entity/player/EntityPlayer;isPlayerSleeping()Z",
                    ordinal = 2, shift = At.Shift.BEFORE, remap = true),
            require = 1, remap = false)
    private void tfcpfix$lowerArmorBoots(RenderPlayerEvent.Post e, CallbackInfo ci) {
        if (e.entityPlayer.getCurrentArmor(0) != null && !e.entityPlayer.isSneaking()) {
            GL11.glTranslatef(0, -0.5F / 16F, 0);
        }
    }
}
