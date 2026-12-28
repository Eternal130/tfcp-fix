package com.eternal130.tfcpfix.mixin.gameplay.client;

import com.dunk.tfc.Render.Blocks.RenderVectorStructure;
import com.dunk.tfc.api.TFCBlocks;
import com.eternal130.tfcpfix.client.WaterMaterialCompat;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * The waterlogged mangrove root already draws its water in pass 1 through
 * TFCBlocks.saltWater, but Celeritas encodes those vertices using the root
 * block's material, which is not listed as water in shader packs. Override the
 * vertex material to salt water while the liquid quad is drawn so shaders apply
 * the same water material as the surrounding water.
 */
@Mixin(value = RenderVectorStructure.class, remap = false)
public class MixinRenderVectorStructureWater {
    @Redirect(
            method = "renderVectorStructure(Lnet/minecraft/world/IBlockAccess;IIILnet/minecraft/block/Block;Lnet/minecraft/client/renderer/RenderBlocks;Z)Z",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/RenderBlocks;renderBlockLiquid(Lnet/minecraft/block/Block;III)Z"),
            remap = true)
    private static boolean tfcpfix$renderRootWater(RenderBlocks renderer, Block block, int x, int y, int z) {
        boolean shaderOverride = WaterMaterialCompat.begin(TFCBlocks.saltWater, 0);
        try {
            return renderer.renderBlockLiquid(block, x, y, z);
        } finally {
            if (shaderOverride) {
                WaterMaterialCompat.end();
            }
        }
    }
}
