# TFCP Fix

## Fixes

Crash, stability and data-loss fixes for TerraFirmaCraft+ 0.89.1. The full
list is filled in as each batch is completed.

## Performance

Later batches add the rendering optimizations. None are included yet.

## Requirements

- Minecraft 1.7.10
- Forge 10.13.4.1614
- TerraFirmaCraft+ 0.89.1
- UniMixins
- Install on both the client and the dedicated server

## Save notes

Old saves are not migrated. Existing data may change when the addon is
installed:

- **Hot-full metal molds:** TFC+ 0.89.1 has no `TFC_HotFull` flag. Molds that
  were already on the hot-full row before installation are treated as cold 99;
  they may display 1u short or stay at 99 after cooling. Refill them to
  restore normal behavior; no item is deleted.
- **Partially consumed drinks:** 0.89.1 uses `WaterConsumed`. Drinks that were
  partly consumed before installation are not migrated to the new
  `SipsConsumed` record, so the remaining sips may be recalculated from item
  damage or treated as a full bottle. No item is deleted.
- **Ceramic bucket damage:** Ceramic buckets with damage 1 from firing or milk
  before installation are reset to 0 on their first `onUpdate` and stack with
  normal empty buckets again. No item is deleted.
- **Milk in barrels and large vessels:** Milk stored before installation
  without weight or freshness uses default values when read. Transferring or
  refilling restores normal values; no liquid is deleted.
- **Fuel flavor profiles:** Fuel profiles 33-38 written by other fix versions
  before installation may fall back to the default flavor in this addon.
  Profiles 0-32 from 0.89.1 are unaffected.
- **Stacked slings:** Slings that were already stacked before installation are
  not split automatically; newly crafted slings no longer stack. Split them
  manually.
- **Crop growth timing:** Crop temperature now uses absolute days. Crops in old
  saves may grow or freeze differently in the same season; no crops are
  deleted.
- **Grass, dry grass and snow layers:** After the update logic changes, grass,
  dry grass and snow layers in old saves may convert or drop on their first
  random tick or neighbor update. No blocks or items are deleted.
- **Detailed block selection:** `selX`/`selY`/`selZ` are runtime state and are
  not written to saves. They reset when the world is re-entered, so there is
  no save impact.
- **Sewing and clothing:** Only recipes, GUIs and material return values
  change. Existing clothing items and NBT are unchanged. Old canvases that
  reference TFC+ art still display it.
