package com.mykeyboard

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

/**
 * Companion text assistant exposed through Android's Process Text selection action.
 * It does not read keystrokes or run an accessibility service.
 */
class TextAssistActivity : Activity() {
    private lateinit var editor: EditText
    private lateinit var languageLabel: TextView
    private var voiceLanguage = "hi-IN"
    private var recognizer: SpeechRecognizer? = null
    private var originalText = ""
    private var readOnly = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        originalText = intent.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT)?.toString().orEmpty()
        readOnly = intent.getBooleanExtra(Intent.EXTRA_PROCESS_TEXT_READONLY, false)
        voiceLanguage = getSharedPreferences("keyboard_prefs", MODE_PRIVATE)
            .getString("voice_language", "hi-IN") ?: "hi-IN"

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 20, 22, 18)
            setBackgroundColor(0xFFF5F6F8.toInt())
        }
        root.addView(TextView(this).apply {
            text = "MyKeyboard Assistant"
            textSize = 23f
            setTextColor(0xFF172033.toInt())
        })
        root.addView(TextView(this).apply {
            text = "Works with your current keyboard. Select text in an app and choose MyKeyboard Assistant."
            textSize = 13f
            setTextColor(0xFF596579.toInt())
            setPadding(0, 6, 0, 12)
        })
        languageLabel = TextView(this).apply {
            textSize = 14f
            setTextColor(0xFF26364A.toInt())
            setPadding(0, 4, 0, 8)
        }
        root.addView(languageLabel)
        editor = EditText(this).apply {
            setText(originalText)
            textSize = 17f
            gravity = Gravity.TOP or Gravity.START
            minLines = 5
            maxLines = 12
            isSingleLine = false
            setPadding(12, 12, 12, 12)
            isEnabled = !readOnly
            hint = "Type, paste or dictate in Hindi or English"
        }
        root.addView(editor, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        val voiceRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        voiceRow.addView(actionButton("🎙 Dictate") { requestVoice() }, weightedParams())
        voiceRow.addView(actionButton("हिंदी / English") { toggleVoiceLanguage() }, weightedParams())
        root.addView(voiceRow)

        val toolsRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        toolsRow.addView(actionButton("Clean text") { cleanText() }, weightedParams())
        toolsRow.addView(actionButton("Roman → हिंदी") { transliterate() }, weightedParams())
        root.addView(toolsRow)

        val bottom = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        bottom.addView(actionButton("Copy") { copyText() }, weightedParams())
        bottom.addView(actionButton(if (readOnly || intent.action != Intent.ACTION_PROCESS_TEXT) "Done" else "Apply to field") { applyResult() }, weightedParams())
        root.addView(bottom)
        setContentView(root)
        updateLanguageLabel()
    }

    private fun weightedParams() = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
        setMargins(3, 5, 3, 5)
    }

    private fun actionButton(label: String, action: () -> Unit) = Button(this).apply {
        text = label
        textSize = 12f
        setOnClickListener { action() }
    }

    private fun toggleVoiceLanguage() {
        voiceLanguage = if (voiceLanguage == "hi-IN") "en-IN" else "hi-IN"
        getSharedPreferences("keyboard_prefs", MODE_PRIVATE).edit()
            .putString("voice_language", voiceLanguage).apply()
        updateLanguageLabel()
    }

    private fun updateLanguageLabel() {
        languageLabel.text = "Voice language: " + if (voiceLanguage == "hi-IN") "Hindi (India)" else "English (India)"
    }

    private fun requestVoice() {
        if (readOnly) {
            Toast.makeText(this, "This selected text is read-only", Toast.LENGTH_SHORT).show()
            return
        }
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            Toast.makeText(this, "No speech-recognition service is installed", Toast.LENGTH_LONG).show()
            return
        }
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 71)
            return
        }
        startVoiceRecognition()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 71 && grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) startVoiceRecognition()
        else Toast.makeText(this, "Microphone permission was not granted", Toast.LENGTH_SHORT).show()
    }

    private fun startVoiceRecognition() {
        val onDevice = DeviceCapabilities.onDeviceSpeechAvailable(this)
        recognizer = if (onDevice) SpeechRecognizer.createOnDeviceSpeechRecognizer(this)
            else SpeechRecognizer.createSpeechRecognizer(this)
        recognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onError(error: Int) {
                Toast.makeText(this@TextAssistActivity, "Voice input failed. Check the installed speech service and try again.", Toast.LENGTH_LONG).show()
                destroyRecognizer()
            }
            override fun onResults(results: Bundle?) {
                val spoken = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                if (spoken.isNotBlank()) {
                    val current = editor.text.toString()
                    editor.setText(if (current.isBlank()) spoken else current.trimEnd() + " " + spoken)
                    editor.setSelection(editor.text.length)
                }
                destroyRecognizer()
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        val request = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, voiceLanguage)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, voiceLanguage)
            putExtra(RecognizerIntent.EXTRA_PROMPT, if (voiceLanguage == "hi-IN") "हिंदी में बोलें" else "Speak in English")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
        }
        try {
            recognizer?.startListening(request)
        } catch (_: Exception) {
            destroyRecognizer()
            Toast.makeText(this, "Unable to start speech recognition", Toast.LENGTH_SHORT).show()
        }
    }

    private fun destroyRecognizer() {
        recognizer?.destroy()
        recognizer = null
    }

    private fun cleanText() {
        if (readOnly) return
        val cleaned = editor.text.toString()
            .replace(Regex("[\\t ]+"), " ")
            .replace(Regex(" *\\n *"), "\n")
            .replace(Regex("\\n{3,}"), "\n\n")
            .trim()
        editor.setText(cleaned)
        editor.setSelection(editor.text.length)
    }

    private fun transliterate() {
        if (readOnly) return
        val source = editor.text.toString()
        val converted = source.split(Regex("(\\s+)")).joinToString("") { token ->
            if (token.isBlank()) token else Transliterator.convert(token)
        }
        editor.setText(converted)
        editor.setSelection(editor.text.length)
    }

    private fun copyText() {
        val clipboard = getSystemService(CLIPBOARD_SERVICE) as android.content.ClipboardManager
        clipboard.setPrimaryClip(android.content.ClipData.newPlainText("Assisted text", editor.text.toString()))
        Toast.makeText(this, "Copied", Toast.LENGTH_SHORT).show()
    }

    private fun applyResult() {
        if (readOnly) {
            finish()
            return
        }
        if (intent.action != Intent.ACTION_PROCESS_TEXT) {
            copyText()
            finish()
            return
        }
        val result = Intent().putExtra(Intent.EXTRA_PROCESS_TEXT, editor.text.toString())
        setResult(RESULT_OK, result)
        finish()
    }

    override fun onDestroy() {
        destroyRecognizer()
        super.onDestroy()
    }
}
