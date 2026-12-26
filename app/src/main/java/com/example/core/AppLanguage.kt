package com.example.core

enum class AppLanguage(
    val code: String,
    val nativeName: String,
    val isRtl: Boolean
) {
    AR("ar", "العربية", true),
    FR("fr", "Français", false),
    EN("en", "English", false),
    ES("es", "Español", false),
    DE("de", "Deutsch", false),
    IT("it", "Italiano", false);

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: AR
    }
}
