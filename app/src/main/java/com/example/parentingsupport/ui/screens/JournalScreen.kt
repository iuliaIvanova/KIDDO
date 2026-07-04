package com.example.parentingsupport.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.ui.unit.sp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalContext
import com.example.parentingsupport.R
import androidx.compose.runtime.remember
import com.example.parentingsupport.navigation.Routes
import androidx.compose.runtime.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.SetOptions
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.foundation.BorderStroke
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember

val JournalBg= Color(0xFFF8F3EC)
private val JournalCardWhite = Color(0xFFFFFCFA)
val JournalTextPrimary = Color(0xFF453A73)
private val JournalTextSecondary = Color(0xFF6F698A)
val JournalPurple = Color(0xFF8E7AE6)
private val JournalPurpleLight = Color(0xFFB9A8F3)
private val JournalLavender = Color(0xFFECE2FF)
private val JournalYellow = Color(0xFFFFF0C8)

data class JournalEntry(
    val id: String = "",
    val userId: String = "",
    val emotions: List<String> = emptyList(),
    val note: String = "",
    val place: String = "",
    val whatHappened: String = "",
    val outcome: String = "",
    val intensity: String = "",
    val triggers: List<String> = emptyList(),
    val duration: String = "",
    val recoverySpeed: String = "",
    val forecastTitle: String = "",
    val forecastInsight: String = "",
    val createdAt: Long = 0L
)

fun journalEntriesDocument(userId: String) = FirebaseFirestore.getInstance()
    .collection("users")
    .document(userId)
    .collection("children")
    .document("primary")

private fun Any?.toJournalMap(): Map<String, Any>? {
    val rawMap = this as? Map<*, *> ?: return null
    return rawMap.entries.mapNotNull { (key, value) ->
        val stringKey = key as? String ?: return@mapNotNull null
        value?.let { stringKey to it }
    }.toMap().takeIf { it.journalString("id").isNotBlank() }
}

private fun mergeJournalEntries(
    cloudEntries: List<Map<String, Any>>,
    localEntries: List<Map<String, Any>>
): List<Map<String, Any>> {
    val merged = linkedMapOf<String, Map<String, Any>>()
    cloudEntries.forEach { entry -> merged[entry.journalString("id")] = entry }
    localEntries.forEach { entry -> merged[entry.journalString("id")] = entry }
    return merged.values.sortedByDescending { it.journalLong("createdAt") }
}

fun Any?.toJournalEntry(ownerId: String): JournalEntry? {
    val map = this as? Map<*, *> ?: return null
    return JournalEntry(
        id = map.journalString("id").ifBlank { return null },
        userId = map.journalString("userId").ifBlank { ownerId },
        emotions = map.journalStringList("emotions"),
        note = map.journalString("note"),
        place = map.journalString("place"),
        whatHappened = map.journalString("whatHappened"),
        outcome = map.journalString("outcome"),
        intensity = map.journalString("intensity"),
        triggers = map.journalStringList("triggers"),
        duration = map.journalString("duration"),
        recoverySpeed = map.journalString("recoverySpeed"),
        forecastTitle = map.journalString("forecastTitle"),
        forecastInsight = map.journalString("forecastInsight"),
        createdAt = map.journalLong("createdAt")
    )
}

fun Map<*, *>.journalString(key: String): String = this[key] as? String ?: ""

fun Map<*, *>.journalStringList(key: String): List<String> =
    (this[key] as? List<*>)
        ?.filterIsInstance<String>()
        .orEmpty()

fun Map<*, *>.journalLong(key: String): Long {
    return when (val value = this[key]) {
        is Number -> value.toLong()
        else -> 0L
    }
}

fun Map<*, *>.journalFloatList(key: String): List<Float> =
    (this[key] as? List<*>)
        ?.mapNotNull { (it as? Number)?.toFloat() }
        .orEmpty()

