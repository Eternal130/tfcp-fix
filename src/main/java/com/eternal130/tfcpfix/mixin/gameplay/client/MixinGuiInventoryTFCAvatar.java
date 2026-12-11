package com.eternal130.tfcpfix.mixin.gameplay.client;

import com.dunk.tfc.GUI.GuiInventoryTFC;

import net.minecraft.client.renderer.OpenGlHelper;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The inventory avatar is drawn with the world lightmap, so it goes dark at
 * night. Draw the avatar at full brightness and put the previous lightmap back
 * when the draw returns.
 */
@Mixin(value = GuiInventoryTFC.class, remap = false)
public class MixinGuiInventoryTFCAvatar {
    private static final String DRAW_PLAYER_MODEL =
            "drawPlayerModel(IIIFFLnet/minecraft/entity/EntityLivingBase;)V";

    @Unique private static float tfcpfix$lastBrightnessX;
    @Unique private static float tfcpfix$lastBrightnessY;

    @Inject(method = DRAW_PLAYER_MODEL, at = @At("HEAD"), remap = false, require = 1)
    private static void tfcpfix$brightenAvatar(CallbackInfo ci) {
        tfcpfix$lastBrightnessX = OpenGlHelper.lastBrightnessX;
        tfcpfix$lastBrightnessY = OpenGlHelper.lastBrightnessY;
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
    }

    @Inject(method = DRAW_PLAYER_MODEL, at = @At("RETURN"), remap = false, require = 1)
    private static void tfcpfix$restoreAvatarLightmap(CallbackInfo ci) {
        OpenGlHelper.setLightmapTextureCoords(
                OpenGlHelper.lightmapTexUnit, tfcpfix$lastBrightnessX, tfcpfix$lastBrightnessY);
    }
}
