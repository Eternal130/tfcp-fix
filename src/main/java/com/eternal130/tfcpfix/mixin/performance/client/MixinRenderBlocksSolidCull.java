package com.eternal130.tfcpfix.mixin.performance.client;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.world.IBlockAccess;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * TFC+'s sea level sits near y=145, so typical chunks contain many fully
 * buried solid blocks that cannot draw a single face. Check the opaque cube
 * and its six neighbours before the vanilla color, brightness, icon and face
 * setup; visible blocks continue through the original method unchanged.
 */
@Mixin(RenderBlocks.class)
public abstract class MixinRenderBlocksSolidCull {
    @Shadow
    public IBlockAccess blockAccess;

    @Shadow
    public boolean renderAllFaces;

    @Inject(
            method = "renderStandardBlock",
            at = @At("HEAD"),
            cancellable = true,
            remap = true,
            require = 1)
    private void tfcpfix$skipHiddenSolidBlock(Block block, int x, int y, int z,
            CallbackInfoReturnable<Boolean> cir) {
        if (com.eternal130.tfcpfix.client.SolidMeshing.isHiddenSolidCube(blockAccess, block,
                x, y, z, renderAllFaces)) {
            cir.setReturnValue(false);
        }
    }
}
