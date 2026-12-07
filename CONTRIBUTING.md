# Contributing to Physics Practical

Thank you for contributing to **Physics Practical**!

## Development Requirements
- **JDK:** 21 (Temurin recommended; minimum JDK 17)
- **Android SDK:** `platforms;android-36.1`, `build-tools;36.1.0` (or `36.0.0`), `platform-tools`
- **Gradle:** Wrapper `9.3.1` (`./gradlew`)

## Architecture & Style Guidelines
- **Kotlin + Jetpack Compose Foundation only:** Do not introduce `androidx.compose.material3` dependencies or components. All UI components live under `app/src/main/java/com/example/ui/` and follow the Braun / Swiss Laboratory Instrument design tokens in `BraunTokens.kt`.
- **Offline-first Room SQLite:** Keep all exam and evaluation persistence local with proper foreign-key cascade rules and `@Transaction` atomicity.
- **No hardcoded secrets or keystores:** Never commit `.jks`, `.keystore`, `.p12`, or `.env` files.
- **Performance:** Keep dashboard list items immutable (`@Immutable`), avoid continuous per-row recompositions, and run filtering/telemetry transformations off the main thread.

## Before Opening a Pull Request
1. Run the JVM & Robolectric unit test suite:
   ```bash
   ./gradlew :app:testDebugUnitTest
   ```
2. Verify both Debug and Release builds succeed:
   ```bash
   ./gradlew :app:assembleDebug
   ```
3. Keep PRs focused and include unit tests in `ExampleRobolectricTest.kt` for any database, rubric, or PDF rendering changes.
