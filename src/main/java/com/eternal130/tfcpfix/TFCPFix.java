package com.eternal130.tfcpfix;

import com.dunk.tfc.TerraFirmaCraft;
import com.eternal130.tfcpfix.network.CreativeInventoryClickPacket;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

@Mod(modid = TFCPFix.MODID, name = TFCPFix.NAME, version = TFCPFix.VERSION,
        dependencies = "required-after:terrafirmacraftplus@[0.89.1]")
public class TFCPFix {
    public static final String MODID = "tfcpfix";
    public static final String NAME = "TFCP Fix";
    public static final String VERSION = "0.1.0";

    // The mixin plugin loads config/tfcpfix.properties before any mixin is
    // transformed, so there is no pre-init configuration load here.
    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        // TFC has already created the pipeline but has not started packet
        // registration or sorting yet. Register before TFC's post-init sort so
        // both sides derive the same discriminator.
        TerraFirmaCraft.PACKET_PIPELINE.registerPacket(CreativeInventoryClickPacket.class);
    }
}
