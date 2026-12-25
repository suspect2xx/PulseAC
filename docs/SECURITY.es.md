# ¿Es PulseAC un virus? — Seguridad y transparencia

[English](SECURITY.md) | [Русский](SECURITY.ru.md) | [Українська](SECURITY.uk.md) | **Español**

## Respuesta corta: no.

**PulseAC es un mod 100% de código abierto, sin ofuscación y del lado del servidor bajo licencia MIT.** Cualquiera puede revisar cada línea y compilar el archivo `.jar` por sí mismo.

## A qué accede exactamente PulseAC

| Área | Actividad |
| :--- | :--- |
| **Red / Internet** | **NINGUNA.** Cero conexiones salientes, cero telemetría, cero webhooks. |
| **Sistema de archivos** | Solo lee y escribe **un archivo**: `config/pulseac.json`. |
| **Sistema operativo** | **NINGUNA.** No ejecuta comandos del sistema ni accede a datos personales. |
| **Clientes de jugadores** | **Solo servidor.** Los jugadores no instalan nada. |
| **Ofuscación** | **NINGUNA.** Código Java claro y legible. |

## Cómo verificarlo tú mismo

1. Revisa el código fuente en `src/main/java/dev/pulseac/`.
2. Compílalo localmente con `./gradlew build` (Java 21).
3. Consulta la compilación automática en **GitHub Actions** (`.github/workflows/build.yml`).
