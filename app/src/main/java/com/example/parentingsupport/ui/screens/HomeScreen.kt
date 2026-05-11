package com.example.parentingsupport.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.parentingsupport.data.UserPrefs
import com.example.parentingsupport.navigation.Routes
import com.example.parentingsupport.ui.components.BottomNavBar
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.*
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.parentingsupport.ui.components.SmartInsightCard
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.example.parentingsupport.R
import androidx.compose.foundation.horizontalScroll

private val BeigeBackground = Color(0xFFF6F1E8)
private val BeigeCard = Color(0xFFF9F5EE)
private val BeigeInnerCard = Color(0xFFF4EEE5)

private val PurpleSoft = Color(0xFF8E7AE6)
private val PurpleLight = Color(0xFFB9A8F3)
private val PurpleVeryLight = Color(0xFFEFE8FB)

private val BlueCard = Color(0xFFD8E8FF)
private val GreenCard = Color(0xFFDFF2E2)
private val CoralCard = Color(0xFFFFD8D3)
private val YellowCard = Color(0xFFFFE9B8)

private val TextPrimary = Color(0xFF4C3F73)
private val TextSecondary = Color(0xFF8B7FA9)
private val SoftWhite = Color(0xFFFFFCF7)
private val CardWhite = Color(0xFFFFFFFF)
private val InnerBoxColor = Color(0xFFEEEBFF)
private val PurpleButton = Color(0xFF9E8AF0)
private val PurpleText = Color(0xFF402E7A)
private val SubtitleText = Color(0xFF8E86B7)

