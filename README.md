<div align="center">

# PulseAC

**Lightweight, standalone server-side anti-cheat for Minecraft 1.21.4 Fabric servers**

![Minecraft](https://img.shields.io/badge/Minecraft-1.21.4-22c55e?style=flat-square)
![Loader](https://img.shields.io/badge/Loader-Fabric-dbd0b4?style=flat-square)
![Java](https://img.shields.io/badge/Java-21-f97316?style=flat-square)
![Version](https://img.shields.io/badge/Version-0.1.0--alpha-3b82f6?style=flat-square)
![License](https://img.shields.io/badge/License-MIT-a855f7?style=flat-square)

**English** | [Русский](README.ru.md) | [Українська](README.uk.md) | [Español](README.es.md)

[Features](docs/FEATURES.md) • [Is it safe? / Security](docs/SECURITY.md) • [Changelog](CHANGELOG.md) • [Contributing](CONTRIBUTING.md) • [Releases](https://github.com/suspect2xx/PulseAC/releases)

</div>

---

## Overview

**PulseAC** is a modular, server-side Fabric anti-cheat built for modern Minecraft **1.21.4** PvP servers. It includes **20 checks** (11 Combat + 9 Movement), lag-compensated `PositionHistory` hitboxes, smart exemptions for modern PvP mechanics (Wind Charge, Elytra fireworks, Ender Pearls, Mace hits), configurable automatic punishments, and **Russian / English** alert localization.

- **Pure standalone** — no hardcoded world coordinates, no database, no external plugins required beyond Fabric API.
- **Transparent & auditable** — clean MIT-licensed Java source code, zero obfuscation, zero network telemetry. Read [Is PulseAC safe? / Security](docs/SECURITY.md).

## Quick Start

1. Install **Fabric Loader** (`>=0.16.0`) and **Fabric API** for Minecraft **1.21.4** (Java 21).
2. Download `pulseac-0.1.0-alpha.jar` from [Releases](https://github.com/suspect2xx/PulseAC/releases/tag/v0.1.0-alpha).
3. Place the jar into your server's `mods/` folder and start the server.
4. Configure thresholds, punishments, and language inside `config/pulseac.json`, then run `/ac reload`.

> **Server-side only:** players do **not** need to install PulseAC on their clients.

## Checks Summary (20)

| Category | Checks |
| :--- | :--- |
| **Combat (11)** | `Reach`, `Hitbox`, `Angle`, `Trigger`, `CPS`, `Rotation`, `AimGCD`, `AimAssist`, `AimAccel`, `AutoTotem`, `Crit` |
| **Movement (9)** | `Speed`, `Fly`, `Spider`, `Jesus`, `NoSlow`, `Velocity`, `BadPackets`, `NoFall`, `Timer` |

For detailed descriptions of every check, exemptions, and lag compensation, see [docs/FEATURES.md](docs/FEATURES.md).

## Commands (`/ac`, `/pulse`, `/pulseac`)

Requires OP level `2+` (also works from the server console without `/`).

| Command | Description |
| :--- | :--- |
| `/ac on` / `/ac off` | Globally enable or disable all checks |
| `/ac lang ru` / `/ac lang en` | Switch alert & message language (RU / EN) |
| `/ac alerts` | Toggle real-time violation alerts for yourself |
| `/ac checks` | List all 20 checks and their ON/OFF status |
| `/ac toggle <check>` | Enable or disable a specific check |
| `/ac status <player>` | View a player's violation levels (VL) and ping |
| `/ac reset <player>` | Clear a player's accumulated VL |
| `/ac exempt <player>` | Add or remove a player from the exemption list |
| `/ac reload` | Reload `config/pulseac.json` without restarting |

## Building from Source

Requires **Java 21**:

```bash
git clone https://github.com/suspect2xx/PulseAC.git
cd PulseAC
./gradlew build
```

Output artifact: `build/libs/pulseac-0.1.0-alpha.jar`.

## License

Released under the [MIT License](LICENSE).
