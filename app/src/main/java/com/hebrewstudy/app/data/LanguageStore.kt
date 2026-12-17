package com.hebrewstudy.app.data

import android.content.Context

/** Card translation language. */
enum class AppLanguage(val id: String, val nativeName: String, val englishName: String) {
    EN("en", "English", "English"),
    RU("ru", "Русский", "Russian");

    companion object {
        fun fromId(id: String): AppLanguage = entries.firstOrNull { it.id == id } ?: EN
    }
}

/** Remembers the user's card translation language in SharedPreferences. */
class LanguageStore(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences("hebrew_lang", Context.MODE_PRIVATE)

    var language: AppLanguage
        get() = AppLanguage.fromId(prefs.getString("lang", AppLanguage.EN.id) ?: AppLanguage.EN.id)
        set(v) = prefs.edit().putString("lang", v.id).apply()
}