package com.eternal130.tfcpfix.client;

import com.gtnewhorizons.angelica.api.ThreadSafeISBRH;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Log-pile renderer marked safe for Angelica's chunk-builder workers. The
 * parent keeps all per-draw state on the fresh rotated renderer of each call
 * and the face mask on the drawing thread, so one instance can serve every
 * worker.
 */
@SideOnly(Side.CLIENT)
@ThreadSafeISBRH(perThread = false)
public class ThreadSafeLogPileRenderer extends LogPileRenderer {
}
