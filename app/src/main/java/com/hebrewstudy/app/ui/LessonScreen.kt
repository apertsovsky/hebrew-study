package com.hebrewstudy.app.ui

import android.speech.tts.TextToSpeech
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hebrewstudy.app.data.AppLanguage
import com.hebrewstudy.app.data.Category
import com.hebrewstudy.app.data.Strings
import com.hebrewstudy.app.data.ProgressStore
import com.hebrewstudy.app.data.UiStrings
import com.hebrewstudy.app.data.Vocabulary
import com.hebrewstudy.app.data.VerbConjugations
import java.util.Locale

private const val HEB_LOCALE = "iw-IL"

@Composable
fun rememberHebrewTts(): TextToSpeech? {
    val context = LocalContext.current
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    val holder = remember { arrayOfNulls<TextToSpeech>(1) }
    DisposableEffect(Unit) {
        val engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                holder[0]?.let { eng ->
                    runCatching { eng.language = Locale(HEB_LOCALE) }
                }
                tts = holder[0]
            }
        }
        holder[0] = engine
        onDispose {
            holder[0]?.shutdown()
            holder[0] = null
        }
    }
    return tts
}

@Composable
fun LessonScreen(
    progress: ProgressStore,
    lang: AppLanguage,
    category: Category?,
    mode: LessonMode,
    onFinish: (correct: Int, total: Int) -> Unit,
    onQuit: () -> Unit,
    coach: Boolean
) {
    val s = UiStrings.forLanguage(lang)
    val context = LocalContext.current
    val tts = rememberHebrewTts()

    val steps = remember {
        if (coach) {
            val ids = progress.dueWordIds().take(20)
            ExerciseFactory.buildCoachSteps(Vocabulary.all.filter { it.id in ids })
        } else {
            val pool = category?.let { Vocabulary.byCategory(it) } ?: Vocabulary.all
            // prioritise weak words, mix in some fresh ones
            val words = pool.sortedBy { progress.wordLevel(it.id) }.take(12)
            ExerciseFactory.buildSteps(words, mode)
        }
    }

    var index by remember { mutableStateOf(0) }
    var correctCount by remember { mutableStateOf(0) }
    var wrongCount by remember { mutableStateOf(0) }
    var answered by remember { mutableStateOf(false) }
    var lastCorrect by remember { mutableStateOf(false) }
    var typed by remember { mutableStateOf("") }

    fun submitAnswer(ok: Boolean, wordId: Int) {
        if (answered) return
        answered = true
        lastCorrect = ok
        if (coach) progress.markCoachAnswer(wordId, ok) else progress.markAnswered(wordId, ok)
        if (ok) {
            correctCount += 1
            progress.xp = progress.xp + 2
        } else {
            wrongCount += 1
        }
    }

    fun advance() {
        if (index + 1 >= steps.size) {
            onFinish(correctCount, steps.size)
        } else {
            index += 1
            answered = false
            typed = ""
        }
    }

    if (steps.isEmpty()) {
        Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text("🎉", fontSize = 64.sp)
            Text(s.noWords, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(16.dp))
            DuolingoButton(s.back, DuoBlue) { onQuit() }
        }
        return
    }

    val step = steps[index]
    val totalSteps = steps.size
    val progressFraction = index.toFloat() / totalSteps

    Column(Modifier.fillMaxSize().background(PaperBg)) {
        // top bar: quit + progress + hearts
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { if (wrongCount >= 3 || true) onQuit() }) {
                Icon(Icons.Filled.Close, contentDescription = s.quit, tint = InkLight)
            }
            LinearProgressIndicator(
                progress = { progressFraction },
                modifier = Modifier.weight(1f).height(14.dp).clip(RoundedCornerShape(7.dp)),
                color = DuoGreen,
                trackColor = Color(0xFFE5E5E5)
            )
            Spacer(Modifier.width(12.dp))
            val hearts = (3 - wrongCount).coerceAtLeast(0)
            Text("❤️".repeat(hearts) + "🖤".repeat(3 - hearts), fontSize = 18.sp)
        }

        AnimatedVisibility(
            visible = true,
            enter = slideInVertically(animationSpec = tween(250)) { it } + fadeIn()
        ) {
            Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                when (step) {
                    is Exercise.PictureToHebrew -> {
                        val cur = step
                        var translationVisible by remember(cur.word.id) { mutableStateOf(false) }
                        BigPictureCard(
                            cur.word.emoji, s.picturePromptHe, s.picturePromptEn,
                            onTap = { translationVisible = !translationVisible }
                        ) {
                            AnimatedVisibility(visible = translationVisible) {
                                Box(
                                    modifier = Modifier.padding(bottom = 16.dp).clip(RoundedCornerShape(16.dp))
                                        .background(DuoBlue.copy(alpha = 0.92f)).padding(horizontal = 20.dp, vertical = 10.dp)
                                ) {
                                    Text(
                                        cur.word.translation(lang),
                                        color = Color.White,
                                        style = MaterialTheme.typography.titleMedium,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                        // picture mode: no translations anywhere on the card - tap the picture to reveal
                        OptionGrid(cur.options.map { it.he }) { chosenIdx ->
                            val ok = chosenIdx == cur.options.indexOfFirst { it.he == cur.word.he }
                            submitAnswer(ok, cur.word.id)
                        }
                        AnswerFooter(answered, lastCorrect, s = s, onNext = ::advance, onFinished = ::advance)
                    }

                    is Exercise.HebrewToEnglish -> {
                        val cur = step
                        HebrewPromptCard(cur.word.he, showTranslit = mode == LessonMode.LISTEN, s = s, onSpeak = {
                            tts?.speak(cur.word.he, TextToSpeech.QUEUE_FLUSH, null, "w${cur.word.id}")
                        })
                        OptionGrid(cur.options.map { it.translation(lang) }, cur.options.map { it.emoji }) { chosen ->
                            val ok = cur.options.getOrNull(chosen)?.id == cur.word.id
                            submitAnswer(ok, cur.word.id)
                        }
                        AnswerFooter(answered, lastCorrect, s = s, onNext = ::advance, onFinished = ::advance)
                    }

                    is Exercise.TypeHebrew -> {
                        val cur = step
                        var translationVisible by remember(cur.word.id) { mutableStateOf(false) }
                        BigPictureCard(
                            cur.word.emoji, s.typePromptHe, s.typePromptEn,
                            onTap = { translationVisible = !translationVisible }
                        ) {
                            AnimatedVisibility(visible = translationVisible) {
                                Box(
                                    modifier = Modifier.padding(bottom = 16.dp).clip(RoundedCornerShape(16.dp))
                                        .background(DuoBlue.copy(alpha = 0.92f)).padding(horizontal = 20.dp, vertical = 10.dp)
                                ) {
                                    Text(
                                        cur.word.translation(lang),
                                        color = Color.White,
                                        style = MaterialTheme.typography.titleMedium,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                        OutlinedTextField(
                            value = typed,
                            onValueChange = { typed = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text(s.typePlaceholder, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
                            textStyle = MaterialTheme.typography.headlineMedium.copy(textAlign = TextAlign.Center),
                            enabled = !answered
                        )
                        DuolingoButton(
                            text = if (answered) s.continue_ else s.check,
                            color = when {
                                !answered -> DuoGreen
                                lastCorrect -> DuoGreen
                                else -> DuoRed
                            },
                            enabled = typed.isNotBlank() || answered
                        ) {
                            if (!answered) {
                                val ok = ExerciseFactory.checkTypedAnswer(cur.word.he, typed)
                                submitAnswer(ok, cur.word.id)
                            } else {
                                advance()
                            }
                        }
                        if (answered && !lastCorrect) {
                            Text("${s.correctAnswerHe}: ${cur.word.he} (${cur.word.translit})", color = DuoRed, style = MaterialTheme.typography.titleMedium, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                        }
                    }

                    is Exercise.HebrewToTranslit -> {
                        val cur = step
                        HebrewPromptCard(cur.word.he, showTranslit = false, s = s) {
                            tts?.speak(cur.word.he, TextToSpeech.QUEUE_FLUSH, null, "w${cur.word.id}")
                        }
                        OptionGrid(cur.options.map { it.translit }, cur.options.map { it.emoji }) { chosen ->
                            val ok = cur.options.getOrNull(chosen)?.id == cur.word.id
                            submitAnswer(ok, cur.word.id)
                        }
                        AnswerFooter(answered, lastCorrect, s = s, onNext = ::advance, onFinished = ::advance)
                    }

                    is Exercise.Conjugation -> {
                        val cur = step
                        val forms = VerbConjugations.formsFor(cur.word.en)
                        if (forms == null) {
                            Text(s.noWords, style = MaterialTheme.typography.titleLarge)
                        } else {
                            // rotate through the four form prompts so each question varies
                            val promptIdx = (cur.word.id + index) % 4
                            val prompt = when (promptIdx) {
                                0 -> s.conjFormPresent
                                1 -> s.conjFormPresentPl
                                2 -> s.conjFormPast
                                else -> s.conjFormFuture
                            }
                            val answer = when (promptIdx) {
                                0 -> forms.presentM
                                1 -> forms.presentP
                                2 -> forms.past1s
                                else -> forms.future1s
                            }
                            // options: this form plus forms of other verbs in the pool
                            // (remembered: must not reshuffle when the answer state triggers recomposition)
                            val choices = remember(cur.word.id) {
                                val decoys = cur.options.filter { it.id != cur.word.id }
                                    .mapNotNull { VerbConjugations.formsFor(it.en) }
                                    .shuffled().take(3)
                                    .map { listOf(it.presentM, it.presentP, it.past1s, it.future1s) }
                                    .flatten().shuffled()
                                (listOf(answer) + decoys).shuffled()
                            }
                            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                                    Text("🔤", fontSize = 48.sp)
                                    Text("${cur.word.he} (${cur.word.translit})", style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                                    Text("→ ${cur.word.translation(lang)}", style = MaterialTheme.typography.bodyMedium, color = InkLight, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                                    Spacer(Modifier.height(8.dp))
                                    Text(prompt, style = MaterialTheme.typography.titleMedium, color = DuoBlue, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                                }
                                choices.chunked(2).forEach { rowChoices ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                        rowChoices.forEach { form ->
                                            Box(
                                                modifier = Modifier.weight(1f).clip(RoundedCornerShape(14.dp))
                                                    .background(Color.White).border(2.dp, Color(0xFFE5E5E5), RoundedCornerShape(14.dp))
                                                    .clickable { submitAnswer(form == answer, cur.word.id) }.padding(16.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(form, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
                                            }
                                        }
                                        if (rowChoices.size == 1) Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                            AnswerFooter(answered, lastCorrect, s = s, onNext = ::advance, onFinished = ::advance)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BigPictureCard(
    emoji: String,
    titleHe: String,
    titleEn: String,
    onTap: (() -> Unit)? = null,
    tooltip: (@Composable () -> Unit)? = null
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Text(titleHe, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        Text(titleEn, style = MaterialTheme.typography.bodyMedium, color = InkLight, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))
        val boxModifier = Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(24.dp))
            .background(Color.White).border(2.dp, Color(0xFFE5E5E5), RoundedCornerShape(24.dp))
        if (onTap != null) {
            Box(modifier = boxModifier.clickable(onClick = onTap), contentAlignment = Alignment.Center) {
                Text(emoji, fontSize = 96.sp)
            }
        } else {
            Box(modifier = boxModifier, contentAlignment = Alignment.Center) {
                Text(emoji, fontSize = 96.sp)
            }
        }
        if (tooltip != null) {
            Spacer(Modifier.height(8.dp))
            tooltip()
        }
    }
}

@Composable
private fun HebrewPromptCard(he: String, showTranslit: Boolean, s: Strings, onSpeak: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                .background(DuoBlue.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
                Text(he, style = MaterialTheme.typography.headlineLarge.copy(fontSize = 44.sp), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                if (showTranslit) {
                    Spacer(Modifier.height(8.dp))
                }
                IconButton(onClick = onSpeak) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = s.speak, tint = DuoBlue, modifier = Modifier.size(48.dp))
                }
            }
        }
    }
}

@Composable
private fun OptionGrid(primary: List<String>, secondary: List<String> = emptyList(), onPick: (Int) -> Unit) {
    // simple 2-column grid of answer buttons (indices resolve positionally: labels can collide)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        primary.chunked(2).forEachIndexed { rowIndex, row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                row.forEachIndexed { colIdx, label ->
                    val i = rowIndex * 2 + colIdx
                    Box(
                        modifier = Modifier.weight(1f).clip(RoundedCornerShape(14.dp))
                            .background(Color.White).border(2.dp, Color(0xFFE5E5E5), RoundedCornerShape(14.dp))
                            .clickable { onPick(i) }.padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            if (secondary.isNotEmpty()) {
                                Text(secondary.getOrNull(i) ?: "", fontSize = 20.sp)
                            }
                            Text(label, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
                        }
                    }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun AnswerFooter(answered: Boolean, lastCorrect: Boolean, s: Strings, onNext: () -> Unit, onFinished: () -> Unit) {
    AnimatedVisibility(visible = answered, enter = fadeIn()) {
        Column(Modifier.fillMaxWidth()) {
            DuolingoButton(
                text = if (lastCorrect) s.correct else s.tryAgain,
                color = if (lastCorrect) DuoGreen else DuoRed,
                onClick = onNext
            )
        }
    }
}

@Composable
fun DuolingoButton(text: String, color: Color, enabled: Boolean = true, onClick: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
            .background(if (enabled) color else Color(0xFFE5E5E5))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = if (enabled) Color.White else InkLight, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
    }
}