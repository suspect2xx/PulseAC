# Contributing to PulseAC

Contributions, false-positive reports, and new check ideas are welcome!

## Adding a New Check

1. Create a class extending `dev.pulseac.checks.Check` inside:
   - `src/main/java/dev/pulseac/checks/combat/` for combat checks
   - `src/main/java/dev/pulseac/checks/movement/` for movement/packet checks
2. Override `onMove(...)` or `onAttack(...)` and call `flag(...)` with clear diagnostic details.
3. Register the check in `CheckManager.registerChecks()` and add its default toggle in `GuardConfig.ensureDefaults()`.
4. Keep checks server-side only, with zero external dependencies beyond Fabric API.

## Pull Request Guidelines

- Run `./gradlew build` locally with Java 21 before opening a PR.
- Keep commits focused and describe the check or fix clearly (include test notes for false positives when possible).
- No obfuscation, telemetry, or hardcoded server coordinates.
