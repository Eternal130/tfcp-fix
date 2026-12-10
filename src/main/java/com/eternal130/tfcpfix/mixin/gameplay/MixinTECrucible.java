package com.eternal130.tfcpfix.mixin.gameplay;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import com.dunk.tfc.Core.Metal.Alloy;
import com.dunk.tfc.Core.Metal.AlloyManager;
import com.dunk.tfc.Core.Metal.AlloyMetal;
import com.dunk.tfc.Core.Metal.MetalPair;
import com.dunk.tfc.Core.Metal.MetalRegistry;
import com.dunk.tfc.Core.TFC_Core;
import com.dunk.tfc.Items.ItemMeltedMetal;
import com.dunk.tfc.Items.Pottery.ItemPotteryMoldBase;
import com.dunk.tfc.TileEntities.NetworkTileEntity;
import com.dunk.tfc.TileEntities.TECrucible;
import com.dunk.tfc.TileEntities.TEForge;
import com.dunk.tfc.api.Constant.Global;
import com.dunk.tfc.api.Interfaces.ISmeltable;
import com.dunk.tfc.api.Metal;
import com.dunk.tfc.api.TFCBlocks;
import com.dunk.tfc.api.TFCItems;
import com.dunk.tfc.api.TFCOptions;
import com.dunk.tfc.api.TFC_ItemHeat;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

/**
 * The crucible turned an unshaped metal item's damage into {@code damage + 1}
 * and compared it with {@code maxDamage - 1}. At the top of the range that step
 * overlapped the full row: a two-unit item was consumed twice and replaced
 * while a one-unit item could be accepted twice. The crucible now reads the
 * stored unit count, consumes exactly one unit, writes the canonical remainder
 * through the mold API, and replaces the mold only when the last unit is taken.
 */
@Mixin(value = TECrucible.class, remap = false)
public abstract class MixinTECrucible extends NetworkTileEntity {
    @Shadow(remap = false)
    public Map<String, MetalPair> metals;

    @Shadow(remap = false)
    public Alloy currentAlloy;

    @Shadow(remap = false)
    public int temperature;

    @Shadow(remap = false)
    private float tempTemperature;

    @Shadow(remap = false)
    public ItemStack[] storage;

    @Shadow(remap = false)
    public byte inputTick;

    @Shadow(remap = false)
    private byte inputTickLimit;

    @Shadow(remap = false)
    public byte outputTick;

    @Shadow(remap = false)
    public byte tempTick;

    @Shadow(remap = false)
    private int cookDelay;

    protected MixinTECrucible() {
        super();
    }

    @Shadow(remap = false)
    public abstract float getTotalHeatCapacity();

    @Shadow(remap = false)
    public abstract float getTotalMetal();

    @Shadow(remap = false)
    public abstract boolean addMetal(Metal m, float amt);

    @Shadow(remap = false)
    public abstract void updateGui(byte action);

    @Shadow(remap = false)
    public abstract boolean drainOutput(float amount);

    @Shadow(remap = false)
    private void updateCurrentAlloy() {
        throw new AssertionError();
    }

