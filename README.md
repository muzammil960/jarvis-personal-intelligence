# J.A.R.V.I.S. — Personal Intelligence System

**Mobile Android assistant for MUZAMMIL**

Offline-first personal intelligence app: voice commands, device controls, memory, tasks, automation, files, overlays, and a premium cinematic UI.

> **Scope:** Mobile APK only (Windows PC companion intentionally not included).

## Features

- Animated **MUZAMMIL** branding (startup + persistent shell)
- JARVIS intelligence core with real assistant states
- Live dashboard (battery, RAM, storage, network)
- Offline command engine (English + Roman Urdu aliases)
- Tap-to-speak via Vosk (optional model download) + Android TTS
- Device controls (flashlight, volume, apps, settings intents)
- Personal memory (Room + FTS search)
- Tasks, reminders, automation workflows
- SAF file manager + image resize presets
- Floating name / assistant overlays (with permission)
- Optional local AI mode (Standard always works; Advanced is opt-in)
- Dark futuristic theme (cyan / midnight navy)

## Install APK

1. Copy `releases/JARVIS-v1.0.0.apk` to your phone.
2. Enable **Install unknown apps** for your file manager/browser.
3. Open the APK and install.
4. Launch **J.A.R.V.I.S.** and complete onboarding permissions.

## Requirements

- Android 8.0+ (API 26)
- Microphone for voice (optional)
- Overlay permission for floating UI (optional)
- ~100 MB free for optional Vosk speech model

## Build (developer)

```powershell
. .\scripts\env.ps1
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:assembleRelease
```

JDK 17 and Android SDK paths are configured via `scripts/env.ps1` (installed under `D:\DevTools`).

## Package

- Application ID: `com.muzammil.jarvis`
- Version: `1.0.0`

## Privacy

All core data stays on device. No paid cloud AI. No secret uploads. Microphone audio is processed locally when voice features are used.
