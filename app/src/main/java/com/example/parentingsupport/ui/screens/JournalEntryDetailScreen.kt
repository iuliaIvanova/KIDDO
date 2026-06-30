package com.example.parentingsupport.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val DetailBg = Color(0xFFF8F3EC)
private val DetailCard = Color(0xFFFFFCFA)
private val DetailText = Color(0xFF33205F)
private val DetailMuted = Color(0xFF756A92)
private val DetailPurple = Color(0xFF8E7AE6)
private val DetailPurpleSoft = Color(0xFFECE2FF)
private val DetailPinkSoft = Color(0xFFFFE7F1)
private val DetailMintSoft = Color(0xFFE5F8EF)
private val DetailPeachSoft = Color(0xFFFFF0DB)
private val DetailGreen = Color(0xFF35A866)
private val DetailYellow = Color(0xFFE0A62F)
private val DetailRed = Color(0xFFE06B58)

private data class JournalDetailUi(
    val id: String = "",
    val emotions: List<String> = emptyList(),
    val note: String = "",
    val place: String = "",
    val whatHappened: String = "",
    val whoWasInvolved: String = "",
    val extraDetails: String = "",
    val outcome: String = "",
    val helps: List<String> = emptyList(),
    val didntHelp: String = "",
    val biggestDifference: String = "",
    val intensity: String = "",
    val triggers: List<String> = emptyList(),
    val duration: String = "",
    val recoverySpeed: String = "",
    val forecastTitle: String = "",
    val forecastSubtitle: String = "",
    val forecastInsight: String = "",
    val forecastChartValues: List<Float> = emptyList(),
    val createdAt: Long = 0L
)

@Composable
fun JournalEntryDetailScreen(
    navController: NavController,
    entryId: String
) {
    var entry by remember { mutableStateOf<JournalDetailUi?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current

    LaunchedEffect(entryId) {
        if (entryId.isBlank()) {
            isLoading = false
            errorMessage = "This journal entry could not be opened."
            return@LaunchedEffect
        }

        val userId = FirebaseAuth.getInstance().currentUser?.uid
        if (userId == null) {
            isLoading = false
            errorMessage = "Please sign in to open journal entries."
            return@LaunchedEffect
        }

        val savedEntry = JournalLocalStore
            .loadEntries(context, userId)
            .firstOrNull { rawEntry ->
                rawEntry.journalString("id") == entryId
            }

        entry = savedEntry.toJournalDetail()
        if (entry == null) {
            errorMessage = "This journal entry could not be found."
        }
        isLoading = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DetailBg)
            .verticalScroll(rememberScrollState())
            .padding(WindowInsets.safeDrawing.asPaddingValues())
            .padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        IconButton(onClick = { navController.popBackStack() }) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = DetailText
            )
        }

        when {
            isLoading -> LoadingDetail()
            errorMessage != null -> ErrorDetail(errorMessage.orEmpty())
            entry != null -> JournalDetailContent(entry = entry!!)
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun LoadingDetail() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(260.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = DetailPurple)
    }
}

