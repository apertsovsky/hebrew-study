package com.hebrewstudy.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hebrewstudy.app.data.AppLanguage
import com.hebrewstudy.app.data.Category
import com.hebrewstudy.app.data.ProgressStore
import com.hebrewstudy.app.data.UiStrings
import com.hebrewstudy.app.data.Vocabulary

@Composable
fun HomeScreen(
    progress: ProgressStore,
    lang: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    onOpenCategory: (Category?) -> Unit,
    onOpenCoach: () -> Unit = {}
) {
    val s = UiStrings.forLanguage(lang)
    var settingsOpen by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(s.learnTitle, style = MaterialTheme.typography.headlineLarge, color = DuoGreen)
                        Text(s.appSubtitle, style = MaterialTheme.typography.titleMedium, color = InkLight)
                    }
                    IconButton(onClick = { settingsOpen = true }) {
                        Icon(Icons.Filled.Settings, contentDescription = s.settingsTitle, tint = InkLight)
                    }
                }
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                    StatChip("🔥", progress.streak.toString(), s.streak)
                    StatChip("⚡", progress.xp.toString(), s.xp)
                    StatChip("💎", progress.gems.toString(), s.gems)
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                    Text("${s.learnedLabel}: ${progress.learnedCount()} / ${Vocabulary.all.size}", style = MaterialTheme.typography.bodyMedium, color = InkLight)
                    Text("${s.masteredLabel}: ${progress.masteredCount()}", style = MaterialTheme.typography.bodyMedium, color = InkLight)
                }
            }
        }

        item {
            CoachCard(
                title = s.coachTitle,
                desc = s.coachDesc,
                dueText = String.format(s.dueCount, progress.dueCount()),
                onClick = onOpenCoach
            )
        }

        items(Category.entries.size) { idx ->
            val cat = Category.entries[idx]
            val words = Vocabulary.byCategory(cat)
            val catLearned = words.count { progress.wordLevel(it.id) >= 3 }
            val pct = if (words.isNotEmpty()) catLearned * 100 / words.size else 0

            CategoryCard(
                cat = cat,
                lang = lang,
                progressText = "$catLearned / ${words.size}",
                progressPct = pct,
                onClick = { onOpenCategory(cat) }
            )
        }

        item {
            Box(
                modifier = Modifier.fillMaxWidth().height(56.dp).clip(RoundedCornerShape(16.dp))
                    .background(DuoBlue).clickable { onOpenCategory(null) }
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(s.browseAll, color = Color.White, style = MaterialTheme.typography.titleMedium)
            }
        }
    }

    if (settingsOpen) {
        LanguageSettingsDialog(
            lang = lang,
            onPick = { picked ->
                onLanguageChange(picked)
                settingsOpen = false
            },
            onDismiss = { settingsOpen = false }
        )
    }
}

@Composable
private fun CoachCard(title: String, desc: String, dueText: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
            .background(DuoPurple).clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Column {
            Text(title, color = Color.White, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(4.dp))
            Text(desc, color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(8.dp))
            Text(dueText, color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun StatChip(icon: String, value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(icon, fontSize = 24.sp)
        Text(value, style = MaterialTheme.typography.titleLarge, color = DuoGreen)
        Text(label, style = MaterialTheme.typography.bodyMedium, color = InkLight)
    }
}

@Composable
private fun CategoryCard(
    cat: Category,
    lang: AppLanguage,
    progressText: String,
    progressPct: Int,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
            .background(Color.White).clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(cat.icon, fontSize = 32.sp)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(cat.he, style = MaterialTheme.typography.titleLarge, color = InkDark)
                    Text(cat.name(lang), style = MaterialTheme.typography.bodyMedium, color = InkLight)
                }
                Text(progressText, style = MaterialTheme.typography.bodyMedium, color = InkLight)
            }
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progressPct / 100f },
                color = DuoGreen,
                trackColor = Color(0xFFE5E5E5)
            )
        }
    }
}

@Composable
private fun LanguageSettingsDialog(
    lang: AppLanguage,
    onPick: (AppLanguage) -> Unit,
    onDismiss: () -> Unit
) {
    val s = UiStrings.forLanguage(lang)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(s.settingsTitle, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text(s.settingsSubtitle, style = MaterialTheme.typography.bodyMedium, color = InkLight)
                Spacer(Modifier.height(12.dp))
                AppLanguage.entries.forEach { l ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onPick(l) }
                            .padding(vertical = 4.dp, horizontal = 8.dp)
                    ) {
                        RadioButton(selected = l == lang, onClick = { onPick(l) })
                        Spacer(Modifier.width(8.dp))
                        Text(l.nativeName, fontWeight = if (l == lang) FontWeight.Bold else FontWeight.Normal)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(s.languageHint, style = MaterialTheme.typography.bodySmall, color = InkLight)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(s.settingsClose) }
        }
    )
}
