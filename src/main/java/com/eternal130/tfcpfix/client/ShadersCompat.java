package com.eternal130.tfcpfix.client;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Detects whether a shader backend (Iris through Angelica, OptiFine or
 * ShadersMod) is active.
 *
 * The chiseled block renderers cache and replay per-vertex brightness and
 * colour instead of taking the standard block render path. That bypasses the
 * shader pipeline's per-vertex attribute injection, which turns chiseled
 * blocks solid black while shaders are enabled. When a shader pack is active
 * the renderers use the standard block path instead.
 *
 * The shader mod is looked up by reflection so this addon has no hard
 * dependency on any of them. The provider is resolved once and cached, while
 * the active-pack query runs on every call so toggling shaders at runtime is
 * honored.
 */
@SideOnly(Side.CLIENT)
public final class ShadersCompat {
    private static final int PROVIDER_UNCHECKED = 0;
    private static final int PROVIDER_NOT_FOUND = 1;
    private static final int PROVIDER_IRIS = 2;
    private static final int PROVIDER_OPTIFINE = 3;
    private static final int PROVIDER_SHADERSMOD = 4;

    private static int provider = PROVIDER_UNCHECKED;
    private static Method irisGetInstance;
    private static Method irisIsShaderPackInUse;
    private static Method optifineMethod;
    private static Field shadersmodField;

    private ShadersCompat() {
    }

    private static void init() {
        if (provider != PROVIDER_UNCHECKED) {
            return;
        }

        try {
            Class<?> clazz = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            irisGetInstance = clazz.getMethod("getInstance");
            irisIsShaderPackInUse = clazz.getMethod("isShaderPackInUse");
            provider = PROVIDER_IRIS;
            return;
        } catch (Throwable ignored) {
            // Try the next provider.
        }

        try {
            Class<?> clazz = Class.forName("net.optifine.Config");
            optifineMethod = clazz.getMethod("isShaders");
            provider = PROVIDER_OPTIFINE;
            return;
        } catch (Throwable ignored) {
            // Try the next provider.
        }

        try {
            Class<?> clazz = Class.forName("shadersmod.client.Shaders");
            shadersmodField = clazz.getDeclaredField("shaderPack");
            shadersmodField.setAccessible(true);
            provider = PROVIDER_SHADERSMOD;
            return;
        } catch (Throwable ignored) {
            // No supported shader mod is present.
        }

        provider = PROVIDER_NOT_FOUND;
    }

    /**
     * @return true if a shader pack is active; false when no supported shader
     *         mod is installed, shaders are off, or the shader mod cannot be
     *         queried. A false result keeps the existing cached render path.
     */
    public static boolean isShadersEnabled() {
        init();
        switch (provider) {
            case PROVIDER_IRIS:
                try {
                    Object instance = irisGetInstance.invoke(null);
                    Object result = irisIsShaderPackInUse.invoke(instance);
                    return result instanceof Boolean && (Boolean) result;
                } catch (Throwable e) {
                    return false;
                }
            case PROVIDER_OPTIFINE:
                try {
                    Object result = optifineMethod.invoke(null);
                    return result instanceof Boolean && (Boolean) result;
                } catch (Throwable e) {
                    return false;
                }
            case PROVIDER_SHADERSMOD:
                try {
                    return shadersmodField.get(null) != null;
                } catch (Throwable e) {
                    return false;
                }
            default:
                return false;
        }
    }
}
