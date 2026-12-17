package com.mykeyboard

import android.content.Context
import android.view.HapticFeedbackConstants
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import kotlin.math.roundToInt

class KeyboardView(context: Context, private val onKey: (KeyAction) -> Unit) : LinearLayout(context) {
    private var symbols = false
    private var shifted = false
    private var hindi = false
    private var emojiMode = false
    private val rows = LinearLayout(context).apply {
        orientation = VERTICAL
        setPadding(dp(3), dp(5), dp(3), dp(5))
    }
    private val toolbar = LinearLayout(context).apply {
        orientation = HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }

    init {
        orientation = VERTICAL
        setBackgroundColor(Color.rgb(28, 30, 34))
        addView(toolbar, LayoutParams(LayoutParams.MATCH_PARENT, dp(42)))
        addView(rows, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))
        buildToolbar()
        rebuild()
    }

    fun updateForEditor(info: EditorInfo?) {
        val isNumeric = info?.inputType?.and(0x0000000f) == 2
        if (isNumeric) symbols = true
        rebuild()
    }

    fun toggleLanguage() { hindi = !hindi; rebuild() }
    fun toggleSymbols() { symbols = !symbols; rebuild() }
    fun toggleShift() { shifted = !shifted; rebuild() }

    private fun buildToolbar() {
        toolbar.removeAllViews()
        listOf("☺", "?123", "🌐", "⌄").forEachIndexed { index, label ->
            val item = TextView(context).apply {
                text = label
                textSize = if (label.length > 1) 13f else 20f
                setTextColor(Color.LTGRAY)
                gravity = Gravity.CENTER
                setOnClickListener {
                    when (index) {
                        0 -> { emojiMode = !emojiMode; symbols = false; rebuild() }
                        1 -> { emojiMode = false; onKey(KeyAction.ToggleSymbols) }
                        2 -> { emojiMode = false; onKey(KeyAction.SwitchLanguage) }
                        3 -> onKey(KeyAction.Hide)
                    }
                }
            }
            toolbar.addView(item, LayoutParams(0, LayoutParams.MATCH_PARENT, 1f))
        }
    }

    private fun rebuild() {
        rows.removeAllViews()
        val prefs = context.getSharedPreferences("keyboard_prefs", Context.MODE_PRIVATE)
        val dark = prefs.getBoolean("dark_theme", true)
        val numberRow = prefs.getBoolean("number_row", false)
        val haptics = prefs.getBoolean("haptics", true)
        val keyHeight = prefs.getInt("key_height", 48).coerceIn(40, 64)
        setBackgroundColor(if (dark) Color.rgb(28, 30, 34) else Color.rgb(232, 235, 240))
        val layout = if (emojiMode) {
            listOf(
                listOf("😀","😂","🤣","😊","😍","🥰","😘","😉","😎","🥹"),
                listOf("🙏","👍","👏","❤️","🔥","🎉","💯","🤝","🙌","💐"),
                listOf("😢","😭","😡","🤔","😴","🤗","😇","💪","✨","🌹"),
                listOf("ABC","?123","🌐","space","⌫")
            )
        } else if (symbols) {
            listOf(
                listOf("1","2","3","4","5","6","7","8","9","0"),
                listOf("@","#","$","%","&","-","+","(",")","/"),
                listOf("=","*","\"","'",":",";","!","?","⌫"),
                listOf("ABC","🌐",",","space",".","↵")
            )
        } else if (hindi) {
            listOf(
                listOf("ौ","ै","ा","ी","ू","ब","ह","ग","द","ज"),
                listOf("ो","े","्","ि","ु","प","र","क","त"),
                listOf("⇧","म","न","व","ल","स","य","⌫"),
                listOf("?123","🌐",",","space",".","↵")
            )
        } else {
            listOf(
                listOf("q","w","e","r","t","y","u","i","o","p"),
                listOf("a","s","d","f","g","h","j","k","l"),
                listOf("⇧","z","x","c","v","b","n","m","⌫"),
                listOf("?123","🌐",",","space",".","↵")
            )
        }

        val visibleLayout = if (!symbols && numberRow) {
            listOf(listOf("1","2","3","4","5","6","7","8","9","0")) + layout
        } else layout
        visibleLayout.forEach { keys ->
            val line = LinearLayout(context).apply {
                orientation = HORIZONTAL
                gravity = Gravity.CENTER
            }
            keys.forEach { key ->
                val weight = when (key) {
                    "space" -> 4.2f
                    "⇧", "⌫", "?123", "ABC", "↵", "🌐" -> 1.45f
                    else -> 1f
                }
                val label = when (key) {
                    "space" -> "English (US)"
                    "⌫" -> "⌫"
                    else -> if (shifted && key.length == 1) key.uppercase() else key
                }
                val button = Button(context).apply {
                    text = label
                    textSize = if (key == "space") 10f else 18f
                    isAllCaps = false
                    setTextColor(if (dark) Color.WHITE else Color.rgb(28, 32, 38))
                    typeface = Typeface.create("sans-serif", Typeface.NORMAL)
                    background = roundedBackground(
                        if (dark) {
                            if (key in listOf("⇧","⌫","?123","ABC","↵","🌐")) Color.rgb(72,76,84)
                            else Color.rgb(55,59,66)
                        } else {
                            if (key in listOf("⇧","⌫","?123","ABC","↵","🌐")) Color.rgb(190,198,210)
                            else Color.WHITE
                        }
                    )
                    minWidth = 0
                    minimumWidth = 0
                    minHeight = 0
                    minimumHeight = 0
                    setPadding(0, 0, 0, 0)
                    setOnClickListener {
                        if (haptics) performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                        press(key)
                    }
                }
                val lp = LayoutParams(0, dp(keyHeight), weight).apply {
                    setMargins(dp(2), dp(3), dp(2), dp(3))
                }
                line.addView(button, lp)
            }
            rows.addView(line, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))
        }
    }

    private fun press(key: String) {
        if (emojiMode && key != "ABC" && key != "?123" && key != "🌐" && key != "space" && key != "⌫") {
            onKey(KeyAction.Text(key))
            emojiMode = false
            rebuild()
            return
        }
        if (emojiMode && key == "ABC") {
            emojiMode = false
            rebuild()
            return
        }
        if (emojiMode && key == "?123") {
            emojiMode = false
            onKey(KeyAction.ToggleSymbols)
            return
        }
        if (emojiMode && key == "🌐") {
            emojiMode = false
            onKey(KeyAction.SwitchLanguage)
            return
        }
        when (key) {
            "⌫" -> onKey(KeyAction.Delete)
            "⇧" -> onKey(KeyAction.Shift)
            "🌐" -> onKey(KeyAction.SwitchLanguage)
            "?123" -> onKey(KeyAction.ToggleSymbols)
            "ABC" -> onKey(KeyAction.ToggleSymbols)
            "space" -> onKey(KeyAction.Space)
            "↵" -> onKey(KeyAction.Enter)
            else -> {
                val value = if (shifted) key.uppercase() else key
                onKey(KeyAction.Text(value))
                if (shifted) { shifted = false; rebuild() }
            }
        }
    }

    private fun roundedBackground(color: Int) =
        android.graphics.drawable.GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(7).toFloat()
        }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).roundToInt()
}
