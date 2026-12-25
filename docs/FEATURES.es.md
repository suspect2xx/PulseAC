# Qué hace PulseAC — Funciones y comprobaciones

[English](FEATURES.md) | [Русский](FEATURES.ru.md) | [Українська](FEATURES.uk.md) | **Español**

PulseAC inspecciona paquetes de movimiento (`PlayerMoveC2SPacket`), ataques, uso de objetos y cambios de tótem únicamente en el **servidor**.

## Comprobaciones de Combate (11)

- **Reach** — distancia ojo-AABB usando historial de posiciones (`PositionHistory`).
- **Hitbox** — raycast del lado del servidor contra los AABB históricos del objetivo.
- **Angle** — comprueba el ángulo entre la mirada y el centro del objetivo.
- **Trigger** — mide el tiempo de reacción entre apuntar y golpear.
- **CPS** — detecta límites anormales de ataques por segundo.
- **Rotation** — detecta giros instantáneos antinaturales.
- **AimGCD** — comprueba el divisor GCD de la sensibilidad del ratón.
- **AimAssist** — detecta fijación de mira y suavizado sintético en movimiento.
- **AimAccel** — detecta aceleración brusca seguida de parada instantánea (`snap-stop`).
- **AutoTotem** — detecta recargas instantáneas de tótem en la mano secundaria (`0–1` ticks).
- **Crit** — detecta críticos falsos enviados por paquetes en el suelo.

## Comprobaciones de Movimiento (9)

- **Speed** — velocidad horizontal considerando pociones, saltos y empuje.
- **Fly** — elevación y flotación en el aire (respeta Elytra, Wind Charge y agua).
- **Spider** — escalada de muros verticales completos (ignora vallas y escaleras).
- **Jesus** — caminar sobre agua o lava sin bote ni natación.
- **NoSlow** — velocidad excesiva al comer, usar escudo o tensar arco/ballesta.
- **Velocity** — respuesta real al empuje tras un golpe (`AntiKB`).
- **BadPackets** — coordenadas `NaN`/`Infinity`, `|pitch| > 90°` y sprint imposible.
- **NoFall** — caídas sin daño registrado por el servidor.
- **Timer** — ráfagas anormales de paquetes de movimiento por segundo.

## Sanciones y Excepciones

Configurables en `config/pulseac.json` (`%player%`, `%check%`, `%vl%`): `Warn`, `Check`, `Ban`, `Kick`, `Setback`. Excepciones integradas para **Wind Charge**, **Elytra**, **Ender Pearl**, **Mace**, teletransportes y **MaceBot**.
