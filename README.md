# MyKeyboard

A native Android keyboard (IME) built with Kotlin. Samsung-inspired ergonomics with original UI and implementation.

## Starter features
- Native Android Input Method Service, selectable in system keyboard settings.
- English QWERTY, starter Hindi character layout, and numbers/symbols.
- Shift, delete, space, enter/action key, language toggle, compact toolbar.
- No INTERNET permission; typed text is not transmitted.
- Android 8.0+ (API 26), target API 35, Java 17.

## Build
Open in Android Studio (Ladybug or newer), allow Gradle sync, install Android SDK 35 if prompted, then Build > Make Project. Install the APK on a device.

## Enable on Samsung
Open MyKeyboard, tap Enable MyKeyboard, enable it in On-screen keyboard settings, return and tap Choose MyKeyboard, then select it in the IME picker.

## Limitations
This is a starter IME, not feature parity with Samsung Keyboard. Hindi is a character layout, not phonetic transliteration. Prediction, autocorrect, swipe, voice, emoji/GIF search, clipboard history, AI writing, and production device testing remain future work. Do not treat it as production-ready until built and tested.