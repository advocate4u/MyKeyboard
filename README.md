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
- Voice dictation prefers Android on-device speech recognition when the device reports support; otherwise it uses the installed system recognizer. Hindi, English (India/US), and Punjabi language choices are exposed. Microphone permission is requested at first use.
- Device compatibility panel reports the actual phone model, Android version and on-device speech availability.
- Selectable AI provider preference (device-only, Gemini, OpenAI, OpenAI-compatible) is a configuration placeholder; cloud AI is not enabled until a secure provider integration and user credentials are supplied.
- Explicitly opened local clipboard history (up to 20 entries), with a clear-history control and password-field blocking. No background clipboard monitoring.
- Companion text assistant is registered with Android PROCESS_TEXT: select text in a compatible app, open the text-selection menu, and choose MyKeyboard Assistant. It offers an editable text area, Hindi/English dictation through the installed speech service, spacing cleanup, basic Roman-to-Devanagari transliteration, copy, and return-to-field where supported.
- The companion assistant does not use an Accessibility Service, does not monitor keystrokes, and does not run inside Samsung Keyboard. Samsung Keyboard can remain the selected keyboard.
- No Internet permission; keyboard keystrokes are not uploaded by this app.

## Privacy notes
Voice dictation is handled by the speech-recognition service configured on the device. That service may process audio according to its own privacy policy and network behavior. The keyboard itself does not transmit typed text. Password-field and sensitive-input handling still needs a full device/security review before production use.

## Build and install
Open in Android Studio, sync Gradle, install Android SDK 35 if prompted, then build the debug variant. GitHub Actions builds a debug APK on pushes, pull requests, and manual dispatch and uploads an artifact named `MyKeyboard-debug`.

On Samsung, open MyKeyboard, tap **Enable MyKeyboard**, enable it in On-screen keyboard settings, then tap **Choose MyKeyboard** and select it.

## Not yet implemented / not production-ready
- Generative AI writing, grammar/rewrite/translation and smart replies (provider selection is present, but API integration and credential setup are not implemented).
- Full clipboard history, swipe typing, advanced autocorrect/prediction, GIF/sticker search.
- Complete Hindi/Hinglish/Punjabi language engine and full dictionary; current transliteration is a lightweight offline phonetic helper.
- Real-device testing on Samsung Galaxy S21 FE and security review. Samsung Keyboard does not expose a public third-party plug-in API; the companion uses Android text-selection integration instead.
- Production release signing, crash analytics and broad compatibility testing.

Do not treat this build as feature parity with Samsung Keyboard or as a production-ready keyboard until real-device and security testing are completed.
