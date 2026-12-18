# Changelog

All notable changes to AutoBlockRefiller are documented here.
The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

## [1.5.4] - 2026-12-18

### Changed
- NeoForge and Forge: also for Minecraft 26.4.1.
- Requires Mycel 1.9.2 or newer.

## [1.5.3] - 2026-12-17

### Changed
- Fabric: also for Minecraft 26.4.1 (the 26.4 jar runs on it unchanged).
- Requires Mycel 1.9.1 or newer.

## [1.5.2] - 2026-12-11

### Added
- Forge support on Minecraft 26.4.

### Changed
- Requires Mycel 1.8.2 or newer.

## [1.5.1] - 2026-12-09

### Added
- NeoForge support on Minecraft 26.4.

### Changed
- Requires Mycel 1.8.1 or newer.

## [1.5.0] - 2026-12-08

### Added
- Minecraft 26.4 support on Fabric. Forge and NeoForge follow as soon as they support 26.4.

### Changed
- Requires Mycel 1.8.0 or newer.

## [1.4.0] - Unreleased

### Added
- Refills from shulker boxes: when your inventory has no loose stack left, the refill comes out of a shulker box you carry in your inventory or hotbar. Loose stacks still go first, and only that one stack leaves the box. On by default; off with `/autoblockrefiller set shulkerBoxes false`.
- The "Last stack" note counts the stacks waiting in your shulker boxes too.

## [1.3.0] - 2026-11-19

### Added
- In 11 languages: English, German, Spanish, French, Dutch, Brazilian Portuguese, Russian, Polish, Italian, Japanese and Simplified Chinese. Messages from the server reach each player in their own game language.

### Changed
- Needs Mycel 1.7.0.

## [1.2.0] - 2026-11-11

The winter update.

### Added
- Items you use up by right-clicking refill too: snowballs, eggs, ender pearls, firework rockets, bone meal, splash potions. They must match exactly (a splash potion of healing is never swapped for poison), and armour is never refilled. Off with `refillItems`.
- Winter: each refill gives a puff of snowflakes and a sleigh-bell chime, and snowballs always refill. On by default; off with `/autoblockrefiller set winter false`.
- `/autoblockrefiller` (also `/abr`): lists every setting; operators click a value to change it, or use `set <setting> <value>` and `reset <setting>|all`.
- `/autoblockrefiller toggle`: every player can turn refilling off or on just for themselves. Servers can disable this with `playerToggle`.
- A note above the hotbar when the last stack goes in and when you run out (`runningLowWarning`), and a quiet refill sound only you hear (`refillSound`).

### Changed
- Installed without Mycel, the game no longer refuses to start. The mod stays off, logs one warning, and tells every player who joins that Mycel is missing, with a download link. An outdated Mycel is still reported by the loader.

## [1.1.2] - 2026-11-04

### Changed
- Built for Mycel 1.6.1: chat messages get the new MyCelium look, and Mycel can share anonymous stats if you agree. What is sent: https://wiki.mycelium-gg.org/privacy#mycel-stats

### Added
- Anonymous stats (how often slots get refilled and with which blocks) so we know what to improve. They follow your answer on Mycel's stats screen; nothing else is asked. What is sent: https://wiki.mycelium-gg.org/privacy#stats-autoblockrefiller

## [1.1.1] - 2026-11-02

### Changed
- Settings screen: on/off settings now show their real state when it opens (fixed in Mycel).
- Built against the newest Fabric API, Forge and NeoForge, including the first stable NeoForge for 26.3.

## [1.1.0] - 2026-10-28

### Added

- Minecraft 26.2 and 26.1 (26.1, 26.1.1, 26.1.2) support. Each release now
  has jars for 26.3, 26.2 and 26.1 on Fabric, Forge and NeoForge; pick the
  ones named for your Minecraft.

### Changed

- Requires Mycel 1.5.1 (for the same Minecraft version).

## [1.0.4] - 2026-10-26

### Added

- An icon in the mod list on Fabric, Forge and NeoForge.

### Changed

- Requires Mycel 1.4.1.

## [1.0.3] - 2026-10-25

### Changed

- Requires Mycel 1.4.0. Operators now get one chat line per session when a
  MyCelium mod has an update, and `/mycel mods` marks it.

## [1.0.2] - 2026-10-19

### Changed

- Updated Mycel lib to 1.3.0: Mycel's chat messages now use the MyCelium wiki's
  red style.
- Checks for new versions through the MyCelium wiki (one log line when an
  update is out; turn off with `enableUpdateChecker` in `config/mycel.json`).

## [1.0.1] - 2026-10-07

### Changed

- Updated the Mycel shared library from 1.1.0 to 1.2.1
  (`com.github.MyCelium-GG:MyCel-Lib:1.2.1` via JitPack).
  No mod code changes were needed (the update is backwards compatible).
  This pulls in live config editing (`/mycel get/set/reset`) and the shared
  hex-styled `[Mycel]` message palette for `/mycel` output.
