# TFCP Fix

Crash, stability and data-loss fixes for TerraFirmaCraft+ 0.89.1.

## Requirements

- Minecraft 1.7.10
- Forge 10.13.4.1614
- TerraFirmaCraft+ 0.89.1
- UniMixins

Install the addon on both the client and the dedicated server.

## Installation

Place the `tfcpfix` jar in the `mods` directory of the client and the server.

## Configuration

Category switches live in `config/tfcpfix.properties`:

```properties
crash=true
performance=true
gameplay=true
assets=true
```

Every category is enabled by default. Set a category to `false` before starting
the game to skip its mixins.

## Notes

See [fix.md](fix.md) for the list of fixes and the save notes.
