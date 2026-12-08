package com.eternal130.tfcpfix.mixin.crash.client;

import com.eternal130.tfcpfix.client.PickBlockHandler;
import net.minecraft.client.Minecraft;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Replaces the vanilla creative pick-block handler with a version that targets
 * a hotbar slot relative to the first hotbar slot instead of relative to the
 * end of the player's container. TFC+ appends slots to that container, so the
 * vanilla calculation selects an unrelated slot and the server rejects the
 * creative slot packet.
 */
@Mixin(Minecraft.class)
public class MixinMinecraftPickBlock {
    @Inject(method = "func_147112_ai", at = @At("HEAD"), cancellable = true)
    private void tfcpfix$useFixedHotbarSlot(CallbackInfo ci) {
        PickBlockHandler.handle((Minecraft) (Object) this);
        ci.cancel();
    }
}
