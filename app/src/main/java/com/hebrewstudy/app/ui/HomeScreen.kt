package com.hebrewstudy.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hebrewstudy.app.data.Category
import com.hebrewstudy.app.data.ProgressStore
import com.hebrewstudy.app.data.Vocabulary

@Composable
fun HomeScreen(progress: ProgressStore, onOpenCategory: (Category?) -> Unit) {
    val xp = progress.xp
    val streak = progress.streak
    val gems = progress.gems
    val learned = progress.learnedCount()
    val mastered = progress.masteredCount()

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Text("למוד עברית", style = MaterialTheme.typography.headlineLarge, color = DuoGreen)
                Text("Hebrew Study", style = MaterialTheme.typography.titleMedium, color = InkLight)
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                    StatChip("🔥", "$streak", "streak")
                    StatChip("⚡", "$xp", "XP")
                    StatChip("💎", "$gems", "gems")
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                    Text("Learned: $learned / ${Vocabulary.all.size}", style = MaterialTheme.typography.bodyMedium, color = InkLight)
                    Text("Mastered: $mastered", style = MaterialTheme.typography.bodyMedium, color = InkLight)
                }
            }
        }

        items(Category.entries.size) { idx ->
            val cat = Category.entries[idx]
            val words = Vocabulary.byCategory(cat)
            val catLearned = words.count { progress.wordLevel(it.id) >= 3 }
            val pct = if (words.isNotEmpty()) catLearned * 100 / words.size else 0

            CategoryCard(
                cat = cat,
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
                Text("📚 Browse All Words", color = Color.White, style = MaterialTheme.typography.titleMedium)
            }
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
                    Text(cat.ru, style = MaterialTheme.typography.bodyMedium, color = InkLight)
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