@Composable
fun HomeScreen(navController: NavController) {
    val context = LocalContext.current
    val prefs = remember { UserPrefs(context) }
    val scope = rememberCoroutineScope()

    val email by prefs.email.collectAsState(initial = "")
    val currentBackStackEntry by navController.currentBackStackEntryAsState()

    var parentName by remember { mutableStateOf("Parent") }
    var childAge by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(Unit) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return@LaunchedEffect
        val db = FirebaseFirestore.getInstance()

        db.collection("users")
            .document(uid)
            .get()
            .addOnSuccessListener { doc ->
                parentName = doc.getString("firstName") ?: "Parent"
            }

        db.collection("users")
            .document(uid)
            .collection("children")
            .limit(1)
            .get()
            .addOnSuccessListener { result ->
                val childDoc = result.documents.firstOrNull()
                childAge = childDoc?.getLong("age")?.toInt()
            }
    }
    val childName = currentBackStackEntry?.savedStateHandle?.get<String>("child_name")
    val childDescription = currentBackStackEntry?.savedStateHandle?.get<String>("child_description")
    val childImagePath = currentBackStackEntry?.savedStateHandle?.get<String>("child_image_path")
    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            BottomNavBar(navController)
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BeigeBackground)
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 16.dp)
            ) {
                if (!childName.isNullOrBlank() || !childImagePath.isNullOrBlank()) {
                    ChildWelcomeCard(
                        childName = childName,
                        childDescription = childDescription,
                        childImagePath = childImagePath,
                        onClick = {
                            navController.currentBackStackEntry?.savedStateHandle?.set(
                                "edit_child_description",
                                childDescription
                            )
                            navController.currentBackStackEntry?.savedStateHandle?.set(
                                "open_child_step",
                                1
                            )
                            navController.navigate(Routes.CHILD_CREATE)
                        }
                    )
                } else {
                    SetupHeader(
                        onAddProfile = {
                            navController.navigate(Routes.CHILD_CREATE)
                        }
                    )
                }


                    Spacer(modifier = Modifier.height(16.dp))

                QuickActionsSection(
                    onStoriesClick = { navController.navigate(Routes.STORIES) },
                    onGamesClick = { navController.navigate(Routes.GAMES) },
                    onCrisisClick = { navController.navigate(Routes.CRISIS) },
                    onJournalClick = { navController.navigate(Routes.JOURNAL) }
                )

                Spacer(modifier = Modifier.height(16.dp))

                SmartTipsCard(
                    navController = navController,
                    parentName = parentName,
                    childAge = childAge
                )

                Spacer(modifier = Modifier.height(16.dp))

                TodaysPlanCard()

                Spacer(modifier = Modifier.height(16.dp))

                EmotionCheckCard()

                Spacer(modifier = Modifier.height(16.dp))

                StoryVoiceCard()

                Spacer(modifier = Modifier.height(16.dp))

                GrowthInsightsCard()

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        scope.launch {
                            prefs.logout()
                            navController.navigate(Routes.LOGIN) {
                                popUpTo(Routes.HOME) { inclusive = true }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PurpleSoft,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(18.dp),
                    contentPadding = PaddingValues(vertical = 14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Logout,
                        contentDescription = "Logout"
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Logout")
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}
@Composable
private fun ChildWelcomeCard(
    childName: String?,
    childDescription: String?,
    childImagePath: String?,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(30.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF4EEFF)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Text(
                text = "Welcome, ${childName ?: "little one"}! 👋",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF4C3F73)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (!childDescription.isNullOrBlank()) {
                    childDescription.take(90) + if (childDescription.length > 90) "..." else ""
                } else {
                    "Your child’s magical world is ready."
                },
                style = MaterialTheme.typography.bodyLarge,
                color = Color(0xFF7A6D9A)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFEAE1FF))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "${childName ?: "Your child"}’s Story World",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF4C3F73)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color(0xFFD9F3E4))
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            Text(
                                text = if (!childDescription.isNullOrBlank()) {
                                    childDescription.take(45) + if (childDescription.length > 45) "..." else ""
                                } else {
                                    "A magical adventure begins"
                                },
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color(0xFF3E6B5A),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    if (!childImagePath.isNullOrBlank()) {
                        AsyncImage(
                            model = java.io.File(childImagePath),
                            contentDescription = "Child generated image",
                            modifier = Modifier
                                .width(140.dp)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(24.dp)),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .width(140.dp)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(24.dp))
                                .background(Color(0xFFE6DCF8)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "🧒✨",
                                style = MaterialTheme.typography.displaySmall
                            )
                        }
                    }
                }
            }
        }
    }
}
@Composable
fun SetupHeader(
    onAddProfile: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(4.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        shape = RoundedCornerShape(32.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp)
        ) {
            Text(
                text = "Good to see you 👋",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = PurpleText
            )

            Text(
                text = "Set up your child's space in a few steps",
                style = MaterialTheme.typography.bodyMedium,
                color = SubtitleText,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Cardul interior mov-albăstrui
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(InnerBoxColor)
                    .padding(20.dp)
            ) {
                Column {
                    Text(
                        text = "Create your child’s profile",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = PurpleText
                    )

                    Text(
                        text = "Personalize stories, activities and support.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SubtitleText,
                        modifier = Modifier.padding(top = 4.dp, bottom = 20.dp)
                    )

                    // Rândul cu butonul dual
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.6f))
                            .padding(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Butonul "Add profile"
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(PurpleButton)
                                .clickable { onAddProfile() },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Add profile",
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        // Secțiunea "Loading"
                        Row(
                            modifier = Modifier
                                .weight(1.5f)
                                .fillMaxHeight(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            // Punctele colorate (exact ca în poză)
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Dot(Color(0xFFB9A8F3))
                                Dot(Color(0xFF87CEEB))
                                Dot(Color(0xFFF5DEB3))
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Text(
                                text = "Profile | Step 1 of 3",
                                color = SubtitleText,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}
@Composable
private fun Dot(color: Color) {
    Box(
        modifier = Modifier
            .size(6.dp)
            .clip(CircleShape)
            .background(color)
    )
}
@Composable
private fun ProfileSetupCard(
    onAddProfile: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        colors = CardDefaults.cardColors(containerColor = BeigeInnerCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(22.dp)
        ) {
            Text(
                text = "Create your child’s profile",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Personalize stories, activities and support.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(22.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {

                GradientButton(
                    text = "Add profile",
                    modifier = Modifier.weight(1f),
                    onClick = onAddProfile
                )

                OutlineSoftButton(
                    text = "+ Loading profile setup",
                    modifier = Modifier.weight(1.2f)
                )
            }
        }
    }
}



@Composable
private fun GradientButton(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(54.dp),
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent
        ),
        contentPadding = PaddingValues()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(PurpleSoft, PurpleLight)
                    ),
                    shape = RoundedCornerShape(50)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                color = Color.White,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun OutlineSoftButton(
    text: String,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = { },
        modifier = modifier.height(54.dp),
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = PurpleVeryLight,
            contentColor = TextPrimary
        ),
        border = BorderStroke(1.dp, PurpleLight)
    ) {
        Text(
            text = text,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun QuickActionsSection(
    onStoriesClick: () -> Unit,
    onGamesClick: () -> Unit,
    onCrisisClick: () -> Unit,
    onJournalClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ActionCard(
                modifier = Modifier.weight(1f),
                title = "Stories\nfor My Child",
                icon = Icons.Default.AutoStories,
                backgroundColor = BlueCard,
                onClick = onStoriesClick
            )
            ActionCard(
                modifier = Modifier.weight(1f),
                title = "Games\n& Activities",
                icon = Icons.Default.ChildCare,
                backgroundColor = GreenCard,
                onClick = onGamesClick
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ActionCard(
                modifier = Modifier.weight(1f),
                title = "Help\nMe Now",
                icon = Icons.Default.Campaign,
                backgroundColor = CoralCard,
                onClick = onCrisisClick
            )
            ActionCard(
                modifier = Modifier.weight(1f),
                title = "Child\nJournal",
                icon = Icons.Default.MenuBook,
                backgroundColor = YellowCard,
                onClick = onJournalClick
            )
        }
    }
}

@Composable
private fun ActionCard(
    modifier: Modifier = Modifier,
    title: String,
    icon: ImageVector,
    backgroundColor: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(110.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.6f)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = TextPrimary,
                    modifier = Modifier.padding(10.dp)
                )
            }

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
        }
    }
}

@Composable
private fun SmartTipsCard(
    navController: NavController,
    parentName: String,
    childAge: Int?
) {

    SmartInsightCard(
        parentName = parentName,
        childAge = childAge,
        onClick = {
            navController.navigate(Routes.RECOMMENDATIONS)
        }
    )
}

@Composable
private fun TodaysPlanCard() {
    val currentMoment = getCurrentPlanMoment()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCF7)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        border = BorderStroke(1.dp, Color(0xFFE7DFFF))
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFFEFCB)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("☀️", fontSize = 28.sp)
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column {
                    Text(
                        text = "Today’s Plan",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary
                    )

                    Text(
                        text = "Three moments. Three simple activities.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                PlanMomentCard(
                    modifier = Modifier.width(145.dp),
                    title = "Morning",
                    subtitle = "Energize & play",
                    icon = "☀️",
                    background = Brush.verticalGradient(
                        listOf(Color(0xFFFFF8DD), Color(0xFFFFF2C3))
                    ),
                    selected = currentMoment == PlanMoment.MORNING
                )

                PlanMomentCard(
                    modifier = Modifier.width(145.dp),
                    title = "Afternoon",
                    subtitle = "Explore & learn",
                    icon = "🌤️",
                    background = Brush.verticalGradient(
                        listOf(Color(0xFFFFF2E7), Color(0xFFFFE7D3))
                    ),
                    selected = currentMoment == PlanMoment.AFTERNOON
                )

                PlanMomentCard(
                    modifier = Modifier.width(145.dp),
                    title = "Evening",
                    subtitle = "Relax & connect",
                    icon = "🌙",
                    background = Brush.verticalGradient(
                        listOf(Color(0xFFF6EEFF), Color(0xFFEDE1FF))
                    ),
                    selected = currentMoment == PlanMoment.EVENING
                )
            }
        }
    }
}

