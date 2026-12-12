# TFCP Fix

Crash, stability, data-loss, gameplay, performance and resource fixes for TerraFirmaCraft+ 0.89.1.

## Requirements

- Minecraft 1.7.10
- Forge 10.13.4.1614
- TerraFirmaCraft+ 0.89.1 (exact version; other versions are rejected)
- UniMixins 0.3.1
- Java 8

Only TerraFirmaCraft+ 0.89.1 is supported. Other TFC+ versions may load but
are not tested.

## Installation

1. Install Minecraft 1.7.10 with Forge 10.13.4.1614.
2. Install TerraFirmaCraft+ 0.89.1 and UniMixins 0.3.1.
3. Place the `tfcpfix-*.jar` file in the `mods` directory.
4. Install the addon on both the client and the dedicated server. Both sides
   must run the same version of the addon.

The addon does not replace TerraFirmaCraft+. Forge will refuse to start if
TerraFirmaCraft+ is missing or disabled.

## Optional mods

- **Angelica:** Optional. When installed, TFCP Fix can mesh the supported
  render types on Angelica's chunk-builder worker threads: leaves and fruit
  leaves, grass, branches, leaf litter, undergrowth, wood constructs, log piles,
  detailed blocks and stairs. Disable the corresponding `performance.*` feature
  to keep that render type on the client thread. The worker-thread paths for
  branches, leaf litter, undergrowth and log piles also require
  `performance.renderRotationState`.
- **Railcraft:** Optional. When present, Railcraft hidden heat blocks are
  accepted by beehive kilns. Without Railcraft the check is skipped.
- **WAILA:** Optional. When present, the WAILA soil body uses the translated
  stone names. Without WAILA the localization Mixin is skipped.

Shader packs through Angelica/Iris, OptiFine and ShadersMod are detected on a
best-effort basis for the detailed-block and stair fallback.

## Configuration

The addon has two levels of switches in `config/tfcpfix.properties`:

- **Category switches** (`crash`, `performance`, `gameplay`, `assets`) enable
  or disable every fix in a category.
- **Feature switches** (for example `crash.roofStone`, `gameplay.sewingRepairs`
  and `performance.climate`) enable or disable a single fix or optimization.

All switches are enabled by default. The file is generated on the first start.
It contains a comment for every feature with a description and the fully
qualified Mixin classes it controls:

```properties
# Category master switches. false disables every feature in the category.
crash=true
performance=true
gameplay=true
assets=true

# Feature switches. false skips the feature's mixins before transformation.
# crash.roofStone: Stone under a roof no longer crashes the renderer and shows the correct icon.
# Mixins: com.eternal130.tfcpfix.mixin.crash.MixinBlockStone, com.eternal130.tfcpfix.mixin.crash.client.MixinRenderRoof, ...
crash.roofStone=true
# performance.climate: Column-cached grass and leaf colours with thread-safe climate caches.
# Mixins: ...
performance.climate=true
```

The generated file lists every supported feature. The gameplay keys in this
version are:

```text
gameplay.sewingRepairs
gameplay.sewingGui
gameplay.leatherScraps
gameplay.sewingCanvas
gameplay.metalUnits
gameplay.crucibleHeat          (independent of gameplay.metalUnits)
gameplay.ceramicBuckets
gameplay.liquidContainers
gameplay.snow
gameplay.fuelMaterials
gameplay.cropTemperature
gameplay.branchRegrowth
gameplay.sling
gameplay.foodWeight
gameplay.animalFixes
gameplay.armorDurability
gameplay.roadSpeed
gameplay.teepeeSuffocation
gameplay.craftingFixes
gameplay.blocksAndItems
gameplay.tooltips
gameplay.healthGui
gameplay.clothingDepth
gameplay.inventoryAvatarLighting
gameplay.playerRenderMatrix
```

`gameplay.crucibleHeat` works independently of `gameplay.metalUnits`: turning
off the metal-unit fixes does not turn off crucible cooling or the melting-point
check, and turning off `gameplay.crucibleHeat` keeps the metal-unit fixes.
The jug, bed and stone/soil/alloy tooltip localization are code fixes under
`gameplay.tooltips`; the addon's language keys are always loaded and feature
switches only skip Mixins, so the straw help remains visible even when
`gameplay.tooltips` is disabled.

