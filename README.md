# All Fix Mod

## Version 1.0.16

- Increased the default Create redstone-link range to **1024 blocks (64 chunks)**, including the exact boundary.
- The previous default values 500 and 512 are migrated once to 1024; later custom values are preserved.
- Diagnostics now separately record accepted and rejected range checks and the result of the first chunk-ticket request.

## Version 1.0.15

- Increased the default Create redstone-link range to **512 blocks (32 chunks)**. The old default value of 500 is migrated once; other custom range values are preserved.
- Right-click a redstone **transmitter** with the Create wrench to toggle whether it acts as a chunk loader. The setting is stored in block-entity NBT as `AllFixChunkLoader` and defaults to ON for existing transmitters.
- Turning the toggle off releases that transmitter's chunk tickets; other wireless blocks sharing a chunk keep their tickets. Turning it on acquires the tickets again immediately.
- Plain wrench right-click now controls the chunk-loader toggle on transmitters. Use **Shift + right-click without the wrench** to switch between transmitter and receiver modes.

## Version 1.0.14

- Added a configurable Create redstone-link range with a default of **500 blocks**.
- The setting is stored in `config/allfixmod-server.toml` as `wireless.redstoneLinkRange`; Create's own `linkRange` setting is not changed.
- Chunk loading still covers only wireless blocks and their directly connected endpoints, not a 500-block radius around every block.

## Version 1.0.13

- Added persistent, fully ticking chunk loading for Create blocks that use wireless frequency, signal, or information networks: redstone links, linked-controller lecterns, packager links, packagers/repackagers, stock tickers, redstone requesters, factory panels, display links, and track observers.
- Display Link source/target chunks and directly connected redstone, inventory, and packager chunks are retained as well. Lazy-tick refreshes follow rotation or endpoint changes.
- NeoForge tickets are shared per dimension and chunk. Multiple wireless blocks or endpoints in one chunk create only one ticket instead of repeated chunk-load requests.
- The ticket is released after the last wireless block using it is removed. Normal chunk unloading and server shutdown preserve the persistent ticket for the next world load.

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

- `all-fix-mod-1.0.16.zip` contains `all-fix-mod-1.0.16.jar`.
- Sources and overridden resources are in `src/main`.

Target: Minecraft 1.21.1, NeoForge 21.1.265 and later, Create 6.0.10-265 and compatible 6.0.x releases. New mixin injectors use `require = 0` so an incompatible target disables only the new feature instead of crashing the game.

## Verification

- Compiled with JDK 21 against Create 6.0.10-265 and NeoForge 21.1.265.
- Mixin annotation processing completed without warnings.
- ZIP/JAR integrity, embedded-JAR hash, JSON and TOML parsing passed.
- Range checks passed: 512, 600 and exactly 1024 blocks are accepted; 1025 and 2000 are rejected with the default 1024-block (64-chunk) setting.
- Config migration checks passed: legacy defaults 500 and 512 become 1024 once, while later custom values are preserved.
- Chunk-loader NBT checks passed for the default ON state and persistent OFF/ON values; the toggle immediately acquires/releases the shared chunk tickets.
- One-time diagnostics cover mod construction, ticket-controller registration, redstone-link ticket acquisition, ticket requests and accepted/rejected range checks.
- Original JAR entries were preserved except for the intended `AllFixMod`, wireless classes, metadata, and chunk mixin changes; the diagnostics and transmitter-toggle classes were added.
- Static scan found no process execution, reflection, filesystem, environment, raw-network, or secret APIs in the added sources; networking is limited to the validated display payload.

An in-game client launch was not available in the build sandbox.
