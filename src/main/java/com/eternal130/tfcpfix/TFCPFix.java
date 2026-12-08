package com.eternal130.tfcpfix;

import com.eternal130.tfcpfix.config.FixConfig;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

@Mod(modid = TFCPFix.MODID, name = TFCPFix.NAME, version = TFCPFix.VERSION,
        dependencies = "required-after:terrafirmacraftplus@[0.89.1]")
public class TFCPFix {
    public static final String MODID = "tfcpfix";
    public static final String NAME = "TFCP Fix";
    public static final String VERSION = "0.1.0";

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        FixConfig.load(event.getModConfigurationDirectory());
    }
}
