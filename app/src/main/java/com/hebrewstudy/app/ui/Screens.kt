package com.hebrewstudy.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hebrewstudy.app.data.AppLanguage
import com.hebrewstudy.app.data.Category
import com.hebrewstudy.app.data.LessonModeTitle
import com.hebrewstudy.app.data.ProgressStore
import com.hebrewstudy.app.data.Strings
import com.hebrewstudy.app.data.UiStrings
import com.hebrewstudy.app.data.Vocabulary
import com.hebrewstudy.app.data.VerbConjugations
import com.hebrewstudy.app.data.Word

@Composable
fun CategoryScreen(
    progress: ProgressStore,
    lang: AppLanguage,
    category: Category?,
    onBack: () -> Unit,
    onStartLesson: (String) -> Unit
) {
    val s = UiStrings.forLanguage(lang)
    val words = category?.let { Vocabulary.byCategory(it) } ?: Vocabulary.all
    val learned = words.count { progress.wordLevel(it.id) >= 3 }

    Column(Modifier.fillMaxSize().background(PaperBg).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = s.back)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    category?.let { "${it.icon} ${it.he} · ${it.name(lang)}" } ?: s.allWordsTitle,
                    style = MaterialTheme.typography.headlineMedium
                )
                Text("$learned / ${words.size} ${s.learnedSuffix}", style = MaterialTheme.typography.bodyMedium, color = InkLight)
            }
        }
        Spacer(Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { if (words.isNotEmpty()) learned.toFloat() / words.size else 0f },
            modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
            color = DuoGreen,
            trackColor = Color(0xFFE5E5E5)
        )
        Spacer(Modifier.height(24.dp))

        LessonMode.entries.forEach { mode ->
            val count = when (mode) {
                LessonMode.PRACTICE -> words.size
                LessonMode.PICTURE -> words.count { it.emoji.isNotBlank() }
                LessonMode.LISTEN -> words.size
                LessonMode.TYPE -> words.size
                LessonMode.MIXED -> words.size
                LessonMode.CONJUGATION -> words.count { VerbConjugations.formsFor(it.en) != null }
            }
            ModeCard(mode = mode, count = count, s = s, onClick = { onStartLesson(mode.id) })
            Spacer(Modifier.height(12.dp))
        }
    }
}

private val LessonMode.titleKey: LessonModeTitle
    get() = when (this) {
        LessonMode.PRACTICE -> LessonModeTitle.PRACTICE
        LessonMode.PICTURE -> LessonModeTitle.PICTURE
        LessonMode.LISTEN -> LessonModeTitle.LISTEN
        LessonMode.TYPE -> LessonModeTitle.TYPE
        LessonMode.MIXED -> LessonModeTitle.MIXED
        LessonMode.CONJUGATION -> LessonModeTitle.CONJUGATION
    }

@Composable
private fun ModeCard(mode: LessonMode, count: Int, s: Strings, onClick: () -> Unit) {
    val color = when (mode) {
        LessonMode.PRACTICE -> DuoGreen
        LessonMode.PICTURE -> DuoBlue
        LessonMode.LISTEN -> DuoPurple
        LessonMode.TYPE -> DuoOrange
        LessonMode.MIXED -> DuoRed
        LessonMode.CONJUGATION -> DuoBlue
    }
    Box(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
            .background(color).clickable(onClick = onClick).padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(mode.icon, fontSize = 36.sp)
            Spacer(Modifier.padding(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("${mode.titleHe} · ${mode.titleEn}", style = MaterialTheme.typography.titleLarge, color = Color.White)
                Text("${s.modeDesc[mode.titleKey]} · $count ${s.questionsLabel}", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.85f))
            }
        }
    }
}

@Composable
fun BrowseScreen(progress: ProgressStore, lang: AppLanguage, category: Category?, onBack: () -> Unit) {
    val s = UiStrings.forLanguage(lang)
    val words = category?.let { Vocabulary.byCategory(it) } ?: Vocabulary.all
    Column(Modifier.fillMaxSize().background(PaperBg)) {
        Row(Modifier.fillMaxWidth().background(Color.White).padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = s.back)
            }
            Text(
                category?.let { "${it.icon} ${it.he}" } ?: s.allWordsEmpty,
                style = MaterialTheme.typography.titleLarge
            )
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            words.forEach { w -> WordRow(w, lang, progress.wordLevel(w.id)) }
        }
    }
}

@Composable
private fun WordRow(word: Word, lang: AppLanguage, level: Int) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color.White).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(word.emoji, fontSize = 28.sp)
        Spacer(Modifier.padding(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(word.he, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Start)
            Text("${word.translit} · ${word.translation(lang)}", style = MaterialTheme.typography.bodyMedium, color = InkLight)
        }
        Text("🔥".repeat(level), fontSize = 12.sp)
    }
}

@Composable
fun ResultsScreen(progress: ProgressStore, lang: AppLanguage, correct: Int, total: Int, onDone: () -> Unit) {
    val s = UiStrings.forLanguage(lang)
    val pct = if (total > 0) correct * 100 / total else 0
    Column(
        Modifier.fillMaxSize().background(PaperBg).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(if (pct >= 80) "🏆" else if (pct >= 50) "🎉" else "💪", fontSize = 96.sp)
        Spacer(Modifier.height(16.dp))
        Text(
            when {
                pct >= 80 -> s.perfect
                pct >= 50 -> s.goodJob
                else -> s.keepPracticing
            },
            style = MaterialTheme.typography.headlineLarge,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text("$correct / $total ${s.correctOf} ($pct%)", style = MaterialTheme.typography.titleMedium, color = InkLight)
        Spacer(Modifier.height(24.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(32.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("⚡", fontSize = 28.sp)
                Text("+${correct * 2} XP", style = MaterialTheme.typography.titleLarge, color = DuoYellow)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("🔥", fontSize = 28.sp)
                Text("${progress.streak} ${s.daysLabel}", style = MaterialTheme.typography.titleLarge, color = DuoOrange)
            }
        }
        Spacer(Modifier.height(32.dp))
        DuolingoButton(s.backHome, DuoGreen) { onDone() }
    }
}