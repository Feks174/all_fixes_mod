# All Fix Mod

## Version 1.0.20

- The Display Link **Targets** GUI can now start an RMB target-picking mode. Successive right-clicks on valid display targets add them to the transmitter; **Shift+RMB** finishes picking.
- Picking sessions are validated on the server for transmitter access, target interaction, dimension, range, duplicates, and the 10-target limit. Coordinate entry and clicked targets share the same validation logic.

## Version 1.0.19

- Display Link distance now has a **256-block minimum**, while larger values in Create's `logistics.displayLinkRange` are preserved and used for placement and target validation.
- The overflow warning no longer restarts every five seconds while the same overflow remains; it fades once and only starts again after a new overflow event.

## Version 1.0.18

- The **«слишком крупно!»** warning now remains fully visible for 5 seconds and then fades out smoothly over 0.5 seconds.
- Overflow warnings no longer trigger at the default font size when a Display Link is placed without a board connection, and warnings are cleared when a display board is removed.
- Create's `logistics.displayLinkRange` is raised to at least **256 blocks** on config load and reload; larger values are preserved. Redstone-link settings and the wireless chunk-loader rollback are unchanged.
- Display Link transmitters can now store up to **10 absolute target positions** in the **Targets** GUI. The first target remains Create's primary target; additional targets receive the same source data, with self-targets, duplicates, and out-of-range targets rejected.

## Version 1.0.17

- Display-only recovery build: RGB palette, per-line colors, font-size controls and NBT synchronization are restored.
- Create wireless chunk loading and redstone-link range changes remain rolled back.

## Version 1.0.12

- Restored Create's uniform glyph geometry so digits keep their original proportions at every font size.
- Overflow measurement still excludes Create's padding and the per-line NBT synchronization fixes are preserved.

## Version 1.0.11

- Fixed enlarged glyphs overlapping adjacent characters by advancing each flap by the scaled glyph width when needed.
- Fixed color and font-size synchronization for the second and subsequent display lines, including per-line `Display<n>` NBT data.
- Line validation no longer depends on a temporarily stale multiblock `ySize`.

## Version 1.0.10

- Fixed font enlargement above 12: Create's padding is no longer counted as visible text when checking overflow.
- Glyphs now scale inside fixed flap cells, and overflow checks use their actual widths.
- The font-size selector and server/NBT validation now support sizes from 6 to 64.

## Version 1.0.9

Added board-level editing for Create mechanical display boards:

- Right-click a display board with the Create wrench to open its editor.
- Edit the current line's text, RGB color, and font size; an empty edited field releases the manual text override so the linked source can supply text again.
- The **Linked sources** button lists all loaded `DisplayLink` blocks targeting the board, including remotely placed links, and opens each source's Create configuration screen.
- Existing transmitter-screen **RGB / Font** access remains available.
- Per-line RGB colors, font sizes, NBT synchronization, and the bright-red **«слишком крупно!»** hotbar warning for oversized text are preserved.
- Board edits are validated and synchronized by the server.

## Version 1.0.8

Added per-line customization for Create mechanical display boards:

- 32-color RGB palette with separate R, G and B sliders.
- Numeric font-size selector from 6 to 64; 12 is the default Create size.
- Settings are stored per display-board line in NBT and synchronized with the server.
- Existing Create dye colors remain the fallback when no custom RGB is set.
- If text does not fit the available board width, its line stays blank on the board and a bright-red **«слишком крупно!»** warning appears above the player's hotbar. Fitting text and RGB colors are rendered normally.

Open the Display Link screen with a display board as the target and use the **RGB / Font** button.

## Artifact

- `all-fix-mod-1.0.12.zip` contains `all-fix-mod-1.0.12.jar`.
- Sources and overridden resources are in `src/main`.

Target: Minecraft 1.21.1, NeoForge 21.1.265 and later, Create 6.0.10-265 and compatible 6.0.x releases. New mixin injectors use `require = 0` so an incompatible target disables only the new feature instead of crashing the game.

## Verification

- Compiled with JDK 21 against Create 6.0.10-265 and NeoForge 21.1.265.
- Mixin annotation processing completed without warnings.
- ZIP/JAR integrity, embedded-JAR hash, JSON and TOML parsing passed.
- Original JAR entries were preserved except for the intended metadata and language overrides.
- Static scan found no process execution, reflection, filesystem, environment, raw-network, or secret APIs in the added sources; networking is limited to the validated display payload.

An in-game client launch was not available in the build sandbox.
