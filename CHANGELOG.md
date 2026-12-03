# EcoTaleIncome — Changelog

## v1.3.12 — 2026-10-20

### Changed
- Updated the build target and minimum supported Hytale server version to **0.7.2**.
- Fixed hidden command permission gates by disabling them in constructors, before subcommands are attached.
- Unified LuckPerms, HyperPerms and native permission checks. Explicit denials remain authoritative; provider wildcards and contexts are resolved by the permission provider.
- Corrected optional dependency identifiers and allowed Ecotale or EconomyAPI as alternative economy backends.
- Level-based multipliers now recognize the current EndlessLeveling plugin identifier.
- Removed wildcard retries that could override an explicit denial when calculating VIP bonuses.
- Version information and metrics now use the manifest version.

---


## v1.3.11 — 2026-09-06

### Changed
- **Updated for Hytale server 0.6.2.** Now compiles against the real 0.6.2 server jar.
- Command permission handling migrated to the new 0.6.2 API: the plugin now calls `requireNoPermission()` **before** registration (0.6.2 forbids permission changes after a command is registered, and `requirePermission(null)` became ambiguous with the new `PermissionQuery` overload). Behaviour is unchanged — the documented plugin permission nodes remain authoritative for non-OP players.

---

## v1.3.10 — 2026-07-24

### Fixed
- **Permissions work again for non-OP players.** Server 0.5.7 auto-generates a hidden permission node for every command and sub-command and denies execution outright when the sender lacks it — so players who were granted the documented plugin nodes (via **LuckPerms**, **HyperPerms** or `permissions.json`) were rejected before this plugin's own permission checks ever ran. Only OP (`*`) worked. Those generated nodes are now cleared, so the documented permissions are authoritative again.
- **Permission lookups now consult the server's native `PermissionsModule` first**, so grants from LuckPerms, HyperPerms and any other registered permission provider resolve consistently everywhere — commands, GUIs, station interactions and VIP multipliers.

---

## v1.3.9 — 2026-07-24

### Fixed
- **Full compatibility with Hytale server 0.5.7.**
- Income listeners (mining, woodcutting, farming, block placing) migrated to the JOML vector API (`org.joml.Vector3i`) and the updated ECS component queries.
- Mob-kill rewards updated to the new component-type generics.
- Player messaging and permission checks now go through the `PlayerRef` API.

### Changed
- Action-bar income popups now fall back to chat — Hytale 0.5.7 removed the server-side action-bar API.
- The build now compiles against the real 0.5.7 server jar instead of outdated API stubs.

---

## v1.3.0 — 2026-02-22

### Added
- Native ECS death detection system (`MobDeathSystem`) for mob kill rewards.
- Mob kill rewards now work with **MMOSkillTree**, **EndlessLeveling**, and any other level provider.
- RPG Leveling remains the preferred strategy (provides entity level data for level-scaled rewards).
- Automatic native ECS fallback when RPG Leveling is not installed.

---

## v1.2.6 — 2026-02-21

### Changed
- Updated README badges to current version.

---

## v1.2.5 — 2026-02-17

### Added
- Support for EndlessLeveling and MMOSkillTree level providers.
- Support for economy plugins: TheEconomy, HyEssentialsX, VaultUnlocked via EconomyAPI.

### Changed
- All providers use reflection without compile-time dependencies.
- `MMOSkillTreeProvider` caches ECS Store/Ref for performance.

---

## v1.2.4 — 2026-02-15

### Changed
- Refactored income logic in preparation for provider architecture.
- LuckPerms is now an optional dependency.

---

## v1.2.3 — 2026-02-13

### Added
- Level-scaled income based on player level (RPG Leveling).
- Support for 4 income sources: mobs, ores, wood, crops.
