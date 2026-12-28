package com.eternal130.tfcpfix.mixin;

import com.eternal130.tfcpfix.config.Feature;
import com.eternal130.tfcpfix.config.ToggleRegistry;

import org.junit.Assert;
import org.junit.Test;
import org.spongepowered.asm.lib.ClassReader;
import org.spongepowered.asm.lib.ClassVisitor;
import org.spongepowered.asm.lib.MethodVisitor;
import org.spongepowered.asm.lib.Opcodes;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class MixinWiringTest {
    /** mixin config entry -> strings that must appear in the mixin source */
    private static final Map<String, List<String>> REQUIRED = new LinkedHashMap<String, List<String>>();

    static {
        // Each batch-1 task adds one entry here before its mixin exists.
        REQUIRED.put("crash.MixinItemCreateEntity", Arrays.asList(
                "ItemFoodTFC", "ItemLargeVessel", "ItemTerraBlock", "ItemTerra",
                "ItemPotteryBase", "ItemCustomAxe", "ItemCustomBow",
                "ItemCustomFishingRod", "ItemCustomHoe", "ItemCustomPickaxe",
                "ItemFlintSteel", "ItemTerraTool", "ItemWeapon"));
        REQUIRED.put("crash.MixinInventoryPlayerTFC",
                Arrays.asList("InventoryPlayerTFC", "setInventorySlotContents"));
        REQUIRED.put("crash.client.MixinGuiContainerCreativeTFC",
                Arrays.asList("GuiContainerCreativeTFC", "handleMouseClick",
                        "CreativeInventoryClickPacket", "slotClick"));
        REQUIRED.put("crash.MixinBlockLogPile", Arrays.asList("BlockLogPile", "isFlammable", "updateTick"));
        REQUIRED.put("crash.MixinTFC_Core", Arrays.asList("TFC_Core", "isValidCharcoalPitCover"));
        REQUIRED.put("crash.MixinTELogPile", Arrays.asList("TELogPile", "setOnFire", "extinguishFire"));
        REQUIRED.put("crash.client.MixinRenderBlocksWithRotation", Arrays.asList("getBlockIcon", "IconSourceRenderer"));
        REQUIRED.put("crash.client.MixinRenderRoof", Arrays.asList("RenderRoof", "renderStandardBlockWithIconSource"));
        REQUIRED.put("crash.MixinBlockStone", Arrays.asList("BlockStone", "getIcon"));
        REQUIRED.put("crash.MixinBlockStair", Arrays.asList("BlockStair", "isSideSolid"));
        REQUIRED.put("crash.MixinBlockPartial", Arrays.asList("BlockPartial", "getFlammability"));
        REQUIRED.put("crash.MixinChiselMode_Slab", Arrays.asList("ChiselMode_Slab", "TEPartial"));
        REQUIRED.put("crash.MixinChiselMode_Stair", Arrays.asList("ChiselMode_Stair", "TEPartial"));
        REQUIRED.put("crash.client.MixinTFC_CoreRender", Arrays.asList("TFC_CoreRender", "renderBlockStairs"));
        REQUIRED.put("crash.MixinTEDetailed", Arrays.asList("TEDetailed", "handleDataPacket", "DetailedSelection"));
        REQUIRED.put("crash.MixinBlockDetailed", Arrays.asList("BlockDetailed", "collisionRayTrace", "onBlockActivatedServer"));
        REQUIRED.put("crash.MixinChiselMode_DetailedStairs",
                Arrays.asList("ChiselMode_Detailed", "onUsedHandler", "StairShape"));
        REQUIRED.put("crash.MixinBlockRoad", Arrays.asList("BlockRoad", "onBlockActivated", "ItemBlock"));
        REQUIRED.put("crash.client.MixinGuiKnapping", Arrays.asList("GuiKnapping", "specialCraftingType"));
        REQUIRED.put("crash.MixinContainerSpecialCrafting", Arrays.asList("ContainerSpecialCrafting", "specialCraftingType"));
        REQUIRED.put("crash.MixinBlockMangroveRoot", Arrays.asList("BlockMangroveRoot", "getVectorStructureStart"));
        REQUIRED.put("crash.MixinTFC_Climate", Arrays.asList("TFC_Climate", "getBioTemperature", "ConcurrentHashMap"));
        REQUIRED.put("crash.MixinBlockWoodSupport", Arrays.asList("BlockWoodSupport", "harvestBlock"));
        REQUIRED.put("crash.MixinTFCChunkProviderGenerate", Arrays.asList("TFCChunkProviderGenerate", "getPossibleCreatures"));
        REQUIRED.put("crash.MixinTEFoodPrep", Arrays.asList("TEFoodPrep", "updateEntity"));
        REQUIRED.put("crash.MixinItemAlcohol",
                Arrays.asList("ItemAlcohol", "drinking", "DrinkSips.cap", "SipsConsumed"));
        REQUIRED.put("crash.MixinItemDrinkAccess", Arrays.asList("ItemDrink", "canDrinkInParts", "tier"));
        REQUIRED.put("crash.MixinItemDrinkSips",
                Arrays.asList("ItemDrink", "drinking", "postDrink", "DrinkSips.sips",
                        "SipsConsumed", "WaterConsumed"));
        REQUIRED.put("crash.MixinItemSetupDrinkParts",
                Arrays.asList("ItemSetup", "method = \"setup\"", "@At(\"TAIL\")",
                        "TFCItems.mead", "TFCItems.milk", "TFCItems.coconutJuice",
                        "setCanDrinkInParts(true)"));
        REQUIRED.put("crash.client.MixinMinecraftPickBlock", Arrays.asList("Minecraft", "func_147112_ai", "PickBlockHandler"));
        REQUIRED.put("crash.client.MixinTFC_CoreRenderShaders", Arrays.asList("TFC_CoreRender", "renderBlockStairs", "ShadersCompat"));
        REQUIRED.put("crash.client.MixinRenderDetailedShaders", Arrays.asList("RenderDetailed", "renderBlockDetailed", "ShadersCompat"));
        REQUIRED.put("crash.MixinBlockGrass", Arrays.asList("BlockGrass", "canGrassLive", "getHeightAdjustedTemp"));
        REQUIRED.put("performance.MixinTFC_ClimateMaps", Arrays.asList("worldPair", "ConcurrentHashMap"));
        REQUIRED.put("performance.MixinTFC_CoreMaps", Arrays.asList("cdmMap", "ConcurrentHashMap"));
        REQUIRED.put("performance.MixinWeatherManager", Arrays.asList("getDailyTemp", "getWeeklyTemp"));
        REQUIRED.put("performance.MixinDataCache", Arrays.asList("getDataCacheBlock", "cleanupCache"));
        REQUIRED.put("performance.MixinTFC_ClimateAccess",
                Arrays.asList("getTemp0", "getTemp", "PRECALC_GRASS_VARIATION"));
        REQUIRED.put("performance.client.MixinTFC_ClimateForget", Arrays.asList("removeCacheManager", "ClimateMemo"));
        REQUIRED.put("performance.client.MixinTFC_ClimateColors",
                Arrays.asList("getGrassColor", "getFoliageColor", "ClimateColors"));
        REQUIRED.put("performance.client.MixinClientProxyClimate",
                Arrays.asList("grassColorMultiplier", "foliageColorMultiplier"));
        REQUIRED.put("performance.client.MixinRenderBlocksWithRotationState",
                Arrays.asList("RenderBlocksWithRotation", "rotation", "yRotation",
                        "unitX", "neighborVectors", "xyz", "abZ", "RotationState"));
        REQUIRED.put("performance.client.MixinRenderBlocksWithRotationAllFaces",
                Arrays.asList("RenderBlocksWithRotation", "<init>", "old.renderAllFaces",
                        "((RenderBlocks) (Object) this).renderAllFaces"));
        REQUIRED.put("performance.client.MixinRenderBlocksFixUVAllFaces",
                Arrays.asList("RenderBlocksFixUV", "<init>", "update", "old.renderAllFaces",
                        "((RenderBlocks) (Object) this).renderAllFaces"));
        REQUIRED.put("performance.client.MixinRenderBranchRotation",
                Arrays.asList("RenderBranch", "renderWorldBlock", "rotation", "yRotation", "RotationState"));
        REQUIRED.put("performance.client.MixinRenderLeafLitterRotation",
                Arrays.asList("RenderLeafLitter", "renderWorldBlock", "rotation", "yRotation", "RotationState"));
        REQUIRED.put("performance.client.MixinRenderUndergrowthRotation",
                Arrays.asList("RenderUndergrowth", "renderInventoryBlock", "rotation", "yRotation", "RotationState"));
        REQUIRED.put("performance.client.MixinClientProxyFoliageRenderers",
                Arrays.asList("ClientProxy", "registerRenderInformation", "FoliageRenderers"));
        REQUIRED.put("performance.client.MixinRenderBranchGL",
                Arrays.asList("RenderBranch", "renderWorldBlock",
                        "glEnable", "glPushMatrix", "glPopMatrix"));
        REQUIRED.put("performance.client.MixinRenderUndergrowthGL",
                Arrays.asList("RenderUndergrowth", "renderWorldBlock", "glScaled"));
        REQUIRED.put("performance.client.MixinRenderBlocksWithRotationGL",
                Arrays.asList("RenderBlocksWithRotation", "drawInterpolatedCrossedSquares",
                        "renderPalmFrond",
                        "func_147768_a", "func_147806_b", "func_147761_c",
                        "func_147734_d", "func_147798_e", "func_147764_f",
                        "glIsEnabled", "glDisable", "glEnable"));
        REQUIRED.put("performance.client.MixinBlockCustomLeavesCull",
                Arrays.asList("BlockCustomLeaves", "shouldSideBeRendered", "woodNames",
                        "FAST_HOLES", "Joshua"));
        REQUIRED.put("performance.client.MixinBlockFruitLeavesCull",
                Arrays.asList("BlockFruitLeaves", "shouldSideBeRendered"));
        REQUIRED.put("performance.client.MixinBlockCustomLeavesColor",
                Arrays.asList("BlockCustomLeaves", "colorMultiplier", "fancyGraphics", "FancyLeafJitter"));
        REQUIRED.put("performance.client.MixinRenderBlocksWithRotationFaces",
                Arrays.asList("renderFaceYNeg", "renderFaceYPos", "tfcpfix$faces$setSkipFaces",
                        "FaceSkipControl"));
        REQUIRED.put("performance.client.MixinRenderBranchFaces",
                Arrays.asList("RenderBranch", "renderWorldBlock", "staticTopBottom",
                        "sourceCoversEnd", "setOverrideBlockTexture",
                        "clearOverrideBlockTexture", "@Local", "handled", "branch", "meta"));
        REQUIRED.put("performance.client.MixinBlockBranchCull",
                Arrays.asList("BlockBranch", "shouldSideBeRendered", "isOpaqueCube"));
        REQUIRED.put("performance.client.MixinRenderBranchMoss",
                Arrays.asList("RenderBranch", "renderWorldBlock", "createVectorHelper",
                        "rotateAroundX", "rotateAroundY", "MossDirections", "RotationState",
                        "RotationState.getRotation", "RotationState.getYRotation",
                        "@Local", "@Slice", "RenderBlocksWithRotation"));
        REQUIRED.put("performance.client.MixinRenderBranchBake",
                Arrays.asList("RenderBranch", "renderWorldBlock", "getDistanceToTrunk",
                        "PrintStream", "println", "not handled", "BranchDistance"));
        REQUIRED.put("performance.client.MixinClientProxyDetailedRenderers",
                Arrays.asList("ClientProxy", "registerRenderInformation", "DetailedRenderHandler",
                        "TFCBlocks.detailedRenderId", "TFCBlocks.stairRenderId",
                        "registerBlockHandler(TFCBlocks.detailedRenderId"));
        REQUIRED.put("performance.MixinCollisionRayTraceDetailed",
                Arrays.asList("CollisionRayTraceDetailed", "rayTraceSubBlocks", "VoxelRay"));
        REQUIRED.put("performance.MixinBlockDetailedCollision",
                Arrays.asList("BlockDetailed", "addCollisionBoxesToList", "VoxelRuns",
                        "setBlockBoundsBasedOnSelection", "voxelOf"));
        REQUIRED.put("performance.MixinTEWoodConstruct",
                Arrays.asList("TEWoodConstruct", "PlankBoxes", "plankBoxesCache",
                        "plankBoxesData", "tfcpfix$planks$plankBoxes", "WoodConstructBoxes"));
        REQUIRED.put("performance.MixinBlockWoodConstructCollision",
                Arrays.asList("BlockWoodConstruct", "addCollisionBoxesToList", "PlankBoxes",
                        "intersectsWith"));
        REQUIRED.put("performance.client.MixinBlockWoodConstructRendering",
                Arrays.asList("BlockWoodConstruct", "shouldSideBeRendered", "WoodConstructFaces"));
        REQUIRED.put("performance.client.MixinClientProxyWoodConstruct",
                Arrays.asList("ClientProxy", "registerRenderInformation", "WoodConstructRenderer",
                        "TFCBlocks.woodConstructRenderId", "registerBlockHandler"));
        REQUIRED.put("performance.client.MixinBlockStackedLogHoriz",
                Arrays.asList("BlockStackedLogHoriz", "extends BlockLogHoriz", "@Override",
                        "shouldSideBeRendered", "LogPileFaces.faceMask",
                        "super.shouldSideBeRendered"));
        REQUIRED.put("performance.client.MixinClientProxyLogPile",
                Arrays.asList("ClientProxy", "registerRenderInformation",
                        "RotationState.isAvailable()", "ThreadSafeLogPileRenderer",
                        "LogPileRenderer", "TFCBlocks.logPileRenderId",
                        "registerBlockHandler(TFCBlocks.logPileRenderId"));
        REQUIRED.put("performance.MixinTERoadTick",
                Arrays.asList("@Mixin(value = TERoad.class, remap = false)",
                        "extends NetworkTileEntity",
                        "canUpdate", "readFromNBT", "writeToNBT",
                        "hasKey(\"dirtID\")", "hasKey(\"gravelID\")", "hasKey(\"stoneID\")",
                        "removeTag(\"halfHeight\")"));
        REQUIRED.put("performance.MixinTERoadSync",
                Arrays.asList("@Mixin(value = TERoad.class, remap = false)",
                        "extends NetworkTileEntity", "implements RoadSyncAccess",
                        "RoadSyncWindow", "getDescriptionPacket",
                        "super.getDescriptionPacket()", "markDirty()",
                        "markBlockForUpdate", "tfcpfix$lastSyncTick"));
        REQUIRED.put("performance.MixinBlockRoadPlacement",
                Arrays.asList("@Mixin(value = BlockRoad.class, remap = false)",
                        "extends BlockTerraContainer", "onBlockPlacedBy",
                        "road.setDirt(0)", "TFCBlocks.stoneRoad", "road.setGravel(0)",
                        "road.setMortar(true)", "road.setStone(0)", "tfcpfix$sync"));
        REQUIRED.put("performance.MixinBlockRoadSync",
                Arrays.asList("BlockRoad", "onBlockActivated", "@Redirect",
                        "Lnet/minecraft/world/World;markBlockForUpdate(III)V",
                        "RoadSyncAccess", "require = 2"));
        REQUIRED.put("performance.MixinItemCustomShovelRoadSync",
                Arrays.asList("ItemCustomShovel", "onItemUse", "@Redirect",
                        "Lnet/minecraft/world/World;markBlockForUpdate(III)V",
                        "RoadSyncAccess", "require = 2"));
        REQUIRED.put("performance.MixinItemTrowelRoadSync",
                Arrays.asList("ItemTrowel", "onItemUse", "@Redirect",
                        "Lcom/dunk/tfc/TileEntities/TERoad;broadcastPacketInRange()V",
                        "RoadSyncAccess", "require = 1"));
        REQUIRED.put("performance.client.MixinBlockRoadCull",
                Arrays.asList("@Mixin(value = BlockRoad.class, remap = false)",
                        "shouldSideBeRendered", "RoadFaceCulling.isCulled"));
        REQUIRED.put("performance.client.MixinRenderRoadCull",
                Arrays.asList("@Mixin(value = RenderRoad.class, remap = false)",
                        "@Overwrite(remap = false)", "renderWorldBlock",
                        "RoadGeometry.top", "RoadFaceCulling.layerMask",
                        "RoadFaceCulling.swap", "renderLayer", "neighborTop",
                        "mask == 63", "finally"));
        REQUIRED.put("performance.client.MixinTESRQuern",
                Arrays.asList("TESRQuern", "renderTileEntityAt", "TesrShade", "TesrLighting",
                        "beginFace", "beginHandleFace", "getLightBrightnessForSkyBlocks", "getWorldObj",
                        "glPushAttrib", "glPopAttrib",
                        "BASE_TEXTURE", "TOP1_TEXTURE", "TOP2_TEXTURE", "WOOD_TEXTURE"));
        REQUIRED.put("performance.client.MixinTESRBellows",
                Arrays.asList("TESRBellows", "renderTileEntityAt", "TesrShade", "TesrLighting",
                        "beginFace", "getLightBrightnessForSkyBlocks", "getWorldObj",
                        "glPushAttrib", "glPopAttrib", "FRONT_TEXTURE", "BACK_TEXTURE",
                        "SIDE1_TEXTURE", "SIDE2_TEXTURE", "SIDE3_TEXTURE", "SIDE4_TEXTURE"));
        REQUIRED.put("performance.client.MixinCompositeBowItemRenderer",
                Arrays.asList("CompositeBowItemRenderer", "renderItem", "glPopMatrix"));
        REQUIRED.put("performance.client.MixinKnifeItemRenderer",
                Arrays.asList("KnifeItemRenderer", "renderItem", "glPopMatrix"));
        REQUIRED.put("performance.client.MixinPaddleItemRenderer",
                Arrays.asList("PaddleItemRenderer", "renderItem", "glPopMatrix"));
        REQUIRED.put("performance.client.MixinPoleItemRenderer",
                Arrays.asList("PoleItemRenderer", "renderItem", "glPopMatrix"));
        REQUIRED.put("performance.client.MixinSextantItemRenderer",
                Arrays.asList("SextantItemRenderer", "renderItem", "glPopMatrix"));
        REQUIRED.put("performance.client.MixinSlingItemRenderer",
                Arrays.asList("SlingItemRenderer", "renderItem", "glPopMatrix"));
        REQUIRED.put("performance.client.MixinPlankHighlightCull",
                Arrays.asList("PlankHighlightHandler", "drawBlockHighlightEvent",
                        "GL_CULL_FACE", "RenderThreads"));
        REQUIRED.put("performance.client.MixinRenderRoofCull",
                Arrays.asList("RenderRoof", "renderWorldBlockWithRotation",
                        "GL_CULL_FACE", "RenderThreads"));
        REQUIRED.put("performance.client.MixinRenderClothingRescale",
                Arrays.asList("RenderClothing", "switchRender", "GL_RESCALE_NORMAL",
                        "RenderThreads"));
        REQUIRED.put("performance.client.MixinTESRCoracleLighting",
                Arrays.asList("TESRCoracle", "renderAt", "GL_LIGHTING", "RenderThreads"));
        REQUIRED.put("gameplay.MixinRecipesSewingRepairs",
                Arrays.asList("Recipes", "registerSewingRepairRecipes", "SewingRepairs",
                        "@At(\"HEAD\")", "cancellable = true", "cancel()", "require = 1"));
        REQUIRED.put("gameplay.MixinClothingManagerRepairs",
                Arrays.asList("ClothingManager", "removeRepairRecipes", "RepairRecipeRegistry",
                        "tfcpfix$repairs$", "CopyOnWriteArrayList",
                        "SewingRepairs", "removeRepairRecipesFrom"));
        REQUIRED.put("gameplay.MixinRecipesClothingRecipes",
                Arrays.asList("Recipes", "registerClothingRecipes", "BEARFUR", "WOLFFUR",
                        "shortShirtSleeves", "shirtBody", "cottonShorts", "cottonCloth",
                        "ordinal = 1", "require = 1"));
        REQUIRED.put("gameplay.MixinContainerSewing",
                Arrays.asList("ContainerSewing", "slotClick", "@Overwrite(remap = true)",
                        "checkForRecipe", "getRecipe", "checkForRecipeSelf",
                        "-5023", "-5025", "-5026", "ironNeedle", "clientGUI"));
        REQUIRED.put("gameplay.client.MixinGuiContainerCreativeTFCHotbar",
                Arrays.asList("GuiContainerCreativeTFC", "setCurrentCreativeTab",
                        "selectedTabIndex", "45", "50"));
        REQUIRED.put("gameplay.client.MixinGuiSewing",
                Arrays.asList("GuiSewing", "updateScreen", "completeReady",
                        "slotsLocked", "currentTexture", "GETSTATIC", "PUTSTATIC",
                        "@Unique", "stitchesChanged = false"));
        REQUIRED.put("gameplay.MixinRecipesLeatherScraps",
                Arrays.asList("Recipes", "registerKnapPatternNames()V", "registerClothingScrap",
                        "shortShirtSleeves", "bagPiece", "quiverPiece", "saddlePiece",
                        "registerToolRecipes()V", "addRecipe", "require = 2"));
        REQUIRED.put("gameplay.MixinCraftingHandlerScraps",
                Arrays.asList("CraftingHandler", "onCrafting", "giveItemToPlayer",
                        "getScrapDamageValue", "tfcpfix$scrapDamage", "@Unique",
                        "tfcpfix$scrapDamage >= 0", "ordinal = 0", "require = 1"));
        REQUIRED.put("gameplay.client.MixinTFC_TexturesCanvas",
                Arrays.asList("TFC_Textures", "loadClothingPattern",
                        "CanvasAlpha.fixedAlpha", "CallbackInfoReturnable<boolean[][]>",
                        "@Local(name = \"image\")", "ordinal = 1"));
        REQUIRED.put("gameplay.MixinItemPotteryMoldBase",
                Arrays.asList("ItemPotteryMoldBase", "HOT_FULL_TAG = \"TFC_HotFull\"",
                        "MetalUnitMath.units(", "MetalUnitMath.isHotRow(",
                        "MetalUnitMath.emptyDamage(", "MetalUnitMath.addedUnits(",
                        "MetalUnitMath.damageAfterAdd(", "MetalUnitMath.maxDamage(",
                        "boolean hot = TFC_ItemHeat.isCookable(i) > 0",
                        "&& TFC_ItemHeat.hasTemp(i)",
                        "TFC_ItemHeat.isCookable(is) > 0",
                        "TFC_ItemHeat.getTemp(i) >= TFC_ItemHeat.isCookable(i)",
                        "boolean effectiveHotFull = isHotFull(i)",
                        "hot && MetalUnitMath.isHotRow(damage, baseDamage, counter)",
                        "public int getPossibleUnits(ItemStack i)",
                        "return maxUnits - MetalUnitMath.units(i.getItemDamage(), baseDamage, counter, maxUnits,",
                        "isHotFull(i));",
                        "else if (hot && !isHotFull(is))",
                        "onUpdate", "getUnits", "getPossibleUnits", "setToMinimumUnits", "addUnits",
                        "updateMaxDamage", "setBaseDamage", "setCounter", "setMaxUnits",
                        "@Overwrite(remap = true)"));
        REQUIRED.put("gameplay.MixinItemPotteryBase",
                Arrays.asList("ItemPotteryBase", "onSmashed", "canSmash",
                        "MetalRegistry.instance.getMetalFromItem(stack.getItem())",
                        "m != null && m != Global.GARBAGE && amount > 0",
                        "item.getItem() instanceof ItemMeltedMetal"));
        REQUIRED.put("gameplay.MixinItemPotterySheetMold",
                Arrays.asList("ItemPotterySheetMold", "addItemInformation",
                        "getMetalReturnAmount", "getUnits", "getMaxUnits",
                        "onUpdate", "super.onUpdate(is, world, entity, i, isSelected)",
                        "@Overwrite(remap = true)"));
        REQUIRED.put("gameplay.MixinItemPotteryBlowpipe",
                Arrays.asList("ItemPotteryBlowpipe", "addItemInformation",
                        "int units = getUnits(is);", "getMaxUnits()"));
        REQUIRED.put("gameplay.MixinItemPotterySmallVessel",
                Arrays.asList("ItemPotterySmallVessel", "onSmashed", "MetalType", "MetalAmount",
                        "ItemMetalChunk.setItemMetal", "ItemMetalChunk.setItemReturnAmount",
                        "Math.min(amount, Short.MAX_VALUE)"));
        REQUIRED.put("gameplay.MixinContainerMold",
                Arrays.asList("ContainerMold", "detectAndSendChanges", "ItemPotteryMoldBase",
                        "((ItemPotteryMoldBase) is.getItem()).setToMinimumUnits(is);",
                        "int sourceUnits = sourceMold.getUnits(sourceStack);",
                        "int inputUnits = inputMold.getUnits(inputStack);",
                        "if (sourceUnits > 0 && inputUnits < inputMold.getMaxUnits())",
                        "sourceMold.addUnits(sourceStack, sourceUnits - 1);",
                        "inputMold.addUnits(inputStack, inputUnits + 1);",
                        "if (sourceUnits - 1 <= 0)",
                        "int leftover = sourceUnits - unitsAdded;",
                        "((ItemPotteryMoldBase) sourceItem).addUnits(sourceStack, leftover);",
                        "@Overwrite(remap = true)"));
        REQUIRED.put("gameplay.MixinContainerLiquidVessel",
                Arrays.asList("ContainerLiquidVessel", "detectAndSendChanges",
                        "int added = Math.min(2, metalAmount);",
                        "addUnits(is, added)",
                        "int remaining = metalAmount - added;",
                        "nbt.setInteger(\"MetalAmount\", remaining);",
                        "@Overwrite(remap = true)"));
        REQUIRED.put("gameplay.MixinSlotLiquidVessel",
                Arrays.asList("SlotLiquidVessel", "isItemValid",
                        "getUnits(itemstack)", "getMaxUnits()",
                        "itemstack.getItemDamage() == 1", "@Overwrite(remap = true)"));
        REQUIRED.put("gameplay.MixinTECrucible",
                Arrays.asList("TECrucible", "updateEntity",
                        "int units = ((ItemPotteryMoldBase) itemToSmelt).getUnits(stackToSmelt);",
                        "if (units > 1)",
                        "((ItemPotteryMoldBase) itemToSmelt).setToMinimumUnits(stackToSmelt);",
                        "((ItemPotteryMoldBase) itemToSmelt).addUnits(stackToSmelt, units - 1);",
                        "this.addMetal(inputMetal, (short) Math.max(0, units));",
                        "@Overwrite(remap = true)"));
        REQUIRED.put("gameplay.MixinTECrucibleHeat",
                Arrays.asList("TECrucible", "updateEntity",
                        "priority = 1100",
                        "TFC_ItemHeat.isCookable",
                        "Lcom/dunk/tfc/api/TFC_ItemHeat;isCookable"
                                + "(Lnet/minecraft/item/ItemStack;)F",
                        "CrucibleMelt.resolve(cookable, smeltable, meltingPoint)",
                        "TFC_Climate.getHeightAdjustedTemp",
                        "tempTick = 0", "@At(\"RETURN\")",
                        "remap = true", "require = 1"));
        REQUIRED.put("gameplay.MixinItemMeltedMetal",
                Arrays.asList("ItemMeltedMetal", "addItemInformation", "onUpdate",
                        "int units = getUnits(is);", "units < getMaxUnits()",
                        "super.onUpdate(is, world, entity, i, isSelected);",
                        "@Overwrite(remap = true)"));
        REQUIRED.put("gameplay.MixinItemCustomBucket",
                Arrays.asList("ItemCustomBucket", "implements ISmashable",
                        "canSmash", "onSmashed", "smashAnimate",
                        "CeramicBucketSmash.canSmash(", "onUpdate", "setItemDamage(0)"));
        REQUIRED.put("gameplay.MixinItemCustomBucketMilk",
                Arrays.asList("ItemCustomBucketMilk", "implements ISmashable",
                        "canSmash", "onSmashed", "smashAnimate",
                        "onEaten", "createTag(is, 20f)",
                        "new ItemStack(TFCItems.clayBucketEmpty)",
                        "@Overwrite(remap = true)"));
        REQUIRED.put("gameplay.MixinItemCustomBucketHoney",
                Arrays.asList("ItemCustomBucketHoney", "implements ISmashable",
                        "canSmash", "onSmashed", "smashAnimate",
                        "CeramicBucketSmash.smashAnimate("));
        REQUIRED.put("gameplay.MixinItemPlasterBucket",
                Arrays.asList("ItemPlasterBucket", "implements ISmashable",
                        "canSmash", "onSmashed", "smashAnimate",
                        "CeramicBucketSmash.smashAnimate("));
        REQUIRED.put("gameplay.MixinRecipesKilnBucket",
                Arrays.asList("Recipes", "registerKilnRecipes", "clayBucketEmpty",
                        "setItemDamage(0)"));
        REQUIRED.put("gameplay.MixinTEBarrelMilk",
                Arrays.asList("TEBarrel", "updateEntity",
                        "instanceof ItemCustomBucketMilk", "TFCItems;woodenBucketMilk",
                        "@Local(index = 5)"));
        REQUIRED.put("gameplay.MixinEntityItemTFC",
                Arrays.asList("EntityItemTFC", "CeramicBucketSmash.isBucketItem(",
                        "instanceof ISmashable", "canSmash(stack)",
                        "isImmuneToFire", "@At(\"RETURN\")", "<init>"));
        REQUIRED.put("gameplay.MixinPlayerInteractHandler",
                Arrays.asList("PlayerInteractHandler", "handleDrinkingWater",
                        "lastCheck > now", "lastCheck + 20 > now",
                        "lastDrink.remove", "TFC_Time.getTotalTicks()",
                        "@Overwrite(remap = false)"));
        REQUIRED.put("gameplay.MixinTEBarrelDrain",
                Arrays.asList("TEBarrel", "@Redirect", "IFluidContainerItem;drain",
                        "addLiquid(Lnet/minecraft/item/ItemStack;)"
                                + "Lnet/minecraft/item/ItemStack;",
                        "updateEntity", "amount - isfs.amount",
                        "@Share(\"drainAmount\") LocalIntRef"));
        REQUIRED.put("gameplay.MixinItemDrinkFreshwater",
                Arrays.asList("ItemDrink", "onItemRightClick",
                        "FluidStack heldFluid", "boolean freshWater",
                        "heldFluid != null",
                        "heldFluid.getFluid() == TFCFluids.FRESHWATER",
                        "@Overwrite(remap = true)"));
        REQUIRED.put("gameplay.MixinBlockCustomSnow",
                Arrays.asList("BlockCustomSnow", "BlockInvisible", "TFCBlocks.leaves3",
                        "getMaterial().isLiquid", "BlockWorldItem", "BlockLeafLitter",
                        "meta < 3", "@Overwrite(remap = true)", "@Overwrite(remap = false)"));
        REQUIRED.put("gameplay.MixinEntityCreeperCanopySpawn",
                Arrays.asList("EntityCreeperTFC", "getCanSpawnHere", "TFCBlocks.leaves3"));
        REQUIRED.put("gameplay.MixinEntitySkeletonCanopySpawn",
                Arrays.asList("EntitySkeletonTFC", "getCanSpawnHere", "TFCBlocks.leaves3"));
        REQUIRED.put("gameplay.MixinEntitySpiderCanopySpawn",
                Arrays.asList("EntitySpiderTFC", "getCanSpawnHere", "TFCBlocks.leaves3"));
        REQUIRED.put("gameplay.MixinEntityZombieCanopySpawn",
                Arrays.asList("EntityZombieTFC", "getCanSpawnHere", "TFCBlocks.leaves3"));
        REQUIRED.put("gameplay.MixinTFC_CoreFuel",
                Arrays.asList("TFC_Core", "getFuelMaterial", "@Overwrite(remap = false)",
                        "TFCItems.stick", "TFCItems.stickBundle", "TFCBlocks.peat",
                        "TFCItems.coal", "WoodFuel.forWood", "is.getItemDamage() / 2"));
        REQUIRED.put("gameplay.MixinEnumFuelMaterial",
                Arrays.asList("EnumFuelMaterial", "getFuelProfile", "@Overwrite(remap = false)",
                        "FuelTaste.profile"));
        REQUIRED.put("gameplay.MixinTEBarrelTannin",
                Arrays.asList("TEBarrel", "registerRecipes", "BarrelManager.getInstance",
                        "TFCItems.logs", "2 * 27", "chopped",
                        "TFCFluids.FRESHWATER", "TFCFluids.TANNIN", "require = 1"));
        REQUIRED.put("gameplay.MixinTECropTemperature",
                Arrays.asList("TECrop", "updateEntity", "getDayFromTotalHours",
                        "TFC_Time.HOUR_LENGTH", "getDayOfYearFromTick",
                        "require = 1"));
        REQUIRED.put("gameplay.MixinBlockBranchRegrowth",
                Arrays.asList("BlockBranch", "updateTick", "BranchTicks.alwaysDue",
                        "getTotalTicks()J", "require = 1"));
        REQUIRED.put("gameplay.MixinBlockCustomLeavesSound",
                Arrays.asList("BlockCustomLeaves", "updateTick", "BranchTicks.leafSoundTick",
                        "getTotalTicks()J", "require = 1"));
        REQUIRED.put("gameplay.MixinItemSling",
                Arrays.asList("ItemSling", "canStack", "destroyCurrentEquippedItem",
                        "damageItem", "onPlayerStoppedUsing", "getHeldItem", "stackSize"));
        REQUIRED.put("gameplay.MixinTEFoodPrepWeight",
                Arrays.asList("TEFoodPrep", "createSandwich", "createSalad", "usedInputs",
                        "consumeFoodWeight", "sandwichWeights", "saladWeights", "combineTastes"));
        REQUIRED.put("gameplay.MixinEntityFishDespawn",
                Arrays.asList("EntityFishTFC", "canDespawn"));
        REQUIRED.put("gameplay.MixinEntityBearDimorphism",
                Arrays.asList("EntityBear", "sizeMod", "sex", "nextInt"));
        REQUIRED.put("gameplay.MixinEntityLivingLeash",
                Arrays.asList("EntityLivingHandler", "onEntityDeath", "EntityLeashKnot",
                        "clearLeashed"));
        REQUIRED.put("gameplay.MixinEntityDamageArmorDT",
                Arrays.asList("EntityDamageHandler", "onEntityHurt", "\"cactus\"",
                        "applyArmorCalculations", "@SubscribeEvent", "SubscribeEvent",
                        "Lnet/minecraft/util/DamageSource;getSourceOfDamage()",
                        "return attacker != null ? attacker : entity;"));
        REQUIRED.put("gameplay.MixinEntityLivingRoadProbe",
                Arrays.asList("EntityLivingHandler", "onEntityLivingUpdate",
                        "MathHelper.floor_double", "0.05D", "ordinal = 1"));
        REQUIRED.put("gameplay.MixinBlockTeepee",
                Arrays.asList("BlockTeepee", "public boolean isNormalCube()",
                        "public boolean isNormalCube(IBlockAccess world, int x, int y, int z)"));
        REQUIRED.put("gameplay.MixinRecipesKnifeEgg",
                Arrays.asList("Recipes", "registerFoodRecipes", "TFCItems.egg",
                        "TFCItems.eggCooked", "GameRegistry.addRecipe", "require = 1"));
        REQUIRED.put("gameplay.MixinRecipesPewterTrapdoor",
                Arrays.asList("Recipes", "registerAnvilRecipes", "pewterSheet",
                        "addTrapDoor", "ordinal = 12", "index = 0", "require = 1"));
        REQUIRED.put("gameplay.MixinContainerQuernShift",
                Arrays.asList("ContainerQuern", "transferStackInSlotTFC", "mergeItemStack",
                        "5", "index = 1", "require = 1"));
        REQUIRED.put("gameplay.MixinBarrelFireRecipeWeight",
                Arrays.asList("BarrelFireRecipe", "matches", "Food.getWeight",
                        "baseWeight", "ItemFoodTFC", "require = 1"));
        REQUIRED.put("gameplay.MixinBlockMudBricks",
                Arrays.asList("BlockMudBricks", "updateTick", "sourceDirt",
                        "TFC_Core.isWater", "@Overwrite(remap = true)"));
        REQUIRED.put("gameplay.MixinBlockSetupVerticalLogs",
                Arrays.asList("BlockSetup", "setupFire", "stackedWoodVert",
                        "stackedWoodVert2", "stackedWoodVert3",
                        "Blocks.fire.setFireInfo", "require = 1"));
        REQUIRED.put("gameplay.MixinItemCustomBucketHoneyStack",
                Arrays.asList("ItemCustomBucketHoney", "canStack", "return false;"));
        REQUIRED.put("gameplay.MixinBlockBarrelDrop",
                Arrays.asList("BlockBarrel", "onBlockPreDestroy", "TFCBlocks.vessel",
                        "TFCBlocks.firepit", "0.85D", "index = 2", "require = 2"));
        REQUIRED.put("gameplay.client.MixinItemTooltipLocalization",
                Arrays.asList("ItemStone", "ItemSoil", "ItemMud", "ItemMudBrick",
                        "addInformation", "TooltipLocalization", "List"));
        REQUIRED.put("gameplay.client.MixinItemCrucibleTooltipLocalization",
                Arrays.asList("ItemCrucible", "readFromItemNBT", "TooltipLocalization", "List"));
        REQUIRED.put("gameplay.client.MixinWAILADataLocalization",
                Arrays.asList("com.dunk.tfc.WAILA.WAILAData", "soilBody",
                        "TooltipLocalization", "List"));
        REQUIRED.put("gameplay.client.MixinItemDrinkTooltip",
                Arrays.asList("ItemDrink", "addInformation", "pottery",
                        "gui.Drink.Inst0", "gui.Help", "gui.ShowHelp"));
        REQUIRED.put("gameplay.MixinBlockBedTooHot",
                Arrays.asList("BlockBed", "onBlockActivated",
                        "tile.customBed.tooWarm", "tile.customBed.tooHot"));
        REQUIRED.put("gameplay.client.MixinGuiHealth",
                Arrays.asList("GuiHealth", "drawGuiContainerForegroundLayer",
                        "crushWoundSev", "crushWoundTreat", "pierceWound"));
        REQUIRED.put("assets.client.MixinItemTerraIcons",
                Arrays.asList("@Mixin(value = ItemTerra.class, remap = false)",
                        "@Redirect", "value = \"INVOKE\"",
                        "registerIcons",
                        "Lnet/minecraft/client/renderer/texture/IIconRegister;registerIcon"
                                + "(Ljava/lang/String;)Lnet/minecraft/util/IIcon;",
                        "AssetRedirects.iconName(name)", "require = 3"));
        REQUIRED.put("assets.client.MixinItemLeatherScrapCanvas",
                Arrays.asList("@Mixin(value = ItemLeather.class, remap = false)",
                        "@ModifyArg", "value = \"INVOKE\"",
                        "method = \"registerIcons\"",
                        "Lnet/minecraft/util/ResourceLocation;<init>"
                                + "(Ljava/lang/String;Ljava/lang/String;)V",
                        "AssetRedirects.patternPath(path)",
                        "index = 1", "require = 1"));
        REQUIRED.put("gameplay.client.MixinRenderClothingDepth",
                Arrays.asList("@Mixin(value = RenderClothing.class, remap = false)",
                        "doRender(Lnet/minecraft/entity/EntityLivingBase;"
                                + "Lnet/minecraft/item/ItemStack;F"
                                + "Lnet/minecraft/client/renderer/entity/RenderPlayer;"
                                + "[Lnet/minecraft/item/ItemStack;)V",
                        "GL11.glPushAttrib(GL11.GL_POLYGON_BIT)",
                        "GL11.glEnable(GL11.GL_POLYGON_OFFSET_FILL)",
                        "GL11.glPolygonOffset(1.0F, 1.0F)",
                        "GL11.glPopAttrib()",
                        "@At(\"HEAD\")", "@At(\"RETURN\")",
                        "remap = false", "require = 1"));
        REQUIRED.put("gameplay.client.MixinGuiInventoryTFCAvatar",
                Arrays.asList("@Mixin(value = GuiInventoryTFC.class, remap = false)",
                        "drawPlayerModel(IIIFFLnet/minecraft/entity/EntityLivingBase;)V",
                        "OpenGlHelper.lastBrightnessX",
                        "OpenGlHelper.lastBrightnessY",
                        "OpenGlHelper.setLightmapTextureCoords("
                                + "OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);",
                        "tfcpfix$lastBrightnessX",
                        "tfcpfix$lastBrightnessY",
                        "@At(\"HEAD\")", "@At(\"RETURN\")",
                        "require = 1"));
        REQUIRED.put("gameplay.client.MixinPlayerRenderHandlerLighting",
                Arrays.asList("@Mixin(value = PlayerRenderHandler.class, remap = false)",
                        "method = \"onPlayerRenderTickPost\"",
                        "target = \"Lorg/lwjgl/opengl/GL11;glEnable(I)V\"",
                        "ordinal = 0",
                        "RenderHelper.enableStandardItemLighting()",
                        "target = \"Lorg/lwjgl/opengl/GL11;glDisable(I)V\"",
                        "ordinal = 1",
                        "GL11.glEnable(GL11.GL_CULL_FACE)",
                        "require = 1"));
        REQUIRED.put("gameplay.client.MixinPlayerRenderHandlerMatrix",
                Arrays.asList("@Mixin(value = PlayerRenderHandler.class, remap = false)",
                        "method = \"onPlayerRenderTickPost\"",
                        "@ModifyArg",
                        "target = \"Lorg/lwjgl/opengl/GL11;glTranslatef(FFF)V\"",
                        "ordinal = 5",
                        "index = 1",
                        "return -0.5F / 16F;",
                        "target = \"Lnet/minecraft/entity/player/EntityPlayer;isPlayerSleeping()Z\"",
                        "ordinal = 2",
                        "RenderPlayerEvent.Post e",
                        "e.entityPlayer.getCurrentArmor(0) != null",
                        "!e.entityPlayer.isSneaking()",
                        "GL11.glTranslatef(0, -0.5F / 16F, 0);",
                        "require = 1"));
        REQUIRED.put("gameplay.client.MixinBlockSluiceWater", Arrays.asList(
                "BlockSluice", "getRenderBlockPass", "canRenderInPass",
                "woodSupportH", "getIcon", "colorMultiplier", "16777215"));
        REQUIRED.put("gameplay.client.MixinTFC_CoreRenderSluice", Arrays.asList(
                "TFC_CoreRender", "renderSluice", "SluiceWaterRenderer.render"));
        REQUIRED.put("gameplay.client.MixinRenderVectorStructureWater", Arrays.asList(
                "RenderVectorStructure", "renderBlockLiquid", "WaterMaterialCompat.begin",
                "WaterMaterialCompat.end", "TFCBlocks.saltWater", "remap = true"));
        REQUIRED.put("gameplay.client.MixinBlockMangroveRootWaterloggedPass", Arrays.asList(
                "BlockMangroveRootWaterlogged", "getRenderBlockPass", "return 1"));
    }

    /** Handler subclasses are not Mixins, so they are pinned separately. */
    private static final List<String> THREAD_SAFE_HANDLERS = Arrays.asList(
            "ThreadSafeBlockRenderHandler", "ThreadSafeRenderBranch",
            "ThreadSafeRenderLeafLitter", "ThreadSafeRenderUndergrowth",
            "ThreadSafeLogPileRenderer");

    @Test
    public void declaredMixinsExistAndMentionTheirTargets() throws Exception {
        String json = new String(Files.readAllBytes(Paths.get("src/main/resources/mixins.tfcpfix.json")),
                StandardCharsets.UTF_8);
        for (Map.Entry<String, List<String>> entry : REQUIRED.entrySet()) {
            Assert.assertTrue(entry.getKey() + " missing from mixin config", json.contains("\"" + entry.getKey() + "\""));
            Path source = Paths.get("src/main/java/com/eternal130/tfcpfix/mixin/"
                    + entry.getKey().replace('.', '/') + ".java");
            Assert.assertTrue(source + " is missing", Files.exists(source));
            String text = new String(Files.readAllBytes(source), StandardCharsets.UTF_8);
            for (String needle : entry.getValue()) {
                Assert.assertTrue(source + " does not mention " + needle, text.contains(needle));
            }
        }
    }

    @Test
    public void threadSafeFoliageHandlersAreAnnotatedAndStateless() throws Exception {
        for (String name : THREAD_SAFE_HANDLERS) {
            Path source = Paths.get("src/main/java/com/eternal130/tfcpfix/client/" + name + ".java");
            Assert.assertTrue(source + " is missing", Files.exists(source));
            String text = new String(Files.readAllBytes(source), StandardCharsets.UTF_8);
            Assert.assertTrue(name + " is not annotated thread-safe",
                    text.contains("@ThreadSafeISBRH(perThread = false)"));
            int classIndex = text.indexOf("class " + name);
            Assert.assertTrue(name + " has no class declaration", classIndex >= 0);
            int open = text.indexOf('{', classIndex);
            int close = text.lastIndexOf('}');
            Assert.assertTrue(name + " has no class body", open >= 0 && close > open);
            Assert.assertEquals(name + " must not declare instance state",
                    "", text.substring(open + 1, close).trim());
        }
    }

    @Test
    public void foliageInstallReplacesRenderIdsAndGatesRotatedTypes() throws Exception {
        Path source = Paths.get("src/main/java/com/eternal130/tfcpfix/client/FoliageRenderers.java");
        Assert.assertTrue(source + " is missing", Files.exists(source));
        String text = new String(Files.readAllBytes(source), StandardCharsets.UTF_8);
        for (String id : Arrays.asList(
                "clayGrassRenderId", "peatGrassRenderId", "grassRenderId",
                "leavesFruitRenderId", "leavesNewFruitRenderId", "leavesRenderId",
                "branchRenderId", "leafLitterRenderId", "undergrowthRenderId")) {
            Assert.assertTrue(id + " is not replaced", text.contains("TFCBlocks." + id));
        }
        Assert.assertTrue("rotated renderers are not gated by the rotation state feature",
                text.contains("RotationState.isAvailable()"));
        Assert.assertTrue("registration must pass the render id explicitly",
                text.contains("RenderingRegistry.registerBlockHandler(TFCBlocks."));
        Assert.assertFalse("one-argument registerBlockHandler would use ID 0",
                text.contains("registerBlockHandler(foliage)"));
    }

    @Test
    public void clientMemoInstallsTheLiveFoliageColorSource() throws Exception {
        Path source = Paths.get("src/main/java/com/eternal130/tfcpfix/climate/ClimateMemo.java");
        Assert.assertTrue(source + " is missing", Files.exists(source));
        String text = new String(Files.readAllBytes(source), StandardCharsets.UTF_8);
        Assert.assertTrue("ClimateMemo does not install the live foliage source",
                text.contains("ClimateMath.setFoliageColorSource"));
        Assert.assertTrue("ClimateMemo does not use the live foliage table",
                text.contains("ColorizerFoliageTFC.getFoliageColor"));
    }

    @Test
    public void detailedReplacementUsesPerThreadCachesAndGuardedTileEntities() throws Exception {
        String cache = readClient("DetailedLightCache");
        Assert.assertTrue("the light cache is not held per thread",
                cache.contains("ThreadLocal<DetailedLightCache>"));
        Assert.assertTrue("forThread does not bind the current renderer",
                cache.contains("renderer.update(renderblocks)"));
        Assert.assertFalse("the light cache must not be shared statically",
                cache.contains("private static DetailedLightCache"));
        Assert.assertTrue("the light cache does not use the unlit-face fallback",
                cache.contains("FaceLightFallback.colour"));

        String detailed = readClient("DetailedRenderer");
        Assert.assertTrue("detailed blocks do not guard the tile entity",
                detailed.contains("instanceof TEDetailed"));
        Assert.assertTrue("detailed blocks do not use the shader fallback",
                detailed.contains("ShadersCompat.isShadersEnabled()")
                        && detailed.contains("DetailedShadersFallback.render"));
        Assert.assertTrue("detailed blocks do not cull opaque faces",
                detailed.contains("isOpaqueCube()")
                        && detailed.contains("OpaqueNeighbours.opaqueNeighbours")
                        && detailed.contains("SubBlockFaces.octantFaces")
                        && detailed.contains("SubBlockFaces.voxelFaces"));
        Assert.assertTrue("detailed blocks do not honor an all-faces request",
                detailed.contains("!renderblocks.renderAllFaces"));

        String stairs = readClient("StairRenderer");
        Assert.assertTrue("stairs do not guard the tile entity",
                stairs.contains("instanceof TEPartial"));
        Assert.assertTrue("stairs do not use the shader fallback",
                stairs.contains("ShadersCompat.isShadersEnabled()")
                        && stairs.contains("StairShadersFallback.render"));
        Assert.assertTrue("stairs do not cull opaque faces",
                stairs.contains("isOpaqueCube()")
                        && stairs.contains("SubBlockFaces.stairOctantFaces")
                        && stairs.contains("SubBlockFaces.STAIR_BOUNDS"));
        Assert.assertTrue("stairs do not honor an all-faces request",
                stairs.contains("!renderblocks.renderAllFaces"));
        Assert.assertTrue("stairs no longer prime with all faces",
                stairs.contains("setRenderAllFaces(true)"));

        String slab = readClient("SlabRenderer");
        Assert.assertTrue("slabs do not guard the tile entity",
                slab.contains("instanceof TEPartial"));
        Assert.assertTrue("the slab rock texture does not come from the renderer's world",
                slab.contains("TFC_CoreRender.getRockTexture")
                        && slab.contains("blockAccess instanceof World"));
        Assert.assertFalse("the slab renderer reads the client world singleton",
                slab.contains("Minecraft.getMinecraft().theWorld"));

        String handler = readClient("DetailedRenderHandler");
        Assert.assertTrue("the handler is not annotated thread-safe",
                handler.contains("@ThreadSafeISBRH(perThread = false)"));
        for (String id : Arrays.asList("detailedRenderId", "stairRenderId")) {
            Assert.assertTrue("the handler does not dispatch " + id,
                    handler.contains("TFCBlocks." + id));
        }
        Assert.assertTrue("the handler does not fall back to its parent",
                handler.contains("super.renderWorldBlock"));

        Path registration = Paths.get("src/main/java/com/eternal130/tfcpfix/mixin/performance/client/"
                + "MixinClientProxyDetailedRenderers.java");
        String mixin = new String(Files.readAllBytes(registration), StandardCharsets.UTF_8);
        Assert.assertFalse("slabs must stay on the original handler while block access is not a World",
                mixin.contains("TFCBlocks.slabRenderId"));
    }

    @Test
    public void logPileHelpersAndRendererKeepThePinnedBehavior() throws Exception {
        String faces = readCore("LogPileFaces");
        Assert.assertFalse("LogPileFaces must not depend on Minecraft",
                faces.contains("import net.minecraft"));
        Assert.assertTrue("the face mask is not per thread",
                faces.contains("ThreadLocal<int[]>"));
        Assert.assertTrue("the quarter voxel bit is not x + 4z + 16y",
                faces.contains("x + 4 * z + 16 * y"));
        for (String name : Arrays.asList("THICK_LOG", "THICK_ROW_LOG", "ROW_LOG",
                "public static int[] box(", "public static long fill(",
                "public static int faceMask(", "setFaceMask(", "clearFaceMask(")) {
            Assert.assertTrue("LogPileFaces does not declare " + name, faces.contains(name));
        }

        String blocks = readClient("RenderBlocksLogPile");
        Assert.assertTrue("the pile renderer does not extend the rotated renderer",
                blocks.contains("extends RenderBlocksWithRotation"));
        Assert.assertTrue("the icon metadata is not held on the renderer instance",
                blocks.contains("private int iconMeta"));
        Assert.assertTrue("the icons do not come from the log's own metadata",
                blocks.contains("block.getIcon(side, iconMeta)"));
        Assert.assertTrue("the fallback icon lookup is not the inherited one",
                blocks.contains("super.getBlockIcon(block, world, x, y, z, side)"));
        Assert.assertFalse("the icon metadata must not be static",
                blocks.contains(" static "));

        String renderer = readClient("LogPileRenderer");
        Assert.assertFalse("the renderer must not write block metadata",
                renderer.contains("setBlockMetadataWithNotify"));
        Assert.assertFalse("the renderer must not place blocks",
                renderer.contains("setBlock("));
        Assert.assertFalse("the renderer must not read the client world singleton",
                renderer.contains("Minecraft.getMinecraft"));
        Assert.assertFalse("the renderer must not hide a world reference",
                renderer.contains("theWorld"));
        Assert.assertTrue("the renderer must honor an all-faces request",
                renderer.contains("renderer.renderAllFaces"));
        Assert.assertTrue("the draw pass must pass the all-faces decision to the face mask",
                renderer.contains("LogPileFaces.faceMask(occupied, box, opaqueSides, allFaces)"));
        Assert.assertTrue("the pile metadata must be read from the given world",
                renderer.contains("int oldMeta = world.getBlockMetadata(x, y, z);"));
        Assert.assertTrue("the opaque neighbours must come from the given world",
                renderer.contains("world.getBlock(x + direction.offsetX"));
        Assert.assertTrue("the tile entity storage must be read once",
                renderer.contains("storage = ((TELogPile) te).storage"));
        Assert.assertTrue("the boxes are not collected before drawing",
                renderer.contains("draw(false, 0, null,"));
        Assert.assertTrue("the draw pass does not use a fresh rotated renderer",
                renderer.contains("draw(true, occupied, new RenderBlocksLogPile(renderer),"));
        Assert.assertEquals("each log family must register its boxes once",
                3, count(renderer, "occupied = LogPileFaces.fill(occupied, "));
        Assert.assertEquals("the logs must be drawn in one place only",
                1, count(renderer, "renderer.renderStandardBlock(block, x, y, z);"));
        Assert.assertTrue("the draw does not set the face mask",
                renderer.contains("LogPileFaces.setFaceMask(faces);"));
        Assert.assertTrue("the draw does not clear the face mask",
                renderer.contains("LogPileFaces.clearFaceMask();"));
        Assert.assertTrue("the draw does not set the icon metadata per log",
                renderer.contains("renderer.setIconMeta(iconMeta);"));
        Assert.assertTrue("the draw does not clear the icon metadata",
                renderer.contains("renderer.setIconMeta(-1);"));
    }

    @Test
    public void logPileRegistrationGatesTheThreadSafeRendererWithoutARequirement() throws Exception {
        Path source = Paths.get("src/main/java/com/eternal130/tfcpfix/mixin/performance/client/"
                + "MixinClientProxyLogPile.java");
        Assert.assertTrue(source + " is missing", Files.exists(source));
        String text = new String(Files.readAllBytes(source), StandardCharsets.UTF_8);
        Assert.assertTrue("the registration is not a client-proxy TAIL injection",
                text.contains("@Mixin(value = ClientProxy.class, remap = false)")
                        && text.contains("@Inject(method = \"registerRenderInformation")
                        && text.contains("at = @At(\"TAIL\")"));
        Assert.assertTrue("the thread-safe renderer is not gated by the rotation state",
                text.contains("RotationState.isAvailable()"));
        Assert.assertTrue("the thread-safe renderer is not registered when available",
                text.contains("new ThreadSafeLogPileRenderer()"));
        Assert.assertTrue("the base renderer is not registered otherwise",
                text.contains("new LogPileRenderer()"));
        Assert.assertTrue("the log-pile render id is not used",
                text.contains("RenderingRegistry.registerBlockHandler(TFCBlocks.logPileRenderId,"));
        Assert.assertFalse("the log-pile feature must not require another feature",
                text.contains("requires"));
    }

    @Test
    public void tesrLightingWritesTheLightMapBeforeTheFaceState() throws Exception {
        String shade = readCore("TesrShade");
        Assert.assertFalse("TesrShade must not depend on Minecraft",
                shade.contains("import net.minecraft"));
        Assert.assertTrue("TesrShade is missing the RenderBlocks shades",
                shade.contains("SHADE_TOP = 1.0F")
                        && shade.contains("SHADE_Z = 0.8F")
                        && shade.contains("SHADE_X = 0.6F")
                        && shade.contains("SHADE_BOTTOM = 0.5F"));

        String lighting = readClient("TesrLighting");
        int brightness = lighting.indexOf("setBrightness(brightness)");
        int colour = lighting.indexOf("setColorOpaque_F(shade, shade, shade)");
        int normal = lighting.indexOf("setNormal(normalX, normalY, normalZ)");
        Assert.assertTrue("TesrLighting does not set the brightness", brightness >= 0);
        Assert.assertTrue("TesrLighting sets brightness before colour", colour > brightness);
        Assert.assertTrue("TesrLighting sets colour before the normal", normal > colour);
        Assert.assertTrue("TesrLighting does not use the pure handle normal",
                lighting.contains("TesrShade.handleNormal(")
                        && lighting.contains("TesrShade.shadeForXZ("));

        String quern = readMixin("performance/client/MixinTESRQuern");
        String bellows = readMixin("performance/client/MixinTESRBellows");
        for (String source : Arrays.asList(quern, bellows)) {
            Assert.assertTrue("the TESR entry point is not overwritten with remapping",
                    source.contains("@Overwrite(remap = true)"));
            Assert.assertTrue("the copied renderer helpers are not unique",
                    source.contains("@Unique"));
            Assert.assertTrue("the TESR does not save the GL enable state",
                    source.contains("GL11.glPushAttrib(GL11.GL_ENABLE_BIT)"));
            Assert.assertTrue("the TESR does not restore the GL enable state",
                    source.contains("GL11.glPopAttrib()"));
        }
        Assert.assertTrue("the quern input item is not drawn after the GL state is restored",
                quern.indexOf("GL11.glPopAttrib()") < quern.indexOf("tfcpfix$renderItem("));
    }

    @Test
    public void glStateFeaturesOwnOnlyTheirMixinsAndRestoreStateSafely() throws Exception {
        assertFeatureMixins("performance.itemRendererMatrix",
                "performance.client.MixinCompositeBowItemRenderer",
                "performance.client.MixinKnifeItemRenderer",
                "performance.client.MixinPaddleItemRenderer",
                "performance.client.MixinPoleItemRenderer",
                "performance.client.MixinSextantItemRenderer",
                "performance.client.MixinSlingItemRenderer");
        assertFeatureMixins("performance.renderStateCull",
                "performance.client.MixinPlankHighlightCull",
                "performance.client.MixinRenderRoofCull");
        assertFeatureMixins("performance.clothingRescale",
                "performance.client.MixinRenderClothingRescale");
        assertFeatureMixins("performance.coracleLighting",
                "performance.client.MixinTESRCoracleLighting");

        for (String name : Arrays.asList("CompositeBow", "Knife", "Paddle", "Pole", "Sextant", "Sling")) {
            String item = readMixin("performance/client/Mixin" + name + "ItemRenderer");
            Assert.assertTrue(name + " is not a first-call matrix redirect",
                    item.contains("target = \"Lorg/lwjgl/opengl/GL11;glPopMatrix()V\"")
                            && item.contains("ordinal = 0")
                            && item.contains("renderItem(Lnet/minecraftforge/client/IItemRenderer$ItemRenderType;"));
            Assert.assertFalse(name + " must remove the pop without a client-thread guard",
                    item.contains("RenderThreads"));
        }

        String plank = readMixin("performance/client/MixinPlankHighlightCull");
        Assert.assertTrue("the plank restore is not a single RETURN injection",
                plank.contains("at = @At(\"RETURN\")")
                        && plank.contains("require = 1")
                        && plank.contains("expect = 1"));
        Assert.assertTrue("the plank restore does not guard the GL write",
                plank.contains("RenderThreads.isClientThread()")
                        && plank.contains("GL11.glEnable(GL11.GL_CULL_FACE)"));
        Assert.assertFalse("the void plank target must use CallbackInfo",
                plank.contains("CallbackInfoReturnable"));

        String roof = readMixin("performance/client/MixinRenderRoofCull");
        Assert.assertTrue("the roof restore does not use the boolean callback",
                roof.contains("CallbackInfoReturnable<Boolean>")
                        && roof.contains("renderWorldBlockWithRotation"));
        Assert.assertTrue("the roof restore does not guard the GL write",
                roof.contains("RenderThreads.isClientThread()")
                        && roof.contains("GL11.glEnable(GL11.GL_CULL_FACE)"));

        String clothing = readMixin("performance/client/MixinRenderClothingRescale");
        Assert.assertTrue("the clothing restore is not placed after switchRender",
                clothing.contains("target = \"Lcom/dunk/tfc/Render/RenderClothing;switchRender(")
                        && clothing.contains("shift = At.Shift.AFTER"));
        Assert.assertTrue("the clothing restore does not clear the GL12 normal rescale",
                clothing.contains("GL11.glDisable(GL12.GL_RESCALE_NORMAL)"));
        Assert.assertTrue("the clothing restore does not guard the GL write",
                clothing.contains("RenderThreads.isClientThread()"));

        String coracle = readMixin("performance/client/MixinTESRCoracleLighting");
        Assert.assertTrue("the coracle restore is not before the first pop",
                coracle.contains("target = \"Lorg/lwjgl/opengl/GL11;glPopMatrix()V\"")
                        && coracle.contains("ordinal = 0")
                        && coracle.contains("shift = At.Shift.BEFORE"));
        Assert.assertTrue("the coracle restore does not re-enable lighting",
                coracle.contains("GL11.glEnable(GL11.GL_LIGHTING)"));
        Assert.assertTrue("the coracle restore does not guard the GL write",
                coracle.contains("RenderThreads.isClientThread()"));
    }

    @Test
    public void roadPerformanceFeaturesOwnOnlyTheirMixins() {
        assertFeatureMixins("performance.roadRenderCulling",
                "performance.client.MixinBlockRoadCull",
                "performance.client.MixinRenderRoadCull");
        assertFeatureMixins("performance.roadTileEntity",
                "performance.MixinTERoadTick");
        assertFeatureMixins("performance.roadSync",
                "performance.MixinTERoadSync",
                "performance.MixinBlockRoadPlacement",
                "performance.MixinBlockRoadSync",
                "performance.MixinItemCustomShovelRoadSync",
                "performance.MixinItemTrowelRoadSync");
    }

    @Test
    public void roadCullingStaysScopedToTheLayerDraw() throws Exception {
        String block = readMixin("performance/client/MixinBlockRoadCull");
        Assert.assertTrue("the road block does not read the layer mask",
                block.contains("RoadFaceCulling.isCulled(side)"));
        Assert.assertFalse("the road block must not render every face unconditionally",
                block.contains("return true;"));

        String render = readMixin("performance/client/MixinRenderRoadCull");
        Assert.assertTrue("the road renderer does not set the layer mask",
                render.contains("RoadFaceCulling.swap(mask)"));
        Assert.assertTrue("the road renderer does not restore the previous mask",
                render.contains("RoadFaceCulling.swap(old)"));
        Assert.assertTrue("the road renderer does not skip fully hidden layers",
                render.contains("mask == 63"));
        Assert.assertTrue("the road renderer does not honor an all-faces request",
                render.contains("renderer.renderAllFaces"));
        Assert.assertTrue("the road renderer does not cull against road tops",
                render.contains("RoadGeometry.top(") && render.contains("neighborTop("));
    }

    @Test
    public void branchFaceCullingHonorsAllFaces() throws Exception {
        String branch = readMixin("performance/client/MixinRenderBranchFaces");
        Assert.assertTrue("the branch renderer does not honor an all-faces request",
                branch.contains("!renderblocks.renderAllFaces"));
        Assert.assertTrue("the branch face skip flags are not guarded by renderAllFaces",
                count(branch, "renderblocks.renderAllFaces") >= 2);
    }

    @Test
    public void renderAllFacesCompatPreservesWrapperState() throws Exception {
        assertFeatureMixins("performance.renderAllFacesCompat",
                "performance.client.MixinRenderBlocksWithRotationAllFaces",
                "performance.client.MixinRenderBlocksFixUVAllFaces");
        Feature feature = ToggleRegistry.byKey("performance.renderAllFacesCompat");
        Assert.assertNotNull("performance.renderAllFacesCompat is not registered", feature);
        Assert.assertTrue("the feature description does not mention GuideNH previews",
                feature.description().contains("all-faces"));
        Assert.assertTrue("the feature description does not mention TFC wrappers",
                feature.description().contains("wrapper"));

        String rotation = readMixin("performance/client/MixinRenderBlocksWithRotationAllFaces");
        Assert.assertTrue("the rotation wrapper does not copy the caller's all-faces flag",
                rotation.contains("((RenderBlocks) (Object) this).renderAllFaces = old.renderAllFaces;"));
        Assert.assertTrue("the rotation wrapper does not inject after construction",
                rotation.contains("method = \"<init>(Lnet/minecraft/client/renderer/RenderBlocks;)V\"")
                        && rotation.contains("at = @At(\"RETURN\")"));

        String fixUv = readMixin("performance/client/MixinRenderBlocksFixUVAllFaces");
        Assert.assertTrue("the FixUV wrapper does not copy the caller's all-faces flag",
                fixUv.contains("((RenderBlocks) (Object) this).renderAllFaces = old.renderAllFaces;"));
        Assert.assertTrue("the FixUV wrapper does not inject after construction and update",
                fixUv.contains("method = \"<init>(Lnet/minecraft/client/renderer/RenderBlocks;)V\"")
                        && fixUv.contains("method = \"update(Lnet/minecraft/client/renderer/RenderBlocks;)V\""));

        String json = new String(Files.readAllBytes(Paths.get("src/main/resources/mixins.tfcpfix.json")),
                StandardCharsets.UTF_8);
        int commonStart = json.indexOf("\"mixins\"");
        int commonEnd = json.indexOf(']', commonStart);
        int clientStart = json.indexOf("\"client\"");
        int clientEnd = json.indexOf(']', clientStart);
        for (String name : Arrays.asList("performance.client.MixinRenderBlocksWithRotationAllFaces",
                "performance.client.MixinRenderBlocksFixUVAllFaces")) {
            Assert.assertTrue(name + " is missing from the client list",
                    clientEnd > clientStart && json.substring(clientStart, clientEnd).contains(name));
            Assert.assertFalse(name + " must not load on the server",
                    commonEnd > commonStart && json.substring(commonStart, commonEnd).contains(name));
        }
    }

    @Test
    public void roadSyncPacketAndHandlerAreWired() throws Exception {
        String main = new String(Files.readAllBytes(
                Paths.get("src/main/java/com/eternal130/tfcpfix/TFCPFix.java")),
                StandardCharsets.UTF_8);
        Assert.assertTrue("the batch packet is not registered",
                main.contains("registerPacket(RoadChunkPacket.class)"));
        Assert.assertTrue("the chunk watch handler is not registered",
                main.contains("new RoadSyncHandler()"));
        Assert.assertTrue("the handler registration is not gated by the feature",
                main.contains("isFeatureEnabled(\"performance.roadSync\")"));

        String packet = new String(Files.readAllBytes(
                Paths.get("src/main/java/com/eternal130/tfcpfix/network/RoadChunkPacket.java")),
                StandardCharsets.UTF_8);
        Assert.assertTrue("road positions are not packed into two bytes",
                packet.contains("buffer.writeShort((localX << 12) | (localZ << 8) | (road.yCoord & 255))"));
        Assert.assertTrue("road materials are not written as signed bytes",
                packet.contains("buffer.writeByte(road.getDirtId())")
                        && packet.contains("buffer.writeByte(road.getGravelId())")
                        && packet.contains("buffer.writeByte(road.getStoneId())"));
        Assert.assertTrue("road height and mortar are not written exactly",
                packet.contains("buffer.writeFloat(road.getHeight())")
                        && packet.contains("buffer.writeBoolean(road.getMortar())"));
        Assert.assertTrue("an oversized chunk is not truncated safely",
                packet.contains("Math.min(roads.size(), MAX_ROADS)"));
        Assert.assertTrue("an oversized packet is not rejected",
                packet.contains("length > MAX_ENTRY_BYTES"));
        Assert.assertTrue("the client does not mark the chunk for a render update",
                packet.contains("markBlockRangeForRenderUpdate("));

        String handler = new String(Files.readAllBytes(
                Paths.get("src/main/java/com/eternal130/tfcpfix/network/RoadSyncHandler.java")),
                StandardCharsets.UTF_8);
        Assert.assertTrue("the handler does not listen for chunk watch events",
                handler.contains("ChunkWatchEvent.Watch"));
        Assert.assertTrue("the handler does not collect the chunk's roads",
                handler.contains("chunkTileEntityMap"));
        Assert.assertTrue("the handler does not send one packet to the watching player",
                handler.contains("PACKET_PIPELINE.sendTo(") && handler.contains("event.player"));
    }

    @Test
    public void roadCullingMixinsAreClientOnly() throws Exception {
        String json = new String(Files.readAllBytes(
                Paths.get("src/main/resources/mixins.tfcpfix.json")), StandardCharsets.UTF_8);
        Assert.assertTrue("the road block cull is not in the client list",
                json.contains("\"performance.client.MixinBlockRoadCull\""));
        Assert.assertTrue("the road renderer cull is not in the client list",
                json.contains("\"performance.client.MixinRenderRoadCull\""));
        Assert.assertFalse("the road renderer cull must not load on a dedicated server",
                json.contains("\"performance.MixinRenderRoadCull\""));
    }

    @Test
    public void clothingRecipeDataFixesArePinned() throws Exception {
        String text = readMixin("gameplay/MixinRecipesClothingRecipes");
        // Boots: the boots-array BEARFUR and WOLFFUR reads are swapped back.
        Assert.assertEquals(1, count(text, "ClothingEnum;BEARFUR:"));
        Assert.assertEquals(1, count(text, "return ClothingEnum.WOLFFUR;"));
        Assert.assertEquals(1, count(text, "ClothingEnum;WOLFFUR:"));
        Assert.assertEquals(1, count(text, "return ClothingEnum.BEARFUR;"));
        // Sleeveless: both shortShirtSleeves index receivers become shirtBody.
        Assert.assertEquals(2, count(text, "TFCItems;shortShirtSleeves:"));
        Assert.assertEquals(2, count(text, "return TFCItems.shirtBody;"));
        Assert.assertEquals(1, count(text, "ordinal = 4"));
        Assert.assertEquals(1, count(text, "ordinal = 5"));
        // Cotton: the repair-patch input becomes cottonCloth.
        Assert.assertEquals(1, count(text, "TFCItems;cottonShorts:"));
        Assert.assertEquals(1, count(text, "return TFCItems.cottonCloth;"));
        // Complete ordinal inventory: boots x2 and cotton x1 use ordinal 1.
        Assert.assertEquals(3, count(text, "ordinal = 1"));
        // Every fix declares its own require and stays in the no-arg registration.
        Assert.assertEquals(5, count(text, "require = 1"));
        Assert.assertEquals(5, count(text, "registerClothingRecipes()V"));
    }

    @Test
    public void sewingRepairsOwnsAllThreeMixins() {
        assertFeatureMixins("gameplay.sewingRepairs",
                "gameplay.MixinRecipesSewingRepairs",
                "gameplay.MixinClothingManagerRepairs",
                "gameplay.MixinRecipesClothingRecipes");
    }

    @Test
    public void sewingGuiOwnsBothMixins() {
        assertFeatureMixins("gameplay.sewingGui",
                "gameplay.MixinContainerSewing",
                "gameplay.client.MixinGuiSewing");
    }

    @Test
    public void leatherScrapsOwnsBothMixins() {
        assertFeatureMixins("gameplay.leatherScraps",
                "gameplay.MixinRecipesLeatherScraps",
                "gameplay.MixinCraftingHandlerScraps");
    }

    @Test
    public void sewingCanvasUsesTheImageAlphaWithoutCopyingAssets() throws Exception {
        assertFeatureMixins("gameplay.sewingCanvas",
                "gameplay.client.MixinTFC_TexturesCanvas");
        Feature feature = ToggleRegistry.byKey("gameplay.sewingCanvas");
        Assert.assertEquals("Indexed-color clothing canvases load with correct transparency "
                + "so leather, fur and hide patchwork is usable.", feature.description());

        String mixin = readMixin("gameplay/client/MixinTFC_TexturesCanvas");
        Assert.assertTrue("the mixin does not target the successful return",
                mixin.contains("@At(value = \"RETURN\", ordinal = 1)"));
        Assert.assertTrue("the mixin does not replace the returned grid",
                mixin.contains("cir.setReturnValue(CanvasAlpha.fixedAlpha("));
        Assert.assertTrue("the mixin does not guard null grids",
                mixin.contains("alpha != null"));
        Assert.assertFalse("the mixin must not copy a canvas asset", mixin.contains(".png"));
        Assert.assertFalse("the mixin must not reference TFC+ assets",
                mixin.contains("assets/") || mixin.contains("terrafirmacraftplus"));
        Assert.assertFalse("the mixin must not ship clothing texture copies",
                Files.exists(Paths.get(
                        "src/main/resources/assets/tfcpfix/textures/items/armor/clothing")));

        String helper = readClient("CanvasAlpha");
        Assert.assertFalse("CanvasAlpha must stay free of Minecraft types",
                helper.contains("import net.minecraft"));
        Assert.assertFalse("CanvasAlpha must stay free of TFC types",
                helper.contains("import com.dunk.tfc"));
        Assert.assertTrue("CanvasAlpha must read the real alpha channel",
                helper.contains(">>> 24"));
    }

    @Test
    public void canvasMixinIsClientOnly() throws Exception {
        String json = new String(Files.readAllBytes(Paths.get("src/main/resources/mixins.tfcpfix.json")),
                StandardCharsets.UTF_8);
        int commonStart = json.indexOf("\"mixins\"");
        int commonEnd = json.indexOf(']', commonStart);
        Assert.assertTrue("the canvas Mixin must not load on the server",
                commonEnd > commonStart
                        && !json.substring(commonStart, commonEnd)
                                .contains("gameplay.client.MixinTFC_TexturesCanvas"));
        int clientStart = json.indexOf("\"client\"");
        int clientEnd = json.indexOf(']', clientStart);
        Assert.assertTrue("the canvas Mixin is missing from the client list",
                clientEnd > clientStart
                        && json.substring(clientStart, clientEnd)
                                .contains("gameplay.client.MixinTFC_TexturesCanvas"));
    }

    @Test
    public void sewingGuiMixinIsClientOnly() throws Exception {
        String json = new String(Files.readAllBytes(Paths.get("src/main/resources/mixins.tfcpfix.json")),
                StandardCharsets.UTF_8);
        int commonStart = json.indexOf("\"mixins\"");
        int commonEnd = json.indexOf(']', commonStart);
        Assert.assertTrue("the sewing GUI Mixin must not load on the server",
                commonEnd > commonStart
                        && !json.substring(commonStart, commonEnd)
                                .contains("gameplay.client.MixinGuiSewing"));
        int clientStart = json.indexOf("\"client\"");
        int clientEnd = json.indexOf(']', clientStart);
        Assert.assertTrue("the sewing GUI Mixin is missing from the client list",
                clientEnd > clientStart
                        && json.substring(clientStart, clientEnd)
                                .contains("gameplay.client.MixinGuiSewing"));
    }

    @Test
    public void leatherScrapReturnsArePinned() throws Exception {
        String recipes = readMixin("gameplay/MixinRecipesLeatherScraps");
        // The four pieces missing from the scrap table are added once it is built.
        Assert.assertEquals(4, count(recipes, "Recipes.registerClothingScrap("));
        Assert.assertTrue(recipes.contains("Recipes.registerClothingScrap(TFCItems.shortShirtSleeves, 2);"));
        Assert.assertTrue(recipes.contains("Recipes.registerClothingScrap(TFCItems.bagPiece, 4);"));
        Assert.assertTrue(recipes.contains("Recipes.registerClothingScrap(TFCItems.quiverPiece, 5);"));
        Assert.assertTrue(recipes.contains("Recipes.registerClothingScrap(TFCItems.saddlePiece, 6);"));
        Assert.assertEquals(1, count(recipes, "@At(\"TAIL\")"));
        Assert.assertEquals(1, count(recipes, "registerKnapPatternNames()V"));
        // The dead vertical bag patterns are skipped by output and shape only.
        Assert.assertTrue(recipes.contains("TFCItems.bagPiece"));
        Assert.assertEquals(3, count(recipes, "\"## ##\""));
        Assert.assertTrue(recipes.contains("getItemDamage()"));
        Assert.assertEquals(1, count(recipes, "require = 2"));
        Assert.assertEquals(1, count(recipes, "registerToolRecipes()V"));
        Assert.assertTrue(recipes.contains("require = 1"));
    }

    @Test
    public void scrapHandlerSkipsNegativeDamage() throws Exception {
        String handler = readMixin("gameplay/MixinCraftingHandlerScraps");
        Assert.assertTrue(handler.contains(
                "onCrafting(Lcpw/mods/fml/common/gameevent/PlayerEvent$ItemCraftedEvent;)V"));
        // The pre-construction scrap damage is captured from the interface call.
        Assert.assertEquals(1, count(handler, "getScrapDamageValue(Lnet/minecraft/item/ItemStack;)I"));
        Assert.assertTrue(handler.contains("@Unique"));
        Assert.assertTrue(handler.contains("tfcpfix$scrapDamage = damage"));
        // The give is gated on the stashed value, never on the clamped stack.
        Assert.assertTrue(handler.contains("if (tfcpfix$scrapDamage >= 0)"));
        Assert.assertFalse("the guard must not read the constructed stack's clamped damage",
                handler.contains("getItemDamage()"));
        Assert.assertEquals(1, count(handler, "TFC_Core.giveItemToPlayer("));
        Assert.assertEquals(1, count(handler, "ordinal = 0"));
        // One redirect captures, one redirect gates.
        Assert.assertEquals(2, count(handler, "@Redirect"));
        Assert.assertEquals(2, count(handler, "require = 1"));
    }

    @Test
    public void sewingGuiGuardsArePinned() throws Exception {
        String container = readMixin("gameplay/MixinContainerSewing");
        // getRecipe, checkForRecipe and the vanilla slotClick override.
        Assert.assertEquals(3, count(container, "@Overwrite"));
        Assert.assertEquals(1, count(container, "@Overwrite(remap = true)"));
        Assert.assertTrue(container.contains(
                "super.slotClick(p_75144_1_, p_75144_2_, p_75144_3_, p_75144_4_)"));
        // The -1 recipe index never reaches getRecipeByIndex.
        Assert.assertTrue(container.contains("if (index < 0)"));
        Assert.assertTrue(container.contains("recipeIndex < 0 ? null"));
        // A queued click after the needle broke or the cursor cleared is a no-op.
        Assert.assertEquals(2, count(container, "needle == null"));
        // A spent iron needle becomes unstrung instead of dying on the next stitch.
        Assert.assertTrue(container.contains("new ItemStack(TFCItems.ironNeedle, 1, 0)"));
        Assert.assertTrue(container.contains("clientGUI.reset()"));
        // The -5025 break path clears the cursor before the yarn check, so a
        // broken needle cannot eat a yarn.
        Assert.assertEquals(1, count(container, "TFC_Time.getTotalTicks() % 8 == 0"));
        int cursorCleared = container.indexOf("p_75144_4_.inventory.setItemStack(null);");
        int yarnCheck = container.indexOf("int yarnSlot = checkForString();");
        Assert.assertTrue("the -5025 break must clear the cursor before the yarn check",
                cursorCleared >= 0 && yarnCheck > cursorCleared);

        String gui = readMixin("gameplay/client/MixinGuiSewing");
        // updateScreen (vanilla override) and reset.
        Assert.assertEquals(2, count(gui, "@Overwrite"));
        Assert.assertEquals(1, count(gui, "@Overwrite(remap = true)"));
        // The live-validation state machine and the reset clearing all three flags.
        Assert.assertTrue(gui.contains("hasStitches != slotsLocked"));
        Assert.assertTrue(gui.contains("results != null"));
        Assert.assertEquals(2, count(gui, "stitchesChanged = false"));
        Assert.assertTrue(gui.contains("completeReady = false"));
        Assert.assertTrue(gui.contains("slotsLocked = false"));
        // The shared static canvas handle becomes per-GUI state.
        Assert.assertEquals(1, count(gui, "Opcodes.GETSTATIC"));
        Assert.assertEquals(1, count(gui, "Opcodes.PUTSTATIC"));
        Assert.assertTrue(gui.contains("tfcpfix$currentTexture"));
        // Both field redirects must keep requiring two sites and target one method each.
        Assert.assertEquals(2, count(gui, "require = 2"));
        Assert.assertEquals(1, count(gui, "method = \"drawGuiContainerBackgroundLayer(FII)V\""));
        Assert.assertEquals(1, count(gui, "method = \"setSewingRecipe(I)V\""));
    }

    @Test
    public void metalUnitsOwnsTheMoldContainerAndCrucibleMixins() {
        assertFeatureMixins("gameplay.metalUnits",
                "gameplay.MixinItemPotteryMoldBase",
                "gameplay.MixinItemPotteryBase",
                "gameplay.MixinItemPotterySheetMold",
                "gameplay.MixinItemPotteryBlowpipe",
                "gameplay.MixinItemPotterySmallVessel",
                "gameplay.MixinContainerMold",
                "gameplay.MixinContainerLiquidVessel",
                "gameplay.MixinSlotLiquidVessel",
                "gameplay.MixinTECrucible",
                "gameplay.MixinItemMeltedMetal");
        Feature feature = ToggleRegistry.byKey("gameplay.metalUnits");
        Assert.assertEquals("Metal units, molds and smashing use the correct counts, "
                + "including hot-full molds.", feature.description());
    }

    @Test
    public void crucibleHeatOwnsItsMixinAndDoesNotRequireMetalUnits() throws Exception {
        assertFeatureMixins("gameplay.crucibleHeat",
                "gameplay.MixinTECrucibleHeat");
        Feature feature = ToggleRegistry.byKey("gameplay.crucibleHeat");
        Assert.assertEquals("A crucible without a forge cools to ambient temperature, "
                + "and cold metal blocks and scraps no longer melt before their melting point.",
                feature.description());
        Assert.assertTrue("the crucible heat fix must not require metal units",
                feature.requires().isEmpty());

        String text = readMixin("gameplay/MixinTECrucibleHeat");
        Assert.assertTrue("the heat fix must apply after the metal-unit overwrite",
                text.contains("priority = 1100"));
        String descriptor = "Lcom/dunk/tfc/api/TFC_ItemHeat;isCookable"
                + "(Lnet/minecraft/item/ItemStack;)F";
        int call = text.indexOf(descriptor);
        Assert.assertTrue("the redirect must target the typed isCookable call", call >= 0);
        int atRemap = text.indexOf("remap = false)", call);
        Assert.assertTrue("the TFC isCookable call must not be remapped",
                atRemap > call);
    }

    @Test
    public void containerMoldMovesUnitsWithoutPhantomMetal() throws Exception {
        String text = readMixin("gameplay/MixinContainerMold");
        Assert.assertEquals(1, count(text, "@Overwrite"));
        Assert.assertEquals("the vanilla container override must remap", 1,
                count(text, "@Overwrite(remap = true)"));
        Assert.assertTrue(text.contains("public void detectAndSendChanges()"));
        Assert.assertTrue("the fill must start at the canonical empty row",
                text.contains("((ItemPotteryMoldBase) is.getItem()).setToMinimumUnits(is);"));
        Assert.assertTrue("the transfer must read the source as units",
                text.contains("int sourceUnits = sourceMold.getUnits(sourceStack);"));
        Assert.assertTrue("the transfer must read the target as units",
                text.contains("int inputUnits = inputMold.getUnits(inputStack);"));
        Assert.assertTrue("the transfer must guard both sides",
                text.contains("if (sourceUnits > 0 && inputUnits < inputMold.getMaxUnits())"));
        Assert.assertTrue("one unit must leave the source",
                text.contains("sourceMold.addUnits(sourceStack, sourceUnits - 1);"));
        Assert.assertTrue("one unit must enter the target",
                text.contains("inputMold.addUnits(inputStack, inputUnits + 1);"));
        Assert.assertTrue("an empty source must become a ceramic mold",
                text.contains("if (sourceUnits - 1 <= 0)"));
        Assert.assertTrue("recipe leftovers must use unit arithmetic",
                text.contains("int leftover = sourceUnits - unitsAdded;"));
        Assert.assertTrue("the mold copy must describe the unit API",
                text.contains("Expose the mold through the unit API"));
        Assert.assertFalse("the copied recipe comment must not describe damage-1 arithmetic",
                text.contains("Match recipes against one unit"));
        Assert.assertFalse("damage must not be used as a unit count", text.contains("101 -"));
    }

    @Test
    public void liquidVesselPourConsumesOnlyTheAddedUnits() throws Exception {
        String text = readMixin("gameplay/MixinContainerLiquidVessel");
        Assert.assertEquals(1, count(text, "@Overwrite"));
        Assert.assertEquals("the vanilla container override must remap", 1,
                count(text, "@Overwrite(remap = true)"));
        Assert.assertTrue(text.contains("public void detectAndSendChanges()"));
        Assert.assertEquals("each pour branch must use both validity checks", 4,
                count(text, "isValidMold(input)"));
        Assert.assertTrue("the base mold gate must use the strict validity path",
                text.contains("((ItemPotteryMoldBase) (input.getItem())).isValidMold(input)"));
        Assert.assertTrue("the metal gate must use the strict validity path",
                text.contains("m.isValidMold(input)"));
        Assert.assertTrue("the first pour must add at most the stored metal",
                text.contains("int added = Math.min(2, metalAmount);"));
        Assert.assertTrue("the first pour must add the same amount it consumes",
                text.contains("addUnits(is, added)"));
        Assert.assertTrue("the remaining metal must subtract the added units",
                text.contains("int remaining = metalAmount - added;"));
        Assert.assertTrue(text.contains("nbt.setInteger(\"MetalAmount\", remaining);"));
        Assert.assertTrue(text.contains("if (remaining <= 0)"));
        Assert.assertFalse("damage must not be used as a unit count", text.contains("101 -"));
        Assert.assertFalse("the first pour must not seed an extra unit",
                text.contains("metalAmount - 2"));
    }

    @Test
    public void liquidVesselSlotAcceptsPartlyFilledMoldsByUnits() throws Exception {
        String text = readMixin("gameplay/MixinSlotLiquidVessel");
        Assert.assertEquals(1, count(text, "@Overwrite"));
        Assert.assertEquals("the vanilla slot override must remap", 1,
                count(text, "@Overwrite(remap = true)"));
        Assert.assertTrue(text.contains("public boolean isItemValid(ItemStack itemstack)"));
        Assert.assertTrue("the slot must read the stored unit count",
                text.contains("getUnits(itemstack)"));
        Assert.assertTrue("the slot must read the mold capacity",
                text.contains("getMaxUnits()"));
        Assert.assertFalse("a 99-unit item must not be rejected by raw damage",
                text.contains("getItemDamage() > 1"));
    }

    @Test
    public void crucibleConsumesOneUnitAndStopsCleanly() throws Exception {
        String text = readMixin("gameplay/MixinTECrucible");
        Assert.assertEquals(1, count(text, "@Overwrite"));
        Assert.assertEquals("the vanilla tile-entity override must remap", 1,
                count(text, "@Overwrite(remap = true)"));
        Assert.assertTrue(text.contains("public void updateEntity()"));
        Assert.assertEquals("both output gates must use isValidMold", 2,
                count(text, "isValidMold(storage[1])"));
        Assert.assertTrue("the metal gate must use the strict validity path",
                text.contains("currentAlloy.outputType.isValidMold(storage[1])"));
        Assert.assertTrue("the base mold gate must use the strict validity path",
                text.contains("((ItemPotteryMoldBase) (storage[1].getItem())).isValidMold(storage[1])"));
        Assert.assertTrue("the crucible must read units before consuming",
                text.contains("int units = ((ItemPotteryMoldBase) itemToSmelt).getUnits(stackToSmelt);"));
        Assert.assertTrue(text.contains("if (units > 1)"));
        Assert.assertTrue("the remainder must be written through the canonical empty row",
                text.contains("((ItemPotteryMoldBase) itemToSmelt).setToMinimumUnits(stackToSmelt);"));
        Assert.assertTrue("one unit must be consumed",
                text.contains("((ItemPotteryMoldBase) itemToSmelt).addUnits(stackToSmelt, units - 1);"));
        Assert.assertTrue("the last unit must be accepted exactly once",
                text.contains("this.addMetal(inputMetal, (short) Math.max(0, units));"));
        Assert.assertFalse("the old damage step is gone", text.contains("newDamage"));
        Assert.assertFalse("the old durability limit is gone", text.contains("getMaxDamage() - 1"));
    }

    @Test
    public void meltedMetalDelegatesToTheBaseUnitArithmetic() throws Exception {
        String text = readMixin("gameplay/MixinItemMeltedMetal");
        Assert.assertEquals(2, count(text, "@Overwrite"));
        Assert.assertEquals("only the vanilla onUpdate override must remap", 1,
                count(text, "@Overwrite(remap = true)"));
        Assert.assertTrue("the vanilla onUpdate override must declare remap",
                text.contains("@Overwrite(remap = true)\n    public void onUpdate("));
        Assert.assertFalse("the TFC-internal display override must stay unremapped",
                text.contains("@Overwrite(remap = true)\n    public void addItemInformation"));
        Assert.assertTrue(text.contains("public void addItemInformation("));
        Assert.assertTrue(text.contains("public void onUpdate(ItemStack is, World world, Entity entity, "
                + "int i, boolean isSelected)"));
        Assert.assertTrue("the display must read the base unit count",
                text.contains("int units = getUnits(is);"));
        Assert.assertTrue("the display must use the configured capacity",
                text.contains("is.getItemDamage() != 0 && units < getMaxUnits()"));
        Assert.assertTrue("the update must delegate to the base mold",
                text.contains("super.onUpdate(is, world, entity, i, isSelected);"));
        Assert.assertFalse("the old damage display is gone", text.contains("101 -"));
        Assert.assertFalse("the old hot/cold damage shift is gone", text.contains("setItemDamage(1)"));
    }

    @Test
    public void moldBaseUsesTheHotFullMarkerAndUnitMath() throws Exception {
        String text = readMixin("gameplay/MixinItemPotteryMoldBase");
        // The marker distinguishes a hot full mold from the cold one-unit-short
        // row that shares the same damage values.
        Assert.assertTrue("the hot-full NBT key must stay TFC_HotFull",
                text.contains("HOT_FULL_TAG = \"TFC_HotFull\""));
        for (String call : Arrays.asList("MetalUnitMath.units(", "MetalUnitMath.isHotRow(",
                "MetalUnitMath.emptyDamage(", "MetalUnitMath.addedUnits(",
                "MetalUnitMath.damageAfterAdd(", "MetalUnitMath.maxDamage(")) {
            Assert.assertTrue(call + " is not used", text.contains(call));
        }
        Assert.assertEquals("every mold method must be overwritten", 8, count(text, "@Overwrite"));
        Assert.assertEquals("only the vanilla onUpdate override must remap", 1,
                count(text, "@Overwrite(remap = true)"));
        Assert.assertTrue("the vanilla onUpdate override must declare remap",
                text.contains("@Overwrite(remap = true)\n    public void onUpdate("));
        for (String target : Arrays.asList("onUpdate", "getUnits", "getPossibleUnits",
                "setToMinimumUnits", "addUnits", "setBaseDamage", "setCounter", "setMaxUnits")) {
            Assert.assertTrue(target + " is not overwritten", text.contains(" " + target + "("));
        }
        // The full row shifts up only while hot, and the marker is the only
        // reason the shared row shifts back down.
        Assert.assertTrue(text.contains("setHotFull(is, true)"));
        Assert.assertTrue(text.contains("setHotFull(is, false)"));
        Assert.assertTrue(text.contains("if (!hot && isHotFull(is))"));
        Assert.assertFalse("the shift must not depend on solid/liquid states",
                text.contains("hasSolidLiquidStates"));
        // Both statements must be inside the reset body, with the marker clear
        // after the canonical empty damage is written.
        int resetStart = text.indexOf("public ItemStack setToMinimumUnits");
        int resetEnd = text.indexOf("public ItemStack addUnits", resetStart);
        Assert.assertTrue(resetStart >= 0 && resetEnd > resetStart);
        String resetBody = text.substring(resetStart, resetEnd);
        int resetDamage = resetBody.indexOf(
                "i.setItemDamage(MetalUnitMath.emptyDamage(baseDamage, counter, maxUnits, metal));");
        int resetMarker = resetBody.indexOf("setHotFull(i, false);");
        Assert.assertTrue("the reset must write the empty row", resetDamage >= 0);
        Assert.assertTrue("the reset must clear the marker after writing the empty row",
                resetMarker > resetDamage);
        // A legacy hot full mold saved without the marker is read as hot-full
        // only while heat proves it; a cold 99 stays 99.
        Assert.assertTrue("the hot read must require a registered heat index",
                text.contains("boolean hot = TFC_ItemHeat.isCookable(i) > 0"));
        Assert.assertTrue("the hot read must require heat",
                text.contains("&& TFC_ItemHeat.hasTemp(i)"));
        Assert.assertTrue("the hot read must compare the temperature to the cookable point",
                text.contains("TFC_ItemHeat.getTemp(i) >= TFC_ItemHeat.isCookable(i)"));
        Assert.assertTrue("the onUpdate heat read must use the item stack and the cookable guard",
                text.contains("TFC_ItemHeat.isCookable(is) > 0")
                        && text.contains("&& TFC_ItemHeat.hasTemp(is)"));
        Assert.assertTrue("a hot markerless shared row must read as hot-full",
                text.contains("boolean effectiveHotFull = isHotFull(i)")
                        && text.contains("|| (hot && MetalUnitMath.isHotRow(damage, baseDamage, counter))"));
        Assert.assertTrue("the heat heuristic must feed the display unit arithmetic",
                text.contains("maxUnits, effectiveHotFull);"));
        Assert.assertTrue("a hot markerless shared row must adopt the marker",
                text.contains("else if (hot && !isHotFull(is))"));
        // The pour gate must stay on the strict marker-only read so a legacy
        // hot row cannot accept an extra unit or report itself invalid.
        int gateStart = text.indexOf("public int getPossibleUnits");
        int gateEnd = text.indexOf("public ItemStack setToMinimumUnits", gateStart);
        Assert.assertTrue(gateStart >= 0 && gateEnd > gateStart);
        String gateBody = text.substring(gateStart, gateEnd);
        Assert.assertTrue("the pour gate must subtract the strict unit count",
                gateBody.contains("return maxUnits - MetalUnitMath.units(i.getItemDamage(),"
                        + " baseDamage, counter, maxUnits,"));
        Assert.assertTrue("the pour gate must read only the hot-full marker",
                gateBody.contains("isHotFull(i));") && !gateBody.contains("effectiveHotFull"));
    }

    @Test
    public void smashMixinsUseTheMetalFallbacks() throws Exception {
        String base = readMixin("gameplay/MixinItemPotteryBase");
        Assert.assertEquals(2, count(base, "@Overwrite"));
        Assert.assertTrue("unshaped metal must resolve its metal from the item",
                base.contains("MetalRegistry.instance.getMetalFromItem(stack.getItem())"));
        Assert.assertTrue("garbage must not become a metal chunk",
                base.contains("m != null && m != Global.GARBAGE && amount > 0"));
        Assert.assertTrue("a full cold unshaped item must still smash",
                base.contains("item.getItem() instanceof ItemMeltedMetal"));

        String vessel = readMixin("gameplay/MixinItemPotterySmallVessel");
        Assert.assertTrue("the vessel must read its stored metal type",
                vessel.contains("stack.stackTagCompound.hasKey(\"MetalType\")"));
        Assert.assertTrue("the vessel must read its stored metal amount",
                vessel.contains("stack.stackTagCompound.hasKey(\"MetalAmount\")"));
        Assert.assertTrue("the stored amount must be clamped to the chunk range",
                vessel.contains("Math.min(amount, Short.MAX_VALUE)"));
        Assert.assertTrue("the chunk must carry the stored metal",
                vessel.contains("ItemMetalChunk.setItemMetal(chunk, metal)"));
        Assert.assertTrue("the vessel helper must be unique", vessel.contains("@Unique"));
        Assert.assertEquals("the vessel only injects the stored-metal return", 1,
                count(vessel, "@Inject"));
        Assert.assertEquals(0, count(vessel, "@Overwrite"));
    }

    @Test
    public void sheetMoldAndBlowpipeReadTheBaseUnitCount() throws Exception {
        String sheet = readMixin("gameplay/MixinItemPotterySheetMold");
        Assert.assertEquals(3, count(sheet, "@Overwrite"));
        Assert.assertEquals("only the vanilla onUpdate override must remap", 1,
                count(sheet, "@Overwrite(remap = true)"));
        Assert.assertTrue("the vanilla onUpdate override must declare remap",
                sheet.contains("@Overwrite(remap = true)\n    public void onUpdate("));
        Assert.assertTrue("the sheet mold must delegate its update to the base class",
                sheet.contains("super.onUpdate(is, world, entity, i, isSelected)"));
        Assert.assertFalse("the sheet mold must not shift the damage by a hidden counter",
                sheet.contains("is.getItemDamage() + 5") || sheet.contains("is.getItemDamage() - 5"));
        Assert.assertTrue("the sheet mold must return the base unit count",
                sheet.contains("return (short) getUnits(is);"));

        String blowpipe = readMixin("gameplay/MixinItemPotteryBlowpipe");
        Assert.assertEquals(1, count(blowpipe, "@Overwrite"));
        Assert.assertFalse("the blowpipe must not compute units from damage",
                blowpipe.contains("100 - (is.getItemDamage()"));
        Assert.assertTrue("the blowpipe must read the base unit count",
                blowpipe.contains("int units = getUnits(is);"));
        Assert.assertTrue("the blowpipe must show the configured maximum",
                blowpipe.contains("getMaxUnits()"));
    }

    @Test
    public void ceramicBucketsOwnsTheSevenMixins() {
        assertFeatureMixins("gameplay.ceramicBuckets",
                "gameplay.MixinItemCustomBucket",
                "gameplay.MixinItemCustomBucketMilk",
                "gameplay.MixinItemCustomBucketHoney",
                "gameplay.MixinItemPlasterBucket",
                "gameplay.MixinRecipesKilnBucket",
                "gameplay.MixinTEBarrelMilk",
                "gameplay.MixinEntityItemTFC");
        Feature feature = ToggleRegistry.byKey("gameplay.ceramicBuckets");
        Assert.assertEquals("Ceramic buckets smash on landing, stack as normal empty buckets "
                + "and carry milk freshness.", feature.description());
    }

    @Test
    public void ceramicBucketMixinsAddTheSmashContract() throws Exception {
        for (String name : Arrays.asList("MixinItemCustomBucket", "MixinItemCustomBucketMilk",
                "MixinItemCustomBucketHoney", "MixinItemPlasterBucket")) {
            String text = readMixin("gameplay/" + name);
            Assert.assertTrue(name + " must implement ISmashable", text.contains("implements ISmashable"));
            Assert.assertTrue(name + " must delegate canSmash", text.contains("CeramicBucketSmash.canSmash("));
            Assert.assertTrue(name + " must delegate onSmashed", text.contains("CeramicBucketSmash.onSmashed("));
            Assert.assertTrue(name + " must delegate smashAnimate", text.contains("CeramicBucketSmash.smashAnimate("));
        }
    }

    @Test
    public void ceramicBucketMilkKeepsFreshnessAndReturnsMetaZero() throws Exception {
        String text = readMixin("gameplay/MixinItemCustomBucketMilk");
        Assert.assertEquals(1, count(text, "@Overwrite(remap = true)"));
        Assert.assertTrue(text.contains("public ItemStack onEaten("));
        Assert.assertTrue("an old milk bucket must get the default freshness tag",
                text.contains("createTag(is, 20f)"));
        Assert.assertTrue(text.contains("new ItemStack(TFCItems.clayBucketEmpty)"));
        Assert.assertFalse("the empty bucket must not carry legacy damage 1",
                text.contains("clayBucketEmpty, 1, 1"));
        Assert.assertTrue("the empty wooden bucket path must stay",
                text.contains("new ItemStack(TFCItems.woodenBucketEmpty)"));
    }

    @Test
    public void ceramicBucketFireImmunityIsLimitedToTheBucketFamily() throws Exception {
        String text = readMixin("gameplay/MixinEntityItemTFC");
        Assert.assertTrue(text.contains("EntityItemTFC"));
        Assert.assertTrue(text.contains("instanceof ISmashable"));
        Assert.assertTrue(text.contains("canSmash(stack)"));
        Assert.assertTrue(text.contains("isImmuneToFire"));
        Assert.assertTrue(text.contains("@At(\"RETURN\")"));
        Assert.assertTrue(text.contains("<init>"));
        Assert.assertTrue(text.contains("@Inject"));
        Assert.assertTrue("only the four bucket classes may use the canSmash gate",
                text.contains("CeramicBucketSmash.isBucketItem(item)"));
        Assert.assertTrue("non-bucket smashable items must keep blanket immunity",
                text.contains("!CeramicBucketSmash.isBucketItem(item)"));
        Assert.assertFalse("the canSmash gate must not apply to every smashable item",
                text.contains("this.isImmuneToFire = ((ISmashable) item).canSmash(stack)"));
        Assert.assertTrue("non-smashable items must stay non-immune",
                text.contains("this.isImmuneToFire = false;"));

        String helper = readGameplay("CeramicBucketSmash");
        Assert.assertTrue(helper.contains("public static boolean isBucketItem(Item item)"));
        for (String name : Arrays.asList("ItemCustomBucket", "ItemCustomBucketMilk",
                "ItemCustomBucketHoney", "ItemPlasterBucket")) {
            Assert.assertTrue(name + " is missing from isBucketItem",
                    helper.matches("(?s).*instanceof\\s+" + name + "\\b.*"));
        }
    }

    @Test
    public void kilnBucketOutputAndBarrelMilkArePinned() throws Exception {
        String recipes = readMixin("gameplay/MixinRecipesKilnBucket");
        Assert.assertTrue(recipes.contains("registerKilnRecipes"));
        Assert.assertTrue(recipes.contains("TFCItems.clayBucketEmpty"));
        Assert.assertTrue(recipes.contains("setItemDamage(0)"));
        Assert.assertTrue(recipes.contains("KilnCraftingManager"));
        Assert.assertTrue(recipes.contains("addRecipe"));
        Assert.assertTrue("the TFC recipe selectors must stay unremapped",
                recipes.contains("remap = false"));

        String barrel = readMixin("gameplay/MixinTEBarrelMilk");
        Assert.assertTrue(barrel.contains("updateEntity"));
        Assert.assertTrue(barrel.contains("instanceof ItemCustomBucketMilk"));
        Assert.assertTrue(barrel.contains("getItem"));
        Assert.assertTrue("the unique wooden milk field access is the anchor",
                barrel.contains("TFCItems;woodenBucketMilk"));
        Assert.assertTrue(barrel.contains("value = \"FIELD\""));
        Assert.assertTrue("the captured container local is the bucket stack",
                barrel.contains("@Local(index = 5)"));
        Assert.assertTrue("the vanilla method selector must remap",
                barrel.contains("remap = true"));
        Assert.assertTrue("a milk bucket must return its own item so the comparison is true",
                barrel.contains("? fullContainer.getItem()"));
        Assert.assertTrue("a non-milk bucket must return null so the comparison is false",
                barrel.contains(": null;"));
        Assert.assertFalse("the handler must not substitute the wooden milk constant",
                barrel.contains("? TFCItems.woodenBucketMilk")
                        || barrel.contains(": fullContainer.getItem()"));
    }

    @Test
    public void ceramicBucketOnUpdateHasNoOverwriteOnAnInheritedMethod() throws Exception {
        String text = readMixin("gameplay/MixinItemCustomBucket");
        Assert.assertTrue("the legacy bucket row must normalize in onUpdate",
                text.contains("public void onUpdate(ItemStack"));
        Assert.assertTrue(text.contains("setItemDamage(0)"));
        Assert.assertFalse("ItemCustomBucket does not declare onUpdate, so @Overwrite would fail",
                text.contains("@Overwrite"));
        Assert.assertTrue("the mixin must sit in the ItemTerra hierarchy so reobf maps onUpdate",
                text.contains("extends ItemTerra"));
    }

    @Test
    public void liquidContainersOwnsTheThreeMixins() {
        assertFeatureMixins("gameplay.liquidContainers",
                "gameplay.MixinPlayerInteractHandler",
                "gameplay.MixinTEBarrelDrain",
                "gameplay.MixinItemDrinkFreshwater");
        Feature feature = ToggleRegistry.byKey("gameplay.liquidContainers");
        Assert.assertEquals("Freshwater refills, cross-world drink limits and lamp draining "
                + "use the actual amounts.", feature.description());
    }

    @Test
    public void drinkingWaterLimitResetsWhenTheWorldClockMovesBack() throws Exception {
        String text = readMixin("gameplay/MixinPlayerInteractHandler");
        Assert.assertEquals(1, count(text, "@Overwrite"));
        Assert.assertEquals("the TFC-internal method must not be remapped", 1,
                count(text, "@Overwrite(remap = false)"));
        Assert.assertTrue(text.contains(
                "private void handleDrinkingWater(EntityPlayer entityPlayer)"));
        Assert.assertTrue("a stored tick from another world must be cleared",
                text.contains("if (lastCheck > now)"));
        Assert.assertTrue(text.contains("lastDrink.remove(entityPlayer.getUniqueID());"));
        Assert.assertTrue("the normal limit must stay twenty ticks",
                text.contains("else if (lastCheck + 20 > now)"));
        Assert.assertEquals("the new tick must be stored exactly once",
                1, count(text, "lastDrink.put"));
        Assert.assertEquals("only the method body is replaced", 0, count(text, "@Inject"));
        Assert.assertEquals(0, count(text, "@Redirect"));
    }

    @Test
    public void freshwaterRefillGuardReadsWaterAndHeldFluidExplicitly() throws Exception {
        String text = readMixin("gameplay/MixinItemDrinkFreshwater");
        Assert.assertEquals(1, count(text, "@Overwrite(remap = true)"));
        Assert.assertTrue(text.contains("public ItemStack onItemRightClick("));
        Assert.assertTrue("the held fluid must be read once into an explicit local",
                text.contains("FluidStack heldFluid = "
                        + "FluidContainerRegistry.getFluidForFilledItem(itemstack);"));
        Assert.assertTrue("the block and the flowing block must both be checked",
                text.contains("boolean freshWater = "
                        + "TFC_Core.isFreshWater(world.getBlock(x, y, z))"
                        + " || TFC_Core.isFreshWater(world.getBlock(flowX, flowY, flowZ));"));
        Assert.assertTrue("the guard must require both fresh water and the held fluid",
                text.contains("if (!player.isSneaking() && !world.isRemote && freshWater"
                        + " && heldFluid != null"
                        + " && heldFluid.getFluid() == TFCFluids.FRESHWATER)"));
        Assert.assertFalse("the old unparenthesised fallback must be gone",
                text.contains("!world.isRemote && TFC_Core.isFreshWater"));
    }

    @Test
    public void barrelDrainUsesOnlyTheAcceptedAmountAtBothSites() throws Exception {
        String text = readMixin("gameplay/MixinTEBarrelDrain");
        Assert.assertFalse("the barrel drain must not overwrite updateEntity",
                text.contains("@Overwrite"));
        Assert.assertFalse("the barrel drain must not use a field anchor", text.contains("GETSTATIC"));
        Assert.assertEquals("both drain calls must be redirected", 2,
                count(text, "IFluidContainerItem;drain"));
        Assert.assertEquals("both drain sites need a redirect handler", 2,
                count(text, "@Redirect"));
        Assert.assertTrue("the container path must use the actual accepted amount",
                text.contains("drain(is, amount - isfs.amount, doDrain)"));
        Assert.assertTrue("the update path must use the actual accepted amount",
                text.contains("drain(container, amount - isfs.amount, doDrain)"));
        Assert.assertTrue("the vanilla updateEntity selector must remap",
                text.contains("method = \"updateEntity\""));
        Assert.assertEquals("only the vanilla updateEntity selectors must remap", 2,
                count(text, "remap = true"));
        Assert.assertTrue("the TFC addLiquid selector must not remap",
                text.contains("method = \"addLiquid(Lnet/minecraft/item/ItemStack;)"
                        + "Lnet/minecraft/item/ItemStack;\""));
        Assert.assertEquals("both sites capture the amount before addLiquid", 4,
                count(text, "@Share(\"drainAmount\") LocalIntRef"));
        Assert.assertTrue("the container site captures the local isfs",
                text.contains("@Local(index = 2) FluidStack isfs"));
        Assert.assertTrue("the update site captures the local isfs",
                text.contains("@Local(index = 6) FluidStack isfs"));
        Assert.assertEquals("the update capture must select the input-mode addLiquid call",
                1, count(text, "ordinal = 0"));
        Assert.assertEquals("the container capture must select the fluid-item addLiquid call",
                1, count(text, "ordinal = 1"));
        Assert.assertEquals("the non-void addLiquid injection needs a returnable callback",
                1, count(text, "CallbackInfoReturnable<ItemStack>"));

        String milk = readMixin("gameplay/MixinTEBarrelMilk");
        Assert.assertFalse("the milk fix must stay off the drain call", milk.contains("drain("));
        Assert.assertFalse("the drain fix must stay off the milk field",
                text.contains("woodenBucketMilk"));
    }

    @Test
    public void alcoholDeathOwnsTheFourSipsMixins() {
        assertFeatureMixins("crash.alcoholDeath",
                "crash.MixinItemAlcohol",
                "crash.MixinItemDrinkAccess",
                "crash.MixinItemDrinkSips",
                "crash.MixinItemSetupDrinkParts");
        Feature feature = ToggleRegistry.byKey("crash.alcoholDeath");
        Assert.assertEquals("Partial drinks count the sips actually consumed, "
                + "so a sip of a strong spirit no longer applies the whole bottle.",
                feature.description());
    }

    @Test
    public void drinkSipsUsesTheSipsConsumedModelAndDropsTheOldWaterKey() throws Exception {
        String text = readMixin("crash/MixinItemDrinkSips");
        Assert.assertEquals(2, count(text, "@Overwrite"));
        Assert.assertTrue(text.contains("protected ItemStack drinking("));
        Assert.assertTrue(text.contains("protected ItemStack postDrink("));
        Assert.assertTrue("the drinking body must use the pure sip helper",
                text.replaceAll("\\s+", " ").contains("DrinkSips.sips(getMaxDamage(is), "
                        + "is.getItemDamage(), maxSips, canDrinkInParts, volume)"));
        Assert.assertTrue("the first new-model drink must record the sip count",
                text.contains("setInteger(\"SipsConsumed\", sips)"));
        Assert.assertTrue("the old water counter must be removed on first use",
                text.contains("removeTag(\"WaterConsumed\")"));
        Assert.assertFalse("the new model must not read the old water counter",
                text.contains("getInteger(\"WaterConsumed\")"));
        Assert.assertTrue("postDrink must add the consumed sips to damage",
                text.contains("is.getItemDamage() "
                        + "+ is.stackTagCompound.getInteger(\"SipsConsumed\")"));
        Assert.assertTrue("the remaining stack must clear its sip count",
                text.contains("removeTag(\"SipsConsumed\")"));
    }

    @Test
    public void alcoholCapIsComputedBeforeTheParentDrink() throws Exception {
        String text = readMixin("crash/MixinItemAlcohol");
        Assert.assertFalse("the old full-drink flag is gone", text.contains("fullDrink"));
        Assert.assertTrue("the cap must come from the pure helper",
                text.contains("DrinkSips.cap(alcoholContent, getVolume())"));
        int cap = text.indexOf("DrinkSips.cap(alcoholContent, getVolume())");
        int parent = text.indexOf("super.drinking(");
        Assert.assertTrue("the cap must precede super.drinking", cap >= 0 && parent > cap);
        Assert.assertTrue("the alcohol body must read the recorded sips",
                text.contains("getInteger(\"SipsConsumed\")"));
        Assert.assertTrue("a partial drink must scale the alcohol by the consumed volume",
                text.contains("fs.consumeAlcohol(alcoholContent * ((float) deltaDrink / 250f))"));
    }

    @Test
    public void setupEnablesTheThreeMissingPartDrinks() throws Exception {
        String text = readMixin("crash/MixinItemSetupDrinkParts");
        Assert.assertTrue("the TFC setup method must stay unremapped",
                text.contains("@Mixin(value = ItemSetup.class, remap = false)"));
        Assert.assertTrue(text.contains("method = \"setup\""));
        Assert.assertTrue(text.contains("@At(\"TAIL\")"));
        Assert.assertEquals("mead, milk and coconut juice must all be enabled",
                3, count(text, "setCanDrinkInParts(true)"));
        for (String drink : Arrays.asList("TFCItems.mead", "TFCItems.milk",
                "TFCItems.coconutJuice")) {
            Assert.assertTrue(drink + " is not enabled", text.contains(drink));
        }
    }

    @Test
    public void snowFeatureOwnsItsFiveMixins() {
        assertFeatureMixins("gameplay.snow",
                "gameplay.MixinBlockCustomSnow",
                "gameplay.MixinEntityCreeperCanopySpawn",
                "gameplay.MixinEntitySkeletonCanopySpawn",
                "gameplay.MixinEntitySpiderCanopySpawn",
                "gameplay.MixinEntityZombieCanopySpawn");
        Feature feature = ToggleRegistry.byKey("gameplay.snow");
        Assert.assertEquals("Yew leaves collect snow, falling branch snow stops at water, "
                + "tent blocks stay snow-free, snow rises beside branches and loose items, "
                + "and yew canopies block hostile spawns.", feature.description());
    }

    @Test
    public void snowMixinsKeepTheInvisibleLiquidAndCanopyGuards() throws Exception {
        String snow = readMixin("gameplay/MixinBlockCustomSnow");
        Assert.assertTrue("the Mixin must target the TFC snow block without remapping",
                snow.contains("@Mixin(value = BlockCustomSnow.class, remap = false)"));
        Assert.assertTrue("canPlaceBlockAt is a vanilla override and must remap",
                snow.contains("@Overwrite(remap = true)\n    public boolean canPlaceBlockAt("));
        Assert.assertTrue("canAddSnowCheckNeighbors is a TFC-private method and must not remap",
                snow.contains("@Overwrite(remap = false)\n    private boolean canAddSnowCheckNeighbors("));
        Assert.assertTrue("canPlaceBlockAt must reject invisible tent blocks",
                snow.contains("block instanceof BlockInvisible"));
        Assert.assertTrue("canPlaceBlockAt must allow yew leaves",
                snow.contains("block == TFCBlocks.leaves3"));
        Assert.assertEquals("placement and neighbour growth must both allow yew leaves",
                2, count(snow, "TFCBlocks.leaves3"));
        Assert.assertTrue("the falling-snow loop must skip liquid blocks",
                snow.contains("!block.getMaterial().isLiquid()"));
        Assert.assertEquals("canPlaceBlockAt, neighbour growth and both support checks "
                + "must reject invisible blocks", 3, count(snow, "instanceof BlockInvisible"));
        Assert.assertTrue("the replaceable redirect must target the Forge-added block call",
                snow.contains("Lnet/minecraft/block/Block;isReplaceable(")
                        && snow.contains("Lnet/minecraft/world/IBlockAccess;III)Z"));
        Assert.assertTrue("the support redirect must target the Forge-added world call",
                snow.contains("Lnet/minecraft/world/World;isSideSolid(")
                        && snow.contains("Lnet/minecraftforge/common/util/ForgeDirection;)Z"));
        for (String neighbor : Arrays.asList("BlockBranch", "BlockWorldItem", "BlockLeafLitter")) {
            Assert.assertTrue("snow growth must treat " + neighbor + " like leaves",
                    snow.contains("block instanceof " + neighbor));
        }
        Assert.assertEquals("leaves and non-cube neighbours share the same height cap",
                2, count(snow, "return meta < 3;"));
        Assert.assertEquals("updateTick needs one replaceable and one support redirect",
                2, count(snow, "@Redirect"));
        Assert.assertTrue("the support redirect must cover the falling and spread call sites",
                snow.contains("require = 2"));

        for (String[] entity : new String[][] {
                {"Creeper", "EntityCreeperTFC"},
                {"Skeleton", "EntitySkeletonTFC"},
                {"Spider", "EntitySpiderTFC"},
                {"Zombie", "EntityZombieTFC"}}) {
            String text = readMixin("gameplay/MixinEntity" + entity[0] + "CanopySpawn");
            Assert.assertTrue(entity[1] + " is not the target",
                    text.contains("@Mixin(value = " + entity[1] + ".class, remap = false)"));
            Assert.assertTrue(entity[0] + " must hook the vanilla spawn check",
                    text.contains("method = \"getCanSpawnHere\""));
            Assert.assertTrue(entity[0] + " must check the final spawn result",
                    text.contains("at = @At(\"RETURN\")"));
            Assert.assertTrue(entity[0] + " must be cancellable",
                    text.contains("cancellable = true"));
            Assert.assertTrue(entity[0] + " must remap the vanilla method",
                    text.contains("remap = true"));
            Assert.assertTrue(entity[0] + " must suppress yew-canopy spawns",
                    text.contains("TFCBlocks.leaves3"));
            Assert.assertTrue(entity[0] + " must require its injection",
                    text.contains("require = 1"));
        }
    }

    @Test
    public void fuelMaterialsOwnsTheThreeFuelMixins() {
        assertFeatureMixins("gameplay.fuelMaterials",
                "gameplay.MixinTFC_CoreFuel",
                "gameplay.MixinEnumFuelMaterial",
                "gameplay.MixinTEBarrelTannin");
        Feature feature = ToggleRegistry.byKey("gameplay.fuelMaterials");
        Assert.assertEquals("Oak and ash use their correct fuel profiles, newer trees use equivalent "
                + "profiles, mangrove makes tannin, and invalid fuel tastes fall back safely.",
                feature.description());
    }

    @Test
    public void cropTemperatureOwnsItsMixin() {
        assertFeatureMixins("gameplay.cropTemperature",
                "gameplay.MixinTECropTemperature");
        Feature feature = ToggleRegistry.byKey("gameplay.cropTemperature");
        Assert.assertEquals("Crop growth uses the absolute world day for daily temperature "
                + "instead of repeating the first year's weather.", feature.description());
    }

    @Test
    public void branchRegrowthOwnsBothMixins() {
        assertFeatureMixins("gameplay.branchRegrowth",
                "gameplay.MixinBlockBranchRegrowth",
                "gameplay.MixinBlockCustomLeavesSound");
        Feature feature = ToggleRegistry.byKey("gameplay.branchRegrowth");
        Assert.assertEquals("Branches at negative Z coordinates grow leaves again, "
                + "and leaf sounds use a non-negative time slot.", feature.description());
    }

    @Test
    public void branchRegrowthRedirectsTheTickPhase() throws Exception {
        String branch = readMixin("gameplay/MixinBlockBranchRegrowth");
        Assert.assertTrue("the Mixin must target BlockBranch without remapping",
                branch.contains("@Mixin(value = BlockBranch.class, remap = false)"));
        Assert.assertTrue("the redirect must hook the vanilla updateTick override",
                branch.contains("method = \"updateTick\"")
                        && branch.contains("@Redirect"));
        Assert.assertTrue("the vanilla method selector must remap",
                branch.contains("remap = true"));
        Assert.assertTrue("the TFC tick call must stay unremapped",
                branch.contains("target = \"Lcom/dunk/tfc/Core/TFC_Time;getTotalTicks()J\"")
                        && branch.contains("remap = false"));
        Assert.assertTrue("the branch must use the always-due helper",
                branch.contains("BranchTicks.alwaysDue(TFC_Time.getTotalTicks(), z)"));
        Assert.assertEquals("the branch needs one redirect", 1, count(branch, "@Redirect"));
        Assert.assertTrue("the redirect must require its single call site",
                branch.contains("require = 1"));
        Assert.assertFalse("the signed tick gate must not survive",
                branch.replaceAll("\\s+", " ")
                        .contains("TFC_Time.getTotalTicks() % 10 == z % 10"));

        String leaves = readMixin("gameplay/MixinBlockCustomLeavesSound");
        Assert.assertTrue("the Mixin must target BlockCustomLeaves without remapping",
                leaves.contains("@Mixin(value = BlockCustomLeaves.class, remap = false)"));
        Assert.assertTrue("the redirect must hook the vanilla updateTick override",
                leaves.contains("method = \"updateTick\"")
                        && leaves.contains("@Redirect"));
        Assert.assertTrue("the vanilla method selector must remap",
                leaves.contains("remap = true"));
        Assert.assertTrue("the TFC tick call must stay unremapped",
                leaves.contains("target = \"Lcom/dunk/tfc/Core/TFC_Time;getTotalTicks()J\"")
                        && leaves.contains("remap = false"));
        Assert.assertTrue("the leaves must use the non-negative sound slot helper",
                leaves.contains("BranchTicks.leafSoundTick(TFC_Time.getTotalTicks(), z)"));
        Assert.assertEquals("the leaves need one redirect", 1, count(leaves, "@Redirect"));
        Assert.assertTrue("the redirect must require its single call site",
                leaves.contains("require = 1"));
        Assert.assertFalse("the signed tick gate must not survive",
                leaves.replaceAll("\\s+", " ")
                        .contains("TFC_Time.getTotalTicks() % 10 == z % 10"));
    }

    @Test
    public void fuelMaterialTablesUseWoodFuelAndFuelTaste() throws Exception {
        String core = readMixin("gameplay/MixinTFC_CoreFuel");
        Assert.assertTrue("the Mixin must target TFC_Core without remapping",
                core.contains("@Mixin(value = TFC_Core.class, remap = false)"));
        Assert.assertTrue("getFuelMaterial is a TFC method and must not remap",
                core.contains("@Overwrite(remap = false)\n"
                        + "    public static EnumFuelMaterial getFuelMaterial("));
        Assert.assertTrue("logs must resolve through the wood table",
                core.contains("return WoodFuel.forWood(is.getItemDamage() / 2);"));
        for (String branch : Arrays.asList("TFCItems.stick", "TFCItems.stickBundle",
                "TFCBlocks.peat", "TFCItems.coal")) {
            Assert.assertTrue(branch + " must stay a fuel branch", core.contains(branch));
        }
        Assert.assertTrue("coal damage zero must stay coal", core.contains("== 0"));
        Assert.assertTrue("coal damage one must stay charcoal",
                core.contains("return EnumFuelMaterial.CHARCOAL;"));
        Assert.assertFalse("logs must not keep the old ash-by-index branch",
                core.contains("return EnumFuelMaterial.ASH;"));
        Assert.assertEquals(1, count(core, "@Overwrite"));

        String table = readMixin("gameplay/MixinEnumFuelMaterial");
        Assert.assertTrue("the Mixin must target the TFC enum without remapping",
                table.contains("@Mixin(value = EnumFuelMaterial.class, remap = false)"));
        Assert.assertTrue("getFuelProfile must be overwritten without remapping",
                table.contains("@Overwrite(remap = false)\n"
                        + "    public static int[] getFuelProfile(int ordinal)"));
        Assert.assertTrue("the profile must come from the shared helper",
                table.contains("return FuelTaste.profile(ordinal);"));
        Assert.assertFalse("the enum must not gain new constants", table.contains("$VALUES"));
        Assert.assertFalse("the overwrite must not reimplement the table",
                table.contains("new int[]"));
    }

    @Test
    public void barrelTanninMixinsAddBothMangroveLogRecipes() throws Exception {
        String text = readMixin("gameplay/MixinTEBarrelTannin");
        Assert.assertTrue("the Mixin must target TEBarrel without remapping",
                text.contains("@Mixin(value = TEBarrel.class, remap = false)"));
        Assert.assertTrue("the recipes must be appended after the vanilla registration",
                text.contains("@Inject(method = \"registerRecipes\", at = @At(\"RETURN\"), require = 1)"));
        Assert.assertTrue("the static recipe method needs a static handler",
                text.contains("private static void "));
        Assert.assertTrue("the handler must receive a CallbackInfo", text.contains("CallbackInfo ci"));
        Assert.assertTrue("both chopped and unchopped logs must be registered",
                text.contains("for (int chopped = 0; chopped < 2; chopped++)"));
        Assert.assertEquals("both mangrove metadata rows must be built once",
                1, count(text, "2 * 27 + chopped"));
        Assert.assertTrue("the recipe must start from 1000 mB fresh water",
                text.contains("new FluidStack(TFCFluids.FRESHWATER, 1000)"));
        Assert.assertTrue("the recipe must produce 1000 mB tannin",
                text.contains("new FluidStack(TFCFluids.TANNIN, 1000)"));
        Assert.assertTrue("the recipe must be registered with the barrel manager",
                text.contains("BarrelManager.getInstance().addRecipe("));
        Assert.assertTrue("the recipe must keep the primitive barrel tech level",
                text.contains("setMinTechLevel(0)"));
    }

    @Test
    public void cropTemperatureRedirectsTheGrowthTimerDay() throws Exception {
        String text = readMixin("gameplay/MixinTECropTemperature");
        Assert.assertTrue("the Mixin must target TECrop without remapping",
                text.contains("@Mixin(value = TECrop.class, remap = false)"));
        Assert.assertTrue("the redirect must hook the vanilla updateEntity override",
                text.contains("method = \"updateEntity\"")
                        && text.contains("@Redirect"));
        Assert.assertTrue("the vanilla method selector must remap",
                text.contains("remap = true"));
        Assert.assertTrue("the TFC day call must stay unremapped",
                text.contains("target = \"Lcom/dunk/tfc/Core/TFC_Time;getDayOfYearFromTick(J)I\"")
                        && text.contains("remap = false"));
        Assert.assertTrue("the redirect must require its single call site",
                text.contains("require = 1"));
        Assert.assertTrue("the absolute day must come from total hours",
                text.contains("TFC_Time.getDayFromTotalHours(tick / TFC_Time.HOUR_LENGTH)"));
        Assert.assertFalse("crop temperature must not repeat the first year",
                text.contains("getDayOfYearFromTick(growthTimer)"));
    }

    @Test
    public void slingFoodWeightAndAnimalFixesOwnTheirMixins() {
        assertFeatureMixins("gameplay.sling",
                "gameplay.MixinItemSling");
        Feature sling = ToggleRegistry.byKey("gameplay.sling");
        Assert.assertEquals("Slings no longer stack, and the last shot clears a broken sling "
                + "from the held slot.", sling.description());

        assertFeatureMixins("gameplay.foodWeight",
                "gameplay.MixinTEFoodPrepWeight");
        Feature foodWeight = ToggleRegistry.byKey("gameplay.foodWeight");
        Assert.assertEquals("Sugarcane used in sandwiches and salads loses the weight "
                + "it adds to the meal.", foodWeight.description());

        assertFeatureMixins("gameplay.animalFixes",
                "gameplay.MixinEntityFishDespawn",
                "gameplay.MixinEntityBearDimorphism",
                "gameplay.MixinEntityLivingLeash");
        Feature animal = ToggleRegistry.byKey("gameplay.animalFixes");
        Assert.assertEquals("Fish stay after chunk generation, bears use their rolled sex "
                + "for size and strength, and tethered animals drop their lead on death.",
                animal.description());
    }

    @Test
    public void slingCannotStackAndClearsTheBrokenHeldItem() throws Exception {
        String text = readMixin("gameplay/MixinItemSling");
        Assert.assertTrue("the Mixin must target ItemSling without remapping",
                text.contains("@Mixin(value = ItemSling.class, remap = false)"));
        Assert.assertTrue("the inherited canStack method must be a plain override",
                text.contains("@Override\n    public boolean canStack() {\n        return false;\n    }"));
        Assert.assertFalse("canStack must not be an @Overwrite", text.contains("@Overwrite"));
        Assert.assertTrue("the stop handler must hook the vanilla method with remapping",
                text.contains("method = \"onPlayerStoppedUsing\"")
                        && text.contains("remap = true"));
        Assert.assertTrue("the injection must follow the durability damage",
                text.contains("target = \"Lnet/minecraft/item/ItemStack;damageItem"
                        + "(ILnet/minecraft/entity/EntityLivingBase;)V\"")
                        && text.contains("shift = At.Shift.AFTER"));
        Assert.assertTrue("the broken stack must be gone", text.contains("is.stackSize <= 0"));
        Assert.assertTrue("only the still-held stack may be cleared",
                text.contains("player.getHeldItem() == is"));
        Assert.assertTrue("the broken sling must leave the held slot",
                text.contains("player.destroyCurrentEquippedItem();"));
        Assert.assertTrue("the injection must require its single site", text.contains("require = 1"));
    }

    @Test
    public void foodWeightPassesEveryUsedInputToTasteAndConsumption() throws Exception {
        String text = readMixin("gameplay/MixinTEFoodPrepWeight");
        Assert.assertTrue("the Mixin must target TEFoodPrep without remapping",
                text.contains("@Mixin(value = TEFoodPrep.class, remap = false)"));
        Assert.assertEquals("both meal methods must be overwritten without remapping",
                2, count(text, "@Overwrite(remap = false)"));
        Assert.assertTrue(text.contains("private void createSandwich(EntityPlayer player)"));
        Assert.assertTrue(text.contains("private void createSalad(EntityPlayer player)"));

        Assert.assertTrue("sandwich inputs must be collected once",
                text.contains("ItemStack[] inputs = new ItemStack[5];"));
        Assert.assertTrue("sandwich usage must be tracked",
                text.contains("boolean[] used = new boolean[5];")
                        && text.contains("ItemStack[] usedInputs = new ItemStack[5];"));
        Assert.assertTrue("usage must follow the weight rule",
                text.contains("used[i] = inputs[i] != null"
                        + " && Food.getWeight(inputs[i]) >= sandwichWeights[i];"));
        Assert.assertTrue("unused rows must stay null",
                text.contains("usedInputs[i] = used[i] ? inputs[i] : null;"));
        Assert.assertTrue("tastes must see every used input, including sugarcane",
                text.contains("combineTastes(sandwich.getTagCompound(), sandwichWeights, usedInputs);"));
        Assert.assertTrue("consumption must see every used input, including sugarcane",
                text.contains("consumeFoodWeight(sandwichWeights, usedInputs);"));
        Assert.assertTrue("food groups must only be read from used inputs",
                text.contains("foodGroups[i] = ((IFood) inputs[i].getItem()).getFoodID();"));
        Assert.assertFalse("a sugarcane food ID must not gate usedInputs",
                text.contains("foodGroups[0] > -1 ?"));

        Assert.assertTrue("salad inputs start at slot one",
                text.contains("inputs[i] = getStackInSlot(i + 1);"));
        Assert.assertTrue("salad usage must be tracked",
                text.contains("boolean[] used = new boolean[4];")
                        && text.contains("ItemStack[] usedInputs = new ItemStack[4];"));
        Assert.assertTrue("salad tastes must see every used input",
                text.contains("combineTastes(salad.getTagCompound(), saladWeights, usedInputs);"));
        Assert.assertTrue("salad consumption must see every used input",
                text.contains("consumeFoodWeight(saladWeights, usedInputs);"));
        Assert.assertFalse("a sugarcane food ID must not gate salad usedInputs",
                text.contains("foodGroups[i] > -1 ?"));
    }

    @Test
    public void fishDespawnIsAPlainInheritedOverride() throws Exception {
        String text = readMixin("gameplay/MixinEntityFishDespawn");
        Assert.assertTrue("the Mixin must target EntityFishTFC without remapping",
                text.contains("@Mixin(value = EntityFishTFC.class, remap = false)"));
        Assert.assertTrue("the mixin must sit in the EntityLiving hierarchy so reobf maps the override",
                text.contains("extends EntitySquid"));
        Assert.assertTrue("canDespawn must be a plain override",
                text.contains("protected boolean canDespawn() {\n        return false;\n    }"));
        Assert.assertFalse("canDespawn must not be an @Overwrite", text.contains("@Overwrite"));
    }

    @Test
    public void bearRollsSexBeforeSizeAndKeepsTheSameRoll() throws Exception {
        String text = readMixin("gameplay/MixinEntityBearDimorphism");
        Assert.assertTrue("the Mixin must target EntityBear without remapping",
                text.contains("@Mixin(value = EntityBear.class, remap = false)"));
        Assert.assertTrue("the rolled sex must be shadowed", text.contains("@Shadow\n    private int sex;"));
        Assert.assertTrue("the final random must be shadowed",
                text.contains("@Shadow\n    @Final\n    private Random rand;"));
        Assert.assertTrue("the sex roll must happen before the size computation reads it",
                text.contains("sizeMod")
                        && text.contains("target = \"Lcom/dunk/tfc/Entities/Mobs/EntityBear;sex:I\"")
                        && text.contains("opcode = Opcodes.GETFIELD")
                        && text.contains("shift = At.Shift.BEFORE"));
        Assert.assertTrue("the early roll must store the sex",
                text.contains("this.sex = this.rand.nextInt(2);"));
        Assert.assertTrue("the later roll must be redirected",
                text.contains("@Redirect")
                        && text.contains("target = \"Ljava/util/Random;nextInt(I)I\""));
        Assert.assertTrue("the redirect must target the exact nine nextInt call sites",
                text.contains("ordinal = 8"));
        Assert.assertTrue("the redirect must return the already rolled sex",
                text.contains("return this.sex;"));
        Assert.assertFalse("the constructor must not be overwritten", text.contains("@Overwrite"));
        Assert.assertEquals("both bear injections must require their single site",
                2, count(text, "require = 1"));
    }

    @Test
    public void leashDeathInjectionClearsOnlyKnotLeadsOnTheServer() throws Exception {
        String text = readMixin("gameplay/MixinEntityLivingLeash");
        Assert.assertTrue("the Mixin must target EntityLivingHandler without remapping",
                text.contains("@Mixin(value = EntityLivingHandler.class, remap = false)"));
        Assert.assertTrue("the death handler must inject at the head",
                text.contains("@Inject(method = \"onEntityDeath\", at = @At(\"HEAD\"), "
                        + "remap = false, require = 1)"));
        Assert.assertTrue("the client must be skipped", text.contains("worldObj.isRemote"));
        Assert.assertTrue("only living entities are eligible", text.contains("instanceof EntityLiving"));
        Assert.assertTrue("TFC horses keep their own lead drop",
                text.contains("instanceof EntityHorseTFC"));
        Assert.assertTrue("the entity must be leashed", text.contains("getLeashed()"));
        Assert.assertTrue("only knot leads are cleared",
                text.contains("getLeashedToEntity() instanceof EntityLeashKnot"));
        Assert.assertTrue("the lead must be dropped and the knot cleared",
                text.contains("clearLeashed(true, true);"));
    }

    @Test
    public void armorRoadAndTentFixesOwnTheirMixins() {
        assertFeatureMixins("gameplay.armorDurability",
                "gameplay.MixinEntityDamageArmorDT");
        Feature armor = ToggleRegistry.byKey("gameplay.armorDurability");
        Assert.assertEquals("Cactus and berry-bush damage uses TFC armor durability "
                + "instead of bypassing it.", armor.description());

        assertFeatureMixins("gameplay.roadSpeed",
                "gameplay.MixinEntityLivingRoadProbe");
        Feature road = ToggleRegistry.byKey("gameplay.roadSpeed");
        Assert.assertEquals("The road speed probe reads the block actually underfoot, "
                + "so roads on sand keep their speed bonus.", road.description());

        assertFeatureMixins("gameplay.teepeeSuffocation",
                "gameplay.MixinBlockTeepee");
        Feature teepee = ToggleRegistry.byKey("gameplay.teepeeSuffocation");
        Assert.assertEquals("Tents are not normal cubes, so animals inside no longer "
                + "take suffocation damage.", teepee.description());
    }

    @Test
    public void armorDurabilityOverwriteKeepsTheReferenceBranches() throws Exception {
        String text = readMixin("gameplay/MixinEntityDamageArmorDT");
        Assert.assertTrue("the Mixin must target the TFC damage handler without remapping",
                text.contains("@Mixin(value = EntityDamageHandler.class, remap = false)"));
        Assert.assertTrue("the Forge event handler must be overwritten without remapping",
                text.contains("@Overwrite(remap = false)\n"
                        + "    public void onEntityHurt(LivingHurtEvent event)"));
        Assert.assertTrue("the overwrite must keep the Forge event registration",
                text.contains("@SubscribeEvent\n"
                        + "    @Overwrite(remap = false)\n"
                        + "    public void onEntityHurt(LivingHurtEvent event)"));
        Assert.assertTrue("the Forge event annotation must be imported",
                text.contains("import cpw.mods.fml.common.eventhandler.SubscribeEvent;"));
        Assert.assertTrue("cactus damage must use the TFC armor path",
                text.contains("|| \"cactus\".equals(event.source.damageType)"));
        for (String branch : Arrays.asList("DamageSource.onFire", "DamageSource.fall",
                "DamageSource.drown", "DamageSource.lava", "DamageSource.inWall",
                "DamageSource.fallingBlock", "isExplosion()", "DamageSource.magic",
                "EntityJavelin", "EntityHorseTFC", "FoodStatsTFC.getMaxHealth")) {
            Assert.assertTrue(branch + " must stay in the overwritten body", text.contains(branch));
        }
        Assert.assertTrue("the armor call must stay on the overwritten path",
                text.contains("applyArmorCalculations(entity, event.source, event.ammount)"));
        Assert.assertTrue("the null attacker must fall back to the victim",
                text.contains("return attacker != null ? attacker : entity;"));
        Assert.assertTrue("the redirect must select the vanilla source call",
                text.contains("target = \"Lnet/minecraft/util/DamageSource;getSourceOfDamage()\"")
                        && text.contains("remap = true"));
        Assert.assertTrue("the redirect must hook applyArmorCalculations without remapping",
                text.contains("method = \"applyArmorCalculations\"")
                        && text.contains("remap = false"));
        Assert.assertEquals("the armor call is redirected exactly once", 1,
                count(text, "@Redirect"));
        Assert.assertTrue("the redirect must require its single site", text.contains("require = 1"));
    }

    @Test
    public void roadProbeReadsTheBlockUnderfoot() throws Exception {
        String text = readMixin("gameplay/MixinEntityLivingRoadProbe");
        Assert.assertTrue("the Mixin must target the TFC living handler without remapping",
                text.contains("@Mixin(value = EntityLivingHandler.class, remap = false)"));
        Assert.assertTrue("the redirect must hook the event handler",
                text.contains("method = \"onEntityLivingUpdate\"")
                        && text.contains("@Redirect"));
        Assert.assertTrue("the event handler selector must stay unremapped",
                text.contains("remap = false"));
        Assert.assertTrue("the vanilla getBlock call must remap",
                text.contains("Lnet/minecraft/world/World;getBlock(III)Lnet/minecraft/block/Block;")
                        && text.contains("remap = true"));
        Assert.assertTrue("the support probe must be the second getBlock call",
                text.contains("ordinal = 1"));
        Assert.assertTrue("the support probe must read the player's block",
                text.contains("MathHelper.floor_double(entity.posX)"));
        Assert.assertTrue("the support probe must read just below the feet",
                text.contains("MathHelper.floor_double(entity.posY - 0.05D)"));
        Assert.assertTrue("the support probe must read the player's column",
                text.contains("MathHelper.floor_double(entity.posZ)"));
        Assert.assertTrue("a non-player entity must keep the original probe",
                text.contains("return world.getBlock(x, y, z);"));
        Assert.assertFalse("the old north offset must be gone", text.contains("posZ - 1"));
        Assert.assertTrue("the redirect must require its single site", text.contains("require = 1"));
    }

    @Test
    public void teepeeIsNotANormalCube() throws Exception {
        String text = readMixin("gameplay/MixinBlockTeepee");
        Assert.assertTrue("the Mixin must target BlockTeepee without remapping",
                text.contains("@Mixin(value = BlockTeepee.class, remap = false)"));
        Assert.assertTrue("the mixin must sit in the block hierarchy so the no-arg override is remapped",
                text.contains("extends BlockTerra"));
        Assert.assertTrue("the no-arg normal-cube override must be a plain inherited method",
                text.contains("public boolean isNormalCube() {\n        return false;\n    }"));
        Assert.assertTrue("the world-based normal-cube override must be a plain inherited method",
                text.contains("public boolean isNormalCube(IBlockAccess world, int x, int y, int z) {\n"
                        + "        return false;\n    }"));
        Assert.assertFalse("both methods are inherited overrides, not overwrites",
                text.contains("@Overwrite"));
    }

    @Test
    public void craftingFixesOwnsTheFourMixins() {
        assertFeatureMixins("gameplay.craftingFixes",
                "gameplay.MixinRecipesKnifeEgg",
                "gameplay.MixinRecipesPewterTrapdoor",
                "gameplay.MixinContainerQuernShift",
                "gameplay.MixinBarrelFireRecipeWeight");
        Feature feature = ToggleRegistry.byKey("gameplay.craftingFixes");
        Assert.assertEquals("Eggs cannot be cut with a knife, quern shift-clicking no longer duplicates "
                + "output, malting rejects underweight inputs, and pewter sheets make trapdoors.",
                feature.description());
    }

    @Test
    public void knifeEggRedirectSkipsOnlyTheEggRecipe() throws Exception {
        String text = readMixin("gameplay/MixinRecipesKnifeEgg");
        Assert.assertTrue("the Mixin must target the TFC recipe table without remapping",
                text.contains("@Mixin(value = Recipes.class, remap = false)"));
        Assert.assertTrue("the redirect must hook the food registration",
                text.contains("method = \"registerFoodRecipes()V\"")
                        && text.contains("@Redirect"));
        Assert.assertTrue("the redirect must target the Forge recipe call",
                text.contains("Lcpw/mods/fml/common/registry/GameRegistry;")
                        && text.contains("addRecipe(Lnet/minecraft/item/crafting/IRecipe;)V"));
        Assert.assertTrue("the loop item must be captured by name",
                text.contains("@Local(name = \"i\") Item i"));
        Assert.assertTrue("only the two egg items may lose the knife recipe",
                text.contains("i != TFCItems.egg && i != TFCItems.eggCooked"));
        Assert.assertEquals("the whole food loop must run through one redirect", 1,
                count(text, "@Redirect"));
        Assert.assertTrue("the redirect must require its single call site", text.contains("require = 1"));
    }

    @Test
    public void pewterTrapdoorReplacesTheDuplicateNickelCall() throws Exception {
        String text = readMixin("gameplay/MixinRecipesPewterTrapdoor");
        Assert.assertTrue("the Mixin must target the TFC recipe table without remapping",
                text.contains("@Mixin(value = Recipes.class, remap = false)"));
        Assert.assertTrue("the hook must target the anvil registration",
                text.contains("method = \"registerAnvilRecipes"));
        Assert.assertTrue("the hook must target the trapdoor helper",
                text.contains("Lcom/dunk/tfc/Core/Recipes;addTrapDoor(Lnet/minecraft/item/Item;I)V"));
        Assert.assertTrue("the duplicate nickel call is the thirteenth trapdoor call",
                text.contains("ordinal = 12"));
        Assert.assertTrue("the sheet argument is the first argument",
                text.contains("index = 0"));
        Assert.assertTrue("the first argument must become pewter",
                text.contains("return TFCItems.pewterSheet;"));
        Assert.assertEquals("one argument replacement is enough", 1, count(text, "@ModifyArg"));
        Assert.assertTrue("the replacement must require its single call site", text.contains("require = 1"));
    }

    @Test
    public void quernShiftLandingRangeSkipsTheBlockedSlots() throws Exception {
        String text = readMixin("gameplay/MixinContainerQuernShift");
        Assert.assertTrue("the Mixin must target the quern container without remapping",
                text.contains("@Mixin(value = ContainerQuern.class, remap = false)"));
        Assert.assertTrue("the TFC transfer method must be hooked",
                text.contains("method = \"transferStackInSlotTFC"));
        Assert.assertTrue("the hook must target the quern's own merge call site",
                text.contains("Lcom/dunk/tfc/Containers/ContainerQuern;")
                        && text.contains("mergeItemStack(Lnet/minecraft/item/ItemStack;IIZ)Z"));
        Assert.assertFalse("the call site owner is ContainerQuern, not its superclass",
                text.contains("Lcom/dunk/tfc/Containers/ContainerTFC;"));
        Assert.assertTrue("only the first merge call may be redirected",
                text.contains("ordinal = 0"));
        Assert.assertTrue("the start index is the second merge argument",
                text.contains("index = 1"));
        Assert.assertTrue("the merge must start at the player inventory", text.contains("return 5;"));
        Assert.assertTrue("the argument change must require its single call site",
                text.contains("require = 1"));

        Path refmap = Paths.get("build/resources/main/mixins.tfcpfix.refmap.json");
        Assert.assertTrue("the generated refmap is missing: " + refmap, Files.exists(refmap));
        String mappings = new String(Files.readAllBytes(refmap), StandardCharsets.UTF_8);
        Assert.assertTrue("the quern merge target is absent from the generated refmap",
                mappings.contains("Lcom/dunk/tfc/Containers/ContainerQuern;"
                        + "mergeItemStack(Lnet/minecraft/item/ItemStack;IIZ)Z"));
        Assert.assertTrue("the quern merge member must become the vanilla func_75135_a override",
                mappings.contains("Lcom/dunk/tfc/Containers/ContainerQuern;"
                        + "func_75135_a(Lnet/minecraft/item/ItemStack;IIZ)Z"));
    }

    @Test
    public void maltingRejectsUnderweightFoodBeforeMatching() throws Exception {
        String text = readMixin("gameplay/MixinBarrelFireRecipeWeight");
        Assert.assertTrue("the Mixin must target the TFC fire recipe without remapping",
                text.contains("@Mixin(value = BarrelFireRecipe.class, remap = false)"));
        Assert.assertTrue("the hook must run at the head of matches",
                text.contains("method = \"matches\"")
                        && text.contains("at = @At(\"HEAD\")"));
        Assert.assertTrue("the early rejection must cancel matches", text.contains("cancellable = true"));
        Assert.assertTrue("the boolean match result must be returned through the callback",
                text.contains("CallbackInfoReturnable<Boolean>"));
        Assert.assertTrue("both the item and the recipe input must be food",
                text.contains("item.getItem() instanceof ItemFoodTFC")
                        && text.contains("recipeItem.getItem() instanceof ItemFoodTFC"));
        Assert.assertTrue("the recipe getters must provide the input item",
                text.contains("ItemStack recipeItem = getInItem();"));
        Assert.assertTrue("the recipe getters must provide the input fluid",
                text.contains("getInFluid() != null"));
        Assert.assertTrue("the item weight must be read", text.contains("Food.getWeight(item)"));
        Assert.assertTrue("the recipe weight must be named", text.contains("float baseWeight = "));
        Assert.assertTrue("only underweight items may be rejected",
                text.contains("weight < baseWeight"));
        Assert.assertTrue("the rejection must return false", text.contains("cir.setReturnValue(false)"));
        Assert.assertTrue("the injection must require its single call site", text.contains("require = 1"));
    }

    @Test
    public void blocksAndItemsOwnsTheFourMixins() {
        assertFeatureMixins("gameplay.blocksAndItems",
                "gameplay.MixinBlockMudBricks",
                "gameplay.MixinBlockSetupVerticalLogs",
                "gameplay.MixinItemCustomBucketHoneyStack",
                "gameplay.MixinBlockBarrelDrop");
        Feature feature = ToggleRegistry.byKey("gameplay.blocksAndItems");
        Assert.assertEquals("Mud bricks check for water in rain, vertical log piles burn, "
                + "honey buckets no longer stack, and a firepit vessel drops at its drawn height.",
                feature.description());
    }

    @Test
    public void mudBricksCheckWaterWithoutRain() throws Exception {
        String text = readMixin("gameplay/MixinBlockMudBricks");
        Assert.assertTrue("the Mixin must target BlockMudBricks without remapping",
                text.contains("@Mixin(value = BlockMudBricks.class, remap = false)"));
        Assert.assertTrue("the vanilla updateTick override must remap",
                text.contains("@Overwrite(remap = true)"));
        Assert.assertTrue(text.contains(
                "public void updateTick(World world, int x, int y, int z, Random rand)"));
        Assert.assertTrue("the server check must wrap the water scan",
                text.contains("if (!world.isRemote)"));
        Assert.assertTrue("the neighbouring block must be read",
                text.contains("Block b = world.getBlock(x + i, y + j, z + k);"));
        Assert.assertTrue("only water must convert the bricks",
                text.contains("TFC_Core.isWater(b)"));
        Assert.assertTrue("the bricks must become their source dirt",
                text.contains("world.setBlock(x, y, z, sourceDirt,")
                        && text.contains("world.getBlockMetadata(x, y, z), 2);"));
        Assert.assertTrue("the converted dirt must be scheduled",
                text.contains("world.scheduleBlockUpdate(x, y, z, sourceDirt, 5);"));
        Assert.assertFalse("mud bricks must not depend on rain exposure",
                text.contains("isExposedToRain"));
    }

    @Test
    public void verticalLogPilesAreRegisteredAsFlammable() throws Exception {
        String text = readMixin("gameplay/MixinBlockSetupVerticalLogs");
        Assert.assertTrue("the Mixin must target BlockSetup without remapping",
                text.contains("@Mixin(value = BlockSetup.class, remap = false)"));
        Assert.assertTrue("the fire table must be extended after setup",
                text.contains("@Inject(method = \"setupFire\", at = @At(\"RETURN\"), "
                        + "remap = false, require = 1)"));
        for (String log : Arrays.asList(
                "TFCBlocks.stackedWoodVert", "TFCBlocks.stackedWoodVert2",
                "TFCBlocks.stackedWoodVert3")) {
            Assert.assertTrue(log + " must be registered as flammable",
                    text.contains("Blocks.fire.setFireInfo(" + log + ", 5, 5);"));
        }
    }

    @Test
    public void honeyBucketDisablesInheritedStacking() throws Exception {
        String text = readMixin("gameplay/MixinItemCustomBucketHoneyStack");
        Assert.assertTrue("the Mixin must target the honey bucket without remapping",
                text.contains("@Mixin(value = ItemCustomBucketHoney.class, remap = false)"));
        Assert.assertTrue("the mixin must sit in the ItemTerra hierarchy so reobf maps canStack",
                text.contains("extends ItemTerra"));
        Assert.assertTrue("the inherited canStack must be a plain override",
                text.contains("@Override\n    public boolean canStack() {\n        return false;\n    }"));
        Assert.assertFalse("canStack must not be an @Overwrite", text.contains("@Overwrite"));
    }

    @Test
    public void vesselDropUsesTheDrawnHeightAboveAFirepit() throws Exception {
        String text = readMixin("gameplay/MixinBlockBarrelDrop");
        Assert.assertTrue("the Mixin must target BlockBarrel without remapping",
                text.contains("@Mixin(value = BlockBarrel.class, remap = false)"));
        Assert.assertTrue("the vanilla pre-destroy override must be hooked",
                text.contains("method = \"onBlockPreDestroy\""));
        Assert.assertEquals("both EntityItem constructor calls must be modified",
                1, count(text, "@ModifyArg"));
        Assert.assertTrue("the modification must require both call sites",
                text.contains("require = 2"));
        Assert.assertTrue("the y argument is the third constructor argument",
                text.contains("index = 2"));
        Assert.assertTrue("the target must be the EntityItem constructor",
                text.contains("Lnet/minecraft/entity/item/EntityItem;<init>")
                        && text.contains("(Lnet/minecraft/world/World;DDD"
                                + "Lnet/minecraft/item/ItemStack;)V"));
        Assert.assertTrue("only the vessel may use the lowered drop",
                text.contains("(Block) (Object) this == TFCBlocks.vessel"));
        Assert.assertTrue("the vessel must sit on a firepit",
                text.contains("world.getBlock(x, y - 1, z) == TFCBlocks.firepit"));
        Assert.assertTrue("the drawn offset must be 0.85 blocks",
                text.contains("return dropY - 0.85D;"));
        Assert.assertTrue("the target method world local must be captured",
                text.contains("@Local(index = 1) World world"));
        for (int local : new int[] {2, 3, 4}) {
            Assert.assertTrue("target method local " + local + " must be captured",
                    text.contains("@Local(index = " + local + ") int "));
        }
    }

    @Test
    public void tooltipsOwnsTheClientAndCommonMixins() {
        assertFeatureMixins("gameplay.tooltips",
                "gameplay.client.MixinItemDrinkTooltip",
                "gameplay.MixinBlockBedTooHot",
                "gameplay.client.MixinItemTooltipLocalization",
                "gameplay.client.MixinItemCrucibleTooltipLocalization",
                "gameplay.client.MixinWAILADataLocalization");
        Feature feature = ToggleRegistry.byKey("gameplay.tooltips");
        Assert.assertEquals("Filled pottery jugs show the drink tooltip, beds use the correct too-hot message, "
                + "and stone, soil and alloy tooltips use the translated names.", feature.description());
    }

    @Test
    public void wdmlaWaterPlantTitleOwnsItsClientMixin() throws Exception {
        Feature feature = ToggleRegistry.byKey("gameplay.wdmlaWaterPlantTitle");
        Assert.assertNotNull("the WDMla water plant feature is not registered", feature);
        Assert.assertEquals("gameplay.wdmlaWaterPlantTitle owns the wrong Mixins",
                new LinkedHashSet<String>(Arrays.asList(
                        "com.eternal130.tfcpfix.mixins.late.MixinWDMlaWaterPlantTitle")),
                new LinkedHashSet<String>(feature.mixins()));
        Assert.assertEquals("gameplay", feature.category());
        Assert.assertEquals("WDMla names cattails and pond weed from the water above them "
                + "instead of showing the shared seagrass name.", feature.description());

        String json = new String(Files.readAllBytes(Paths.get("src/main/resources/mixins.tfcpfix.json")),
                StandardCharsets.UTF_8);
        Assert.assertFalse("the WDMla Mixin must not be listed in the early config",
                json.contains("MixinWDMlaWaterPlantTitle"));

        String late = new String(Files.readAllBytes(Paths.get("src/main/resources/mixins.tfcpfix.late.json")),
                StandardCharsets.UTF_8);
        Assert.assertTrue("the late config must use its own late mixin package",
                late.contains("\"package\": \"com.eternal130.tfcpfix.mixins.late\""));
        Assert.assertTrue("the late config must use the GTNH Mixin version",
                late.contains("\"minVersion\": \"0.8.3-GTNH\""));

        String loader = new String(Files.readAllBytes(Paths.get(
                "src/main/java/com/eternal130/tfcpfix/late/TFCPFixLateMixins.java")),
                StandardCharsets.UTF_8);
        Assert.assertTrue("the late loader must not live in the early mixin package",
                loader.contains("package com.eternal130.tfcpfix.late;"));
        Assert.assertTrue("the late loader must be found by GTNHMixins",
                loader.contains("@LateMixin"));
        Assert.assertTrue("the late loader must implement ILateMixinLoader",
                loader.contains("implements ILateMixinLoader"));
        Assert.assertTrue("the late loader must register the late config",
                loader.contains("return \"mixins.tfcpfix.late.json\";"));
        Assert.assertTrue("the late loader must only load when WDMla is present",
                loader.contains("loadedMods.contains(\"wdmla\")"));
        Assert.assertTrue("the late loader must honor the feature switch",
                loader.contains("FixConfig.isFeatureEnabled(\"gameplay.wdmlaWaterPlantTitle\")"));
        Assert.assertTrue("the late loader must name the WDMla title Mixin",
                loader.contains("\"MixinWDMlaWaterPlantTitle\""));

        String mixin = new String(Files.readAllBytes(Paths.get(
                "src/main/java/com/eternal130/tfcpfix/mixins/late/MixinWDMlaWaterPlantTitle.java")),
                StandardCharsets.UTF_8);
        Assert.assertTrue("the late Mixin must live in the late package",
                mixin.contains("package com.eternal130.tfcpfix.mixins.late;"));
        Assert.assertTrue("the Mixin must target WDMla's default block info provider",
                mixin.contains("@Mixin(targets = "
                        + "\"com.gtnewhorizons.wdmla.plugin.core.DefaultBlockInfoProvider\""));
        Assert.assertTrue("the redirect must target the block tooltip method",
                mixin.contains("appendTooltip(Lcom/gtnewhorizons/wdmla/api/ui/ITooltip;"
                        + "Lcom/gtnewhorizons/wdmla/api/accessor/BlockAccessor;)V"));
        Assert.assertTrue("the redirect must target the native title name call",
                mixin.contains("Lmcp/mobius/waila/overlay/DisplayUtil;"
                        + "itemDisplayNameShortFormatted(Lnet/minecraft/item/ItemStack;)Ljava/lang/String;"));
        Assert.assertTrue("the redirect must delegate to the client helper",
                mixin.contains("WDMlaWaterPlantTitle.displayName(stack)"));
        Assert.assertEquals("the redirect must require its single call site",
                1, count(mixin, "require = 1"));
        Assert.assertTrue("the redirect must not remap the WDMla names",
                mixin.contains("remap = false"));

        String client = readClient("WDMlaWaterPlantTitle");
        Assert.assertTrue("the helper must inspect the client's targeted block",
                client.contains("Minecraft.getMinecraft()")
                        && client.contains("objectMouseOver")
                        && client.contains("MovingObjectType.BLOCK"));
        Assert.assertTrue("the helper must only override the water plant block",
                client.contains("BlockWaterPlant")
                        && client.contains("TFCBlocks.waterPlant"));
        Assert.assertTrue("the helper must use TFC's fresh-water and air-above rules",
                client.contains("TFC_Core.isFreshWater")
                        && client.contains("isAirBlock")
                        && client.contains("WaterPlantTitle.languageKey"));
        Assert.assertTrue("the helper must use TFC's translated white title",
                client.contains("EnumChatFormatting.WHITE")
                        && client.contains("TFC_Core.translate"));
        Assert.assertTrue("the helper must preserve WDMla's original name for other blocks",
                client.contains("mcp.mobius.waila.overlay.DisplayUtil")
                        && client.contains("itemDisplayNameShortFormatted"));
        Assert.assertTrue("the helper must use WDMla's exact ray-trace target",
                client.contains("com.gtnewhorizons.wdmla.overlay.RayTracing"));
        Assert.assertFalse("the WDMla Mixin must not link WDMla types at class load",
                mixin.contains("import com.gtnewhorizons.wdmla"));
        Assert.assertFalse("the WDMla helper must not link WDMla types at class load",
                client.contains("import com.gtnewhorizons.wdmla"));
    }

    @Test
    public void healthGuiOwnsItsClientMixin() {
        assertFeatureMixins("gameplay.healthGui",
                "gameplay.client.MixinGuiHealth");
        Feature feature = ToggleRegistry.byKey("gameplay.healthGui");
        Assert.assertEquals("The health screen shows the actual fracture severity and treatment, "
                + "and piercing wounds show their own elapsed time.", feature.description());
    }

    @Test
    public void drinkTooltipMixinAddsOnlyThePotteryHelp() throws Exception {
        String text = readMixin("gameplay/client/MixinItemDrinkTooltip");
        Assert.assertTrue("the Mixin must target ItemDrink without remapping the mod class",
                text.contains("@Mixin(value = ItemDrink.class, remap = false)"));
        Assert.assertTrue("the pottery flag must be shadowed",
                text.contains("@Shadow") && text.contains("protected boolean pottery;"));
        Assert.assertTrue("the tooltip must be appended after the item information",
                text.contains("@Inject(method = \"addInformation\", at = @At(\"TAIL\"), "
                        + "remap = true, require = 1)"));
        Assert.assertTrue("shift must show the pottery help",
                text.contains("TFC_Core.showShiftInformation()")
                        && text.contains("TFC_Core.translate(\"gui.Help\")"));
        Assert.assertTrue("the drink instruction key is missing",
                text.contains("TFC_Core.translate(\"gui.Drink.Inst0\")"));
        Assert.assertTrue("the collapsed tooltip must show the help hint",
                text.contains("TFC_Core.translate(\"gui.ShowHelp\")"));
        Assert.assertEquals("only pottery drinks get the extra tooltip", 1,
                count(text, "if (pottery)"));
    }

    @Test
    public void bedTooHotMixinUsesTheExistingMessage() throws Exception {
        String text = readMixin("gameplay/MixinBlockBedTooHot");
        Assert.assertTrue("the Mixin must target BlockBed without remapping",
                text.contains("@Mixin(value = BlockBed.class, remap = false)"));
        Assert.assertTrue("the bed activation must be hooked",
                text.contains("method = \"onBlockActivated\""));
        Assert.assertTrue("the wrong key must be matched as a string constant",
                text.contains("@Constant(stringValue = \"tile.customBed.tooWarm\")"));
        Assert.assertTrue("the wrong key must become the existing hot key",
                text.contains("return \"tile.customBed.tooHot\";"));
        Assert.assertTrue("the constant replacement must remap the vanilla method",
                text.contains("remap = true") && text.contains("require = 1"));
    }

    @Test
    public void guiHealthMixinUsesTheRealWoundStats() throws Exception {
        String text = readMixin("gameplay/client/MixinGuiHealth");
        Assert.assertTrue("the Mixin must target the client health screen without remapping",
                text.contains("@Mixin(value = GuiHealth.class, remap = false)"));
        Assert.assertTrue("the foreground layer must be redirected",
                text.contains("method = \"drawGuiContainerForegroundLayer\""));
        Assert.assertTrue("the crush severity must be captured",
                text.contains("@Local(index = 9) int crushWoundSev"));
        Assert.assertTrue("the crush treatment must be captured",
                text.contains("@Local(index = 10) int crushWoundTreat"));
        String compact = text.replaceAll("\\s+", " ");
        Assert.assertTrue("the dynamic key must flow through TFC_Core.translate",
                compact.contains("TFC_Core.translate( \"gui.crushWoundLong\""
                        + " + crushWoundSev + \":\" + crushWoundTreat)"));
        Assert.assertFalse("the redirect must not return the raw translation key",
                compact.contains("return \"gui.crushWoundLong\""));
        Assert.assertTrue("the pierce timer must capture pierceWound",
                text.contains("@Local(index = 5) int pierceWound"));
        Assert.assertTrue("the pierce timer must not reuse slashWound",
                text.contains("StringUtils.ticksToElapsedTime(pierceWound)"));
    }

    @Test
    public void tooltipAndHealthMixinsAreSplitBySide() throws Exception {
        String json = new String(Files.readAllBytes(Paths.get("src/main/resources/mixins.tfcpfix.json")),
                StandardCharsets.UTF_8);
        int commonStart = json.indexOf("\"mixins\"");
        int commonEnd = json.indexOf(']', commonStart);
        String common = commonStart >= 0 && commonEnd > commonStart
                ? json.substring(commonStart, commonEnd) : "";
        int clientStart = json.indexOf("\"client\"");
        int clientEnd = json.indexOf(']', clientStart);
        String client = clientStart >= 0 && clientEnd > clientStart
                ? json.substring(clientStart, clientEnd) : "";

        for (String name : Arrays.asList("gameplay.client.MixinItemDrinkTooltip",
                "gameplay.client.MixinGuiHealth")) {
            Assert.assertFalse(name + " must not load on the server", common.contains(name));
            Assert.assertTrue(name + " is missing from the client list", client.contains(name));
        }
        Assert.assertTrue("the bed Mixin must be common",
                common.contains("gameplay.MixinBlockBedTooHot"));
        Assert.assertFalse("the bed Mixin must not be client-only",
                client.contains("gameplay.MixinBlockBedTooHot"));
    }

    @Test
    public void iconFilenamesOwnsItsClientMixinWithoutRequirements() throws Exception {
        assertFeatureMixins("assets.iconFilenames",
                "assets.client.MixinItemTerraIcons");
        Feature feature = ToggleRegistry.byKey("assets.iconFilenames");
        Assert.assertNotNull("the icon feature is not registered", feature);
        Assert.assertEquals("Coconut shell and solidified glass use the icon files already "
                + "present in TFC+ 0.89.1 without shipping textures.", feature.description());
        Assert.assertEquals("assets", feature.category());
        Assert.assertTrue("the icon feature must not require another feature",
                feature.requires().isEmpty());

        String json = new String(Files.readAllBytes(Paths.get("src/main/resources/mixins.tfcpfix.json")),
                StandardCharsets.UTF_8);
        int commonStart = json.indexOf("\"mixins\"");
        int commonEnd = json.indexOf(']', commonStart);
        int clientStart = json.indexOf("\"client\"");
        int clientEnd = json.indexOf(']', clientStart);
        Assert.assertFalse("the icon Mixin must not load on the server",
                commonEnd > commonStart
                        && json.substring(commonStart, commonEnd)
                                .contains("assets.client.MixinItemTerraIcons"));
        Assert.assertTrue("the icon Mixin is missing from the client list",
                clientEnd > clientStart
                        && json.substring(clientStart, clientEnd)
                                .contains("assets.client.MixinItemTerraIcons"));

        String mixin = readMixin("assets/client/MixinItemTerraIcons");
        Assert.assertTrue("the icon hook must be a redirect", mixin.contains("@Redirect"));
        Assert.assertTrue("the icon hook must target an invoke",
                mixin.contains("value = \"INVOKE\""));
    }

    @Test
    public void scrapCanvasesOwnTheLeatherMixinAndRequireSewingCanvas() throws Exception {
        assertFeatureMixins("assets.scrapCanvases",
                "assets.client.MixinItemLeatherScrapCanvas");
        Feature feature = ToggleRegistry.byKey("assets.scrapCanvases");
        Assert.assertNotNull("the scrap canvas feature is not registered", feature);
        Assert.assertEquals("Fur, bear fur and wolf fur scrap canvases reuse the matching material "
                + "canvas so tiny scraps can be stitched.", feature.description());
        Assert.assertEquals("assets", feature.category());
        Assert.assertEquals(Arrays.asList("gameplay.sewingCanvas"), feature.requires());

        String mixin = readMixin("assets/client/MixinItemLeatherScrapCanvas");
        Assert.assertTrue("the Mixin must target ItemLeather without remapping",
                mixin.contains("@Mixin(value = ItemLeather.class, remap = false)"));
        Assert.assertTrue("the hook must modify the constructor argument",
                mixin.contains("@ModifyArg"));
        Assert.assertTrue("the hook must target an invoke",
                mixin.contains("value = \"INVOKE\""));
        Assert.assertTrue("the hook must target the vanilla registerIcons override",
                mixin.contains("method = \"registerIcons\"")
                        && mixin.contains("remap = true"));
        Assert.assertTrue("the hook must target the material canvas constructor",
                mixin.contains("target = \"Lnet/minecraft/util/ResourceLocation;<init>"
                        + "(Ljava/lang/String;Ljava/lang/String;)V\""));
        Assert.assertTrue("the path is the second constructor argument",
                mixin.contains("index = 1"));
        Assert.assertTrue("the hook must use the shared redirect",
                mixin.contains("AssetRedirects.patternPath(path)"));
        Assert.assertTrue("the hook must require its single constructor call",
                mixin.contains("require = 1"));
        Assert.assertEquals("both the constructor target and the hook must remap",
                2, count(mixin.replaceAll("\\s+", " "), "remap = true"));
    }

    @Test
    public void scrapCanvasMixinIsClientOnly() throws Exception {
        String json = new String(Files.readAllBytes(Paths.get("src/main/resources/mixins.tfcpfix.json")),
                StandardCharsets.UTF_8);
        int commonStart = json.indexOf("\"mixins\"");
        int commonEnd = json.indexOf(']', commonStart);
        int clientStart = json.indexOf("\"client\"");
        int clientEnd = json.indexOf(']', clientStart);
        Assert.assertFalse("the scrap canvas Mixin must not load on the server",
                commonEnd > commonStart
                        && json.substring(commonStart, commonEnd)
                                .contains("assets.client.MixinItemLeatherScrapCanvas"));
        Assert.assertTrue("the scrap canvas Mixin is missing from the client list",
                clientEnd > clientStart
                        && json.substring(clientStart, clientEnd)
                                .contains("assets.client.MixinItemLeatherScrapCanvas"));
    }

    @Test
    public void clothingDepthOwnsItsClientMixin() {
        assertFeatureMixins("gameplay.clothingDepth",
                "gameplay.client.MixinRenderClothingDepth");
        Feature feature = ToggleRegistry.byKey("gameplay.clothingDepth");
        Assert.assertEquals("gameplay", feature.category());
        Assert.assertEquals("Clothing is drawn slightly behind armor so the two no longer z-fight.",
                feature.description());
    }

    @Test
    public void clothingDepthMixinUsesPolygonBitAndRestoresIt() throws Exception {
        String text = readMixin("gameplay/client/MixinRenderClothingDepth");
        Assert.assertTrue("the Mixin must target RenderClothing without remapping",
                text.contains("@Mixin(value = RenderClothing.class, remap = false)"));
        Assert.assertTrue("the float-before-renderer descriptor is missing",
                text.contains("doRender(Lnet/minecraft/entity/EntityLivingBase;"
                        + "Lnet/minecraft/item/ItemStack;F"
                        + "Lnet/minecraft/client/renderer/entity/RenderPlayer;"
                        + "[Lnet/minecraft/item/ItemStack;)V"));
        Assert.assertTrue("the polygon state must be saved",
                text.contains("GL11.glPushAttrib(GL11.GL_POLYGON_BIT)"));
        Assert.assertTrue("polygon offset fill must be enabled",
                text.contains("GL11.glEnable(GL11.GL_POLYGON_OFFSET_FILL)"));
        Assert.assertTrue("the clothing must be pushed away from the camera",
                text.contains("GL11.glPolygonOffset(1.0F, 1.0F)"));
        Assert.assertTrue("the polygon state must be restored",
                text.contains("GL11.glPopAttrib()"));
        Assert.assertTrue("the push must run at the head",
                text.contains("@At(\"HEAD\")"));
        Assert.assertTrue("the restore must run at the return",
                text.contains("@At(\"RETURN\")"));
        Assert.assertEquals("both injections must require their single site",
                2, count(text, "require = 1"));
        Assert.assertFalse("0x8000 is the hint bit, not the polygon bit",
                text.contains("0x8000"));
    }

    @Test
    public void clothingDepthMixinIsClientOnly() throws Exception {
        String json = new String(Files.readAllBytes(Paths.get("src/main/resources/mixins.tfcpfix.json")),
                StandardCharsets.UTF_8);
        int commonStart = json.indexOf("\"mixins\"");
        int commonEnd = json.indexOf(']', commonStart);
        int clientStart = json.indexOf("\"client\"");
        int clientEnd = json.indexOf(']', clientStart);
        Assert.assertFalse("the clothing depth Mixin must not load on the server",
                commonEnd > commonStart
                        && json.substring(commonStart, commonEnd)
                                .contains("gameplay.client.MixinRenderClothingDepth"));
        Assert.assertTrue("the clothing depth Mixin is missing from the client list",
                clientEnd > clientStart
                        && json.substring(clientStart, clientEnd)
                                .contains("gameplay.client.MixinRenderClothingDepth"));
    }

    @Test
    public void inventoryAvatarLightingOwnsItsTwoClientMixins() {
        assertFeatureMixins("gameplay.inventoryAvatarLighting",
                "gameplay.client.MixinGuiInventoryTFCAvatar",
                "gameplay.client.MixinPlayerRenderHandlerLighting");
        Feature feature = ToggleRegistry.byKey("gameplay.inventoryAvatarLighting");
        Assert.assertEquals("gameplay", feature.category());
        Assert.assertEquals("The inventory avatar is fully lit at night and restores its "
                + "lightmap and cull state afterwards.", feature.description());
    }

    @Test
    public void avatarLightingMixinRestoresTheLightmap() throws Exception {
        String text = readMixin("gameplay/client/MixinGuiInventoryTFCAvatar");
        Assert.assertTrue("the Mixin must target GuiInventoryTFC without remapping",
                text.contains("@Mixin(value = GuiInventoryTFC.class, remap = false)"));
        Assert.assertTrue("the static avatar descriptor is missing",
                text.contains("drawPlayerModel(IIIFFLnet/minecraft/entity/EntityLivingBase;)V"));
        Assert.assertTrue("the previous X brightness must be read",
                text.contains("OpenGlHelper.lastBrightnessX"));
        Assert.assertTrue("the previous Y brightness must be read",
                text.contains("OpenGlHelper.lastBrightnessY"));
        Assert.assertTrue("the avatar must be lit at full brightness",
                text.contains("OpenGlHelper.setLightmapTextureCoords("
                        + "OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);"));
        Assert.assertTrue("the X brightness must be saved",
                text.contains("tfcpfix$lastBrightnessX"));
        Assert.assertTrue("the Y brightness must be saved",
                text.contains("tfcpfix$lastBrightnessY"));
        Assert.assertTrue("the brightening must run at the head",
                text.contains("@At(\"HEAD\")"));
        Assert.assertTrue("the lightmap must be restored at the return",
                text.contains("@At(\"RETURN\")"));
        Assert.assertEquals("both injections must require their single site",
                2, count(text, "require = 1"));
    }

    @Test
    public void avatarLightingTargetsTheRealDrawPlayerModelDescriptor() throws Exception {
        InputStream stream = ClassLoader.getSystemResourceAsStream(
                "com/dunk/tfc/GUI/GuiInventoryTFC.class");
        Assert.assertNotNull("TFC+ GuiInventoryTFC.class is missing from the test classpath; "
                + "the avatar descriptor cannot be validated", stream);
        final Set<String> descriptors = new LinkedHashSet<String>();
        try {
            new ClassReader(stream).accept(new ClassVisitor(Opcodes.ASM5) {
                @Override
                public MethodVisitor visitMethod(int access, String name, String descriptor,
                        String signature, String[] exceptions) {
                    if ("drawPlayerModel".equals(name)) {
                        descriptors.add(descriptor);
                    }
                    return null;
                }
            }, ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
        } finally {
            stream.close();
        }
        Assert.assertEquals("GuiInventoryTFC must declare exactly one drawPlayerModel overload",
                1, descriptors.size());
        String descriptor = descriptors.iterator().next();
        Assert.assertEquals("GuiInventoryTFC.drawPlayerModel changed; update the avatar Mixin",
                "(IIIFFLnet/minecraft/entity/EntityLivingBase;)V", descriptor);
        String text = readMixin("gameplay/client/MixinGuiInventoryTFCAvatar");
        Assert.assertTrue("the avatar Mixin does not target drawPlayerModel" + descriptor,
                text.contains("drawPlayerModel" + descriptor));
    }

    @Test
    public void playerRenderHandlerLightingUsesStandardLightingAndRestoresCull() throws Exception {
        String text = readMixin("gameplay/client/MixinPlayerRenderHandlerLighting");
        Assert.assertTrue("the Mixin must target PlayerRenderHandler without remapping",
                text.contains("@Mixin(value = PlayerRenderHandler.class, remap = false)"));
        Assert.assertTrue("the render tick handler is missing",
                text.contains("method = \"onPlayerRenderTickPost\""));
        Assert.assertTrue("standard item lighting must be enabled",
                text.contains("RenderHelper.enableStandardItemLighting()"));
        Assert.assertTrue("the first enable must anchor the lighting",
                text.contains("target = \"Lorg/lwjgl/opengl/GL11;glEnable(I)V\""));
        Assert.assertTrue("the lighting anchor must select the first enable",
                text.contains("ordinal = 0"));
        Assert.assertTrue("the second disable must anchor the cull restore",
                text.contains("target = \"Lorg/lwjgl/opengl/GL11;glDisable(I)V\""));
        Assert.assertTrue("the cull anchor must select the second disable",
                text.contains("ordinal = 1"));
        Assert.assertTrue("cull face must be restored",
                text.contains("GL11.glEnable(GL11.GL_CULL_FACE)"));
        Assert.assertEquals("both injections must require their single site",
                2, count(text, "require = 1"));
    }

    @Test
    public void avatarLightingMixinsAreClientOnly() throws Exception {
        String json = new String(Files.readAllBytes(Paths.get("src/main/resources/mixins.tfcpfix.json")),
                StandardCharsets.UTF_8);
        int commonStart = json.indexOf("\"mixins\"");
        int commonEnd = json.indexOf(']', commonStart);
        int clientStart = json.indexOf("\"client\"");
        int clientEnd = json.indexOf(']', clientStart);
        for (String name : Arrays.asList("gameplay.client.MixinGuiInventoryTFCAvatar",
                "gameplay.client.MixinPlayerRenderHandlerLighting")) {
            Assert.assertFalse(name + " must not load on the server",
                    commonEnd > commonStart
                            && json.substring(commonStart, commonEnd).contains(name));
            Assert.assertTrue(name + " is missing from the client list",
                    clientEnd > clientStart
                            && json.substring(clientStart, clientEnd).contains(name));
        }
    }

    @Test
    public void playerRenderMatrixOwnsItsClientMixin() {
        assertFeatureMixins("gameplay.playerRenderMatrix",
                "gameplay.client.MixinPlayerRenderHandlerMatrix");
        Feature feature = ToggleRegistry.byKey("gameplay.playerRenderMatrix");
        Assert.assertEquals("gameplay", feature.category());
        Assert.assertEquals("Clothing shoes and armor boots undo their model raise separately "
                + "so third-person ground items stay visible.", feature.description());
    }

    @Test
    public void playerRenderMatrixUndoesShoesAndBootsSeparately() throws Exception {
        String text = readMixin("gameplay/client/MixinPlayerRenderHandlerMatrix");
        Assert.assertTrue("the Mixin must target PlayerRenderHandler without remapping",
                text.contains("@Mixin(value = PlayerRenderHandler.class, remap = false)"));
        Assert.assertTrue("the render tick handler is missing",
                text.contains("method = \"onPlayerRenderTickPost\""));
        Assert.assertTrue("the shoes raise is not modified through an argument",
                text.contains("@ModifyArg"));
        Assert.assertTrue("the shoes translate call is not targeted",
                text.contains("target = \"Lorg/lwjgl/opengl/GL11;glTranslatef(FFF)V\""));
        Assert.assertTrue("the shoes undo must select the sixth translate",
                text.contains("ordinal = 5"));
        Assert.assertTrue("the shoes undo must replace the Y argument",
                text.contains("index = 1"));
        Assert.assertTrue("the shoes undo must lower by half a pixel",
                text.contains("return -0.5F / 16F;"));
        Assert.assertTrue("the sleep check is not targeted",
                text.contains("target = \"Lnet/minecraft/entity/player/EntityPlayer;isPlayerSleeping()Z\""));
        Assert.assertTrue("the armor boot undo must select the third sleep check",
                text.contains("ordinal = 2"));
        Assert.assertTrue("the render event is missing",
                text.contains("RenderPlayerEvent.Post e"));
        Assert.assertTrue("the armor boots must be checked",
                text.contains("e.entityPlayer.getCurrentArmor(0) != null"));
        Assert.assertTrue("the sneaking guard is missing",
                text.contains("!e.entityPlayer.isSneaking()"));
        Assert.assertTrue("the armor boots must be lowered by half a pixel",
                text.contains("GL11.glTranslatef(0, -0.5F / 16F, 0);"));
        Assert.assertEquals("both injections must require their single site",
                2, count(text, "require = 1"));
    }

    @Test
    public void playerRenderMatrixMixinIsClientOnly() throws Exception {
        String json = new String(Files.readAllBytes(Paths.get("src/main/resources/mixins.tfcpfix.json")),
                StandardCharsets.UTF_8);
        int commonStart = json.indexOf("\"mixins\"");
        int commonEnd = json.indexOf(']', commonStart);
        int clientStart = json.indexOf("\"client\"");
        int clientEnd = json.indexOf(']', clientStart);
        Assert.assertFalse("the player render matrix Mixin must not load on the server",
                commonEnd > commonStart
                        && json.substring(commonStart, commonEnd)
                                .contains("gameplay.client.MixinPlayerRenderHandlerMatrix"));
        Assert.assertTrue("the player render matrix Mixin is missing from the client list",
                clientEnd > clientStart
                        && json.substring(clientStart, clientEnd)
                                .contains("gameplay.client.MixinPlayerRenderHandlerMatrix"));
    }

    @Test
    public void ownLanguageKeysExistInBothLanguages() throws Exception {
        for (String lang : Arrays.asList("en_US", "zh_CN")) {
            Path source = Paths.get("src/main/resources/assets/tfcpfix/lang/" + lang + ".lang");
            Assert.assertTrue(source + " is missing", Files.exists(source));
            String text = new String(Files.readAllBytes(source), StandardCharsets.UTF_8);
            for (String key : Arrays.asList("gui.Straw.Inst0=", "gui.Drink.Inst0=")) {
                Assert.assertTrue(lang + " is missing " + key, text.contains(key));
            }
        }
        String english = new String(Files.readAllBytes(Paths.get(
                "src/main/resources/assets/tfcpfix/lang/en_US.lang")), StandardCharsets.UTF_8);
        Assert.assertTrue("the straw instruction is not the requested text",
                english.contains("gui.Straw.Inst0=\u00a7bRight Click \u00a77"
                        + "with 5 in a stack to weave."));
        Assert.assertTrue("the drink instruction is not the requested text",
                english.contains("gui.Drink.Inst0=\u00a7bRight Click \u00a77to drink."));

        String chinese = new String(Files.readAllBytes(Paths.get(
                "src/main/resources/assets/tfcpfix/lang/zh_CN.lang")), StandardCharsets.UTF_8);
        Assert.assertTrue("the Chinese straw instruction is missing",
                chinese.contains("gui.Straw.Inst0=\u81f3\u5c11\u624b\u63015\u4e2a"
                        + "\u00a7b\u53f3\u51fb\u00a77\u6765\u7f16\u7ec7"));
        Assert.assertTrue("the Chinese drink instruction is missing",
                chinese.contains("gui.Drink.Inst0=\u00a7b\u53f3\u51fb\u00a77\u996e\u7528"));
    }

    @Test
    public void climateTableMixinAndFeature() throws Exception {
        Feature feature = ToggleRegistry.byKey("performance.climateTable");
        Assert.assertNotNull("performance.climateTable is not registered", feature);
        Assert.assertEquals("performance", feature.category());
        Assert.assertEquals(Arrays.asList("performance.climate"), feature.requires());
        assertFeatureMixins("performance.climateTable",
                "performance.MixinTFC_ClimateGrassTable");
        String mixin = readMixin("performance/MixinTFC_ClimateGrassTable");
        Assert.assertTrue(mixin.contains("@Mixin(value = TFC_Climate.class, remap = false)"));
        Assert.assertTrue(mixin.contains("@ModifyConstant"));
        Assert.assertTrue(mixin.contains("method = \"<clinit>\""));
        Assert.assertTrue(mixin.contains("intValue = 256"));
        Assert.assertTrue(mixin.contains("intValue = 32"));
        Assert.assertTrue(mixin.contains("@Overwrite(remap = false)"));
        Assert.assertTrue(mixin.contains("initCache"));
        Assert.assertTrue(mixin.contains("ClimateLookupTables.fill"));
        Assert.assertFalse("the mixin must not touch the removed grass table",
                mixin.contains("PRECALC_GRASS_VARIATION"));
        String colors = new String(Files.readAllBytes(Paths.get(
                "src/main/java/com/eternal130/tfcpfix/client/ClimateColors.java")),
                StandardCharsets.UTF_8);
        Assert.assertTrue("grassColor must use GrassVariation.three",
                colors.contains("GrassVariation.three("));
        Assert.assertFalse("grassColor must not read the old table",
                colors.contains("tfcpfix$getPrecalcGrassVariation"));
    }

    @Test
    public void worldGenDataCacheMixinAndFeature() throws Exception {
        Feature feature = ToggleRegistry.byKey("performance.worldGen");
        Assert.assertNotNull("performance.worldGen is not registered", feature);
        Assert.assertTrue(feature.mixins().contains(
                "com.eternal130.tfcpfix.mixin.performance.MixinWorldCacheManagerAccess"));
        Assert.assertTrue(feature.mixins().contains(
                "com.eternal130.tfcpfix.mixin.performance.MixinTFC_ClimateWorldGen"));
        String access = readMixin("performance/MixinWorldCacheManagerAccess");
        Assert.assertTrue(access.contains("@Accessor(\"regionCache\")"));
        Assert.assertTrue(access.contains("@Accessor(\"rainfallCache\")"));
        String climate = readMixin("performance/MixinTFC_ClimateWorldGen");
        Assert.assertTrue(climate.contains("@Overwrite(remap = false)"));
        Assert.assertTrue(climate.contains("getRegionLayer"));
        Assert.assertTrue(climate.contains("getRainfall"));
        Assert.assertTrue(climate.contains("WorldGenCaches.regionLayer"));
        Assert.assertTrue(climate.contains("WorldGenCaches.rainfallLayer"));
        Assert.assertTrue(climate.contains("getAdjustRainfall"));
        Assert.assertTrue(climate.contains("world.isRemote"));
        String caches = readCore("WorldGenCaches");
        Assert.assertTrue(caches.contains("ThreadLocal"));
        Assert.assertTrue(caches.contains("getDataLayerAt"));
        Assert.assertTrue(caches.contains("getDataCacheBlock"));
    }

    @Test
    public void mountainGenLayersAvoidDeadWork() throws Exception {
        Feature feature = ToggleRegistry.byKey("performance.worldGen");
        Assert.assertTrue(feature.mixins().contains(
                "com.eternal130.tfcpfix.mixin.performance.MixinGenLayerMountainsInit"));
        Assert.assertTrue(feature.mixins().contains(
                "com.eternal130.tfcpfix.mixin.performance.MixinGenLayerMountainRange"));
        String init = readMixin("performance/MixinGenLayerMountainsInit");
        Assert.assertTrue(init.contains("@Mixin(value = GenLayerMountainsInitTFC.class, remap = false)"));
        Assert.assertTrue(init.contains("@Overwrite(remap = true)"));
        Assert.assertTrue(init.contains("getInts"));
        Assert.assertTrue(init.contains("Arrays.fill"));
        Assert.assertTrue(init.contains("3"));
        Assert.assertFalse("mountains init must not call the unused parent layer",
                init.contains("parent.getInts"));
        Assert.assertFalse("the mapped parent field accessor must not return",
                feature.mixins().contains(
                        "com.eternal130.tfcpfix.mixin.performance.MixinGenLayerTFCAccess"));
        String range = readMixin("performance/MixinGenLayerMountainRange");
        Assert.assertTrue(range.contains("@Overwrite(remap = true)"));
        Assert.assertTrue(range.contains("GenLayerMountainRangeTFC"));
        Assert.assertTrue(range.contains("TFC_Climate.getRegionLayer"));
        Assert.assertTrue(range.contains("calcWidth"));
        Assert.assertTrue(range.contains("parentCache2"));
        Assert.assertTrue(range.contains("@Inject(method = \"<init>\""));
        Assert.assertTrue(range.contains("tfcpfix$parentLayer"));
        Assert.assertFalse("mountain range must not cast to a removed field accessor",
                range.contains("MixinGenLayerTFCAccess"));
        Assert.assertFalse("the inherited parent field cannot be shadowed on the subclass",
                range.contains("@Shadow"));
    }

    @Test
    public void looseRocksCoreSampleScansLoadedChunks() throws Exception {
        Feature feature = ToggleRegistry.byKey("performance.worldGen");
        Assert.assertTrue(feature.mixins().contains(
                "com.eternal130.tfcpfix.mixin.performance.MixinWorldGenLooseRocks"));
        String source = readMixin("performance/MixinWorldGenLooseRocks");
        Assert.assertTrue(source.contains("@Mixin(value = WorldGenLooseRocks.class, remap = false)"));
        Assert.assertTrue(source.contains("@Overwrite(remap = false)"));
        Assert.assertTrue(source.contains("getCoreSample"));
        Assert.assertTrue(source.contains("chunkExists"));
        Assert.assertTrue(source.contains("getChunkFromChunkCoords"));
        Assert.assertTrue(source.contains("chunk.getBlock"));
        Assert.assertTrue(source.contains("chunk.getBlockMetadata"));
        Assert.assertTrue(source.contains("y >= 0 && y < 256"));
        Assert.assertTrue(source.contains("damageOffset"));
        Assert.assertTrue(source.contains("m != 14 && m != 15"));
        Assert.assertTrue(source.contains("world.rand.nextInt(coreSampleStacks.size())"));
        Assert.assertFalse("the core sample scan must not call blockExists per cell",
                source.contains("world.blockExists("));
    }

    @Test
    public void lowHalfUsesRockColumnFill() throws Exception {
        Feature feature = ToggleRegistry.byKey("performance.worldGen");
        Assert.assertTrue(feature.mixins().contains(
                "com.eternal130.tfcpfix.mixin.performance.MixinTFCChunkProviderGenerateFastLow"));
        String source = readMixin("performance/MixinTFCChunkProviderGenerateFastLow");
        Assert.assertTrue(source.contains("@Mixin(value = TFCChunkProviderGenerate.class, remap = false)"));
        Assert.assertTrue(source.contains("@Overwrite(remap = false)"));
        Assert.assertTrue(source.contains("replaceBlocksForBiomeLow"));
        Assert.assertTrue(source.contains("RockColumnFill.fillColumn"));
        Assert.assertTrue(source.contains("base + 128"));
        Assert.assertTrue(source.contains("saltWaterStationary"));
        Assert.assertTrue(source.contains("isBeachBiome"));
        Assert.assertTrue(source.contains("isOceanicBiome"));
        Assert.assertTrue(source.contains("getBioTemperature"));
        Assert.assertTrue(source.contains("getTypeForSand"));
        Assert.assertTrue(source.contains("getSoilMeta"));
        String core = readCore("RockColumnFill");
        Assert.assertTrue(core.contains("nextInt(3)"));
        Assert.assertTrue(core.contains("Arrays.fill"));
        Assert.assertTrue(core.contains("metaBig[base + 126] = 0"));
        Assert.assertTrue(core.contains("layers[126] == BEDROCK"));
        Assert.assertTrue(core.contains("bioTemperature"));
        Assert.assertTrue(Files.exists(Paths.get(
                "src/test/java/com/eternal130/tfcpfix/core/RockColumnFillTest.java")));
    }

    @Test
    public void highHalfReusesRainAndHeightTemperature() throws Exception {
        Feature feature = ToggleRegistry.byKey("performance.worldGen");
        Assert.assertTrue(feature.mixins().contains(
                "com.eternal130.tfcpfix.mixin.performance.MixinTFCChunkProviderGenerateFastHigh"));
        String source = readMixin("performance/MixinTFCChunkProviderGenerateFastHigh");
        Assert.assertTrue(source.contains("@Mixin(value = TFCChunkProviderGenerate.class, remap = false)"));
        Assert.assertTrue(source.contains("replaceBlocksForBiomeHigh"));
        Assert.assertTrue(source.contains("@Inject"));
        Assert.assertTrue(source.contains("@At(\"HEAD\")"));
        Assert.assertTrue(source.contains("@Redirect"));
        Assert.assertTrue(source.contains("ordinal = 0"));
        Assert.assertTrue(source.contains("ordinal = 1"));
        Assert.assertTrue(source.contains("getRainfall"));
        Assert.assertTrue(source.contains("adjustHeightToTemp"));
        Assert.assertTrue(source.contains("HeightTemperature.adjust"));
        Assert.assertTrue(source.contains("getBioTemperature"));
        Assert.assertTrue(source.contains("Y_FACTOR_CACHE"));
        Assert.assertTrue(source.contains("float[256]"));
    }

    @Test
    public void solidMeshingCullsHiddenStandardBlocks() throws Exception {
        Feature feature = ToggleRegistry.byKey("performance.solidMeshing");
        Assert.assertNotNull("performance.solidMeshing is not registered", feature);
        Assert.assertTrue(feature.mixins().contains(
                "com.eternal130.tfcpfix.mixin.performance.client.MixinRenderBlocksSolidCull"));
        String mixin = readMixin("performance/client/MixinRenderBlocksSolidCull");
        Assert.assertTrue(mixin.contains("@Mixin(RenderBlocks.class)"));
        Assert.assertTrue(mixin.contains("renderStandardBlock"));
        Assert.assertTrue(mixin.contains("@Inject"));
        Assert.assertTrue(mixin.contains("@At(\"HEAD\")"));
        Assert.assertTrue(mixin.contains("cancellable = true"));
        Assert.assertTrue(mixin.contains("SolidMeshing.isHiddenSolidCube"));
        Assert.assertTrue(mixin.contains("CallbackInfoReturnable<Boolean>"));
        Assert.assertTrue(mixin.contains("require = 1"));
        String helper = readClient("SolidMeshing");
        Assert.assertTrue(helper.contains("renderAllFaces"));
        Assert.assertTrue(helper.contains("getLightValue() == 0"));
        Assert.assertTrue(helper.contains("isOpaqueCube()"));
        Assert.assertTrue(helper.contains("renderAsNormalBlock()"));
        Assert.assertEquals(6, count(helper, "shouldSideBeRendered"));
        String json = new String(Files.readAllBytes(Paths.get("src/main/resources/mixins.tfcpfix.json")),
                StandardCharsets.UTF_8);
        int commonStart = json.indexOf("\"mixins\"");
        int commonEnd = json.indexOf(']', commonStart);
        int clientStart = json.indexOf("\"client\"");
        int clientEnd = json.indexOf(']', clientStart);
        Assert.assertFalse("solid meshing mixin must not load on the server",
                commonEnd > commonStart && json.substring(commonStart, commonEnd)
                        .contains("performance.client.MixinRenderBlocksSolidCull"));
        Assert.assertTrue("solid meshing mixin missing from the client list",
                clientEnd > clientStart && json.substring(clientStart, clientEnd)
                        .contains("performance.client.MixinRenderBlocksSolidCull"));
    }

    @Test
    public void worldRendererSkipsEnclosedOpaqueSections() throws Exception {
        Feature feature = ToggleRegistry.byKey("performance.solidMeshing");
        Assert.assertTrue(feature.mixins().contains(
                "com.eternal130.tfcpfix.mixin.performance.client.MixinWorldRendererSolidSections"));
        String source = readMixin("performance/client/MixinWorldRendererSolidSections");
        Assert.assertTrue(source.contains("@Mixin(WorldRenderer.class)"));
        Assert.assertTrue(source.contains("updateRenderer"));
        Assert.assertTrue(source.contains("@Inject"));
        Assert.assertTrue(source.contains("@At(\"HEAD\")"));
        Assert.assertTrue(source.contains("cancellable = true"));
        Assert.assertTrue(source.contains("SolidSectionRules.isEligible"));
        Assert.assertTrue(source.contains("SolidSectionRules.isPlayerInside"));
        Assert.assertTrue(source.contains("SolidSectionRules.isSolidSection"));
        Assert.assertTrue(source.contains("SolidSectionRules.areNeighborsSolid"));
        Assert.assertTrue(source.contains("SectionCubeAccess"));
        Assert.assertTrue(source.contains("getChunkFromChunkCoords"));
        Assert.assertTrue(source.contains("getBlockStorageArray"));
        Assert.assertTrue(source.contains("tileEntityRenderers"));
        Assert.assertTrue(source.contains("renderViewEntity"));
        Assert.assertTrue(source.contains("skipRenderPass"));
        Assert.assertTrue(source.contains("isInitialized"));
        Assert.assertTrue(source.contains("chunksUpdated"));
        Assert.assertTrue(source.contains("Chunk.isLit"));
        Assert.assertTrue(source.contains("require = 1"));
        String access = readClient("SectionCubeAccess");
        Assert.assertTrue(access.contains("SolidSectionRules.isAllowedSolidCube"));
        Assert.assertTrue(access.contains("BlockOre"));
        Assert.assertTrue(access.contains("getBlock("));
        Assert.assertTrue(access.contains("getBlockMetadata("));
        String rules = readClient("SolidSectionRules");
        Assert.assertTrue(rules.contains("isEligible"));
        Assert.assertTrue(rules.contains("isPlayerInside"));
        Assert.assertTrue(rules.contains("isSolidSection"));
        Assert.assertTrue(rules.contains("areNeighborsSolid"));
        String json = new String(Files.readAllBytes(Paths.get("src/main/resources/mixins.tfcpfix.json")),
                StandardCharsets.UTF_8);
        int commonStart = json.indexOf("\"mixins\"");
        int commonEnd = json.indexOf(']', commonStart);
        int clientStart = json.indexOf("\"client\"");
        int clientEnd = json.indexOf(']', clientStart);
        Assert.assertFalse("solid section mixin must not load on the server",
                commonEnd > commonStart && json.substring(commonStart, commonEnd)
                        .contains("performance.client.MixinWorldRendererSolidSections"));
        Assert.assertTrue("solid section mixin missing from the client list",
                clientEnd > clientStart && json.substring(clientStart, clientEnd)
                        .contains("performance.client.MixinWorldRendererSolidSections"));
    }

    @Test
    public void sluiceWaterFeatureIsWired() throws Exception {
        assertFeatureMixins("gameplay.sluiceWater",
                "gameplay.client.MixinBlockSluiceWater",
                "gameplay.client.MixinTFC_CoreRenderSluice");
        Feature feature = ToggleRegistry.byKey("gameplay.sluiceWater");
        Assert.assertEquals("gameplay", feature.category());
        Assert.assertTrue(feature.description().toLowerCase().contains("sluice"));
        Assert.assertTrue(feature.description().toLowerCase().contains("water"));

        String block = readMixin("gameplay/client/MixinBlockSluiceWater");
        Assert.assertTrue(block.contains("getRenderBlockPass"));
        Assert.assertTrue(block.contains("canRenderInPass"));
        Assert.assertTrue(block.contains("woodSupportH"));
        Assert.assertTrue(block.contains("colorMultiplier"));
        Assert.assertTrue(block.contains("16777215"));
        Assert.assertTrue(block.contains("getIcon"));
        Assert.assertTrue(block.contains("remap = true"));
        Assert.assertTrue(block.contains("@Inject"));

        String render = readMixin("gameplay/client/MixinTFC_CoreRenderSluice");
        Assert.assertTrue(render.contains("renderSluice"));
        Assert.assertTrue(render.contains("SluiceWaterRenderer.render"));

        String json = new String(Files.readAllBytes(Paths.get("src/main/resources/mixins.tfcpfix.json")),
                StandardCharsets.UTF_8);
        int commonStart = json.indexOf("\"mixins\"");
        int commonEnd = json.indexOf(']', commonStart);
        int clientStart = json.indexOf("\"client\"");
        int clientEnd = json.indexOf(']', clientStart);
        for (String name : Arrays.asList("gameplay.client.MixinBlockSluiceWater",
                "gameplay.client.MixinTFC_CoreRenderSluice")) {
            Assert.assertFalse(name + " must not load on the server",
                    commonEnd > commonStart
                            && json.substring(commonStart, commonEnd).contains(name));
            Assert.assertTrue(name + " is missing from the client list",
                    clientEnd > clientStart
                            && json.substring(clientStart, clientEnd).contains(name));
        }
    }

    @Test
    public void mangroveRootWaterFeatureIsWired() throws Exception {
        assertFeatureMixins("gameplay.mangroveRootWater",
                "gameplay.client.MixinRenderVectorStructureWater",
                "gameplay.client.MixinBlockMangroveRootWaterloggedPass");
        Feature feature = ToggleRegistry.byKey("gameplay.mangroveRootWater");
        Assert.assertEquals("gameplay", feature.category());
        Assert.assertTrue(feature.description().toLowerCase().contains("mangrove"));
        Assert.assertTrue(feature.description().toLowerCase().contains("water"));

        String render = readMixin("gameplay/client/MixinRenderVectorStructureWater");
        Assert.assertTrue(render.contains("@Redirect"));
        Assert.assertTrue(render.contains("renderBlockLiquid"));
        Assert.assertTrue(render.contains("WaterMaterialCompat.begin"));
        Assert.assertTrue(render.contains("WaterMaterialCompat.end"));
        Assert.assertTrue(render.contains("TFCBlocks.saltWater"));

        String pass = readMixin("gameplay/client/MixinBlockMangroveRootWaterloggedPass");
        Assert.assertTrue(pass.contains("extends BlockMangroveRoot"));
        Assert.assertTrue(pass.contains("getRenderBlockPass"));
        Assert.assertTrue(pass.contains("return 1"));

        String json = new String(Files.readAllBytes(Paths.get("src/main/resources/mixins.tfcpfix.json")),
                StandardCharsets.UTF_8);
        int commonStart = json.indexOf("\"mixins\"");
        int commonEnd = json.indexOf(']', commonStart);
        int clientStart = json.indexOf("\"client\"");
        int clientEnd = json.indexOf(']', clientStart);
        for (String name : Arrays.asList("gameplay.client.MixinRenderVectorStructureWater",
                "gameplay.client.MixinBlockMangroveRootWaterloggedPass")) {
            Assert.assertFalse(name + " must not load on the server",
                    commonEnd > commonStart
                            && json.substring(commonStart, commonEnd).contains(name));
            Assert.assertTrue(name + " is missing from the client list",
                    clientEnd > clientStart
                            && json.substring(clientStart, clientEnd).contains(name));
        }
    }

    private static void assertFeatureMixins(String key, String... relativeNames) {
        Feature feature = ToggleRegistry.byKey(key);
        Assert.assertNotNull(key + " is not registered", feature);
        Set<String> expected = new LinkedHashSet<String>();
        for (String name : relativeNames) {
            expected.add("com.eternal130.tfcpfix.mixin." + name);
        }
        Assert.assertEquals(key + " owns the wrong Mixins", expected,
                new LinkedHashSet<String>(feature.mixins()));
    }

    private static String readCore(String name) throws Exception {
        Path source = Paths.get("src/main/java/com/eternal130/tfcpfix/core/" + name + ".java");
        Assert.assertTrue(source + " is missing", Files.exists(source));
        return new String(Files.readAllBytes(source), StandardCharsets.UTF_8);
    }

    private static String readMixin(String relativeName) throws Exception {
        Path source = Paths.get("src/main/java/com/eternal130/tfcpfix/mixin/"
                + relativeName + ".java");
        Assert.assertTrue(source + " is missing", Files.exists(source));
        return new String(Files.readAllBytes(source), StandardCharsets.UTF_8);
    }

    private static String readGameplay(String name) throws Exception {
        Path source = Paths.get("src/main/java/com/eternal130/tfcpfix/gameplay/" + name + ".java");
        Assert.assertTrue(source + " is missing", Files.exists(source));
        return new String(Files.readAllBytes(source), StandardCharsets.UTF_8);
    }

    private static int count(String text, String needle) {
        int count = 0;
        int index = text.indexOf(needle);
        while (index >= 0) {
            count++;
            index = text.indexOf(needle, index + needle.length());
        }
        return count;
    }

    private static String readClient(String name) throws Exception {
        Path source = Paths.get("src/main/java/com/eternal130/tfcpfix/client/" + name + ".java");
        Assert.assertTrue(source + " is missing", Files.exists(source));
        return new String(Files.readAllBytes(source), StandardCharsets.UTF_8);
    }
}
