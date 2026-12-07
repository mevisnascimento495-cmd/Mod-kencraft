# Forge 1.21.1 migration tracker

Target: Forge 1.21.1 / 52.1.x, Java 21. Work stays on `port/forge-1.21.1`; do not merge into `main` until the full port is tested.

## Current verified state

- [x] Forge bootstrap entrypoint and Forge metadata exist.
- [x] Build includes shared resources and produces a bootstrap JAR.
- [x] CI validates the bootstrap JAR.
- [x] User confirmed the initial bootstrap JAR starts in Zalith after updating Zalith and reinstalling Forge.
- [x] First Forge-native NPC slice added: Rinka entity registration, attributes, client renderer and the shared Rinka combat-cycle source.
- [x] CI build passed with that first NPC slice included (run 47824349426).
- [ ] The gameplay implementation is only partially ported. The Forge source set currently includes the entrypoint and the Rinka NPC slice; the remaining 122 Java sources under `src/main/java` still use NeoForge APIs or have not been included.
- [ ] No claim of full gameplay compatibility until client/server tests pass.

## Porting inventory

- [ ] Mod entrypoint, registries, mod-bus/game-bus event wiring.
- [ ] Remaining entity types, attributes, NPC goals/AI, spawn rules, rewards and NPC commands. Rinka is the first registered NPC; its ARF-targeting behavior is temporarily omitted until the ARF NPC is ported.
- [ ] Items, armor, spawn eggs, menus and screens.
- [ ] Player data/attachments, persistence, sync and migration of player state.
- [ ] Powers/combat: Jio, Kikakogou, Kikan, spiritual state, talents, dash and unarmed combat.
- [ ] Client rendering: NPC renderers/models/layers, GeckoLib setup, HUD, keybinds and PAL/animation integration.
- [ ] Worldgen: all structure generators, placement, loot and training dimensions.
- [ ] Resource validation: entity/item textures, language, models, animations, recipes/loot/tags and dimension data.
- [ ] Replace NeoForge-only mixin configuration/hooks with Forge-compatible equivalents where needed.
- [ ] Build and run dedicated server + client smoke tests; test world load, NPC spawn, items, powers, save/reload and client rendering.

## Compatibility rule

Do not copy NeoForge-only classes into the Forge source set unchanged. For each subsystem, either port its API calls to Forge, isolate shared Minecraft-only logic, or replace a platform-specific hook with an equivalent Forge implementation. Keep gameplay behavior and resource identifiers stable. PAL compatibility must be explicitly verified; do not silently remove player animations.

## Release gate

A release candidate is complete only when the full Forge JAR builds, contains the migrated code and resources, loads in a clean Forge profile, and passes the smoke tests above. A successful bootstrap build alone is not sufficient.
