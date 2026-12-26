package com.eternal130.tfcpfix.mixin.performance.client;

import java.util.List;

import com.dunk.tfc.Blocks.Terrain.BlockOre;
import com.eternal130.tfcpfix.client.SolidSectionRules;
import net.minecraft.block.Block;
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
        if (!needsUpdate || worldObj == null) {
            return;
        }
        if ((posX & 15) != 0 || (posY & 15) != 0 || (posZ & 15) != 0
                || posY < 0 || posY >= 256) {
            return;
        }
        if (!tileEntityRenderers.isEmpty()) {
            return;
        }
        if (renderViewEntity != null) {
            double eyeX = renderViewEntity.posX;
            double eyeY = renderViewEntity.posY;
            double eyeZ = renderViewEntity.posZ;
            if (eyeX >= posX && eyeX < posX + 16 && eyeY >= posY && eyeY < posY + 16
                    && eyeZ >= posZ && eyeZ < posZ + 16) {
                return;
            }
        }

        int chunkX = posX >> 4;
        int chunkZ = posZ >> 4;
        Chunk chunk = worldObj.getChunkFromChunkCoords(chunkX, chunkZ);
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

        for (int localY = 15; localY >= 0; --localY) {
            for (int localZ = 0; localZ < 16; ++localZ) {
                for (int localX = 0; localX < 16; ++localX) {
                    if (!tfcpfix$isAllowedCube(storage.getBlockByExtId(localX, localY, localZ),
                            storage.getExtBlockMetadata(localX, localY, localZ))) {
                        return;
                    }
                }
            }
        }

        if (posY == 0 || posY + 16 >= 256) {
            return;
        }
        if (!tfcpfix$solidYLayer(chunk, posY - 1) || !tfcpfix$solidYLayer(chunk, posY + 16)) {
            return;
        }
        Chunk west = worldObj.getChunkFromChunkCoords(chunkX - 1, chunkZ);
        Chunk east = worldObj.getChunkFromChunkCoords(chunkX + 1, chunkZ);
        Chunk north = worldObj.getChunkFromChunkCoords(chunkX, chunkZ - 1);
        Chunk south = worldObj.getChunkFromChunkCoords(chunkX, chunkZ + 1);
        if (!tfcpfix$solidXLayer(west, 15, posY) || !tfcpfix$solidXLayer(east, 0, posY)
                || !tfcpfix$solidZLayer(north, 15, posY) || !tfcpfix$solidZLayer(south, 0, posY)) {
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

    private boolean tfcpfix$isAllowedCube(Block block, int meta) {
        boolean tfcOre = block instanceof BlockOre;
        return SolidSectionRules.isAllowedSolidCube(
                block.getRenderType() == 0,
                block.isOpaqueCube(),
                block.renderAsNormalBlock(),
                block.getLightValue() == 0,
                block.getRenderBlockPass() == 0,
                block.hasTileEntity(meta),
                tfcOre);
    }

    private boolean tfcpfix$solidYLayer(Chunk chunk, int worldY) {
        if (chunk == null) {
            return false;
        }
        for (int localZ = 0; localZ < 16; ++localZ) {
            for (int localX = 0; localX < 16; ++localX) {
                if (!tfcpfix$isAllowedCube(chunk.getBlock(localX, worldY, localZ),
                        chunk.getBlockMetadata(localX, worldY, localZ))) {
                    return false;
                }
            }
        }
        return true;
    }

    private boolean tfcpfix$solidXLayer(Chunk chunk, int localX, int startY) {
        if (chunk == null) {
            return false;
        }
        for (int localY = 0; localY < 16; ++localY) {
            int worldY = startY + localY;
            for (int localZ = 0; localZ < 16; ++localZ) {
                if (!tfcpfix$isAllowedCube(chunk.getBlock(localX, worldY, localZ),
                        chunk.getBlockMetadata(localX, worldY, localZ))) {
                    return false;
                }
            }
        }
        return true;
    }

    private boolean tfcpfix$solidZLayer(Chunk chunk, int localZ, int startY) {
        if (chunk == null) {
            return false;
        }
        for (int localY = 0; localY < 16; ++localY) {
            int worldY = startY + localY;
            for (int localX = 0; localX < 16; ++localX) {
                if (!tfcpfix$isAllowedCube(chunk.getBlock(localX, worldY, localZ),
                        chunk.getBlockMetadata(localX, worldY, localZ))) {
                    return false;
                }
            }
        }
        return true;
    }
}
