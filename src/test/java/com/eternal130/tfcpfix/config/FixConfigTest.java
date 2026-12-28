package com.eternal130.tfcpfix.config;

import org.junit.After;
import org.junit.Assert;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;

public class FixConfigTest {
    private final File dir = new File("build/tmp/fixconfig-test");

    @After
    public void cleanup() {
        System.clearProperty(FixConfig.DISABLE_PROPERTY);
        File file = new File(dir, "tfcpfix.properties");
        if (file.exists()) file.delete();
        dir.delete();
    }

    private void write(String text) throws IOException {
        dir.mkdirs();
        OutputStreamWriter writer = new OutputStreamWriter(
                new FileOutputStream(new File(dir, FixConfig.FILE_NAME)), StandardCharsets.UTF_8);
        try {
            writer.write(text);
        } finally {
            writer.close();
        }
    }

    private static String read(File file) throws IOException {
        return new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
    }

    @Test
    public void defaultsAreAllEnabled() {
        FixConfig.load(dir);
        Assert.assertTrue(FixConfig.isEnabled("crash"));
        Assert.assertTrue(FixConfig.isEnabled("performance"));
        Assert.assertTrue(FixConfig.isEnabled("gameplay"));
        Assert.assertTrue(FixConfig.isEnabled("assets"));
        Assert.assertTrue(FixConfig.isEnabled("unknown"));
    }

    @Test
    public void fileCanDisableOneCategory() throws IOException {
        dir.mkdirs();
        FileWriter writer = new FileWriter(new File(dir, "tfcpfix.properties"));
        writer.write("performance=false\n");
        writer.close();
        FixConfig.load(dir);
        Assert.assertTrue(FixConfig.isEnabled("crash"));
        Assert.assertFalse(FixConfig.isEnabled("performance"));
    }

    @Test
    public void environmentOverrideWinsOverFile() throws IOException {
        dir.mkdirs();
        FileWriter writer = new FileWriter(new File(dir, "tfcpfix.properties"));
        writer.write("crash=true\nperformance=true\ngameplay=true\nassets=true\n");
        writer.close();
        System.setProperty(FixConfig.DISABLE_PROPERTY, "performance,gameplay");
        try {
            FixConfig.load(dir);
            Assert.assertTrue(FixConfig.isEnabled("crash"));
            Assert.assertFalse(FixConfig.isEnabled("performance"));
            Assert.assertFalse(FixConfig.isEnabled("gameplay"));
            Assert.assertTrue(FixConfig.isEnabled("assets"));
        } finally {
            System.clearProperty(FixConfig.DISABLE_PROPERTY);
        }
    }

    @Test
    public void fileCanDisableOneFeature() throws IOException {
        write("crash.roofStone=false\n");
        FixConfig.load(dir);
        Assert.assertFalse(FixConfig.isFeatureEnabled("crash.roofStone"));
        Assert.assertFalse(FixConfig.isMixinEnabled("com.eternal130.tfcpfix.mixin.crash.MixinBlockStone"));
        Assert.assertTrue(FixConfig.isMixinEnabled("com.eternal130.tfcpfix.mixin.crash.MixinBlockGrass"));
    }

    @Test
    public void featureSwitchGatesClientAndCommonMixins() throws IOException {
        write("crash.roofStone=false\n");
        FixConfig.load(dir);
        Assert.assertFalse(FixConfig.isMixinEnabled(
                "com.eternal130.tfcpfix.mixin.crash.client.MixinRenderRoof"));
        Assert.assertFalse(FixConfig.isMixinEnabled(
                "com.eternal130.tfcpfix.mixin.crash.MixinBlockStone"));
        Assert.assertTrue(FixConfig.isMixinEnabled(
                "com.eternal130.tfcpfix.mixin.crash.MixinBlockGrass"));
    }

    @Test
    public void categoryWinsOverFeature() throws IOException {
        write("crash=false\ncrash.roofStone=true\n");
        FixConfig.load(dir);
        Assert.assertFalse(FixConfig.isMixinEnabled("com.eternal130.tfcpfix.mixin.crash.MixinBlockStone"));
    }

