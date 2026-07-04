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
import androidx.compose.material.icons.filled.Psychology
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.parentingsupport.navigation.Routes
import com.example.parentingsupport.ui.components.BottomNavBar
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
import com.google.firebase.firestore.DocumentSnapshot
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.example.parentingsupport.R
import androidx.compose.foundation.border
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.rotate


private val BeigeBackground = Color(0xFFF6F1E8)
private val BeigeCard = Color(0xFFF9F5EE)
private val BeigeInnerCard = Color(0xFFF4EEE5)

private val PurpleSoft = Color(0xFF8E7AE6)
private val PurpleLight = Color(0xFFB9A8F3)
private val PurpleVeryLight = Color(0xFFEFE8FB)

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
    val currentBackStackEntry by navController.currentBackStackEntryAsState()

    var parentName by remember { mutableStateOf("Parent") }
    var childAge by remember { mutableStateOf<Int?>(null) }
    var firebaseChildName by remember { mutableStateOf<String?>(null) }
    var firebaseChildDescription by remember { mutableStateOf<String?>(null) }
    var firebaseChildImagePath by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        ChildProfileLocalStore.load(context)?.let { localChild ->
            localChild.homeString("name")?.let { firebaseChildName = it }
            localChild.homeString("description")?.let { firebaseChildDescription = it }
            val localPath = localChild.homeString("imagePath")
            val imageUrl = localChild.homeString("imageUrl")
            firebaseChildImagePath = preferredHomeImageSource(localPath, imageUrl)
            localChild.homeNumber("age")?.toInt()?.let { childAge = it }
        }

        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return@LaunchedEffect
        val db = FirebaseFirestore.getInstance()

        db.collection("users")
            .document(uid)
            .get()
            .addOnSuccessListener { doc ->
                parentName = doc.getString("firstName")?.takeIf { it.isNotBlank() } ?: "Parent"
            }

        val childrenRef = db.collection("users").document(uid).collection("children")
        childrenRef.document("primary").get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    applyFirebaseChildProfile(
                        context = context,
                        doc = doc,
                        onName = { firebaseChildName = it },
                        onDescription = { firebaseChildDescription = it },
                        onImagePath = { firebaseChildImagePath = it },
                        onAge = { childAge = it }
                    )
                } else {
                    childrenRef.limit(1).get()
                        .addOnSuccessListener { result ->
                            val childDoc = result.documents.firstOrNull()
                            if (childDoc != null) {
                                applyFirebaseChildProfile(
                                    context = context,
                                    doc = childDoc,
                                    onName = { firebaseChildName = it },
                                    onDescription = { firebaseChildDescription = it },
                                    onImagePath = { firebaseChildImagePath = it },
                                    onAge = { childAge = it }
                                )
                            }
                        }
                }
            }
    }
    val childName = currentBackStackEntry?.savedStateHandle?.get<String>("child_name") ?: firebaseChildName
    val childDescription = currentBackStackEntry?.savedStateHandle?.get<String>("child_description") ?: firebaseChildDescription
    val childImagePath = currentBackStackEntry?.savedStateHandle?.get<String>("child_image_path") ?: firebaseChildImagePath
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
                    ChildWelcomeHeroCardClean(
                        childName = childName,
                        childDescription = childDescription,
                        childImagePath = childImagePath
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

                HomeFeatureCardsSection(
                    onCoachClick = { navController.navigate(Routes.AI_COACH) }
                )

                Spacer(modifier = Modifier.height(16.dp))

                SmartTipsCard(
                    navController = navController,
                    parentName = parentName,
                    childAge = childAge
                )

                Spacer(modifier = Modifier.height(16.dp))

                TodaysPlanCard(navController)

                Spacer(modifier = Modifier.height(16.dp))




                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

private fun Map<String, Any>.homeString(key: String): String? =
    (this[key] as? String)?.takeIf { it.isNotBlank() }

private fun Map<String, Any>.homeNumber(key: String): Number? =
    this[key] as? Number

private fun applyFirebaseChildProfile(
    context: android.content.Context,
    doc: DocumentSnapshot,
    onName: (String) -> Unit,
    onDescription: (String) -> Unit,
    onImagePath: (String) -> Unit,
    onAge: (Int) -> Unit
) {
    val name = doc.getString("name").orEmpty()
    val description = doc.getString("description").orEmpty()
    val imageUrl = doc.getString("imageUrl").orEmpty()
    val localPath = ChildProfileLocalStore.load(context)?.homeString("imagePath")
    val imagePath = preferredHomeImageSource(localPath, imageUrl)
        ?: doc.getString("imagePath").orEmpty()
    val birthDate = doc.getString("birthDate").orEmpty()
    val gender = doc.getString("gender").orEmpty()
    val age = doc.getLong("age")?.toInt() ?: 0
    val preferences = (doc.get("preferences") as? List<*>)
        ?.filterIsInstance<String>()
        .orEmpty()

    name.takeIf { it.isNotBlank() }?.let(onName)
    description.takeIf { it.isNotBlank() }?.let(onDescription)
    imagePath.takeIf { it.isNotBlank() }?.let(onImagePath)
    onAge(age)

    if (name.isNotBlank()) {
        ChildProfileLocalStore.saveForCurrentUser(
            context = context,
            name = name,
            birthDate = birthDate,
            age = age,
            gender = gender,
            description = description,
            imagePath = imagePath,
            preferences = preferences,
            imageUrl = imageUrl
        )
    }
}

@Composable
private fun ChildWelcomeHeroCardClean(
    childName: String?,
    childDescription: String?,
    childImagePath: String?
) {
    val displayName = childName?.takeIf { it.isNotBlank() } ?: "little one"
    val childPhotoModel: Any? = childImagePath
        ?.takeIf { it.isNotBlank() }
        ?.let { source ->
            if (source.startsWith("http://") || source.startsWith("https://")) source
            else java.io.File(source).takeIf { it.exists() }
        }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(30.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(1.dp, Color(0xFFE8DDF6)),
        elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color(0xFFFFF3E7),
                            Color(0xFFFFF8FC),
                            Color(0xFFEFE3FF)
                        )
                    )
                )
                .padding(18.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(140.dp)
                    .offset(x = (-48).dp, y = (-55).dp)
                    .background(Color(0xFFFFD89A).copy(alpha = 0.7f), CircleShape)
            )

            Box(
                modifier = Modifier
                    .size(205.dp)
                    .align(Alignment.CenterEnd)
                    .offset(x = 58.dp, y = (-6).dp)
                    .background(Color(0xFFD8C4FF).copy(alpha = 0.48f), CircleShape)
            )

            Text(
                text = "♡",
                fontSize = 34.sp,
                color = Color.White.copy(alpha = 0.95f),
                modifier = Modifier.offset(x = 12.dp, y = 8.dp)
            )

            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(top = 58.dp)
                    .width(190.dp)
            ) {
                Text(
                    text = "Welcome back,",
                    fontSize = 27.sp,
                    lineHeight = 31.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF20234A)
                )

                Text(
                    text = "$displayName! 💜",
                    fontSize = 38.sp,
                    lineHeight = 42.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF8B67E8),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(12.dp))

                Text(
                    text = "Every moment together\nbecomes a beautiful\nmemory. ✨",
                    fontSize = 14.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF4C4665),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.width(170.dp)
                )
            }

            Card(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 18.dp, end = 6.dp)
                    .size(width = 160.dp, height = 152.dp),
                shape = RoundedCornerShape(30.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(6.dp, Color.White.copy(alpha = 0.96f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
            ) {
                if (childPhotoModel != null) {
                    AsyncImage(
                        model = childPhotoModel,
                        contentDescription = "$displayName profile image",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFFEFE6FF)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = displayName.take(1).uppercase(),
                            fontSize = 46.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF8B67E8)
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 4.dp, y = 18.dp)
                    .size(38.dp)
                    .rotate(12f)
                    .background(Color(0xFFFFA0B8), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("♥", color = Color.White, fontSize = 22.sp)
            }

            Image(
                painter = painterResource(id = R.drawable.robot),
                contentDescription = "AI companion",
                modifier = Modifier
                    .size(230.dp)
                    .graphicsLayer {
                        scaleX = 1.1f
                        scaleY = 1.1f
                    }
                    .align(Alignment.BottomEnd)
                    .offset(x = 18.dp, y = 68.dp),
                contentScale = ContentScale.Fit
            )
        }
    }
}

