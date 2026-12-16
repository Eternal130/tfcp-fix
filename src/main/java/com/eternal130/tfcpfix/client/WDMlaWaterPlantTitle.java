package com.eternal130.tfcpfix.client;

import com.dunk.tfc.Blocks.Flora.BlockWaterPlant;
import com.dunk.tfc.Core.TFC_Core;
import com.dunk.tfc.api.TFCBlocks;
import com.eternal130.tfcpfix.core.WaterPlantTitle;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

import java.lang.reflect.Method;

/**
 * WDMla's compatibility layer drops the first legacy WAILA head line, so
 * TFC+'s {@code WAILAData.waterPlantHead} name for cattails and pond weed is
 * discarded and WDMla's own title shows the shared SeaGrassStill name. Mirror
 * that head rule for the native title. Every other block uses WDMla's original
 * display name.
 */
@SideOnly(Side.CLIENT)
public final class WDMlaWaterPlantTitle {
    private static volatile Method itemDisplayNameShortFormatted;
    private static volatile Method rayTracingInstance;
    private static volatile Method rayTracingGetTarget;

    private WDMlaWaterPlantTitle() {
    }

    public static String displayName(ItemStack stack) {
        if (stack == null) {
            return "";
        }
        String waterPlantName = waterPlantTitle(stack);
        if (waterPlantName != null) {
            return waterPlantName;
        }
        return originalDisplayName(stack);
    }

    private static String waterPlantTitle(ItemStack stack) {
        if (stack.getItem() != Item.getItemFromBlock(TFCBlocks.waterPlant)) {
            return null;
        }
        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft == null || minecraft.theWorld == null) {
            return null;
        }
        MovingObjectPosition hit = targetHit(minecraft);
        if (hit == null || hit.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) {
            return null;
        }
        World world = minecraft.theWorld;
        Block block = world.getBlock(hit.blockX, hit.blockY, hit.blockZ);
        if (!(block instanceof BlockWaterPlant)) {
            return null;
        }
        boolean freshWater = TFC_Core.isFreshWater(
                world.getBlock(hit.blockX, hit.blockY + 1, hit.blockZ));
        boolean airTwoAbove = world.isAirBlock(hit.blockX, hit.blockY + 2, hit.blockZ);
        String languageKey = WaterPlantTitle.languageKey(freshWater, airTwoAbove);
        if (languageKey == null) {
            return null;
        }
        return EnumChatFormatting.WHITE.toString() + TFC_Core.translate(languageKey);
    }

    /**
     * WDMla uses its own ray trace for the block tooltip, which can differ
     * from vanilla's mouse-over. Read that target through reflection so the
     * compatibility class does not link against optional WDMla types.
     */
    private static MovingObjectPosition targetHit(Minecraft minecraft) {
        try {
            Method instanceMethod = rayTracingInstance;
            Method targetMethod = rayTracingGetTarget;
            if (instanceMethod == null || targetMethod == null) {
                Class<?> rayTracing = Class.forName("com.gtnewhorizons.wdmla.overlay.RayTracing");
                instanceMethod = rayTracing.getMethod("instance");
                targetMethod = rayTracing.getMethod("getTarget");
                rayTracingInstance = instanceMethod;
                rayTracingGetTarget = targetMethod;
            }
            Object rayTracing = instanceMethod.invoke(null);
            if (rayTracing != null) {
                MovingObjectPosition hit = (MovingObjectPosition) targetMethod.invoke(rayTracing);
                if (hit != null) {
                    return hit;
                }
            }
        } catch (Throwable ignored) {
            // Fall back to the vanilla target if WDMla changes its ray trace.
        }
        return minecraft.objectMouseOver;
    }

    private static String originalDisplayName(ItemStack stack) {
        try {
            Method method = itemDisplayNameShortFormatted;
            if (method == null) {
                Class<?> displayUtil = Class.forName("mcp.mobius.waila.overlay.DisplayUtil");
                method = displayUtil.getMethod("itemDisplayNameShortFormatted", ItemStack.class);
                itemDisplayNameShortFormatted = method;
            }
            return (String) method.invoke(null, stack);
        } catch (Throwable t) {
            return stack.getDisplayName();
        }
    }
}
