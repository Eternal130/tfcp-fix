package com.eternal130.tfcpfix.mixin;

import com.eternal130.tfcpfix.config.FixConfig;

import org.spongepowered.asm.lib.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.io.File;
import java.util.List;
import java.util.Set;

/**
 * Applies the category and feature switches before any mixin is transformed. The plugin
 * must stay free of Minecraft and TerraFirmaCraft+ references because Mixin
 * loads it very early in the launch sequence.
 */
public class MixinConfigPlugin implements IMixinConfigPlugin {
    private static final String BLOCK_STONE_MIXIN =
            "com.eternal130.tfcpfix.mixin.crash.MixinBlockStone";
    private static final String WAILA_MIXIN =
            "com.eternal130.tfcpfix.mixin.gameplay.client.MixinWAILADataLocalization";

    private static boolean sideChecked;
    private static boolean clientSide;
    private static String sideName = "unknown";
    private static boolean wailaChecked;
    private static boolean wailaAvailable;

    @Override
    public void onLoad(String mixinPackage) {
        FixConfig.load(new File("config"));
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (!FixConfig.isMixinEnabled(mixinClassName)) {
            return false;
        }
        if (WAILA_MIXIN.equals(mixinClassName) && !isWailaAvailable()) {
            System.err.println("[tfcpfix] Skipping " + WAILA_MIXIN
                    + " because the optional WAILA API is absent.");
            return false;
        }
        if (BLOCK_STONE_MIXIN.equals(mixinClassName)) {
            if (isClientSide()) {
                return true;
            }
            // The guarded icon method is client-only and is stripped from the
            // dedicated server class. Applying the mixin there has no target.
            System.err.println("[tfcpfix] Skipping " + BLOCK_STONE_MIXIN
                    + " on physical side " + sideName
                    + "; the guarded icon method is client-only.");
            return false;
        }
        return true;
    }

    /**
     * Reads the physical side from FML's launch handler. This runs during
     * launch/config preparation, before the target class is transformed, so it
     * uses the already configured launch handler rather than the game-side
     * handler that is still initializing. A failed check must be reported
     * instead of silently disabling the client-side guard. Reflection keeps
     * this class free of compile-time Minecraft and FML references.
     */
    private static boolean isWailaAvailable() {
        if (!wailaChecked) {
            wailaChecked = true;
            try {
                Class.forName("mcp.mobius.waila.api.IWailaDataProvider");
                wailaAvailable = true;
            } catch (Throwable ignored) {
                wailaAvailable = false;
            }
        }
        return wailaAvailable;
    }

    private static boolean isClientSide() {
        if (!sideChecked) {
            sideChecked = true;
            try {
                Class<?> launchHandler = Class.forName("cpw.mods.fml.relauncher.FMLLaunchHandler");
                Object side = launchHandler.getMethod("side").invoke(null);
                if (side == null) {
                    throw new IllegalStateException("FMLLaunchHandler.side() returned null");
                }
                sideName = String.valueOf(side);
                clientSide = "CLIENT".equals(sideName);
            } catch (Throwable t) {
                sideName = "unknown";
                clientSide = false;
                System.err.println("[tfcpfix] Could not determine the physical side; "
                        + BLOCK_STONE_MIXIN + " will be skipped: " + t);
                t.printStackTrace(System.err);
            }
        }
        return clientSide;
    }

    @Override
    public void acceptTargets(Set<String> targetNames, Set<String> mixinNames) {
        // No cross-mixin target coordination is needed.
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        // No pre-apply processing is needed.
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        // No post-apply processing is needed.
    }
}
