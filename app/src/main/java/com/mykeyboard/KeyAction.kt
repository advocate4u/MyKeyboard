package com.mykeyboard

sealed class KeyAction {
    data class Text(val value: String) : KeyAction()
    data class Suggestion(val value: String) : KeyAction()
    data object Delete : KeyAction()
    data object Space : KeyAction()
    data object Enter : KeyAction()
    data object Shift : KeyAction()
    data object SwitchLanguage : KeyAction()
    data object ToggleSymbols : KeyAction()
    data object Voice : KeyAction()
    data object Assistant : KeyAction()
    data object Clipboard : KeyAction()
    data object Hide : KeyAction()
}