private enum class PlanMoment {
    MORNING,
    AFTERNOON,
    EVENING
}

private fun getCurrentPlanMoment(): PlanMoment {
    val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)

    return when (hour) {
        in 5..11 -> PlanMoment.MORNING
        in 12..16 -> PlanMoment.AFTERNOON
        else -> PlanMoment.EVENING
    }
}

@Composable
private fun PlanMomentCard(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String,
    icon: String,
    background: Brush,
    selected: Boolean
) {
    Card(
        modifier = modifier.height(285.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = if (selected) 6.dp else 2.dp),
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) PurpleSoft else Color(0xFFE7DFFF)
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(background)
                .padding(10.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = icon,
                    fontSize = 30.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary
                )

                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = TextSecondary,
                    lineHeight = 13.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = 3.dp,
                            shape = RoundedCornerShape(18.dp)
                        ),
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White.copy(alpha = 0.78f)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 11.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PlanMiniItem("🎮", "Creative")
                        PlanMiniItem("🌿", "Outdoor")
                        PlanMiniItem("🌙", "Calm")
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                Image(
                    painter = painterResource(
                        id = when (title) {
                            "Morning" -> R.drawable.morning
                            "Afternoon" -> R.drawable.afternon
                            else -> R.drawable.evening
                        }
                    ),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(82.dp)
                        .clip(
                            RoundedCornerShape(
                                bottomStart = 22.dp,
                                bottomEnd = 22.dp
                            )
                        ),
                    contentScale = ContentScale.Crop
                )

            }
        }
    }
}

