package com.eternal130.tfcpfix;

import cpw.mods.fml.common.Mod;

@Mod(modid = TFCPFix.MODID, name = TFCPFix.NAME, version = TFCPFix.VERSION,
        dependencies = "required-after:terrafirmacraftplus@[0.89.1]")
public class TFCPFix {
    public static final String MODID = "tfcpfix";
    public static final String NAME = "TFCP Fix";
    public static final String VERSION = "0.1.0";

    // The mixin plugin loads config/tfcpfix.properties before any mixin is
    // transformed, so there is no pre-init configuration load here.
}
