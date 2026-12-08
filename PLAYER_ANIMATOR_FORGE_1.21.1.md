# Player Animator compatibility — Forge 1.21.1

KenCraft's Forge build embeds the shared runtime from Player Animator 2.0.4+1.21.1.
The upstream artifact named `player-animation-lib-forge` for this Minecraft line
contains a NeoForge loader entry point, so it is not a drop-in Forge dependency.

## Port details

- Retains the upstream Player Animator API, keyframe engine, player mixins and access transformer.
- Replaces the loader event entry point with a Forge 1.21.1 MOD-bus subscriber that reloads the animation registry.
- Recompiles the player-access and animation-registry API classes using Forge client-side annotations.
- Supplies the binary-compatible optional platform helper expected by the upstream runtime. BendyLib model bending is disabled in this port; normal keyframe player animations remain available.
- Embeds the shared library classes in the KenCraft JAR and includes the upstream MIT license notice.
- Registers both KenCraft and Player Animator mixin configurations in the JAR manifest.
- Removes the separate `playeranimator` mod dependency from KenCraft's Forge `mods.toml`.

## Animation resources

Place animation JSON files under `assets/<namespace>/player_animations/`.
KenCraft's existing resources are under `assets/kencraft/player_animations/`.

## Installing the Forge build

Install the KenCraft Forge JAR with the Forge-compatible GeckoLib required by
KenCraft. Do not place the upstream NeoForge Player Animator 2.0.4+1.21.1 JAR
in a Forge instance: the Player Animator runtime is embedded in KenCraft.

The Gradle task `verifyPlayerAnimatorForgePort` checks the embedded API,
Forge event bridge, mixin registration, access transformer, license notice,
and absence of NeoForge class references.
