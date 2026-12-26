package com.eternal130.tfcpfix.mixin.performance.client;

import java.util.List;

import com.eternal130.tfcpfix.client.SectionCubeAccess;
import com.eternal130.tfcpfix.client.SolidSectionRules;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.shader.TesselatorVertexState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * TFC+'s sea level at y=145 makes most underground 16x16x16 sections fully
 * filled with opaque rock. When a section consists entirely of allowed opaque
 * cubes and all six neighbouring boundary layers are opaque too, no face can
 * ever be drawn. Perform the same empty-section bookkeeping the vanilla
 * renderer would end with and skip the 4096-block scan and display-list build.
 */
@Mixin(WorldRenderer.class)
public abstract class MixinWorldRendererSolidSections {
    @Shadow
    public World worldObj;

    @Shadow
    public int posX;

    @Shadow
    public int posY;

    @Shadow
    public int posZ;

    @Shadow
    public boolean needsUpdate;

    @Shadow
    public boolean[] skipRenderPass;

    @Shadow
    public List tileEntityRenderers;

    @Shadow
    private TesselatorVertexState vertexState;

    @Shadow
    private int bytesDrawn;

    @Shadow
    public boolean isChunkLit;

    @Shadow
    private boolean isInitialized;

    @Shadow
    public static int chunksUpdated;

    @Inject(
            method = "updateRenderer",
            at = @At("HEAD"),
            cancellable = true,
            remap = true,
            require = 1)
    private void tfcpfix$skipEnclosedSolidSection(EntityLivingBase renderViewEntity,
            CallbackInfo ci) {
        World world = worldObj;
        if (!SolidSectionRules.isEligible(needsUpdate, world != null, posX, posY, posZ,
                !tileEntityRenderers.isEmpty())) {
            return;
        }
        if (renderViewEntity != null && SolidSectionRules.isPlayerInside(renderViewEntity.posX,
                renderViewEntity.posY, renderViewEntity.posZ, posX, posY, posZ)) {
            return;
        }

        int chunkX = posX >> 4;
        int chunkZ = posZ >> 4;
        Chunk chunk = world.getChunkFromChunkCoords(chunkX, chunkZ);
        if (chunk == null) {
            return;
        }
        ExtendedBlockStorage[] storageArrays = chunk.getBlockStorageArray();
        int sectionY = posY >> 4;
        if (sectionY < 0 || sectionY >= storageArrays.length) {
            return;
        }
        ExtendedBlockStorage storage = storageArrays[sectionY];
        if (storage == null || storage.isEmpty()) {
            return;
        }

        SectionCubeAccess access = new SectionCubeAccess(world, chunk, chunkX, chunkZ);
        if (!SolidSectionRules.isSolidSection(chunkX, chunkZ, posY, access)
                || !SolidSectionRules.areNeighborsSolid(chunkX, chunkZ, posY, access)) {
            return;
        }

        needsUpdate = false;
        skipRenderPass[0] = true;
        skipRenderPass[1] = true;
        Chunk.isLit = false;
        vertexState = null;
        bytesDrawn = 0;
        ++chunksUpdated;
        isChunkLit = false;
        isInitialized = true;
        ci.cancel();
    }
}
