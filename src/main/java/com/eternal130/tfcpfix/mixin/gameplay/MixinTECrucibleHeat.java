package com.eternal130.tfcpfix.mixin.gameplay;

import com.dunk.tfc.Core.TFC_Climate;
import com.dunk.tfc.TileEntities.NetworkTileEntity;
import com.dunk.tfc.TileEntities.TECrucible;
import com.dunk.tfc.api.Interfaces.ISmeltable;
import com.dunk.tfc.api.Metal;
import com.dunk.tfc.api.TFCBlocks;
import com.dunk.tfc.api.TFC_ItemHeat;
import com.eternal130.tfcpfix.core.CrucibleMelt;

import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * A crucible without a forge kept its last temperature forever, so an old batch
 * could keep melting cold items. Metal chunks and scraps also have no
 * HeatIndex, so {@code TFC_ItemHeat.isCookable} returned {@code -1} and they
 * only melted once the crucible happened to reach zero degrees. Cool an
 * unheated crucible towards the ambient temperature and fall back to the
 * metal's melting point when the item has no cookable temperature.
 *
 * <p>Applied after the metal-unit {@code @Overwrite} so both hooks land in the
 * final {@code updateEntity} body regardless of whether that feature is on.</p>
 */
@Mixin(value = TECrucible.class, remap = false, priority = 1100)
public abstract class MixinTECrucibleHeat extends NetworkTileEntity {
    @Shadow(remap = false)
    public int temperature;

    @Shadow(remap = false)
    public byte tempTick;

    protected MixinTECrucibleHeat() {
        super();
    }

    @Redirect(
            method = "updateEntity",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/dunk/tfc/api/TFC_ItemHeat;isCookable(Lnet/minecraft/item/ItemStack;)F",
                    remap = false),
            remap = true,
            require = 1)
    private static float tfcpfix$meltTemperature(ItemStack stack) {
        float cookable = TFC_ItemHeat.isCookable(stack);
        boolean smeltable = stack != null && stack.getItem() instanceof ISmeltable;
        float meltingPoint = 0.0F;
        if (smeltable) {
            Metal metal = ((ISmeltable) stack.getItem()).getMetalType(stack);
            if (metal != null) {
                meltingPoint = metal.getMeltingPoint();
            }
        }
        return CrucibleMelt.resolve(cookable, smeltable, meltingPoint);
    }

    @Inject(method = "updateEntity", at = @At("RETURN"), remap = true, require = 1)
    private void tfcpfix$coolWithoutForge(CallbackInfo ci) {
        if (worldObj.isRemote) {
            return;
        }
        if (worldObj.getBlock(xCoord, yCoord - 1, zCoord) == TFCBlocks.forge) {
            return;
        }
        if (temperature > 0 && tempTick > 22) {
            tempTick = 0;
            int ambient = (int) TFC_Climate.getHeightAdjustedTemp(worldObj, xCoord, yCoord, zCoord);
            if (temperature > ambient) {
                temperature--;
            }
        }
    }
}
