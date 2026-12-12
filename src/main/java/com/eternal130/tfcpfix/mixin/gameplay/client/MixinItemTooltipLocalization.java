package com.eternal130.tfcpfix.mixin.gameplay.client;

import com.dunk.tfc.Items.ItemBlocks.ItemSoil;
import com.dunk.tfc.Items.ItemBlocks.ItemStone;
import com.dunk.tfc.Items.ItemMud;
import com.dunk.tfc.Items.ItemMudBrick;
import com.eternal130.tfcpfix.core.TooltipLocalization;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * TFC hard-codes stone, soil and alloy names in item tooltips. The fixed
 * language files provide translated {@code <name>.name} keys; translate the
 * strings as they are added so the language overlay also affects tooltips.
 */
@Mixin(value = {ItemStone.class, ItemSoil.class, ItemMud.class, ItemMudBrick.class}, remap = false)
public class MixinItemTooltipLocalization {
    @Redirect(method = "addInformation", remap = true,
            at = @At(value = "INVOKE",
                    target = "Ljava/util/List;add(Ljava/lang/Object;)Z",
                    remap = false),
            require = 1)
    private boolean tfcpfix$localizeTooltip(List list, Object value) {
        return list.add(value instanceof String
                ? TooltipLocalization.localize((String) value)
                : value);
    }
}
