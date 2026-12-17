package com.hebrewstudy.app.data

import android.content.Context
import org.json.JSONObject

/**
 * Simple JSON-free progress store backed by SharedPreferences.
 * Tracks per-word strength (0..5 like Duolingo hearts) plus streak / XP / gems.
 */
class ProgressStore(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences("hebrew_progress", Context.MODE_PRIVATE)

    var xp: Int
        get() = prefs.getInt("xp", 0)
        set(v) = prefs.edit().putInt("xp", v).apply()

    var streak: Int
        get() = prefs.getInt("streak", 0)
        set(v) = prefs.edit().putInt("streak", v).apply()

    private var lastPlayedDay: Long
        get() = prefs.getLong("last_day", 0)
        set(v) = prefs.edit().putLong("last_day", v).apply()

    var gems: Int
        get() = prefs.getInt("gems", 5)
        set(v) = prefs.edit().putInt("gems", v).apply()

    /** Called on app start: keeps the streak alive or resets it after a day off. */
    fun touchStreak() {
        val today = System.currentTimeMillis() / 86_400_000L
        val last = lastPlayedDay
        if (last == 0L) {
            streak = 1
        } else if (today - last >= 2) {
            streak = if (today - last == 1L) streak + 1 else 1
        }
        lastPlayedDay = today
    }

    fun wordLevel(wordId: Int): Int = prefs.getInt("w_$wordId", 0)

    fun markAnswered(wordId: Int, correct: Boolean) {
        val cur = wordLevel(wordId)
        val next = if (correct) minOf(5, cur + 1) else maxOf(0, cur - 1)
        prefs.edit().putInt("w_$wordId", next).apply()
    }

    fun learnedCount(): Int = Vocabulary.all.count { wordLevel(it.id) >= 3 }

    fun masteredCount(): Int = Vocabulary.all.count { wordLevel(it.id) >= 5 }

    fun snapshot(): JSONObject {
        val o = JSONObject()
        o.put("xp", xp)
        o.put("streak", streak)
        o.put("gems", gems)
        o.put("learned", learnedCount())
        o.put("mastered", masteredCount())
        return o
    }
}