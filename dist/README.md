# Book My My Build Variants

This directory contains NeoForge-version-labeled builds of the same Minecraft 1.21.1 mod source.
Current content includes 29 modular bookshelf variants: 11 wood variants, normal glass, all 16 stained glass colors, and tinted glass.
Glass variants use the same Blockbench-derived frame geometry as wood variants; generated models bind the frame texture key to the matching vanilla glass texture and keep book/map decor on the normal render layer.

## Files

- `neoforge-21.1.233/book_my_my-1.0.0-neoforge21.1.233.jar`
  - Built with `neo_version=21.1.233`
  - Internal mod version: `1.0.0-neoforge21.1.233`
  - `neoforge.mods.toml` dependency range: `[21.1.233,)`
  - This matches the default source configuration in `gradle.properties`, except for the temporary version label used for this jar.

- `neoforge-21.1.227/book_my_my-1.0.0-neoforge21.1.227.jar`
  - Built with `neo_version=21.1.227`
  - Internal mod version: `1.0.0-neoforge21.1.227`
  - `neoforge.mods.toml` dependency range: `[21.1.227,)`
  - Generated without changing the default `gradle.properties`.

- `neoforge-21.1.1-21.1.233/book_my_my-1.0.0-neoforge21.1.1-21.1.233.jar`
  - Built with `neo_version=21.1.1`
  - Internal mod version: `1.0.0-neoforge21.1.1-21.1.233`
  - `neoforge.mods.toml` dependency range: `[21.1.1,21.1.234)`
  - This range is intended to cover NeoForge `21.1.1` through `21.1.233`.
  - Verified with GameTest on the lower endpoint `21.1.1` and upper endpoint `21.1.233`.

## Difference

The source code and resources are the same. The intended difference is only the NeoForge dependency version used at build time, the declared NeoForge dependency range, and the visible version label inside the jar.

Use the `21.1.227` jar when the modpack/server is pinned to NeoForge `21.1.227`.
Use the `21.1.233` jar when targeting the current default project version.
Use the `21.1.1-21.1.233` jar when you need one artifact accepted by loaders in that whole NeoForge patch-version range.