    /**
     * Runs the crucible's heat, melting and output logic against unit counts.
     *
     * @author TFCP Fix
     * @reason The damage step was one unit short at the top of the range and
     *         could consume the last unit twice.
     */
    @Overwrite(remap = true)
    public void updateEntity() {
        if (!worldObj.isRemote) {
            inputTick++;
            outputTick++;
            tempTick++;

            if (cookDelay > 0) {
                cookDelay--;
            }

            /* Heat the crucible based on the forge beneath it. */
            if (worldObj.getBlock(xCoord, yCoord - 1, zCoord) == TFCBlocks.forge) {
                TEForge te = (TEForge) worldObj.getTileEntity(xCoord, yCoord - 1, zCoord);
                if (te.fireTemp >= 1 && TFCOptions.enableDebugMode) {
                    temperature = 2000;
                } else {
                    float hc = this.getTotalHeatCapacity();
                    float a = this.getTotalMetal();
                    tempTemperature += (((te.fireTemp - temperature) / 1000)
                            / (hc > 0 ? hc : (1 * a > 0 ? a : 1)));
                    if (Math.abs(tempTemperature) > 1) {
                        temperature += (int) tempTemperature;
                        tempTemperature -= (int) tempTemperature;
                    }
                }
            }
            ItemStack stackToSmelt = storage[0];
            if (stackToSmelt != null) {
                Item itemToSmelt = stackToSmelt.getItem();

                if (itemToSmelt instanceof ItemMeltedMetal && TFC_ItemHeat.getIsLiquid(storage[0])) {
                    if (inputTick > inputTickLimit) {
                        Metal inputMetal = MetalRegistry.instance.getMetalFromItem(itemToSmelt);

                        if (inputMetal != Global.SILICA && inputMetal != Global.LIME
                                && inputMetal != Global.SODA) {
                            // Consume one unit and write the canonical
                            // remainder; damage arithmetic is one unit short at
                            // the top of the range.
                            int units = ((ItemPotteryMoldBase) itemToSmelt).getUnits(stackToSmelt);
                            if (currentAlloy != null && currentAlloy.outputType != null
                                    && inputMetal.equals(currentAlloy.outputType)) {
                                float totalMetal = this.getTotalMetal();
                                if (units > 1) {
                                    this.addMetal(inputMetal, (short) 1);
                                    ((ItemPotteryMoldBase) itemToSmelt).setToMinimumUnits(stackToSmelt);
                                    ((ItemPotteryMoldBase) itemToSmelt).addUnits(stackToSmelt, units - 1);
                                } else {
                                    storage[0] = new ItemStack(TFCItems.ceramicMold, 1, 1);
                                    this.addMetal(inputMetal, (short) Math.max(0, units));
                                }
                                temperature = (int) (((temperature * totalMetal)
                                        + (TFC_ItemHeat.getTemp(stackToSmelt))) / this.getTotalMetal());
                            } else {
                                if (units > 1) {
                                    this.addMetal(inputMetal, (short) 1);
                                    ((ItemPotteryMoldBase) itemToSmelt).setToMinimumUnits(stackToSmelt);
                                    ((ItemPotteryMoldBase) itemToSmelt).addUnits(stackToSmelt, units - 1);
                                } else {
                                    storage[0] = new ItemStack(TFCItems.ceramicMold, 1, 1);
                                    this.addMetal(inputMetal, (short) Math.max(0, units));
                                }
                                temperature = (int) Math.max(TFC_ItemHeat.getTemp(stackToSmelt),
                                        temperature);
                            }
                            inputTick = 0;
                            updateGui((byte) 0);
                        }
                    }
                } else if (itemToSmelt instanceof ISmeltable
                        && ((ISmeltable) itemToSmelt).isSmeltable(stackToSmelt)
                        && !TFC_Core.isOreIron(stackToSmelt)
                        && temperature >= TFC_ItemHeat.isCookable(stackToSmelt) && cookDelay == 0) {
                    Metal mType = ((ISmeltable) itemToSmelt).getMetalType(stackToSmelt);
                    if (mType != Global.SILICA && mType != Global.LIME && mType != Global.SODA) {
                        short amount = ((ISmeltable) itemToSmelt).getMetalReturnAmount(stackToSmelt);
                        if (addMetal(mType, amount)) {
                            temperature = (int) (((temperature * (this.getTotalMetal() - amount))
                                    + (amount * TFC_ItemHeat.getTemp(stackToSmelt)))
                                    / this.getTotalMetal());
                            cookDelay = 40;
                            if (stackToSmelt.stackSize == 1
                                    && stackToSmelt.getItem() instanceof ItemPotteryMoldBase) {
                                storage[0].setItemDamage(1);
                            } else {
                                if (stackToSmelt.stackSize <= 1) {
                                    storage[0] = null;
                                } else {
                                    storage[0].stackSize--;
                                }
                            }
                            updateGui((byte) 0);
                        }
                    }
                }
            }
            // Metal output handling.
            if (currentAlloy != null && storage[1] != null && currentAlloy.outputType != null
                    && outputTick >= 2
                    && temperature >= TFC_ItemHeat.isCookable(currentAlloy.outputType)) {
                if (storage[1].getItem() instanceof ItemPotteryMoldBase
                        && currentAlloy.outputType.isValidMold(storage[1])
                        && ((ItemPotteryMoldBase) (storage[1].getItem())).isValidMold(storage[1])) {
                    int u = ((ItemPotteryMoldBase) (storage[1].getItem())).getUnits(storage[1]);
                    ItemStack ii = new ItemStack(
                            currentAlloy.outputType.getResultFromMold(storage[1].getItem()), 1, 0);
                    ii.setItemDamage(currentAlloy.outputType.getBaseValueForResult(storage[1].getItem()));
                    ii = ((ItemPotteryMoldBase) (ii.getItem())).setToMinimumUnits(ii);
                    ii = ((ItemPotteryMoldBase) (ii.getItem())).addUnits(ii, 1 + u);
                    storage[1] = ii;
                    TFC_ItemHeat.setTemp(storage[1], temperature);
                    drainOutput(1.0f);
                    updateGui((byte) 1);
                }
                outputTick = 0;
            }

            if (currentAlloy != null && this.getTotalMetal() < 1) {
                metals = new HashMap<String, MetalPair>();
                updateCurrentAlloy();
                this.updateGui((byte) 2);
                currentAlloy = null;
            }

            if (storage[1] != null && storage[1].stackSize <= 0) {
                storage[1].stackSize = 1;
            }
            if (inputTick > inputTickLimit) {
                inputTick = 0;
            }
            if (outputTick >= 2) {
                outputTick = 0;
            }
        }
    }
}
