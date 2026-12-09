package com.eternal130.tfcpfix.client;

import com.dunk.tfc.Render.RenderBlocksWithRotation;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

/**
 * The RenderBlocks of a log pile. While a log is drawn, its block gives the
 * icons of iconMeta instead of those of the metadata at the pile's place:
 * the logs are drawn with the stacked wood blocks, and the wood of a log is
 * not the metadata of the pile. The metadata lives on this instance, which
 * belongs to one draw call on one thread.
 */
@SideOnly(Side.CLIENT)
public class RenderBlocksLogPile extends RenderBlocksWithRotation
{
	/** The metadata the icons are chosen for, -1 for the metadata in the world. */
	private int iconMeta = -1;

	public RenderBlocksLogPile(RenderBlocks old)
	{
		super(old);
	}

	public void setIconMeta(int meta)
	{
		iconMeta = meta;
	}

	@Override
	public IIcon getBlockIcon(Block block, IBlockAccess world, int x, int y, int z, int side)
	{
		return iconMeta < 0 ? super.getBlockIcon(block, world, x, y, z, side) : getIconSafe(block.getIcon(side, iconMeta));
	}
}
