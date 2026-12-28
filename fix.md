# TFCP Fix

Crash, stability, data-loss, gameplay, performance and resource fixes for TerraFirmaCraft+ 0.89.1.

## Fixes

- Dropped item stacks no longer create ghost copies on the client, so death drops and mob drops appear once.
- Moving clothing out of a clothing slot now clears the slot on the server, so the item no longer reappears after relogging. Shift-clicking clothing from the creative inventory's player tab is replayed on the server, so the main inventory no longer keeps a second copy.
- In the creative inventory player tab, the hidden crafting slots no longer overlap the first five hotbar slots, so all nine hotbar slots keep their normal highlight and tooltip.
- Stone, soil, mud and alloy item tooltips use the translated language keys instead of hard-coded English names; with WAILA installed, the soil body uses the same keys.
- Lighting a beehive kiln with fewer than 16 logs, or digging out the block under a lit kiln, no longer causes unbounded recursion and a crash.
- Railcraft hidden heat blocks are accepted by beehive kilns when Railcraft is installed.
- Stone under a roof no longer crashes the client renderer, and the stone shows its correct icon.
- Stairs with a missing or wrong tile entity no longer cause class-cast or null-pointer errors in collision, fire, spawning and rendering checks.
- Detailed-block carving uses the selection stored on the tile entity, so the carved voxel matches the clicked voxel even when nearby entities update blocks.
- Detailed chisel mode can convert stairs into detailed blocks with the same shape, without using durability.
- Right-clicking a road while holding straw now opens the knapping GUI instead of an empty window.
- Knapping and special-crafting GUIs no longer fail when no crafting type is set.
- Axe harvesting a mangrove root no longer throws a null-pointer exception when the root has no stored structure.
- The bio-temperature cache is safe to read from multiple threads, preventing rare null-pointer crashes.
- Breaking a support beam now drops the same wood type that was placed.
- Hostile mobs spawn normally again in valid spawn areas.
- Zero-weight or negative-size items in food-preparation slots are cleared instead of blocking the slot and duplicating bowls.
- Partial drinks count the sips actually consumed, so a sip of a strong spirit no longer applies the whole bottle's alcohol and cannot kill the player alone. A full drink of a very strong spirit is capped to a safe number of sips and leaves the rest in the bottle. (`crash.alcoholDeath`)
- Creative middle-click pick block now selects the correct hotbar slot, so the picked block can be placed immediately.
- Detailed blocks and stairs render normally when a shader pack is active instead of appearing black.
- Grass under leaf litter no longer flips between grass and dirt, and dry grass stays dry while the temperature is at or below freezing.
- Log piles render every log with the correct wood type and no longer write block metadata while rendering. (`performance.logPile`)
- Roads draw only the layer faces that can be seen, and road tile entities no longer tick or write their default material fields. (`performance.roadRenderCulling`, `performance.roadTileEntity`)
- Approaching players receive one compact road packet per chunk instead of one update per road block, edits use a short per-block window, and a directly placed road block gets its default material. (`performance.roadSync`)
- Quern and bellows use the world lightmap and proper face shading instead of leaking GL state between renderers. (`performance.tesrLighting`)
- Plank and roof highlights, clothing and the coracle restore the GL state they change, and the item renderers no longer pop a matrix they never pushed when an icon is missing. (`performance.itemRendererMatrix`, `performance.renderStateCull`, `performance.clothingRescale`, `performance.coracleLighting`)

## Gameplay

The feature key is shown in parentheses after each item. All gameplay features are enabled by default and can be switched off individually in `config/tfcpfix.properties`.

