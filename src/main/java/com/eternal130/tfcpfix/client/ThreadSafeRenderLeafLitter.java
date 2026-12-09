package com.eternal130.tfcpfix.client;

import com.dunk.tfc.Render.Blocks.RenderLeafLitter;
import com.gtnewhorizons.angelica.api.ThreadSafeISBRH;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Leaf-litter renderer marked safe for Angelica's chunk-builder workers. It
 * only draws block faces through the rotated renderer and has no state of its
 * own.
 */
@SideOnly(Side.CLIENT)
@ThreadSafeISBRH(perThread = false)
public class ThreadSafeRenderLeafLitter extends RenderLeafLitter {
}
