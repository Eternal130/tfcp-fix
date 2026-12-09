package com.eternal130.tfcpfix.client;

import com.dunk.tfc.Handlers.Client.BlockRenderHandler;
import com.gtnewhorizons.angelica.api.ThreadSafeISBRH;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * The same world renderer as TFC's block handler for the leaf, fruit-leaf and
 * grass render types. The parent class is stateless, so one instance can mesh
 * several chunks on Angelica's worker threads at the same time.
 */
@SideOnly(Side.CLIENT)
@ThreadSafeISBRH(perThread = false)
public class ThreadSafeBlockRenderHandler extends BlockRenderHandler {
}
