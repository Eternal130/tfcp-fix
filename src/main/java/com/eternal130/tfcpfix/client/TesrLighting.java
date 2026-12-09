package com.eternal130.tfcpfix.client;

import org.lwjgl.opengl.GL11;

import com.dunk.tfc.Render.TESR.TESRBase;
import com.eternal130.tfcpfix.core.TesrShade;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

/**
 * Writes the block light map, face shade and normal for one TESR face. Doing
 * this per face keeps the quern and bellows independent of whatever GL colour
 * or lighting state the previous renderer left behind.
 *
 * <p>The item helpers reuse the custom {@link RenderItem} that TESRBase installs
 * for its tile entities, so a stack in the quern's input slot draws exactly as
 * before.</p>
 */
public final class TesrLighting extends TESRBase {
    private TesrLighting() {}

    public static void beginFace(Tessellator tessellator, int brightness, float shade,
            float normalX, float normalY, float normalZ) {
        tessellator.setBrightness(brightness);
        tessellator.setColorOpaque_F(shade, shade, shade);
        tessellator.setNormal(normalX, normalY, normalZ);
    }

    public static void beginHandleFace(Tessellator tessellator, int brightness,
            double xA, double zA, double xB, double zB, double center) {
        float[] normal = TesrShade.handleNormal(xA, zA, xB, zB, center);
        beginFace(tessellator, brightness,
                TesrShade.shadeForXZ(normal[0], normal[2]), normal[0], normal[1], normal[2]);
    }

    /**
     * Binds through the same texture manager that TESRBase uses. The manager can
     * be absent very early in startup, matching the base class's null check.
     */
    public static void bindTesrTexture(ResourceLocation texture) {
        TextureManager textureManager = TileEntityRendererDispatcher.instance.field_147553_e;
        if (textureManager != null) {
            textureManager.bindTexture(texture);
        }
    }

    /**
     * Draws the quern's input stack at the origin of the current model matrix.
     * The caller's matrix push/pop already frames the item.
     */
    public static void renderItem(ItemStack stack, World world) {
        EntityItem customitem = new EntityItem(world);
        float blockScale = 0.7F;
        float timeD = (float) -(360.0 * (System.currentTimeMillis() & 0x3FFFL) / 0x3FFFL);

        bindTesrTexture(TextureMap.locationItemsTexture);
        customitem.setEntityItemStack(stack);
        customitem.hoverStart = 0f;

        GL11.glTranslatef(0.5f, 0.83f, 0.5f);
        GL11.glRotatef(timeD, 0.0f, 1.0F, 0.0F);
        GL11.glScalef(blockScale, blockScale, blockScale);
        itemRenderer.doRender(customitem, 0, 0, 0, 0, 0);
    }
}
