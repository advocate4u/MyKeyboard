# MyKeyboard

A native Android Input Method Editor (IME) written in Kotlin. It uses an original, Samsung-inspired layout; it is not a Samsung product or an official Samsung Keyboard extension.

## Implemented
- Native Android IME and launcher/settings screen.
- English QWERTY, a basic Hindi character layout, and number/symbol layout.
- Shift, delete, space, enter/editor action, language switch, and hide controls.
- Dark/light theme, optional number row, adjustable key height, and optional key vibration.
- Offline emoji picker.
- Basic Roman-to-Devanagari transliteration with common-word overrides.
- Legal text expansions (type a shortcut then Space: rwp, prayer, honble, applicant, respondent, undertaking, notice, sincerely).
- Basic local word suggestions, typo correction and a user-managed personal dictionary.
- Voice dictation through the Android speech-recognition service; language follows the keyboard's English/Hindi mode. Microphone permission is requested when voice typing is first used.
- Explicitly opened local clipboard history (up to 20 entries), with a clear-history control and password-field blocking. No background clipboard monitoring.
- No Internet permission; keyboard keystrokes are not uploaded by this app.

## Privacy notes
Voice dictation is handled by the speech-recognition service configured on the device. That service may process audio according to its own privacy policy and network behavior. The keyboard itself does not transmit typed text. Password-field and sensitive-input handling still needs a full device/security review before production use.

## Build and install
Open in Android Studio, sync Gradle, install Android SDK 35 if prompted, then build the debug variant. GitHub Actions builds a debug APK on pushes, pull requests, and manual dispatch and uploads an artifact named `MyKeyboard-debug`.

On Samsung, open MyKeyboard, tap **Enable MyKeyboard**, enable it in On-screen keyboard settings, then tap **Choose MyKeyboard** and select it.

## Not yet implemented / not production-ready
- Generative AI writing, grammar/rewrite/translation and smart replies (requires a securely configured provider; not included in this build).
- Full clipboard history, swipe typing, advanced autocorrect/prediction, GIF/sticker search.
- Complete Hindi/Hinglish/Punjabi language engine and full dictionary; current transliteration is a lightweight offline phonetic helper.
- Accessibility, privacy and security audit; real-device testing on Samsung Galaxy S21 FE.
- Production release signing, crash analytics and broad compatibility testing.

Do not treat this build as feature parity with Samsung Keyboard or as a production-ready keyboard until real-device and security testing are completed.
