# Is PulseAC a Virus? — Security & Transparency

**English** | [Русский](SECURITY.ru.md) | [Українська](SECURITY.uk.md) | [Español](SECURITY.es.md)

## Short Answer: No.

**PulseAC is 100% open-source, un-obfuscated, server-side Java code under the MIT License.** You can read every single line of code in this repository and build the exact `.jar` file yourself.

## What PulseAC Actually Touches

| Area | What PulseAC Does |
| :--- | :--- |
| **Network / Internet** | **NONE.** Makes zero outbound HTTP/socket connections, zero telemetry, zero update checks, zero Discord webhooks. |
| **File System** | Reads and writes **only one file**: `config/pulseac.json`. |
| **System / OS** | **NONE.** Executes no shell commands, accesses no environment variables, registry, or browser data. |
| **Player Clients** | **Server-side only.** Players do not download or run anything on their computers. |
| **Obfuscation** | **NONE.** All classes and methods are plain, readable Java. |

## Why Might an Antivirus Ever Flag a `.jar`?

Occasionally, automated scanners give generic false-positive warnings for brand-new Java archives downloaded from the internet that are not commercially code-signed. You can verify PulseAC safely:

1. **Inspect the source:** Browse all 27 Java files directly under `src/main/java/dev/pulseac/`.
2. **Build it yourself:** Run `./gradlew build` with Java 21 to generate your own jar locally.
3. **Check GitHub Actions:** Every push is compiled automatically from the public source code in `.github/workflows/build.yml`.

## Reporting Vulnerabilities

If you find a security issue or bypass, please open an issue on GitHub:
https://github.com/suspect2xx/PulseAC/issues
