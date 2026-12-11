package com.eternal130.tfcpfix.mixin.assets.client;

import com.dunk.tfc.Items.ItemTerra;
import com.eternal130.tfcpfix.core.AssetRedirects;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * TFC renamed the coconut shell and solidified glass icon files but still asks
 * the icon register for the old names. Route every icon request through the
 * shared redirect so those two items use the icon files already present in
 * 0.89.1; every other item keeps its original name.
 */
@Mixin(value = ItemTerra.class, remap = false)
public class MixinItemTerraIcons {
    @Redirect(
            method = "registerIcons",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/texture/IIconRegister;registerIcon(Ljava/lang/String;)Lnet/minecraft/util/IIcon;",
                    remap = true),
            require = 3,
            remap = true)
    private IIcon tfcpfix$redirectIcon(IIconRegister registerer, String name) {
        return registerer.registerIcon(AssetRedirects.iconName(name));
    }
}
