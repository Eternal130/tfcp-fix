package com.eternal130.tfcpfix.config;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The addon's fixed feature table. Every Mixin declared in the mixin
 * configuration belongs to exactly one feature here. The class uses only the
 * Java standard library so it can be read before Minecraft classes exist.
 */
public final class ToggleRegistry {
    private static final String MIXIN_PACKAGE = "com.eternal130.tfcpfix.mixin.";

    private static final List<String> CATEGORIES = Collections.unmodifiableList(
            Arrays.asList("crash", "performance", "gameplay", "assets"));

    private static final List<Feature> FEATURES;
    private static final Map<String, Feature> BY_KEY;
    private static final Map<String, Feature> BY_MIXIN;

    static {
        List<Feature> features = new ArrayList<Feature>();
        features.add(Feature.of("crash.deathDrops", "crash",
                "Dropped items no longer create ghost copies on the client, so death drops appear once.",
                mixin("crash.MixinItemCreateEntity")));
        features.add(Feature.of("crash.clothingSlot", "crash",
                "Clearing a clothing slot no longer leaves a copy of the clothing on the server, "
                        + "and creative-inventory clothing clicks stay in sync with the server.",
                mixin("crash.MixinInventoryPlayerTFC"), mixin("crash.client.MixinGuiContainerCreativeTFC")));
        features.add(Feature.of("crash.kilnRecursion", "crash",
                "Beehive kilns with fewer than 16 logs no longer recurse and crash.",
                mixin("crash.MixinBlockLogPile"), mixin("crash.MixinTELogPile")));
        features.add(Feature.of("crash.kilnRailcraft", "crash",
                "Beehive kilns accept Railcraft hidden heat blocks as fire positions.",
                mixin("crash.MixinTFC_Core")));
        features.add(Feature.of("crash.roofStone", "crash",
                "Stone under a roof no longer crashes the renderer and shows the correct icon.",
                mixin("crash.MixinBlockStone"), mixin("crash.client.MixinRenderRoof"),
                mixin("crash.client.MixinRenderBlocksWithRotation")));
        features.add(Feature.of("crash.stairTileEntity", "crash",
                "Stairs with a missing or wrong tile entity no longer throw class-cast or null-pointer errors.",
                mixin("crash.MixinBlockStair"), mixin("crash.client.MixinTFC_CoreRender")));
        features.add(Feature.of("crash.partialTileEntity", "crash",
                "Partial blocks with a wrong tile entity no longer throw class-cast errors from fire checks.",
                mixin("crash.MixinBlockPartial")));
        features.add(Feature.of("crash.slabChiselTileEntity", "crash",
                "Slab chisel conversion checks the tile entity type before casting.",
                mixin("crash.MixinChiselMode_Slab")));
        features.add(Feature.of("crash.stairChiselTileEntity", "crash",
                "Stair chisel conversion checks the tile entity type before casting.",
                mixin("crash.MixinChiselMode_Stair")));
        features.add(Feature.of("crash.detailedSelection", "crash",
                "The carved voxel is stored on the detailed block's tile entity instead of a shared global.",
                mixin("crash.MixinTEDetailed"), mixin("crash.MixinBlockDetailed")));
        features.add(Feature.of("crash.detailedStairs", "crash",
                "Detailed chisel mode can convert stairs into detailed blocks with the same shape.",
                mixin("crash.MixinChiselMode_DetailedStairs")));
        features.add(Feature.of("crash.roadClick", "crash",
                "Roads no longer swallow right-clicks with non-block items such as straw.",
                mixin("crash.MixinBlockRoad")));
        features.add(Feature.of("crash.knappingWindow", "crash",
                "Knapping and special-crafting windows no longer crash when no crafting type is set.",
                mixin("crash.client.MixinGuiKnapping"), mixin("crash.MixinContainerSpecialCrafting")));
        features.add(Feature.of("crash.mangroveRoot", "crash",
                "Harvesting a mangrove root with no stored structure no longer throws a null-pointer exception.",
                mixin("crash.MixinBlockMangroveRoot")));
        features.add(Feature.of("crash.climateCacheRace", "crash",
                "The bio-temperature cache is safe to read from rendering and map threads.",
                mixin("crash.MixinTFC_Climate")));
        features.add(Feature.of("crash.supportBeamDrop", "crash",
                "Horizontal support beams drop the same wood type that was placed.",
                mixin("crash.MixinBlockWoodSupport")));
        features.add(Feature.of("crash.mobSpawning", "crash",
                "Hostile mobs spawn normally in valid spawn areas.",
                mixin("crash.MixinTFCChunkProviderGenerate")));
        features.add(Feature.of("crash.foodPrep", "crash",
                "Zero-weight or invalid food-preparation stacks are cleared instead of blocking the slot.",
                mixin("crash.MixinTEFoodPrep")));
        features.add(Feature.of("crash.alcoholDeath", "crash",
                "Partial drinks count the sips actually consumed, so a sip of a strong spirit "
                        + "no longer applies the whole bottle.",
                mixin("crash.MixinItemAlcohol"), mixin("crash.MixinItemDrinkAccess"),
                mixin("crash.MixinItemDrinkSips"), mixin("crash.MixinItemSetupDrinkParts")));
        features.add(Feature.of("crash.pickBlock", "crash",
                "Creative middle-click pick block selects the correct hotbar slot.",
                mixin("crash.client.MixinMinecraftPickBlock")));
        features.add(Feature.of("crash.shaderDetailed", "crash",
                "Detailed blocks and stairs render normally when a shader pack is active.",
                mixin("crash.client.MixinRenderDetailedShaders"),
                mixin("crash.client.MixinTFC_CoreRenderShaders")));
        features.add(Feature.of("crash.grassFlip", "crash",
                "Grass and dry grass no longer flip permanently under leaf litter or below freezing.",
                mixin("crash.MixinBlockGrass")));
        features.add(Feature.of("performance.climate", "performance",
                "Column-cached grass and leaf colours with thread-safe climate caches.",
                mixin("performance.MixinDataCache"),
                mixin("performance.MixinTFC_ClimateAccess"),
                mixin("performance.MixinTFC_ClimateMaps"),
                mixin("performance.MixinTFC_CoreMaps"),
                mixin("performance.MixinWeatherManager"),
                mixin("performance.client.MixinClientProxyClimate"),
                mixin("performance.client.MixinTFC_ClimateColors"),
                mixin("performance.client.MixinTFC_ClimateForget")));
        features.add(new Feature("performance.climateTable", "performance",
                "Computes the grass colour variation bytes on demand instead of allocating and filling the large static table at startup.",
                new String[] {"performance.climate"},
                new String[] {mixin("performance.MixinTFC_ClimateGrassTable")}));
        features.add(Feature.of("performance.renderRotationState", "performance",
                "Keeps the rotated-renderer state independent per render thread.",
                mixin("performance.client.MixinRenderBlocksWithRotationState"),
                mixin("performance.client.MixinRenderBranchRotation"),
                mixin("performance.client.MixinRenderLeafLitterRotation"),
                mixin("performance.client.MixinRenderUndergrowthRotation")));
        features.add(new Feature("performance.threadSafeFoliage", "performance",
                "Leaf, branch, grass, leaf-litter and undergrowth renderers can run on Angelica worker threads.",
                new String[] {"performance.climate"},
                new String[] {
                        mixin("performance.client.MixinClientProxyFoliageRenderers"),
                        mixin("performance.client.MixinRenderBranchGL"),
                        mixin("performance.client.MixinRenderUndergrowthGL"),
                        mixin("performance.client.MixinRenderBlocksWithRotationGL")}));
        features.add(Feature.of("performance.leafFaceCullingFast", "performance",
                "Fast graphics skips leaf faces that are hidden by the same opaque leaf block.",
                mixin("performance.client.MixinBlockCustomLeavesCull"),
                mixin("performance.client.MixinBlockFruitLeavesCull")));
        features.add(Feature.of("performance.leafColorJitter", "performance",
                "Fancy leaf colour variation uses a hash instead of allocating two Random objects per lookup.",
                mixin("performance.client.MixinBlockCustomLeavesColor")));
        features.add(Feature.of("performance.branchFaceCulling", "performance",
                "Branch ends covered by their source block or by a matching thicker branch no longer draw.",
                mixin("performance.client.MixinRenderBlocksWithRotationFaces"),
                mixin("performance.client.MixinRenderBranchFaces"),
                mixin("performance.client.MixinBlockBranchCull")));
        features.add(Feature.of("performance.mossDirections", "performance",
                "Moss direction vectors are cached per thread and rotation.",
                mixin("performance.client.MixinRenderBranchMoss")));
        features.add(Feature.of("performance.branchBakeAllocations", "performance",
                "Branch baking computes the trunk distance once and stops printing the unhandled-direction message.",
                mixin("performance.client.MixinRenderBranchBake")));
        features.add(Feature.of("performance.detailedRendering", "performance",
                "Detailed blocks and stairs use per-thread light caches and hidden-face culling.",
                mixin("performance.client.MixinClientProxyDetailedRenderers")));
        features.add(Feature.of("performance.detailedRayTrace", "performance",
                "Detailed-block ray traces skip voxels the line cannot touch.",
                mixin("performance.MixinCollisionRayTraceDetailed")));
        features.add(Feature.of("performance.detailedCollision", "performance",
                "Detailed-block collision merges solid voxels into larger boxes.",
                mixin("performance.MixinBlockDetailedCollision")));
        features.add(Feature.of("performance.woodConstruct", "performance",
                "Wood constructs render only visible plank faces and cache their collision boxes.",
                mixin("performance.MixinTEWoodConstruct"),
                mixin("performance.MixinBlockWoodConstructCollision"),
                mixin("performance.client.MixinBlockWoodConstructRendering"),
                mixin("performance.client.MixinClientProxyWoodConstruct")));
        features.add(Feature.of("performance.logPile", "performance",
                "Log piles show the correct wood type, cull hidden faces and do not write block metadata while rendering.",
                mixin("performance.client.MixinBlockStackedLogHoriz"),
                mixin("performance.client.MixinClientProxyLogPile")));
        features.add(Feature.of("performance.roadRenderCulling", "performance",
                "Road layers draw only the faces that neighbouring roads, the layer above or the ground do not cover.",
                mixin("performance.client.MixinBlockRoadCull"),
                mixin("performance.client.MixinRenderRoadCull")));
        features.add(Feature.of("performance.roadTileEntity", "performance",
                "Road tile entities do not tick and omit default material fields when saved. "
                        + "Keep it enabled after a world has saved compact road data.",
                mixin("performance.MixinTERoadTick")));
        features.add(Feature.of("performance.roadSync", "performance",
                "Road edits use a short per-block update window, and watching players receive one compact packet per road chunk.",
                mixin("performance.MixinTERoadSync"),
                mixin("performance.MixinBlockRoadPlacement"),
                mixin("performance.MixinBlockRoadSync"),
                mixin("performance.MixinItemCustomShovelRoadSync"),
                mixin("performance.MixinItemTrowelRoadSync")));
        features.add(Feature.of("performance.tesrLighting", "performance",
                "Quern and bellows TESRs use the world lightmap and proper face shading instead of leaked GL state.",
                mixin("performance.client.MixinTESRQuern"),
                mixin("performance.client.MixinTESRBellows")));
        features.add(Feature.of("performance.itemRendererMatrix", "performance",
                "Item renderers no longer pop a matrix they never pushed when the icon is missing.",
                mixin("performance.client.MixinCompositeBowItemRenderer"),
                mixin("performance.client.MixinKnifeItemRenderer"),
                mixin("performance.client.MixinPaddleItemRenderer"),
                mixin("performance.client.MixinPoleItemRenderer"),
                mixin("performance.client.MixinSextantItemRenderer"),
                mixin("performance.client.MixinSlingItemRenderer")));
        features.add(Feature.of("performance.renderStateCull", "performance",
                "Plank and roof highlights restore face culling after drawing.",
                mixin("performance.client.MixinPlankHighlightCull"),
                mixin("performance.client.MixinRenderRoofCull")));
        features.add(Feature.of("performance.clothingRescale", "performance",
                "Clothing rendering restores normal rescaling after drawing.",
                mixin("performance.client.MixinRenderClothingRescale")));
        features.add(Feature.of("performance.coracleLighting", "performance",
                "The coracle TESR restores lighting after drawing.",
                mixin("performance.client.MixinTESRCoracleLighting")));
        features.add(Feature.of("performance.worldGen", "performance",
                "Speeds up mountain biome layers, region and rainfall cache lookups, loose-rock scans, "
                        + "rock-layer fill and high-half climate lookups without changing generated blocks.",
                mixin("performance.MixinWorldCacheManagerAccess"),
                mixin("performance.MixinTFC_ClimateWorldGen"),
                mixin("performance.MixinGenLayerMountainsInit"),
                mixin("performance.MixinGenLayerMountainRange"),
                mixin("performance.MixinWorldGenLooseRocks"),
                mixin("performance.MixinTFCChunkProviderGenerateFastLow"),
                mixin("performance.MixinTFCChunkProviderGenerateFastHigh")));
        features.add(Feature.of("performance.solidMeshing", "performance",
                "Skips hidden solid standard blocks and fully enclosed opaque sections during client chunk meshing.",
                mixin("performance.client.MixinRenderBlocksSolidCull"),
                mixin("performance.client.MixinWorldRendererSolidSections")));
        features.add(Feature.of("performance.renderAllFacesCompat", "performance",
                "Preserves all-faces requests through TFC renderer wrappers so layer-filtered previews such as GuideNH render hidden-layer faces.",
                mixin("performance.client.MixinRenderBlocksWithRotationAllFaces"),
                mixin("performance.client.MixinRenderBlocksFixUVAllFaces")));
        features.add(Feature.of("gameplay.sewingRepairs", "gameplay",
                "Sewing repair recipes are registered once and include sleeveless shirts and leather clothing with the correct materials.",
                mixin("gameplay.MixinRecipesSewingRepairs"),
                mixin("gameplay.MixinClothingManagerRepairs"),
                mixin("gameplay.MixinRecipesClothingRecipes")));
        features.add(Feature.of("gameplay.sewingGui", "gameplay",
                "Sewing no longer crashes on missing recipes or broken needles, and the canvas guides update while stitching.",
                mixin("gameplay.MixinContainerSewing"),
                mixin("gameplay.client.MixinGuiSewing")));
        features.add(Feature.of("gameplay.leatherScraps", "gameplay",
                "Cutting leather clothing and bags returns the correct scraps, and the duplicate bag pattern no longer crafts boot soles.",
                mixin("gameplay.MixinRecipesLeatherScraps"),
                mixin("gameplay.MixinCraftingHandlerScraps")));
        features.add(Feature.of("gameplay.sewingCanvas", "gameplay",
                "Indexed-color clothing canvases load with correct transparency so leather, fur and hide patchwork is usable.",
                mixin("gameplay.client.MixinTFC_TexturesCanvas")));
        features.add(Feature.of("gameplay.metalUnits", "gameplay",
                "Metal units, molds and smashing use the correct counts, including hot-full molds.",
                mixin("gameplay.MixinItemPotteryMoldBase"),
                mixin("gameplay.MixinItemPotteryBase"),
                mixin("gameplay.MixinItemPotterySheetMold"),
                mixin("gameplay.MixinItemPotteryBlowpipe"),
                mixin("gameplay.MixinItemPotterySmallVessel"),
                mixin("gameplay.MixinContainerMold"),
                mixin("gameplay.MixinContainerLiquidVessel"),
                mixin("gameplay.MixinSlotLiquidVessel"),
                mixin("gameplay.MixinTECrucible"),
                mixin("gameplay.MixinItemMeltedMetal")));
        features.add(Feature.of("gameplay.crucibleHeat", "gameplay",
                "A crucible without a forge cools to ambient temperature, "
                        + "and cold metal blocks and scraps no longer melt before their melting point.",
                mixin("gameplay.MixinTECrucibleHeat")));
        features.add(Feature.of("gameplay.ceramicBuckets", "gameplay",
                "Ceramic buckets smash on landing, stack as normal empty buckets and carry milk freshness.",
                mixin("gameplay.MixinItemCustomBucket"),
                mixin("gameplay.MixinItemCustomBucketMilk"),
                mixin("gameplay.MixinItemCustomBucketHoney"),
                mixin("gameplay.MixinItemPlasterBucket"),
                mixin("gameplay.MixinRecipesKilnBucket"),
                mixin("gameplay.MixinTEBarrelMilk"),
                mixin("gameplay.MixinEntityItemTFC")));
        features.add(Feature.of("gameplay.liquidContainers", "gameplay",
                "Freshwater refills, cross-world drink limits and lamp draining use the actual amounts.",
                mixin("gameplay.MixinPlayerInteractHandler"),
                mixin("gameplay.MixinTEBarrelDrain"),
                mixin("gameplay.MixinItemDrinkFreshwater")));
        features.add(Feature.of("gameplay.snow", "gameplay",
                "Yew leaves collect snow, falling branch snow stops at water, tent blocks stay snow-free, "
                        + "snow rises beside branches and loose items, and yew canopies block hostile spawns.",
                mixin("gameplay.MixinBlockCustomSnow"),
                mixin("gameplay.MixinEntityCreeperCanopySpawn"),
                mixin("gameplay.MixinEntitySkeletonCanopySpawn"),
                mixin("gameplay.MixinEntitySpiderCanopySpawn"),
                mixin("gameplay.MixinEntityZombieCanopySpawn")));
        features.add(Feature.of("gameplay.fuelMaterials", "gameplay",
                "Oak and ash use their correct fuel profiles, newer trees use equivalent profiles, "
                        + "mangrove makes tannin, and invalid fuel tastes fall back safely.",
                mixin("gameplay.MixinTFC_CoreFuel"),
                mixin("gameplay.MixinEnumFuelMaterial"),
                mixin("gameplay.MixinTEBarrelTannin")));
        features.add(Feature.of("gameplay.cropTemperature", "gameplay",
                "Crop growth uses the absolute world day for daily temperature "
                        + "instead of repeating the first year's weather.",
                mixin("gameplay.MixinTECropTemperature")));
        features.add(Feature.of("gameplay.branchRegrowth", "gameplay",
                "Branches at negative Z coordinates grow leaves again, "
                        + "and leaf sounds use a non-negative time slot.",
                mixin("gameplay.MixinBlockBranchRegrowth"),
                mixin("gameplay.MixinBlockCustomLeavesSound")));
        features.add(Feature.of("gameplay.sling", "gameplay",
                "Slings no longer stack, and the last shot clears a broken sling from the held slot.",
                mixin("gameplay.MixinItemSling")));
        features.add(Feature.of("gameplay.foodWeight", "gameplay",
                "Sugarcane used in sandwiches and salads loses the weight it adds to the meal.",
                mixin("gameplay.MixinTEFoodPrepWeight")));
        features.add(Feature.of("gameplay.animalFixes", "gameplay",
                "Fish stay after chunk generation, bears use their rolled sex for size and strength, "
                        + "and tethered animals drop their lead on death.",
                mixin("gameplay.MixinEntityFishDespawn"),
                mixin("gameplay.MixinEntityBearDimorphism"),
                mixin("gameplay.MixinEntityLivingLeash")));
        features.add(Feature.of("gameplay.armorDurability", "gameplay",
                "Cactus and berry-bush damage uses TFC armor durability instead of bypassing it.",
                mixin("gameplay.MixinEntityDamageArmorDT")));
        features.add(Feature.of("gameplay.roadSpeed", "gameplay",
                "The road speed probe reads the block actually underfoot, so roads on sand keep their speed bonus.",
                mixin("gameplay.MixinEntityLivingRoadProbe")));
        features.add(Feature.of("gameplay.teepeeSuffocation", "gameplay",
                "Tents are not normal cubes, so animals inside no longer take suffocation damage.",
                mixin("gameplay.MixinBlockTeepee")));
        features.add(Feature.of("gameplay.craftingFixes", "gameplay",
                "Eggs cannot be cut with a knife, quern shift-clicking no longer duplicates output, "
                        + "malting rejects underweight inputs, and pewter sheets make trapdoors.",
                mixin("gameplay.MixinRecipesKnifeEgg"),
                mixin("gameplay.MixinRecipesPewterTrapdoor"),
                mixin("gameplay.MixinContainerQuernShift"),
                mixin("gameplay.MixinBarrelFireRecipeWeight")));
        features.add(Feature.of("gameplay.blocksAndItems", "gameplay",
                "Mud bricks check for water in rain, vertical log piles burn, "
                        + "honey buckets no longer stack, and a firepit vessel drops at its drawn height.",
                mixin("gameplay.MixinBlockMudBricks"),
                mixin("gameplay.MixinBlockSetupVerticalLogs"),
                mixin("gameplay.MixinItemCustomBucketHoneyStack"),
                mixin("gameplay.MixinBlockBarrelDrop")));
        features.add(Feature.of("gameplay.tooltips", "gameplay",
                "Filled pottery jugs show the drink tooltip, beds use the correct too-hot message, "
                        + "and stone, soil and alloy tooltips use the translated names.",
                mixin("gameplay.client.MixinItemDrinkTooltip"),
                mixin("gameplay.MixinBlockBedTooHot"),
                mixin("gameplay.client.MixinItemTooltipLocalization"),
                mixin("gameplay.client.MixinItemCrucibleTooltipLocalization"),
                mixin("gameplay.client.MixinWAILADataLocalization")));
        features.add(Feature.of("gameplay.wdmlaWaterPlantTitle", "gameplay",
                "WDMla names cattails and pond weed from the water above them "
                        + "instead of showing the shared seagrass name.",
                "com.eternal130.tfcpfix.mixins.late.MixinWDMlaWaterPlantTitle"));
        features.add(Feature.of("gameplay.creativeHotbar", "gameplay",
                "In the creative inventory player tab, the hidden crafting slots no longer "
                        + "overlap the first five hotbar slots, so every hotbar slot keeps its "
                        + "normal highlight and tooltip.",
                mixin("gameplay.client.MixinGuiContainerCreativeTFCHotbar")));
        features.add(Feature.of("gameplay.healthGui", "gameplay",
                "The health screen shows the actual fracture severity and treatment, "
                        + "and piercing wounds show their own elapsed time.",
                mixin("gameplay.client.MixinGuiHealth")));
        features.add(Feature.of("gameplay.clothingDepth", "gameplay",
                "Clothing is drawn slightly behind armor so the two no longer z-fight.",
                mixin("gameplay.client.MixinRenderClothingDepth")));
        features.add(Feature.of("gameplay.inventoryAvatarLighting", "gameplay",
                "The inventory avatar is fully lit at night and restores its lightmap "
                        + "and cull state afterwards.",
                mixin("gameplay.client.MixinGuiInventoryTFCAvatar"),
                mixin("gameplay.client.MixinPlayerRenderHandlerLighting")));
        features.add(Feature.of("gameplay.playerRenderMatrix", "gameplay",
                "Clothing shoes and armor boots undo their model raise separately so "
                        + "third-person ground items stay visible.",
                mixin("gameplay.client.MixinPlayerRenderHandlerMatrix")));
        features.add(Feature.of("gameplay.sluiceWater", "gameplay",
                "Flowing sluices draw a continuous translucent water film with visible wood grain "
                        + "and ripples, and use the shader water material under Angelica/Iris shaders.",
                mixin("gameplay.client.MixinBlockSluiceWater"),
                mixin("gameplay.client.MixinTFC_CoreRenderSluice")));
        features.add(Feature.of("gameplay.mangroveRootWater", "gameplay",
                "Water rendered by waterlogged mangrove roots uses the shader water material like "
                        + "surrounding salt water when Angelica/Iris shaders are active.",
                mixin("gameplay.client.MixinRenderVectorStructureWater"),
                mixin("gameplay.client.MixinBlockMangroveRootWaterloggedPass")));
        features.add(Feature.of("assets.iconFilenames", "assets",
                "Coconut shell and solidified glass use the icon files already present in "
                        + "TFC+ 0.89.1 without shipping textures.",
                mixin("assets.client.MixinItemTerraIcons")));
        features.add(new Feature("assets.scrapCanvases", "assets",
                "Fur, bear fur and wolf fur scrap canvases reuse the matching material canvas "
                        + "so tiny scraps can be stitched.",
                new String[] {"gameplay.sewingCanvas"},
                new String[] {mixin("assets.client.MixinItemLeatherScrapCanvas")}));
        FEATURES = Collections.unmodifiableList(features);

        Map<String, Feature> byKey = new LinkedHashMap<String, Feature>();
        Map<String, Feature> byMixin = new LinkedHashMap<String, Feature>();
        for (Feature feature : FEATURES) {
            byKey.put(feature.key(), feature);
            for (String mixin : feature.mixins()) {
                byMixin.put(mixin, feature);
            }
        }
        BY_KEY = Collections.unmodifiableMap(byKey);
        BY_MIXIN = Collections.unmodifiableMap(byMixin);
    }

    private ToggleRegistry() {}

    /**
     * All features in registry order: {@code crash}, {@code performance},
     * {@code gameplay}, then {@code assets}.
     */
    public static List<Feature> all() {
        return FEATURES;
    }

    /**
     * Looks up a feature by its key, or returns null when the key is unknown.
     */
    public static Feature byKey(String key) {
        return BY_KEY.get(key);
    }

    /**
     * Looks up the feature owning a fully qualified Mixin class name, or
     * returns null when the Mixin is not registered.
     */
    public static Feature forMixin(String fullyQualifiedMixinName) {
        return BY_MIXIN.get(fullyQualifiedMixinName);
    }

    public static List<String> categories() {
        return CATEGORIES;
    }

    private static String mixin(String relativeName) {
        return MIXIN_PACKAGE + relativeName;
    }
}
