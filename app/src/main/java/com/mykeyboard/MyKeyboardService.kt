package com.mykeyboard

import android.inputmethodservice.InputMethodService
import android.view.View
import android.view.inputmethod.EditorInfo

class MyKeyboardService : InputMethodService() {
    private var keyboard: KeyboardView? = null

    override fun onCreateInputView(): View {
        keyboard = KeyboardView(this) { action -> handleKey(action) }
        return keyboard!!
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        keyboard?.updateForEditor(info)
    }

    private fun handleKey(action: KeyAction) {
        val connection = currentInputConnection ?: return
        when (action) {
            is KeyAction.Text -> connection.commitText(action.value, 1)
            KeyAction.Delete -> {
                val selected = connection.getSelectedText(0)
                if (!selected.isNullOrEmpty()) connection.commitText("", 1)
                else connection.deleteSurroundingText(1, 0)
            }
            KeyAction.Space -> connection.commitText(" ", 1)
            KeyAction.Enter -> {
                val actionId = currentInputEditorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION) ?: 0
                if (actionId != EditorInfo.IME_ACTION_NONE && actionId != EditorInfo.IME_ACTION_UNSPECIFIED)
                    connection.performEditorAction(actionId)
                else connection.commitText("\n", 1)
            }
            KeyAction.SwitchLanguage -> keyboard?.toggleLanguage()
            KeyAction.ToggleSymbols -> keyboard?.toggleSymbols()
            KeyAction.Shift -> keyboard?.toggleShift()
            KeyAction.Hide -> requestHideSelf(0)
        }
    }
}
