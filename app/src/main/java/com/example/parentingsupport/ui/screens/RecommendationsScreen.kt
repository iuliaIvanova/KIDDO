package com.example.parentingsupport.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.parentingsupport.navigation.Routes
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.Alignment
private val ScreenBackground = Color(0xFFF6F1E8)
private val CardWhite = Color(0xFFFFFCFA)
private val TextPrimary = Color(0xFF4C3F73)
private val TextSecondary = Color(0xFF8B7FA9)
private val PurpleSoft = Color(0xFF8E7AE6)
private val PurpleLight = Color(0xFFB9A8F3)

@Suppress("UnrememberedGetBackStackEntry")
@Composable
fun RecommendationsScreen(navController: NavController) {
    val activitiesEntry = navController.previousBackStackEntry

    val childName = activitiesEntry?.savedStateHandle?.get<String>("child_name") ?: "Emma"
    val childAge = activitiesEntry?.savedStateHandle?.get<Int>("child_age") ?: 6

    val selectedActivities: ArrayList<String> = try {
        activitiesEntry?.savedStateHandle?.get<ArrayList<String>>("selected_activities")
            ?: arrayListOf()
    } catch (_: Exception) {
        arrayListOf()
    }

    val gamesEntry = try {
        navController.getBackStackEntry(Routes.GAMES)
    } catch (_: Exception) {
        null
    }

    val selectedGames: ArrayList<String> = try {
        if (gamesEntry != null) {
            gamesEntry.savedStateHandle.get<ArrayList<String>>("selected_games") ?: arrayListOf()
        } else {
            arrayListOf()
        }
    } catch (_: Exception) {
        arrayListOf()
    }

    val recommendations = getRecommendedActivities(
        childAge = childAge,
        selectedGames = selectedGames,
        selectedActivities = selectedActivities
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBackground)
            .verticalScroll(rememberScrollState())
            .padding(18.dp)
    ) {
        IconButton(
            onClick = { navController.popBackStack() }
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = TextPrimary
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Perfect picks for $childName ✨",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "These 5 ideas were selected based on your child’s interests, age, and play style.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )


        Spacer(modifier = Modifier.height(20.dp))

        if (recommendations.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp)
                ) {
                    Text(
                        text = "No perfect match yet 💛",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Try selecting a few more games or activities to get more personalized recommendations.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
        } else {
            recommendations.forEach { activity ->
                RecommendationCard(
                    activity = activity,
                    navController = navController
                )
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}
@Composable
fun CategoryChip(text: String) {
    Box(
        modifier = Modifier
            .background(
                color = Color(0xFFEFE8FB),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = TextPrimary,
            fontWeight = FontWeight.Medium
        )
    }
}
@Composable
fun RecommendationCard(
    activity: SmartActivity,
    navController: NavController
) {
    val showDetails = remember { mutableStateOf(false) }
    val categoryParts = activity.category.split(" + ")

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "${activity.emoji} ${activity.title}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row {
                categoryParts.forEachIndexed { index, part ->
                    CategoryChip(text = part)
                    if (index < categoryParts.lastIndex) {
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Mission",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = PurpleSoft
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = activity.childHook,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    showDetails.value = !showDetails.value
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(22.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(0.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.horizontalGradient(
                                listOf(PurpleLight, PurpleSoft)
                            ),
                            shape = RoundedCornerShape(22.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (showDetails.value) "Hide details" else "Show details",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            if (showDetails.value) {
                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = "How it works",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = PurpleSoft
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = activity.baseDescription,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Duration: ${activity.duration}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Materials: ${activity.materials.joinToString()}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Why it’s great: ${activity.goal}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary
                )
            }
        }
    }
}