@Composable
private fun ErrorDetail(message: String) {
    DetailCardShell {
        Text(
            text = message,
            color = DetailText,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun JournalDetailContent(entry: JournalDetailUi) {
    PremiumJournalHeader(entry)

    Spacer(modifier = Modifier.height(18.dp))

    MoodForecastHero(entry)

    Spacer(modifier = Modifier.height(16.dp))

    GentleNextStepCard(entry)

    Spacer(modifier = Modifier.height(16.dp))

    DetailSectionCard(
        icon = Icons.Default.FavoriteBorder,
        title = "What the parent noticed",
        accentColor = Color(0xFFFF7AAD),
        accentBackground = DetailPinkSoft
    ) {
        DetailLine("What happened", entry.whatHappened.ifBlank { entry.note })
        DetailLine("Where", entry.place)
        DetailLine("Who was there", entry.whoWasInvolved)
        DetailLine("Extra details", entry.extraDetails)
    }

    Spacer(modifier = Modifier.height(14.dp))

    DetailSectionCard(
        icon = Icons.Default.Lightbulb,
        title = "What helped",
        accentColor = Color(0xFFE0A62F),
        accentBackground = DetailPeachSoft
    ) {
        DetailLine("Helpful actions", entry.helps.joinToString(", "))
        DetailLine("Did not help", entry.didntHelp)
        DetailLine("Biggest difference", entry.biggestDifference)
    }

    Spacer(modifier = Modifier.height(14.dp))

    DetailSectionCard(
        icon = Icons.Default.Insights,
        title = "Patterns",
        accentColor = DetailPurple,
        accentBackground = DetailPurpleSoft
    ) {
        DetailChipRow(
            items = listOf(
                entry.intensity.takeIf { it.isNotBlank() },
                entry.duration.takeIf { it.isNotBlank() },
                entry.recoverySpeed.takeIf { it.isNotBlank() },
                entry.outcome.takeIf { it.isNotBlank() }
            ).filterNotNull()
        )
        DetailLine("Triggers", entry.triggers.joinToString(", "))
        DetailLine("Emotions", entry.emotions.joinToString(", "))
    }
}

@Composable
private fun PremiumJournalHeader(entry: JournalDetailUi) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color(0xFFFFF6E9),
                            Color(0xFFFFE7F1),
                            Color(0xFFEDE7FF)
                        )
                    )
                )
                .padding(18.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        modifier = Modifier.size(62.dp),
                        shape = RoundedCornerShape(22.dp),
                        color = Color.White.copy(alpha = 0.82f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = entry.primaryEmotionEmoji(),
                                style = MaterialTheme.typography.headlineMedium
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = entry.generatedTitle(),
                            color = DetailText,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = entry.createdAt.formatDetailDate(),
                            color = DetailMuted,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                DetailChipRow(
                    items = entry.emotions.ifEmpty { listOf("Journal moment") }
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MiniInsightCard(
                        modifier = Modifier.weight(1f),
                        label = "Intensity",
                        value = entry.intensity.ifBlank { "Not added" },
                        color = DetailPurpleSoft
                    )
                    MiniInsightCard(
                        modifier = Modifier.weight(1f),
                        label = "Place",
                        value = entry.place.ifBlank { "Not added" },
                        color = DetailMintSoft
                    )
                }
            }
        }
    }
}

