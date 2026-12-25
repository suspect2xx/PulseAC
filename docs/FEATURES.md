# What PulseAC Does — Features & Checks

**English** | [Русский](FEATURES.ru.md) | [Українська](FEATURES.uk.md) | [Español](FEATURES.es.md)

PulseAC inspects player movement packets (`PlayerMoveC2SPacket`), attack events, item usage, and offhand state transitions strictly on the **server side**.

## Combat Checks (11)

- **Reach** — Measures eye-to-AABB distance across a lag-compensated window (`PositionHistory`). Flags only if the attacker exceeds the limit against every historical box in their ping window.
- **Hitbox** — Performs a server-side raycast from eye position along the player's look vector against historical target AABBs. Detects expanded hitboxes even at normal reach distance.
- **Angle** — Checks the angle between look direction and target center beyond close melee collisions.
- **Trigger** — Tracks the time between a player's crosshair entering a living target and swinging. Flags repeated inhuman reaction streaks.
- **CPS** — Flags attack rates above the configured clicks-per-second limit.
- **Rotation** — Detects unnatural snap rotations with near-zero vertical delta on attack ticks.
- **AimGCD** — Checks mouse-sensitivity quantization (`gcd = (sens * 0.6 + 0.2)^3 * 8 * 0.15`) to catch unfixed or post-jittered AimAssist/KillAura rotations.
- **AimAssist** — Tracks yaw lock-on error and ultra-consistent smoothing while moving in combat (catches GCD-fixed AimAssist).
- **AimAccel** — Flags sharp acceleration followed by an instant stop (`snap-stop`) on attack ticks.
- **AutoTotem** — Flags impossibly fast offhand totem refills (`0–1` ticks after losing a totem).
- **Crit** — Flags packet crits that claim fall distance while standing on the ground.

## Movement Checks (9)

- **Speed** — Checks horizontal speed per tick respecting Speed potions, jump momentum, water, lava, elytra, and knockback exemptions.
- **Fly** — Checks upward gain and extended air hovering while exempting Elytra, Wind Charge, Jump Boost, Levitation, Slow Falling, ladders, and liquids (including near-surface checks).
- **Spider** — Flags climbing full vertical walls past normal jump apex (`airTicks >= 9`); ignores fences, walls, and stairs.
- **Jesus** — Flags walking/hovering over water or lava without a boat or swimming.
- **NoSlow** — Flags abnormally high horizontal speed while eating, blocking with a shield, or drawing a bow/crossbow.
- **Velocity** — Measures horizontal movement response after taking a melee hit to detect AntiKB / 0% velocity.
- **BadPackets** — Flags non-finite coordinates/rotations, `|pitch| > 90°`, and impossible sprinting with low hunger.
- **NoFall** — Flags large drops landing on solid non-safe blocks with near-zero server fall distance.
- **Timer** — Flags abnormal movement packet bursts per second.

## Exemptions & Lag Compensation

- **PositionHistory:** Keeps the last `15` AABB samples per player (`80–450ms` window) for `Reach` and `Hitbox`.
- **PvP Exemptions:** Wind Charge (`45t`), Elytra fireworks (`60t`), Ender Pearls (`20t`), Mace attacks (`35t`), knockback (`25t`), login grace (`80t`), and teleport transitions (`>8` blocks, `40t`).
- **Bot Exemption:** Automatically skips `MaceBot` fake players (`exemptMaceBot: true`) and any nicknames in `exemptNames`.

## Punishments Pipeline

All punishments are driven by configurable VL thresholds and commands in `config/pulseac.json` (placeholders: `%player%`, `%check%`, `%vl%`):
- **Warn** (`punishWarnEnabled`, default `VL >= 10.0`)
- **Check** (`punishCheckEnabled`, default `VL >= 20.0`)
- **Ban** (`punishBanEnabled`, default `VL >= 35.0`)
- **Kick** (`kickEnabled`, default `VL >= 50.0`)
- **Setback** (`setbackEnabled`, teleports back to last safe ground point on movement flags with `VL >= 3.0`)
