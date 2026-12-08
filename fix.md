# TFCP Fix

Crash, stability and data-loss fixes for TerraFirmaCraft+ 0.89.1.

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
- A sip of a strong spirit no longer applies the whole bottle's alcohol, so a single sip cannot kill the player.
- Creative middle-click pick block now selects the correct hotbar slot, so the picked block can be placed immediately.
- Detailed blocks and stairs render normally when a shader pack is active instead of appearing black.
- Grass under leaf litter no longer flips between grass and dirt, and dry grass stays dry while the temperature is at or below freezing.

## Performance

Later batches add the rendering optimizations. None are included in this version.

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

No other Batch 1 fix changes saved data. Later batches will add their own save notes.
