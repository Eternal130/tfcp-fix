package com.eternal130.tfcpfix.mixin.performance;

import com.dunk.tfc.TileEntities.NetworkTileEntity;
import com.dunk.tfc.TileEntities.TERoad;

import net.minecraft.nbt.NBTTagCompound;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Roads have no tick logic, so keeping one in the per-tick tile-entity list is
 * pure overhead. Most roads are a full-height dirt layer with no gravel,
 * stone or mortar; omit those defaults from NBT and restore them when an old
 * or compact save is read.
 *
 * <p>The mixin extends the tile entity's superclass so the compiler resolves
 * the inherited {@code canUpdate} override and the reobfuscated method takes
 * the SRG name.</p>
 */
@Mixin(value = TERoad.class, remap = false)
public abstract class MixinTERoadTick extends NetworkTileEntity {
    @Shadow
    private int dirtID;

    @Shadow
    private int gravelID;

    @Shadow
    private int stoneID;

    @Shadow
    private float roadHeight;

    @Shadow
    private boolean mortar;

    @Override
    public boolean canUpdate() {
        return false;
    }

    @Inject(method = "readFromNBT", at = @At("RETURN"), remap = true)
    private void tfcpfix$readNbtDefaults(NBTTagCompound nbt, CallbackInfo ci) {
        if (!nbt.hasKey("dirtID")) {
            dirtID = -1;
        }
        if (!nbt.hasKey("gravelID")) {
            gravelID = -1;
        }
        if (!nbt.hasKey("stoneID")) {
            stoneID = -1;
        }
        // The original read already turns a missing or zero roadHeight into 1.
    }

    @Inject(method = "writeToNBT", at = @At("RETURN"), remap = true)
    private void tfcpfix$trimNbtDefaults(NBTTagCompound nbt, CallbackInfo ci) {
        if (dirtID >= 0) {
            nbt.setInteger("dirtID", dirtID);
        } else {
            nbt.removeTag("dirtID");
        }
        if (gravelID >= 0) {
            nbt.setInteger("gravelID", gravelID);
        } else {
            nbt.removeTag("gravelID");
        }
        if (stoneID >= 0) {
            nbt.setInteger("stoneID", stoneID);
        } else {
            nbt.removeTag("stoneID");
        }
        if (mortar) {
            nbt.setBoolean("mortar", true);
        } else {
            nbt.removeTag("mortar");
        }
        if (roadHeight != 1f) {
            nbt.setFloat("roadHeight", roadHeight);
        } else {
            nbt.removeTag("roadHeight");
        }
        nbt.removeTag("halfHeight");
    }
}
