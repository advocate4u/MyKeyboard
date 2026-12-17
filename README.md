# MyKeyboard

A native Android Input Method Editor (IME) written in Kotlin. It uses an original, Samsung-inspired compact layout; it is not a Samsung product or an official Samsung Keyboard extension.

## Implemented in this repository
- Native Android IME service and launcher/settings screen.
- English QWERTY, Hindi character layout, and number/symbol layout.
- Shift, delete, space, enter/editor action, language switch, and hide controls.
- Dark/light theme, optional number row, adjustable key height, optional key vibration, and an offline emoji picker.
- Basic offline Roman-to-Devanagari transliteration with common-word overrides.
- Offline legal text expansions: type a supported shortcut and press Space (for example rwp, prayer, or honble).
- No INTERNET permission; text processing in the keyboard is local.
- Minimum Android 8.0 (API 26), target API 35, Java 17.

## Build
Open the repository in Android Studio, allow Gradle sync, install Android SDK 35 if prompted, then choose Build > Make Project.

GitHub Actions is configured to build a debug APK on pushes, pull requests, and manual dispatch. To run it manually, open Actions > Android Build > Run workflow. A successful run uploads an artifact named MyKeyboard-debug.

## Enable on Samsung
Open MyKeyboard, tap Enable MyKeyboard, enable it in On-screen keyboard settings, return and tap Choose MyKeyboard, then select it in the keyboard picker.

## Current limitations
This is an early functional foundation, not feature parity with Samsung Keyboard. Transliteration is deliberately basic and is not a full Hindi input engine. Prediction, autocorrect, swipe typing, voice input, GIF/sticker search, clipboard history, AI writing, accessibility review, and real-device testing remain to be implemented. Do not use it as a production keyboard until it has been built and tested on real devices.
