# Known Limitations — J.A.R.V.I.S. v1.0.0 (Mobile)

## Scope

- **Windows PC companion / PC Link is not included** in this delivery (owner requested mobile-only APK).
- Team collaboration module is architecture-ready only and not in main navigation.

## Voice

- Offline speech recognition requires downloading the free Vosk English model from inside the Voice screen.
- Full offline Urdu ASR is not claimed; Roman Urdu command aliases work in the text/command engine.
- Continuous wake-word (“Hey Jarvis”) depends on OEM background limits; tap-to-speak always works when mic permission is granted.

## Device controls

- Flashlight requires a camera flash unit.
- Some settings (Wi-Fi, Bluetooth, DND) open system screens when direct APIs are restricted.
- Exact alarm / reminder delivery depends on Android battery optimizations.

## Overlays

- Floating MUZAMMIL / assistant require `SYSTEM_ALERT_WINDOW` permission.
- Overlays will not appear over protected/secure system UI.

## Local AI

- Standard intelligence (command engine) always works offline.
- Advanced local LLM mode is optional and does not auto-download large models.

## Testing

- Automated unit tests for the command parser were executed in CI/local Gradle.
- Physical-device verification (flashlight, overlay, mic) depends on hardware available to the installer.
