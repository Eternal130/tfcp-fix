package com.eternal130.tfcpfix.core;

import org.junit.Assert;
import org.junit.Test;

/**
 * Pins the rendered top of every road material/height combination. Neighbour
 * culling compares these values with each layer's top, so a wrong value shows
 * up in game as a hole or as a missing side face.
 */
public class RoadGeometryTest {
    private static void top(float expected, int dirt, int gravel, int stone, float height, boolean mortar) {
        Assert.assertEquals("dirt=" + dirt + " gravel=" + gravel + " stone=" + stone
                        + " height=" + height + " mortar=" + mortar,
                expected, RoadGeometry.top(dirt, gravel, stone, height, mortar), 1.0E-5F);
    }

    @Test
    public void noDirtRendersNothing() {
        top(0f, -1, -1, -1, 1f, false);
    }

    @Test
    public void fullHeightDirtOnlyTopsAtTheDirtLayer() {
        top(0.9f, 0, -1, -1, 1f, false);
    }

    @Test
    public void fullHeightDirtAndGravelTopAtTheDirtLayer() {
        top(0.9f, 0, 0, -1, 1f, false);
    }

    @Test
    public void fullHeightStoneCapAppliesWithoutMortar() {
        top(1f, 0, 0, 0, 1f, false);
    }

    @Test
    public void stoneCapCanRenderWithoutTheDirtLayer() {
        top(0.1f, -1, 0, 0, 1f, false);
    }

    @Test
    public void mortarNeedsTheDirtLayerBeforeItStacks() {
        top(0.1f, -1, 0, 0, 1f, true);
    }

    @Test
    public void fullHeightMortarWithoutStoneTopsBelowTheSurface() {
        top(0.85f, 0, 0, -1, 1f, true);
    }

    @Test
    public void fullHeightFinishedStoneTopsAtOne() {
        top(1f, 0, 0, 0, 1f, true);
    }

    @Test
    public void halfHeightDirtTopsBelowTheSurface() {
        top(0.4f, 0, -1, -1, 0.5f, false);
    }

    @Test
    public void halfHeightMortarKeepsTheStackRatio() {
        top(0.85f * 0.4f / 0.9f, 0, 0, -1, 0.5f, true);
    }

    @Test
    public void halfHeightFinishedStoneTopsAtTheRoadHeight() {
        top(0.5f, 0, 0, 0, 0.5f, true);
    }

    @Test
    public void stoneWithoutGravelStillTopsAtTheDirtLayer() {
        top(0.4f, 0, -1, 0, 0.5f, true);
    }

    @Test
    public void stoneIdAloneDoesNotMakeAStoneLayer() {
        top(0.85f, 0, 0, -1, 1f, true);
    }
}
