package com.eternal130.tfcpfix.compat;

import java.lang.reflect.Method;

import cpw.mods.fml.common.Loader;
import net.minecraft.block.Block;

/**
 * Railcraft replaces lit fire with an invisible hidden heat block. TFC+'s kiln
 * logic compares blocks against air and fire around a log pile, so the
 * invisible block breaks the kiln shape. Railcraft is not a required
 * dependency: its classes are resolved reflectively and every failure is
 * treated as "not Railcraft".
 */
public final class RailcraftCompat {
    private static final String RAILCRAFT_MOD_ID = "Railcraft";
    private static final String HIDDEN_BLOCK_CLASS = "mods.railcraft.common.blocks.hidden.BlockHidden";

    private static boolean initialized;
    private static Method getBlockMethod;

    private RailcraftCompat() {}

    /**
     * Returns whether the block is Railcraft's hidden heat block. The reflected
     * lookup is cached after the first call because this runs from world tick
     * paths.
     */
    public static boolean isHiddenHeatBlock(Block block) {
        if (block == null) {
            return false;
        }
        if (!initialized) {
            initialize();
        }
        Method getBlock = getBlockMethod;
        if (getBlock == null) {
            return false;
        }
        try {
            return block == getBlock.invoke(null);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void initialize() {
        initialized = true;
        try {
            if (!Loader.isModLoaded(RAILCRAFT_MOD_ID)) {
                return;
            }
            Class<?> hiddenBlock = Class.forName(HIDDEN_BLOCK_CLASS);
            getBlockMethod = hiddenBlock.getMethod("getBlock");
        } catch (Throwable ignored) {
            getBlockMethod = null;
        }
    }
}
