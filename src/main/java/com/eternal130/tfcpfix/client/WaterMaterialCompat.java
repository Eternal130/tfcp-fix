package com.eternal130.tfcpfix.client;

import java.lang.reflect.Method;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;

/**
 * Lets a block renderer give part of its geometry the shader material ID of a
 * water block. Angelica/Iris exposes this through its optional API class; the
 * lookup is reflective so TFCP Fix has no compile-time dependency on Iris and
 * silently does nothing when shaders are off or Iris is not installed.
 */
@SideOnly(Side.CLIENT)
public final class WaterMaterialCompat {
    private static boolean resolved;
    private static Method setOverride;
    private static Method resetOverride;

    private WaterMaterialCompat() {
    }

    /**
     * @return true when the override was applied and {@link #end()} must be
     *         called; false when no shader material override is available.
     */
    public static boolean begin(Block block, int meta) {
        if (block == null || !ShadersCompat.isShadersEnabled()) {
            return false;
        }
        resolve();
        if (setOverride == null) {
            return false;
        }
        try {
            setOverride.invoke(null, block, meta);
            return true;
        } catch (Throwable e) {
            return false;
        }
    }

    /** Restores the previous shader material ID. Safe to call when inactive. */
    public static void end() {
        if (resetOverride == null) {
            return;
        }
        try {
            resetOverride.invoke(null);
        } catch (Throwable ignored) {
            // Nothing useful to do while restoring the caller's shader state.
        }
    }

    private static void resolve() {
        if (resolved) {
            return;
        }
        resolved = true;
        try {
            Class<?> iris = Class.forName("net.coderbot.iris.Iris");
            Method set = iris.getMethod("setShaderMaterialOverride", Block.class, int.class);
            Method reset = iris.getMethod("resetShaderMaterialOverride");
            setOverride = set;
            resetOverride = reset;
        } catch (Throwable ignored) {
            setOverride = null;
            resetOverride = null;
        }
    }
}