@Composable
private fun MoodForecastHero(entry: JournalDetailUi) {
    val chartValues = entry.forecastChartValues.ifEmpty { fallbackChart(entry) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color(0xFFFFFFFF),
                            Color(0xFFF2E9FF),
                            Color(0xFFFFEDF5),
                            Color(0xFFE6F8EF)
                        )
                    )
                )
                .padding(18.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.size(54.dp),
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.76f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Timeline,
                            contentDescription = null,
                            tint = DetailPurple,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = entry.forecastTitle.ifBlank { entry.generatedTitle() },
                        color = DetailText,
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = entry.forecastSubtitle.ifBlank { "A gentle read of today's emotional pattern." },
                        color = DetailMuted,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ForecastBadge(
                    modifier = Modifier.weight(1f),
                    text = "Today",
                    color = DetailPeachSoft
                )
                ForecastBadge(
                    modifier = Modifier.weight(1f),
                    text = entry.outcome.ifBlank { "Gentle view" },
                    color = DetailMintSoft
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            MoodChart(values = chartValues)

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = entry.forecastInsight.ifBlank {
                    "This entry becomes more useful over time as patterns build across the journal."
                },
                color = DetailText,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun ForecastBadge(
    modifier: Modifier = Modifier,
    text: String,
    color: Color
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = color
    ) {
        Text(
            text = text,
            color = DetailText,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun MoodChart(values: List<Float>) {
    val safeValues = values.ifEmpty { listOf(0.55f, 0.56f, 0.58f, 0.60f, 0.62f, 0.64f, 0.66f) }

    Column {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
                .background(Color.White.copy(alpha = 0.58f), RoundedCornerShape(24.dp))
                .padding(16.dp)
        ) {
            val left = 24f
            val right = size.width - 24f
            val top = 28f
            val bottom = size.height - 36f
            val width = right - left
            val height = bottom - top

            drawRect(
                color = Color(0xFFE8F8EF),
                topLeft = Offset(0f, 0f),
                size = androidx.compose.ui.geometry.Size(size.width, size.height / 3f)
            )
            drawRect(
                color = Color(0xFFFFF3D9),
                topLeft = Offset(0f, size.height / 3f),
                size = androidx.compose.ui.geometry.Size(size.width, size.height / 3f)
            )
            drawRect(
                color = Color(0xFFFFE8EF),
                topLeft = Offset(0f, size.height * 2f / 3f),
                size = androidx.compose.ui.geometry.Size(size.width, size.height / 3f)
            )

            repeat(3) { index ->
                val y = top + (height / 2f) * index
                drawLine(
                    color = Color(0xFFE4DAF2),
                    start = Offset(left, y),
                    end = Offset(right, y),
                    strokeWidth = 2f
                )
            }

            val points = safeValues.mapIndexed { index, value ->
                val x = left + width * (index / (safeValues.lastIndex.coerceAtLeast(1)).toFloat())
                val y = bottom - height * value.coerceIn(0.05f, 0.98f)
                Offset(x, y)
            }

            val path = Path().apply {
                points.forEachIndexed { index, point ->
                    if (index == 0) moveTo(point.x, point.y) else lineTo(point.x, point.y)
                }
            }

            drawPath(
                path = path,
                color = DetailPurple,
                style = Stroke(width = 8f, cap = StrokeCap.Round)
            )

            points.forEachIndexed { index, point ->
                val fill = when {
                    safeValues[index] >= 0.72f -> DetailGreen
                    safeValues[index] >= 0.45f -> DetailYellow
                    else -> DetailRed
                }
                drawCircle(color = Color.White, radius = 13f, center = point)
                drawCircle(color = fill, radius = 8f, center = point)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            listOf("Today", "Day 2", "Day 3", "Day 4", "Day 5", "Day 6", "Day 7").forEach {
                Text(
                    text = it,
                    color = DetailMuted,
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}

@Composable
private fun GentleNextStepCard(entry: JournalDetailUi) {
    DetailCardShell(
        accentBrush = Brush.linearGradient(
            listOf(Color(0xFFFFFCFA), Color(0xFFEAF8EF))
        )
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                modifier = Modifier.size(46.dp),
                shape = RoundedCornerShape(16.dp),
                color = DetailMintSoft
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Lightbulb,
                        contentDescription = null,
                        tint = DetailGreen,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Gentle next step",
                    color = DetailText,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = entry.nextStepText(),
                    color = DetailMuted,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
private fun DetailSectionCard(
    icon: ImageVector,
    title: String,
    accentColor: Color = DetailPurple,
    accentBackground: Color = DetailPurpleSoft,
    content: @Composable ColumnScope.() -> Unit
) {
    DetailCardShell {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                modifier = Modifier.size(42.dp),
                shape = RoundedCornerShape(15.dp),
                color = accentBackground
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = title,
                color = DetailText,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold
            )
        }

        Spacer(modifier = Modifier.height(14.dp))
        content()
    }
}

@Composable
private fun DetailCardShell(
    accentBrush: Brush? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (accentBrush == null) DetailCard else Color.Transparent
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
        border = BorderStroke(1.dp, Color(0xFFECE5F5))
    ) {
        Column(
            modifier = Modifier
                .then(
                    if (accentBrush != null) {
                        Modifier.background(accentBrush)
                    } else {
                        Modifier
                    }
                )
                .padding(18.dp)
        ) {
            content()
        }
    }
}

@Composable
private fun DetailLine(label: String, value: String) {
    if (value.isBlank()) return

    Column(modifier = Modifier.padding(bottom = 11.dp)) {
        Text(
            text = label,
            color = DetailMuted,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = value,
            color = DetailText,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun DetailChipRow(items: List<String>) {
    if (items.isEmpty()) return

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items.take(2).forEach { item ->
            Surface(
                shape = RoundedCornerShape(50.dp),
                color = DetailPurpleSoft
            ) {
                Text(
                    text = item,
                    color = DetailText,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                )
            }
        }
    }
}

@Composable
private fun MiniInsightCard(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    color: Color
) {
    Surface(
        modifier = modifier.height(68.dp),
        shape = RoundedCornerShape(20.dp),
        color = color
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = label,
                color = DetailMuted,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = value,
                color = DetailText,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )
        }
    }
}

private fun Any?.toJournalDetail(): JournalDetailUi? {
    val map = this as? Map<*, *> ?: return null
    return JournalDetailUi(
        id = map.journalString("id"),
        emotions = map.journalStringList("emotions"),
        note = map.journalString("note"),
        place = map.journalString("place"),
        whatHappened = map.journalString("whatHappened"),
        whoWasInvolved = map.journalString("whoWasInvolved"),
        extraDetails = map.journalString("extraDetails"),
        outcome = map.journalString("outcome"),
        helps = map.journalStringList("helps"),
        didntHelp = map.journalString("didntHelp"),
        biggestDifference = map.journalString("biggestDifference"),
        intensity = map.journalString("intensity"),
        triggers = map.journalStringList("triggers"),
        duration = map.journalString("duration"),
        recoverySpeed = map.journalString("recoverySpeed"),
        forecastTitle = map.journalString("forecastTitle"),
        forecastSubtitle = map.journalString("forecastSubtitle"),
        forecastInsight = map.journalString("forecastInsight"),
        forecastChartValues = map.journalFloatList("forecastChartValues"),
        createdAt = map.journalLong("createdAt")
    )
}

private fun JournalDetailUi.generatedTitle(): String {
    return when {
        forecastTitle.isNotBlank() -> forecastTitle
        emotions.contains("Anxious") -> "Anxious moment"
        emotions.contains("Angry") -> "Big emotions"
        emotions.contains("Overwhelmed") -> "Overwhelmed moment"
        emotions.contains("Sad") -> "Sensitive moment"
        emotions.contains("Happy") -> "Happy moment"
        emotions.contains("Excited") -> "Proud moment"
        else -> "Journal entry"
    }
}

private fun JournalDetailUi.primaryEmotionEmoji(): String {
    return when {
        emotions.contains("Happy") -> "🙂"
        emotions.contains("Excited") -> "🤩"
        emotions.contains("Anxious") -> "😟"
        emotions.contains("Sad") -> "☹️"
        emotions.contains("Angry") -> "😡"
        emotions.contains("Overwhelmed") -> "🌀"
        emotions.contains("Tired") -> "😴"
        else -> "💜"
    }
}

private fun JournalDetailUi.nextStepText(): String {
    return when {
        emotions.any { it in listOf("Anxious", "Overwhelmed") } ->
            "Keep the next transition slower, use fewer words, and repeat what helped today."
        emotions.contains("Angry") ->
            "Offer space first, then reconnect with one calm sentence and a simple choice."
        emotions.contains("Sad") ->
            "Stay close, name the feeling gently, and add one comforting routine."
        emotions.any { it in listOf("Happy", "Excited") } ->
            "Save what worked today. This is a pattern worth repeating tomorrow."
        helps.isNotEmpty() ->
            "Start with ${helps.first()} next time, then watch if recovery becomes faster."
        else ->
            "Look for one small pattern from this entry and try the same support next time."
    }
}

private fun fallbackChart(entry: JournalDetailUi): List<Float> {
    return when {
        entry.emotions.any { it in listOf("Angry", "Overwhelmed", "Anxious", "Sad") } ->
            listOf(0.36f, 0.42f, 0.47f, 0.52f, 0.58f, 0.62f, 0.68f)
        entry.emotions.any { it in listOf("Happy", "Excited") } ->
            listOf(0.78f, 0.80f, 0.79f, 0.82f, 0.81f, 0.84f, 0.83f)
        else ->
            listOf(0.55f, 0.52f, 0.60f, 0.56f, 0.63f, 0.66f, 0.70f)
    }
}

private fun Long.formatDetailDate(): String {
    if (this == 0L) return "No date saved"
    val formatter = SimpleDateFormat("MMM dd, yyyy - h:mm a", Locale.ENGLISH)
    return formatter.format(Date(this))
}
