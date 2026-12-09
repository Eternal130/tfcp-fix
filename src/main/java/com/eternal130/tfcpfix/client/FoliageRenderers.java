package com.eternal130.tfcpfix.client;

import com.dunk.tfc.api.TFCBlocks;
import com.eternal130.tfcpfix.config.FixConfig;

import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Replaces TFC's foliage renderers with annotated subclasses after TFC has
 * registered them. The leaf, fruit-leaf and grass render types use the same
 * stateless handler. Branch, leaf litter and undergrowth also use the rotated
 * renderer's per-thread state, so they are only replaced when the rotation
 * state feature is active.
 */
@SideOnly(Side.CLIENT)
public final class FoliageRenderers {
    private static final String FEATURE_KEY = "performance.threadSafeFoliage";

    private FoliageRenderers() {
    }

    /**
     * Called at the end of TFC's {@code registerRenderInformation}. This runs
     * after the original handler registrations, so the two-argument overload
     * replaces each render type in place instead of allocating a new ID.
     */
    public static void install() {
        if (!FixConfig.isFeatureEnabled(FEATURE_KEY)) {
            return;
        }

        ThreadSafeBlockRenderHandler foliage = new ThreadSafeBlockRenderHandler();
        RenderingRegistry.registerBlockHandler(TFCBlocks.clayGrassRenderId, foliage);
        RenderingRegistry.registerBlockHandler(TFCBlocks.peatGrassRenderId, foliage);
        RenderingRegistry.registerBlockHandler(TFCBlocks.grassRenderId, foliage);
        RenderingRegistry.registerBlockHandler(TFCBlocks.leavesFruitRenderId, foliage);
        RenderingRegistry.registerBlockHandler(TFCBlocks.leavesNewFruitRenderId, foliage);
        RenderingRegistry.registerBlockHandler(TFCBlocks.leavesRenderId, foliage);

        if (RotationState.isAvailable()) {
            RenderingRegistry.registerBlockHandler(TFCBlocks.branchRenderId,
                    new ThreadSafeRenderBranch());
            RenderingRegistry.registerBlockHandler(TFCBlocks.leafLitterRenderId,
                    new ThreadSafeRenderLeafLitter());
            RenderingRegistry.registerBlockHandler(TFCBlocks.undergrowthRenderId,
                    new ThreadSafeRenderUndergrowth());
        }
    }
}