@Composable
private fun PlanMiniItem(
    emoji: String,
    text: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = emoji,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.width(5.dp))

        Text(
            text = text,
            color = TextPrimary,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}


@Composable
private fun EmotionCheckCard() {
    InfoCard(
        title = "Emotion Check",
        icon = Icons.Default.Mood,
        iconTint = Color(0xFFE89ABA)
    ) {
        Text(
            text = "Analyze your child’s mood and get tailored support for difficult moments.",
            style = MaterialTheme.typography.bodyLarge,
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = { },
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = PurpleVeryLight,
                contentColor = TextPrimary
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Analyze Mood")
        }
    }
}

@Composable
private fun StoryVoiceCard() {
    InfoCard(
        title = "Story Voice",
        icon = Icons.Default.RecordVoiceOver,
        iconTint = Color(0xFFC49C7A)
    ) {
        Text(
            text = "Record your voice so bedtime stories feel warm, familiar and personal.",
            style = MaterialTheme.typography.bodyLarge,
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = { },
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = PurpleVeryLight,
                contentColor = TextPrimary
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Try it now")
        }
    }
}

@Composable
private fun GrowthInsightsCard() {
    InfoCard(
        title = "Child Growth Insights",
        icon = Icons.Default.Psychology,
        iconTint = Color(0xFFE5BF71)
    ) {
        Text(
            text = "AI insights will appear here after you add your child’s profile and begin using the app.",
            style = MaterialTheme.typography.bodyLarge,
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(14.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFF7F0E7),
                            Color(0xFFF0EAFB)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "📈✨",
                style = MaterialTheme.typography.displayMedium
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "More personalized insights will appear as your child’s profile grows.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun PlanItem(title: String, emoji: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = emoji,
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = TextPrimary
        )
    }
}

@Composable
private fun InfoCard(
    title: String,
    icon: ImageVector,
    iconTint: Color,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = SoftWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = iconTint.copy(alpha = 0.18f)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = iconTint,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            content()
        }
    }
}