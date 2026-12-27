package com.eternal130.tfcpfix.client;

import com.eternal130.tfcpfix.core.LogPileFaces;

import com.dunk.tfc.Render.RenderBlocksWithRotation;
import com.dunk.tfc.TileEntities.TELogPile;
import com.dunk.tfc.api.TFCBlocks;
import com.dunk.tfc.api.TFCItems;

import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * The log pile. It reads the tile entity and the block access it was
 * given and writes nothing but the renderer of the call, so Angelica may
 * mesh it on its chunk builder workers.
 *
 * <p>A log is drawn with the faces that can be seen only: the renderer tells
 * the stacked wood block, through a mask that lasts one draw call, which
 * faces shouldSideBeRendered may let through. Its icons are those of its own
 * wood. Choosing them by writing the wood into the pile's metadata while
 * drawing would not reach a client that meshes from a copy of the chunk, as
 * Angelica does.
 */
@SideOnly(Side.CLIENT)
public class LogPileRenderer implements ISimpleBlockRenderingHandler
{

	@Override
	public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer)
	{

	}

	@Override
	public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer)
	{
		TileEntity te = world.getTileEntity(x, y, z);
		if (!(te instanceof TELogPile))
		{
			return true;
		}

		// The tile entity is the live one and may change while a worker draws it, so every reference is read once.
		ItemStack[] storage = ((TELogPile) te).storage;
		ItemStack[] logs = new ItemStack[4];
		int logIndex = 0;
		for (int i = 0; i < storage.length; i++)
		{
			ItemStack stack = storage[i];
			if (stack != null && stack.getItem() == TFCItems.thickLogs)
			{
				logs[logIndex] = stack.copy();
				logIndex++;
			}
		}
		if (logIndex <= 3)
		{
			for (int i = 0; i < storage.length && logIndex < logs.length; i++)
			{
				ItemStack stack = storage[i];
				if (stack != null && stack.getItem() != TFCItems.thickLogs)
				{
					logs[logIndex] = stack.copy();
					logIndex++;
				}
			}
		}
		boolean[] thickLogMode = new boolean[] { false, false, false, false };
		for (int i = 0; i < logIndex; i++)
		{
			thickLogMode[i] = logs[i].getItem() == TFCItems.thickLogs || ((i % 2 == 1) && logs[i - 1].getItem() == TFCItems.thickLogs);
		}

		ItemStack[][] rows = new ItemStack[4][];
		for (int i = 0; i < logIndex; i++)
		{
			if (logs[i].getItem() == TFCItems.thickLogs)
			{
				rows[i] = new ItemStack[1];
				rows[i][0] = logs[i];
			}
			else
			{
				rows[i] = new ItemStack[4];
				int logsIndex = i;
				for (int j = 0; j < 4 && logsIndex < logs.length; j++)
				{

					if (logs[logsIndex] != null && logs[logsIndex].stackSize > 0)
					{
						rows[i][j] = logs[logsIndex].copy();
						rows[i][j].stackSize = 1;
						logs[logsIndex].stackSize--;
					}
					else
					{
						j--;
						logsIndex++;
					}
				}
			}
		}

		int oldMeta = world.getBlockMetadata(x, y, z);
		boolean allFaces = renderer.renderAllFaces;
		// Every log box is collected by the code that draws it, before anything is drawn.
		long occupied = draw(false, 0, null, rows, thickLogMode, oldMeta, x, y, z, 0, allFaces);
		int opaqueSides = 0;
		if (!allFaces)
		{
			for (int side = 0; side < 6; side++)
			{
				ForgeDirection direction = ForgeDirection.getOrientation(side);
				if (world.getBlock(x + direction.offsetX, y + direction.offsetY, z + direction.offsetZ).isOpaqueCube())
				{
					opaqueSides |= 1 << side;
				}
			}
		}
		draw(true, occupied, new RenderBlocksLogPile(renderer), rows, thickLogMode, oldMeta, x, y, z, opaqueSides, allFaces);
		return true;
	}

	/**
	 * Walks the logs of the pile. Without drawing it only collects their
	 * boxes, as occupied quarter voxels, and returns them. Drawing, it draws
	 * every log with the faces that can be seen out of those boxes; the
	 * texture state set for a log is left as it was for the next one.
	 */
	private long draw(boolean drawing, long occupied, RenderBlocksLogPile renderer, ItemStack[][] rows, boolean[] thickLogMode, int oldMeta, int x, int y, int z,
		int opaqueSides, boolean allFaces)
	{
		int[] box = new int[6];
		boolean odd = oldMeta % 2 == 1;
		for (int row = 0; row < 4; row++)
		{
			if (rows[row] == null || rows[row][0] == null)
			{
				continue;
			}
			if (thickLogMode[row])
			{
				if (rows[row][0].getItem() == TFCItems.thickLogs)
				{
					int meta = rows[row][0].getItemDamage();
					Block b = meta < 8 ? TFCBlocks.stackedWoodHoriz
					: meta < 16 ? TFCBlocks.stackedWoodHoriz2 : meta < 24 ? TFCBlocks.stackedWoodHoriz3 : meta < 32 ? TFCBlocks.stackedWoodHoriz4 : TFCBlocks.stackedWoodHoriz5;

					boolean alongX = (row / 2 == 0) == odd;
					if (!drawing)
					{
						occupied = LogPileFaces.fill(occupied, LogPileFaces.box(LogPileFaces.THICK_LOG, row, 0, alongX, box));
						continue;
					}

					if (!alongX)
					{
						drawBox(renderer, b, x, y, z, LogPileFaces.box(LogPileFaces.THICK_LOG, row, 0, false, box), occupied, opaqueSides, allFaces, meta % 8);
					}
					else
					{
						drawBox(renderer, b, x, y, z, LogPileFaces.box(LogPileFaces.THICK_LOG, row, 0, true, box), occupied, opaqueSides, allFaces, 8 + (meta % 8));
					}

				}
				else
				{
					boolean alongX = (row / 2 == 0) == odd;

					for (int j = 0; j < rows[row].length; j++)
					{
						if (rows[row][j] == null)
						{
							continue;
						}
						if (!drawing)
						{
							occupied = LogPileFaces.fill(occupied, LogPileFaces.box(LogPileFaces.THICK_ROW_LOG, row, j, alongX, box));
							continue;
						}

						int meta = rows[row][j].getItemDamage();
						boolean chopped = meta % 2 == 1;
						float texValue = chopped ? 0.25f : 0.5f;
						meta /= 2;
						Block b = meta < 8 ? TFCBlocks.stackedWoodHoriz : meta < 16 ? TFCBlocks.stackedWoodHoriz2
						: meta < 24 ? TFCBlocks.stackedWoodHoriz3 : meta < 32 ? TFCBlocks.stackedWoodHoriz4 : TFCBlocks.stackedWoodHoriz5;

						if (chopped)
						{
							Block b2 = meta < 16 ? TFCBlocks.woodSupportV : meta < 32 ? TFCBlocks.woodSupportV2 : TFCBlocks.woodSupportV3;
							((RenderBlocksWithRotation) renderer).setOverrideBlockTexture_Y(b2.getIcon(meta % 16, meta % 16));
						}

						IIcon blockFace = b.getIcon(2 , meta % 8);
						
						((RenderBlocksWithRotation) renderer).staticTexture = true;
						if (!alongX)
						{
							
							if (chopped)
							{
								((RenderBlocksWithRotation) renderer).setOverrideBlockTexture_X(blockFace);
								((RenderBlocksWithRotation) renderer).setOverrideBlockTexture_Y(blockFace);

								((RenderBlocksWithRotation) renderer).uvRotateTop = 0;
								((RenderBlocksWithRotation) renderer).uvRotateNorth = 3;

							}
							
							
							
							((RenderBlocksWithRotation) renderer).textureStartXN = 0;
							((RenderBlocksWithRotation) renderer).textureEndXN = texValue;

							((RenderBlocksWithRotation) renderer).textureStartXS = 0;
							((RenderBlocksWithRotation) renderer).textureEndXS = texValue;

							((RenderBlocksWithRotation) renderer).textureStartYE = 0;
							((RenderBlocksWithRotation) renderer).textureEndYE = texValue;

							((RenderBlocksWithRotation) renderer).textureStartYW = 0;
							((RenderBlocksWithRotation) renderer).textureEndYW = texValue;

							((RenderBlocksWithRotation) renderer).textureStartYN = 0;
							((RenderBlocksWithRotation) renderer).textureEndYN = texValue;

							((RenderBlocksWithRotation) renderer).textureStartYS = 0;
							((RenderBlocksWithRotation) renderer).textureEndYS = texValue;

							((RenderBlocksWithRotation) renderer).textureStartXB = 0;
							((RenderBlocksWithRotation) renderer).textureEndXB = 0.5f;

							((RenderBlocksWithRotation) renderer).textureStartXT = 1f - texValue;
							((RenderBlocksWithRotation) renderer).textureEndXT = 1f;
							
							if (chopped)
							{
								((RenderBlocksWithRotation) renderer).textureStartZT = 0.25f + (1f / blockFace.getIconHeight());
								((RenderBlocksWithRotation) renderer).textureEndZT = 0.25f - (1f / blockFace.getIconHeight());

								((RenderBlocksWithRotation) renderer).textureStartZE = 0.25f + (1f / blockFace.getIconHeight());
								((RenderBlocksWithRotation) renderer).textureEndZE = 0.25f - (1f / blockFace.getIconHeight());

								((RenderBlocksWithRotation) renderer).textureStartZB = 0.25f + (1f / blockFace.getIconHeight());
								((RenderBlocksWithRotation) renderer).textureEndZB = 0.25f - (1f / blockFace.getIconHeight());

								((RenderBlocksWithRotation) renderer).uvRotateWest = 3;
								//((RenderBlocksWithRotation) renderer).textureStartZW = 0.25f + (1f / blockFace.getIconHeight());
								//((RenderBlocksWithRotation) renderer).textureEndZW = 0.25f - (1f / blockFace.getIconHeight());

							}
							else
							{
								((RenderBlocksWithRotation) renderer).textureStartZT = 0f;
								((RenderBlocksWithRotation) renderer).textureEndZT = 1f;

								((RenderBlocksWithRotation) renderer).textureStartZE = 0f;
								((RenderBlocksWithRotation) renderer).textureEndZE = 1f;

								((RenderBlocksWithRotation) renderer).textureStartZB = 0f;
								((RenderBlocksWithRotation) renderer).textureEndZB = 1f;

								((RenderBlocksWithRotation) renderer).uvRotateWest = 0;
								
								((RenderBlocksWithRotation) renderer).textureStartZW = 0f;
								((RenderBlocksWithRotation) renderer).textureEndZW = 1f;
							}
							
								drawBox(renderer, b, x, y, z, LogPileFaces.box(LogPileFaces.THICK_ROW_LOG, row, j, false, box), occupied, opaqueSides, allFaces, meta % 8);

						}
						else
						{
							
							if (chopped)
							{
								((RenderBlocksWithRotation) renderer).setOverrideBlockTexture_Z(blockFace);
								((RenderBlocksWithRotation) renderer).setOverrideBlockTexture_Y(blockFace);

								((RenderBlocksWithRotation) renderer).uvRotateTop = 0;
								((RenderBlocksWithRotation) renderer).uvRotateEast = 3;

							}
							
							((RenderBlocksWithRotation) renderer).textureStartZE = 0;
							((RenderBlocksWithRotation) renderer).textureEndZE = texValue;

							((RenderBlocksWithRotation) renderer).textureStartYE = 0;
							((RenderBlocksWithRotation) renderer).textureEndYE = texValue;

							((RenderBlocksWithRotation) renderer).textureStartYN = 0;
							((RenderBlocksWithRotation) renderer).textureEndYN = texValue;

							((RenderBlocksWithRotation) renderer).textureStartZT = 0;
							((RenderBlocksWithRotation) renderer).textureEndZT = 0.5f;

							((RenderBlocksWithRotation) renderer).textureStartZW = 0;
							((RenderBlocksWithRotation) renderer).textureEndZW = texValue;

							((RenderBlocksWithRotation) renderer).textureStartYW = 0;
							((RenderBlocksWithRotation) renderer).textureEndYW = texValue;

							((RenderBlocksWithRotation) renderer).textureStartYS = 0;
							((RenderBlocksWithRotation) renderer).textureEndYS = texValue;

							((RenderBlocksWithRotation) renderer).textureStartZB = 0;
							((RenderBlocksWithRotation) renderer).textureEndZB = 0.5f;
							
							((RenderBlocksWithRotation) renderer).textureStartZT = 1f - texValue;
							((RenderBlocksWithRotation) renderer).textureEndZT = 1f;
							
							if (chopped)
							{
								((RenderBlocksWithRotation) renderer).textureStartXB = 0.25f + (1f / blockFace.getIconHeight());
								((RenderBlocksWithRotation) renderer).textureEndXB = 0.25f - (1f / blockFace.getIconHeight());

								((RenderBlocksWithRotation) renderer).textureStartXW = 0.25f + (1f / blockFace.getIconHeight());
								((RenderBlocksWithRotation) renderer).textureEndXW = 0.25f - (1f / blockFace.getIconHeight());

								((RenderBlocksWithRotation) renderer).textureStartXS = 0;
								((RenderBlocksWithRotation) renderer).textureEndXS = 1f;

								((RenderBlocksWithRotation) renderer).textureStartXT = 0.25f + (1f / blockFace.getIconHeight());
								((RenderBlocksWithRotation) renderer).textureEndXT = 0.25f - (1f / blockFace.getIconHeight());

								((RenderBlocksWithRotation) renderer).textureStartXE = 0.25f + (1f / blockFace.getIconHeight());
								((RenderBlocksWithRotation) renderer).textureEndXE = 0.25f - (1f / blockFace.getIconHeight());

								((RenderBlocksWithRotation) renderer).textureStartXS = 0.25f + (1f / blockFace.getIconHeight());
								((RenderBlocksWithRotation) renderer).textureEndXS = 0.25f - (1f / blockFace.getIconHeight());
							}
							else
							{
								((RenderBlocksWithRotation) renderer).textureStartXT = 0f;
								((RenderBlocksWithRotation) renderer).textureEndXT = 1f;

								((RenderBlocksWithRotation) renderer).textureStartXE = 0f;
								((RenderBlocksWithRotation) renderer).textureEndXE = 1f;

								((RenderBlocksWithRotation) renderer).textureStartXB = 0f;
								((RenderBlocksWithRotation) renderer).textureEndXB = 1f;

								((RenderBlocksWithRotation) renderer).textureStartXW = 0f;
								((RenderBlocksWithRotation) renderer).textureEndXW = 1f;
							}

								drawBox(renderer, b, x, y, z, LogPileFaces.box(LogPileFaces.THICK_ROW_LOG, row, j, true, box), occupied, opaqueSides, allFaces, 8 + (meta % 8));

						}
						((RenderBlocksWithRotation) renderer).resetTextureScales();
					}
				}
			}
			else
			{
				boolean alongX = ((row % 2 == 0) != thickLogMode[0]) == odd;

				for (int j = 0; j < rows[row].length; j++)
				{
					if (rows[row][j] != null)
					{
						if (!drawing)
						{
							occupied = LogPileFaces.fill(occupied, LogPileFaces.box(LogPileFaces.ROW_LOG, row, j, alongX, box));
							continue;
						}

						int meta = rows[row][j].getItemDamage();
						boolean chopped = meta % 2 == 1;
						float texValue = chopped ? 0.25f : 0.5f;
						meta /= 2;
						Block b = meta < 8 ? TFCBlocks.stackedWoodHoriz : meta < 16 ? TFCBlocks.stackedWoodHoriz2
						: meta < 24 ? TFCBlocks.stackedWoodHoriz3 : meta < 32 ? TFCBlocks.stackedWoodHoriz4 : TFCBlocks.stackedWoodHoriz5;

						((RenderBlocksWithRotation) renderer).staticTexture = true;
						Block b2 = meta < 16 ? TFCBlocks.woodSupportV : meta < 32 ? TFCBlocks.woodSupportV2 : TFCBlocks.woodSupportV3;
						IIcon blockFace = b.getIcon(2 , meta % 8);
						IIcon bark = b.getIcon(4 , meta % 8);
						if (chopped)
						{

							((RenderBlocksWithRotation) renderer).setOverrideBlockTexture_Y(b.getIcon(4, meta % 16));

						}

						if (!alongX)
						{
							
							if (chopped)
							{
								((RenderBlocksWithRotation) renderer).setOverrideBlockTexture_X(blockFace);
								((RenderBlocksWithRotation) renderer).setOverrideBlockTexture_Y(blockFace);

								((RenderBlocksWithRotation) renderer).uvRotateTop = 0;
								((RenderBlocksWithRotation) renderer).uvRotateNorth = 3;

							}

							((RenderBlocksWithRotation) renderer).textureStartXS = 0;
							((RenderBlocksWithRotation) renderer).textureEndXS = texValue;

							((RenderBlocksWithRotation) renderer).textureStartYW = 0;
							((RenderBlocksWithRotation) renderer).textureEndYW = texValue;

							((RenderBlocksWithRotation) renderer).textureStartYS = 0;
							((RenderBlocksWithRotation) renderer).textureEndYS = texValue;

							((RenderBlocksWithRotation) renderer).textureStartXB = 1f - texValue;
							((RenderBlocksWithRotation) renderer).textureEndXB = 1f;

							((RenderBlocksWithRotation) renderer).textureStartXN = 0;
							((RenderBlocksWithRotation) renderer).textureEndXN = texValue;

							((RenderBlocksWithRotation) renderer).textureStartYE = 0;
							((RenderBlocksWithRotation) renderer).textureEndYE = texValue;

							((RenderBlocksWithRotation) renderer).textureStartYN = 0;
							((RenderBlocksWithRotation) renderer).textureEndYN = texValue;

							((RenderBlocksWithRotation) renderer).textureStartXT = 1f - texValue;
							((RenderBlocksWithRotation) renderer).textureEndXT = 1f;

							if (chopped)
							{
								((RenderBlocksWithRotation) renderer).textureStartZT = 0.25f + (1f / blockFace.getIconHeight());
								((RenderBlocksWithRotation) renderer).textureEndZT = 0.25f - (1f / blockFace.getIconHeight());

								((RenderBlocksWithRotation) renderer).textureStartZE = 0.25f + (1f / blockFace.getIconHeight());
								((RenderBlocksWithRotation) renderer).textureEndZE = 0.25f - (1f / blockFace.getIconHeight());

								((RenderBlocksWithRotation) renderer).textureStartZB = 0.25f + (1f / blockFace.getIconHeight());
								((RenderBlocksWithRotation) renderer).textureEndZB = 0.25f - (1f / blockFace.getIconHeight());

								((RenderBlocksWithRotation) renderer).uvRotateWest = 3;
								//((RenderBlocksWithRotation) renderer).textureStartZW = 0.25f + (1f / blockFace.getIconHeight());
								//((RenderBlocksWithRotation) renderer).textureEndZW = 0.25f - (1f / blockFace.getIconHeight());

							}
							else
							{
								((RenderBlocksWithRotation) renderer).textureStartZT = 0f;
								((RenderBlocksWithRotation) renderer).textureEndZT = 1f;

								((RenderBlocksWithRotation) renderer).textureStartZE = 0f;
								((RenderBlocksWithRotation) renderer).textureEndZE = 1f;

								((RenderBlocksWithRotation) renderer).textureStartZB = 0f;
								((RenderBlocksWithRotation) renderer).textureEndZB = 1f;

								((RenderBlocksWithRotation) renderer).uvRotateWest = 0;
								
								((RenderBlocksWithRotation) renderer).textureStartZW = 0f;
								((RenderBlocksWithRotation) renderer).textureEndZW = 1f;
							}

							drawBox(renderer, b, x, y, z, LogPileFaces.box(LogPileFaces.ROW_LOG, row, j, false, box), occupied, opaqueSides, allFaces, meta % 8);

							((RenderBlocksWithRotation) renderer).clearOverrideBlockTexture_X();
							((RenderBlocksWithRotation) renderer).clearOverrideBlockTexture_z();
						}
						else
						{
							 
							if (chopped)
							{
								//((RenderBlocksWithRotation) renderer).setOverrideBlockTexture_z(b2.getIcon(meta%16, meta%16));
								((RenderBlocksWithRotation) renderer).setOverrideBlockTexture_z(blockFace);
								((RenderBlocksWithRotation) renderer).setOverrideBlockTexture_Z(bark);
								//((RenderBlocksWithRotation) renderer).setOverrideBlockTexture_z(b2.getIcon(meta%16, meta%16));
								//((RenderBlocksWithRotation) renderer).setOverrideBlockTexture_Z(blockFace);
								((RenderBlocksWithRotation) renderer).setOverrideBlockTexture_Y(blockFace);
								((RenderBlocksWithRotation) renderer).uvRotateTop = 1;
								((RenderBlocksWithRotation) renderer).uvRotateNorth = 3;
								((RenderBlocksWithRotation) renderer).uvRotateWest = 3;
							}

							((RenderBlocksWithRotation) renderer).textureStartZW = 0;
							((RenderBlocksWithRotation) renderer).textureEndZW = texValue;

							((RenderBlocksWithRotation) renderer).textureStartYW = 0;
							((RenderBlocksWithRotation) renderer).textureEndYW = texValue;

							((RenderBlocksWithRotation) renderer).textureStartYS = 0;
							((RenderBlocksWithRotation) renderer).textureEndYS = texValue;

							((RenderBlocksWithRotation) renderer).textureStartXB = 0;
							((RenderBlocksWithRotation) renderer).textureEndXB = 1f;

							((RenderBlocksWithRotation) renderer).textureStartZB = 0f;
							((RenderBlocksWithRotation) renderer).textureEndZB = texValue;

							((RenderBlocksWithRotation) renderer).textureStartZE = 0;
							((RenderBlocksWithRotation) renderer).textureEndZE = texValue;

							((RenderBlocksWithRotation) renderer).textureStartYE = 0;
							((RenderBlocksWithRotation) renderer).textureEndYE = texValue;

							((RenderBlocksWithRotation) renderer).textureStartYN = 0;
							((RenderBlocksWithRotation) renderer).textureEndYN = texValue;

							((RenderBlocksWithRotation) renderer).textureStartXT = 0;
							((RenderBlocksWithRotation) renderer).textureEndXT = 1f;

							((RenderBlocksWithRotation) renderer).textureStartZT = 0f;
							((RenderBlocksWithRotation) renderer).textureEndZT = texValue;

							if (chopped)
							{
								((RenderBlocksWithRotation) renderer).textureStartXB = 0.25f + (1f / blockFace.getIconHeight());
								((RenderBlocksWithRotation) renderer).textureEndXB = 0.25f - (1f / blockFace.getIconHeight());

								((RenderBlocksWithRotation) renderer).textureStartXW = 0.25f + (1f / blockFace.getIconHeight());
								((RenderBlocksWithRotation) renderer).textureEndXW = 0.25f - (1f / blockFace.getIconHeight());

								((RenderBlocksWithRotation) renderer).textureStartXS = 0;
								((RenderBlocksWithRotation) renderer).textureEndXS = 1f;

								((RenderBlocksWithRotation) renderer).textureStartXT = 0.25f + (1f / blockFace.getIconHeight());
								((RenderBlocksWithRotation) renderer).textureEndXT = 0.25f - (1f / blockFace.getIconHeight());

								((RenderBlocksWithRotation) renderer).textureStartXE = 0.25f + (1f / blockFace.getIconHeight());
								((RenderBlocksWithRotation) renderer).textureEndXE = 0.25f - (1f / blockFace.getIconHeight());

								((RenderBlocksWithRotation) renderer).textureStartXN = 0.25f + (1f / blockFace.getIconHeight());
								((RenderBlocksWithRotation) renderer).textureEndXN = 0.25f - (1f / blockFace.getIconHeight());
							}
							else
							{
								((RenderBlocksWithRotation) renderer).textureStartXT = 0f;
								((RenderBlocksWithRotation) renderer).textureEndXT = 1f;

								((RenderBlocksWithRotation) renderer).textureStartXE = 0f;
								((RenderBlocksWithRotation) renderer).textureEndXE = 1f;

								((RenderBlocksWithRotation) renderer).textureStartXB = 0f;
								((RenderBlocksWithRotation) renderer).textureEndXB = 1f;

								((RenderBlocksWithRotation) renderer).textureStartXW = 0f;
								((RenderBlocksWithRotation) renderer).textureEndXW = 1f;
							}

							drawBox(renderer, b, x, y, z, LogPileFaces.box(LogPileFaces.ROW_LOG, row, j, true, box), occupied, opaqueSides, allFaces, 8 + (meta % 8));

							((RenderBlocksWithRotation) renderer).clearOverrideBlockTexture_z();
							((RenderBlocksWithRotation) renderer).clearOverrideBlockTexture_Z();
						}
						((RenderBlocksWithRotation) renderer).clearOverrideBlockTexture_Y();
						((RenderBlocksWithRotation) renderer).resetTextureScales();
					}
				}
			}
		}
		return occupied;
	}

	/**
	 * Draws one log with the faces that can be seen. Its icons are those of
	 * iconMeta, the metadata the stacked wood block needs for this log's wood
	 * and direction.
	 */
	private void drawBox(RenderBlocksLogPile renderer, Block block, int x, int y, int z, int[] box, long occupied, int opaqueSides, boolean allFaces, int iconMeta)
	{
		int faces = LogPileFaces.faceMask(occupied, box, opaqueSides, allFaces);
		if (faces != 0)
		{
			renderer.setRenderBounds(box[0] * 0.25, box[1] * 0.25, box[2] * 0.25, box[3] * 0.25, box[4] * 0.25, box[5] * 0.25);
			renderer.setIconMeta(iconMeta);
			LogPileFaces.setFaceMask(faces);
			try
			{
				renderer.renderStandardBlock(block, x, y, z);
			}
			finally
			{
				LogPileFaces.clearFaceMask();
				renderer.setIconMeta(-1);
			}
		}
	}

	@Override
	public boolean shouldRender3DInInventory(int modelId)
	{
		return false;
	}

	@Override
	public int getRenderId()
	{
		return 0;
	}

}