The three client-visual keys are independent: `gameplay.clothingDepth` only
changes clothing depth, `gameplay.inventoryAvatarLighting` controls the
inventory avatar lightmap and the 180° standard lighting/cull restore, and
`gameplay.playerRenderMatrix` only changes the third-person shoe/boot matrix
undo. Setting `gameplay=false` disables all three.

The performance keys in this version are:

```text
performance.climate
performance.renderRotationState
performance.threadSafeFoliage        (requires performance.climate)
performance.leafFaceCullingFast
performance.leafColorJitter
performance.branchFaceCulling
performance.mossDirections
performance.branchBakeAllocations
performance.detailedRayTrace
performance.detailedCollision
performance.detailedRendering        (detailed blocks and stairs; slabs stay original)
performance.woodConstruct
performance.logPile
performance.tesrLighting
performance.itemRendererMatrix
performance.renderStateCull
performance.clothingRescale
performance.coracleLighting
```

The resource keys in this version are:

```text
assets.iconFilenames
assets.scrapCanvases      (requires gameplay.sewingCanvas)
```

Both resource features are client-only: they change which icon and canvas files the
client looks up, and their Mixins are never applied on a dedicated server. Setting
`assets=false` skips both. `assets.scrapCanvases` requires
`gameplay.sewingCanvas`, so disabling the sewing-canvas alpha fix also disables the
scrap-canvas mapping; `assets.iconFilenames` stays independent. The addon ships no
TFC+ texture copies. It does ship the fixed 0.89.1 `en_US.lang` and `zh_CN.lang`
under `assets/terrafirmacraftplus/lang`, so the localization fixes apply
without rebuilding TFC+, and it keeps the straw and drink help keys under
`assets/tfcpfix/lang`. A resource pack above the addon can still replace languages
or textures.

Set a category to `false` to skip every feature in it. Set a feature to
`false` to skip only that feature's Mixins:

```properties
crash.roofStone=false
performance.climate=false
```

Missing or invalid values stay enabled: only a value equal to `false`
(ignoring case and surrounding spaces) disables a switch. Deleting a line, or
writing `no`, `0`, or a typo, keeps the fix enabled. Existing keys and comments
are never overwritten; when an update adds switches, their keys and comments
are appended to the existing file. Changes take effect after a restart.

`crash.alcoholDeath` now also controls partial-drink accounting for mead, milk
and coconut juice, because all drinks share the same sip model. Disabling it
returns those drinks to the original 0.89.1 behaviour.

For a one-off override, pass a comma-separated disable list as a JVM flag:

```sh
-Dtfcpfix.disable=crash.roofStone,performance.climate
```

The flag is applied after the file, so it disables the named feature or
category even when the file sets it to `true`. Unknown and empty names are
ignored.

### Troubleshooting a conflict

If a crash or another mod points at a TFCP Fix Mixin:

1. Find the fully qualified Mixin class in the crash log, for example
   `com.eternal130.tfcpfix.mixin.crash.MixinBlockStone`.
2. Search `config/tfcpfix.properties` for that class in the generated
   `# Mixins:` comments.
3. Set the feature's `key=true` line, directly below that comment block, to
   `false`.
4. Restart the game or server.
5. Report the conflict with the crash log and the feature key you disabled.

**Warning:** the `crash` features fix crashes and related broken behaviour in
TerraFirmaCraft+ 0.89.1. Disabling a crash fix restores the original 0.89.1
behaviour, including the original crash. Performance features are safe to
disable and fall back to the original TFC+ rendering path.

## License

TFCP Fix is released under the GNU General Public License v3.0, following
TerraFirmaCraft+. See [LICENSE](LICENSE).

TerraFirmaCraft+ itself is not bundled; it is a required dependency.

## Notes

See [fix.md](fix.md) for the list of fixes, performance features and save
notes.
