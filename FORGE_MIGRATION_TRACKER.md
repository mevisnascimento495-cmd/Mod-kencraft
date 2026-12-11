# KenCraft Forge — migration tracker

Target: Minecraft 1.21.1, Forge 52.1.20, Java 21.
Active migration branch: `forge/kencraft-completion-1.21.1`.

## Current status

- [x] ForgeGradle configuration and Forge `mods.toml`.
- [x] GeckoLib Forge dependency.
- [x] Forge source generation and compilation.
- [x] Required-source coverage validation.
- [x] Re-synchronized the canonical `src/main/java` snapshot with the current repository `main` (including the two newer Java sources).
- [x] Updated the migrated Rinka spawn logic to match the current main branch: Rank C chance `0.001D` (0.1%); Rank D/E combined chance remains `0.09D`.
- [x] Added exact source-parity validation for all migrated Java files, with a small explicit allowlist for intentional Forge-specific implementations.
- [x] Preserved the shared Forge Kikan atlas reference between player and NPC rendering after the resource validator caught the mismatch.
- [x] Player-data capability adapter, codec persistence, synchronization and clone/death copy logic.
- [x] Legacy NeoForge attachment import bridge is present in source.
- [x] Main gameplay systems are included in the Forge compilation: player progress, Jio, Kikan/Kikakogou, spiritual state, clans, talents, ARF/Onoki missions, NPCs, menus, screens, HUD and world structures.
- [x] GeckoLib entity/Kikan animation resources are included.
- [x] Internal player keyframe animation adapter and Katana Comum pose are included.
- [x] Player keyframe clip cache is rebuilt on client resource-pack reloads.

## Manual game testing

The project maintainer reports having completed multiple in-game tests on the Forge build and observed no failures. This is recorded as user-reported validation; no independent test session or complete test matrix was performed by the assistant.

The separate migration of saved player attachments from an existing NeoForge world remains unverified against a backed-up world. General gameplay testing does not by itself prove that legacy NBT import path.

## Animation review

The Forge source uses a KenCraft-owned keyframe adapter for player locomotion and unarmed attacks, a Katana Comum-specific player pose, and GeckoLib for animated entity/Kikan models. The NPC combat cycle currently implements a 10-second opening sprint, three ordinary strikes, three follow-up strikes, and a 5-second recovery. Source review did not reveal a confirmed regression requiring changes to this cycle, so its tested behavior was preserved.

The player keyframe adapter supports rotation/position keyframes on the vanilla player model parts. It is not a full implementation of every Player Animator Library feature: Molang, custom pivot bones, effect keyframes and guaranteed interoperability/blending with arbitrary third-party player-animation mods are not promised.

## CI

A successful baseline CI run was recorded before the latest source synchronization: workflow run `48698754067` on the previous completion-branch head. The post-synchronization commit must pass the Forge workflow before this branch is treated as build-verified.

## Remaining verification

- [ ] Confirm the current post-sync Forge CI run succeeds.
- [ ] Test importing a copy of a real NeoForge world if backward save migration is required.
- [ ] Keep the explicit Forge source override list and its rationale synchronized with the code.

## Known scoped omission

A legacy shop flow and its related content were not included in this completion pass. This does not mean the currently registered Artifact Shop screen/menu code is absent; the omission refers to the separate legacy flow documented in the migration work.

## Release gate

The branch is not merged into `main`. A release candidate requires a fresh successful Forge CI build and confirmation of any required legacy-save migration test. The maintainer's in-game testing report is acknowledged, but CI compilation and save-format migration are separate checks.
