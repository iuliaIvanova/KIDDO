package com.example.parentingsupport.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.parentingsupport.navigation.Routes
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.SetOptions
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import java.util.UUID



private val Step4Bg = Color(0xFFF8F3EC)
private val Step4Text = Color(0xFF20144F)
private val Step4Secondary = Color(0xFF7A6D9A)
private val Step4Purple = Color(0xFF8E7AE6)
private val Step4PurpleLight = Color(0xFFB9A8F3)
private val Step4Card = Color(0xFFFFFCFA)
private val Step4Line = Color(0xFFE5DFF2)

data class MoodForecast(
    val title: String,
    val subtitle: String,
    val redDays: String,
    val yellowDays: String,
    val greenDays: String,
    val redText: String,
    val yellowText: String,
    val greenText: String,
    val parentInsight: String,
    val chartValues: List<Float>,
    val chartMessage: String
)
private fun generateMoodForecast(
    emotions: List<String>,
    outcome: String,
    helps: List<String>,
    didntHelp: String,
    whatHappened: String,
    whoWasInvolved: String,
    extraDetails: String,
    biggestDifference: String,
    intensity: String,
    triggers: List<String>,
    duration: String,
    recoverySpeed: String
): MoodForecast {

    val realTriggers = triggers.filter { it != "No clear trigger" }

    val isVeryGood =
        emotions.contains("Happy") &&
                emotions.contains("Excited") &&
                intensity == "Small feeling" &&
                outcome == "Very well" &&
                duration == "Less than 5 min" &&
                recoverySpeed == "Calmed quickly" &&
                realTriggers.isEmpty()

    val isVeryBad =
        (
                emotions.contains("Angry") ||
                        emotions.contains("Overwhelmed") ||
                        emotions.contains("Other")
                ) &&
                (
                        intensity == "Very big feeling" ||
                                intensity == "Meltdown"
                        ) &&
                realTriggers.size >= 3 &&
                outcome == "Very difficult" &&
                duration == "More than 30 min" &&
                recoverySpeed == "Did not calm"

    val today = when {
        isVeryGood -> 0.88f
        isVeryBad -> 0.12f
        else -> 0.55f
    }

    val pattern = when {
        isVeryGood -> listOf(
            today,
            0.90f,
            0.88f,
            0.91f,
            0.89f,
            0.92f,
            0.90f
        )

        isVeryBad -> listOf(
            today,
            0.10f,
            0.16f,
            0.22f,
            0.30f,
            0.38f,
            0.46f
        )

        else -> listOf(
            today,
            0.48f,
            0.60f,
            0.50f,
            0.62f,
            0.66f,
            0.70f
        )
    }.map { it.coerceIn(0.05f, 0.98f) }

    return when {
        isVeryBad -> MoodForecast(
            title = "A sensitive period may continue",
            subtitle = "Your child may need lower demands and extra comfort.",
            redDays = "Days 1–4",
            yellowDays = "Days 5–6",
            greenDays = "Day 7",
            redText = "High sensitivity. Keep routines simple.",
            yellowText = "Small windows of calm may appear.",
            greenText = "Energy starts to rebalance.",
            parentInsight = "Your child may be emotionally overloaded. Focus on safety, rest and predictable routines.",
            chartValues = pattern,
            chartMessage = "Difficult period"
        )

        isVeryGood -> MoodForecast(
            title = "A calm period is ahead",
            subtitle = "Your child seems happy, regulated and emotionally balanced.",
            redDays = "None",
            yellowDays = "None",
            greenDays = "Days 1–7",
            redText = "No warning signs.",
            yellowText = "Stable transitions.",
            greenText = "Excellent emotional balance.",
            parentInsight = "This looks like a very positive day. Keep the routines and activities that worked.",
            chartValues = pattern,
            chartMessage = "Stable & Positive"
        )

        else -> MoodForecast(
            title = "Ups and downs expected",
            subtitle = "Some sensitivity may appear, but the situation looks manageable.",
            redDays = "None",
            yellowDays = "Days 1–5",
            greenDays = "Days 6–7",
            redText = "No major warning signs.",
            yellowText = "Transitions might be tricky.",
            greenText = "More regulated moments ahead.",
            parentInsight = "Watch for patterns and keep routines predictable. Small adjustments can help.",
            chartValues = pattern,
            chartMessage = "Fluctuating"
        )
    }
}

