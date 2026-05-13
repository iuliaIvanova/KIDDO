package com.example.parentingsupport.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.parentingsupport.ui.components.DailyActivitiesData
import com.example.parentingsupport.ui.components.DailyActivity
import java.util.Calendar
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.clickable

private val PageBg = Color(0xFFFFFAF4)
private val TextDark = Color(0xFF201A3D)
private val TextMuted = Color(0xFF7A6D9A)
private val Purple = Color(0xFF7B4EF3)
private val TextSecondary = Color(0xFF8B7FA9)

@Composable
fun MomentActivitiesScreen(
    navController: NavController
) {
    val momentType = navController.previousBackStackEntry
        ?.savedStateHandle
        ?.get<String>("moment_type") ?: "morning"

    val activities = remember(momentType) {
        getDailyActivities(momentType)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(PageBg)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 18.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            MomentHeader(
                navController = navController,
                momentType = momentType
            )
        }

        item {
            val sectionTitle = when (momentType) {
                "afternoon" -> "Your 3 activities for an active afternoon"
                "evening" -> "Your 3 activities for a calm evening"
                else -> "Your 3 activities for a great start"
            }
            Text(

                text = sectionTitle,
                color = TextSecondary,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 6.dp, bottom = 4.dp)
            )
        }

        items(activities.size) { index ->
            ActivityPremiumCard(
                activity = activities[index],
                type = when (index) {
                    0 -> ActivityType.CREATIVE
                    1 -> ActivityType.OUTDOOR
                    else -> ActivityType.CALM
                }
            )
        }
    }
}

@Composable
private fun MomentHeader(
    navController: NavController,
    momentType: String
) {
    val icon = when (momentType) {
        "afternoon" -> "🌤️"
        "evening" -> "🌙"
        else -> "☀️"
    }

    val title = when (momentType) {
        "afternoon" -> "Afternoon Plan"
        "evening" -> "Evening Plan"
        else -> "Morning Plan"
    }

    val subtitle = when (momentType) {
        "afternoon" -> "Explore & learn"
        "evening" -> "Relax & connect"
        else -> "Energize & play"
    }

    Box(
        modifier = Modifier.fillMaxWidth()
    ) {
        IconButton(
            onClick = { navController.popBackStack() },
            modifier = Modifier
                .size(52.dp)
                .background(Color.White, CircleShape)
                .align(Alignment.TopStart)
        ) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Back",
                tint = TextDark,
                modifier = Modifier.size(28.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(icon, fontSize = 40.sp)

            Text(
                text = title,
                color = TextDark,
                fontSize = 30.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Text(
                text = subtitle,
                color = TextMuted,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

private enum class ActivityType {
    CREATIVE, OUTDOOR, CALM
}

@Composable
private fun ActivityPremiumCard(
    activity: DailyActivity,
    type: ActivityType
) {
    val bgColors = when (type) {
        ActivityType.CREATIVE -> listOf(Color(0xFFF4E9FF), Color(0xFFFFF9FF))
        ActivityType.OUTDOOR -> listOf(Color(0xFFEAF8DF), Color(0xFFF8FFF4))
        ActivityType.CALM -> listOf(Color(0xFFFFEED8), Color(0xFFFFFBF5))
    }

    val icon = when (type) {
        ActivityType.CREATIVE -> "🎨"
        ActivityType.OUTDOOR -> "🌿"
        ActivityType.CALM -> "🌙"
    }

    val accent = when (type) {
        ActivityType.CREATIVE -> Purple
        ActivityType.OUTDOOR -> Color(0xFF2E9B45)
        ActivityType.CALM -> Color(0xFFFF8A3D)
    }
    val interactionSource = remember { MutableInteractionSource() }

    val pressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.98f else 1f,
        label = "card_scale"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) { }
            .shadow(
                elevation = if (pressed) 2.dp else 6.dp,
                shape = RoundedCornerShape(30.dp),
                ambientColor = Color(0x18000000),
                spotColor = Color(0x18000000)
            ),
        shape = RoundedCornerShape(30.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Column(
            modifier = Modifier
                .background(
                    brush = Brush.linearGradient(bgColors),
                    shape = RoundedCornerShape(30.dp)
                )
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White.copy(alpha = 0.82f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = icon,
                        fontSize = 28.sp
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(
                    modifier = Modifier.weight(1.3f)
                ) {
                    Text(
                        text = activity.title,
                        color = TextDark,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Spacer(modifier = Modifier.height(5.dp))

                    Text(
                        text = activity.description,
                        color = TextMuted,
                        fontSize = 15.sp,
                        lineHeight = 21.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Image(
                    painter = painterResource(id = activity.imageRes),
                    contentDescription = null,
                    modifier = Modifier
                        .width(165.dp)
                        .height(165.dp),
                    contentScale = ContentScale.Fit
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ActivityInfoBox(
                    modifier = Modifier.weight(1f),
                    title = "Try this",
                    text = activity.tryText,
                    accent = Color(0xFFFFA927)
                )

                ActivityInfoBox(
                    modifier = Modifier.weight(1f),
                    title = " Tip for parents",
                    text = activity.parentTip,
                    accent = accent
                )
            }
        }
    }
}

@Composable
private fun ActivityInfoBox(
    modifier: Modifier = Modifier,
    title: String,
    text: String,
    accent: Color
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White.copy(alpha = 0.62f))
            .padding(horizontal = 16.dp, vertical = 15.dp)
    ) {
        Column {
            Text(
                text = title,
                color = accent,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = text,
                color = TextDark,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
private fun getDailyActivities(momentType: String): List<DailyActivity> {
    val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)

    fun pickDaily(list: List<DailyActivity>, offset: Int): DailyActivity {
        return list[(dayOfYear + offset) % list.size]
    }

    return when (momentType) {
        "afternoon" -> listOf(
            pickDaily(DailyActivitiesData.afternoonCreativeGames, 3),
            pickDaily(DailyActivitiesData.afternoonOutdoorActivities, 15),
            pickDaily(DailyActivitiesData.afternoonCalmActivities, 27)
        )

        "evening" -> listOf(
            pickDaily(DailyActivitiesData.eveningCreativeGames, 6),
            pickDaily(DailyActivitiesData.eveningOutdoorActivities, 18),
            pickDaily(DailyActivitiesData.eveningCalmActivities, 30)
        )

        else -> listOf(
            pickDaily(DailyActivitiesData.morningCreativeGames, 0),
            pickDaily(DailyActivitiesData.morningOutdoorActivities, 11),
            pickDaily(DailyActivitiesData.morningCalmActivities, 23)
        )
    }
}