- (`gameplay.sewingRepairs`) Sewing repair recipes are registered once and include sleeveless shirts and leather clothing with the correct materials.
- (`gameplay.sewingGui`) Sewing no longer crashes on missing recipes or broken needles, and the canvas guides update while stitching.
- (`gameplay.leatherScraps`) Cutting leather clothing and bags returns the correct scraps, and the duplicate bag pattern no longer crafts boot soles.
- (`gameplay.sewingCanvas`) Indexed-colour clothing canvases load with correct transparency so leather, fur and hide patchwork is usable.
- (`gameplay.metalUnits`) Metal units, molds and smashing use the correct counts, including hot-full molds.
- (`gameplay.crucibleHeat`) A crucible without a forge cools to ambient temperature, and cold metal blocks and scraps no longer melt before their melting point. This feature is independent of `gameplay.metalUnits`; disabling `gameplay.metalUnits` does not disable the heat fix.
- (`gameplay.ceramicBuckets`) Ceramic buckets smash on landing, stack as normal empty buckets and carry milk freshness.
- (`gameplay.liquidContainers`) Freshwater refills, cross-world drink limits and lamp draining use the actual amounts.
- (`gameplay.snow`) Yew leaves collect snow, falling branch snow stops at water, tent blocks stay snow-free, snow rises beside branches and loose items, and yew canopies block hostile spawns.
- (`gameplay.fuelMaterials`) Oak and ash use their correct fuel profiles, newer trees use equivalent profiles, mangrove makes tannin, and invalid fuel tastes fall back safely.
- (`gameplay.cropTemperature`) Crop growth uses the absolute world day for daily temperature instead of repeating the first year's weather.
- (`gameplay.branchRegrowth`) Branches at negative Z coordinates grow leaves again, and leaf sounds use a non-negative time slot.
- (`gameplay.sling`) Slings no longer stack, and the last shot clears a broken sling from the held slot.
- (`gameplay.foodWeight`) Sugarcane used in sandwiches and salads loses the weight it adds to the meal.
- (`gameplay.animalFixes`) Fish stay after chunk generation, bears use their rolled sex for size and strength, and tethered animals drop their lead on death.
- (`gameplay.armorDurability`) Cactus and berry-bush damage uses TFC armor durability instead of bypassing it.
- (`gameplay.roadSpeed`) The road speed probe reads the block actually underfoot, so roads on sand keep their speed bonus.
- (`gameplay.teepeeSuffocation`) Tents are not normal cubes, so animals inside no longer take suffocation damage.
- (`gameplay.craftingFixes`) Eggs cannot be cut with a knife, quern shift-clicking no longer duplicates output, malting rejects underweight inputs, and pewter sheets make trapdoors.
- (`gameplay.blocksAndItems`) Mud bricks check for water in rain, vertical log piles burn, honey buckets no longer stack, and a firepit vessel drops at its drawn height.
- (`gameplay.tooltips`) Filled pottery jugs show the drink tooltip, beds use the correct too-hot message, stone/soil/alloy item tooltips use the translated names, and the optional WAILA soil body uses the same translated stone names. This controls the jug, bed and tooltip-localization code; the straw help comes from always-loaded language keys and remains when the feature is disabled.
- (`gameplay.wdmlaWaterPlantTitle`) With WDMla installed, cattails and pond weed show their own names from the water above them instead of the shared seagrass name.
- (`gameplay.healthGui`) The health screen shows the actual fracture severity and treatment, and piercing wounds show their own elapsed time.
- (`gameplay.clothingDepth`) Clothing is drawn slightly behind armor so the two no longer z-fight.
- (`gameplay.inventoryAvatarLighting`) The inventory avatar is fully lit at night and its lightmap/cull state is restored afterwards.
- (`gameplay.playerRenderMatrix`) Clothing shoes and armor boots undo their model raise separately so third-person ground items stay visible.
- (`gameplay.sluiceWater`) Flowing sluices draw a continuous translucent sloping water film with the underlying wood texture and animated flow ripples visible; with Angelica/Iris shaders the film uses the same water material as TFC water. The wood is no longer tinted green.
- (`gameplay.mangroveRootWater`) Water rendered by waterlogged mangrove roots uses the same water shader material as surrounding TFC salt water when Angelica/Iris shaders are active, without changing the root structure or non-shader rendering.

## Performance

All optimizations are enabled by default and can be switched off individually in `config/tfcpfix.properties`. The feature key is shown in parentheses after each item.