@Composable
fun JournalEntryScreen4(navController: NavController) {

    val context = LocalContext.current

    val journalState = navController
        .getBackStackEntry(Routes.JOURNAL)
        .savedStateHandle

    val saveForecast = true

    val emotions =journalState.get<ArrayList<String>>("journal_emotions") ?: arrayListOf()
    val outcome =journalState.get<String>("journal_outcome") ?: ""
    val helps =journalState.get<ArrayList<String>>("journal_helps") ?: arrayListOf()
    val didntHelp =journalState.get<String>("journal_didnt_help") ?: ""
    val whatHappened =journalState.get<String>("journal_what_happened") ?: ""
    val whoWasInvolved =journalState.get<String>("journal_who_was_involved") ?: ""
    val extraDetails =journalState.get<String>("journal_extra_details") ?: ""
    val biggestDifference =journalState.get<String>("journal_biggest_difference") ?: ""
    val intensity =journalState.get<String>("journal_intensity") ?: ""
    val triggers =journalState.get<ArrayList<String>>("journal_triggers") ?: arrayListOf()
    val duration =journalState.get<String>("journal_duration") ?: ""
    val recoverySpeed =journalState.get<String>("journal_recovery") ?: ""

    val forecast = generateMoodForecast(
        emotions = emotions,
        outcome = outcome,
        helps = helps,
        didntHelp = didntHelp,
        whatHappened = whatHappened,
        whoWasInvolved = whoWasInvolved,
        extraDetails = extraDetails,
        biggestDifference = biggestDifference,
        intensity = intensity,
        triggers = triggers,
        duration = duration,
        recoverySpeed = recoverySpeed
    )


    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Step4Bg)
            .verticalScroll(rememberScrollState())
            .padding(WindowInsets.safeDrawing.asPaddingValues())
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        IconButton(
            onClick = {
                navController.popBackStack(Routes.JOURNAL_ENTRY_3, false)
            },
            modifier = Modifier
                .size(48.dp)
                .background(Color.White, RoundedCornerShape(16.dp))
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = Step4Text
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = "New Journal Entry",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.ExtraBold,
            color = Step4Text
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "💜 Your space to reflect and understand your child better",
            style = MaterialTheme.typography.bodyLarge,
            color = Step4Secondary,
            lineHeight = 22.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        JournalStepIndicator4(currentStep = 4)

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(30.dp),
            colors = CardDefaults.cardColors(containerColor = Step4Card),
            border = BorderStroke(1.dp, Color(0xFFECE5F5)),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        modifier = Modifier.size(76.dp),
                        shape = CircleShape,
                        color = Color(0xFFECE2FF)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Psychology,
                                contentDescription = null,
                                tint = Step4Purple,
                                modifier = Modifier.size(42.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "What’s ahead? ✨",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Step4Text
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = forecast.subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Step4Secondary,
                            lineHeight = 20.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Remember: Every child is unique. This is a guide, not a guarantee.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Step4Secondary,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(22.dp))

                ForecastCard(forecast)

                Spacer(modifier = Modifier.height(18.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ForecastInfoCard(
                        modifier = Modifier.weight(1f),
                        title = "Challenging",
                        period = forecast.redDays,
                        emoji = "😡",
                        bg = Color(0xFFFFECE8),
                        text = forecast.redText
                    )

                    ForecastInfoCard(
                        modifier = Modifier.weight(1f),
                        title = "Caution",
                        period = forecast.yellowDays,
                        emoji = "😐",
                        bg = Color(0xFFFFF4D7),
                        text = forecast.yellowText
                    )

                    ForecastInfoCard(
                        modifier = Modifier.weight(1f),
                        title = "Good",
                        period = forecast.greenDays,
                        emoji = "🙂",
                        bg = Color(0xFFEAF7E6),
                        text = forecast.greenText
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                EncouragementCard(forecast.parentInsight)

            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {

                val journalState = navController
                    .getBackStackEntry(Routes.JOURNAL)
                    .savedStateHandle

                val emotions = journalState.get<ArrayList<String>>("journal_emotions") ?: arrayListOf()
                val note = journalState.get<String>("journal_note") ?: ""
                val place = journalState.get<String>("journal_place") ?: ""
                val whatHappened = journalState.get<String>("journal_what_happened") ?: ""
                val whoWasInvolved = journalState.get<String>("journal_who_was_involved") ?: ""
                val extraDetails = journalState.get<String>("journal_extra_details") ?: ""
                val outcome = journalState.get<String>("journal_outcome") ?: ""
                val helps = journalState.get<ArrayList<String>>("journal_helps") ?: arrayListOf()
                val didntHelp = journalState.get<String>("journal_didnt_help") ?: ""
                val biggestDifference = journalState.get<String>("journal_biggest_difference") ?: ""

                val userId = FirebaseAuth.getInstance().currentUser?.uid
                if (userId == null) {
                    Toast.makeText(
                        context,
                        "Please sign in before saving a journal entry.",
                        Toast.LENGTH_LONG
                    ).show()
                    return@Button
                }

                val entry = hashMapOf(
                    "id" to UUID.randomUUID().toString(),
                    "userId" to userId,
                    "emotions" to emotions,
                    "note" to note,
                    "place" to place,
                    "whatHappened" to whatHappened,
                    "whoWasInvolved" to whoWasInvolved,
                    "extraDetails" to extraDetails,
                    "outcome" to outcome,
                    "helps" to helps,
                    "didntHelp" to didntHelp,
                    "biggestDifference" to biggestDifference,
                    "createdAt" to System.currentTimeMillis(),
                    "intensity" to intensity,
                    "triggers" to triggers,
                    "duration" to duration,
                    "recoverySpeed" to recoverySpeed,

                    "forecastTitle" to forecast.title,
                    "forecastSubtitle" to forecast.subtitle,
                    "forecastInsight" to forecast.parentInsight,
                    "forecastChartValues" to forecast.chartValues,

                    "saveForecast" to saveForecast
                )

                JournalLocalStore.saveEntry(context, userId, entry)

                Toast.makeText(context, "Saved successfully 💜", Toast.LENGTH_SHORT).show()

                navController.navigate(Routes.JOURNAL) {
                    popUpTo(Routes.JOURNAL) {
                        inclusive = false
                    }
                    launchSingleTop = true
                }

                FirebaseFirestore.getInstance()
                    .collection("users")
                    .document(userId)
                    .collection("children")
                    .document("primary")
                    .set(
                        mapOf(
                            "journalEntries" to FieldValue.arrayUnion(entry),
                            "journalUpdatedAt" to System.currentTimeMillis()
                        ),
                        SetOptions.merge()
                    )
                    .addOnFailureListener {
                        // Local save already succeeded. Cloud sync can be retried after Firestore rules allow it.
                    }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            shape = RoundedCornerShape(26.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            contentPadding = PaddingValues(0.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.horizontalGradient(
                            listOf(Step4PurpleLight, Step4Purple)
                        ),
                        shape = RoundedCornerShape(26.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Save ✓",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun ForecastCard(forecast: MoodForecast){
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFECE5F5)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Mood forecast",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Step4Text
                )

                Spacer(modifier = Modifier.width(6.dp))

                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = Step4Secondary,
                    modifier = Modifier.size(17.dp)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Next 7 days overview",
                style = MaterialTheme.typography.bodySmall,
                color = Step4Secondary
            )

            Spacer(modifier = Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFFFFF7F2))
            ) {
                MoodForecastChart(
                    modifier = Modifier.fillMaxSize(),
                    values = forecast.chartValues
                )

                Surface(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 18.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White.copy(alpha = 0.92f),
                    shadowElevation = 2.dp
                ) {
                    Text(
                        text = forecast.chartMessage,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Step4Purple
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                listOf("Today", "Day 2", "Day 3", "Day 4", "Day 5", "Day 6", "Day 7")
                    .forEach {
                        Text(
                            text = it,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelSmall,
                            color = Step4Secondary
                        )
                    }
            }
        }
    }
}

@Composable
private fun MoodForecastChart(
    modifier: Modifier = Modifier,
    values: List<Float>
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Fundalul pe 3 zone (Roșu, Galben, Verde)
        drawRect(
            color = Color(0xFFEAF7E6),
            topLeft = Offset(0f, 0f),
            size = androidx.compose.ui.geometry.Size(w, h / 3f)
        )

// 2. ZONA GALBENĂ (Rămâne la MIJLOC)
        drawRect(
            color = Color(0xFFFFF4D7),
            topLeft = Offset(0f, h / 3f),
            size = androidx.compose.ui.geometry.Size(w, h / 3f)
        )

// 3. ZONA ROȘIE/ROZ (Acum e JOS)
        drawRect(
            color = Color(0xFFFFECE8),
            topLeft = Offset(0f, h * 2f / 3f),
            size = androidx.compose.ui.geometry.Size(w, h / 3f)
        )
        val points = values.mapIndexed { index, value ->
            val progress = index.toFloat() / (values.lastIndex).coerceAtLeast(1)
            val normalized = value.coerceIn(0f, 1f)
            Offset(x = w * (0.1f + progress * 0.8f), y = h * (1f - normalized))
        }

        if (points.size > 1) {
            val path = Path().apply {
                moveTo(points.first().x, points.first().y)

                for (i in 0 until points.size - 1) {
                    val p1 = points[i]
                    val p2 = points[i + 1]

                    // Magia Bezier: Punctele de control fac linia curbă
                    cubicTo(
                        x1 = (p1.x + p2.x) / 2, y1 = p1.y,
                        x2 = (p1.x + p2.x) / 2, y2 = p2.y,
                        x3 = p2.x, y3 = p2.y
                    )
                }
            }

            // Desenăm umbra de sub linie (opțional, dar arată super)
            drawPath(
                path = path,
                color = Step4Purple,
                style = Stroke(width = 8f)
            )
        }

        // Punctele finale de pe grafic
        points.forEach { point ->
            drawCircle(Color.White, radius = 12f, center = point)
            drawCircle(Step4Purple, radius = 7f, center = point)
        }
    }
}
@Composable
private fun ForecastInfoCard(
    modifier: Modifier = Modifier,
    title: String,
    period: String,
    emoji: String,
    bg: Color,
    text: String
) {
    Card(
        modifier = modifier.height(155.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = bg),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = Step4Text
                )

                Text(text = emoji)
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = period,
                style = MaterialTheme.typography.labelSmall,
                color = Step4Secondary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = Step4Text,
                lineHeight = 14.sp
            )
        }
    }
}

