package com.eternal130.tfcpfix.mixin;

import com.eternal130.tfcpfix.config.FixConfig;

import org.spongepowered.asm.lib.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.io.File;
import java.util.List;
import java.util.Set;

/**
 * Applies the category switches before any mixin is transformed. The plugin
 * must stay free of Minecraft and TerraFirmaCraft+ references because Mixin
 * loads it very early in the launch sequence.
 */
public class MixinConfigPlugin implements IMixinConfigPlugin {
    private static final String[] CATEGORIES = { "crash", "performance", "gameplay", "assets" };

    private static final String BLOCK_STONE_MIXIN =
            "com.eternal130.tfcpfix.mixin.crash.MixinBlockStone";

    private static boolean sideChecked;
    private static boolean clientSide;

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
        for (String category : CATEGORIES) {
            if (mixinClassName.contains("mixin." + category + ".")) {
                if (!FixConfig.isEnabled(category)) {
                    return false;
                }
            }
        }
        if (BLOCK_STONE_MIXIN.equals(mixinClassName)) {
            // The guarded icon method is client-only and is stripped from the
            // dedicated server class. Applying the mixin there has no target.
            return isClientSide();
        }
        return true;
    }

    /**
     * Reads the physical side through FML lazily. Reflection keeps this class
     * free of compile-time Minecraft and FML references; it is only called when
     * the block stone mixin is considered, after the game has started.
     */
    private static boolean isClientSide() {
        if (!sideChecked) {
            sideChecked = true;
            try {
                Class<?> handler = Class.forName("cpw.mods.fml.common.FMLCommonHandler");
                Object instance = handler.getMethod("instance").invoke(null);
                Object side = handler.getMethod("getSide").invoke(instance);
                clientSide = "CLIENT".equals(String.valueOf(side));
            } catch (Throwable ignored) {
                // Without a reliable side answer, skip the client-only guard.
                clientSide = false;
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
