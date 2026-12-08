# Telegram authorization setup

GhostGram uses Telegram's official TDLib client library for user authorization. Telegram phone codes and optional 2FA passwords must be entered only inside GhostGram's official TDLib-driven flow; they must never be sent to a GhostGram backend or logged.

## API credentials

The Android build reads these values from environment variables:

- `TELEGRAM_API_ID`
- `TELEGRAM_API_HASH`

For local builds, place the same keys in the root `local.properties` file. Do not commit that file or paste the values into issues, chat messages, or source code.

For GitHub Actions, add repository secrets named `TELEGRAM_API_ID` and `TELEGRAM_API_HASH` under **Settings → Secrets and variables → Actions**. The workflow passes them to Gradle during the APK build.

If the values are absent, the app still builds, but Telegram authorization is unavailable.

## Current implementation status

- GhostGram-branded phone, code, and 2FA screens: implemented as UI.
- Build-time API credential injection: prepared.
- TDLib Android native libraries and Java bindings: **not yet integrated**.
- Real code requests, code verification, QR login, and 2FA authentication: **not yet functional**.

TDLib's Android build requires native JNI libraries and generated Java bindings; it is not a plain Android Maven dependency. Follow the official Android build procedure from the TDLib repository before enabling real authorization: https://github.com/tdlib/td/tree/master/example/android

Never implement a custom server that collects Telegram login codes or 2FA passwords. Authentication should run in the app through TDLib.
