package com.example.parentingsupport.ui.screens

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
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.TipsAndUpdates
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.animation.AnimatedVisibility
import com.example.parentingsupport.navigation.Routes
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.navigation.compose.currentBackStackEntryAsState



private val JournalStep2Bg = Color(0xFFF8F3EC)
private val JournalStep2Text = Color(0xFF20144F)
private val JournalStep2Secondary = Color(0xFF7A6D9A)
private val JournalStep2Purple = Color(0xFF8E7AE6)
private val JournalStep2PurpleLight = Color(0xFFB9A8F3)
private val JournalStep2Card = Color(0xFFFFFCFA)
private val JournalStep2Line = Color(0xFFE5DFF2)

data class PlaceOption(
    val title: String,
    val icon: ImageVector
)

@Composable
fun JournalEntryScreen2(navController: NavController) {

    val navBackStackEntry by navController.currentBackStackEntryAsState()

    val journalBackStackEntry = remember(navBackStackEntry) {
        navController.getBackStackEntry(Routes.JOURNAL)
    }

    val journalState = journalBackStackEntry.savedStateHandle

    var selectedPlace by rememberSaveable {
        mutableStateOf(journalState.get<String>("journal_selected_place") ?: "")
    }

    var customPlace by rememberSaveable {
        mutableStateOf(journalState.get<String>("journal_custom_place") ?: "")
    }

    var whatHappened by rememberSaveable {
        mutableStateOf(journalState.get<String>("journal_what_happened") ?: "")
    }

    var whoWasInvolved by rememberSaveable {
        mutableStateOf(journalState.get<String>("journal_who_was_involved") ?: "")
    }

    var extraDetails by rememberSaveable {
        mutableStateOf(journalState.get<String>("journal_extra_details") ?: "")
    }
    val selectedTriggers = remember {
        mutableStateListOf<String>().apply {
            addAll(journalState.get<ArrayList<String>>("journal_triggers") ?: arrayListOf())
        }
    }

    fun saveStep2Data() {
        val finalPlace = if (selectedPlace == "Other") customPlace else selectedPlace

        journalState["journal_selected_place"] = selectedPlace
        journalState["journal_custom_place"] = customPlace
        journalState["journal_place"] = finalPlace
        journalState["journal_what_happened"] = whatHappened
        journalState["journal_who_was_involved"] = whoWasInvolved
        journalState["journal_extra_details"] = extraDetails
        journalState["journal_triggers"] = ArrayList(selectedTriggers)
    }

    val places = listOf(
        PlaceOption("At home", Icons.Default.Home),
        PlaceOption("At school", Icons.Default.School),
        PlaceOption("Outdoors", Icons.Default.Park),
        PlaceOption("In the car", Icons.Default.DirectionsCar),
        PlaceOption("At a friend's\nhouse", Icons.Default.Groups),
        PlaceOption("During an activity\n(sports, class, etc.)", Icons.Default.SportsSoccer),
        PlaceOption("On a screen\n(TV, tablet, phone)", Icons.Default.Smartphone),
        PlaceOption("Other", Icons.Default.MoreHoriz)
    )
    val triggers = listOf(
        "Tiredness",
        "Hunger",
        "Transition",
        "Separation",
        "Screen time",
        "Conflict",
        "Too much noise",
        "New place",
        "No clear trigger"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(JournalStep2Bg)
            .verticalScroll(rememberScrollState())
            .padding(WindowInsets.safeDrawing.asPaddingValues())
            .imePadding()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        IconButton(
            onClick = {
                saveStep2Data()
                navController.popBackStack(Routes.JOURNAL_ENTRY, false)
            },
            modifier = Modifier
                .size(48.dp)
                .background(Color.White, RoundedCornerShape(16.dp))
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = JournalStep2Text
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "New Journal Entry",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.ExtraBold,
            color = JournalStep2Text
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "💜 Your space to reflect and understand your child better",
            style = MaterialTheme.typography.bodyLarge,
            color = JournalStep2Secondary,
            lineHeight = 22.sp
        )

        Spacer(modifier = Modifier.height(26.dp))

        JournalStepIndicator2(currentStep = 2)

        Spacer(modifier = Modifier.height(28.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(30.dp),
            colors = CardDefaults.cardColors(containerColor = JournalStep2Card),
            border = BorderStroke(1.dp, Color(0xFFECE5F5)),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(
                modifier = Modifier.padding(18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        modifier = Modifier.size(76.dp),
                        shape = CircleShape,
                        color = Color(0xFFECE2FF)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = null,
                                tint = JournalStep2Purple,
                                modifier = Modifier.size(40.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column {
                        Text(
                            text = "What happened?",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = JournalStep2Text
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Help us understand the context.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = JournalStep2Secondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                SectionTitle("Where did it happen?")

                Spacer(modifier = Modifier.height(12.dp))

                PlaceGrid(
                    places = places,
                    selectedPlace = selectedPlace,
                    onSelect = {
                        selectedPlace = it
                        journalState["journal_selected_place"] = it
                    }
                )
                AnimatedVisibility(
                    visible = selectedPlace == "Other"
                ) {
                    Column {
                        Spacer(modifier = Modifier.height(14.dp))

                        SectionTitle("Where exactly?")

                        Spacer(modifier = Modifier.height(10.dp))

                        JournalInputBox(
                            value = customPlace,
                            onValueChange = {
                                if (it.length <= 60) {
                                    customPlace = it
                                    journalState["journal_custom_place"] = it
                                }
                            },
                            placeholder = "Example: At grandma’s house...",
                            maxLength = 60,
                            height = 76
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                SectionTitle("What was happening?")

                Spacer(modifier = Modifier.height(10.dp))

                JournalInputBox(
                    value = whatHappened,
                    onValueChange = {
                        if (it.length <= 300) {
                            whatHappened = it
                            journalState["journal_what_happened"] = it
                        }
                    },
                    placeholder = "Describe what was happening...",
                    maxLength = 300,
                    height = 125
                )
                Spacer(modifier = Modifier.height(22.dp))

                SectionTitle("What might have triggered it?")

                Spacer(modifier = Modifier.height(10.dp))

                TriggerGrid(
                    triggers = triggers,
                    selectedTriggers = selectedTriggers,
                    onToggle = { trigger ->
                        if (selectedTriggers.contains(trigger)) {
                            selectedTriggers.remove(trigger)
                        } else {
                            selectedTriggers.add(trigger)
                        }
                        // SALVEAZĂ LISTA INSTANT
                        journalState["journal_triggers"] = ArrayList(selectedTriggers)
                    }
                )

                Spacer(modifier = Modifier.height(22.dp))

                SectionTitle("Who was involved?")

                Spacer(modifier = Modifier.height(10.dp))

                JournalInputBox(
                    value = whoWasInvolved,
                    onValueChange = {
                        if (it.length <= 200) {
                            whoWasInvolved = it
                            journalState["journal_who_was_involved"] = it
                        }
                    },
                    placeholder = "Who was with your child?",
                    maxLength = 200,
                    height = 88
                )

                Spacer(modifier = Modifier.height(22.dp))

                SectionTitle("Anything else we should know?")

                Spacer(modifier = Modifier.height(10.dp))

                JournalInputBox(
                    value = extraDetails,
                    onValueChange = {
                        if (it.length <= 200) {
                            extraDetails = it
                            journalState["journal_extra_details"] = it
                        }
                    },
                    placeholder = "Add any important details.",
                    maxLength = 200,
                    height = 88
                )

                Spacer(modifier = Modifier.height(18.dp))

                TipBox()
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                saveStep2Data()
                navController.navigate(Routes.JOURNAL_ENTRY_3)
            },
            enabled = selectedPlace.isNotBlank() &&
                    whatHappened.isNotBlank() &&
                    (selectedPlace != "Other" || customPlace.isNotBlank()),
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
                            if (selectedPlace.isNotBlank() && whatHappened.isNotBlank()) {
                                listOf(JournalStep2PurpleLight, JournalStep2Purple)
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
private fun JournalStepIndicator2(currentStep: Int) {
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
                val isActive = stepNumber <= currentStep

                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isCurrent -> JournalStep2Purple
                                isDone -> JournalStep2PurpleLight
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
                            color = if (isActive) Color.White else JournalStep2Text,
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
                                if (stepNumber < currentStep)
                                    JournalStep2PurpleLight
                                else
                                    JournalStep2Line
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
                    color = if (isCurrent) JournalStep2Text else JournalStep2Secondary
                )
            }
        }
    }
}

@Composable
private fun PlaceGrid(
    places: List<PlaceOption>,
    selectedPlace: String,
    onSelect: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        places.chunked(4).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                row.forEach { place ->
                    PlaceCard(
                        modifier = Modifier.weight(1f),
                        place = place,
                        selected = selectedPlace == place.title,
                        onClick = { onSelect(place.title) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PlaceCard(
    modifier: Modifier = Modifier,
    place: PlaceOption,
    selected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(92.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) Color(0xFFF3EEFF) else Color.White
        ),
        border = BorderStroke(
            if (selected) 2.dp else 1.dp,
            if (selected) JournalStep2Purple else Color(0xFFE8E2EF)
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
            Icon(
                imageVector = place.icon,
                contentDescription = null,
                tint = if (selected) JournalStep2Purple else JournalStep2Text,
                modifier = Modifier.size(28.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = place.title,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = JournalStep2Text,
                lineHeight = 13.sp
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.ExtraBold,
        color = JournalStep2Text
    )
}

@Composable
private fun JournalInputBox(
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
            .background(Color.White, RoundedCornerShape(20.dp))
            .padding(14.dp)
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxSize(),
            textStyle = TextStyle(
                color = JournalStep2Text,
                fontSize = 15.sp,
                lineHeight = 21.sp
            ),
            decorationBox = { innerTextField ->
                Box(modifier = Modifier.fillMaxSize()) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = MaterialTheme.typography.bodyMedium,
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
            color = JournalStep2Secondary,
            modifier = Modifier.align(Alignment.BottomEnd)
        )
    }
}

@Composable
private fun TipBox() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = Color(0xFFFFF4D7),
                shape = RoundedCornerShape(18.dp)
            )
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.TipsAndUpdates,
                contentDescription = null,
                tint = Color(0xFFE0A62F),
                modifier = Modifier.size(24.dp)
            )

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = "Tip: The more context you share, the better you’ll understand patterns over time.",
                style = MaterialTheme.typography.bodyMedium,
                color = JournalStep2Text,
                lineHeight = 20.sp
            )
        }
    }
}
    @Composable
    private fun TriggerGrid(
        triggers: List<String>,
        selectedTriggers: List<String>,
        onToggle: (String) -> Unit
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            triggers.chunked(2).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    row.forEach { trigger ->
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .clickable { onToggle(trigger) },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (selectedTriggers.contains(trigger))
                                    Color(0xFFF3EEFF) else Color.White
                            ),
                            border = BorderStroke(
                                if (selectedTriggers.contains(trigger)) 1.8.dp else 1.dp,
                                if (selectedTriggers.contains(trigger))
                                    JournalStep2Purple else Color(0xFFE8E2EF)
                            )
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = trigger,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = JournalStep2Text,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }
    }
