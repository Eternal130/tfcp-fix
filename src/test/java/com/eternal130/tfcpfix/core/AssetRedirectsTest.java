package com.eternal130.tfcpfix.core;

import org.junit.Assert;
import org.junit.Test;

public class AssetRedirectsTest {
    @Test
    public void iconNameRedirectsRenamedIcons() {
        Assert.assertEquals("terrafirmacraftplus:CoconutShell",
                AssetRedirects.iconName("terrafirmacraftplus:coconutShell"));
        Assert.assertEquals("terrafirmacraftplus:Solid Glass",
                AssetRedirects.iconName("terrafirmacraftplus:Glass"));
        Assert.assertEquals("terrafirmacraftplus:Molten Glass",
                AssetRedirects.iconName("terrafirmacraftplus:Molten Glass"));
        Assert.assertEquals("terrafirmacraftplus:Coconut Shell",
                AssetRedirects.iconName("terrafirmacraftplus:Coconut Shell"));
        Assert.assertNull(AssetRedirects.iconName(null));
    }

    @Test
    public void patternPathRedirectsScrapTextures() {
        Assert.assertEquals("textures/items/armor/clothing/Flat Fur.png",
                AssetRedirects.patternPath("textures/items/armor/clothing/Flat Fur Scrap.png"));
        Assert.assertEquals("textures/items/armor/clothing/Flat Bear Fur.png",
                AssetRedirects.patternPath("textures/items/armor/clothing/Flat Bear Fur Scrap.png"));
        Assert.assertEquals("textures/items/armor/clothing/Flat Wolf Fur.png",
                AssetRedirects.patternPath("textures/items/armor/clothing/Flat Wolf Fur Scrap.png"));
        Assert.assertEquals("textures/items/armor/clothing/Flat Fur.png",
                AssetRedirects.patternPath("textures/items/armor/clothing/Flat Fur.png"));
        Assert.assertEquals("textures/items/armor/clothing/Other.png",
                AssetRedirects.patternPath("textures/items/armor/clothing/Other.png"));
        Assert.assertNull(AssetRedirects.patternPath(null));
    }
}
