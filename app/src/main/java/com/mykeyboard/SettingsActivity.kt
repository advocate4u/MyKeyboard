package com.mykeyboard

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class SettingsActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(24, 36, 24, 24)
            setBackgroundColor(0xFFF4F5F7.toInt())
        }
        root.addView(TextView(this).apply {
            text = "MyKeyboard"; textSize = 28f; setTextColor(0xFF20242A.toInt())
        })
        root.addView(TextView(this).apply {
            text = "A clean, Samsung-inspired Android keyboard. Enable it, then select it as your active keyboard."
            textSize = 16f; setPadding(0, 18, 0, 24); setTextColor(0xFF454B54.toInt())
        })
        root.addView(Button(this).apply {
            text = "Enable MyKeyboard"
            setOnClickListener { startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) }
        })
        root.addView(Button(this).apply {
            text = "Choose MyKeyboard"
            setOnClickListener {
                val imm = getSystemService(INPUT_METHOD_SERVICE) as android.view.inputmethod.InputMethodManager
                imm.showInputMethodPicker()
            }
        })
        root.addView(TextView(this).apply {
            text = "\nPrivacy: this starter keyboard has no Internet permission and does not transmit typed text."
            textSize = 13f; setTextColor(0xFF59616B.toInt())
        })
        setContentView(root)
    }
}
