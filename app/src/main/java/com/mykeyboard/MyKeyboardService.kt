package com.mykeyboard

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.inputmethodservice.InputMethodService
import android.view.View
import android.app.AlertDialog
import android.widget.Toast
import android.view.inputmethod.EditorInfo
import android.text.InputType

class MyKeyboardService : InputMethodService() {
    private var keyboard: KeyboardView? = null
    private val composing = StringBuilder()
    private var hindiMode = false

    override fun onCreate() { super.onCreate(); active = this }

    override fun onCreateInputView(): View {
        keyboard = KeyboardView(this) { action -> handleKey(action) }
        return keyboard!!
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        active = this
        val type = info?.inputType ?: 0
        val privateField = ClipboardHistory.isSensitive(type)
        val numericField = (type and InputType.TYPE_MASK_CLASS) == InputType.TYPE_CLASS_NUMBER
        hindiMode = !privateField && !numericField &&
            getSharedPreferences("keyboard_prefs", MODE_PRIVATE).getBoolean("hindi_default", false)
        composing.clear()
        keyboard?.updateForEditor(info)
        refreshSuggestions()
    }

    override fun onUpdateSelection(oldSelStart: Int, oldSelEnd: Int, newSelStart: Int, newSelEnd: Int,
        candidatesStart: Int, candidatesEnd: Int) {
        super.onUpdateSelection(oldSelStart, oldSelEnd, newSelStart, newSelEnd, candidatesStart, candidatesEnd)
        refreshSuggestions()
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
                    connection.setComposingText(Transliterator.convert(composing.toString()), 1)
                } else {
                    flushComposition()
                    connection.commitText(action.value, 1)
                }
                refreshSuggestions()
            }
            is KeyAction.Suggestion -> {
                flushComposition()
                val before = connection.getTextBeforeCursor(80, 0)?.toString().orEmpty()
                val token = before.takeLastWhile { !it.isWhitespace() }
                if (token.isNotEmpty()) connection.deleteSurroundingText(token.length, 0)
                connection.commitText(action.value, 1)
                refreshSuggestions()
            }
            KeyAction.Delete -> {
                if (composing.isNotEmpty()) {
                    composing.deleteCharAt(composing.lastIndex)
                    connection.setComposingText(Transliterator.convert(composing.toString()), 1)
                } else {
                    val selected = connection.getSelectedText(0)
                    if (!selected.isNullOrEmpty()) connection.commitText("", 1)
                    else connection.deleteSurroundingText(1, 0)
                }
                refreshSuggestions()
            }
            KeyAction.Space -> {
                if (composing.isNotEmpty()) {
                    connection.commitText(Transliterator.convert(composing.toString()) + " ", 1)
                    composing.clear()
                } else {
                    val before = connection.getTextBeforeCursor(80, 0)?.toString().orEmpty()
                    val token = before.takeLastWhile { !it.isWhitespace() }
                    val privateField = currentInputEditorInfo?.inputType?.let { ClipboardHistory.isSensitive(it) } == true
                    val expansion = if (privateField) null else LegalSnippets.expand(token)
                    val corrected = if (privateField) token else SmartSuggestions.corrected(token)
                    when {
                        expansion != null -> { connection.deleteSurroundingText(token.length, 0); connection.commitText(expansion + " ", 1) }
                        corrected != token -> { connection.deleteSurroundingText(token.length, 0); connection.commitText(corrected + " ", 1) }
                        else -> connection.commitText(" ", 1)
                    }
                }
                refreshSuggestions()
            }
            KeyAction.Enter -> {
                flushComposition()
                val actionId = currentInputEditorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION) ?: 0
                if (actionId != EditorInfo.IME_ACTION_NONE && actionId != EditorInfo.IME_ACTION_UNSPECIFIED)
                    connection.performEditorAction(actionId)
                else connection.commitText("\n", 1)
                refreshSuggestions()
            }
            KeyAction.SwitchLanguage -> { flushComposition(); hindiMode = !hindiMode; keyboard?.toggleLanguage() }
            KeyAction.ToggleSymbols -> keyboard?.toggleSymbols()
            KeyAction.Shift -> keyboard?.toggleShift()
            KeyAction.Voice -> {
                flushComposition()
                try { startActivity(Intent(this, VoiceInputActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                catch (_: Exception) { }
            }
            KeyAction.Assistant -> {
                flushComposition()
                try { startActivity(Intent(this, TextAssistActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                catch (_: Exception) { Toast.makeText(this, "Assistant could not be opened", Toast.LENGTH_SHORT).show() }
            }
            KeyAction.Clipboard -> showClipboardHistory()
            KeyAction.Hide -> { flushComposition(); requestHideSelf(0) }
        }
    }

    private fun showClipboardHistory() {
        val info = currentInputEditorInfo
        if (info != null && ClipboardHistory.isSensitive(info.inputType)) {
            Toast.makeText(this, "Clipboard history is disabled in password fields", Toast.LENGTH_SHORT).show()
            return
        }
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val current = cm.primaryClip?.takeIf { it.itemCount > 0 }
            ?.getItemAt(0)?.coerceToText(this)?.toString().orEmpty()
        if (current.isNotBlank()) ClipboardHistory.add(this, current)
        val items = ClipboardHistory.all(this)
        if (items.isEmpty()) {
            Toast.makeText(this, "Clipboard is empty", Toast.LENGTH_SHORT).show()
            return
        }
        val labels = items.map { it.replace("\n", " ").take(90) }.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle("Clipboard")
            .setItems(labels) { _, which -> currentInputConnection?.commitText(items[which], 1) }
            .setNeutralButton("Clear history") { _, _ -> ClipboardHistory.removeAll(this) }
            .setNegativeButton("Close", null)
            .show()
    }

    private fun refreshSuggestions() {
        val before = currentInputConnection?.getTextBeforeCursor(80, 0)?.toString().orEmpty()
        val privateField = currentInputEditorInfo?.inputType?.let { ClipboardHistory.isSensitive(it) } == true
        if (privateField) { keyboard?.updateSuggestions(emptyList()); return }
        val token = before.takeLastWhile { !it.isWhitespace() }
        keyboard?.updateSuggestions(SmartSuggestions.suggestions(this, token))
    }

    private fun flushComposition() {
        if (composing.isNotEmpty()) {
            currentInputConnection?.commitText(Transliterator.convert(composing.toString()), 1)
            composing.clear()
        }
    }

    companion object {
        @Volatile private var active: MyKeyboardService? = null
        fun insertVoiceResult(text: String) { active?.currentInputConnection?.commitText(text, 1) }
        fun voiceLanguage(): String = if (active?.hindiMode == true) "hi-IN" else "en-IN"
    }
}