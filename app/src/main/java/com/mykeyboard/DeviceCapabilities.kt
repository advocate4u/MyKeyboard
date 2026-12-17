package com.mykeyboard

import android.content.Context
import android.os.Build
import android.speech.SpeechRecognizer

object DeviceCapabilities {
    fun model(): String = listOf(Build.MANUFACTURER, Build.MODEL).filter { it.isNotBlank() }.joinToString(" ")
    fun androidVersion(): String = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})"
    fun onDeviceSpeechAvailable(context: Context): Boolean =
        Build.VERSION.SDK_INT >= 31 && SpeechRecognizer.isOnDeviceRecognitionAvailable(context)
    fun speechProviderSummary(context: Context): String =
        if (onDeviceSpeechAvailable(context)) "On-device speech recognition is available"
        else "On-device speech recognition is not reported; system speech recognition will be used"
}
