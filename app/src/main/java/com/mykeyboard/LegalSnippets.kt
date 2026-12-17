package com.mykeyboard

object LegalSnippets {
    val entries = linkedMapOf(
        "rwp" to "Respectfully submitted.",
        "prayer" to "It is, therefore, most respectfully prayed that this Hon’ble Court may kindly be pleased to:",
        "honble" to "Hon’ble Court",
        "applicant" to "The applicant most respectfully submits as under:",
        "respondent" to "The respondent most respectfully submits as under:",
        "undertaking" to "The applicant undertakes to abide by any order passed by this Hon’ble Court.",
        "notice" to "Notice be issued to the opposite party for the date fixed.",
        "sincerely" to "Yours faithfully,"
    )
    fun expand(token: String): String? = entries[token.lowercase()]
}
