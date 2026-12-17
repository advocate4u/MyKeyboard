package com.mykeyboard

import android.content.Context
import android.text.InputType

/**
 * Explicit, user-triggered clipboard history. No background clipboard listener.
 * Password and other sensitive editor fields are never offered for capture.
 */
object ClipboardHistory {
    private const val PREFS = "keyboard_clipboard"
    private const val KEY = "items"
    private const val MAX_ITEMS = 20

    fun isSensitive(inputType: Int): Boolean {
        val variation = inputType and InputType.TYPE_MASK_VARIATION
        val klass = inputType and InputType.TYPE_MASK_CLASS
        return klass == InputType.TYPE_CLASS_TEXT && variation in setOf(
            InputType.TYPE_TEXT_VARIATION_PASSWORD,
            InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD,
            InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD
        ) || klass == InputType.TYPE_CLASS_NUMBER &&
            variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD
    }

    fun add(context: Context, text: String) {
        val value = text.trim()
        if (value.isBlank() || value.length > 10000) return
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val items = prefs.getString(KEY, "").orEmpty().split("\\u001F").filter { it.isNotBlank() }
        val ordered = (listOf(value) + items.filterNot { it == value }).take(MAX_ITEMS)
        prefs.edit().putString(KEY, ordered.joinToString("\u001F")).apply()
    }

    fun all(context: Context): List<String> =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY, "").orEmpty().split("\u001F")
            .filter { it.isNotBlank() }.take(MAX_ITEMS)

    fun removeAll(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().remove(KEY).apply()
    }
}