@Composable
private fun MiniInfoItem(
    icon: String,
    title: String,
    value: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = icon, fontSize = 21.sp)

        Text(
            text = title,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF292550)
        )

        Text(
            text = value,
            fontSize = 10.sp,
            color = Color(0xFF5B5277)
        )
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
                            .background(Color.White.copy(alpha = 0.68f))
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
                imageRes = R.drawable.child,
                onClick = onStoriesClick
            )


            ActionCard(
                modifier = Modifier.weight(1f),
                imageRes = R.drawable.cub,
                onClick = onGamesClick
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ActionCard(
                modifier = Modifier.weight(1f),
                imageRes = R.drawable.heart,
                onClick = onCrisisClick
            )

            ActionCard(
                modifier = Modifier.weight(1f),
                imageRes = R.drawable.plant,
                onClick = onJournalClick
            )
        }
    }
}
@Composable
private fun ActionCard(
    modifier: Modifier = Modifier,
    imageRes: Int,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(170.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(28.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Image(
            painter = painterResource(id = imageRes),
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = 1.08f
                    scaleY = 1.08f
                },
            contentScale = ContentScale.Crop
        )
    }
}

private fun preferredHomeImageSource(localPath: String?, imageUrl: String?): String? {
    val validLocalPath = localPath
        ?.takeIf { it.isNotBlank() && !it.startsWith("http://") && !it.startsWith("https://") }
        ?.takeIf { java.io.File(it).exists() }
    return validLocalPath
        ?: imageUrl?.takeIf { it.isNotBlank() }
        ?: localPath?.takeIf { it.startsWith("http://") || it.startsWith("https://") }
}

