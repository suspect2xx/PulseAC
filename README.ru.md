<div align="center">

# PulseAC

**Лёгкий standalone серверный античит для Minecraft 1.21.4 (Fabric)**

![Minecraft](https://img.shields.io/badge/Minecraft-1.21.4-22c55e?style=flat-square)
![Loader](https://img.shields.io/badge/Loader-Fabric-dbd0b4?style=flat-square)
![Java](https://img.shields.io/badge/Java-21-f97316?style=flat-square)
![Version](https://img.shields.io/badge/Version-0.1.0--alpha-3b82f6?style=flat-square)
![License](https://img.shields.io/badge/License-MIT-a855f7?style=flat-square)

[English](README.md) | **Русский** | [Українська](README.uk.md) | [Español](README.es.md)

[Что делает античит](docs/FEATURES.ru.md) • [Не вирус ли? / Безопасность](docs/SECURITY.ru.md) • [Changelog](CHANGELOG.md) • [Contributing](CONTRIBUTING.md) • [Релизы](https://github.com/suspect2xx/PulseAC/releases)

</div>

---

## О проекте

**PulseAC** — модульный серверный античит для **Minecraft 1.21.4 Fabric**, рассчитанный на современные PvP-серверы. Включает **20 проверок** (11 Combat + 9 Movement), лаг-компенсацию `PositionHistory` для `Reach`/`Hitbox`, умные исключения под **Wind Charge**, **Elytra**, **Ender Pearl** и **Mace**, настраиваемые автонаказания (`warn` / `check` / `ban`) и локализацию уведомлений (**RU / EN**).

- **Полностью standalone** — никаких привязанных координат, баз данных и лишних зависимостей (нужен только Fabric API).
- **Открытый и прозрачный код** — лицензия MIT, без обфускации и без каких-либо сетевых запросов. Подробнее: [Не вирус ли PulseAC? / Безопасность](docs/SECURITY.ru.md).

## Быстрый старт

1. Установи **Fabric Loader** (`>=0.16.0`) и **Fabric API** для **Minecraft 1.21.4** (Java 21).
2. Скачай `pulseac-0.1.0-alpha.jar` со страницы [Релизов](https://github.com/suspect2xx/PulseAC/releases/tag/v0.1.0-alpha).
3. Положи файл в папку `mods/` твоего сервера и запусти его.
4. Настрой пороги, наказания и язык в `config/pulseac.json`, затем выполни `/ac reload`.

> **Только для сервера:** игрокам **не нужно** ставить PulseAC в клиент.

## Список проверок (20)

| Категория | Проверки |
| :--- | :--- |
| **Combat (11)** | `Reach`, `Hitbox`, `Angle`, `Trigger`, `CPS`, `Rotation`, `AimGCD`, `AimAssist`, `AimAccel`, `AutoTotem`, `Crit` |
| **Movement (9)** | `Speed`, `Fly`, `Spider`, `Jesus`, `NoSlow`, `Velocity`, `BadPackets`, `NoFall`, `Timer` |

Подробное описание каждой проверки и механик: [docs/FEATURES.ru.md](docs/FEATURES.ru.md).

## Команды (`/ac`, `/pulse`, `/pulseac`)

Требуются права OP `2+` (в консоли сервера — без `/`).

| Команда | Описание |
| :--- | :--- |
| `/ac on` / `/ac off` | Глобально включить или выключить античит |
| `/ac lang ru` / `/ac lang en` | Переключить язык уведомлений (RU / EN) |
| `/ac alerts` | Включить/выключить уведомления для себя |
| `/ac checks` | Список всех 20 проверок и их статус |
| `/ac toggle <check>` | Включить/выключить конкретную проверку |
| `/ac status <player>` | Посмотреть VL и пинг игрока |
| `/ac reset <player>` | Сбросить накопленный VL игрока |
| `/ac exempt <player>` | Добавить/убрать игрока из исключений |
| `/ac reload` | Перезагрузить `config/pulseac.json` без рестарта |

## Сборка из исходников

Требуется **Java 21**:

```bash
git clone https://github.com/suspect2xx/PulseAC.git
cd PulseAC
./gradlew build
```

Готовый файл появится в `build/libs/pulseac-0.1.0-alpha.jar`.

## Лицензия

Распространяется под лицензией [MIT](LICENSE).
