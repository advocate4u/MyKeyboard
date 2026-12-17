package com.mykeyboard

import android.content.Context

object SmartSuggestions {
    private const val PREFS = "keyboard_dictionary"
    private const val WORDS = "custom_words"
    private val corrections = mapOf(
        "teh" to "the", "adn" to "and", "thier" to "their", "recieve" to "receive",
        "seperate" to "separate", "definately" to "definitely", "becuase" to "because",
        "woudl" to "would", "tommorow" to "tomorrow", "goverment" to "government",
        "plaintif" to "plaintiff", "petitoner" to "petitioner"
    )
    private val common = listOf(
        "the","and","that","this","with","from","have","will","your","please","kindly",
        "court","application","respectfully","submitted","prayed","applicant","respondent",
        "है","हैं","और","का","की","के","नहीं","आप","मैं","यह"
    )
    fun addWord(context: Context, word: String) {
        val value = word.trim().take(80)
        if (value.isBlank() || value.any { it.isWhitespace() }) return
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val words = prefs.getString(WORDS, "").orEmpty().split("|").filter { it.isNotBlank() }.toMutableSet()
        words.add(value)
        prefs.edit().putString(WORDS, words.take(500).joinToString("|")).apply()
    }
    fun words(context: Context): List<String> =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(WORDS, "").orEmpty().split("|").filter { it.isNotBlank() }
    fun suggestions(context: Context, token: String): List<String> {
        if (token.isBlank()) return emptyList()
        val t = token.lowercase()
        val custom = words(context).filter { it.startsWith(token, ignoreCase = true) && !it.equals(token, true) }
        val exact = corrections[t]
        val starts = (custom + common.filter { it.startsWith(t) && !it.equals(t, true) }).take(2)
        return (listOfNotNull(exact) + starts).distinct().take(3)
    }
    fun corrected(token: String): String = corrections[token.lowercase()] ?: token
}
