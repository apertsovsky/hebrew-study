package com.hebrewstudy.app.ui

import com.hebrewstudy.app.data.Word

/**
 * Builds the sequence of exercise steps for a lesson.
 * Each step is one "question card" shown to the user, Duolingo-style.
 */
sealed class Exercise {
    /** Show picture + English, pick the correct Hebrew among 4 options. */
    data class PictureToHebrew(val word: Word, val options: List<Word>) : Exercise()
    /** Show Hebrew word, pick the correct English meaning among 4 options. */
    data class HebrewToEnglish(val word: Word, val options: List<Word>) : Exercise()
    /** Show English, type the Hebrew answer (free text, checked loosely). */
    data class TypeHebrew(val word: Word) : Exercise()
    /** Show Hebrew, choose the correct transliteration among options. */
    data class HebrewToTranslit(val word: Word, val options: List<Word>) : Exercise()
    /** Show a pronoun + form prompt for a verb, pick the correct conjugated form. */
    data class Conjugation(val word: Word, val options: List<Word>) : Exercise()
}

enum class LessonMode(val id: String, val titleHe: String, val titleEn: String, val icon: String) {
    PRACTICE("practice", "תרגול", "Practice", "🎯"),
    PICTURE("picture", "תמונות", "Pictures", "🖼️"),
    LISTEN("listen", "הקשבה", "Listening", "🎧"),
    TYPE("type", "כתיבה", "Writing", "✍️"),
    MIXED("mixed", "מעורב", "Mixed", "🎲"),
    CONJUGATION("conjugation", "צורות פועלים", "Verb Forms", "🔤");

    companion object {
        fun fromId(id: String): LessonMode = entries.firstOrNull { it.id == id } ?: PRACTICE
    }
}

object ExerciseFactory {

    fun buildCoachSteps(words: List<Word>, seed: Long = System.nanoTime()): List<Exercise> {
        val rnd = java.util.Random(seed)
        val pool = words.shuffled(rnd)
        return pool.map { w ->
            when (rnd.nextInt(4)) {
                0 -> Exercise.PictureToHebrew(w, distractors(w, pool, 4))
                1 -> Exercise.HebrewToEnglish(w, distractors(w, pool, 4))
                2 -> Exercise.TypeHebrew(w)
                else -> Exercise.HebrewToTranslit(w, distractors(w, pool, 4))
            }
        }
    }

    fun buildSteps(words: List<Word>, mode: LessonMode, seed: Long = System.nanoTime()): List<Exercise> {
        if (words.isEmpty()) return emptyList()
        val rnd = java.util.Random(seed)
        val pool = words.shuffled(rnd)

        return when (mode) {
            LessonMode.PICTURE -> pool.map { Exercise.PictureToHebrew(it, distractors(it, pool, 4)) }
            LessonMode.TYPE -> pool.map { Exercise.TypeHebrew(it) }
            LessonMode.LISTEN -> pool.map { w ->
                // "listening": hear the Hebrew (TTS) and pick the English meaning
                Exercise.HebrewToEnglish(w, distractors(w, pool, 4))
            }
            LessonMode.PRACTICE -> pool.map { w ->
                when (rnd.nextInt(3)) {
                    0 -> Exercise.PictureToHebrew(w, distractors(w, pool, 4))
                    1 -> Exercise.HebrewToEnglish(w, distractors(w, pool, 4))
                    else -> Exercise.HebrewToTranslit(w, distractors(w, pool, 4))
                }
            }
            LessonMode.CONJUGATION -> pool.map { Exercise.Conjugation(it, distractors(it, pool, 4)) }
            LessonMode.MIXED -> pool.map { w ->
                when (rnd.nextInt(4)) {
                    0 -> Exercise.PictureToHebrew(w, distractors(w, pool, 4))
                    1 -> Exercise.HebrewToEnglish(w, distractors(w, pool, 4))
                    2 -> Exercise.TypeHebrew(w)
                    else -> Exercise.HebrewToTranslit(w, distractors(w, pool, 4))
                }
            }
        }
    }

    /** Picks 3 distinct wrong answers from the pool, preferring same-category words. */
    private fun distractors(word: Word, pool: List<Word>, total: Int): List<Word> {
        val sameCat = pool.filter { it.category == word.category && it.id != word.id }
        val others = pool.filter { it.category != word.category && it.id != word.id }
        val picked = mutableListOf<Word>()
        val src = (sameCat.shuffled() + others.shuffled()).distinctBy { it.he + it.en }
        for (w in src) {
            if (picked.size >= total - 1) break
            if (w.he != word.he || w.en != word.en) picked.add(w)
        }
        return (listOf(word) + picked).shuffled()
    }

    /** Loose check for typed answers: case/space insensitive, allows missing nikud. */
    fun checkTypedAnswer(expected: String, actual: String): Boolean {
        fun norm(s: String) = s.trim().lowercase()
            .replace(Regex("[\\p{Mn}]"), "") // strip niqqud marks
            .replace(Regex("\\s+"), " ")
        return norm(expected) == norm(actual)
    }
}