    @Test
    public void unregisteredMixinFallsBackToCategoryGate() throws IOException {
        String unregistered = "com.eternal130.tfcpfix.mixin.crash.MixinNotRegistered";

        FixConfig.load(dir);
        Assert.assertTrue("an unregistered mixin must stay enabled by default",
                FixConfig.isMixinEnabled(unregistered));

        write("crash=false\n");
        FixConfig.load(dir);
        Assert.assertFalse(FixConfig.isMixinEnabled(unregistered));

        write("crash=true\n");
        FixConfig.load(dir);
        Assert.assertTrue(FixConfig.isMixinEnabled(unregistered));
    }

    @Test
    public void waterRenderingFeaturesGateClientMixins() throws IOException {
        FixConfig.load(dir);
        Assert.assertTrue(FixConfig.isFeatureEnabled("gameplay.sluiceWater"));
        Assert.assertTrue(FixConfig.isMixinEnabled(
                "com.eternal130.tfcpfix.mixin.gameplay.client.MixinBlockSluiceWater"));
        Assert.assertTrue(FixConfig.isMixinEnabled(
                "com.eternal130.tfcpfix.mixin.gameplay.client.MixinTFC_CoreRenderSluice"));
        Assert.assertTrue(FixConfig.isFeatureEnabled("gameplay.mangroveRootWater"));
        Assert.assertTrue(FixConfig.isMixinEnabled(
                "com.eternal130.tfcpfix.mixin.gameplay.client.MixinBlockMangroveRootWaterloggedPass"));
        Assert.assertTrue(FixConfig.isMixinEnabled(
                "com.eternal130.tfcpfix.mixin.gameplay.client.MixinRenderVectorStructureWater"));

        write("gameplay.sluiceWater=false\n");
        FixConfig.load(dir);
        Assert.assertFalse(FixConfig.isMixinEnabled(
                "com.eternal130.tfcpfix.mixin.gameplay.client.MixinBlockSluiceWater"));
        Assert.assertFalse(FixConfig.isMixinEnabled(
                "com.eternal130.tfcpfix.mixin.gameplay.client.MixinTFC_CoreRenderSluice"));
        Assert.assertTrue(FixConfig.isMixinEnabled(
                "com.eternal130.tfcpfix.mixin.gameplay.client.MixinBlockMangroveRootWaterloggedPass"));
        Assert.assertFalse(FixConfig.isFeatureEnabled("gameplay.sluiceWater"));
        Assert.assertTrue(FixConfig.isFeatureEnabled("gameplay.mangroveRootWater"));

        write("gameplay.mangroveRootWater=false\n");
        FixConfig.load(dir);
        Assert.assertFalse(FixConfig.isMixinEnabled(
                "com.eternal130.tfcpfix.mixin.gameplay.client.MixinBlockMangroveRootWaterloggedPass"));
        Assert.assertFalse(FixConfig.isMixinEnabled(
                "com.eternal130.tfcpfix.mixin.gameplay.client.MixinRenderVectorStructureWater"));
        Assert.assertTrue(FixConfig.isFeatureEnabled("gameplay.sluiceWater"));
    }

    @Test
    public void nonFalseValueStaysEnabled() throws IOException {
        write("crash.roofStone=no\n");
        FixConfig.load(dir);
        Assert.assertTrue(FixConfig.isFeatureEnabled("crash.roofStone"));
    }

    @Test
    public void environmentOverrideAcceptsFeatureKeys() throws IOException {
        write("crash.roofStone=true\n");
        System.setProperty(FixConfig.DISABLE_PROPERTY, "crash.roofStone,performance");
        try {
            FixConfig.load(dir);
            Assert.assertFalse(FixConfig.isFeatureEnabled("crash.roofStone"));
            Assert.assertFalse(FixConfig.isEnabled("performance"));
        } finally {
            System.clearProperty(FixConfig.DISABLE_PROPERTY);
        }
    }

    @Test
    public void unknownFeatureIsIgnored() throws IOException {
        write("crash.notAFeature=false\n");
        FixConfig.load(dir);
        Assert.assertTrue(FixConfig.isFeatureEnabled("crash.notAFeature"));
    }

    @Test
    public void missingFileIsGeneratedWithEveryKey() throws IOException {
        FixConfig.load(dir);
        File file = new File(dir, "tfcpfix.properties");
        Assert.assertTrue(file.isFile());
        String text = read(file);
        Assert.assertTrue(text.contains("crash=true"));
        Assert.assertTrue(text.contains("crash.roofStone=true"));
        for (Feature feature : ToggleRegistry.all()) {
            Assert.assertTrue(feature.key() + " missing from generated config",
                    text.contains(feature.key() + "="));
        }
    }

