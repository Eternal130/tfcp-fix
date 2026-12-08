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

Category switches live in `config/tfcpfix.properties`:

```properties
crash=true
performance=true
gameplay=true
assets=true
```

Every category is enabled by default. Set a category to `false` before starting
the game to skip its mixins. In this version all included mixins belong to the
`crash` category; the other categories are reserved for later batches.

For a one-off override, pass a comma-separated disable list as a JVM flag:

```sh
-Dtfcpfix.disable=crash,performance
```

The flag is applied after the file, so it also disables a category that the
file sets to `true`. Unknown category names are ignored.

## License

TFCP Fix is released under the GNU General Public License v3.0, following
TerraFirmaCraft+. See [LICENSE](LICENSE).

TerraFirmaCraft+ itself is not bundled; it is a required dependency.

## Notes

See [fix.md](fix.md) for the list of fixes and the save notes.
