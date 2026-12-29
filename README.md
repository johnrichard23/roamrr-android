# Roamrr Android

Native Kotlin + Jetpack Compose client for Roamrr.

## Modules

- `:app` — Application shell, hand-written `AppContainer`, Navigation, and feature screens.
- `:core` — Pure Kotlin/JVM domain primitives: money math (integer minor units + `BigDecimal`), mutation envelopes, and `AppEnvironment`.
- `:persistence` — Offline outbox models, retry policy, and sync state (Room storage plugs in here).
- `:networking` — Environment-validated Supabase configuration and HTTP/RPC client layer.
- `:design` — Material 3 theme (`RoamrrTheme`), color/type/spacing/motion tokens, and contrast checks.

## Environments

| Flavor | Application ID | Backend |
|---|---|---|
| `dev` | `com.roamrr.dev` | Local Supabase (`http://10.0.2.2:54321`) |
| `uat` | `com.roamrr.uat` | Cloud UAT project |
| `prod` | `com.roamrr` | Cloud Prod project |

Copy `secrets.example.properties` to `secrets.properties` before building against a real backend. Real keys are git-ignored.

## Fonts

Place the `Newsreader` and `Plus Jakarta Sans` font files in `design/src/main/res/font/` and wire them in `RoamrrTheme.kt`.

## Running Tests

```bash
./gradlew :core:test :persistence:test :networking:test
```