    @Test
    public void generatedTemplateDocumentsFeaturesAndMixins() throws IOException {
        FixConfig.load(dir);
        String text = read(new File(dir, FixConfig.FILE_NAME));
        Assert.assertTrue("missing category header", text.contains("# Category master switches"));
        Assert.assertTrue("missing feature header", text.contains("# Feature switches"));

        Feature feature = ToggleRegistry.all().get(0);
        Assert.assertTrue("missing feature description comment",
                text.contains("# " + feature.key() + ": " + feature.description()));

        String mixinLine = null;
        for (String line : text.split("\n")) {
            if (line.startsWith("# Mixins: ")) {
                mixinLine = line;
                break;
            }
        }
        Assert.assertNotNull("missing Mixins comment", mixinLine);
        Assert.assertTrue("Mixins comment must list a fully qualified class",
                mixinLine.contains("com.eternal130.tfcpfix.mixin."));
    }

    @Test
    public void existingFileGetsMissingKeysWithoutOverwriting() throws IOException {
        write("crash.roofStone=false\n");
        FixConfig.load(dir);
        String text = read(new File(dir, "tfcpfix.properties"));
        Assert.assertTrue(text.contains("crash.roofStone=false"));
        Assert.assertTrue(text.contains("crash.deathDrops=true"));
        Assert.assertFalse(FixConfig.isFeatureEnabled("crash.roofStone"));
    }

    @Test
    public void disabledRequirementTurnsOffFoliageThreadingAndLogsWhy() throws IOException {
        write("performance.climate=false\nperformance.threadSafeFoliage=true\n");
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        PrintStream original = System.err;
        String log;
        try {
            System.setErr(new PrintStream(captured, true, "UTF-8"));
            FixConfig.load(dir);
            Assert.assertFalse(FixConfig.isFeatureEnabled("performance.threadSafeFoliage"));
        } finally {
            System.setErr(original);
            log = new String(captured.toByteArray(), StandardCharsets.UTF_8);
        }
        Assert.assertTrue("missing requirement reason in: " + log,
                log.contains("performance.threadSafeFoliage")
                        && log.contains("requires performance.climate"));
    }

    @Test
    public void disablingSewingCanvasTurnsOffScrapCanvasesOnly() throws IOException {
        write("gameplay.sewingCanvas=false\n");
        FixConfig.load(dir);
        Assert.assertFalse("the scrap canvas mapping depends on the canvas loader",
                FixConfig.isFeatureEnabled("assets.scrapCanvases"));
        Assert.assertFalse(FixConfig.isMixinEnabled(
                "com.eternal130.tfcpfix.mixin.assets.client.MixinItemLeatherScrapCanvas"));
        Assert.assertTrue("unrelated asset fixes must stay enabled",
                FixConfig.isFeatureEnabled("assets.iconFilenames"));
        Assert.assertTrue(FixConfig.isMixinEnabled(
                "com.eternal130.tfcpfix.mixin.assets.client.MixinItemTerraIcons"));
    }

    @Test
    public void disabledGameplayCategoryTurnsOffDependentScrapCanvases() throws IOException {
        write("gameplay=false\nassets=true\nassets.scrapCanvases=true\n");
        FixConfig.load(dir);
        Assert.assertFalse("a category switch must also disable the feature's requirements",
                FixConfig.isFeatureEnabled("assets.scrapCanvases"));
        Assert.assertFalse(FixConfig.isMixinEnabled(
                "com.eternal130.tfcpfix.mixin.assets.client.MixinItemLeatherScrapCanvas"));
        Assert.assertTrue("independent asset fixes must stay enabled",
                FixConfig.isFeatureEnabled("assets.iconFilenames"));
        Assert.assertTrue(FixConfig.isMixinEnabled(
                "com.eternal130.tfcpfix.mixin.assets.client.MixinItemTerraIcons"));
    }

    @Test
    public void disabledGameplayCategoryFromEnvironmentTurnsOffScrapCanvases() throws IOException {
        write("gameplay=true\nassets=true\nassets.scrapCanvases=true\n");
        System.setProperty(FixConfig.DISABLE_PROPERTY, "gameplay");
        try {
            FixConfig.load(dir);
            Assert.assertFalse(FixConfig.isFeatureEnabled("assets.scrapCanvases"));
            Assert.assertFalse(FixConfig.isMixinEnabled(
                    "com.eternal130.tfcpfix.mixin.assets.client.MixinItemLeatherScrapCanvas"));
            Assert.assertTrue(FixConfig.isFeatureEnabled("assets.iconFilenames"));
            Assert.assertTrue(FixConfig.isMixinEnabled(
                    "com.eternal130.tfcpfix.mixin.assets.client.MixinItemTerraIcons"));
        } finally {
            System.clearProperty(FixConfig.DISABLE_PROPERTY);
        }
    }

