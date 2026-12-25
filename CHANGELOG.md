# Changelog

All notable changes to **PulseAC** are documented here.

## [v0.1.0-alpha] - 2026-12-25

### Added
- **Combat Checks (11):** `Reach` (lag-compensated), `Hitbox` (historical AABB raycast), `Angle`, `Trigger`, `CPS`, `Rotation`, `AimGCD`, `AimAssist`, `AimAccel`, `AutoTotem`, `Crit`.
- **Movement Checks (9):** `Speed`, `Fly`, `Spider`, `Jesus`, `NoSlow`, `Velocity`, `BadPackets`, `NoFall`, `Timer`.
- **Lag Compensation:** `PositionHistory` ring buffer (`15` samples) for accurate `Reach` and `Hitbox` detection.
- **Smart PvP Exemptions:** Wind Charge, Elytra fireworks, Ender Pearls, Mace hits, teleports (`>8` blocks), water surface detection, login grace, and optional `MaceBot` fake-player detection.
- **Configurable Punishments:** Command-based `warn`, `check`, and `ban` actions with `%player%`, `%check%`, and `%vl%` placeholders.
- **Admin Commands:** `/ac` (`/pulse`, `/pulseac`) — `on`, `off`, `lang ru|en`, `alerts`, `checks`, `toggle`, `status`, `reset`, `exempt`, `reload`.
- **Multilingual Docs:** README, feature reference, and security transparency docs in English, Russian, Ukrainian, and Spanish.