@Composable
fun JournalScreen(navController: NavController) {
    var entries by remember { mutableStateOf<List<JournalEntry>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var refreshKey by remember { mutableStateOf(0) }
    val context = LocalContext.current

    val userId = FirebaseAuth.getInstance().currentUser?.uid

    LaunchedEffect(userId, refreshKey) {
        if (userId == null) {
            isLoading = false
            return@LaunchedEffect
        }

        val localEntries = JournalLocalStore.loadEntries(context, userId)

        entries = localEntries
            .mapNotNull { it.toJournalEntry(userId) }
            .sortedByDescending { it.createdAt }

        isLoading = false

        val document = journalEntriesDocument(userId)
        document.get()
            .addOnSuccessListener { snapshot ->
                val deletedIds = JournalLocalStore.deletedEntryIds(context, userId)
                val cloudEntries = (snapshot.get("journalEntries") as? List<*>)
                    .orEmpty()
                    .mapNotNull { it.toJournalMap() }
                    .filterNot { it.journalString("id") in deletedIds }

                val activeLocalEntries = localEntries
                    .filterNot { it.journalString("id") in deletedIds }
                val mergedEntries = mergeJournalEntries(cloudEntries, activeLocalEntries)
                JournalLocalStore.replaceEntries(context, userId, mergedEntries)
                entries = mergedEntries
                    .mapNotNull { it.toJournalEntry(userId) }
                    .sortedByDescending { it.createdAt }

                document.set(
                    mapOf(
                        "journalEntries" to mergedEntries,
                        "journalUpdatedAt" to System.currentTimeMillis()
                    ),
                    SetOptions.merge()
                ).addOnSuccessListener {
                    JournalLocalStore.clearDeletedEntryIds(context, userId)
                }
            }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(JournalBg)
            .verticalScroll(rememberScrollState())
            .padding(WindowInsets.safeDrawing.asPaddingValues())
            .padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        JournalTopBar(
            onBack = { navController.popBackStack() },
            onNewEntry = {
                navController.navigate(Routes.JOURNAL_ENTRY)
            }
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Child Journal",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.ExtraBold,
            color = JournalTextPrimary
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Understand your child better 💛",
            style = MaterialTheme.typography.bodyLarge,
            color = JournalTextSecondary
        )

        Spacer(modifier = Modifier.height(18.dp))

        JournalHeroCard()

        Spacer(modifier = Modifier.height(18.dp))

        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = JournalPurple)
            }
        } else if (entries.isEmpty()) {
            EmptyJournalCard(
                onStartClick = {
                    navController.navigate(Routes.JOURNAL_ENTRY)
                }
            )
        } else {
            RecentEntriesSection(
                entries = entries,
                onEntryClick = { entry ->
                    navController.navigate("${Routes.JOURNAL_ENTRY_DETAIL}/${entry.id}")
                },
                onEntryDeleted = {
                    refreshKey++
                },
                onViewAll = {
                    navController.navigate(Routes.JOURNAL_ALL_ENTRIES)
                }
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        PremiumJournalPromptsCard()

        Spacer(modifier = Modifier.height(18.dp))

        InsightsCard()

        Spacer(modifier = Modifier.height(18.dp))
    }
}
@Composable
private fun RecentEntriesSection(
    entries: List<JournalEntry>,
    onEntryClick: (JournalEntry) -> Unit,
    onEntryDeleted: () -> Unit,
    onViewAll: () -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Recent entries",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = JournalTextPrimary,
                modifier = Modifier.weight(1f)
            )

            Text(
                text = "View all",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = JournalPurple,
                modifier = Modifier.clickable { onViewAll() }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        entries.take(3).forEach { entry ->
            JournalEntryCard(
                entry = entry,
                onClick = { onEntryClick(entry) },
                onDeleted = onEntryDeleted
            )
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
fun JournalEntryCard(
    entry: JournalEntry,
    onClick: () -> Unit = {},
    onDeleted: () -> Unit = {}
) {
    val context = LocalContext.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(1.dp, Color(0xFFECE5F5))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(54.dp),
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFFF8F2EA)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = entry.emotions.firstOrNull()?.emotionEmoji() ?: "📝",
                        style = MaterialTheme.typography.headlineSmall
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.generatedTitle(),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = JournalTextPrimary
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = entry.createdAt.formatDateTime(),
                    style = MaterialTheme.typography.bodySmall,
                    color = JournalTextSecondary
                )

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = entry.whatHappened.ifBlank { entry.note }.ifBlank { entry.forecastInsight },
                    style = MaterialTheme.typography.bodySmall,
                    color = JournalTextPrimary,
                    maxLines = 2
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFFFFF0C8)
            )
            {
                Text(
                    text = entry.categoryLabel(),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF7A5A16),
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                )
            }
            Spacer(modifier = Modifier.width(4.dp))

            var expanded by remember { mutableStateOf(false) }

            Box {

                IconButton(
                    onClick = { expanded = true }
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "More",
                        tint = JournalTextSecondary
                    )
                }

                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {

                    DropdownMenuItem(
                        text = {
                            Text("Delete")
                        },
                        onClick = {
                            val rawEntry = JournalLocalStore
                                .loadEntries(context, entry.userId)
                                .firstOrNull { it.journalString("id") == entry.id }

                            JournalLocalStore.deleteEntry(context, entry.userId, entry.id)

                            if (rawEntry != null) {
                                journalEntriesDocument(entry.userId).update(
                                    "journalEntries",
                                    FieldValue.arrayRemove(rawEntry),
                                    "journalUpdatedAt",
                                    System.currentTimeMillis()
                                )
                            }

                            onDeleted()

                            expanded = false
                        }
                    )
                }
            }
        }
    }
}
@Composable
private fun JournalTopBar(
    onBack: () -> Unit,
    onNewEntry: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = JournalTextPrimary
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Surface(
            modifier = Modifier
                .height(46.dp)
                .clickable { onNewEntry() },
            shape = RoundedCornerShape(18.dp),
            color = JournalLavender
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    tint = JournalTextPrimary,
                    modifier = Modifier.size(22.dp)
                )

                Spacer(modifier = Modifier.width(6.dp))

                Text(
                    text = "New entry",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = JournalTextPrimary
                )
            }
        }
    }
}

