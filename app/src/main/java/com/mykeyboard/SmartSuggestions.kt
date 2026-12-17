package com.mykeyboard

object SmartSuggestions {
    private val corrections = mapOf(
        "teh" to "the", "adn" to "and", "thier" to "their", "recieve" to "receive",
        "seperate" to "separate", "definately" to "definitely", "becuase" to "because",
        "woudl" to "would", "tommorow" to "tomorrow", "goverment" to "government",
        "court" to "court", "plaintif" to "plaintiff", "petitoner" to "petitioner"
    )
    private val common = listOf(
        "the","and","that","this","with","from","have","will","your","please","kindly",
        "court","application","respectfully","submitted","prayed","applicant","respondent",
        "है","हैं","और","का","की","के","नहीं","आप","मैं","यह"
    )
    fun suggestions(token: String): List<String> {
        if (token.isBlank()) return emptyList()
        val t = token.lowercase()
        val exact = corrections[t]
        val starts = common.filter { it.startsWith(t) && !it.equals(t, true) }.take(2)
        return (listOfNotNull(exact) + starts).distinct().take(3)
    }
    fun corrected(token: String): String = corrections[token.lowercase()] ?: token
}
