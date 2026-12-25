<div align="center">

# PulseAC

**Легкий standalone серверний античит для Minecraft 1.21.4 (Fabric)**

![Minecraft](https://img.shields.io/badge/Minecraft-1.21.4-22c55e?style=flat-square)
![Loader](https://img.shields.io/badge/Loader-Fabric-dbd0b4?style=flat-square)
![Java](https://img.shields.io/badge/Java-21-f97316?style=flat-square)
![Version](https://img.shields.io/badge/Version-0.1.0--alpha-3b82f6?style=flat-square)
![License](https://img.shields.io/badge/License-MIT-a855f7?style=flat-square)

[English](README.md) | [Русский](README.ru.md) | **Українська** | [Español](README.es.md)

[Що робить античит](docs/FEATURES.uk.md) • [Чи не вірус? / Безпека](docs/SECURITY.uk.md) • [Changelog](CHANGELOG.md) • [Contributing](CONTRIBUTING.md) • [Релізи](https://github.com/suspect2xx/PulseAC/releases)

</div>

---

## Про проєкт

**PulseAC** — модульний серверний античит для **Minecraft 1.21.4 Fabric**, створений для сучасних PvP-серверів. Містить **20 перевірок** (11 Combat + 9 Movement), лаг-компенсацію `PositionHistory` для `Reach`/`Hitbox`, розумні виключення для **Wind Charge**, **Elytra**, **Ender Pearl** і **Mace**, гнучкі автопокарання та перемикання мови (**RU / EN**).

- **Повністю standalone** — без прив'язаних координат, баз даних чи зайвих плагінів (потрібен лише Fabric API).
- **Прозорий код** — ліцензія MIT, жодної обфускації чи мережевої телеметрії. Детальніше: [Чи не вірус PulseAC? / Безпека](docs/SECURITY.uk.md).

## Швидкий старт

1. Встанови **Fabric Loader** (`>=0.16.0`) та **Fabric API** для **Minecraft 1.21.4** (Java 21).
2. Завантаж `pulseac-0.1.0-alpha.jar` зі сторінки [Релізів](https://github.com/suspect2xx/PulseAC/releases/tag/v0.1.0-alpha).
3. Поклади файл у папку `mods/` сервера та запусти його.
4. Налаштуй пороги та команди в `config/pulseac.json`, після чого виконай `/ac reload`.

> **Лише для сервера:** гравцям **не потрібно** встановлювати PulseAC на клієнт.

## Перевірки (20)

| Категорія | Перевірки |
| :--- | :--- |
| **Combat (11)** | `Reach`, `Hitbox`, `Angle`, `Trigger`, `CPS`, `Rotation`, `AimGCD`, `AimAssist`, `AimAccel`, `AutoTotem`, `Crit` |
| **Movement (9)** | `Speed`, `Fly`, `Spider`, `Jesus`, `NoSlow`, `Velocity`, `BadPackets`, `NoFall`, `Timer` |

Детальний опис кожної перевірки: [docs/FEATURES.uk.md](docs/FEATURES.uk.md).

## Команди (`/ac`, `/pulse`, `/pulseac`)

Потрібні права OP `2+` (у консолі сервера — без `/`).

| Команда | Опис |
| :--- | :--- |
| `/ac on` / `/ac off` | Глобально увімкнути або вимкнути античит |
| `/ac lang ru` / `/ac lang en` | Змінити мову сповіщень (RU / EN) |
| `/ac alerts` | Увімкнути/вимкнути сповіщення для себе |
| `/ac checks` | Список усіх 20 перевірок |
| `/ac toggle <check>` | Увімкнути/вимкнути окрему перевірку |
| `/ac status <player>` | Переглянути VL та пінг гравця |
| `/ac reset <player>` | Скинути VL гравця |
| `/ac exempt <player>` | Додати/прибрати гравця з виключень |
| `/ac reload` | Перезавантажити `config/pulseac.json` |

## Ліцензія

Поширюється під ліцензією [MIT](LICENSE).