@Composable
private fun JournalHeroCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFECE2FF)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            // ICON BOX (mai mic + proporțional)
            Box(
                modifier = Modifier
                    .size(72.dp) // 🔥 puțin mai mare cardul
                    .background(
                        color = Color(0xFFF3ECFF),
                        shape = RoundedCornerShape(20.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.cartea1),
                    contentDescription = "Journal",
                    modifier = Modifier.size(85.dp) // 🔥 AICI e cheia
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Your space to reflect and grow",
                    style = MaterialTheme.typography.titleMedium, // 🔥 IMPORTANT (nu Large!)
                    fontWeight = FontWeight.Bold,
                    color = JournalTextPrimary
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Write about your child's emotions, behaviors, important moments and small wins.",
                    style = MaterialTheme.typography.bodyMedium, // 🔥 mai mic, ca în design
                    color = JournalTextPrimary,
                    lineHeight = 20.sp // 🔥 aer între rânduri
                )
            }
        }
    }
}

@Composable
private fun EmptyJournalCard(
    onStartClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        colors = CardDefaults.cardColors(containerColor = JournalCardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                modifier = Modifier.size(72.dp),
                shape = CircleShape,
                color = JournalYellow
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.EditNote,
                        contentDescription = null,
                        tint = Color(0xFFE0A62F),
                        modifier = Modifier.size(38.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "No entries yet",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = JournalTextPrimary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Start by writing how your child felt today, what happened, and what helped.",
                style = MaterialTheme.typography.bodyLarge,
                color = JournalTextSecondary
            )

            Spacer(modifier = Modifier.height(18.dp))

            Button(
                onClick = onStartClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues(0.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.horizontalGradient(
                                listOf(JournalPurpleLight, JournalPurple)
                            ),
                            shape = RoundedCornerShape(24.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Write first entry ✨",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun PremiumJournalPromptsCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
        border = BorderStroke(1.dp, Color(0xFFECE5F5))
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color(0xFFFFFCFA),
                            Color(0xFFFFEEF4),
                            Color(0xFFEAF8EF)
                        )
                    )
                )
                .padding(18.dp)
        ) {
            Text(
                text = "Need a writing idea?",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = JournalTextPrimary
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Pick one small thing from today. The best entries are simple and honest.",
                style = MaterialTheme.typography.bodyMedium,
                color = JournalTextSecondary,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            PremiumJournalPromptItem(
                emoji = "🙂",
                title = "What feeling showed up?",
                subtitle = "Name the emotion and the moment it started.",
                color = Color(0xFFFFF0C8)
            )
            Spacer(modifier = Modifier.height(10.dp))
            PremiumJournalPromptItem(
                emoji = "⚡",
                title = "What changed the mood?",
                subtitle = "Noise, transition, hunger, tiredness or a new place.",
                color = Color(0xFFFFE6DD)
            )
            Spacer(modifier = Modifier.height(10.dp))
            PremiumJournalPromptItem(
                emoji = "✨",
                title = "What helped even a little?",
                subtitle = "A sentence, hug, break, routine or distraction.",
                color = Color(0xFFECE2FF)
            )
        }
    }
}