- (`performance.climate`) Grass and leaf colours are cached per column, and the climate caches are safe to read from rendering and map threads.
- (`performance.renderRotationState`) The rotated block renderer keeps its scratch state per render thread, so several chunks can be meshed at once without overwriting each other.
- (`performance.threadSafeFoliage`) Leaf, fruit-leaf, grass, branch, leaf-litter and undergrowth renderers can run on Angelica worker threads. This feature requires `performance.climate`.
- (`performance.leafFaceCullingFast`) Fast graphics skips leaf faces that are hidden by the same opaque leaf block.
- (`performance.leafColorJitter`) Fancy leaf colour variation uses a hash instead of allocating two random generators per lookup.
- (`performance.branchFaceCulling`) Branch ends covered by their source block or by a matching thicker branch no longer draw.
- (`performance.mossDirections`) Moss direction vectors are cached per thread and rotation.
- (`performance.branchBakeAllocations`) Branch baking computes the trunk distance once and stops printing the unhandled-direction message.
- (`performance.detailedRayTrace`) Detailed-block ray traces skip voxels the line cannot touch.
- (`performance.detailedCollision`) Detailed-block collision merges solid voxels into larger boxes.
- (`performance.detailedRendering`) Detailed blocks and stairs use per-thread light caches and hidden-face culling. Slabs deliberately stay on the original TFC+ renderer: Angelica's worker-thread block view cannot resolve the rock texture behind an ore slab safely.
- (`performance.woodConstruct`) Wood constructs render only visible plank faces and cache their collision boxes.
- (`performance.logPile`) Log piles show the correct wood type, cull hidden faces and do not write block metadata while rendering.
- (`performance.roadRenderCulling`) Roads draw only the faces of each dirt, gravel, mortar and stone layer that neighbouring roads, the layer above or the ground do not cover. A finished internal stone layer keeps only its top face, so large road networks use fewer polygons and rebuild their chunk meshes faster.
- (`performance.roadTileEntity`) Road tile entities have no tick logic, so they stay out of the per-tick tile-entity list. Saved data omits the default dirt, gravel, stone, mortar and height fields; old saves still load normally. The compact format is one-way: keep this feature enabled after a world has saved roads with it, because the original reader treats missing material fields as zero.
- (`performance.roadSync`) A watching player receives one compact packet per road chunk instead of one description packet per road block. Road edits use a short per-block update window, and a directly placed road block is initialized with its default material so it renders immediately. Both sides must run the addon because the packet uses its network channel.
- (`performance.tesrLighting`) Quern and bellows TESRs use the world lightmap and proper face shading instead of leaked GL state.
- (`performance.itemRendererMatrix`) Item renderers no longer pop a matrix they never pushed when the icon is missing.
- (`performance.renderStateCull`) Plank and roof highlights restore face culling after drawing.
- (`performance.clothingRescale`) Clothing rendering restores normal rescaling after drawing.
- (`performance.coracleLighting`) The coracle TESR restores lighting after drawing.
- (`performance.worldGen`) Mountain biome layers skip their dead loops and unused parent layer; region and rainfall data layers avoid repeated cache-manager and chunk lookups; loose-rock core samples read loaded chunks directly; low-half solid rock is bulk-filled with the original RNG and layer boundaries; high-half rainfall and height-temperature lookups reuse per-column values. Generated blocks and metadata are unchanged.
- (`performance.solidMeshing`) Client chunk meshing skips fully hidden standard opaque cubes, and the vanilla renderer skips completely enclosed opaque 16x16x16 sections; TFC ores are included in the section check. Angelica chunk workers use the block-level path; the section-level path is for the vanilla renderer.
- (`performance.renderAllFacesCompat`) TFC's render-blocks wrappers preserve `RenderBlocks.renderAllFaces`; the TFCP Fix face-culling paths honor that flag in their own features. Layer-filtered scene previews and exports such as GuideNH therefore draw the internal faces of the shown layers instead of leaving them hidden by blocks in other layers. Normal world rendering is unchanged.
- (`performance.climateTable`) Grass colour variation bytes are computed on demand instead of allocating and filling the 256x256x256x32 table at startup (about 0.9GB with array headers); colours are bit-identical. Requires `performance.climate`.

When a feature is disabled, the original 0.89.1 rendering path is used. With Angelica installed, the supported render types can run on worker threads; without the relevant feature they stay on the client thread.

## Resources

The resource fixes are client-only. They are enabled by default and can be switched off in `config/tfcpfix.properties`. The feature key is shown in parentheses after each item.

- (`assets.iconFilenames`) Coconut shell and solidified glass use the icon files already present in TFC+ 0.89.1 without shipping textures.
- (`assets.scrapCanvases`) Fur, bear fur and wolf fur scrap canvases reuse the matching material canvas so tiny scraps can be stitched. This feature requires `gameplay.sewingCanvas`; disabling that feature also disables `assets.scrapCanvases`.

