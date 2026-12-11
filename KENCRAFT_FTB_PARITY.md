# KenCraft FTB — Functional parity tracker

## Project contract

KenCraft FTB is one integrated module inside the existing KenCraft Forge 1.21.1 mod.
It does not introduce a second Forge mod ID or a separately installed jar.

The implementation is clean-room: it may reproduce publicly documented behavior
and user-visible mechanics, but it must not copy or redistribute source code from
FTB projects without permission from their rights holders.

Target environment:
- Minecraft 1.21.1
- Minecraft Forge 52.1.20
- Java 21
- Existing KenCraft Forge branch

## FTB Teams parity

Documented behavior to reproduce:
- Player team creation, management and deletion.
- Team invitations and membership.
- Team join policy: public/free-to-join or invite-only.
- Team description, display name and color.
- Team permissions and settings.
- Team chat through commands and an in-game GUI.
- Team allies.
- Server-owned teams and administrator management.
- Chunk protection settings exposed by Teams when Chunks is present:
  mob griefing, block breaking, block placing and block interaction.

Implementation status:
- [x] Module entry point registered in KenCraft startup.
- [x] Persistent server-side team data model.
- [x] Party and server team records.
- [x] Basic command path: list, info, create, invite, join, leave, kick,
      leadership transfer, disband, description, public/invite-only setting,
      team chat and server-team administration.
- [ ] Full role/permission model and command permission nodes.
- [ ] Team color editing and complete alliance workflow.
- [ ] Complete in-game team management GUI.
- [ ] Complete documented command behavior and edge-case parity.
- [ ] Team API integration with Chunks protection and claim ownership.

## FTB Chunks parity

Documented behavior to reproduce:
- Chunk claiming and unclaiming, including area/radius operations.
- Team and ally access to claimed chunks.
- Protection of blocks, interactions and mob griefing.
- Offline chunk loading with configurable limits and expiry behavior.
- Minimap and fullscreen map.
- Waypoints and death waypoints.
- Administrative claim, unclaim, bypass, limits and force-load management.
- Map settings, overlays and claim information.

Implementation status:
- [ ] Not started. The Teams data model already reserves the team settings
      and ally references needed by the Chunks integration.

## FTB Essentials parity

Documented behavior to reproduce:
- Homes and home limits.
- TPA and TPAHere requests with accept/deny.
- Back/teleport history, spawn, random teleport and warps.
- Administrative teleport and player utility commands.
- Kits, kit cooldowns and autogrant.
- Virtual inventories and utility GUIs.
- Per-command configuration, cooldowns and warmups.
- Permission integration and server administration features.

Implementation status:
- [ ] Not started.

## Quality gates

- Keep all three systems inside the single KenCraft FTB module.
- Preserve the documented command names and expected player workflows.
- Keep authoritative state on the server; clients only request actions and render
  server-approved data.
- Persist data with world/server save data and validate all permissions on server.
- Do not mark a feature complete until compilation and targeted in-game tests pass.
- Do not describe a subset as full FTB parity.
