# TFCP Fix

Crash, stability, data-loss, gameplay and performance fixes for TerraFirmaCraft+ 0.89.1.

## Fixes

- Dropped item stacks no longer create ghost copies on the client, so death drops and mob drops appear once.
- Moving clothing out of a clothing slot now clears the slot on the server, so the item no longer reappears after relogging.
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
- Quern and bellows use the world lightmap and proper face shading instead of leaking GL state between renderers. (`performance.tesrLighting`)
- Plank and roof highlights, clothing and the coracle restore the GL state they change, and the item renderers no longer pop a matrix they never pushed when an icon is missing. (`performance.itemRendererMatrix`, `performance.renderStateCull`, `performance.clothingRescale`, `performance.coracleLighting`)

## Gameplay

- (`gameplay.sewingRepairs`) Sewing repair recipes are registered once and include sleeveless shirts and leather clothing with the correct materials.
- (`gameplay.sewingGui`) Sewing no longer crashes on missing recipes or broken needles, and the canvas guides update while stitching.
- (`gameplay.leatherScraps`) Cutting leather clothing and bags returns the correct scraps, and the duplicate bag pattern no longer crafts boot soles.
- (`gameplay.sewingCanvas`) Indexed-colour clothing canvases load with correct transparency so leather, fur and hide patchwork is usable.
- (`gameplay.metalUnits`) Metal units, molds and smashing use the correct counts, including hot-full molds.
- (`gameplay.ceramicBuckets`) Ceramic buckets smash on landing, stack as normal empty buckets and carry milk freshness.
- (`gameplay.liquidContainers`) Freshwater refills, cross-world drink limits and lamp draining use the actual amounts.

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
- (`performance.tesrLighting`) Quern and bellows TESRs use the world lightmap and proper face shading instead of leaked GL state.
- (`performance.itemRendererMatrix`) Item renderers no longer pop a matrix they never pushed when the icon is missing.
- (`performance.renderStateCull`) Plank and roof highlights restore face culling after drawing.
- (`performance.clothingRescale`) Clothing rendering restores normal rescaling after drawing.
- (`performance.coracleLighting`) The coracle TESR restores lighting after drawing.

When a feature is disabled, the original 0.89.1 rendering path is used. With Angelica installed, the supported render types can run on worker threads; without the relevant feature they stay on the client thread.

## Requirements

- Minecraft 1.7.10
- Forge 10.13.4.1614
- TerraFirmaCraft+ 0.89.1 (exact version; other versions are rejected)
- UniMixins 0.3.1
- Java 8
- Install the addon on both the client and the dedicated server

## Save notes

Old saves are not migrated. Batch 1 changes saved data only in these cases:

- **Food preparation:** Food stacks whose weight is zero or negative, or no more than their decay, and other stacks with a non-positive size, are cleared on the next update instead of blocking the slot. This includes ingredients that were already spoiled when the addon was installed. No other slots are touched.
- **Grass and dry grass:** The updated growth and freeze rules can convert grass or dry grass in old saves on the first random tick or neighbor update. No blocks or items are deleted.
- **Detailed-block selection:** The selected voxel is runtime state stored on the tile entity and is not written to saves. It resets when the world is re-entered, so there is no save impact.

Batch 2 adds no NBT tags, packets, blocks, items or world-format changes. Its renderers, light caches, climate caches and collision caches are runtime-only. Log-pile rendering no longer writes block metadata, but that changes only render-time behaviour, not saved data. Old saves load without migration, and no blocks or items are deleted.

Batch 3A changes only sewing, clothing and leather recipes and GUI code. It adds no NBT tags, packets, blocks, items or world-format changes. The repair recipe list is rebuilt at runtime each world load; the idempotent registration only stops it from growing. Removing the dead vertical bag pattern does not delete existing items. Old saves load without migration.

Batch 3B adds two item NBT keys: `TFC_HotFull` on metal molds and `SipsConsumed` on drinks. Old molds without the marker are read as hot-full only when their heat data proves they are still hot; otherwise they stay cold 99-unit molds. Old partial drink bottles keep their remaining volume through item damage; the obsolete `WaterConsumed` key is removed the first time the new drinking code handles the bottle. Old ceramic buckets with damage 1 are normalized to damage 0 on update. Old ceramic milk buckets without freshness data receive the default 20 oz tag the first time they are drunk. No world format changes, and no blocks or items are deleted.

No other fix changes saved data.
