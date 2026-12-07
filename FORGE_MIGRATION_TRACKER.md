# KenCraft Forge — migration tracker

Target: Minecraft 1.21.1, Forge 52.1.20, Java 21.

## Implemented in source (this branch still needs a fresh build)

- [x] ForgeGradle configuration and Forge `mods.toml`.
- [x] GeckoLib Forge dependency.
- [x] Automated generation of Forge source files from the migration copy.
- [x] Source-copy coverage check against the original Java tree.
- [x] Compile-time rejection of leftover NeoForge imports in generated sources.
- [x] Player data capability adapter and codec-based persistence.
- [x] Player-data synchronization channel and clone/death copy logic.
- [x] Legacy player-attachment import bridge from NeoForge's `neoforge:attachments` payload, using the original codecs and preserving existing Forge capability data.
- [ ] Fresh Gradle/CI build of this completion branch, including the new legacy import mixin.
- [ ] Validate the legacy import against a backed-up NeoForge world in an actual Forge 1.21.1 client.
- [x] Main game systems included in the Forge compilation: player progress, Jio, Kikan/Kikakogou, spiritual state, clans, talents, ARF/Onoki missions, NPC systems, menus, screens, HUD and world structures.
- [x] GeckoLib-based entity animation resources included.
- [x] Internal player keyframe adapter included in the JAR.
- [x] CI validation for core classes and resources.

## Player-animation decision

A separately distributed PAL replacement with verified Forge 1.21.1 / 52.1.x support was not established. The known PAL 1.21.1 line targets Fabric/NeoForge; candidate player-animation artifacts also need loader-level verification, not just a filename containing "forge".

The Forge build therefore uses the KenCraft-owned `PlayerKeyframeAnimations` implementation. Current scope: JSON keyframes for rotation/position on vanilla player parts, used by locomotion and player animation controllers. GeckoLib remains responsible for Geo models and Kikan/entity animations.

Not implemented by the internal adapter: full PAL compatibility, Molang, custom pivot bones, effect keyframes, or guaranteed conflict-free blending with arbitrary third-party animation mods.

## CI and runtime validation still pending

- [ ] Launch in a clean Forge 52.1.20 client profile.
- [ ] Join a dedicated Forge server with two clients.
- [ ] Verify player data persists across restart, death and respawn.
- [ ] Verify all NPCs spawn, render, pathfind, target and reward correctly.
- [ ] Verify all keybinds, commands, menus, HUD and screens.
- [ ] Verify Jio, Kikan/Kikakogou, spiritual state, talents and progression in-game.
- [ ] Verify structures, placement and loot in newly generated chunks.
- [ ] Load a copy of an existing world and confirm compatibility.
- [ ] Capture a clean client log and dedicated-server log from these tests.

## Known scoped omissions

A legacy shop flow and its related content are not included in this completion pass. Do not report that flow as functional until it has been redesigned around supported non-weapon content and tested.

## Release gate

A previous successful CI baseline exists on `forge/official-1.21.1` (commit `2729140649e7a856bc04416eb327529f7cc95e10`). The newest completion-branch workflow attempt ended in `startup_failure` before jobs were created, so it did not validate the changes in this branch. A release candidate requires a fresh clean Forge JAR, successful CI, no unresolved source-conversion checks, and completed client/server runtime tests. CI compilation alone is not a release approval.
