# pulseac (Fabric 1.21.4)

Lightweight, standalone server-side anti-cheat for **Minecraft 1.21.4 Fabric** servers.

## Checks (20)
- **Combat (11):** `Reach` (lag-compensated), `Hitbox` (raycast against historical AABBs), `Angle`, `Trigger`, `CPS`, `Rotation`, `AimGCD`, `AimAssist`, `AimAccel`, `AutoTotem`, `Crit`
- **Movement (9):** `Speed`, `Fly`, `Spider`, `Jesus`, `NoSlow`, `Velocity`, `BadPackets`, `NoFall`, `Timer`

## Features
- **Lag Compensation:** Historical player AABB ring buffer (`PositionHistory`) for `Reach` and `Hitbox`.
- **Smart PvP Exemptions:** Wind Charge, Elytra fireworks, Ender Pearls, Mace hits, teleport transitions (`>8` blocks), water surface detection, login burst grace, and optional `MaceBot` fake-player detection.
- **Zero Map Coupling:** Pure anti-cheat with no hardcoded coordinates or external dependencies beyond Fabric API.

## Commands (`/ac`, `/mg`, `/pulseac`, OP level 2+)
- `/ac on` | `/ac off` — globally enable or disable checks
- `/ac alerts` — toggle real-time violation alerts
- `/ac checks` — list all checks and their state
- `/ac toggle <check>` — enable or disable an individual check
- `/ac status <player>` — view violation levels and ping
- `/ac reset <player>` — reset violation levels
- `/ac exempt <player>` — toggle player exemption
- `/ac reload` — reload `config/pulseac.json`

## Configuration
All thresholds and check toggles are stored in `config/pulseac.json`, generated automatically on first launch.

## Building
Requires **Java 21**.
```bash
gradle build
```
Compiled jar: `build/libs/pulseac-0.1.0-alpha.jar`

## License
MIT
