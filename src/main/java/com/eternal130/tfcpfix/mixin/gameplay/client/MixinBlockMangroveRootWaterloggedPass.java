package com.eternal130.tfcpfix.mixin.gameplay.client;

import com.dunk.tfc.Blocks.Flora.BlockMangroveRoot;
import com.dunk.tfc.Blocks.Flora.BlockMangroveRootWaterlogged;

import org.spongepowered.asm.mixin.Mixin;

/**
 * Ensures the vanilla WorldRenderer schedules pass 1 for waterlogged roots
 * even when the chunk section has no other translucent blocks. The existing
 * canRenderInPass override still selects the root structure for pass 0 and the
 * water quad for pass 1.
 */
@Mixin(value = BlockMangroveRootWaterlogged.class, remap = false)
public abstract class MixinBlockMangroveRootWaterloggedPass extends BlockMangroveRoot {
    protected MixinBlockMangroveRootWaterloggedPass() {
        super();
    }

    @Override
    public int getRenderBlockPass() {
        return 1;
    }
}