@Composable
private fun PremiumJournalPromptItem(
    emoji: String,
    title: String,
    subtitle: String,
    color: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White.copy(alpha = 0.66f), RoundedCornerShape(22.dp))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(52.dp),
            shape = RoundedCornerShape(18.dp),
            color = color
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = emoji,
                    style = MaterialTheme.typography.titleLarge
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = JournalTextPrimary
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = JournalTextSecondary,
                lineHeight = 19.sp
            )
        }
    }
}

@Composable
private fun WhatToWriteCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        colors = CardDefaults.cardColors(containerColor = JournalCardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "What can you write here?",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = JournalTextPrimary
            )

            Spacer(modifier = Modifier.height(14.dp))

            JournalTrackItem("😊", "Emotions", "Happy, sad, anxious, angry or tired")
            Spacer(modifier = Modifier.height(12.dp))
            JournalTrackItem("⚡", "Difficult moments", "Crying, tantrums, fears or bedtime struggles")
            Spacer(modifier = Modifier.height(12.dp))
            JournalTrackItem("⭐", "Small wins", "Moments when your child tried or improved")
        }
    }
}

@Composable
private fun JournalTrackItem(
    emoji: String,
    title: String,
    subtitle: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(
            modifier = Modifier.size(52.dp),
            shape = RoundedCornerShape(18.dp),
            color = Color(0xFFF8F2EA)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = emoji,
                    style = MaterialTheme.typography.titleLarge
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = JournalTextPrimary
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = JournalTextSecondary
            )
        }
    }
}

@Composable
fun InsightsCard() {

    Column {

        // TITLE "Insights"
        Text(
            text = "Insights",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF6F698A), // puțin mai soft decât restul
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // CARD
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFEDE7F6)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                // 🔹 LEFT SIDE (TEXT)
                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "✨",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            text = "You’re showing up. That matters.",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF4C3F73)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Journaling helps you build connection and understand your child better.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF4C3F73),
                        lineHeight = 20.sp
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // 🔹 RIGHT SIDE (IMAGE)
                Image(
                    painter = painterResource(id = R.drawable.inima), // 🔥 imaginea ta
                    contentDescription = "Care",
                    modifier = Modifier.size(95.dp)
                )
            }
        }
    }

}
private fun String.emotionEmoji(): String {
    return when (this) {
        "Happy" -> "🙂"
        "Anxious" -> "😟"
        "Sad" -> "☹️"
        "Angry" -> "😡"
        "Overwhelmed" -> "🌀"
        "Tired" -> "😴"
        "Excited" -> "🤩"
        else -> "📝"
    }
}

private fun JournalEntry.generatedTitle(): String {
    return when {
        emotions.contains("Anxious") -> "Anxious moment"
        emotions.contains("Angry") -> "Big emotions"
        emotions.contains("Overwhelmed") -> "Overwhelmed moment"
        emotions.contains("Sad") -> "Sensitive moment"
        emotions.contains("Happy") -> "Happy moment"
        emotions.contains("Excited") -> "Proud moment"
        forecastTitle.isNotBlank() -> forecastTitle
        else -> "Journal entry"
    }
}

private fun JournalEntry.categoryLabel(): String {
    return when {
        forecastTitle.contains("calmer", ignoreCase = true) -> "Milestone"
        emotions.any { it in listOf("Angry", "Overwhelmed", "Anxious", "Sad") } -> "Behavior"
        else -> "Emotions"
    }
}

private fun Long.formatDateTime(): String {
    if (this == 0L) return ""
    val formatter = SimpleDateFormat("MMM dd, yyyy • h:mm a", Locale.ENGLISH)
    return formatter.format(Date(this))
}
