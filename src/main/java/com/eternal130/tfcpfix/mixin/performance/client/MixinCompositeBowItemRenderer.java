package com.eternal130.tfcpfix.mixin.performance.client;

import com.dunk.tfc.Render.Item.CompositeBowItemRenderer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * When the item icon is missing, {@code renderItem} returns after popping the
 * matrix stack even though this method only pushes it later. The unbalanced
 * pop is removed so the caller's transform stays intact.
 */
@Mixin(value = CompositeBowItemRenderer.class, remap = false)
public class MixinCompositeBowItemRenderer {
    @Redirect(
            method = "renderItem(Lnet/minecraftforge/client/IItemRenderer$ItemRenderType;"
                    + "Lnet/minecraft/item/ItemStack;[Ljava/lang/Object;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/lwjgl/opengl/GL11;glPopMatrix()V",
                    ordinal = 0,
                    remap = false),
            require = 1,
            expect = 1,
            remap = false)
    private void tfcpfix$skipUnbalancedPop() {
        // The early return has no matching push.
    }
}
