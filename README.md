# SilicaCraft

SilicaCraft is a Minecraft 1.21.4+ content bundle that makes sand and gravel renewable through data-driven crafting plus a Paper plugin that lets players throw the new Pebble item with its custom appearance intact.

## Usage
Use cobblestone to break it down into four Pebbles. Flint is added as a drop from husks and zombies, with husks configured to drop at roughly four times the chance of zombies. Pebbles and flint can be combined into gravel, and gravel plus quartz yields sand.

Unordered shapeless recipes in the plugin are as follows:
- Cobblestone → 4 × Pebbles
- 4 × Pebbles → Cobblestone
- 2 Flint + 2 Pebbles → 2 Gravel
- 2 Gravel + 2 Quartz → 4 Sand

## Repository layout
- `datapack/` – loot tables for husks/zombies. (The pebble crafting loop now lives in the plugin to support CustomModelData checks reliably.)
- `resourcespack/` – models and textures (including the custom pebble) required by both the datapack and plugin visuals.
- `plugin/` – Java 21 Paper plugin source that turns Pebbles into throwable projectiles and applies custom damage logic.
- `todos/` – design specifications and the original pebble artwork used as reference.
This repository produces separate artifacts: see the Build outputs section for the current distribution format (no combined `SandSystem_Project.zip` by default).

## Datapack usage
1. Use the produced build artifact `build/SilicaCraft_Datapack_<version>.zip` and extract or copy it into your world/server `datapacks/` folder.
2. Inside, `data/minecraft/loot_tables/entities/{husk,zombie}.json` add the requested flint drops; husks have an increased chance compared to zombies. The pebble/gravel/sand crafting loop has moved to the plugin, which provides the in-game recipes and handles the new custom model data checks.
3. Run `/reload` (or restart the server) so Paper/Spigot 1.21.x loads the updated loot tables.

## Resource pack usage
1. Use the produced build artifact `build/SilicaCraft_Resourcepack_<version>.zip` and place it into your resource packs folder.
2. The pack supplies `pebble.png`, `models/item/pebble.json`, plus the 1.21.4 `items/clay_ball.json` definition that selects the pebble model whenever a clay ball carries `minecraft:custom_model_data={strings:["pebble"]}`.
3. Enable the pack in-game; it pairs with the datapack + plugin to keep visuals consistent.

## PebbleCraft plugin
1. Requirements: Java 21, Maven 3.9+, and Paper 1.21.4 (the plugin now relies on Paper’s data-component API for custom model strings). The Paper API repository is already configured inside `plugin/pom.xml`.
2. Build: `cd plugin && mvn -DskipTests package`
3. Deploy: copy `build/SilicaCraft_plugin_<version>.jar` into your server’s `plugins/` folder and restart. The listener automatically consumes Pebbles (except in Creative), spawns a snowball projectile that renders as the Pebble item, tags it with `custom_pebble`, and deals 2 damage (1 heart) on hit.
4. The plugin now also registers the full crafting chain (Cobblestone <-> Pebbles, plus Flint/Pebble -> Gravel and Gravel/Quartz -> Sand) so CustomModelData-gated recipes no longer rely on datapack item components.
5. Adjust the throw speed via `/silicacraft pebble speed <value>` and the throw interval via `/silicacraft pebble cooldown <seconds>` (persisting to `throw-speed` and `throw-cooldown-seconds` inside `config.yml`).

## Distribution bundle
This repository no longer provides a single combined `SandSystem_Project.zip` by default. Instead, the build produces versioned, separate artifacts located under `build/`:

- `SilicaCraft_plugin_<version>.jar` — compiled plugin ready for `plugins/`.
- `SilicaCraft_Datapack_<version>.zip` — ready for server `datapacks/`.
- `SilicaCraft_Resourcepack_<version>.zip` — ready for `resourcepacks/`.

## Build outputs
Running the included `./build.sh` script produces a `build/` folder with three artifacts:
- `SilicaCraft_plugin_<version>.jar` – the compiled plugin jar (renamed for release).
- `SilicaCraft_Datapack_<version>.zip` – the datapack ready for distribution.
- `SilicaCraft_Resourcepack_<version>.zip` – the resource pack ready for distribution.

The script attempts to read the plugin version from `plugin/pom.xml`. If it cannot, it will fall back to a `unversioned` label in the generated file names.

## Credits
The `pebble.png` texture is adapted from the granite pebble artwork published by the 石子 mod author (source: https://www.mcmod.cn/item/485090.html). Only the necessary sizing adjustments were made.
