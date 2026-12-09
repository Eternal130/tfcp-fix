package com.eternal130.tfcpfix.mixin.performance.client;

import com.dunk.tfc.Blocks.Flora.BlockLogHoriz;
import com.dunk.tfc.Blocks.Flora.BlockStackedLogHoriz;
import com.eternal130.tfcpfix.core.LogPileFaces;

import net.minecraft.world.IBlockAccess;

import org.spongepowered.asm.mixin.Mixin;

/**
 * Adds the side check that lets the log-pile renderer draw only the faces of
 * each log that can be seen. The stacked wood block inherits the world-based
 * check; while a log of a pile is drawn on this thread, its face mask answers
 * instead.
 *
 * <p>The mixin extends the block's own superclass so the compiler resolves the
 * inherited vanilla method and the reobfuscated mixin method takes the SRG
 * name of that override.
 */
@Mixin(value = BlockStackedLogHoriz.class, remap = false)
public abstract class MixinBlockStackedLogHoriz extends BlockLogHoriz {
    protected MixinBlockStackedLogHoriz() {
        super(0);
    }

    @Override
    public boolean shouldSideBeRendered(IBlockAccess world, int x, int y, int z, int side) {
        int mask = LogPileFaces.faceMask();
        return mask < 0 ? super.shouldSideBeRendered(world, x, y, z, side) : ((mask >> side) & 1) != 0;
    }
}
