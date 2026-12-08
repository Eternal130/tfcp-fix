package com.eternal130.tfcpfix.mixin.crash.client;

import com.dunk.tfc.Render.TFC_CoreRender;
import com.dunk.tfc.TileEntities.TEPartial;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.tileentity.TileEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The stair renderer casts the block's tile entity to {@code TEPartial}. A
 * saved position can hold a different tile entity, so skip rendering such a
 * position instead of throwing a class-cast exception.
 */
@Mixin(value = TFC_CoreRender.class, remap = false)
public class MixinTFC_CoreRender {
    @Inject(method = "renderBlockStairs", at = @At("HEAD"), cancellable = true)
    private static void tfcpfix$skipWrongTileEntity(Block block, int x, int y, int z, RenderBlocks renderblocks,
            CallbackInfoReturnable<Boolean> cir) {
        TileEntity tile = renderblocks.blockAccess.getTileEntity(x, y, z);
        if (!(tile instanceof TEPartial)) {
            cir.setReturnValue(false);
        }
    }
}
