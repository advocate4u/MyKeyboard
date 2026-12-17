package com.mykeyboard

import android.inputmethodservice.InputMethodService
import android.view.View
import android.view.inputmethod.EditorInfo

class MyKeyboardService : InputMethodService() {
    private var keyboard: KeyboardView? = null
    private val composing = StringBuilder()
    private var hindiMode = false

    override fun onCreateInputView(): View {
        keyboard = KeyboardView(this) { action -> handleKey(action) }
        return keyboard!!
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        composing.clear()
        keyboard?.updateForEditor(info)
    }

    override fun onFinishInput() {
        flushComposition()
        super.onFinishInput()
    }

    private fun handleKey(action: KeyAction) {
        val connection = currentInputConnection ?: return
        when (action) {
            is KeyAction.Text -> {
                if (hindiMode && action.value.all { it.code in 65..90 || it.code in 97..122 }) {
                    composing.append(action.value.lowercase())
                } else {
                    flushComposition()
                    connection.commitText(action.value, 1)
                }
            }
            KeyAction.Delete -> {
                if (composing.isNotEmpty()) composing.deleteCharAt(composing.lastIndex)
                else {
                    val selected = connection.getSelectedText(0)
                    if (!selected.isNullOrEmpty()) connection.commitText("", 1)
                    else connection.deleteSurroundingText(1, 0)
                }
            }
            KeyAction.Space -> {
                if (composing.isNotEmpty()) {
                    connection.commitText(Transliterator.convert(composing.toString()) + " ", 1)
                    composing.clear()
                } else {
                    val before = connection.getTextBeforeCursor(48, 0)?.toString().orEmpty()
                    val token = before.takeLastWhile { !it.isWhitespace() }
                    val expansion = LegalSnippets.expand(token)
                    if (expansion != null) {
                        connection.deleteSurroundingText(token.length, 0)
                        connection.commitText(expansion + " ", 1)
                    } else connection.commitText(" ", 1)
                }
            }
            KeyAction.Enter -> {
                flushComposition()
                val actionId = currentInputEditorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION) ?: 0
                if (actionId != EditorInfo.IME_ACTION_NONE && actionId != EditorInfo.IME_ACTION_UNSPECIFIED)
                    connection.performEditorAction(actionId)
                else connection.commitText("\n", 1)
            }
            KeyAction.SwitchLanguage -> {
                flushComposition()
                hindiMode = !hindiMode
                keyboard?.toggleLanguage()
            }
            KeyAction.ToggleSymbols -> keyboard?.toggleSymbols()
            KeyAction.Shift -> keyboard?.toggleShift()
            KeyAction.Hide -> { flushComposition(); requestHideSelf(0) }
        }
    }

    private fun flushComposition() {
        if (composing.isNotEmpty()) {
            currentInputConnection?.commitText(Transliterator.convert(composing.toString()), 1)
            composing.clear()
        }
    }
}