@Composable
private fun EncouragementCard(parentInsight: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF2E9FF)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "💜",
                style = MaterialTheme.typography.headlineSmall
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "You’ve got this!",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Step4Text
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = parentInsight,
                    style = MaterialTheme.typography.bodySmall,
                    color = Step4Text,
                    lineHeight = 18.sp
                )
            }

            Text(
                text = "💜✨",
                style = MaterialTheme.typography.headlineSmall
            )
        }
    }
}

@Composable
private fun JournalStepIndicator4(currentStep: Int) {
    val steps = listOf(
        "How are they?",
        "What happened?",
        "How did it go?",
        "Anything else?"
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            steps.forEachIndexed { index, _ ->
                val stepNumber = index + 1
                val isDone = stepNumber < currentStep
                val isCurrent = stepNumber == currentStep

                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isCurrent -> Step4Purple
                                isDone -> Step4PurpleLight
                                else -> Color.White
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isDone) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(19.dp)
                        )
                    } else {
                        Text(
                            text = stepNumber.toString(),
                            color = if (isCurrent) Color.White else Step4Text,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (index < steps.lastIndex) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(2.dp)
                            .background(
                                if (stepNumber < currentStep) Step4PurpleLight else Step4Line
                            )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            steps.forEachIndexed { index, label ->
                val stepNumber = index + 1
                val isCurrent = stepNumber == currentStep

                Text(
                    text = label,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isCurrent) FontWeight.ExtraBold else FontWeight.Medium,
                    color = if (isCurrent) Step4Text else Step4Secondary
                )
            }
        }
    }
}
