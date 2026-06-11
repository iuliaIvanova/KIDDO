package com.example.parentingsupport.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.Masks
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.StarOutline
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.*
import com.google.firebase.firestore.SetOptions
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.parentingsupport.R
import com.example.parentingsupport.navigation.Routes
import com.example.parentingsupport.ui.components.BottomNavBar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Calendar
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.abs

private val BeigeBackground = Color(0xFFF6F1E8)
private val CardWhite = Color(0xFFFFFCF8)
private val PurpleDark = Color(0xFF24184F)
private val PurpleSoft = Color(0xFF8E62F2)
private val PurpleLight = Color(0xFFB9A8F3)
private val PurpleVeryLight = Color(0xFFF0E8FF)
private val TextMuted = Color(0xFF8B7AA8)
private val GreenSoft = Color(0xFFEAF8EF)
private val YellowSoft = Color(0xFFFFF1C9)
private val BlueSoft = Color(0xFFEAF6FF)
private val PinkSoft = Color(0xFFFFE8F2)
private val MintSoft = Color(0xFFEAF7F6)
private val PeachSoft = Color(0xFFFFEFE4)

private data class BrainStageUi(
    val age: String,
    val name: String,
    val description: String,
    val skills: List<BrainSkillUi>,
    val expectedSkills: List<String>,
    val responsibilities: List<String>,
    val overwhelmedSigns: List<String>,
    val dailySupportTips: List<String>,
    val parentCanDo: List<String>,
    val activities: List<ActivityUi>,
    val didYouKnow: List<String>
)

private data class BrainSkillUi(
    val title: String,
    val percent: Float,
    val icon: ImageVector,
    val note: String
)

private data class ActivityUi(
    val title: String,
    val duration: String,
    val materials: String,
    val howToPlay: String,
    val brainBenefit: String,
    val parentPrompt: String = "What did you notice: attention, frustration, joy, language, or a need for help?"
)

private data class ActivityStepUi(
    val title: String,
    val description: String,
    val icon: ImageVector
)

private data class MilestoneCardUi(
    val title: String,
    val icon: ImageVector,
    val background: Color,
    val tint: Color
)

private data class StudyUi(
    val tag: String,
    val text: String,
    val source: String,
    val quote: String,
    val linkLabel: String,
    val linkUrl: String,
    val background: Color
)

@Composable
fun BrainDevelopmentScreen(navController: NavController) {
    val context = LocalContext.current
    val stages = remember { brainStages() }
    val dailySeed = remember { Calendar.getInstance().get(Calendar.DAY_OF_YEAR) }

    var selectedStage by remember { mutableStateOf(1) }
    var selectedMood by remember { mutableStateOf("Happy") }
    var showActivities by remember { mutableStateOf(false) }
    var selectedActivity by remember { mutableStateOf<ActivityUi?>(null) }
    var completedActivityTitle by remember { mutableStateOf<String?>(null) }


    var parentName by remember { mutableStateOf("Parent") }
    var childName by remember { mutableStateOf("Your child") }
    var childId by remember { mutableStateOf<String?>(null) }
    var childAgeText by remember { mutableStateOf("No age yet") }
    var brainStateLoadedForChild by remember { mutableStateOf<String?>(null) }

    val stage = stages[selectedStage]

    val dailyDidYouKnow = getDidYouKnowInsight(selectedMood, stage, dailySeed)
    val dailyOverwhelmed = getOverwhelmedInsight(selectedMood, stage, dailySeed)
    val dailySupportTip = getSupportTip(selectedMood, stage, dailySeed)
    val moodActivities = getMoodActivities(selectedMood, stage, dailySeed)


    LaunchedEffect(Unit) {
        ChildProfileLocalStore.load(context)?.let { localChild ->
            localChild.brainString("name").takeIf { it.isNotBlank() }?.let { childName = it }
            val localAgeYears = localChild.brainNumber("age")?.toInt()
            childAgeText = formatBrainChildAge(
                birthDate = localChild.brainString("birthDate").takeIf { it.isNotBlank() },
                ageYears = localAgeYears
            )
            localAgeYears?.let { selectedStage = stageIndexForAge(it) }
        }

        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return@LaunchedEffect
        val db = FirebaseFirestore.getInstance()

        db.collection("users").document(uid).get()
            .addOnSuccessListener { doc ->
                parentName = doc.getString("firstName") ?: "Parent"
            }

        val childrenRef = db.collection("users").document(uid).collection("children")
        childrenRef.document("primary").get()
            .addOnSuccessListener { primaryDoc ->
                if (primaryDoc.exists()) {
                    val loadedChildId = primaryDoc.id
                    childId = loadedChildId
                    childName = primaryDoc.getString("name") ?: "Child"

                    val birthDate = primaryDoc.getString("birthDate")
                    val ageYears = primaryDoc.getLong("age")?.toInt()
                    childAgeText = formatBrainChildAge(birthDate, ageYears)
                    ageYears?.let { selectedStage = stageIndexForAge(it) }
                    loadBrainStateForChild(uid, loadedChildId) { mood, activityTitle ->
                        if (brainStateLoadedForChild != loadedChildId) {
                            mood?.let { selectedMood = normalizeMood(it) }
                            completedActivityTitle = activityTitle
                            brainStateLoadedForChild = loadedChildId
                        }
                    }
                } else {
                    childrenRef.limit(1).get().addOnSuccessListener { result ->
                        val childDoc = result.documents.firstOrNull()
                        val loadedChildId = childDoc?.id
                        childId = loadedChildId
                        childName = childDoc?.getString("name") ?: "Child"

                        val birthDate = childDoc?.getString("birthDate")
                        val ageYears = childDoc?.getLong("age")?.toInt()
                        childAgeText = formatBrainChildAge(birthDate, ageYears)
                        ageYears?.let { selectedStage = stageIndexForAge(it) }
                        loadBrainStateForChild(uid, loadedChildId) { mood, activityTitle ->
                            if (brainStateLoadedForChild != loadedChildId.orEmpty()) {
                                mood?.let { selectedMood = normalizeMood(it) }
                                completedActivityTitle = activityTitle
                                brainStateLoadedForChild = loadedChildId.orEmpty()
                            }
                        }
                    }
                }
            }
    }


    Scaffold(
        containerColor = BeigeBackground,
        bottomBar = { BottomNavBar(navController) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BeigeBackground)
                .padding(innerPadding)
                .padding(horizontal = 14.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.height(18.dp))

            DevelopHeader(
                childName = childName,
                childAgeText = childAgeText,
                onBack = { navController.navigate(Routes.HOME) }
            )

            Spacer(Modifier.height(14.dp))

            WelcomeInsight(parentName, childName, stage)

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                stages.forEachIndexed { index, item ->
                    StageCard(
                        stage = item,
                        selected = selectedStage == index,
                        onClick = {
                            selectedStage = index
                            showActivities = false
                            selectedActivity = null
                        }
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            BrainMainCard(stage)

            Spacer(Modifier.height(16.dp))

            DevelopmentChecklistCard(stage)

            Spacer(Modifier.height(16.dp))

            MoodInsightsSection(
                selectedMood = selectedMood,
                onMoodSelected = { mood ->
                    selectedMood = mood
                    selectedActivity = null
                    completedActivityTitle = null
                    saveDailyBrainState(
                        mood = mood,
                        childName = childName,
                        childId = childId,
                        completedActivityTitle = null
                    )
                },
                moodText = getMoodInsight(selectedMood, stage, dailySeed),
                childName = childName,
                dailyDidYouKnow = dailyDidYouKnow,
                dailyOverwhelmed = dailyOverwhelmed
            )

            Spacer(Modifier.height(16.dp))

            ParentGuidanceCard(
                stage = stage,
                dailySupportTip = dailySupportTip,
                activities = moodActivities,
                showActivities = showActivities,
                selectedActivity = selectedActivity,
                completedActivityTitle = completedActivityTitle,
                onToggleActivities = {
                    val shouldShow = !showActivities
                    showActivities = shouldShow
                    if (shouldShow && selectedActivity == null) {
                        selectedActivity = moodActivities.firstOrNull()
                    }
                },
                onActivitySelected = { selectedActivity = it },
                onActivityCompleted = { activity ->
                    completedActivityTitle = activity.title
                    saveDailyBrainState(
                        mood = selectedMood,
                        childName = childName,
                        childId = childId,
                        completedActivityTitle = activity.title
                    )
                }
            )

            Spacer(Modifier.height(16.dp))

            KnowledgeStudiesCard(dailySeed)

            Spacer(Modifier.height(16.dp))

            FinalSupportCard(childName)

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun DevelopHeader(childName: String, childAgeText: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(Color.White)
                .clickable { onBack() },
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = PurpleDark)
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Brain\ndevelopment",
                color = PurpleDark,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "Science, insights and practical steps",
                color = TextMuted,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(Color(0xFFE8CFC2)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = childName.firstOrNull()?.uppercase() ?: "I",
                color = PurpleDark,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.width(8.dp))

        Column {
            Text(
                text = childName,
                color = PurpleDark,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                text = childAgeText,
                color = TextMuted,
                style = MaterialTheme.typography.labelSmall
            )
        }

        Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = PurpleDark)
    }
}

@Composable
private fun WelcomeInsight(parentName: String, childName: String, stage: BrainStageUi) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = PurpleVeryLight)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = PurpleSoft)
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = "$parentName, $childName is in the ${stage.name} stage",
                    color = PurpleDark,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "See what skills are forming, what may feel like too much, and what activities can help today.",
                    color = TextMuted,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun StageCard(stage: BrainStageUi, selected: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .width(92.dp)
            .height(82.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) PurpleSoft else Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 7.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                Icons.Default.ChildCare,
                contentDescription = null,
                tint = if (selected) Color.White else PurpleLight,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.height(5.dp))
            Text(
                text = stage.age,
                color = if (selected) Color.White else PurpleDark,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.labelMedium
            )
            Text(
                text = stage.name,
                color = if (selected) Color.White.copy(alpha = 0.85f) else TextMuted,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

@Composable
private fun BrainMainCard(stage: BrainStageUi) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(Color.White, Color(0xFFFBF8FF), Color(0xFFF8FCF9))
                    )
                )
        ) {
            Column(Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.Top) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "How the brain is developing now",
                            color = PurpleDark,
                            fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "${stage.age} • ${stage.name} stage",
                            color = TextMuted,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(50.dp),
                        color = PurpleVeryLight
                    ) {
                        Text(
                            text = stage.name,
                            color = PurpleSoft,
                            fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        modifier = Modifier.size(134.dp),
                        shape = RoundedCornerShape(28.dp),
                        color = Color.White.copy(alpha = 0.76f),
                        shadowElevation = 2.dp
                    ) {
                        BrainIllustration(
                            stageName = stage.name,
                            modifier = Modifier.padding(12.dp)
                        )
                    }

                    Spacer(Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        stage.skills.forEachIndexed { index, skill ->
                            PremiumSkillRow(skill = skill, compact = index >= 3)
                            if (index < stage.skills.lastIndex) Spacer(Modifier.height(9.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PremiumSkillRow(skill: BrainSkillUi, compact: Boolean = false) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(if (compact) 26.dp else 30.dp)
                    .clip(CircleShape)
                    .background(PurpleVeryLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    skill.icon,
                    contentDescription = null,
                    tint = PurpleSoft,
                    modifier = Modifier.size(if (compact) 14.dp else 16.dp)
                )
            }

            Spacer(Modifier.width(8.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = skill.title,
                    color = PurpleDark,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = skill.note,
                    color = TextMuted,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                text = "${(skill.percent * 100).toInt()}%",
                color = PurpleSoft,
                fontWeight = FontWeight.ExtraBold,
                style = MaterialTheme.typography.labelSmall
            )
        }

        Spacer(Modifier.height(5.dp))

        LinearProgressIndicator(
            progress = { skill.percent },
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(50.dp)),
            color = PurpleSoft,
            trackColor = Color(0xFFEDE7F7),
            strokeCap = StrokeCap.Round
        )
    }
}

@Composable
private fun BrainIllustration(stageName: String, modifier: Modifier = Modifier) {
    val mainColors = when (stageName) {
        "Explorer" -> listOf(Color(0xFFFFD7B5), Color(0xFFBFE7FF), Color(0xFFD9C7FF), Color(0xFFFFF0A8))
        "Curios" -> listOf(Color(0xFFDDB6FF), Color(0xFFFFD27D), Color(0xFF8FA8FF), Color(0xFF9DE4D5))
        "Imaginativ" -> listOf(Color(0xFFFFBDE6), Color(0xFFB9A8F3), Color(0xFFFFE28A), Color(0xFFA8E6CF))
        else -> listOf(Color(0xFFA7C7FF), Color(0xFFCDB4FF), Color(0xFFFFC8A2), Color(0xFFB8F2E6))
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawCircle(mainColors[0], radius = w * 0.28f, center = androidx.compose.ui.geometry.Offset(w * 0.35f, h * 0.36f))
        drawCircle(mainColors[1], radius = w * 0.28f, center = androidx.compose.ui.geometry.Offset(w * 0.62f, h * 0.34f))
        drawCircle(mainColors[2], radius = w * 0.30f, center = androidx.compose.ui.geometry.Offset(w * 0.40f, h * 0.62f))
        drawCircle(mainColors[3], radius = w * 0.28f, center = androidx.compose.ui.geometry.Offset(w * 0.66f, h * 0.58f))

        val stem = Path().apply {
            moveTo(w * 0.52f, h * 0.50f)
            cubicTo(w * 0.48f, h * 0.72f, w * 0.43f, h * 0.82f, w * 0.40f, h * 0.96f)
        }

        drawPath(
            path = stem,
            color = Color(0xFF6D7EDC),
            style = Stroke(width = 7f, cap = StrokeCap.Round)
        )

        repeat(6) { index ->
            val y = h * (0.30f + index * 0.07f)
            drawLine(
                color = Color(0xFF725FCF).copy(alpha = 0.35f),
                start = androidx.compose.ui.geometry.Offset(w * 0.22f, y),
                end = androidx.compose.ui.geometry.Offset(w * 0.78f, y + 6f),
                strokeWidth = 3f,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun DevelopmentChecklistCard(stage: BrainStageUi) {
    var expanded by remember(stage.name) { mutableStateOf(false) }
    val visibleMilestones = if (expanded) stage.expectedSkills else stage.expectedSkills.take(4)
    val visibleResponsibilities = if (expanded) stage.responsibilities else stage.responsibilities.take(3)
    val milestoneCards = milestoneCardsFor(visibleMilestones)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF6FCF8)),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF17964E)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.StarOutline, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                }

                Spacer(Modifier.width(10.dp))

                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Milestones for this stage",
                        color = PurpleDark,
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Text(
                        text = stage.description,
                        color = TextMuted,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = if (expanded) 3 else 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                milestoneCards.forEachIndexed { index, item ->
                    MilestoneListRow(
                        item = item,
                        number = index + 1
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF3FA467), modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Responsibilities that fit now",
                    color = Color(0xFF3E8A55),
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Spacer(Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                visibleResponsibilities.take(3).forEachIndexed { index, item ->
                    ResponsibilityMiniCard(
                        text = item,
                        icon = responsibilityIcon(index),
                        background = responsibilityCardColor(index),
                        tint = responsibilityTint(index),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (expanded && visibleResponsibilities.size > 3) {
                Spacer(Modifier.height(10.dp))
                visibleResponsibilities.drop(3).forEach {
                    ResponsibilityRow(text = it)
                    Spacer(Modifier.height(8.dp))
                }
            }

            Spacer(Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(RoundedCornerShape(50.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF22B45F), Color(0xFF128A45))
                        )
                    )
                    .clickable { expanded = !expanded },
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (expanded) "Show less" else "See all milestones",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(Modifier.width(10.dp))
                    Icon(Icons.Default.ArrowForward, contentDescription = null, tint = Color.White, modifier = Modifier.size(19.dp))
                }
            }
        }
    }
}

@Composable
private fun MilestoneListRow(item: MilestoneCardUi, number: Int) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(item.background),
                contentAlignment = Alignment.Center
            ) {
                Icon(item.icon, contentDescription = null, tint = item.tint, modifier = Modifier.size(22.dp))
            }

            Spacer(Modifier.width(12.dp))

            Text(
                text = item.title,
                color = PurpleDark,
                fontWeight = FontWeight.ExtraBold,
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.weight(1f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.width(8.dp))

            Surface(
                shape = CircleShape,
                color = Color(0xFFEAF7EA)
            ) {
                Text(
                    text = number.toString().padStart(2, '0'),
                    color = Color(0xFF3FA467),
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                )
            }
        }
    }
}