    @Test
    public void enabledGameplayCategoryKeepsScrapCanvasesEnabled() throws IOException {
        write("gameplay=true\nassets=true\nassets.scrapCanvases=true\n");
        FixConfig.load(dir);
        Assert.assertTrue(FixConfig.isFeatureEnabled("assets.scrapCanvases"));
        Assert.assertTrue(FixConfig.isMixinEnabled(
                "com.eternal130.tfcpfix.mixin.assets.client.MixinItemLeatherScrapCanvas"));
        Assert.assertTrue(FixConfig.isFeatureEnabled("assets.iconFilenames"));
        Assert.assertTrue(FixConfig.isMixinEnabled(
                "com.eternal130.tfcpfix.mixin.assets.client.MixinItemTerraIcons"));
    }

    @Test
    public void renderAllFacesCompatSwitchGatesWrapperMixins() throws IOException {
        write("performance.renderAllFacesCompat=false\n");
        FixConfig.load(dir);
        Assert.assertFalse("the renderAllFaces compat feature must be disabled",
                FixConfig.isFeatureEnabled("performance.renderAllFacesCompat"));
        Assert.assertFalse("the rotation wrapper Mixin must be disabled",
                FixConfig.isMixinEnabled(
                        "com.eternal130.tfcpfix.mixin.performance.client."
                                + "MixinRenderBlocksWithRotationAllFaces"));
        Assert.assertFalse("the FixUV wrapper Mixin must be disabled",
                FixConfig.isMixinEnabled(
                        "com.eternal130.tfcpfix.mixin.performance.client."
                                + "MixinRenderBlocksFixUVAllFaces"));
        Assert.assertTrue("solid meshing must stay enabled",
                FixConfig.isFeatureEnabled("performance.solidMeshing"));
    }

    @Test
    public void clothingDepthSwitchGatesOnlyItsMixin() throws IOException {
        write("gameplay.clothingDepth=false\n");
        FixConfig.load(dir);
        Assert.assertFalse("the clothing depth feature must be disabled",
                FixConfig.isFeatureEnabled("gameplay.clothingDepth"));
        Assert.assertFalse("the clothing depth Mixin must be disabled",
                FixConfig.isMixinEnabled(
                        "com.eternal130.tfcpfix.mixin.gameplay.client.MixinRenderClothingDepth"));
        Assert.assertTrue("the health GUI feature must stay enabled",
                FixConfig.isFeatureEnabled("gameplay.healthGui"));
        Assert.assertTrue("the health GUI Mixin must stay enabled",
                FixConfig.isMixinEnabled(
                        "com.eternal130.tfcpfix.mixin.gameplay.client.MixinGuiHealth"));
    }

    @Test
    public void inventoryAvatarLightingSwitchGatesBothMixins() throws IOException {
        write("gameplay.inventoryAvatarLighting=false\n");
        FixConfig.load(dir);
        Assert.assertFalse("the avatar lighting feature must be disabled",
                FixConfig.isFeatureEnabled("gameplay.inventoryAvatarLighting"));
        Assert.assertFalse("the avatar Mixin must be disabled",
                FixConfig.isMixinEnabled(
                        "com.eternal130.tfcpfix.mixin.gameplay.client.MixinGuiInventoryTFCAvatar"));
        Assert.assertFalse("the lighting Mixin must be disabled",
                FixConfig.isMixinEnabled(
                        "com.eternal130.tfcpfix.mixin.gameplay.client."
                                + "MixinPlayerRenderHandlerLighting"));
        Assert.assertTrue("the clothing depth feature must stay enabled",
                FixConfig.isFeatureEnabled("gameplay.clothingDepth"));
        Assert.assertTrue("the clothing depth Mixin must stay enabled",
                FixConfig.isMixinEnabled(
                        "com.eternal130.tfcpfix.mixin.gameplay.client.MixinRenderClothingDepth"));
    }

