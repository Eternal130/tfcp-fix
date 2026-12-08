# TFCP Fix

Crash, stability and data-loss fixes for TerraFirmaCraft+ 0.89.1.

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

- **Angelica:** Optional. Shader packs through Angelica/Iris are detected, and
  detailed blocks and stairs use a compatible render fallback.
- **Railcraft:** Optional. When present, Railcraft hidden heat blocks are
  accepted by beehive kilns. Without Railcraft the check is skipped.

OptiFine and ShadersMod are also detected on a best-effort basis for the
detailed-block and stair fallback.

## Configuration

The addon has two levels of switches in `config/tfcpfix.properties`:

- **Category switches** (`crash`, `performance`, `gameplay`, `assets`) enable
  or disable every fix in a category.
- **Feature switches** (for example `crash.roofStone` and `crash.grassFlip`)
  enable or disable a single fix.

All switches are enabled by default. The file is generated on the first start.
It contains a comment for every feature with a description of the fix and the
fully qualified Mixin classes it controls:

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
```

This example is abridged; the generated file lists every supported feature.
In this version all features belong to the `crash` category; later batches add
`performance.*` keys and fill the other categories.

Set a category to `false` to skip every feature in it. Set a feature to
`false` to skip only that feature's Mixins:

```properties
crash.roofStone=false
crash.grassFlip=false
```

Missing or invalid values stay enabled: only a value equal to `false`
(ignoring case and surrounding spaces) disables a switch. Deleting a line, or
writing `no`, `0`, or a typo, keeps the fix enabled. Existing keys and comments
are never overwritten; when an update adds switches, their keys and comments
are appended to the existing file. Changes take effect after a restart.

For a one-off override, pass a comma-separated disable list as a JVM flag:

```sh
-Dtfcpfix.disable=crash.roofStone,performance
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
behaviour, including the original crash. Disable a switch only to confirm a
conflict or to work around it temporarily.

## License

TFCP Fix is released under the GNU General Public License v3.0, following
TerraFirmaCraft+. See [LICENSE](LICENSE).

TerraFirmaCraft+ itself is not bundled; it is a required dependency.

## Notes

See [fix.md](fix.md) for the list of fixes and the save notes.
