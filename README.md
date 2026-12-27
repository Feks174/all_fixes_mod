# All Fix Mod

## Version 1.0.8

Added per-line customization for Create mechanical display boards:

- 32-color RGB palette with separate R, G and B sliders.
- Numeric font-size selector from 6 to 72; 12 is the default Create size.
- Settings are stored per display-board line in NBT and synchronized with the server.
- Existing Create dye colors remain the fallback when no custom RGB is set.
- If text does not fit the available board width, its line stays blank on the board and a bright-red **«слишком крупно!»** warning appears above the player's hotbar. Fitting text and RGB colors are rendered normally.

Open the Display Link screen with a display board as the target and use the **RGB / Font** button.

## Artifact

- `all-fix-mod-1.0.8.zip` contains `all-fix-mod-1.0.8.jar`.
- Sources and overridden resources are in `src/main`.

Target: Minecraft 1.21.1, NeoForge 21.1.265 and later, Create 6.0.10-265 and compatible 6.0.x releases. New mixin injectors use `require = 0` so an incompatible target disables only the new feature instead of crashing the game.

## Verification

- Compiled with JDK 21 against Create 6.0.10-265 and NeoForge 21.1.265.
- Mixin annotation processing completed without warnings.
- ZIP/JAR integrity, embedded-JAR hash, JSON and TOML parsing passed.
- Original JAR entries were preserved except for the intended metadata and language overrides.
- Static scan found no process execution, reflection, filesystem, environment, secret, or new network APIs in the added sources.

An in-game client launch was not available in the build sandbox.
