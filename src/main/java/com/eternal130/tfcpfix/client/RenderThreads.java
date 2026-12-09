package com.eternal130.tfcpfix.client;

import net.minecraft.client.Minecraft;

/**
 * Answers which thread is currently rendering. Angelica moves some block
 * renderers to chunk-builder workers; only the client thread may issue GL
 * calls or touch the original client-side renderer state.
 */
public final class RenderThreads {
    private RenderThreads() {}

    /**
     * True on the client thread. Returns false when Minecraft has not been
     * created yet, which also covers the early static initialiser of a TFC
     * renderer.
     */
    public static boolean isClientThread() {
        Minecraft minecraft = Minecraft.getMinecraft();
        return minecraft != null && minecraft.func_152345_ab();
    }
}
