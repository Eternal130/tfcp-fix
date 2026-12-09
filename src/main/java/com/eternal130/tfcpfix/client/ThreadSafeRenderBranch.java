package com.eternal130.tfcpfix.client;

import com.dunk.tfc.Render.Blocks.RenderBranch;
import com.gtnewhorizons.angelica.api.ThreadSafeISBRH;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Branch renderer marked safe for Angelica's chunk-builder workers. The
 * inherited constants are read-only and the inherited rotation fields belong
 * to the rotated renderer instance created inside the method.
 */
@SideOnly(Side.CLIENT)
@ThreadSafeISBRH(perThread = false)
public class ThreadSafeRenderBranch extends RenderBranch {
}