The addon ships no TFC+ texture copies. It overlays the fixed 0.89.1 `en_US.lang` and `zh_CN.lang` under `assets/terrafirmacraftplus/lang`, so the localization changes apply without rebuilding TFC+, and it keeps the straw and drink help keys under `assets/tfcpfix/lang`. A resource pack can still replace the resolved languages or textures.

## Requirements

- Minecraft 1.7.10
- Forge 10.13.4.1614
- TerraFirmaCraft+ 0.89.1 (exact version; other versions are rejected)
- UniMixins 0.3.1
- Java 8
- Install the addon on both the client and the dedicated server

## Save notes

Old saves are not migrated. No blocks are deleted, and the only items removed are the food-preparation stacks described below. Starting a new world is recommended for the cleanest experience: existing worlds remain loadable, but the cleanups and rule changes below can affect old data the first time it is used, and a fresh world avoids those edge cases.

The save-relevant changes and compatibility notes are:

- **Food preparation:** Food stacks whose weight is zero or negative, or no more than their decay, and other stacks with a non-positive size, are cleared on the next update instead of blocking the slot. This includes ingredients that were already spoiled when the addon was installed. No other slots are touched.
- **Grass and dry grass:** The updated growth and freeze rules can convert grass or dry grass in old saves on the first random tick or neighbor update.
- **Metal molds:** Metal molds gain the `TFC_HotFull` NBT key. Old molds without the marker are read as hot-full only when their heat data proves they are still hot; otherwise they stay cold 99-unit molds.
- **Drinks:** Drinks gain the `SipsConsumed` NBT key. Old partial drink bottles keep their remaining volume through item damage; the obsolete `WaterConsumed` key is removed the first time the new drinking code handles the bottle.
- **Ceramic buckets:** Old ceramic buckets with damage 1 are normalized to damage 0 on update. Old ceramic milk buckets without freshness data receive the default 20 oz tag the first time they are drunk.
- **Existing world content:** Old crops, branches, mud bricks and snow may change on their first update under the corrected rules.
- **Fuel ordinals:** Fuel ordinals 0–31 keep their 0.89.1 meaning; no new enum constants are added. A world written by a version with the six newer trees can contain fuel ordinals 32–37, which map to Mahogany, Acacia, Kapok, Teak, Palm and Douglas Fir profiles respectively; ordinals 38 and above read as a neutral taste instead of an out-of-range value.
- **Stacked items:** Old stacked slings and honey buckets are not auto-split; split them manually or craft new ones.
- **Bears:** Old bears keep their saved size and sex; only newly spawned bears use the corrected roll.
- **Roads:** Road tile entities now omit default material fields from their saved data. Old saves with the full fields load unchanged, but the compact format is one-way: after a world has saved roads in it, keep `performance.roadTileEntity` enabled. If it is disabled, the original reader treats missing gravel and stone fields as zero and the road appearance can change.

Detailed-block selection is runtime state stored on the tile entity and is not written to saves. It resets when the world is re-entered, so it has no save impact.

All other fixes leave saved data unchanged: renderers, light caches, climate caches, collision caches, recipe rebuilding, icon and canvas mappings and the language overlay do not touch saved data. The repair recipe list is rebuilt at runtime each world load; the idempotent registration only stops it from growing. Removing the dead vertical bag pattern does not delete existing items. Log-pile rendering no longer writes block metadata, but that changes only render-time behaviour. The fixed TFC+ `en_US.lang` and `zh_CN.lang` are overlaid under the TFC+ asset domain; no TFC+ textures are copied, and the overlay changes no saved data. Disabling `gameplay.sewingCanvas` also disables `assets.scrapCanvases`; this is a configuration dependency, not a data migration. The straw and drink help language keys are always loaded, so disabling `gameplay.tooltips` only skips the jug, bed and tooltip-localization Mixins and does not remove the straw help. Other than the mold, drink, ceramic-bucket and road data described above, and the packets described below, the fixes add no NBT tags, packets, blocks, items, recipes or world-format changes.

The addon adds two packets. The clothing-slot fix adds a client-to-server packet that replays a creative-inventory shift-click on the server. The road-sync fix adds a server-to-client packet that sends one compact update per watched road chunk and replaces the per-block description packets outside a short edit window. Neither packet changes blocks or items; old saves and existing roads load unchanged.

No other fix changes saved data.
