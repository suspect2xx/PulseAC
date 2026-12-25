<div align="center">

# PulseAC

**Anti-cheat ligero e independiente del lado del servidor para Minecraft 1.21.4 (Fabric)**

![Minecraft](https://img.shields.io/badge/Minecraft-1.21.4-22c55e?style=flat-square)
![Loader](https://img.shields.io/badge/Loader-Fabric-dbd0b4?style=flat-square)
![Java](https://img.shields.io/badge/Java-21-f97316?style=flat-square)
![Version](https://img.shields.io/badge/Version-0.1.0--alpha-3b82f6?style=flat-square)
![License](https://img.shields.io/badge/License-MIT-a855f7?style=flat-square)

[English](README.md) | [Русский](README.ru.md) | [Українська](README.uk.md) | **Español**

[Qué hace PulseAC](docs/FEATURES.es.md) • [¿Es un virus? / Seguridad](docs/SECURITY.es.md) • [Changelog](CHANGELOG.md) • [Contributing](CONTRIBUTING.md) • [Releases](https://github.com/suspect2xx/PulseAC/releases)

</div>

---

## Descripción

**PulseAC** es un anti-cheat modular para servidores **Minecraft 1.21.4 Fabric** diseñado para PvP moderno. Incluye **20 comprobaciones** (11 de Combate + 9 de Movimiento), compensación de lag (`PositionHistory`) para `Reach`/`Hitbox`, excepciones inteligentes para **Wind Charge**, **Elytra**, **Ender Pearl** y **Mace**, sanciones automáticas configurables y alertas en **RU / EN**.

- **100% independiente** — sin coordenadas fijas, sin base de datos ni dependencias extra (solo Fabric API).
- **Código abierto y auditable** — licencia MIT, sin ofuscación y sin conexiones de red. Ver [¿Es un virus? / Seguridad](docs/SECURITY.es.md).

## Inicio rápido

1. Instala **Fabric Loader** (`>=0.16.0`) y **Fabric API** para **Minecraft 1.21.4** (Java 21).
2. Descarga `pulseac-0.1.0-alpha.jar` desde [Releases](https://github.com/suspect2xx/PulseAC/releases/tag/v0.1.0-alpha).
3. Copia el archivo en la carpeta `mods/` de tu servidor e inícialo.
4. Ajusta los umbrales y comandos en `config/pulseac.json` y ejecuta `/ac reload`.

> **Solo servidor:** los jugadores **no** necesitan instalar PulseAC en su cliente.

## Comprobaciones (20)

| Categoría | Comprobaciones |
| :--- | :--- |
| **Combate (11)** | `Reach`, `Hitbox`, `Angle`, `Trigger`, `CPS`, `Rotation`, `AimGCD`, `AimAssist`, `AimAccel`, `AutoTotem`, `Crit` |
| **Movimiento (9)** | `Speed`, `Fly`, `Spider`, `Jesus`, `NoSlow`, `Velocity`, `BadPackets`, `NoFall`, `Timer` |

Detalles completos en [docs/FEATURES.es.md](docs/FEATURES.es.md).

## Comandos (`/ac`, `/pulse`, `/pulseac`)

Requiere OP nivel `2+` (en consola sin `/`).

| Comando | Descripción |
| :--- | :--- |
| `/ac on` / `/ac off` | Activa o desactiva globalmente el anti-cheat |
| `/ac lang ru` / `/ac lang en` | Cambia el idioma de las alertas (RU / EN) |
| `/ac alerts` | Activa o desactiva tus alertas en tiempo real |
| `/ac checks` | Lista las 20 comprobaciones y su estado |
| `/ac toggle <check>` | Activa o desactiva una comprobación |
| `/ac status <player>` | Muestra el VL y ping del jugador |
| `/ac reset <player>` | Reinicia el VL del jugador |
| `/ac exempt <player>` | Añade o quita a un jugador de la lista de excepciones |
| `/ac reload` | Recarga `config/pulseac.json` sin reiniciar |

## Licencia

Distribuido bajo la licencia [MIT](LICENSE).
