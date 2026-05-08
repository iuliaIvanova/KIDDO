package com.example.parentingsupport.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.parentingsupport.R
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import com.example.parentingsupport.navigation.Routes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.compose.currentBackStackEntryAsState

private val JournalEntryBg = Color(0xFFF8F3EC)
private val JournalEntryText = Color(0xFF33205F)
private val JournalEntrySecondary = Color(0xFF7A6D9A)
private val JournalEntryPurple = Color(0xFF8E7AE6)
private val JournalEntryPurpleLight = Color(0xFFB9A8F3)
private val JournalEntryCard = Color(0xFFFFFCFA)

data class EmotionOption(
    val title: String,
    val emoji: String
)
data class IntensityOption(
    val title: String,
    val emoji: String
)

@Composable
fun JournalEntryScreen(navController: NavController) {

    val navBackStackEntry by navController.currentBackStackEntryAsState()

    val journalBackStackEntry = remember(navBackStackEntry) {
        navController.getBackStackEntry(Routes.JOURNAL)
    }

    val journalState = journalBackStackEntry.savedStateHandle

    val selectedEmotions = remember {
        mutableStateListOf<String>().apply {
            addAll(
                journalState?.get<ArrayList<String>>("journal_emotions")
                    ?: arrayListOf()
            )
        }
    }
    var note by remember {
        mutableStateOf(journalState?.get<String>("journal_note") ?: "")
    }
    var selectedIntensity by remember {
        mutableStateOf(journalState?.get<String>("journal_intensity") ?: "")
    }


    val emotions = listOf(
        EmotionOption("Happy", "🙂"),
        EmotionOption("Anxious", "😟"),
        EmotionOption("Sad", "☹️"),
        EmotionOption("Angry", "😡"),
        EmotionOption("Overwhelmed", "🌀"),
        EmotionOption("Tired", "😴"),
        EmotionOption("Excited", "🤩"),
        EmotionOption("Other", "🤔")
    )
    val intensities = listOf(
        IntensityOption("Small feeling", "🌱"),
        IntensityOption("Big feeling", "💥"),
        IntensityOption("Very big feeling", "🌊"),
        IntensityOption("Meltdown", "🌋")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(JournalEntryBg)
            .verticalScroll(rememberScrollState())
            .padding(WindowInsets.safeDrawing.asPaddingValues())
            .imePadding()
            .padding(horizontal = 18.dp, vertical = 12.dp)
            .navigationBarsPadding()
    ) {
        IconButton(
            onClick = {
                journalState["journal_emotions"] = ArrayList(selectedEmotions)
                journalState["journal_note"] = note
                journalState["journal_intensity"] = selectedIntensity

                navController.popBackStack()
            }
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = JournalEntryText
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "New Journal Entry",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = JournalEntryText
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "💜 Your space to reflect and understand your child better",
                    style = MaterialTheme.typography.bodyLarge,
                    color = JournalEntrySecondary,
                    lineHeight = 22.sp
                )
            }

            Image(
                painter = painterResource(id = R.drawable.child),
                contentDescription = "Mother and child",
                modifier = Modifier
                    .size(130.dp)
                    .clip(RoundedCornerShape(28.dp))
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        JournalStepIndicator(currentStep = 1)

        Spacer(modifier = Modifier.height(18.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(30.dp),
            colors = CardDefaults.cardColors(containerColor = JournalEntryCard),
            elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
        ) {
            Column(
                modifier = Modifier.padding(18.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier.size(90.dp),
                        shape = RoundedCornerShape(22.dp),
                        color = Color.Transparent
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Image(
                                painter = painterResource(id = R.drawable.child2),
                                contentDescription = "Child icon",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(6.dp)
                                .clip(RoundedCornerShape(16.dp)),// 👈 ajustezi dacă vrei mai mare
                                contentScale = ContentScale.Crop
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "How is your child feeling right now?",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = JournalEntryText
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Select all that apply",
                                style = MaterialTheme.typography.bodyLarge,
                                color = JournalEntrySecondary
                            )

                            Spacer(modifier = Modifier.width(6.dp))

                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = JournalEntrySecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                EmotionGrid(
                    emotions = emotions,
                    selectedEmotions = selectedEmotions,
                    onToggle = { emotion ->
                        if (selectedEmotions.contains(emotion)) {
                            selectedEmotions.remove(emotion)
                        } else {
                            selectedEmotions.add(emotion)
                        }
                        // Salvează lista imediat ce s-a schimbat ceva
                        journalState?.set("journal_emotions", ArrayList(selectedEmotions))
                    }
                )
                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = "How big does this feeling feel?",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = JournalEntryText
                )

                Spacer(modifier = Modifier.height(12.dp))

                IntensityGrid(
                    intensities = intensities,
                    selectedIntensity = selectedIntensity,
                    onSelect = {
                        selectedIntensity = it
                        journalState["journal_intensity"] = it
                    }
                )

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = "Add a quick note (optional)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = JournalEntryText
                )

                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(115.dp)
                        .background(
                            color = Color.White,
                            shape = RoundedCornerShape(22.dp)
                        )
                        .padding(14.dp)
                ) {
                    BasicTextField(
                        value = note,
                        onValueChange = {
                            if (it.length <= 300) {
                                note = it
                                journalState?.set("journal_note", it) // Salvează instant!
                            }
                        },
                        modifier = Modifier.fillMaxSize(),
                        textStyle = TextStyle(
                            color = JournalEntryText,
                            fontSize = 15.sp
                        ),
                        decorationBox = { innerTextField ->
                            Box(modifier = Modifier.fillMaxSize()) {
                                if (note.isEmpty()) {
                                    Text(
                                        text = "Example: They seem worried about school...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color(0xFFAAA2B8)
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )

                    Text(
                        text = "${note.length}/300",
                        style = MaterialTheme.typography.bodySmall,
                        color = JournalEntrySecondary,
                        modifier = Modifier.align(Alignment.BottomEnd)
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = Color(0xFFFFF0C8),
                            shape = RoundedCornerShape(18.dp)
                        )
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = "💡 Tip: There’s no right or wrong. Just write what feels true for you.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = JournalEntryText
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                journalState["journal_emotions"] = ArrayList(selectedEmotions)
                journalState["journal_note"] = note
                journalState["journal_intensity"] = selectedIntensity

                navController.navigate(Routes.JOURNAL_ENTRY_2)
            },
            enabled = selectedEmotions.isNotEmpty(),
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp),
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                disabledContainerColor = Color.Transparent
            ),
            contentPadding = PaddingValues(0.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.horizontalGradient(
                            if (selectedEmotions.isNotEmpty() && selectedIntensity.isNotBlank()) {
                                listOf(JournalEntryPurpleLight, JournalEntryPurple)
                            } else {
                                listOf(Color(0xFFDCD6F7), Color(0xFFDCD6F7))
                            }
                        ),
                        shape = RoundedCornerShape(28.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Next →",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))
    }
}

@Composable
fun JournalStepIndicator(currentStep: Int) {

    val steps = listOf(
        "How are they?",
        "What happened?",
        "How did it go?",
        "Anything else?"
    )

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            steps.forEachIndexed { index, _ ->

                val stepNumber = index + 1
                val isActive = stepNumber <= currentStep

                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(
                            if (isActive) JournalEntryPurple else Color(0xFFEAE6F4)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stepNumber.toString(),
                        color = if (isActive) Color.White else Color(0xFF8F89A8),
                        fontWeight = FontWeight.Bold
                    )
                }

                if (index < steps.lastIndex) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(2.dp)
                            .background(
                                if (stepNumber < currentStep)
                                    JournalEntryPurple
                                else
                                    Color(0xFFEAE6F4)
                            )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            steps.forEachIndexed { index, label ->

                val stepNumber = index + 1
                val isActive = stepNumber <= currentStep

                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isActive) JournalEntryPurple else Color(0xFF9C96B5),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.width(72.dp)
                )
            }
        }
    }
}

@Composable
private fun EmotionGrid(
    emotions: List<EmotionOption>,
    selectedEmotions: List<String>,
    onToggle: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        emotions.chunked(4).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowItems.forEach { emotion ->
                    EmotionCard(
                        modifier = Modifier.weight(1f),
                        emotion = emotion,
                        selected = selectedEmotions.contains(emotion.title),
                        onClick = { onToggle(emotion.title) }
                    )
                }
            }
        }
    }
}
@Composable
private fun EmotionCard(
    modifier: Modifier = Modifier,
    emotion: EmotionOption,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(115.dp)
            .background(
                color = if (selected) Color(0xFFF7F1FF) else Color.White,
                shape = RoundedCornerShape(20.dp)
            )
            .clickable { onClick() }
    ) {
        Card(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (selected) Color(0xFFF3EEFF) else Color.White
            ),
            border = BorderStroke(
                if (selected) 2.2.dp else 1.dp,
                if (selected) JournalEntryPurple else Color(0xFFE5E1EE)
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = if (selected) 4.dp else 1.dp
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = emotion.emoji,
                    style = MaterialTheme.typography.headlineSmall
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = if (emotion.title == "Overwhelmed") "Over-\nwhelmed" else emotion.title,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = JournalEntryText,
                    textAlign = TextAlign.Center
                )
            }
        }

        if (selected) {
            Surface(
                modifier = Modifier
                    .size(28.dp)
                    .align(Alignment.TopEnd),
                shape = CircleShape,
                color = JournalEntryPurple
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun IntensityGrid(
    intensities: List<IntensityOption>,
    selectedIntensity: String,
    onSelect: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        intensities.forEach { intensity ->
            IntensityCard(
                modifier = Modifier.weight(1f),
                intensity = intensity,
                selected = selectedIntensity == intensity.title,
                onClick = { onSelect(intensity.title) }
            )
        }
    }
}

@Composable
private fun IntensityCard(
    modifier: Modifier = Modifier,
    intensity: IntensityOption,
    selected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(82.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) Color(0xFFF3EEFF) else Color.White
        ),
        border = BorderStroke(
            if (selected) 2.dp else 1.dp,
            if (selected) JournalEntryPurple else Color(0xFFE5E1EE)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (selected) 4.dp else 1.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(7.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = intensity.emoji,
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = intensity.title,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
                color = JournalEntryText,
                textAlign = TextAlign.Center
            )
        }
    }
}