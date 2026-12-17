package com.mykeyboard

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import android.widget.EditText
import android.app.AlertDialog
import android.widget.Toast

class SettingsActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("keyboard_prefs", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(24, 28, 24, 24)
            setBackgroundColor(0xFFF4F5F7.toInt())
        }
        root.addView(TextView(this).apply {
            text = "MyKeyboard"
            textSize = 28f
            setTextColor(0xFF20242A.toInt())
        })
        root.addView(TextView(this).apply {
            text = "Personalise your keyboard"
            textSize = 15f
            setPadding(0, 8, 0, 18)
            setTextColor(0xFF454B54.toInt())
        })

        addSwitch(root, "Dark keyboard theme", "dark_theme", true)
        addSwitch(root, "Show number row", "number_row", false)
        addSwitch(root, "Key vibration", "haptics", true)
        addSwitch(root, "Hindi phonetic typing", "hindi_default", false)
        addSwitch(root, "Prefer on-device voice recognition", "on_device_speech", true)
        root.addView(TextView(this).apply {
            text = "DEVICE COMPATIBILITY"
            textSize = 13f
            setTextColor(0xFF59616B.toInt())
            setPadding(0, 18, 0, 4)
        })
        root.addView(TextView(this).apply {
            text = "${DeviceCapabilities.model()}\n${DeviceCapabilities.androidVersion()}\n${DeviceCapabilities.speechProviderSummary(this@SettingsActivity)}"
            textSize = 14f
            setTextColor(0xFF20242A.toInt())
            setPadding(0, 4, 0, 8)
        })
        root.addView(Button(this).apply {
            text = "Open Hindi / English Assistant"
            setOnClickListener { startActivity(Intent(this@SettingsActivity, TextAssistActivity::class.java)) }
        })
        root.addView(Button(this).apply {
            text = "Choose voice language"
            setOnClickListener { chooseVoiceLanguage() }
        })
        root.addView(Button(this).apply {
            text = "Choose preferred AI provider"
            setOnClickListener { chooseAiProvider() }
        })
        root.addView(Button(this).apply {
            text = "Add word to personal dictionary"
            setOnClickListener { showAddWordDialog() }
        })
        root.addView(Button(this).apply {
            text = "View personal dictionary"
            setOnClickListener {
                val words = SmartSuggestions.words(this@SettingsActivity)
                AlertDialog.Builder(this@SettingsActivity).setTitle("Personal dictionary")
                    .setMessage(if (words.isEmpty()) "No custom words saved." else words.joinToString("\n"))
                    .setPositiveButton("OK", null).show()
            }
        })

        val heightLabel = TextView(this).apply {
            textSize = 15f
            setTextColor(0xFF20242A.toInt())
            setPadding(0, 18, 0, 4)
        }
        root.addView(heightLabel)
        root.addView(SeekBar(this).apply {
            max = 24
            progress = (prefs.getInt("key_height", 48) - 40).coerceIn(0, 24)
            updateHeightLabel(heightLabel, progress + 40)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    val value = progress + 40
                    prefs.edit().putInt("key_height", value).apply()
                    updateHeightLabel(heightLabel, value)
                }
                override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: SeekBar?) {}
            })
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
            text = "\nPrivacy: MyKeyboard has no Internet permission and does not upload typed text. Voice dictation uses your device speech-recognition service, which may process audio online under its own privacy policy."
            textSize = 13f
            setTextColor(0xFF59616B.toInt())
        })
        setContentView(root)
    }

    private fun chooseVoiceLanguage() {
        val choices = arrayOf("Hindi (India)", "English (India)", "English (US)", "Punjabi (India)")
        val codes = arrayOf("hi-IN", "en-IN", "en-US", "pa-IN")
        val current = prefs.getString("voice_language", "en-IN")
        val selected = codes.indexOf(current).coerceAtLeast(0)
        AlertDialog.Builder(this).setTitle("Voice language")
            .setSingleChoiceItems(choices, selected) { dialog, which ->
                prefs.edit().putString("voice_language", codes[which]).apply()
                dialog.dismiss()
                Toast.makeText(this, "Voice language set to ${choices[which]}", Toast.LENGTH_SHORT).show()
            }.setNegativeButton("Cancel", null).show()
    }

    private fun chooseAiProvider() {
        val choices = arrayOf(
            "Device only — no cloud AI",
            "Google Gemini",
            "OpenAI",
            "OpenAI-compatible provider"
        )
        val ids = arrayOf("device", "gemini", "openai", "compatible")
        val current = prefs.getString("ai_provider", "device")
        val selected = ids.indexOf(current).coerceAtLeast(0)
        AlertDialog.Builder(this).setTitle("Preferred AI provider")
            .setSingleChoiceItems(choices, selected) { dialog, which ->
                prefs.edit().putString("ai_provider", ids[which]).apply()
                dialog.dismiss()
                val message = if (which == 0) {
                    "Device-only privacy mode selected. Generative AI requires an on-device model to be installed."
                } else {
                    "${choices[which]} selected. AI will remain disabled until a secure provider connection and your own credentials are configured."
                }
                AlertDialog.Builder(this).setMessage(message).setPositiveButton("OK", null).show()
            }.setNegativeButton("Cancel", null).show()
    }

    private fun showAddWordDialog() {
        val field = EditText(this).apply { hint = "Add a word (one word at a time)" }
        AlertDialog.Builder(this).setTitle("Personal dictionary").setView(field)
            .setPositiveButton("Save") { _, _ ->
                val value = field.text.toString().trim()
                if (value.isNotBlank() && !value.any { it.isWhitespace() }) {
                    SmartSuggestions.addWord(this, value)
                    Toast.makeText(this, "Word saved", Toast.LENGTH_SHORT).show()
                } else Toast.makeText(this, "Enter one word without spaces", Toast.LENGTH_SHORT).show()
            }.setNegativeButton("Cancel", null).show()
    }

    private fun addSwitch(root: LinearLayout, title: String, key: String, default: Boolean) {
        root.addView(Switch(this).apply {
            text = title
            textSize = 15f
            setTextColor(0xFF20242A.toInt())
            isChecked = prefs.getBoolean(key, default)
            setPadding(0, 8, 0, 8)
            setOnCheckedChangeListener { _, checked ->
                prefs.edit().putBoolean(key, checked).apply()
            }
        })
    }

    private fun updateHeightLabel(label: TextView, value: Int) {
        label.text = "Key height: $value dp"
    }
}