@Composable
private fun HomeFeatureCardsSection(
    onCoachClick: () -> Unit = {}
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        HomeWideImageCard(
            imageRes = R.drawable.ai_coach_card,
            onClick = onCoachClick
        )
    }
}

@Composable
private fun HomeWideImageCard(
    imageRes: Int,
    imageScale: Float = 1f,
    onClick: (() -> Unit)? = null
) {
    val cardModifier = if (onClick != null) {
        Modifier
            .fillMaxWidth()
            .height(128.dp)
            .clickable { onClick() }
    } else {
        Modifier
            .fillMaxWidth()
            .height(128.dp)
    }

    Card(
        modifier = cardModifier,
        shape = RoundedCornerShape(28.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Image(
            painter = painterResource(id = imageRes),
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = imageScale
                    scaleY = imageScale
                },
            contentScale = ContentScale.FillBounds
        )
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TodaysPlanCard(
    navController: NavController
) {
    val currentMoment = getCurrentPlanMoment()

    val moments = listOf(
        PlanMoment.MORNING,
        PlanMoment.AFTERNOON,
        PlanMoment.EVENING
    )

    val startPage = moments.indexOf(currentMoment).coerceAtLeast(0)

    val pagerState = rememberPagerState(
        initialPage = startPage,
        pageCount = { moments.size }
    )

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
                    Icon(
                        imageVector = Icons.Default.EventNote,
                        contentDescription = null,
                        tint = PurpleSoft,
                        modifier = Modifier.size(28.dp)
                    )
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

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxWidth(),
                pageSpacing = 14.dp
            ) { page ->

                when (moments[page]) {
                    PlanMoment.MORNING -> PlanMomentCard(
                        modifier = Modifier.fillMaxWidth(),
                        title = "Morning",
                        subtitle = "Energize & play",
                        icon = "☀️",
                        background = Brush.verticalGradient(
                            listOf(Color(0xFFFFF8DD), Color(0xFFFFF2C3))
                        ),
                        selected = currentMoment == PlanMoment.MORNING,
                        onClick = {
                            navController.currentBackStackEntry
                                ?.savedStateHandle
                                ?.set("moment_type", "morning")

                            navController.navigate(Routes.MOMENT_ACTIVITIES)
                        }
                    )

                    PlanMoment.AFTERNOON -> PlanMomentCard(
                        modifier = Modifier.fillMaxWidth(),
                        title = "Afternoon",
                        subtitle = "Explore & learn",
                        icon = "🌤️",
                        background = Brush.verticalGradient(
                            listOf(Color(0xFFFFF2E7), Color(0xFFFFE7D3))
                        ),
                        selected = currentMoment == PlanMoment.AFTERNOON,
                        onClick = {
                            navController.currentBackStackEntry
                                ?.savedStateHandle
                                ?.set("moment_type", "afternoon")

                            navController.navigate(Routes.MOMENT_ACTIVITIES)
                        }
                    )

                    PlanMoment.EVENING -> PlanMomentCard(
                        modifier = Modifier.fillMaxWidth(),
                        title = "Evening",
                        subtitle = "Relax & connect",
                        icon = "🌙",
                        background = Brush.verticalGradient(
                            listOf(Color(0xFFF6EEFF), Color(0xFFEDE1FF))
                        ),
                        selected = currentMoment == PlanMoment.EVENING,
                        onClick = {
                            navController.currentBackStackEntry
                                ?.savedStateHandle
                                ?.set("moment_type", "evening")

                            navController.navigate(Routes.MOMENT_ACTIVITIES)
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            PlanPagerDots(
                currentPage = pagerState.currentPage,
                totalPages = moments.size
            )
        }
    }
}

@Composable
private fun PlanPagerDots(
    currentPage: Int,
    totalPages: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(totalPages) { index ->
            Box(
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .width(if (index == currentPage) 18.dp else 7.dp)
                    .height(7.dp)
                    .clip(RoundedCornerShape(50.dp))
                    .background(
                        if (index == currentPage) PurpleSoft else Color(0xFFDCD2F5)
                    )
            )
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
    selected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(430.dp)
            .clickable { onClick() }
            .shadow(
                elevation = if (selected) 22.dp else 10.dp,
                shape = RoundedCornerShape(32.dp),
                ambientColor = if (selected) Color(0x337B4EF3) else Color(0x14000000),
                spotColor = if (selected) Color(0x227B4EF3) else Color(0x11000000)
            ),
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) Color(0xFF9A7BFF) else Color(0xFFE8DEF8)
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(32.dp))
        ) {
            Image(
                painter = painterResource(
                    id = when (title) {
                        "Morning" -> R.drawable.morning
                        "Afternoon" -> R.drawable.afternon
                        else -> R.drawable.evening
                    }
                ),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.38f),
                                Color.White.copy(alpha = 0.18f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.06f)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 26.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = icon, fontSize = 52.sp)

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = title,
                    fontSize = 38.sp,
                    letterSpacing = 0.2.sp,
                    lineHeight = 42.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary
                )

                Text(
                    text = subtitle,
                    fontSize = 20.sp,
                    color = TextSecondary.copy(alpha = 0.82f),
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(70.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.72f),
                                    Color.White.copy(alpha = 0.52f)
                                )
                            )
                        )
                        .border(
                            1.dp,
                            Color.White.copy(alpha = 0.35f),
                            RoundedCornerShape(26.dp)
                        )
                        .padding(horizontal = 26.dp, vertical = 26.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(22.dp)) {
                        PlanMiniItem("🎮", "Creative Game")
                        PlanMiniItem("🌿", "Outdoor Activity")
                        PlanMiniItem("🌙", "Calm Activity")
                    }
                }
            }
        }
    }
}
@Composable
private fun PlanMiniItem(
    emoji: String,
    text: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = emoji,
            fontSize = 24.sp
        )

        Spacer(modifier = Modifier.width(16.dp))

        Text(
            text = text,
            color = TextPrimary,
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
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

