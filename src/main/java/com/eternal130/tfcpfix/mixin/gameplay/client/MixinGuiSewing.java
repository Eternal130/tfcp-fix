package com.eternal130.tfcpfix.mixin.gameplay.client;

import com.dunk.tfc.GUI.GuiContainerTFC;
import com.dunk.tfc.GUI.GuiSewing;
import com.dunk.tfc.api.TFCItems;

import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Validates the sewing canvas while stitching and resets the validation
 * state with the GUI. Every stitch re-checks the canvas right away so the
 * red and green guides follow the needle live, but the craft itself still
 * only fires once the needle is put away. The canvas handle is per-GUI state
 * instead of a shared static so a reset cannot leak one recipe's canvas into
 * the next.
 */
@Mixin(value = GuiSewing.class, remap = false)
public abstract class MixinGuiSewing extends GuiContainerTFC {
    @Shadow(remap = false)
    private boolean[][] sewnPoints;

    @Shadow(remap = false)
    private boolean[][] invalids;

    @Shadow(remap = false)
    private int[][] invalidZones;

    @Shadow(remap = false)
    private int lastX;

    @Shadow(remap = false)
    private int lastY;

    @Shadow(remap = false)
    private boolean hasStitchesSinceLastCheck;

    @Shadow(remap = false)
    private boolean stitchesChanged;

    @Shadow(remap = false)
    private double sewScale;

    @Unique
    private boolean completeReady = false;

    @Unique
    private boolean slotsLocked = false;

    @Unique
    private ResourceLocation tfcpfix$currentTexture;

    protected MixinGuiSewing(Container container, int xSize, int ySize) {
        super(container, xSize, ySize);
    }

    @Shadow(remap = false)
    private boolean hasStithces() {
        return false;
    }

    @Shadow(remap = false)
    private boolean checkStitches() {
        return false;
    }

    @Shadow(remap = false)
    private Object[] validateStitches() {
        return null;
    }

    @Shadow(remap = false)
    public void setSewingRecipe(int index) {
    }

    /**
     * Replenishes a bare needle on the cursor, re-validates the canvas on
     * every stitch change, and fires the craft once the needle is put away
     * with a complete pattern. A missing recipe clears the guides instead of
     * crashing on the validation result.
     *
     * @author TFCP Fix
     * @reason Validate live while stitching and only craft on a complete pattern.
     */
    @Overwrite(remap = true)
    public void updateScreen() {
        ItemStack is = this.mc.thePlayer.inventory.getItemStack();
        if (is != null && (is.getItem() == TFCItems.boneNeedle || is.getItem() == TFCItems.ironNeedle)) {
            // Ask the server if the needle could be replenished
            this.mc.playerController.windowClick(this.inventorySlots.windowId, -5026, -1, 0, this.mc.thePlayer);
        }
        if (stitchesChanged) {
            stitchesChanged = false;
            boolean hasStitches = hasStithces();
            Object[] results = validateStitches();
            if (results != null) {
                invalids = (boolean[][]) results[0];
                invalidZones = (int[][]) results[1];
                completeReady = invalids != null && checkStitches() && invalidZones.length == 0;
            } else {
                invalids = null;
                invalidZones = null;
                completeReady = false;
            }
            // Keep the input slots locked whenever stitches exist, and only send
            // the click when the state actually changes.
            if (hasStitches != slotsLocked) {
                this.mc.playerController.windowClick(this.inventorySlots.windowId, -5024, hasStitches ? -1 : -2, -1,
                        this.mc.thePlayer);
                slotsLocked = hasStitches;
            }
        }
        if (is == null && completeReady) {
            completeReady = false;
            this.mc.playerController.windowClick(this.inventorySlots.windowId, -5023, -1, -1, this.mc.thePlayer);
        }
    }

    /**
     * Clears the canvas, the guides, and the pending validation so the first
     * click after the craft cannot re-validate with no recipe.
     *
     * @author TFCP Fix
     * @reason A reset must cancel the pending validation along with the stitches.
     */
    @Overwrite
    public void reset() {
        sewnPoints = new boolean[(int) Math.round(164 / sewScale)][(int) Math.round(98 / sewScale)];
        lastX = lastY = -1;
        invalids = null;
        stitchesChanged = false;
        hasStitchesSinceLastCheck = false;
        completeReady = false;
        slotsLocked = false;
        invalidZones = null;
        setSewingRecipe(-1);
    }

    /**
     * Reads the per-GUI canvas handle for the background layer.
     */
    @Redirect(
            method = "drawGuiContainerBackgroundLayer(FII)V",
            at = @At(
                    value = "FIELD",
                    target = "Lcom/dunk/tfc/GUI/GuiSewing;currentTexture:Lnet/minecraft/util/ResourceLocation;",
                    opcode = Opcodes.GETSTATIC,
                    remap = false),
            remap = true,
            require = 2)
    private ResourceLocation tfcpfix$readCurrentTexture() {
        return this.tfcpfix$currentTexture;
    }

    /**
     * Writes the per-GUI canvas handle when the recipe changes.
     */
    @Redirect(
            method = "setSewingRecipe(I)V",
            at = @At(
                    value = "FIELD",
                    target = "Lcom/dunk/tfc/GUI/GuiSewing;currentTexture:Lnet/minecraft/util/ResourceLocation;",
                    opcode = Opcodes.PUTSTATIC,
                    remap = false),
            remap = false,
            require = 2)
    private void tfcpfix$writeCurrentTexture(ResourceLocation texture) {
        this.tfcpfix$currentTexture = texture;
    }
}
