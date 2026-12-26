package com.eternal130.tfcpfix.client;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.world.IBlockAccess;

import org.junit.Assert;
import org.junit.Test;

public class SolidMeshingTest {
    private static final class RecordingBlock extends Block {
        int lightValue;
        boolean opaque = true;
        boolean normalCube = true;
        int visibleFaceMask;
        final List<String> sideCalls = new ArrayList<String>();

        RecordingBlock() {
            super(Material.rock);
        }

        @Override
        public int getLightValue() {
            return lightValue;
        }

        @Override
        public boolean isOpaqueCube() {
            return opaque;
        }

        @Override
        public boolean renderAsNormalBlock() {
            return normalCube;
        }

        @Override
        public boolean shouldSideBeRendered(IBlockAccess worldIn, int x, int y, int z, int side) {
            sideCalls.add(side + ":" + x + "," + y + "," + z);
            return (visibleFaceMask & (1 << side)) != 0;
        }
    }

    private static IBlockAccess dummyAccess() {
        return (IBlockAccess) Proxy.newProxyInstance(IBlockAccess.class.getClassLoader(),
                new Class<?>[] { IBlockAccess.class }, new InvocationHandler() {
                    @Override
                    public Object invoke(Object proxy, Method method, Object[] args) {
                        return null;
                    }
                });
    }

    @Test
    public void shouldSkipOnlyFullyHiddenStandardCubes() {
        Assert.assertTrue(SolidMeshing.shouldSkip(false, true, true, true, 0));
        Assert.assertFalse(SolidMeshing.shouldSkip(true, true, true, true, 0));
        Assert.assertFalse(SolidMeshing.shouldSkip(false, false, true, true, 0));
        Assert.assertFalse(SolidMeshing.shouldSkip(false, true, false, true, 0));
        Assert.assertFalse(SolidMeshing.shouldSkip(false, true, true, false, 0));
        for (int bit = 0; bit < 6; bit++) {
            Assert.assertFalse("visible face bit " + bit,
                    SolidMeshing.shouldSkip(false, true, true, true, 1 << bit));
        }
        Assert.assertFalse(SolidMeshing.shouldSkip(false, true, true, true, 63));
    }

    @Test
    public void nullAccessIsNotSkipped() {
        Assert.assertFalse(SolidMeshing.isHiddenSolidCube(null, null, 0, 0, 0, false));
        Assert.assertFalse(SolidMeshing.isHiddenSolidCube(dummyAccess(), null, 0, 0, 0, false));
    }

    @Test
    public void hiddenCubeChecksAllSixSidesInOriginalOrder() {
        RecordingBlock block = new RecordingBlock();
        Assert.assertTrue(SolidMeshing.isHiddenSolidCube(dummyAccess(), block, 10, 20, 30, false));
        Assert.assertEquals(Arrays.asList(
                "0:10,19,30", "1:10,21,30", "2:10,20,29",
                "3:10,20,31", "4:9,20,30", "5:11,20,30"), block.sideCalls);
    }

    @Test
    public void anyVisibleFaceOrEarlyOutDoesNotSkip() {
        IBlockAccess access = dummyAccess();
        for (int bit = 0; bit < 6; bit++) {
            RecordingBlock block = new RecordingBlock();
            block.visibleFaceMask = 1 << bit;
            Assert.assertFalse("visible face " + bit,
                    SolidMeshing.isHiddenSolidCube(access, block, 10, 20, 30, false));
        }
        RecordingBlock allVisible = new RecordingBlock();
        allVisible.visibleFaceMask = 63;
        Assert.assertFalse(SolidMeshing.isHiddenSolidCube(access, allVisible, 10, 20, 30, false));

        RecordingBlock renderAll = new RecordingBlock();
        Assert.assertFalse(SolidMeshing.isHiddenSolidCube(access, renderAll, 10, 20, 30, true));
        Assert.assertEquals(0, renderAll.sideCalls.size());

        RecordingBlock emissive = new RecordingBlock();
        emissive.lightValue = 1;
        Assert.assertFalse(SolidMeshing.isHiddenSolidCube(access, emissive, 10, 20, 30, false));
        Assert.assertEquals(0, emissive.sideCalls.size());

        RecordingBlock transparent = new RecordingBlock();
        transparent.opaque = false;
        Assert.assertFalse(SolidMeshing.isHiddenSolidCube(access, transparent, 10, 20, 30, false));
        Assert.assertEquals(0, transparent.sideCalls.size());

        RecordingBlock nonNormal = new RecordingBlock();
        nonNormal.normalCube = false;
        Assert.assertFalse(SolidMeshing.isHiddenSolidCube(access, nonNormal, 10, 20, 30, false));
        Assert.assertEquals(0, nonNormal.sideCalls.size());
    }
}
