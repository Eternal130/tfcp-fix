package com.eternal130.tfcpfix.mixins.late;

import com.eternal130.tfcpfix.client.WDMlaWaterPlantTitle;

import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * WDMla uses its native DefaultBlockInfoProvider title and removes the legacy
 * WAILA head line, which drops TFC+'s water-plant head name. Replace only the
 * native item name call for water plants; every other block keeps WDMla's
 * original display name.
 */
@Mixin(targets = "com.gtnewhorizons.wdmla.plugin.core.DefaultBlockInfoProvider", remap = false)
public class MixinWDMlaWaterPlantTitle {
    @Redirect(
            method = "appendTooltip(Lcom/gtnewhorizons/wdmla/api/ui/ITooltip;Lcom/gtnewhorizons/wdmla/api/accessor/BlockAccessor;)V",
            at = @At(value = "INVOKE",
                    target = "Lmcp/mobius/waila/overlay/DisplayUtil;itemDisplayNameShortFormatted(Lnet/minecraft/item/ItemStack;)Ljava/lang/String;",
                    remap = false),
            require = 1,
            remap = false)
    private static String tfcpfix$waterPlantTitle(ItemStack stack) {
        return WDMlaWaterPlantTitle.displayName(stack);
    }
}
