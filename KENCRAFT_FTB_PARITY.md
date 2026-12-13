# KenCraft FTB — Functional parity tracker

## Project contract

KenCraft FTB is one integrated module inside the existing KenCraft Forge 1.21.1 mod.
It does not introduce a second Forge mod ID or a separately installed jar.

The implementation is clean-room: it reproduces documented player-facing mechanics
without copying or redistributing source code from FTB projects.

Target environment:
- Minecraft 1.21.1
- Minecraft Forge 52.1.20
- Java 21
- Existing KenCraft Forge branch

## FTB Teams

- [x] Module entry point registered in KenCraft startup.
- [x] Persistent player-party and server-team records.
- [x] List and information commands.
- [x] Party creation, invite, public/invite-only join, leave and disband.
- [x] Member kick and leadership transfer.
- [x] Team description and team chat.
- [x] Server team create/delete and administrator force-disband.
- [x] Bilateral team alliances.
- [x] Team color setting.
- [x] Initial party role model (Owner/Officer/Member), persisted role assignments, promotion/demotion, and role-gated member/settings/alliance actions.
- [ ] Granular custom permission nodes and server-team permission/property management.
- [ ] Server-team permission/property management.
- [ ] Rich team management GUI.
- [ ] Remaining documented edge cases and FTB API compatibility.

## FTB Chunks

- [x] Persistent claims stored by dimension and chunk coordinates.
- [x] Single-chunk and radius claim/unclaim operations.
- [x] Unclaim-all command.
- [x] Shared claim ownership for members of the same party.
- [x] Allied-team access to claimed chunks.
- [x] Protection against unauthorized block breaking, placing, block interaction, left-click actions and entity interaction.
- [x] Per-team allied access rules for block breaking, placing and interaction, configurable by team leaders/officers.
- [x] Mob griefing protection for claimed chunks, including mob-originated explosions that affect neighboring claims.

Protection rule semantics: claim owners and their own party keep access. Unaffiliated players remain blocked. The four team flags control what allied parties may do; mob griefing is independently controlled by the claim owner's team.
- [x] Configured default claim limit (100) and force-load limit (25).
- [x] Persistent force-load state using vanilla chunk tickets.
- [x] Player waypoints and automatically recorded death waypoints.
- [x] Admin unclaim-everything and admin waypoint teleport.
- [x] Fullscreen chunk-claim map opened with M; current-dimension claims are shown with team colors and owner labels.
- [x] Personal waypoints shown on the map; force-loaded claims receive a marker.
- [x] Map panning by dragging, zoom by mouse wheel, and selected-chunk ownership details.
- [ ] Terrain/biome map rendering and exploration texture cache.
- [x] Minimap overlay with live chunk/player positioning, claim colors, personal/death waypoints, persisted visibility preference and configurable H keybind.
- [ ] Map-based claim editing and map settings.
- [ ] Shared/team waypoint visibility.
- [ ] Complete admin quota/claim-as command surface and all documented integrations.

The fullscreen view is a territory/claim map. It does not yet render terrain, biome textures, or unexplored/explored terrain.

## FTB Essentials

- [x] Persistent homes with a default limit of one home per player.
- [x] Set, visit, delete and list home commands.
- [x] TPA and TPAHere requests with accept/deny and expiry.
- [x] Persistent back-location history for KenCraft FTB teleports.
- [x] Server spawn and administrator set-spawn command.
- [x] Random teleport with safe-position checks and configurable command radius.
- [x] Server warps: set, delete, list and teleport.
- [x] Kits captured from player inventory, shown, listed, delivered and deleted.
- [x] Kit cooldowns, cooldown reset and login autogrant.
- [ ] Per-command configuration, permission integration, warmups and cooldown overrides.
- [ ] Remaining administrator utility commands (offline teleport, invsee, mute, fly/speed/god, etc.).
- [ ] Virtual inventories and utility GUIs.
- [ ] Full parity for kit sources and kit management workflows.

## Quality gates

- [x] All systems registered inside the single KenCraft FTB module.
- [x] Authoritative persistent state stored server-side.
- [ ] Successful Forge build and JAR validation with FTB map regression checks.
- [ ] Targeted in-game test on Forge 1.21.1.
- [ ] Multiplayer test covering party membership, allies, claim protection and teleports.

A successful CI build validates compilation and packaging only. It does not replace
the in-game and multiplayer checks above. The checked items describe the code surface
implemented in this branch; unchecked items are not part of this test build.
