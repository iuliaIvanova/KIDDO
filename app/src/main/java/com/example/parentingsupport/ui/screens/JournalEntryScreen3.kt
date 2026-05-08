package com.example.parentingsupport.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.TipsAndUpdates
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.parentingsupport.navigation.Routes
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.border
import androidx.navigation.compose.currentBackStackEntryAsState


private val Step3Bg = Color(0xFFF8F3EC)
private val Step3Text = Color(0xFF20144F)
private val Step3Secondary = Color(0xFF7A6D9A)
private val Step3Purple = Color(0xFF8E7AE6)
private val Step3PurpleLight = Color(0xFFB9A8F3)
private val Step3Card = Color(0xFFFFFCFA)
private val Step3Line = Color(0xFFE5DFF2)

data class OutcomeOption(
    val title: String,
    val emoji: String
)

data class HelpOption(
    val title: String,
    val emoji: String
)

@Composable
fun JournalEntryScreen3(navController: NavController) {

    val navBackStackEntry by navController.currentBackStackEntryAsState()

    val journalBackStackEntry = remember(navBackStackEntry) {
        navController.getBackStackEntry(Routes.JOURNAL)
    }

    val journalState = journalBackStackEntry.savedStateHandle

    var selectedOutcome by rememberSaveable {
        mutableStateOf(journalState.get<String>("journal_outcome") ?: "")
    }

    val selectedHelps = remember {
        mutableStateListOf<String>().apply {
            addAll(
                journalState.get<ArrayList<String>>("journal_helps")
                    ?: arrayListOf<String>()
            )
        }
    }

    var customHelp by rememberSaveable {
        mutableStateOf(journalState.get<String>("journal_custom_help") ?: "")
    }

    var didntHelp by rememberSaveable {
        mutableStateOf(journalState.get<String>("journal_didnt_help") ?: "")
    }

    var biggestDifference by rememberSaveable {
        mutableStateOf(journalState.get<String>("journal_biggest_difference") ?: "")
    }
    var duration by rememberSaveable {
        mutableStateOf(journalState.get<String>("journal_duration") ?: "")
    }
    var recoverySpeed by rememberSaveable {
        mutableStateOf(journalState.get<String>("journal_recovery") ?: "")
    }

    fun saveStep3Data() {
        val finalHelps = selectedHelps.toMutableList()

        if (finalHelps.contains("Other") && customHelp.isNotBlank()) {
            finalHelps.remove("Other")
            finalHelps.add(customHelp)
        }

        journalState["journal_outcome"] = selectedOutcome
        journalState["journal_helps"] = ArrayList(finalHelps)
        journalState["journal_custom_help"] = customHelp
        journalState["journal_didnt_help"] = didntHelp
        journalState["journal_biggest_difference"] = biggestDifference
        journalState["journal_duration"] = duration
        journalState["journal_recovery"] = recoverySpeed
    }

    val outcomes = listOf(
        OutcomeOption("Very well", "🙂"),
        OutcomeOption("Well", "☺️"),
        OutcomeOption("Okay", "😐"),
        OutcomeOption("Not great", "🙁"),
        OutcomeOption("Very difficult", "😡")
    )

    val helps = listOf(
        HelpOption("Talking it out", "💬"),
        HelpOption("Hug or comfort", "💗"),
        HelpOption("Distraction", "⭐"),
        HelpOption("Movement", "🏃"),
        HelpOption("Quiet time", "☁️"),
        HelpOption("Routine", "🗓️"),
        HelpOption("Deep breathing", "🌬️"),
        HelpOption("Other", "…")
    )
    val durations = listOf(
        "Less than 5 min",
        "5–15 min",
        "15–30 min",
        "More than 30 min"
    )
    val recoveryOptions = listOf(
        "Calmed quickly",
        "Needed some time",
        "Hard to calm",
        "Did not calm"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Step3Bg)
            .verticalScroll(rememberScrollState())
            .padding(WindowInsets.safeDrawing.asPaddingValues())
            .imePadding()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        IconButton(
            onClick = {
                saveStep3Data()
                navController.popBackStack(Routes.JOURNAL_ENTRY_2, false)
            },
            modifier = Modifier
                .size(48.dp)
                .background(Color.White, RoundedCornerShape(16.dp))
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = Step3Text
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = "New Journal Entry",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.ExtraBold,
            color = Step3Text
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "💜 Your space to reflect and understand your child better",
            style = MaterialTheme.typography.bodyLarge,
            color = Step3Secondary,
            lineHeight = 22.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        JournalStepIndicator3(currentStep = 3)

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(30.dp),
            colors = CardDefaults.cardColors(containerColor = Step3Card),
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
                                imageVector = Icons.Default.ChildCare,
                                contentDescription = null,
                                tint = Step3Purple,
                                modifier = Modifier.size(42.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "How did it go?",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Step3Text
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Help us understand how your child responded and what helped.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Step3Secondary,
                            lineHeight = 20.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Step3SectionTitle("Overall, how did it go?")

                Spacer(modifier = Modifier.height(12.dp))

                OutcomeGrid(
                    outcomes = outcomes,
                    selectedOutcome = selectedOutcome,
                    onSelect = {
                        selectedOutcome = it
                        journalState["journal_outcome"] = it
                    }
                )

                Spacer(modifier = Modifier.height(24.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Step3SectionTitle("What helped?")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "(Select all that apply)",
                        style = MaterialTheme.typography.bodySmall,
                        color = Step3Secondary
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                HelpGrid(
                    helps = helps,
                    selectedHelps = selectedHelps,
                    onToggle = { help ->
                        if (selectedHelps.contains(help)) selectedHelps.remove(help)
                        else selectedHelps.add(help)
                        journalState["journal_helps"] = ArrayList(selectedHelps)
                    }
                )

                AnimatedVisibility(visible = selectedHelps.contains("Other")) {
                    Column {
                        Spacer(modifier = Modifier.height(14.dp))
                        Step3SectionTitle("What helped exactly?")
                        Spacer(modifier = Modifier.height(10.dp))
                        Step3InputBox(
                            value = biggestDifference,
                            onValueChange = {
                                biggestDifference = it
                                journalState["journal_biggest_difference"] = it
                            },
                            placeholder = "Share any insights or observations.",
                            maxLength = 300,
                            height = 105
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                Step3SectionTitle("How long did it last?")

                Spacer(modifier = Modifier.height(10.dp))

                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    durations.forEach { option ->
                        CompactRadioRow(
                            text = option,
                            selected = duration == option,
                            onClick = {
                                duration = option
                                journalState["journal_duration"] = option
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                Step3SectionTitle("How quickly did your child calm down?")

                Spacer(modifier = Modifier.height(10.dp))

                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    recoveryOptions.forEach { option ->
                        CompactRadioRow(
                            text = option,
                            selected = recoverySpeed == option,
                            onClick = {
                                recoverySpeed = option
                                journalState["journal_recovery"] = option
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Step3SectionTitle("What didn’t help?")

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "(Optional)",
                    style = MaterialTheme.typography.bodySmall,
                    color = Step3Secondary
                )

                Spacer(modifier = Modifier.height(10.dp))

                Step3InputBox(
                    value = didntHelp,
                    onValueChange = {
                        didntHelp = it
                        journalState["journal_didnt_help"] = it
                    },
                    placeholder = "Describe what didn’t seem to help.",
                    maxLength = 200,
                    height = 98
                )

                Spacer(modifier = Modifier.height(22.dp))

                Step3SectionTitle("What do you think made the biggest difference?")

                Spacer(modifier = Modifier.height(10.dp))

                Step3InputBox(
                    value = biggestDifference,
                    onValueChange = {
                        biggestDifference = it
                        journalState["journal_biggest_difference"] = it
                    },
                    placeholder = "Share any insights or observations.",
                    maxLength = 300,
                    height = 105
                )

                Spacer(modifier = Modifier.height(18.dp))

                Step3TipBox()
            }
        }
        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                saveStep3Data()
                navController.navigate(Routes.JOURNAL_ENTRY_4)
            },
            enabled = selectedOutcome.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            shape = RoundedCornerShape(26.dp),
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
                            if (selectedOutcome.isNotBlank()) {
                                listOf(Step3PurpleLight, Step3Purple)
                            } else {
                                listOf(Color(0xFFDCD6F7), Color(0xFFDCD6F7))
                            }
                        ),
                        shape = RoundedCornerShape(26.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Next  →",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun JournalStepIndicator3(currentStep: Int) {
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
                                isCurrent -> Step3Purple
                                isDone -> Step3PurpleLight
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
                            color = if (isCurrent) Color.White else Step3Text,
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
                                if (stepNumber < currentStep) Step3PurpleLight else Step3Line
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
                    color = if (isCurrent) Step3Text else Step3Secondary
                )
            }
        }
    }
}

@Composable
private fun OutcomeGrid(
    outcomes: List<OutcomeOption>,
    selectedOutcome: String,
    onSelect: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        outcomes.forEach { outcome ->
            OutcomeCard(
                modifier = Modifier.weight(1f),
                outcome = outcome,
                selected = selectedOutcome == outcome.title,
                onClick = { onSelect(outcome.title) }
            )
        }
    }
}

@Composable
private fun OutcomeCard(
    modifier: Modifier = Modifier,
    outcome: OutcomeOption,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(modifier = modifier) {
        Card(
            modifier = Modifier
                .height(96.dp)
                .fillMaxWidth()
                .clickable { onClick() },
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (selected) Color(0xFFF3EEFF) else Color.White
            ),
            border = BorderStroke(
                if (selected) 2.dp else 1.dp,
                if (selected) Step3Purple else Color(0xFFE8E2EF)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = if (selected) 4.dp else 1.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(7.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = outcome.emoji,
                    style = MaterialTheme.typography.headlineSmall
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = outcome.title,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = Step3Text,
                    lineHeight = 13.sp
                )
            }
        }

        if (selected) {
            Surface(
                modifier = Modifier
                    .size(24.dp)
                    .align(Alignment.TopEnd),
                shape = CircleShape,
                color = Step3Purple
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HelpGrid(
    helps: List<HelpOption>,
    selectedHelps: List<String>,
    onToggle: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        helps.chunked(2).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                row.forEach { help ->
                    HelpCard(
                        modifier = Modifier.weight(1f),
                        help = help,
                        selected = selectedHelps.contains(help.title),
                        onClick = { onToggle(help.title) }
                    )
                }
            }
        }
    }
}

@Composable
private fun HelpCard(
    modifier: Modifier = Modifier,
    help: HelpOption,
    selected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(52.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) Color(0xFFF3EEFF) else Color.White
        ),
        border = BorderStroke(
            if (selected) 1.6.dp else 1.dp,
            if (selected) Step3Purple else Color(0xFFE8E2EF)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (selected) 3.dp else 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = help.emoji,
                style = MaterialTheme.typography.bodyLarge
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = help.title,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = Step3Text,
                maxLines = 1
            )

            Box(
                modifier = Modifier
                    .size(18.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(if (selected) Step3Purple else Color.White)
                    .then(
                        Modifier.background(
                            color = if (selected) Step3Purple else Color.Transparent,
                            shape = RoundedCornerShape(5.dp)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (selected) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun Step3SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.ExtraBold,
        color = Step3Text
    )
}

@Composable
private fun Step3InputBox(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    maxLength: Int,
    height: Int
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height.dp)
            .background(Color.White, RoundedCornerShape(18.dp))
            .padding(14.dp)
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxSize(),
            textStyle = TextStyle(
                color = Step3Text,
                fontSize = 15.sp,
                lineHeight = 21.sp
            ),
            decorationBox = { innerTextField ->
                Box(modifier = Modifier.fillMaxSize()) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFAAA2B8),
                            lineHeight = 20.sp
                        )
                    }
                    innerTextField()
                }
            }
        )

        Text(
            text = "${value.length}/$maxLength",
            style = MaterialTheme.typography.bodySmall,
            color = Step3Secondary,
            modifier = Modifier.align(Alignment.BottomEnd)
        )
    }
}

@Composable
private fun Step3TipBox() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = Color(0xFFFFF4D7),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.TipsAndUpdates,
                contentDescription = null,
                tint = Color(0xFFE0A62F),
                modifier = Modifier.size(22.dp)
            )

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = "Tip: There are no right answers. Your perspective matters.",
                style = MaterialTheme.typography.bodySmall,
                color = Step3Text,
                lineHeight = 18.sp
            )
        }
    }
}
@Composable
private fun CompactRadioRow(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(42.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) Color(0xFFF3EEFF) else Color.Transparent)
            .clickable { onClick() }
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(18.dp)
                .clip(CircleShape)
                .background(
                    if (selected) Step3Purple else Color.Transparent,
                    CircleShape
                )
                .border(
                    width = 2.dp,
                    color = if (selected) Step3Purple else Color(0xFFC8BED8),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                )
            }
        }

        Spacer(modifier = Modifier.width(14.dp))

        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) Step3Purple else Step3Text
        )
    }
}