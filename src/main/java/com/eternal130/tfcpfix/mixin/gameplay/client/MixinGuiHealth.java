package com.eternal130.tfcpfix.mixin.gameplay.client;

import com.dunk.tfc.Core.TFC_Core;
import com.dunk.tfc.GUI.GuiHealth;
import com.llamalad7.mixinextras.sugar.Local;

import net.minecraft.util.StringUtils;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * The health screen prints a fixed fracture key and feeds the slash-wound
 * timer to the piercing-wound line, so it always says the same severity and
 * treatment and shows the wrong elapsed time. Build the fracture key from the
 * stored severity and treatment, and use the piercing timer for its own line.
 */
@Mixin(value = GuiHealth.class, remap = false)
public class MixinGuiHealth {
    // 0.89.1: ordinal 8 is the hardcoded crush-key translate call.
    @Redirect(
            method = "drawGuiContainerForegroundLayer",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/dunk/tfc/Core/TFC_Core;"
                            + "translate(Ljava/lang/String;)Ljava/lang/String;",
                    ordinal = 8,
                    remap = false),
            remap = true,
            require = 1)
    private static String tfcpfix$crushWoundKey(String key,
            @Local(index = 9) int crushWoundSev,
            @Local(index = 10) int crushWoundTreat) {
        return TFC_Core.translate(
                "gui.crushWoundLong" + crushWoundSev + ":" + crushWoundTreat);
    }

    // 0.89.1: ordinal 1 is the pierce-wound ticksToElapsedTime call.
    @Redirect(
            method = "drawGuiContainerForegroundLayer",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/util/StringUtils;"
                            + "ticksToElapsedTime(I)Ljava/lang/String;",
                    ordinal = 1),
            remap = true,
            require = 1)
    private static String tfcpfix$pierceElapsedTime(int slashWound,
            @Local(index = 5) int pierceWound) {
        return StringUtils.ticksToElapsedTime(pierceWound);
    }
}
