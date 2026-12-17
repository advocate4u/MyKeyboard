package com.mykeyboard

/**
 * Small offline phonetic Hindi helper. Common words use dictionary overrides;
 * other input uses a simple longest-match transliteration map.
 * This is not a complete Indic transliteration engine.
 */
object Transliterator {
    private val words = mapOf(
        "namaste" to "नमस्ते", "namaskar" to "नमस्कार", "bharat" to "भारत",
        "hindi" to "हिन्दी", "mera" to "मेरा", "meri" to "मेरी", "mere" to "मेरे",
        "aap" to "आप", "kaise" to "कैसे", "hain" to "हैं", "hai" to "है",
        "main" to "मैं", "mai" to "मैं", "hum" to "हम", "kya" to "क्या",
        "kyun" to "क्यों", "nahi" to "नहीं", "nahin" to "नहीं", "haan" to "हाँ",
        "achha" to "अच्छा", "theek" to "ठीक", "shukriya" to "शुक्रिया",
        "dhanyawad" to "धन्यवाद", "pyaar" to "प्यार", "dost" to "दोस्त",
        "ghar" to "घर", "kaam" to "काम", "pani" to "पानी", "aaj" to "आज",
        "kal" to "कल", "abhi" to "अभी", "nyay" to "न्याय", "adalat" to "अदालत",
        "vakil" to "वकील", "vakalat" to "वकालत", "dhara" to "धारा",
        "kripya" to "कृपया", "sadar" to "सादर", "mahoday" to "महोदय"
    )
    private val consonants = mapOf(
        "kh" to "ख", "gh" to "घ", "chh" to "छ", "ch" to "च", "jh" to "झ",
        "th" to "थ", "dh" to "ध", "ph" to "फ", "bh" to "भ", "sh" to "श",
        "k" to "क", "g" to "ग", "j" to "ज", "t" to "त", "d" to "द", "n" to "न",
        "p" to "प", "b" to "ब", "m" to "म", "y" to "य", "r" to "र", "l" to "ल",
        "v" to "व", "w" to "व", "s" to "स", "h" to "ह", "z" to "ज़", "f" to "फ़"
    )
    private val vowels = listOf("aa","ai","au","ee","ii","oo","uu","a","i","u","e","o")
    private val matras = mapOf("aa" to "ा","ai" to "ै","au" to "ौ","ee" to "ी","ii" to "ी",
        "oo" to "ू","uu" to "ू","a" to "","i" to "ि","u" to "ु","e" to "े","o" to "ो")

    fun convert(input: String): String {
        val source = input.lowercase()
        words[source]?.let { return it }
        val out = StringBuilder()
        var i = 0
        while (i < source.length) {
            val c = consonants.keys.sortedByDescending { it.length }.firstOrNull { source.startsWith(it, i) }
            if (c == null) {
                val v = vowels.firstOrNull { source.startsWith(it, i) }
                if (v != null) {
                    out.append(mapOf("a" to "अ","aa" to "आ","i" to "इ","ee" to "ई","ii" to "ई",
                        "u" to "उ","oo" to "ऊ","uu" to "ऊ","e" to "ए","ai" to "ऐ","o" to "ओ","au" to "औ")[v])
                    i += v.length
                } else { out.append(source[i]); i++ }
            } else {
                val base = consonants.getValue(c)
                i += c.length
                val v = vowels.firstOrNull { source.startsWith(it, i) }
                if (v != null) { out.append(base).append(matras[v]); i += v.length }
                else {
                    val nextIsConsonant = i < source.length && consonants.keys.any { source.startsWith(it, i) }
                    out.append(base)
                    if (nextIsConsonant) out.append("्")
                }
            }
        }
        return out.toString()
    }
}
