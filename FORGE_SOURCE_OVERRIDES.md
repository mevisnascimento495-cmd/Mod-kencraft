# Intentional Forge source overrides

The Forge migration keeps a small set of Java sources different from the archived NeoForge baseline in `src/main/java`. These are loader-specific implementations or compatibility adapters and must not be overwritten with their NeoForge counterparts.

- `br/mevis/kencraft/KenCraft.java` — Forge mod entry point and Forge mod event bus bootstrap.
- `br/mevis/kencraft/client/KenCraftClient.java` — Forge client lifecycle and key/render registration.
- `br/mevis/kencraft/client/KenCraftClientEvents.java` — Forge client tick/input event integration.
- `br/mevis/kencraft/client/KenCraftEntityRenderers.java` — Forge renderer event API and Forge-specific entity texture registrations.
- `br/mevis/kencraft/client/KikanLayer.java` — uses the shared `KIKAN_MODEL_TEXTURE` constant so player and NPC Kikan layers use the same 128x128 atlas.
- `br/mevis/kencraft/client/KenCraftMenuScreens.java` — Forge client setup and menu-screen registration.
- `br/mevis/kencraft/client/KenCraftStatusHud.java` — Forge layered HUD API.
- `br/mevis/kencraft/client/KikanSpecialRendererRegistration.java` — Forge player-skin renderer registration API.
- `br/mevis/kencraft/client/OnokiRenderer.java` — renderer registration is consolidated into the Forge renderer registrar.
- `br/mevis/kencraft/client/PlayerLocomotionAnimations.java` — internal Forge player-model keyframe adapter in place of the NeoForge PAL-based integration.
- `br/mevis/kencraft/client/SpiritualStateClient.java` — Forge player-skin renderer API.
- `br/mevis/kencraft/client/UnarmedCombatAnimations.java` — internal Forge-compatible keyframe animation and impact timing integration.
- `br/mevis/kencraft/data/ModAttachments.java` — Forge capability-backed player data keys replace NeoForge attachments.
- `br/mevis/kencraft/event/KenCraftSetCommand.java` — Forge event bus imports and subscriber registration.
- `br/mevis/kencraft/event/KenCraftStatEffects.java` — Forge tick and living-damage event APIs.
- `br/mevis/kencraft/event/KenCraftVanillaHostileSpawnBlocker.java` — Forge spawn event result API.
- `br/mevis/kencraft/event/ParadiseController.java` — Forge registry-object holder access.
- `br/mevis/kencraft/event/SpiritualStateTicker.java` — Forge player tick event and registry-object holder access.
- `br/mevis/kencraft/mixin/PlayerModelMixin.java` — Forge player animation hooks for locomotion, Jio, unarmed combat and katana.

The Gradle task `verifyForgeMigrationSources` enforces this list: all other migrated sources must exactly match their canonical source counterpart. Adding a new exception requires a code review and an explanatory entry here.
