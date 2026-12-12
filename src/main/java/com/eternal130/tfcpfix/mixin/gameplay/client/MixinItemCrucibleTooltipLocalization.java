package com.eternal130.tfcpfix.mixin.gameplay.client;

import com.dunk.tfc.Items.ItemBlocks.ItemCrucible;
import com.eternal130.tfcpfix.core.TooltipLocalization;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * ItemCrucible builds its alloy tooltip in readFromItemNBT rather than
 * addInformation. Translate the alloy name there as well.
 */
@Mixin(value = ItemCrucible.class, remap = false)
public class MixinItemCrucibleTooltipLocalization {
    @Redirect(method = "readFromItemNBT",
            at = @At(value = "INVOKE",
                    target = "Ljava/util/List;add(Ljava/lang/Object;)Z",
                    remap = false),
            require = 1)
    private boolean tfcpfix$localizeAlloyTooltip(List list, Object value) {
        return list.add(value instanceof String
                ? TooltipLocalization.localize((String) value)
                : value);
    }
}
