package com.eternal130.tfcpfix.client;

import com.dunk.tfc.Render.Blocks.RenderUndergrowth;
import com.gtnewhorizons.angelica.api.ThreadSafeISBRH;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Undergrowth renderer marked safe for Angelica's chunk-builder workers. Its
 * inherited rotation constants are written once by the constructor and only
 * read while rendering; the GL scaling in the world path is gated by
 * {@code MixinRenderUndergrowthGL}.
 */
@SideOnly(Side.CLIENT)
@ThreadSafeISBRH(perThread = false)
public class ThreadSafeRenderUndergrowth extends RenderUndergrowth {
}
