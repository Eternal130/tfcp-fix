package com.eternal130.tfcpfix.mixin.performance.client;

import com.dunk.tfc.Blocks.Flora.BlockBranch;
import com.dunk.tfc.Render.Blocks.RenderBranch;
import com.eternal130.tfcpfix.client.BranchDistance;

import net.minecraft.world.IBlockAccess;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.io.PrintStream;

/**
 * Removes the repeated trunk-distance walk and the debug print from branch
 * baking. The renderer asks for the same distance up to five times per block;
 * the first answer is cached for the rest of that block render. The
 * unhandled-direction message is printed for blocks the direction table does
 * not know, but the block still renders, so the message is only noise.
 */
@Mixin(value = RenderBranch.class, remap = false)
public class MixinRenderBranchBake {
    @Inject(method = "renderWorldBlock", at = @At("HEAD"), remap = false)
    private void tfcpfix$beginDistance(CallbackInfoReturnable<Boolean> ci) {
        BranchDistance.begin();
    }

    @Redirect(method = "renderWorldBlock",
            at = @At(value = "INVOKE",
                    target = "Lcom/dunk/tfc/Blocks/Flora/BlockBranch;getDistanceToTrunk(Lnet/minecraft/world/IBlockAccess;IIIF)F",
                    remap = false),
            require = 5, allow = 5, remap = false)
    private static float tfcpfix$distanceOnce(BlockBranch branch, IBlockAccess world,
            int x, int y, int z, float total) {
        return BranchDistance.get(branch, world, x, y, z);
    }

    @Redirect(method = "renderWorldBlock",
            at = @At(value = "INVOKE",
                    target = "Ljava/io/PrintStream;println(Ljava/lang/String;)V",
                    remap = false),
            require = 1, allow = 1, remap = false)
    private static void tfcpfix$hideUnhandledMessage(PrintStream stream, String message) {
        if (!"not handled".equals(message)) {
            stream.println(message);
        }
    }
}