@Composable
private fun ResponsibilityMiniCard(
    text: String,
    icon: ImageVector,
    background: Color,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.height(138.dp),
        shape = RoundedCornerShape(18.dp),
        color = background,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(11.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.82f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(24.dp))
            }

            Text(
                text = text,
                color = PurpleDark,
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 5,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun ResponsibilityRow(text: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFF4FBF4),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE3F6E6)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF3FA467), modifier = Modifier.size(17.dp))
            }
            Spacer(Modifier.width(10.dp))
            Text(
                text = text,
                color = PurpleDark,
                fontWeight = FontWeight.Medium,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.weight(1f)
            )
            Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, tint = TextMuted, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun ChecklistRow(text: String, color: Color) {
    Row(
        modifier = Modifier.padding(vertical = 5.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text("✓", color = color, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.width(8.dp))
        Text(text = text, color = PurpleDark, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun MoodInsightsSection(
    selectedMood: String,
    onMoodSelected: (String) -> Unit,
    moodText: String,
    childName: String,
    dailyDidYouKnow: String,
    dailyOverwhelmed: String
) {
    val moods = listOf("Happy", "Tired", "Agitated", "Bored", "Overwhelmed")

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(Modifier.padding(18.dp)) {
            Text(
                text = "How is $childName feeling now?",
                color = PurpleDark,
                fontWeight = FontWeight.ExtraBold,
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = "Choose a state and get a practical response.",
                color = TextMuted,
                style = MaterialTheme.typography.bodySmall
            )

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                moods.forEach { mood ->
                    MoodEmojiOption(
                        mood = mood,
                        selected = selectedMood == mood,
                        onClick = { onMoodSelected(mood) }
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            MoodHeroCard(
                mood = selectedMood,
                text = moodText,
                nextStep = moodNextStep(selectedMood),
                childName = childName
            )

            Spacer(Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MoodTinyCard(
                    modifier = Modifier.weight(1f),
                    title = "Adjust",
                    text = dailyOverwhelmed,
                    icon = Icons.Default.Favorite,
                    tint = Color(0xFFE76F9A),
                    background = Color(0xFFFFF4F8)
                )

                MoodTinyCard(
                    modifier = Modifier.weight(1f),
                    title = "Remember",
                    text = dailyDidYouKnow,
                    icon = Icons.Default.LocalFlorist,
                    tint = Color(0xFF58A65C),
                    background = Color(0xFFF6FBF1)
                )
            }
        }
    }
}

@Composable
private fun MoodEmojiOption(mood: String, selected: Boolean, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .width(70.dp)
            .clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(58.dp)
                .clip(CircleShape)
                .background(moodFaceColor(mood))
                .then(
                    if (selected) Modifier.background(moodFaceColor(mood)) else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    drawCircle(
                        color = PurpleSoft,
                        radius = size.minDimension / 2f,
                        style = Stroke(width = 5f)
                    )
                }
            }
            Text(text = moodFace(mood), style = MaterialTheme.typography.titleLarge)
        }

        Spacer(Modifier.height(7.dp))

        Text(
            text = mood,
            color = PurpleDark,
            fontWeight = FontWeight.ExtraBold,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1
        )
        Text(
            text = moodMicrocopy(mood),
            color = TextMuted,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1
        )
        Spacer(Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .height(3.dp)
                .width(58.dp)
                .clip(RoundedCornerShape(50.dp))
                .background(if (selected) PurpleSoft else Color.Transparent)
        )
    }
}

@Composable
private fun MoodHeroCard(mood: String, text: String, nextStep: String, childName: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF2EAFE))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MoodChildPhoto(mood)

            Spacer(Modifier.width(14.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    text = moodFocusTitle(mood),
                    color = PurpleDark,
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "For $childName, the useful response is simple and immediate.",
                    color = TextMuted,
                    style = MaterialTheme.typography.bodySmall
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = text,
                    color = PurpleDark,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 5,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun MoodTinyCard(
    modifier: Modifier = Modifier,
    title: String,
    text: String,
    icon: ImageVector,
    tint: Color,
    background: Color
) {
    Surface(
        modifier = modifier.heightIn(min = 94.dp),
        shape = RoundedCornerShape(18.dp),
        color = background,
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            }

            Spacer(Modifier.width(9.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = PurpleDark,
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.labelLarge
                )
                Text(
                    text = text,
                    color = PurpleDark,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun MoodChoiceCard(mood: String, selected: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .width(104.dp)
            .height(76.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) PurpleSoft else Color(0xFFFBF9FF)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (selected) 7.dp else 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = moodIcon(mood),
                style = MaterialTheme.typography.titleMedium
            )
            Column {
                Text(
                    text = mood,
                    color = if (selected) Color.White else PurpleDark,
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1
                )
                Text(
                    text = moodMicrocopy(mood),
                    color = if (selected) Color.White.copy(alpha = 0.82f) else TextMuted,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}


@Composable
private fun InsightSmallCard(
    modifier: Modifier = Modifier,
    title: String,
    text: String,
    background: Color,
    compact: Boolean = false
) {
    Card(
        modifier = modifier.heightIn(min = if (compact) 118.dp else 132.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = background)
    ) {
        Column(Modifier.padding(if (compact) 12.dp else 16.dp)) {
            Text(
                text = title,
                color = PurpleDark,
                fontWeight = FontWeight.ExtraBold,
                style = if (compact) MaterialTheme.typography.labelLarge else MaterialTheme.typography.bodyLarge,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(if (compact) 8.dp else 10.dp))

            Text(
                text = text,
                color = PurpleDark,
                style = MaterialTheme.typography.bodySmall,
                maxLines = if (compact) 5 else 6,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun moodColor(mood: String): Color {
    return when (mood) {
        "Happy" -> Color(0xFFFFF4D9)
        "Tired" -> BlueSoft
        "Agitated" -> PeachSoft
        "Bored" -> MintSoft
        "Overwhelmed" -> PinkSoft
        else -> PurpleVeryLight
    }
}

private fun moodFace(mood: String): String {
    return when (mood) {
        "Happy" -> "🙂"
        "Tired" -> "😴"
        "Agitated" -> "😣"
        "Bored" -> "😒"
        "Overwhelmed" -> "😟"
        else -> "🙂"
    }
}

private fun moodFaceColor(mood: String): Color {
    return when (mood) {
        "Happy" -> Color(0xFFFFE9A8)
        "Tired" -> Color(0xFFDFF4FF)
        "Agitated" -> Color(0xFFFFB9A8)
        "Bored" -> Color(0xFFE4F1D4)
        "Overwhelmed" -> Color(0xFFFFD8E7)
        else -> PurpleVeryLight
    }
}

@Composable
private fun MoodChildPhoto(mood: String) {
    val imageRes = moodChildImageRes(mood)

    if (imageRes == null) {
        PremiumMoodChildIllustration(mood)
        return
    }

    Image(
        painter = painterResource(id = imageRes),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .size(108.dp)
            .clip(RoundedCornerShape(24.dp))
    )
}

private fun moodChildImageRes(mood: String): Int? {
    return when (mood) {
        "Happy" -> R.drawable.mood_child_fericit
        "Tired" -> R.drawable.mood_child_obosit
        "Agitated" -> R.drawable.mood_child_agitat
        "Bored" -> R.drawable.mood_child_plictisit
        "Overwhelmed" -> R.drawable.mood_child_coplesit
        else -> null
    }
}

@Composable
private fun PremiumMoodChildIllustration(mood: String) {
    Canvas(
        modifier = Modifier
            .size(108.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.radialGradient(
                    colors = listOf(Color.White, Color(0xFFF7EFFF), Color(0xFFEFE4FF))
                )
            )
    ) {
        val w = size.width
        val h = size.height
        val skin = Color(0xFFFFCFA9)
        val cheek = Color(0xFFFF9FA8).copy(alpha = 0.55f)
        val hair = Color(0xFF6B3F2B)
        val hairLight = Color(0xFF9A613F)
        val shirt = when (mood) {
            "Happy" -> Color(0xFF8B5BE8)
            "Tired" -> Color(0xFF69BFE8)
            "Agitated" -> Color(0xFFFF7D6D)
            "Bored" -> Color(0xFF91C96D)
            else -> Color(0xFFE76F9A)
        }

        drawCircle(Color(0xFFFFCA55), radius = w * 0.055f, center = androidx.compose.ui.geometry.Offset(w * 0.19f, h * 0.19f))
        drawCircle(Color(0xFFFF9B6A), radius = w * 0.043f, center = androidx.compose.ui.geometry.Offset(w * 0.82f, h * 0.25f))
        drawCircle(Color(0xFF8B5BE8), radius = w * 0.032f, center = androidx.compose.ui.geometry.Offset(w * 0.17f, h * 0.73f))
        drawCircle(Color(0xFF62C985), radius = w * 0.032f, center = androidx.compose.ui.geometry.Offset(w * 0.79f, h * 0.78f))
        drawLine(Color(0xFFFFC44D), androidx.compose.ui.geometry.Offset(w * 0.25f, h * 0.29f), androidx.compose.ui.geometry.Offset(w * 0.31f, h * 0.34f), strokeWidth = 4f, cap = StrokeCap.Round)
        drawLine(Color(0xFF8B5BE8), androidx.compose.ui.geometry.Offset(w * 0.76f, h * 0.38f), androidx.compose.ui.geometry.Offset(w * 0.83f, h * 0.34f), strokeWidth = 4f, cap = StrokeCap.Round)

        drawOval(
            color = Color(0xFFE3D6FF).copy(alpha = 0.72f),
            topLeft = androidx.compose.ui.geometry.Offset(w * 0.28f, h * 0.82f),
            size = androidx.compose.ui.geometry.Size(w * 0.46f, h * 0.08f)
        )
        drawRoundRect(
            color = shirt,
            topLeft = androidx.compose.ui.geometry.Offset(w * 0.32f, h * 0.61f),
            size = androidx.compose.ui.geometry.Size(w * 0.36f, h * 0.28f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(22f, 22f)
        )
        drawRoundRect(
            color = shirt.copy(alpha = 0.88f),
            topLeft = androidx.compose.ui.geometry.Offset(w * 0.37f, h * 0.56f),
            size = androidx.compose.ui.geometry.Size(w * 0.26f, h * 0.17f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(20f, 20f)
        )
        drawLine(skin, androidx.compose.ui.geometry.Offset(w * 0.34f, h * 0.68f), androidx.compose.ui.geometry.Offset(w * 0.18f, h * 0.55f), strokeWidth = 8f, cap = StrokeCap.Round)
        drawLine(skin, androidx.compose.ui.geometry.Offset(w * 0.66f, h * 0.68f), androidx.compose.ui.geometry.Offset(w * 0.82f, h * 0.55f), strokeWidth = 8f, cap = StrokeCap.Round)

        drawCircle(hair, radius = w * 0.19f, center = androidx.compose.ui.geometry.Offset(w * 0.50f, h * 0.28f))
        drawOval(hair, topLeft = androidx.compose.ui.geometry.Offset(w * 0.31f, h * 0.24f), size = androidx.compose.ui.geometry.Size(w * 0.38f, h * 0.18f))
        drawCircle(hairLight, radius = w * 0.055f, center = androidx.compose.ui.geometry.Offset(w * 0.36f, h * 0.24f))
        drawCircle(hairLight, radius = w * 0.065f, center = androidx.compose.ui.geometry.Offset(w * 0.50f, h * 0.20f))
        drawCircle(hairLight, radius = w * 0.055f, center = androidx.compose.ui.geometry.Offset(w * 0.64f, h * 0.25f))
        drawCircle(skin, radius = w * 0.20f, center = androidx.compose.ui.geometry.Offset(w * 0.50f, h * 0.43f))
        drawCircle(hair, radius = w * 0.052f, center = androidx.compose.ui.geometry.Offset(w * 0.36f, h * 0.30f))
        drawCircle(hair, radius = w * 0.062f, center = androidx.compose.ui.geometry.Offset(w * 0.48f, h * 0.25f))
        drawCircle(hair, radius = w * 0.052f, center = androidx.compose.ui.geometry.Offset(w * 0.62f, h * 0.30f))
        drawCircle(cheek, radius = w * 0.028f, center = androidx.compose.ui.geometry.Offset(w * 0.38f, h * 0.49f))
        drawCircle(cheek, radius = w * 0.028f, center = androidx.compose.ui.geometry.Offset(w * 0.62f, h * 0.49f))
        drawCircle(Color.White, radius = w * 0.035f, center = androidx.compose.ui.geometry.Offset(w * 0.43f, h * 0.42f))
        drawCircle(Color.White, radius = w * 0.035f, center = androidx.compose.ui.geometry.Offset(w * 0.57f, h * 0.42f))
        drawCircle(Color(0xFF3D2A1F), radius = w * 0.018f, center = androidx.compose.ui.geometry.Offset(w * 0.43f, h * 0.42f))
        drawCircle(Color(0xFF3D2A1F), radius = w * 0.018f, center = androidx.compose.ui.geometry.Offset(w * 0.57f, h * 0.42f))
        drawCircle(Color.White, radius = w * 0.007f, center = androidx.compose.ui.geometry.Offset(w * 0.436f, h * 0.413f))
        drawCircle(Color.White, radius = w * 0.007f, center = androidx.compose.ui.geometry.Offset(w * 0.576f, h * 0.413f))
        drawArc(
            color = Color(0xFF9E3E3E),
            startAngle = if (mood == "Tired" || mood == "Overwhelmed") 200f else 20f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = androidx.compose.ui.geometry.Offset(w * 0.415f, h * if (mood == "Tired" || mood == "Overwhelmed") 0.51f else 0.45f),
            size = androidx.compose.ui.geometry.Size(w * 0.17f, h * 0.10f),
            style = Stroke(width = 4f, cap = StrokeCap.Round)
        )
    }
}

@Composable
private fun MoodChildIllustration(mood: String) {
    Canvas(
        modifier = Modifier
            .size(108.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(Color(0xFFF7EEFF))
    ) {
        val w = size.width
        val h = size.height
        val skin = Color(0xFFFFC89A)
        val hair = Color(0xFF8A4F2D)
        val shirt = when (mood) {
            "Happy" -> Color(0xFF8B5BE8)
            "Tired" -> Color(0xFF6CBFE8)
            "Agitated" -> Color(0xFFFF7D6D)
            "Bored" -> Color(0xFF9BCB75)
            else -> Color(0xFFE76F9A)
        }

        drawCircle(Color(0xFFFFCA55), radius = w * 0.055f, center = androidx.compose.ui.geometry.Offset(w * 0.22f, h * 0.18f))
        drawCircle(Color(0xFFFF9B6A), radius = w * 0.05f, center = androidx.compose.ui.geometry.Offset(w * 0.82f, h * 0.24f))
        drawCircle(Color(0xFF8B5BE8), radius = w * 0.035f, center = androidx.compose.ui.geometry.Offset(w * 0.16f, h * 0.72f))
        drawCircle(Color(0xFF7BC96F), radius = w * 0.035f, center = androidx.compose.ui.geometry.Offset(w * 0.78f, h * 0.78f))

        drawRoundRect(
            color = shirt,
            topLeft = androidx.compose.ui.geometry.Offset(w * 0.34f, h * 0.62f),
            size = androidx.compose.ui.geometry.Size(w * 0.32f, h * 0.30f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(18f, 18f)
        )
        drawLine(skin, androidx.compose.ui.geometry.Offset(w * 0.36f, h * 0.68f), androidx.compose.ui.geometry.Offset(w * 0.18f, h * 0.52f), strokeWidth = 8f, cap = StrokeCap.Round)
        drawLine(skin, androidx.compose.ui.geometry.Offset(w * 0.64f, h * 0.68f), androidx.compose.ui.geometry.Offset(w * 0.82f, h * 0.52f), strokeWidth = 8f, cap = StrokeCap.Round)
        drawCircle(skin, radius = w * 0.20f, center = androidx.compose.ui.geometry.Offset(w * 0.50f, h * 0.42f))
        drawCircle(hair, radius = w * 0.06f, center = androidx.compose.ui.geometry.Offset(w * 0.35f, h * 0.28f))
        drawCircle(hair, radius = w * 0.07f, center = androidx.compose.ui.geometry.Offset(w * 0.47f, h * 0.23f))
        drawCircle(hair, radius = w * 0.06f, center = androidx.compose.ui.geometry.Offset(w * 0.61f, h * 0.27f))
        drawCircle(Color(0xFF3D2A1F), radius = w * 0.018f, center = androidx.compose.ui.geometry.Offset(w * 0.43f, h * 0.42f))
        drawCircle(Color(0xFF3D2A1F), radius = w * 0.018f, center = androidx.compose.ui.geometry.Offset(w * 0.57f, h * 0.42f))
        drawArc(
            color = Color(0xFF9E3E3E),
            startAngle = if (mood == "Tired" || mood == "Overwhelmed") 200f else 20f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = androidx.compose.ui.geometry.Offset(w * 0.42f, h * if (mood == "Tired" || mood == "Overwhelmed") 0.51f else 0.45f),
            size = androidx.compose.ui.geometry.Size(w * 0.16f, h * 0.10f),
            style = Stroke(width = 4f, cap = StrokeCap.Round)
        )
    }
}

private fun moodIcon(mood: String): String {
    return when (mood) {
        "Happy" -> "✦"
        "Tired" -> "●"
        "Agitated" -> "↯"
        "Bored" -> "?"
        "Overwhelmed" -> "◇"
        else -> "•"
    }
}

private fun moodMicrocopy(mood: String): String {
    return when (mood) {
        "Happy" -> "explore"
        "Tired" -> "slow pace"
        "Agitated" -> "movement"
        "Bored" -> "novelty"
        "Overwhelmed" -> "safety"
        else -> "observe"
    }
}

private fun moodFocusTitle(mood: String): String {
    return when (mood) {
        "Happy" -> "Use the good energy"
        "Tired" -> "Slow the pace"
        "Agitated" -> "Organize the body"
        "Bored" -> "Spark curiosity"
        "Overwhelmed" -> "Return to safety"
        else -> "Notice the need"
    }
}

private fun moodNextStep(mood: String): String {
    return when (mood) {
        "Happy" -> "Choose an activity with a small challenge: a new rule, a question, or a two-step plan."
        "Tired" -> "Choose a short, familiar activity with a low voice and no performance goal."
        "Agitated" -> "Start with 3 minutes of controlled movement, then move to a hands-on activity."
        "Bored" -> "Offer three simple materials and let the child invent the first rule."
        "Overwhelmed" -> "Reduce extra stimulation, validate the feeling, and offer one easy step."
        else -> "Choose one small action and observe how the child responds."
    }
}

@Composable
private fun ParentGuidanceCard(
    stage: BrainStageUi,
    dailySupportTip: String,
    activities: List<ActivityUi>,
    showActivities: Boolean,
    selectedActivity: ActivityUi?,
    completedActivityTitle: String?,
    onToggleActivities: () -> Unit,
    onActivitySelected: (ActivityUi) -> Unit,
    onActivityCompleted: (ActivityUi) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFF1F8EA)),
                    contentAlignment = Alignment.Center
                ) {
                    ActivitySproutIcon()
                }

                Spacer(Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Activities for your child",
                        color = Color(0xFF235B3A),
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "${stage.name} stage • ${stage.age}",
                        color = TextMuted,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                activities.forEachIndexed { index, activity ->
                    ActivityCarouselCard(
                        activity = activity,
                        index = index,
                        selected = selectedActivity?.title == activity.title,
                        onClick = { onActivitySelected(activity) }
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            CarouselDots(
                total = minOf(activities.size, 5),
                selectedIndex = selectedActivity?.let { selected ->
                    activities.indexOfFirst { it.title == selected.title }.takeIf { it >= 0 }
                } ?: 0
            )

            selectedActivity?.let { activity ->
                Spacer(Modifier.height(14.dp))
                ActivityDetailsCard(activity = activity)
            }
        }
    }
}

@Composable
private fun ActivityCarouselCard(
    activity: ActivityUi,
    index: Int,
    selected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(112.dp)
            .height(178.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = activityCardColor(index, selected)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (selected) 6.dp else 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            ActivityToyIllustration(activity = activity, index = index)

            Column {
                Text(
                    text = activity.title,
                    color = PurpleDark,
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = activity.duration.replace("minute", "min"),
                    color = TextMuted,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}

@Composable
private fun ActivityToyIllustration(activity: ActivityUi, index: Int) {
    val illustration = activityIllustrationType(activity, index)
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(82.dp)
    ) {
        val w = size.width
        val h = size.height

        drawCircle(
            color = Color.White.copy(alpha = 0.62f),
            radius = w * 0.34f,
            center = androidx.compose.ui.geometry.Offset(w * 0.50f, h * 0.40f)
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.34f),
            radius = w * 0.20f,
            center = androidx.compose.ui.geometry.Offset(w * 0.30f, h * 0.24f)
        )
        drawOval(
            color = Color(0xFF2B2054).copy(alpha = 0.10f),
            topLeft = androidx.compose.ui.geometry.Offset(w * 0.24f, h * 0.74f),
            size = androidx.compose.ui.geometry.Size(w * 0.52f, h * 0.13f)
        )
        when (illustration) {
            0 -> {
                drawOval(Color(0xFFFFD34D), topLeft = androidx.compose.ui.geometry.Offset(w * 0.18f, h * 0.56f), size = androidx.compose.ui.geometry.Size(w * 0.64f, h * 0.22f))
                drawRoundRect(Color(0xFF7B4CE2), topLeft = androidx.compose.ui.geometry.Offset(w * 0.18f, h * 0.42f), size = androidx.compose.ui.geometry.Size(w * 0.64f, h * 0.28f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(16f, 16f))
                listOf(Color(0xFFFFC12E), Color(0xFF2CB7E8), Color(0xFFEF5252), Color(0xFF8B5BE8)).forEachIndexed { i, color ->
                    drawCircle(color, radius = w * 0.10f, center = androidx.compose.ui.geometry.Offset(w * (0.30f + i * 0.13f), h * (0.34f + (i % 2) * 0.08f)))
                }
            }
            1 -> {
                drawCircle(Color(0xFFB8793D), radius = w * 0.26f, center = androidx.compose.ui.geometry.Offset(w * 0.5f, h * 0.43f))
                drawCircle(Color(0xFF8D5B2E), radius = w * 0.09f, center = androidx.compose.ui.geometry.Offset(w * 0.34f, h * 0.23f))
                drawCircle(Color(0xFF8D5B2E), radius = w * 0.09f, center = androidx.compose.ui.geometry.Offset(w * 0.66f, h * 0.23f))
                drawCircle(Color(0xFFFFD7A8), radius = w * 0.13f, center = androidx.compose.ui.geometry.Offset(w * 0.5f, h * 0.45f))
                drawCircle(Color(0xFF4C2B17), radius = w * 0.025f, center = androidx.compose.ui.geometry.Offset(w * 0.44f, h * 0.39f))
                drawCircle(Color(0xFF4C2B17), radius = w * 0.025f, center = androidx.compose.ui.geometry.Offset(w * 0.56f, h * 0.39f))
            }
            2 -> {
                val colors = listOf(Color(0xFF7B4CE2), Color(0xFF4BB7E8), Color(0xFF7BC96F), Color(0xFFFFC44D))
                colors.forEachIndexed { i, color ->
                    drawRoundRect(
                        color,
                        topLeft = androidx.compose.ui.geometry.Offset(w * (0.18f + i * 0.055f), h * (0.66f - i * 0.14f)),
                        size = androidx.compose.ui.geometry.Size(w * (0.64f - i * 0.11f), h * 0.12f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(20f, 20f)
                    )
                }
                drawRoundRect(Color(0xFFEF5252), topLeft = androidx.compose.ui.geometry.Offset(w * 0.44f, h * 0.12f), size = androidx.compose.ui.geometry.Size(w * 0.12f, h * 0.22f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(12f, 12f))
            }
            3 -> {
                drawCircle(Color(0xFF9DE4D5), radius = w * 0.21f, center = androidx.compose.ui.geometry.Offset(w * 0.42f, h * 0.38f), style = Stroke(width = 8f))
                drawLine(Color(0xFF2D9C8F), start = androidx.compose.ui.geometry.Offset(w * 0.57f, h * 0.55f), end = androidx.compose.ui.geometry.Offset(w * 0.75f, h * 0.76f), strokeWidth = 8f, cap = StrokeCap.Round)
                drawLine(Color(0xFF7B4CE2), start = androidx.compose.ui.geometry.Offset(w * 0.29f, h * 0.38f), end = androidx.compose.ui.geometry.Offset(w * 0.53f, h * 0.38f), strokeWidth = 4f, cap = StrokeCap.Round)
                drawLine(Color(0xFF7B4CE2), start = androidx.compose.ui.geometry.Offset(w * 0.42f, h * 0.25f), end = androidx.compose.ui.geometry.Offset(w * 0.42f, h * 0.51f), strokeWidth = 4f, cap = StrokeCap.Round)
            }
            4 -> {
                drawRoundRect(Color(0xFFFFF2C7), topLeft = androidx.compose.ui.geometry.Offset(w * 0.18f, h * 0.20f), size = androidx.compose.ui.geometry.Size(w * 0.64f, h * 0.55f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(12f, 12f))
                drawLine(Color(0xFF8B5BE8), androidx.compose.ui.geometry.Offset(w * 0.30f, h * 0.36f), androidx.compose.ui.geometry.Offset(w * 0.70f, h * 0.36f), strokeWidth = 4f, cap = StrokeCap.Round)
                drawLine(Color(0xFF8B5BE8), androidx.compose.ui.geometry.Offset(w * 0.30f, h * 0.50f), androidx.compose.ui.geometry.Offset(w * 0.62f, h * 0.50f), strokeWidth = 4f, cap = StrokeCap.Round)
                drawCircle(Color(0xFFFF8EB5), radius = w * 0.07f, center = androidx.compose.ui.geometry.Offset(w * 0.70f, h * 0.60f))
                drawCircle(Color(0xFF7BC96F), radius = w * 0.06f, center = androidx.compose.ui.geometry.Offset(w * 0.34f, h * 0.60f))
            }
            5 -> {
                drawRoundRect(Color(0xFF70D3C8), topLeft = androidx.compose.ui.geometry.Offset(w * 0.22f, h * 0.28f), size = androidx.compose.ui.geometry.Size(w * 0.56f, h * 0.42f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(18f, 18f))
                drawRoundRect(Color(0xFF2D9C8F), topLeft = androidx.compose.ui.geometry.Offset(w * 0.28f, h * 0.20f), size = androidx.compose.ui.geometry.Size(w * 0.44f, h * 0.16f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(12f, 12f))
                drawCircle(Color.White, radius = w * 0.055f, center = androidx.compose.ui.geometry.Offset(w * 0.40f, h * 0.46f))
                drawCircle(Color.White, radius = w * 0.055f, center = androidx.compose.ui.geometry.Offset(w * 0.60f, h * 0.46f))
                drawLine(Color.White, androidx.compose.ui.geometry.Offset(w * 0.42f, h * 0.62f), androidx.compose.ui.geometry.Offset(w * 0.58f, h * 0.62f), strokeWidth = 4f, cap = StrokeCap.Round)
            }
            6 -> {
                drawCircle(Color(0xFFFFC44D), radius = w * 0.22f, center = androidx.compose.ui.geometry.Offset(w * 0.42f, h * 0.42f))
                drawCircle(Color(0xFFFFE7A5), radius = w * 0.13f, center = androidx.compose.ui.geometry.Offset(w * 0.42f, h * 0.42f))
                drawLine(Color(0xFF8B5BE8), androidx.compose.ui.geometry.Offset(w * 0.56f, h * 0.58f), androidx.compose.ui.geometry.Offset(w * 0.76f, h * 0.76f), strokeWidth = 7f, cap = StrokeCap.Round)
                drawCircle(Color(0xFFEF5252), radius = w * 0.06f, center = androidx.compose.ui.geometry.Offset(w * 0.62f, h * 0.30f))
                drawCircle(Color(0xFF4BB7E8), radius = w * 0.055f, center = androidx.compose.ui.geometry.Offset(w * 0.24f, h * 0.54f))
            }
            7 -> {
                drawRoundRect(Color(0xFFFFD7A8), topLeft = androidx.compose.ui.geometry.Offset(w * 0.28f, h * 0.20f), size = androidx.compose.ui.geometry.Size(w * 0.44f, h * 0.46f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(20f, 20f))
                drawCircle(Color(0xFF8A4F2D), radius = w * 0.07f, center = androidx.compose.ui.geometry.Offset(w * 0.36f, h * 0.28f))
                drawCircle(Color(0xFF8A4F2D), radius = w * 0.07f, center = androidx.compose.ui.geometry.Offset(w * 0.64f, h * 0.28f))
                drawCircle(Color(0xFF3D2A1F), radius = w * 0.02f, center = androidx.compose.ui.geometry.Offset(w * 0.43f, h * 0.42f))
                drawCircle(Color(0xFF3D2A1F), radius = w * 0.02f, center = androidx.compose.ui.geometry.Offset(w * 0.57f, h * 0.42f))
                drawArc(Color(0xFF9E3E3E), startAngle = 20f, sweepAngle = 140f, useCenter = false, topLeft = androidx.compose.ui.geometry.Offset(w * 0.43f, h * 0.45f), size = androidx.compose.ui.geometry.Size(w * 0.14f, h * 0.09f), style = Stroke(width = 3f, cap = StrokeCap.Round))
                drawRoundRect(Color(0xFF8B5BE8), topLeft = androidx.compose.ui.geometry.Offset(w * 0.36f, h * 0.66f), size = androidx.compose.ui.geometry.Size(w * 0.28f, h * 0.14f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f, 10f))
            }
            8 -> {
                drawRoundRect(Color(0xFFFFE9A8), topLeft = androidx.compose.ui.geometry.Offset(w * 0.24f, h * 0.34f), size = androidx.compose.ui.geometry.Size(w * 0.52f, h * 0.34f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(18f, 18f))
                drawRoundRect(Color(0xFF8B5BE8), topLeft = androidx.compose.ui.geometry.Offset(w * 0.18f, h * 0.48f), size = androidx.compose.ui.geometry.Size(w * 0.64f, h * 0.16f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(16f, 16f))
                drawCircle(Color(0xFFFF8EB5), radius = w * 0.10f, center = androidx.compose.ui.geometry.Offset(w * 0.36f, h * 0.36f))
                drawCircle(Color(0xFF58B86F), radius = w * 0.08f, center = androidx.compose.ui.geometry.Offset(w * 0.50f, h * 0.30f))
                drawCircle(Color(0xFF4BB7E8), radius = w * 0.09f, center = androidx.compose.ui.geometry.Offset(w * 0.62f, h * 0.38f))
                drawLine(Color.White.copy(alpha = 0.8f), androidx.compose.ui.geometry.Offset(w * 0.32f, h * 0.57f), androidx.compose.ui.geometry.Offset(w * 0.68f, h * 0.57f), strokeWidth = 3f, cap = StrokeCap.Round)
            }
            9 -> {
                drawRoundRect(Color(0xFFFFF4D9), topLeft = androidx.compose.ui.geometry.Offset(w * 0.26f, h * 0.22f), size = androidx.compose.ui.geometry.Size(w * 0.48f, h * 0.42f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(14f, 14f))
                drawRoundRect(Color(0xFF7B4CE2), topLeft = androidx.compose.ui.geometry.Offset(w * 0.26f, h * 0.22f), size = androidx.compose.ui.geometry.Size(w * 0.22f, h * 0.42f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(14f, 14f))
                drawLine(Color(0xFFD7C7FF), androidx.compose.ui.geometry.Offset(w * 0.50f, h * 0.24f), androidx.compose.ui.geometry.Offset(w * 0.50f, h * 0.64f), strokeWidth = 3f, cap = StrokeCap.Round)
                drawCircle(Color(0xFFFFC44D), radius = w * 0.045f, center = androidx.compose.ui.geometry.Offset(w * 0.72f, h * 0.18f))
                drawCircle(Color(0xFFFF8EB5), radius = w * 0.035f, center = androidx.compose.ui.geometry.Offset(w * 0.19f, h * 0.32f))
                drawCircle(Color(0xFF58B86F), radius = w * 0.035f, center = androidx.compose.ui.geometry.Offset(w * 0.74f, h * 0.70f))
            }
            10 -> {
                drawOval(Color(0xFFE8DFFF), topLeft = androidx.compose.ui.geometry.Offset(w * 0.22f, h * 0.54f), size = androidx.compose.ui.geometry.Size(w * 0.56f, h * 0.20f))
                drawRoundRect(Color(0xFFFFC44D), topLeft = androidx.compose.ui.geometry.Offset(w * 0.30f, h * 0.34f), size = androidx.compose.ui.geometry.Size(w * 0.40f, h * 0.24f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(15f, 15f))
                drawLine(Color(0xFF8B5BE8), androidx.compose.ui.geometry.Offset(w * 0.66f, h * 0.28f), androidx.compose.ui.geometry.Offset(w * 0.82f, h * 0.16f), strokeWidth = 5f, cap = StrokeCap.Round)
                drawCircle(Color(0xFFFF8EB5), radius = w * 0.055f, center = androidx.compose.ui.geometry.Offset(w * 0.39f, h * 0.27f))
                drawCircle(Color(0xFF58B86F), radius = w * 0.055f, center = androidx.compose.ui.geometry.Offset(w * 0.52f, h * 0.25f))
                drawCircle(Color(0xFF4BB7E8), radius = w * 0.055f, center = androidx.compose.ui.geometry.Offset(w * 0.61f, h * 0.33f))
            }
            11 -> {
                drawRoundRect(Color(0xFFE9F8EE), topLeft = androidx.compose.ui.geometry.Offset(w * 0.24f, h * 0.25f), size = androidx.compose.ui.geometry.Size(w * 0.52f, h * 0.48f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(20f, 20f))
                drawRoundRect(Color(0xFF3FA467), topLeft = androidx.compose.ui.geometry.Offset(w * 0.34f, h * 0.36f), size = androidx.compose.ui.geometry.Size(w * 0.32f, h * 0.24f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(12f, 12f))
                drawLine(Color(0xFF3FA467), androidx.compose.ui.geometry.Offset(w * 0.42f, h * 0.28f), androidx.compose.ui.geometry.Offset(w * 0.42f, h * 0.18f), strokeWidth = 5f, cap = StrokeCap.Round)
                drawLine(Color(0xFF3FA467), androidx.compose.ui.geometry.Offset(w * 0.58f, h * 0.28f), androidx.compose.ui.geometry.Offset(w * 0.58f, h * 0.18f), strokeWidth = 5f, cap = StrokeCap.Round)
                drawCircle(Color.White, radius = w * 0.026f, center = androidx.compose.ui.geometry.Offset(w * 0.43f, h * 0.46f))
                drawCircle(Color.White, radius = w * 0.026f, center = androidx.compose.ui.geometry.Offset(w * 0.57f, h * 0.46f))
            }
            12 -> {
                drawCircle(Color(0xFFFFDDE9), radius = w * 0.22f, center = androidx.compose.ui.geometry.Offset(w * 0.50f, h * 0.42f))
                drawLine(Color(0xFFE76F9A), androidx.compose.ui.geometry.Offset(w * 0.50f, h * 0.34f), androidx.compose.ui.geometry.Offset(w * 0.50f, h * 0.62f), strokeWidth = 5f, cap = StrokeCap.Round)
                drawLine(Color(0xFFE76F9A), androidx.compose.ui.geometry.Offset(w * 0.39f, h * 0.45f), androidx.compose.ui.geometry.Offset(w * 0.61f, h * 0.45f), strokeWidth = 5f, cap = StrokeCap.Round)
                drawCircle(Color(0xFF8B5BE8), radius = w * 0.04f, center = androidx.compose.ui.geometry.Offset(w * 0.27f, h * 0.29f))
                drawCircle(Color(0xFFFFC44D), radius = w * 0.04f, center = androidx.compose.ui.geometry.Offset(w * 0.73f, h * 0.30f))
                drawCircle(Color(0xFF58B86F), radius = w * 0.035f, center = androidx.compose.ui.geometry.Offset(w * 0.70f, h * 0.67f))
            }
        }
    }
}

@Composable
private fun ActivitySproutIcon() {
    Canvas(modifier = Modifier.size(26.dp)) {
        val w = size.width
        val h = size.height
        drawLine(Color(0xFF3FA467), start = androidx.compose.ui.geometry.Offset(w * 0.5f, h * 0.82f), end = androidx.compose.ui.geometry.Offset(w * 0.5f, h * 0.34f), strokeWidth = 5f, cap = StrokeCap.Round)
        drawOval(Color(0xFF3FA467), topLeft = androidx.compose.ui.geometry.Offset(w * 0.18f, h * 0.38f), size = androidx.compose.ui.geometry.Size(w * 0.32f, h * 0.24f))
        drawOval(Color(0xFF58B86F), topLeft = androidx.compose.ui.geometry.Offset(w * 0.50f, h * 0.24f), size = androidx.compose.ui.geometry.Size(w * 0.34f, h * 0.25f))
        drawOval(Color(0xFF9ADCA7), topLeft = androidx.compose.ui.geometry.Offset(w * 0.38f, h * 0.04f), size = androidx.compose.ui.geometry.Size(w * 0.25f, h * 0.25f))
    }
}

@Composable
private fun CarouselDots(total: Int, selectedIndex: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(total.coerceAtLeast(1)) { index ->
            Box(
                modifier = Modifier
                    .size(if (index == selectedIndex.coerceIn(0, total.coerceAtLeast(1) - 1)) 8.dp else 7.dp)
                    .clip(CircleShape)
                    .background(if (index == selectedIndex.coerceIn(0, total.coerceAtLeast(1) - 1)) PurpleSoft else Color(0xFFD7D0DE))
            )
            if (index < total - 1) Spacer(Modifier.width(7.dp))
        }
    }
}

private fun activityCardColor(index: Int, selected: Boolean): Color {
    if (selected) return Color(0xFFFFF0BA)
    return when (index % 10) {
        0 -> Color(0xFFFFE39A)
        1 -> Color(0xFFE4F5E8)
        2 -> Color(0xFFE2F5FB)
        3 -> Color(0xFFEAF7EA)
        4 -> Color(0xFFFFF0D8)
        5 -> Color(0xFFE8F0FF)
        6 -> Color(0xFFFFE8F2)
        7 -> Color(0xFFF0E8FF)
        8 -> Color(0xFFFFEEDB)
        else -> Color(0xFFEAF7F6)
    }
}

private fun activityIllustrationType(activity: ActivityUi, index: Int): Int {
    val text = "${activity.title} ${activity.materials} ${activity.howToPlay} ${activity.brainBenefit}".lowercase()
    return when {
        text.contains("color") || text.contains("sort") || text.contains("colored") -> 0
        text.contains("kitchen") || text.contains("cook") || text.contains("spoon") || text.contains("bowl") -> 10
        text.contains("story") || text.contains("book") || text.contains("read") -> 9
        text.contains("role") || text.contains("store") || text.contains("shop") || text.contains("doctor") || text.contains("plush") -> 7
        text.contains("block") || text.contains("build") || text.contains("tower") || text.contains("bridge") -> 2
        text.contains("observe") || text.contains("walk") || text.contains("outside") || text.contains("window") -> 3
        text.contains("draw") || text.contains("paper") || text.contains("colors") -> 4
        text.contains("robot") -> 11
        text.contains("mission") -> 8
        text.contains("experiment") || text.contains("water") -> 5
        text.contains("emotion") || text.contains("breathe") || text.contains("pause") || text.contains("quiet") -> 6
        text.contains("mirror") || text.contains("face") || text.contains("sound") || text.contains("rattle") -> 12
        else -> index % 13
    }
}

@Composable
private fun BrainGrowthBadge() {
    Box(
        modifier = Modifier
            .size(82.dp)
            .clip(CircleShape)
            .background(PurpleVeryLight),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(58.dp)) {
            val w = size.width
            val h = size.height
            drawCircle(Color(0xFFFFCF59), radius = w * 0.14f, center = androidx.compose.ui.geometry.Offset(w * 0.78f, h * 0.18f))
            drawOval(
                color = Color(0xFFD8C7FF),
                topLeft = androidx.compose.ui.geometry.Offset(w * 0.08f, h * 0.65f),
                size = androidx.compose.ui.geometry.Size(w * 0.84f, h * 0.25f)
            )
            drawLine(
                color = Color(0xFF3FA467),
                start = androidx.compose.ui.geometry.Offset(w * 0.48f, h * 0.78f),
                end = androidx.compose.ui.geometry.Offset(w * 0.48f, h * 0.36f),
                strokeWidth = 7f,
                cap = StrokeCap.Round
            )
            drawCircle(Color(0xFF58B86F), radius = w * 0.13f, center = androidx.compose.ui.geometry.Offset(w * 0.36f, h * 0.52f))
            drawCircle(Color(0xFF58B86F), radius = w * 0.14f, center = androidx.compose.ui.geometry.Offset(w * 0.58f, h * 0.48f))
            drawCircle(Color(0xFF3FA467), radius = w * 0.12f, center = androidx.compose.ui.geometry.Offset(w * 0.47f, h * 0.33f))
        }
    }
}
private fun normalizeMood(mood: String): String {
    return when (mood) {
        "Happy" -> "Happy"
        "Tired" -> "Tired"
        "Agitated" -> "Agitated"
        "Bored" -> "Bored"
        "Overwhelmed" -> "Overwhelmed"
        else -> "Happy"
    }
}

private fun getDidYouKnowInsight(mood: String, stage: BrainStageUi, dailySeed: Int): String {
    val options = stage.didYouKnow.ifEmpty {
        listOf("Small daily interactions help the child build attention, language and emotional safety.")
    }
    return pickDaily(options, dailySeed + mood.length + stage.name.length)
}

private fun getOverwhelmedInsight(mood: String, stage: BrainStageUi, dailySeed: Int): String {
    val options = when (mood) {
        "Happy" -> listOf("Add a small challenge, but keep the activity playful.")
        "Tired" -> listOf("Use a slower rhythm and choose something familiar.")
        "Agitated" -> listOf("Start with movement, then move to a calmer activity.")
        "Bored" -> listOf("Offer simple materials and let the child choose the rule.")
        "Overwhelmed" -> listOf("Reduce stimulation, validate the feeling and offer one easy step.")
        else -> stage.overwhelmedSigns
    }
    return pickDaily(options, dailySeed + mood.length)
}

private fun getSupportTip(mood: String, stage: BrainStageUi, dailySeed: Int): String {
    val moodTips = when (mood) {
        "Happy" -> listOf("Extend the game with one simple question: what happens next?")
        "Tired" -> listOf("Choose a short, predictable activity and keep your voice calm.")
        "Agitated" -> listOf("Begin with controlled movement, then continue with a hands-on task.")
        "Bored" -> listOf("Offer three simple objects and let the child invent the first rule.")
        "Overwhelmed" -> listOf("Remove extra stimulation and return to comfort, safety and connection.")
        else -> emptyList()
    }
    return pickDaily(stage.dailySupportTips + moodTips, dailySeed + mood.length + 11)
}

private fun getMoodActivities(mood: String, stage: BrainStageUi, dailySeed: Int): List<ActivityUi> {
    val extra = when (mood) {
        "Happy" -> listOf(
            ActivityUi("Story mission", "12 minutes", "3 toys", "Choose three toys and create a short story together.", "Supports language, planning and creativity.")
        )
        "Tired" -> listOf(
            ActivityUi("Soft story time", "8 minutes", "book or plush toy", "Read slowly and let the child point to pictures.", "Supports calm attention and connection.")
        )
        "Agitated" -> listOf(
            ActivityUi("Move and stop", "6 minutes", "open space", "Move like animals, then freeze when the parent says stop.", "Supports self-control and body awareness.")
        )
        "Bored" -> listOf(
            ActivityUi("Mystery box", "10 minutes", "box and small objects", "Put objects in a box and let the child guess by touch.", "Supports curiosity and vocabulary.")
        )
        "Overwhelmed" -> listOf(
            ActivityUi("Hand breathing", "4 minutes", "parent hand", "Trace each finger slowly while breathing together.", "Supports emotional regulation and safety.")
        )
        else -> emptyList()
    }

    return rotateDaily(stage.activities + extra, dailySeed + mood.length + stage.name.length).take(8)
}

private fun benefitIcon(label: String): ImageVector {
    return when (label) {
        "Attention" -> Icons.Default.TouchApp
        "Language" -> Icons.Default.ChatBubbleOutline
        "Confidence" -> Icons.Default.Favorite
        "Independence" -> Icons.Default.CheckCircle
        "Creativity" -> Icons.Default.AutoAwesome
        "Regulation" -> Icons.Default.SelfImprovement
        else -> Icons.Default.StarOutline
    }
}
private fun benefitColor(label: String): Color {
    return when (label) {
        "Attention" -> Color(0xFFEAF6FF)
        "Language" -> Color(0xFFFFF1C9)
        "Confidence" -> Color(0xFFFFE8F2)
        "Independence" -> Color(0xFFEAF8EF)
        "Creativity" -> Color(0xFFF0E8FF)
        "Regulation" -> Color(0xFFFFEFE4)
        else -> Color(0xFFF5F5F5)
    }
}
@Composable
private fun ActivityPlanStepRow(number: Int, step: ActivityStepUi) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(PurpleSoft),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = number.toString(),
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(Modifier.width(12.dp))

            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(PurpleVeryLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(step.icon, contentDescription = null, tint = PurpleSoft, modifier = Modifier.size(26.dp))
            }

            Spacer(Modifier.width(14.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    text = step.title,
                    color = PurpleDark,
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = step.description,
                    color = TextMuted,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun BenefitChip(label: String) {
    Surface(
        shape = RoundedCornerShape(50.dp),
        color = Color.White,
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(PurpleVeryLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(benefitIcon(label), contentDescription = null, tint = benefitColor(label), modifier = Modifier.size(19.dp))
            }
            Spacer(Modifier.width(9.dp))
            Text(
                text = label,
                color = TextMuted,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
private fun ActivityOptionPill(activity: ActivityUi, selected: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.clickable { onClick() },
        shape = RoundedCornerShape(50.dp),
        color = if (selected) YellowSoft else Color.White,
        shadowElevation = if (selected) 3.dp else 1.dp
    ) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 9.dp)) {
            Text(
                text = activity.title,
                color = PurpleDark,
                fontWeight = FontWeight.ExtraBold,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = activity.duration,
                color = TextMuted,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

@Composable
private fun ActivityDetailsCard(activity: ActivityUi) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = activity.title,
                        color = PurpleDark,
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${activity.duration} - ${activity.materials}",
                        color = TextMuted,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50.dp),
                    color = YellowSoft
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Schedule, contentDescription = null, tint = Color(0xFFD69B14), modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = activity.duration.replace("minute", "min"),
                            color = Color(0xFFD69B14),
                            fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ActivityDetailImage(
                    activity = activity,
                    modifier = Modifier
                        .width(112.dp)
                        .height(168.dp)
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    activityStorySteps(activity).forEachIndexed { index, step ->
                        ActivityStepListItem(index = index, text = step)
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFFEFFAF2)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Spa, contentDescription = null, tint = Color(0xFF40B36A), modifier = Modifier.size(18.dp))
                    }

                    Spacer(Modifier.width(10.dp))

                    Column(Modifier.weight(1f)) {
                        Text(
                            text = "Parent tip",
                            color = Color(0xFF235B3A),
                            fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.labelLarge
                        )
                        Text(
                            text = activityParentTip(activity),
                            color = PurpleDark,
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ActivityDetailImage(activity: ActivityUi, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFF5EFE6)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val type = activityIllustrationType(activity, 0)

            drawCircle(Color.White.copy(alpha = 0.78f), radius = w * 0.46f, center = androidx.compose.ui.geometry.Offset(w * 0.42f, h * 0.26f))
            drawCircle(Color(0xFFFFE2B7).copy(alpha = 0.58f), radius = w * 0.40f, center = androidx.compose.ui.geometry.Offset(w * 0.74f, h * 0.72f))
            drawCircle(PurpleVeryLight.copy(alpha = 0.50f), radius = w * 0.18f, center = androidx.compose.ui.geometry.Offset(w * 0.22f, h * 0.76f))

            when (type) {
                0 -> {
                    val colors = listOf(Color(0xFFEF5252), Color(0xFFFFC44D), Color(0xFF3FA467), Color(0xFF4BB7E8))
                    colors.forEachIndexed { i, color ->
                        drawCircle(color, radius = w * 0.09f, center = androidx.compose.ui.geometry.Offset(w * 0.30f, h * (0.24f + i * 0.14f)))
                        drawRoundRect(color.copy(alpha = 0.18f), topLeft = androidx.compose.ui.geometry.Offset(w * 0.54f, h * (0.18f + i * 0.14f)), size = androidx.compose.ui.geometry.Size(w * 0.28f, h * 0.08f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(12f, 12f))
                    }
                    drawLine(PurpleSoft, androidx.compose.ui.geometry.Offset(w * 0.43f, h * 0.44f), androidx.compose.ui.geometry.Offset(w * 0.56f, h * 0.36f), strokeWidth = 4f, cap = StrokeCap.Round)
                }
                2 -> {
                    listOf(Color(0xFF8B5BE8), Color(0xFF4BB7E8), Color(0xFF7BC96F), Color(0xFFFFC44D)).forEachIndexed { i, color ->
                        drawRoundRect(color, topLeft = androidx.compose.ui.geometry.Offset(w * (0.18f + i * 0.04f), h * (0.70f - i * 0.13f)), size = androidx.compose.ui.geometry.Size(w * (0.64f - i * 0.08f), h * 0.10f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(18f, 18f))
                    }
                    drawCircle(Color(0xFFEF5252), radius = w * 0.07f, center = androidx.compose.ui.geometry.Offset(w * 0.50f, h * 0.22f))
                }
                3 -> {
                    drawCircle(Color(0xFF9DE4D5), radius = w * 0.22f, center = androidx.compose.ui.geometry.Offset(w * 0.44f, h * 0.40f), style = Stroke(width = 8f))
                    drawLine(Color(0xFF2D9C8F), androidx.compose.ui.geometry.Offset(w * 0.58f, h * 0.55f), androidx.compose.ui.geometry.Offset(w * 0.78f, h * 0.72f), strokeWidth = 8f, cap = StrokeCap.Round)
                    drawCircle(Color(0xFFFFC44D), radius = w * 0.055f, center = androidx.compose.ui.geometry.Offset(w * 0.24f, h * 0.23f))
                    drawCircle(Color(0xFF8B5BE8), radius = w * 0.045f, center = androidx.compose.ui.geometry.Offset(w * 0.73f, h * 0.25f))
                }
                7, 9 -> {
                    drawCircle(Color(0xFFB8793D), radius = w * 0.24f, center = androidx.compose.ui.geometry.Offset(w * 0.50f, h * 0.42f))
                    drawCircle(Color(0xFF8D5B2E), radius = w * 0.08f, center = androidx.compose.ui.geometry.Offset(w * 0.35f, h * 0.28f))
                    drawCircle(Color(0xFF8D5B2E), radius = w * 0.08f, center = androidx.compose.ui.geometry.Offset(w * 0.65f, h * 0.28f))
                    drawCircle(Color(0xFFFFD7A8), radius = w * 0.12f, center = androidx.compose.ui.geometry.Offset(w * 0.50f, h * 0.44f))
                    drawRoundRect(PurpleSoft, topLeft = androidx.compose.ui.geometry.Offset(w * 0.34f, h * 0.66f), size = androidx.compose.ui.geometry.Size(w * 0.32f, h * 0.15f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(12f, 12f))
                }
                else -> {
                    drawRoundRect(Color(0xFFEAF7F6), topLeft = androidx.compose.ui.geometry.Offset(w * 0.18f, h * 0.28f), size = androidx.compose.ui.geometry.Size(w * 0.64f, h * 0.42f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(20f, 20f))
                    drawCircle(PurpleSoft, radius = w * 0.07f, center = androidx.compose.ui.geometry.Offset(w * 0.36f, h * 0.48f))
                    drawCircle(Color(0xFFFFC44D), radius = w * 0.07f, center = androidx.compose.ui.geometry.Offset(w * 0.50f, h * 0.42f))
                    drawCircle(Color(0xFF40B36A), radius = w * 0.07f, center = androidx.compose.ui.geometry.Offset(w * 0.64f, h * 0.52f))
                }
            }
        }
    }
}

@Composable
private fun ActivityStepListItem(index: Int, text: String) {
    val accent = when (index % 4) {
        0 -> Color(0xFF40B36A)
        1 -> Color(0xFF4D9DEB)
        2 -> Color(0xFFF0B429)
        else -> Color(0xFFE85F97)
    }
    val background = accent.copy(alpha = 0.13f)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 36.dp),
        shape = RoundedCornerShape(12.dp),
        color = background
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(21.dp)
                    .clip(CircleShape)
                    .background(accent),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${index + 1}",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelSmall
                )
            }

            Spacer(Modifier.width(9.dp))

            Text(
                text = text,
                color = PurpleDark,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

        }
    }
}

@Composable
private fun ActivityStoryTimeline(activity: ActivityUi) {
    val steps = activityStorySteps(activity)

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        steps.forEachIndexed { index, step ->
            ActivityStoryStepCard(
                modifier = Modifier.weight(1f),
                activity = activity,
                step = step,
                index = index
            )
            if (index < steps.lastIndex) {
                Box(
                    modifier = Modifier
                        .width(18.dp)
                        .padding(top = 42.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(PurpleSoft)
                    )
                }
            }
        }
    }
}

@Composable
private fun ActivityStoryStepCard(
    modifier: Modifier = Modifier,
    activity: ActivityUi,
    step: String,
    index: Int
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box {
            Surface(
                modifier = Modifier.size(64.dp),
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFFF7F2FF)
            ) {
                ActivityStoryIcon(activity = activity, index = index)
            }
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(x = (-4).dp, y = (-8).dp)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF40B36A)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${index + 1}",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        Text(
            text = step,
            color = PurpleDark,
            fontWeight = FontWeight.ExtraBold,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ActivityStoryIcon(activity: ActivityUi, index: Int) {
    val illustration = (activityIllustrationType(activity, index) + index) % 13
    Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
        val w = size.width
        val h = size.height
        when (index) {
            0 -> {
                drawRoundRect(Color(0xFF7DD7F0), topLeft = androidx.compose.ui.geometry.Offset(w * 0.14f, h * 0.30f), size = androidx.compose.ui.geometry.Size(w * 0.72f, h * 0.48f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f, 10f))
                drawRoundRect(Color.White, topLeft = androidx.compose.ui.geometry.Offset(w * 0.30f, h * 0.18f), size = androidx.compose.ui.geometry.Size(w * 0.40f, h * 0.18f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f, 8f))
                drawLine(Color(0xFFE85072), androidx.compose.ui.geometry.Offset(w * 0.50f, h * 0.43f), androidx.compose.ui.geometry.Offset(w * 0.50f, h * 0.65f), strokeWidth = 7f, cap = StrokeCap.Round)
                drawLine(Color(0xFFE85072), androidx.compose.ui.geometry.Offset(w * 0.39f, h * 0.54f), androidx.compose.ui.geometry.Offset(w * 0.61f, h * 0.54f), strokeWidth = 7f, cap = StrokeCap.Round)
            }
            1 -> {
                drawCircle(Color(0xFFB8793D), radius = w * 0.26f, center = androidx.compose.ui.geometry.Offset(w * 0.50f, h * 0.48f))
                drawCircle(Color(0xFF8D5B2E), radius = w * 0.09f, center = androidx.compose.ui.geometry.Offset(w * 0.34f, h * 0.28f))
                drawCircle(Color(0xFF8D5B2E), radius = w * 0.09f, center = androidx.compose.ui.geometry.Offset(w * 0.66f, h * 0.28f))
                drawCircle(Color(0xFFFFD7A8), radius = w * 0.13f, center = androidx.compose.ui.geometry.Offset(w * 0.50f, h * 0.50f))
                drawCircle(Color(0xFF3D2A1F), radius = w * 0.025f, center = androidx.compose.ui.geometry.Offset(w * 0.44f, h * 0.44f))
                drawCircle(Color(0xFF3D2A1F), radius = w * 0.025f, center = androidx.compose.ui.geometry.Offset(w * 0.56f, h * 0.44f))
            }
            2 -> {
                drawRoundRect(Color(0xFF8B5BE8), topLeft = androidx.compose.ui.geometry.Offset(w * 0.26f, h * 0.18f), size = androidx.compose.ui.geometry.Size(w * 0.48f, h * 0.58f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(12f, 12f))
                drawRoundRect(Color(0xFF69BFE8), topLeft = androidx.compose.ui.geometry.Offset(w * 0.34f, h * 0.10f), size = androidx.compose.ui.geometry.Size(w * 0.32f, h * 0.16f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f, 8f))
                drawCircle(Color(0xFFFF9B6A), radius = w * 0.10f, center = androidx.compose.ui.geometry.Offset(w * 0.50f, h * 0.48f))
            }
            else -> {
                val path = Path().apply {
                    moveTo(w * 0.50f, h * 0.80f)
                    cubicTo(w * 0.10f, h * 0.54f, w * 0.18f, h * 0.18f, w * 0.50f, h * 0.30f)
                    cubicTo(w * 0.82f, h * 0.18f, w * 0.90f, h * 0.54f, w * 0.50f, h * 0.80f)
                }
                drawPath(path, Color(0xFFE85F97))
            }
        }
    }
}

@Composable
private fun ActivityExampleBoard(activity: ActivityUi) {
    val illustration = activityIllustrationType(activity, 0)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(142.dp),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFFCFAFF),
        shadowElevation = 1.dp
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
            val w = size.width
            val h = size.height
            when (illustration) {
                0 -> {
                    val colors = listOf(Color(0xFFEF5252), Color(0xFFFFC44D), Color(0xFF3FA467), Color(0xFF4BB7E8))
                    drawRoundRect(Color.White, topLeft = androidx.compose.ui.geometry.Offset(w * 0.02f, h * 0.08f), size = androidx.compose.ui.geometry.Size(w * 0.22f, h * 0.78f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(12f, 12f))
                    colors.forEachIndexed { i, color ->
                        drawCircle(color, radius = w * 0.035f, center = androidx.compose.ui.geometry.Offset(w * 0.13f, h * (0.20f + i * 0.16f)))
                    }
                    drawLine(Color(0xFFB6ADC8), androidx.compose.ui.geometry.Offset(w * 0.28f, h * 0.45f), androidx.compose.ui.geometry.Offset(w * 0.36f, h * 0.45f), strokeWidth = 3f, cap = StrokeCap.Round)
                    drawLine(Color(0xFFB6ADC8), androidx.compose.ui.geometry.Offset(w * 0.36f, h * 0.45f), androidx.compose.ui.geometry.Offset(w * 0.33f, h * 0.41f), strokeWidth = 3f, cap = StrokeCap.Round)
                    drawLine(Color(0xFFB6ADC8), androidx.compose.ui.geometry.Offset(w * 0.36f, h * 0.45f), androidx.compose.ui.geometry.Offset(w * 0.33f, h * 0.49f), strokeWidth = 3f, cap = StrokeCap.Round)
                    colors.forEachIndexed { i, color ->
                        drawRoundRect(Color(0xFFF4F0FF), topLeft = androidx.compose.ui.geometry.Offset(w * (0.43f + i * 0.13f), h * 0.58f), size = androidx.compose.ui.geometry.Size(w * 0.10f, h * 0.16f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f, 8f))
                        drawCircle(color, radius = w * 0.028f, center = androidx.compose.ui.geometry.Offset(w * (0.48f + i * 0.13f), h * 0.40f))
                    }
                    drawRoundRect(Color(0xFF8B5BE8), topLeft = androidx.compose.ui.geometry.Offset(w * 0.80f, h * 0.56f), size = androidx.compose.ui.geometry.Size(w * 0.14f, h * 0.20f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f, 8f), style = Stroke(width = 4f))
                }
                2 -> {
                    val blockColors = listOf(Color(0xFF8B5BE8), Color(0xFF4BB7E8), Color(0xFF7BC96F), Color(0xFFFFC44D), Color(0xFFEF5252))
                    blockColors.forEachIndexed { i, color ->
                        drawRoundRect(color, topLeft = androidx.compose.ui.geometry.Offset(w * (0.18f + i * 0.055f), h * (0.72f - i * 0.12f)), size = androidx.compose.ui.geometry.Size(w * (0.62f - i * 0.10f), h * 0.11f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(14f, 14f))
                    }
                    drawLine(Color(0xFFB6ADC8), androidx.compose.ui.geometry.Offset(w * 0.16f, h * 0.84f), androidx.compose.ui.geometry.Offset(w * 0.84f, h * 0.84f), strokeWidth = 3f, cap = StrokeCap.Round)
                }
                3 -> {
                    drawCircle(Color(0xFF9DE4D5), radius = w * 0.12f, center = androidx.compose.ui.geometry.Offset(w * 0.25f, h * 0.42f), style = Stroke(width = 8f))
                    drawLine(Color(0xFF2D9C8F), androidx.compose.ui.geometry.Offset(w * 0.33f, h * 0.55f), androidx.compose.ui.geometry.Offset(w * 0.48f, h * 0.72f), strokeWidth = 8f, cap = StrokeCap.Round)
                    drawRoundRect(Color(0xFFEAF7EA), topLeft = androidx.compose.ui.geometry.Offset(w * 0.56f, h * 0.22f), size = androidx.compose.ui.geometry.Size(w * 0.28f, h * 0.42f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(16f, 16f))
                    drawCircle(Color(0xFF58B86F), radius = w * 0.035f, center = androidx.compose.ui.geometry.Offset(w * 0.64f, h * 0.36f))
                    drawCircle(Color(0xFFFFC44D), radius = w * 0.035f, center = androidx.compose.ui.geometry.Offset(w * 0.76f, h * 0.48f))
                }
                9 -> {
                    drawRoundRect(Color(0xFFFFF4D9), topLeft = androidx.compose.ui.geometry.Offset(w * 0.20f, h * 0.20f), size = androidx.compose.ui.geometry.Size(w * 0.58f, h * 0.46f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(14f, 14f))
                    drawRoundRect(Color(0xFF8B5BE8), topLeft = androidx.compose.ui.geometry.Offset(w * 0.20f, h * 0.20f), size = androidx.compose.ui.geometry.Size(w * 0.28f, h * 0.46f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(14f, 14f))
                    drawLine(Color(0xFFD7C7FF), androidx.compose.ui.geometry.Offset(w * 0.49f, h * 0.22f), androidx.compose.ui.geometry.Offset(w * 0.49f, h * 0.66f), strokeWidth = 3f)
                    drawCircle(Color(0xFFFFC44D), radius = w * 0.04f, center = androidx.compose.ui.geometry.Offset(w * 0.72f, h * 0.18f))
                    drawCircle(Color(0xFFFF8EB5), radius = w * 0.035f, center = androidx.compose.ui.geometry.Offset(w * 0.22f, h * 0.75f))
                }
                10 -> {
                    drawOval(Color(0xFFE8DFFF), topLeft = androidx.compose.ui.geometry.Offset(w * 0.24f, h * 0.55f), size = androidx.compose.ui.geometry.Size(w * 0.52f, h * 0.18f))
                    drawRoundRect(Color(0xFFFFC44D), topLeft = androidx.compose.ui.geometry.Offset(w * 0.34f, h * 0.34f), size = androidx.compose.ui.geometry.Size(w * 0.32f, h * 0.22f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(14f, 14f))
                    drawLine(Color(0xFF8B5BE8), androidx.compose.ui.geometry.Offset(w * 0.63f, h * 0.30f), androidx.compose.ui.geometry.Offset(w * 0.76f, h * 0.18f), strokeWidth = 5f, cap = StrokeCap.Round)
                    listOf(Color(0xFFFF8EB5), Color(0xFF58B86F), Color(0xFF4BB7E8)).forEachIndexed { i, color ->
                        drawCircle(color, radius = w * 0.04f, center = androidx.compose.ui.geometry.Offset(w * (0.40f + i * 0.09f), h * (0.27f + i * 0.02f)))
                    }
                    drawRoundRect(Color(0xFFEAF7EA), topLeft = androidx.compose.ui.geometry.Offset(w * 0.12f, h * 0.28f), size = androidx.compose.ui.geometry.Size(w * 0.14f, h * 0.36f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(12f, 12f))
                }
                else -> {
                    drawRoundRect(Color(0xFFEAF6FF), topLeft = androidx.compose.ui.geometry.Offset(w * 0.16f, h * 0.20f), size = androidx.compose.ui.geometry.Size(w * 0.68f, h * 0.48f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(18f, 18f))
                    drawCircle(Color(0xFF8B5BE8), radius = w * 0.06f, center = androidx.compose.ui.geometry.Offset(w * 0.34f, h * 0.40f))
                    drawCircle(Color(0xFFFFC44D), radius = w * 0.06f, center = androidx.compose.ui.geometry.Offset(w * 0.50f, h * 0.40f))
                    drawCircle(Color(0xFF58B86F), radius = w * 0.06f, center = androidx.compose.ui.geometry.Offset(w * 0.66f, h * 0.40f))
                }
            }
        }
    }
}



private fun activityStorySteps(activity: ActivityUi): List<String> {
    val text = "${activity.title} ${activity.materials} ${activity.howToPlay}".lowercase()
    return when {
        text.contains("doctor") || text.contains("plush") || text.contains("teddy") -> listOf("Prepare the kit", "Check the plush", "Pretend treatment", "Praise and hug")
        text.contains("sort") || text.contains("color") -> listOf("Choose colors", "Place the object", "Match the group", "Name the win")
        text.contains("build") || text.contains("block") || text.contains("tower") || text.contains("bridge") -> listOf("Choose the base", "Add a piece", "Test the build", "Change strategy")
        text.contains("story") || text.contains("role") -> listOf("Pick a character", "Name the problem", "Find a solution", "Tell the ending")
        text.contains("observe") || text.contains("walk") -> listOf("Look for a clue", "Notice details", "Ask a question", "Share discovery")
        text.contains("experiment") || text.contains("water") -> listOf("Predict", "Test it", "Observe change", "Explain briefly")
        text.contains("emotion") || text.contains("breathe") -> listOf("Name the feeling", "Breathe slowly", "Choose support", "Return to calm")
        else -> listOf("Prepare the game", "Choose first step", "Follow the rule", "Praise strategy")
    }
}


private fun activityParentTip(activity: ActivityUi): String {
    val text = "${activity.title} ${activity.brainBenefit}".lowercase()
    return when {
        text.contains("doctor") || text.contains("plush") || text.contains("teddy") -> "Follow the child's lead and encourage them to express what the plush might feel."
        text.contains("sort") || text.contains("color") -> "Praise the strategy, not only the correct answer: you noticed the color and chose a group."
        text.contains("build") || text.contains("block") || text.contains("bridge") -> "Ask what they would change next time; this builds planning without pressure."
        text.contains("story") || text.contains("role") -> "Let the child lead the story, then add one short question."
        text.contains("observe") || text.contains("walk") -> "Slow down and describe what the child notices before adding your own idea."
        text.contains("experiment") || text.contains("water") -> "Welcome wrong predictions; what matters is observing and explaining what changed."
        text.contains("emotion") || text.contains("breathe") -> "Name the feeling calmly and keep the activity short, without aiming for a perfect result."
        else -> "Keep it simple: observe, follow the child's initiative, and praise the effort."
    }
}

@Composable
private fun KnowledgeStudiesCard(dailySeed: Int) {
    val studies = remember { researchStudies() }
    val categories = remember { listOf("All", "Development", "Relationships", "Communication", "Health", "Behavior") }
    var selectedCategory by remember(dailySeed) { mutableStateOf("All") }
    val filteredStudies = remember(studies, selectedCategory) {
        if (selectedCategory == "All") studies else studies.filter { studyCategory(it) == selectedCategory }
    }
    var expanded by remember(selectedCategory) { mutableStateOf(false) }
    val visibleStudies = if (expanded) filteredStudies else filteredStudies.take(3)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Knowledge & studies",
                        color = PurpleDark,
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Verified information for your child's wellbeing",
                        color = TextMuted,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                categories.forEach { category ->
                    val selected = category == selectedCategory
                    Surface(
                        modifier = Modifier.clickable { selectedCategory = category },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) PurpleSoft else Color.White,
                        shadowElevation = if (selected) 2.dp else 0.dp,
                        border = androidx.compose.foundation.BorderStroke(1.dp, if (selected) PurpleSoft else Color(0xFFE7DFEF))
                    ) {
                        Text(
                            text = category,
                            color = if (selected) Color.White else PurpleDark,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            Column {
                visibleStudies.forEachIndexed { index, study ->
                    StudyTimelineRow(
                        study = study,
                        isFirst = index == 0,
                        isLast = index == visibleStudies.lastIndex
                    )
                    if (index < visibleStudies.lastIndex) Spacer(Modifier.height(6.dp))
                }
            }

            if (filteredStudies.size > 3) {
                Spacer(Modifier.height(10.dp))
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { expanded = !expanded },
                    shape = RoundedCornerShape(16.dp),
                    color = PurpleVeryLight
                ) {
                    Text(
                        text = if (expanded) "Show fewer studies" else "See all studies",
                        color = PurpleSoft,
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(vertical = 11.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun StudyTimelineRow(study: StudyUi, isFirst: Boolean, isLast: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .width(38.dp)
                .heightIn(min = 82.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val centerX = size.width / 2f
                val startY = if (isFirst) size.height * 0.22f else 0f
                val endY = if (isLast) size.height * 0.22f else size.height
                drawLine(
                    color = Color(0xFFD8CEE9),
                    start = androidx.compose.ui.geometry.Offset(centerX, startY),
                    end = androidx.compose.ui.geometry.Offset(centerX, endY),
                    strokeWidth = 2f,
                    cap = StrokeCap.Round
                )
            }

            StudyTimelineBadge(study = study)
        }

        StudyTimelineCard(
            modifier = Modifier.weight(1f),
            study = study
        )
    }
}

@Composable
private fun StudyTimelineBadge(study: StudyUi) {
    val accent = studyAccent(study)

    Surface(
        modifier = Modifier
            .padding(top = 12.dp)
            .size(32.dp),
        shape = CircleShape,
        color = accent.copy(alpha = 0.12f),
        border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = studyIcon(study),
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(17.dp)
            )
        }
    }
}

@Composable
private fun StudyTimelineCard(modifier: Modifier = Modifier, study: StudyUi) {
    val uriHandler = LocalUriHandler.current
    val accent = studyAccent(study)

    Card(
        modifier = modifier
            .heightIn(min = 82.dp)
            .clickable { uriHandler.openUri(study.linkUrl) },
        shape = RoundedCornerShape(15.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = 0.20f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = study.tag,
                    color = accent,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelSmall
                )

                Spacer(Modifier.height(3.dp))

                Text(
                    text = study.text,
                    color = PurpleDark,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(3.dp))

                Text(
                    text = "\"${study.quote}\"",
                    color = PurpleDark,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(3.dp))

                Text(
                    text = "${study.source} - ${study.linkLabel}",
                    color = TextMuted,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

        }
    }
}

private fun studyCategory(study: StudyUi): String {
    val text = "${study.tag} ${study.source} ${study.text}".lowercase()
    return when {
        text.contains("cdc") || text.contains("milestones") -> "Development"
        text.contains("harvard") || text.contains("zero to three") -> "Relationships"
        text.contains("aap") || text.contains("reading") || text.contains("language") -> "Communication"
        text.contains("unicef") || text.contains("who") || text.contains("health") -> "Health"
        text.contains("naeyc") || text.contains("play") -> "Behavior"
        else -> "Development"
    }
}

private fun studyAccent(study: StudyUi): Color {
    return when (studyCategory(study)) {
        "Development" -> Color(0xFF40B36A)
        "Relationships" -> PurpleSoft
        "Communication" -> Color(0xFF4D8DF7)
        "Health" -> Color(0xFFF3A72A)
        "Behavior" -> Color(0xFFE85F97)
        else -> PurpleSoft
    }
}

private fun studyIcon(study: StudyUi): ImageVector {
    return when (studyCategory(study)) {
        "Development" -> Icons.Default.LocalFlorist
        "Relationships" -> Icons.Default.Favorite
        "Communication" -> Icons.Default.ChatBubbleOutline
        "Health" -> Icons.Default.Spa
        "Behavior" -> Icons.Default.PersonOutline
        else -> Icons.Default.StarOutline
    }
}


@Composable
private fun StudyMiniCard(modifier: Modifier = Modifier, study: StudyUi) {
    val uriHandler = LocalUriHandler.current

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { uriHandler.openUri(study.linkUrl) },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = study.background)
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(50.dp),
                    color = Color.White.copy(alpha = 0.72f)
                ) {
                    Text(
                        text = study.tag,
                        color = PurpleSoft,
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
                Spacer(Modifier.weight(1f))
                Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, tint = PurpleSoft, modifier = Modifier.size(18.dp))
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = study.text,
                color = PurpleDark,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "„${study.quote}”",
                color = PurpleDark,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "${study.source} • ${study.linkLabel}",
                color = TextMuted,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun FinalSupportCard(childName: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = PurpleVeryLight)
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = PurpleSoft,
                modifier = Modifier.size(32.dp)
            )

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Grow side by side with $childName",
                    color = PurpleDark,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "You do not need to do everything perfectly. Observe, adjust, and offer steady safety.",
                    color = TextMuted,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Icon(Icons.Default.Favorite, contentDescription = null, tint = PurpleSoft)
        }
    }
}

private fun stageIndexForAge(ageYears: Int): Int {
    return when {
        ageYears <= 0 -> 0
        ageYears in 1..2 -> 1
        ageYears in 3..4 -> 2
        else -> 3
    }
}

private fun getMoodInsight(mood: String, stage: BrainStageUi, dailySeed: Int): String {
    val options = when (mood) {
        "Happy" -> listOf(
            "When your child is connected and curious, learning flows more easily. Follow their lead and add one small challenge.",
            "A good mood is perfect for a tiny stretch: build higher, tell more, or try one new rule.",
            "Positive energy helps the brain practice language, memory, and flexibility through play."
        )
        "Tired" -> listOf(
            "When a child is tired, the brain has less energy for self-control. Lower demands and keep the routine familiar.",
            "Tiredness can look like opposition. Try a shorter task, a lower voice, and more predictability.",
            "If sensitivity rises, skip new activities and choose something familiar: a story, song, or simple puzzle."
        )
        "Agitated" -> listOf(
            "Agitation can mean too much stimulation. In the ${stage.name} stage, regulation still needs adult support.",
            "When the body is busy, begin with controlled movement: pushing pillows, slow steps, or breathing together.",
            "Agitation rarely needs long explanations. It often needs less noise and one calm limit."
        )
        "Bored" -> listOf(
            "Boredom can start creativity. Offer simple materials and let the child invent the first rule.",
            "Before jumping to a screen, ask: what could we build with three objects?",
            "Healthy boredom gives initiative room to grow. Stay close, but do not solve the play too quickly."
        )
        "Overwhelmed" -> listOf(
            "When your child seems overwhelmed, learning needs to wait. Simplify the environment and return to connection.",
            "If you see a freeze, reduce the task to the first step. One small success helps the brain rejoin.",
            "Overwhelm calms more easily through safety than logic: gentle tone, space, and a short routine."
        )
        else -> listOf("Every state points to a need. Gentle observation helps the parent respond with empathy.")
    }

    return pickDaily(options, dailySeed + mood.length + stage.name.length)
}

private fun getDidYouKnowInsightLegacy(mood: String, stage: BrainStageUi, dailySeed: Int): String {
    val options = when (mood) {
        "Happy" -> listOf(
            "Joy supports memory: a playful moment can help new words, rules, and steps stick.",
            "When children feel connected, they explore more confidently.",
            "A good mood is a strong time to add one small challenge."
        )
        "Tired" -> listOf(
            "Tiredness reduces self-control before it reduces the wish to cooperate.",
            "A tired child may seem resistant while actually needing shorter tasks.",
            "Familiar routines help the tired brain spend less energy."
        )
        "Agitated" -> listOf(
            "Guided movement helps the body organize before conversation.",
            "Agitation can be a sign that the environment has too many inputs at once.",
            "Agitated children often hear limits better when adults use fewer words."
        )
        "Bored" -> listOf(
            "Gentle boredom can launch creative play when simple materials are available.",
            "When the child does not receive the solution immediately, initiative gets practice.",
            "Short questions can turn boredom into an exploration mission."
        )
        "Overwhelmed" -> listOf(
            "When a child is overwhelmed, safety comes before learning.",
            "A stressed brain returns more easily through connection than through long explanations.",
            "One clear request can be enough when there is too much to process."
        )
        else -> stage.didYouKnow
    }
    return pickDaily(options, dailySeed + mood.hashCode().absoluteSeed())
}

private fun getOverwhelmedInsightLegacy(mood: String, stage: BrainStageUi, dailySeed: Int): String {
    val options = when (mood) {
        "Happy" -> listOf(
            "If energy climbs too high, keep the play joyful but add a short pause.",
            "If laughter turns chaotic, add one simple rule: take turns or slow down.",
            "If the child rushes, turn the play into a mission with a beginning and an ending."
        )
        "Tired" -> listOf(
            "If refusal appears, shorten the activity and return to routine.",
            "If irritation rises quickly, reduce the request to one step.",
            "If the child clings, choose quiet connection before challenges."
        )
        "Agitated" -> listOf(
            "If attention jumps from one thing to another, begin with slow movement and safe pressure.",
            "If the voice gets louder, lower your rhythm: fewer words and one clear limit.",
            "If the body needs movement, offer a body mission before table play."
        )
        "Bored" -> listOf(
            "If the child asks for constant stimulation, offer three objects and one short mission.",
            "If nothing feels interesting, let the child choose the game rule.",
            "If a screen is requested, offer a two-minute challenge without pressure."
        )
        "Overwhelmed" -> listOf(
            "If the child shuts down, reduce the demand to the first step and validate the feeling.",
            "If tears or avoidance appear, remove extra stimulation and return to safety.",
            "If every option gets a no, pause negotiation and offer a predictable break."
        )
        else -> stage.overwhelmedSigns
    }
    return pickDaily(options, dailySeed + mood.hashCode().absoluteSeed() + stage.name.length)
}

private fun getSupportTipLegacy(mood: String, stage: BrainStageUi, dailySeed: Int): String {
    val moodTips = when (mood) {
        "Happy" -> listOf(
            "Extend the play with one question: what happens next?",
            "Add a tiny challenge, then praise the child's strategy."
        )
        "Tired" -> listOf(
            "Choose a familiar, short, predictable activity.",
            "Use short sentences and offer help before frustration appears."
        )
        "Agitated" -> listOf(
            "Begin with slow controlled movement, then move to a story or hands-on play.",
            "Offer one calm limit and one safe way to use energy."
        )
        "Bored" -> listOf(
            "Put out simple materials and let the child invent the rule.",
            "Turn a routine into a mission with a beginning, middle, and end."
        )
        "Overwhelmed" -> listOf(
            "Remove extra stimulation and return to contact, water, breathing, and safety.",
            "Choose gentle sensory play with no right or wrong result."
        )
        else -> emptyList()
    }
    return pickDaily(stage.dailySupportTips + moodTips, dailySeed + mood.hashCode().absoluteSeed() + 11)
}

private fun getMoodActivitiesLegacy(mood: String, stage: BrainStageUi, dailySeed: Int): List<ActivityUi> {
    val extra = when (mood) {
        "Happy" -> listOf(
            ActivityUi("Story mission", "12 minutes", "3 toys", "Choose three toys and build a story where the child decides the problem and the ending.", "Supports language, planning, and flexibility."),
            ActivityUi("Build with a rule", "15 minutes", "blocks or boxes", "The child chooses what to build, then you add one simple rule: taller, wider, or with a bridge.", "Trains problem solving and attention.")
        )
        "Tired" -> listOf(
            ActivityUi("Low-voice story", "8 minutes", "one book", "Read slowly and pause at pictures. Let the child point to what they notice, without many questions.", "Supports regulation, connection, and language at a gentle pace."),
            ActivityUi("Quiet basket", "7 minutes", "2-3 soft objects", "Choose soft objects, describe them, and sort them by small, big, or fluffy.", "Supports attention and sensory processing without pressure.")
        )
        "Agitated" -> listOf(
            ActivityUi("Slow robot", "6 minutes", "open space", "Walk through the room like robots, with big steps and stop signals.", "Organizes movement, self-control, and listening."),
            ActivityUi("Push the cloud", "5 minutes", "pillow", "The child pushes a large pillow to a point, then stops and breathes with you.", "Helps the body release energy safely.")
        )
        "Bored" -> listOf(
            ActivityUi("Three-object invention", "10 minutes", "3 home objects", "The child chooses three objects and invents a funny use for each one.", "Starts creativity, language, and flexible thinking."),
            ActivityUi("Color detective", "9 minutes", "colored objects", "Look for objects of one color, then let the child change the rule.", "Supports classification, attention, and autonomy.")
        )
        "Overwhelmed" -> listOf(
            ActivityUi("Hand breathing", "4 minutes", "parent hand", "Trace each finger with slow breathing: breathe in going up, breathe out going down.", "Supports emotional regulation and connection."),
            ActivityUi("Pause box", "6 minutes", "box, soft object", "Place a calming object in a box and say what the body needs right now.", "Helps the child name needs and return to safety.")
        )
        else -> emptyList()
    }
    return rotateDaily(stage.activities + extra, dailySeed + mood.length + stage.name.length).take(8)
}

private fun milestoneCardsFor(items: List<String>): List<MilestoneCardUi> {
    val backgrounds = listOf(
        Color(0xFFF0E8FF),
        Color(0xFFFFF3D7),
        Color(0xFFEAF7F6),
        Color(0xFFFFE8F2),
        Color(0xFFEAF6FF),
        Color(0xFFF4FBEA)
    )
    val tints = listOf(
        PurpleSoft,
        Color(0xFFF0B429),
        Color(0xFF2D9C8F),
        Color(0xFFE76F9A),
        Color(0xFF6D7EDC),
        Color(0xFF3FA467)
    )
    val icons = listOf(
        Icons.Default.ChatBubbleOutline,
        Icons.Default.PersonOutline,
        Icons.Default.Masks,
        Icons.Default.LocalFlorist,
        Icons.Default.MenuBook,
        Icons.Default.TouchApp
    )

    return items.mapIndexed { index, item ->
        MilestoneCardUi(
            title = item,
            icon = icons[index % icons.size],
            background = backgrounds[index % backgrounds.size],
            tint = tints[index % tints.size]
        )
    }
}

private fun responsibilityIcon(index: Int): ImageVector {
    return when (index % 3) {
        0 -> Icons.Default.CheckCircle
        1 -> Icons.Default.Extension
        else -> Icons.Default.TouchApp
    }
}

private fun responsibilityCardColor(index: Int): Color {
    return when (index % 3) {
        0 -> Color(0xFFEAF8EF)
        1 -> Color(0xFFEAF7F6)
        else -> Color(0xFFF2F7E8)
    }
}

private fun responsibilityTint(index: Int): Color {
    return when (index % 3) {
        0 -> Color(0xFF2FA866)
        1 -> Color(0xFF2D9C8F)
        else -> Color(0xFF3E9E55)
    }
}

private fun loadBrainStateForChild(
    uid: String,
    childId: String?,
    onLoaded: (mood: String?, completedActivityTitle: String?) -> Unit
) {
    FirebaseFirestore.getInstance()
        .collection("users")
        .document(uid)
        .collection("brainDevelopment")
        .document(brainStateDocId(childId))
        .get()
        .addOnSuccessListener { doc ->
            onLoaded(doc.getString("selectedMood"), doc.getString("completedActivityTitle"))
        }
}

private fun saveDailyBrainState(
    mood: String,
    childName: String,
    childId: String?,
    completedActivityTitle: String?
) {
    val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
    val data = mapOf(
        "selectedMood" to mood,
        "childName" to childName,
        "childId" to (childId ?: ""),
        "completedActivityTitle" to completedActivityTitle,
        "updatedAt" to System.currentTimeMillis()
    )

    FirebaseFirestore.getInstance()
        .collection("users")
        .document(uid)
        .collection("brainDevelopment")
        .document(brainStateDocId(childId))
        .set(data, SetOptions.merge())
}

private fun brainStateDocId(childId: String?): String {
    val safeChildId = childId?.takeIf { it.isNotBlank() } ?: "default_child"
    return "${todayKey()}_$safeChildId"
}

private fun todayKey(): String {
    val calendar = Calendar.getInstance()
    return "${calendar.get(Calendar.YEAR)}-${calendar.get(Calendar.DAY_OF_YEAR)}"
}

private fun Int.absoluteSeed(): Int = abs(this % 10_000)

private fun <T> pickDaily(items: List<T>, seed: Int): T {
    return items[seed % items.size]
}

private fun <T> rotateDaily(items: List<T>, seed: Int): List<T> {
    if (items.isEmpty()) return items
    val start = seed % items.size
    return items.drop(start) + items.take(start)
}


private fun researchStudies(): List<StudyUi> {
    return listOf(
        StudyUi(
            tag = "CDC milestones",
            text = "Age-based milestones help parents notice communication, movement, play, and autonomy.",
            source = "CDC",
            quote = "Milestones show what most children do by a certain age.",
            linkLabel = "cdc.gov",
            linkUrl = "https://www.cdc.gov/ncbddd/actearly/milestones/index.html",
            background = Color(0xFFEFF8EF)
        ),
        StudyUi(
            tag = "Harvard",
            text = "Warm relationships and repeated adult responses help build brain architecture.",
            source = "Center on the Developing Child",
            quote = "Serve and return builds the foundation for healthy development.",
            linkLabel = "harvard.edu",
            linkUrl = "https://developingchild.harvard.edu/science/key-concepts/serve-and-return/",
            background = Color(0xFFF3EAFE)
        ),
        StudyUi(
            tag = "AAP",
            text = "Shared reading and verbal play support language, attention, and emotional connection.",
            source = "American Academy of Pediatrics",
            quote = "Reading together supports the parent-child relationship and language.",
            linkLabel = "aap.org",
            linkUrl = "https://www.aap.org/",
            background = BlueSoft
        ),
        StudyUi(
            tag = "Zero to Three",
            text = "Early years are an intense period for attachment, communication, and emotional regulation.",
            source = "Zero to Three",
            quote = "Early relationships are the context in which children learn.",
            linkLabel = "zerotothree.org",
            linkUrl = "https://www.zerotothree.org/",
            background = YellowSoft
        ),
        StudyUi(
            tag = "UNICEF",
            text = "Daily play, conversations, and warm routines support learning in the family.",
            source = "UNICEF Parenting",
            quote = "Play is one of the most important ways children learn.",
            linkLabel = "unicef.org",
            linkUrl = "https://www.unicef.org/parenting/",
            background = PinkSoft
        ),
        StudyUi(
            tag = "NAEYC",
            text = "Child-led play with gentle adult support builds curiosity and social skills.",
            source = "NAEYC",
            quote = "Children learn best when they are actively engaged.",
            linkLabel = "naeyc.org",
            linkUrl = "https://www.naeyc.org/resources/topics/play",
            background = Color(0xFFFFF0E5)
        ),
        StudyUi(
            tag = "WHO nurturing care",
            text = "Health, safety, nutrition, early learning, and responsive care work together.",
            source = "World Health Organization",
            quote = "Responsive caregiving supports young children's development.",
            linkLabel = "who.int",
            linkUrl = "https://www.who.int/teams/maternal-newborn-child-adolescent-health-and-ageing/child-health/nurturing-care",
            background = Color(0xFFEAF7F6)
        )
    )
}

private fun brainStages(): List<BrainStageUi> {
    return listOf(
        BrainStageUi(
            age = "0-1 yr",
            name = "Explorer",
            description = "Babies learn through senses, touch, familiar voices, faces, and emotional safety.",
            skills = listOf(
                BrainSkillUi("Sensory learning", 0.85f, Icons.Default.TouchApp, "very active"),
                BrainSkillUi("Emotional attachment", 0.90f, Icons.Default.Favorite, "essential"),
                BrainSkillUi("Motor control", 0.45f, Icons.Default.SelfImprovement, "forming"),
                BrainSkillUi("Sound response", 0.55f, Icons.Default.ChatBubbleOutline, "developing"),
                BrainSkillUi("Routine safety", 0.70f, Icons.Default.PersonOutline, "important")
            ),
            expectedSkills = listOf(
                "Recognizes familiar voices and faces",
                "Explores safe objects with hands and mouth",
                "Responds to smiles, sounds, and eye contact",
                "Holds the head more steadily and follows objects",
                "Babbles, vocalizes, and seeks interaction",
                "Begins to understand repetition: same song, same routine"
            ),
            responsibilities = listOf(
                "Participate in simple routines: changing, feeding, sleeping",
                "Explore safe objects with supervision",
                "Receive frequent pauses when tired signs appear"
            ),
            overwhelmedSigns = listOf(
                "If the baby turns away from stimulation, reduce light, noise, and the number of people.",
                "If crying is hard to soothe, try a short routine: arms, low voice, slow rocking.",
                "If contact is avoided, pause play and return to simple connection."
            ),
            dailySupportTips = listOf(
                "Keep the baby close and describe what you do. Language grows from tiny routines.",
                "Offer one sensory toy at a time. Too many objects can become overwhelming.",
                "Repeat the same short song for a few days. Repetition helps the brain predict.",
                "Let the baby explore safe objects with hands. This teaches texture and cause-effect."
            ),
            parentCanDo = listOf(
                "Speak gently during daily routines",
                "Offer safe textures and short sensory play",
                "Use eye contact, songs, and repetition",
                "Respond warmly to crying and cues"
            ),
            activities = listOf(
                ActivityUi("Tummy time", "3-5 minutes", "soft blanket", "Place the baby on the tummy, stay at eye level, and slowly move a colorful toy in front.", "Builds head control, visual attention, and body coordination."),
                ActivityUi("Mirror play", "5 minutes", "safe mirror", "Hold the mirror in front of the baby, smile, say the name, and imitate sounds.", "Supports face recognition, social connection, and early turn-taking."),
                ActivityUi("Soft textures", "5-7 minutes", "scarves, plush", "Gently touch the baby's palm with different textures and name them: soft, warm, fluffy.", "Develops sensory processing and early vocabulary."),
                ActivityUi("Pause song", "3 minutes", "parent voice", "Sing a short song and pause before the last word. Wait for the baby's reaction.", "Builds anticipation, attention, and turn-taking."),
                ActivityUi("Follow the rattle", "4 minutes", "rattle or small bell", "Move the sound slowly left-right and let the baby turn toward it.", "Supports auditory orientation, attention, and sensory integration."),
                ActivityUi("Catch the light", "3 minutes", "small flashlight", "Move a soft light on the wall and describe direction: up, down, near.", "Develops visual tracking and early spatial words."),
                ActivityUi("Sound box", "5 minutes", "two safe objects", "Make sounds with two objects one at a time and notice which one the baby responds to.", "Supports auditory discrimination and shared attention."),
                ActivityUi("Surprise scarf", "5 minutes", "thin scarf", "Hide a toy under a scarf, then uncover it slowly together.", "Trains object permanence and anticipation.")
            ),
            didYouKnow = listOf(
                "A warm, quick adult response helps the baby connect the world with safety and learning.",
                "In the first year, the brain learns enormously from faces, voice, touch, and routines.",
                "A baby is not spoiled by connection. Connection helps regulate stress.",
                "Short repeated games can be more useful than long activities."
            )
        ),
        BrainStageUi(
            age = "1-3 yrs",
            name = "Curious",
            description = "Toddlers explore, imitate, test limits, and begin connecting words with emotions.",
            skills = listOf(
                BrainSkillUi("Communication", 0.65f, Icons.Default.ChatBubbleOutline, "growing fast"),
                BrainSkillUi("Imagination", 0.70f, Icons.Default.StarOutline, "very useful"),
                BrainSkillUi("Fine motor", 0.55f, Icons.Default.TouchApp, "practicing"),
                BrainSkillUi("Problem solving", 0.45f, Icons.Default.Extension, "early stage"),
                BrainSkillUi("Autonomy", 0.60f, Icons.Default.PersonOutline, "forming")
            ),
            expectedSkills = listOf(
                "Uses simple words or short phrases",
                "Imitates adults and other children",
                "Begins role play and symbolic play",
                "Wants independence but still needs guidance",
                "Points, asks for help, and reacts to their name",
                "Begins sorting objects by color, shape, or size",
                "Tests limits while learning rules"
            ),
            responsibilities = listOf(
                "Choose between two simple options",
                "Help put away 2-3 toys",
                "Try small autonomy steps: cup, spoon, shoes",
                "Put dirty clothes in a basket",
                "Return a book or toy to its place",
                "Say or show what they want, with support"
            ),
            overwhelmedSigns = listOf(
                "If the child says no often or freezes, there may be too many demands. Reduce choices to two.",
                "If objects are thrown after many requests, stop long explanations and return to one simple instruction.",
                "If transitions cause tears, announce the change early: two more minutes, then lunch.",
                "If the same request repeats, the child may need predictability. Repeat the limit calmly."
            ),
            dailySupportTips = listOf(
                "Offer two real choices: do you want the blue shirt or the green one?",
                "Turn toy cleanup into a sorting game.",
                "When frustration appears, name the feeling before offering the solution.",
                "Use short phrases. Too many words can become noise.",
                "After a new activity, offer a familiar routine."
            ),
            parentCanDo = listOf(
                "Offer simple choices, not long lists",
                "Name emotions calmly",
                "Encourage role play and imitation",
                "Keep routines predictable"
            ),
            activities = listOf(
                ActivityUi("Pretend kitchen", "10 minutes", "spoon, bowl, toys", "Pretend you are cooking soup. The child chooses ingredients, mixes, and serves.", "Develops language, sequencing, imitation, and symbolic play."),
                ActivityUi("Block tower", "8 minutes", "blocks", "Build a tower by taking turns. Count blocks and notice what happens when it falls.", "Trains coordination, patience, and cause-effect."),
                ActivityUi("Color sorting", "7 minutes", "colored objects", "Put three colors on the table and ask the child to group similar objects together.", "Supports attention, classification, and vocabulary."),
                ActivityUi("Observation walk", "15 minutes", "outside or window", "Look for something moving, something round, and something that makes a sound.", "Develops shared attention, language, and curiosity."),
                ActivityUi("Surprise box", "10 minutes", "box, 4 objects", "The child takes out one object, describes it, then you invent what it can do.", "Stimulates memory, vocabulary, and imagination."),
                ActivityUi("Match the shapes", "8 minutes", "lids, shapes, boxes", "Put simple objects on the table and invite the child to group them by shape.", "Supports classification, visual attention, and problem solving."),
                ActivityUi("Doctor for plush", "10 minutes", "plush, spoon, towel", "The plush needs help. The child listens, wraps it up, and gives pretend treatment.", "Develops empathy, symbolic play, and social language."),
                ActivityUi("Car route", "9 minutes", "toy car, pillows, boxes", "Make a simple road and let the child decide where the car stops.", "Practices motor planning, sequencing, and spatial orientation.")
            ),
            didYouKnow = listOf(
                "Imaginative play helps children practice language, memory, emotions, and problem solving.",
                "Between 1 and 3, a child can seem independent and dependent on the same day.",
                "When the child starts an imagination project, you can discover what they understand about family and feelings.",
                "Frustration outbursts often show that self-control is still forming."
            )
        ),
        BrainStageUi(
            age = "3-5 yrs",
            name = "Imaginative",
            description = "Children build stories, roles, rules, and stronger social-emotional understanding.",
            skills = listOf(
                BrainSkillUi("Storytelling", 0.80f, Icons.Default.ChatBubbleOutline, "well developed"),
                BrainSkillUi("Imagination", 0.90f, Icons.Default.StarOutline, "very active"),
                BrainSkillUi("Social skills", 0.65f, Icons.Default.PersonOutline, "in progress"),
                BrainSkillUi("Problem solving", 0.60f, Icons.Default.Extension, "growing"),
                BrainSkillUi("Naming emotions", 0.70f, Icons.Default.Favorite, "important")
            ),
            expectedSkills = listOf(
                "Creates stories and imaginary scenes",
                "Asks many why and how questions",
                "Learns to share, wait, and cooperate",
                "Begins following multi-step instructions",
                "Can tell what happened in an activity",
                "Begins understanding simple rules in games",
                "Uses drawing, roles, and builds to express ideas"
            ),
            responsibilities = listOf(
                "Choose and finish a short activity",
                "Help prepare clothes or the table",
                "Say what they feel with adult support",
                "Put materials away after an activity",
                "Follow a 2-3 step visual routine",
                "Wait for a turn in short games"
            ),
            overwhelmedSigns = listOf(
                "If play becomes very dramatic, the child may be processing big feelings. Enter the story gently.",
                "If multi-step instructions are refused, say only the first step.",
                "If the child wants total control, offer a leader role for a few minutes, then add my turn/your turn.",
                "If losing is hard, choose cooperative games before competitive ones."
            ),
            dailySupportTips = listOf(
                "Ask: what do you think happens next?",
                "When drawing, say: tell me about this part.",
                "For rules, use few words and lots of modeling.",
                "If the child invents an imaginary world, join the play and notice the themes.",
                "At the end of the day, ask for one good moment and one hard moment."
            ),
            parentCanDo = listOf(
                "Ask open questions about play",
                "Read stories and invent alternative endings",
                "Encourage drawing, building, and role play",
                "Help name emotions without shame"
            ),
            activities = listOf(
                ActivityUi("Invented stories", "12 minutes", "3 objects", "Choose three objects and invent a story where each has a role.", "Develops language, working memory, and planning."),
                ActivityUi("Emotion drawing", "10 minutes", "paper and colors", "Choose an emotion and draw what it might look like. Ask: what would help this feeling?", "Helps the child identify and regulate emotions."),
                ActivityUi("Home store", "15 minutes", "toys, labels, basket", "Make a store. The child can be the seller, then the customer.", "Practices social roles, language, rules, and flexibility."),
                ActivityUi("Strategy puzzle", "10 minutes", "puzzle", "Look for corners or colors. Let the child choose the strategy.", "Trains planning and frustration tolerance."),
                ActivityUi("Builders", "15 minutes", "blocks, cups, boxes", "Build a bridge, house, or city. Ask what needs to happen first.", "Develops spatial thinking and problem solving."),
                ActivityUi("Sound hunt", "12 minutes", "home or yard", "Find three sounds and guess together where they come from.", "Supports auditory attention, vocabulary, and inference."),
                ActivityUi("Treasure map", "15 minutes", "paper, pencil, small object", "Draw a simple map and let the child follow two clues to find the treasure.", "Develops spatial orientation, working memory, and planning."),
                ActivityUi("Water lab", "12 minutes", "water, cups, spoon", "Pour water between cups and notice what changes.", "Supports prediction, cause-effect, and early scientific thinking.")
            ),
            didYouKnow = listOf(
                "Between 3 and 5, imagination supports learning, emotional processing, and flexible thinking.",
                "When children invent characters, they practice empathy.",
                "Many questions are a sign that the mind is looking for explanations.",
                "Role play prepares negotiation, language, rules, and cooperation."
            )
        ),
        BrainStageUi(
            age = "5-7 yrs",
            name = "Creator",
            description = "Children develop planning, patience, cooperation, and more stable attention.",
            skills = listOf(
                BrainSkillUi("Planning", 0.75f, Icons.Default.Extension, "strengthening"),
                BrainSkillUi("Communication", 0.80f, Icons.Default.ChatBubbleOutline, "strong"),
                BrainSkillUi("Self-control", 0.65f, Icons.Default.SelfImprovement, "training"),
                BrainSkillUi("Problem solving", 0.78f, Icons.Default.StarOutline, "active"),
                BrainSkillUi("Independence", 0.72f, Icons.Default.PersonOutline, "growing")
            ),
            expectedSkills = listOf(
                "Follows more complex instructions",
                "Plans simple projects",
                "Understands rules and consequences better",
                "Improves attention and self-control",
                "Can explain why a solution was chosen",
                "Begins comparing, measuring, and noticing patterns",
                "Can collaborate better but still needs help with conflicts"
            ),
            responsibilities = listOf(
                "Have one small, clear daily task",
                "Plan a project in 2-3 steps",
                "Reflect on what went well and what to try differently",
                "Prepare backpack or clothes with a check",
                "Help with a family task: table, plants, order",
                "Follow simple rules in a game with other children"
            ),
            overwhelmedSigns = listOf(
                "If perfectionism appears, break the task into steps and praise the strategy, not the result.",
                "If losing is frustrating, practice: I try again, I change strategy.",
                "If breaks are needed, plan the break before conflict appears.",
                "If a task is avoided, check whether it is too hard, too long, or unclear."
            ),
            dailySupportTips = listOf(
                "Before an activity, ask the child to make a mini-plan.",
                "When mistakes happen, ask what strategy they would try next time.",
                "Offer real responsibilities, but keep them small.",
                "In rule games, prepare emotionally for losing.",
                "Use creative projects to combine math, language, and planning."
            ),
            parentCanDo = listOf(
                "Offer small and predictable responsibilities",
                "Encourage problem solving before giving the solution",
                "Praise effort, not only the result",
                "Support friendships, rules, and teamwork"
            ),
            activities = listOf(
                ActivityUi("Build project", "20 minutes", "blocks, boxes, tape", "Choose a construction. The child makes the plan, then you build and test what holds.", "Develops planning, spatial thinking, and patience."),
                ActivityUi("Board game", "15 minutes", "game with rules", "Explain the rules briefly, play a practice round, then the child explains the rules.", "Trains working memory, self-control, and turn-taking."),
                ActivityUi("Simple experiment", "15 minutes", "water, cups, objects", "Ask what might float or sink. Test and record with drawing.", "Supports prediction, observation, and curiosity."),
                ActivityUi("Story with a plan", "12 minutes", "paper and pencil", "Split the story into three parts: beginning, problem, solution. The child draws each part.", "Develops idea organization and sequencing."),
                ActivityUi("Family mission", "10 minutes", "real task", "Choose a useful task: napkins, watering plants, sorting socks.", "Builds responsibility, autonomy, and competence."),
                ActivityUi("Secret code", "15 minutes", "paper, colors", "Create a three-color code and let the child decode the message.", "Develops working memory, attention, and cognitive flexibility."),
                ActivityUi("Strong bridge", "18 minutes", "paper, tape, blocks", "The child designs a bridge and tests how many blocks it can hold.", "Trains engineering thinking, prediction, and persistence."),
                ActivityUi("Emotion detective", "12 minutes", "cards or drawings", "Read facial expressions and let the child suggest what could help the person.", "Supports empathy, theory of mind, and emotional regulation.")
            ),
            didYouKnow = listOf(
                "Projects that combine rules, imagination, and patience support real problem solving.",
                "At 5-7, children understand rules better, but emotions can still override logic.",
                "When the child explains a strategy, thinking becomes more organized.",
                "Small responsibilities repeated daily build autonomy."
            )
        )
    )
}

private fun Map<String, Any>.brainString(key: String): String {
    return this[key] as? String ?: ""
}

private fun Map<String, Any>.brainNumber(key: String): Number? {
    return this[key] as? Number
}

private fun formatBrainChildAge(birthDate: String?, ageYears: Int?): String {
    val parsed = birthDate
        ?.takeIf { it.isNotBlank() }
        ?.let { runCatching { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).parse(it) }.getOrNull() }

    if (parsed != null) {
        val birth = Calendar.getInstance().apply { time = parsed }
        val today = Calendar.getInstance()
        var years = today.get(Calendar.YEAR) - birth.get(Calendar.YEAR)
        var months = today.get(Calendar.MONTH) - birth.get(Calendar.MONTH)

        if (today.get(Calendar.DAY_OF_MONTH) < birth.get(Calendar.DAY_OF_MONTH)) {
            months -= 1
        }
        if (months < 0) {
            years -= 1
            months += 12
        }

        years = years.coerceAtLeast(0)
        months = months.coerceAtLeast(0)

        return when {
            years == 0 && months == 0 -> "under 1 month"
            years == 0 -> "$months ${brainPlural(months, "month")}"
            months == 0 -> "$years ${brainPlural(years, "year")}"
            else -> "$years ${brainPlural(years, "year")} $months ${brainPlural(months, "month")}"
        }
    }

    return ageYears?.let { "$it ${brainPlural(it, "year")}" } ?: "No age yet"
}

private fun brainPlural(value: Int, word: String): String {
    return if (value == 1) word else "${word}s"
}