    @Test
    public void playerRenderMatrixSwitchGatesOnlyItsMixin() throws IOException {
        write("gameplay.playerRenderMatrix=false\n");
        FixConfig.load(dir);
        Assert.assertFalse("the player render matrix feature must be disabled",
                FixConfig.isFeatureEnabled("gameplay.playerRenderMatrix"));
        Assert.assertFalse("the player render matrix Mixin must be disabled",
                FixConfig.isMixinEnabled(
                        "com.eternal130.tfcpfix.mixin.gameplay.client."
                                + "MixinPlayerRenderHandlerMatrix"));
        Assert.assertTrue("the avatar lighting feature must stay enabled",
                FixConfig.isFeatureEnabled("gameplay.inventoryAvatarLighting"));
        Assert.assertTrue("the clothing depth feature must stay enabled",
                FixConfig.isFeatureEnabled("gameplay.clothingDepth"));
        Assert.assertTrue("the clothing depth Mixin must stay enabled",
                FixConfig.isMixinEnabled(
                        "com.eternal130.tfcpfix.mixin.gameplay.client."
                                + "MixinRenderClothingDepth"));
        for (String mixin : Arrays.asList(
                "com.eternal130.tfcpfix.mixin.gameplay.client.MixinGuiInventoryTFCAvatar",
                "com.eternal130.tfcpfix.mixin.gameplay.client.MixinPlayerRenderHandlerLighting")) {
            Assert.assertTrue(mixin + " must stay enabled", FixConfig.isMixinEnabled(mixin));
        }
    }

    @Test
    public void gameplayCategoryDisablesAllBatch5VisualFeatures() throws IOException {
        write("gameplay=false\n");
        FixConfig.load(dir);
        for (String feature : Arrays.asList("gameplay.clothingDepth",
                "gameplay.inventoryAvatarLighting", "gameplay.playerRenderMatrix")) {
            Assert.assertFalse(feature + " must be disabled",
                    FixConfig.isFeatureEnabled(feature));
        }
        for (String mixin : Arrays.asList(
                "com.eternal130.tfcpfix.mixin.gameplay.client.MixinRenderClothingDepth",
                "com.eternal130.tfcpfix.mixin.gameplay.client.MixinGuiInventoryTFCAvatar",
                "com.eternal130.tfcpfix.mixin.gameplay.client.MixinPlayerRenderHandlerLighting",
                "com.eternal130.tfcpfix.mixin.gameplay.client.MixinPlayerRenderHandlerMatrix")) {
            Assert.assertFalse(mixin + " must be disabled", FixConfig.isMixinEnabled(mixin));
        }
        Assert.assertTrue("independent asset fixes must stay enabled",
                FixConfig.isFeatureEnabled("assets.iconFilenames"));
    }

    @Test
    public void environmentGameplayDisableSkipsBatch5VisualMixins() throws IOException {
        write("gameplay=true\n");
        System.setProperty(FixConfig.DISABLE_PROPERTY, "gameplay");
        try {
            FixConfig.load(dir);
            for (String feature : Arrays.asList("gameplay.clothingDepth",
                    "gameplay.inventoryAvatarLighting", "gameplay.playerRenderMatrix")) {
                Assert.assertFalse(feature + " must be disabled",
                        FixConfig.isFeatureEnabled(feature));
            }
            for (String mixin : Arrays.asList(
                    "com.eternal130.tfcpfix.mixin.gameplay.client.MixinRenderClothingDepth",
                    "com.eternal130.tfcpfix.mixin.gameplay.client.MixinGuiInventoryTFCAvatar",
                    "com.eternal130.tfcpfix.mixin.gameplay.client.MixinPlayerRenderHandlerLighting",
                    "com.eternal130.tfcpfix.mixin.gameplay.client.MixinPlayerRenderHandlerMatrix")) {
                Assert.assertFalse(mixin + " must be disabled", FixConfig.isMixinEnabled(mixin));
            }
            Assert.assertTrue("independent asset fixes must stay enabled",
                    FixConfig.isFeatureEnabled("assets.iconFilenames"));
        } finally {
            System.clearProperty(FixConfig.DISABLE_PROPERTY);
        }
    }

    @Test
    public void loadingTwiceDoesNotDuplicateKeys() throws IOException {
        FixConfig.load(dir);
        File file = new File(dir, FixConfig.FILE_NAME);
        String first = read(file);
        FixConfig.load(dir);
        Assert.assertEquals(first, read(file));
    }
}
