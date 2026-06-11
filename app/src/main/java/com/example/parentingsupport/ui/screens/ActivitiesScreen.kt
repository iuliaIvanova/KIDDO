package com.example.parentingsupport.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.parentingsupport.R
import com.example.parentingsupport.navigation.Routes
import com.example.parentingsupport.ui.screens.SharedTopTabs
import androidx.compose.foundation.layout.fillMaxHeight


private val ScreenBackground = Color(0xFFF6F1E8)
private val CardWhite = Color(0xFFFFFCFA)
private val TextPrimary = Color(0xFF4C3F73)
private val TextSecondary = Color(0xFF8B7FA9)
private val PurpleSoft = Color(0xFF8E7AE6)
private val PurpleLight = Color(0xFFB9A8F3)
private val PurpleVeryLight = Color(0xFFEFE8FB)
private val PurpleTab = Color(0xFFE9E0FF)

data class ActivityOption(
    val title: String,
    val emoji: String,
    val subtitle: String
)

@Composable
fun ActivitiesScreen(navController: NavController) {
    val currentBackStackEntry =
        navController.previousBackStackEntry ?: navController.currentBackStackEntry

    val childName =
        currentBackStackEntry?.savedStateHandle?.get<String>("child_name") ?: "Emma"

    val childAge =
        currentBackStackEntry?.savedStateHandle?.get<Int>("child_age") ?: 6

    val selectedActivities = remember {
        mutableStateListOf<String>()
    }

    val allActivities = listOf(
        ActivityOption("Drawing", "🎨", "Encourages creativity"),
        ActivityOption("Reading", "📚", "Supports language development"),
        ActivityOption("Solving Puzzles", "🧩", "Builds logical thinking"),
        ActivityOption("Building with Legos", "🧱", "Improves fine motor skills"),
        ActivityOption("Animal Stories", "🐾", "Stimulates imagination"),
        ActivityOption("Dinosaurs", "🦖", "Fun learning through curiosity"),
        ActivityOption("Learning Numbers", "🔢", "Develops early math skills"),
        ActivityOption("Playing with Clay", "🪄", "Supports sensory play"),
        ActivityOption("Music & Dancing", "🎵", "Encourages movement and rhythm"),
        ActivityOption("Simple Science", "🧪", "Explores discovery and fun"),
        ActivityOption("Crafts", "✂️", "Improves creativity and coordination"),
        ActivityOption("Cooking", "👩‍🍳", "Builds practical life skills"),
        ActivityOption("Painting", "🖌️", "Supports artistic expression"),
        ActivityOption("Singing", "🎤", "Encourages confidence and joy"),
        ActivityOption("Nature Exploration", "🌿", "Stimulates curiosity outdoors"),
        ActivityOption("Space Adventures", "🚀", "Builds imagination and wonder"),
        ActivityOption("Superheroes", "🦸", "Supports role play and confidence"),
        ActivityOption("Fairy Tales", "🧚", "Encourages storytelling"),
        ActivityOption("Treasure Maps", "🗺️", "Builds creativity and exploration"),
        ActivityOption("Water Play", "💧", "Fun sensory discovery"),
        ActivityOption("Helping in the Kitchen", "🥣", "Supports practical skills"),
        ActivityOption("Dressing Up", "👗", "Creative pretend play"),
        ActivityOption("Weather Exploration", "☁️", "Fun science and observation"),
        ActivityOption("Pirates", "🏴‍☠️", "Adventure and treasure fun"),
        ActivityOption("Robots", "🤖", "Creative invention play"),
        ActivityOption("Camping", "⛺", "Cozy imagination and stories"),
        ActivityOption("Shapes & Drawing", "👾", "Learning through art"),
        ActivityOption("Photography Stories", "📸", "Creative storytelling"),
        ActivityOption("Train Adventures", "🚂", "Pretend journeys and play"),
        ActivityOption("Doctor Play", "🩺", "Empathy and communication"),
        ActivityOption("Castle Building", "🏰", "Imagination and creativity"),
        ActivityOption("Color Games", "🌈", "Observation and recognition"),
        ActivityOption("Jungle Exploration", "🌿", "Movement and discovery"),
        ActivityOption("Pretend Baking", "🧁", "Fun practical play")
    )

    Scaffold(
        containerColor = ScreenBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(ScreenBackground)
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 12.dp)
        ) {
            ActivitiesHeaderSection(
                childName = childName,
                childAge = childAge,
                onBack = { navController.popBackStack() }
            )

            val currentBackStackEntry =
                navController.previousBackStackEntry ?: navController.currentBackStackEntry

            val childName = currentBackStackEntry?.savedStateHandle?.get<String>("child_name") ?: "Emma"
            val childAge = currentBackStackEntry?.savedStateHandle?.get<Int>("child_age") ?: 6

            val selectedGames = try {
                navController.previousBackStackEntry
                    ?.savedStateHandle
                    ?.get<List<String>>("selected_games") ?: arrayListOf()
            } catch (e: Exception) {
                arrayListOf()
            }
            Spacer(modifier = Modifier.height(18.dp))
            SharedTopTabs(selectedTab = "activities")
            Spacer(modifier = Modifier.height(18.dp))


            Spacer(modifier = Modifier.height(12.dp))

            ActivitiesSelectionCard(
                allActivities = allActivities,
                selectedActivities = selectedActivities,
                onToggle = { title ->
                    if (selectedActivities.contains(title)) {
                        selectedActivities.remove(title)
                    } else {
                        selectedActivities.add(title)
                    }
                }
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    val selectedGames =
                        navController.previousBackStackEntry
                            ?.savedStateHandle
                            ?.get<ArrayList<String>>("selected_games")
                            ?: arrayListOf()

                    navController.currentBackStackEntry
                        ?.savedStateHandle
                        ?.set("selected_games", selectedGames)

                    navController.currentBackStackEntry
                        ?.savedStateHandle
                        ?.set("selected_activities", ArrayList(selectedActivities))

                    navController.currentBackStackEntry
                        ?.savedStateHandle
                        ?.set("child_name", childName)

                    navController.currentBackStackEntry
                        ?.savedStateHandle
                        ?.set("child_age", childAge)

                    navController.navigate(Routes.RECOMMENDATIONS)
                },
                enabled = selectedActivities.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(66.dp),
                shape = RoundedCornerShape(32.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    contentColor = Color.White,
                    disabledContainerColor = Color.Transparent
                ),
                contentPadding = PaddingValues(0.dp)
            ){
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = if (selectedActivities.isNotEmpty()) {
                                    listOf(PurpleLight, PurpleSoft)
                                } else {
                                    listOf(Color(0xFFDCD6F7), Color(0xFFDCD6F7))
                                }
                            ),
                            shape = RoundedCornerShape(32.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Continue",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Cancel",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextSecondary,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.clickable {
                        navController.popBackStack()
                    }
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun ActivitiesHeaderSection(
    childName: String,
    childAge: Int,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.size(42.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = TextPrimary
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(30.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE6DDF8)),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .padding(horizontal = 22.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.girl1),
                    contentDescription = null,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .width(194.dp)
                        .height(194.dp)
                        .offset(x = (-30).dp, y = 8.dp),
                    contentScale = ContentScale.Fit
                )

                Column(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .width(178.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                Text(
                    text = "Let’s find fun activities\nfor your child ✨",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary,
                    lineHeight = 23.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Tell us about your child's hobbies to personalize activity recommendations.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimary.copy(alpha = 0.74f),
                    lineHeight = 15.sp
                )

                }
            }
        }
    }
}
@Composable
private fun ChildActivityInfoCard(
    childName: String,
    childAge: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(52.dp),
                shape = CircleShape,
                color = PurpleVeryLight
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "👧",
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "$childName, $childAge years old",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Based on your choices, we'll suggest fun activities that match $childName's favorite interests.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
fun SharedTopTabs(
    selectedTab: String
) {
    val isGamesSelected = selectedTab == "games"
    val isActivitiesSelected = selectedTab == "activities"

    val containerColor = Color(0xFFF8F4FF)
    val selectedColor = Color(0xFFE7DCF8)
    val activeTextColor = Color(0xFF5A4596)
    val inactiveTextColor = Color(0xFF8E8E9A)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(containerColor)
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(24.dp))
                .background(if (isGamesSelected) selectedColor else Color.Transparent),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.SportsEsports,
                contentDescription = "Games",
                tint = if (isGamesSelected) activeTextColor else inactiveTextColor,
                modifier = Modifier.size(22.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = "Games",
                color = if (isGamesSelected) activeTextColor else inactiveTextColor,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = if (isGamesSelected) FontWeight.SemiBold else FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.width(4.dp))

        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(24.dp))
                .background(if (isActivitiesSelected) selectedColor else Color.Transparent),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "🧩",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = "Activities",
                color = if (isActivitiesSelected) activeTextColor else inactiveTextColor,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = if (isActivitiesSelected) FontWeight.SemiBold else FontWeight.Medium
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ActivitiesSelectionCard(
    allActivities: List<ActivityOption>,
    selectedActivities: List<String>,
    onToggle: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            maxItemsInEachRow = 1
        ) {
            allActivities.forEach { item ->
                ActivityCheckboxItem(
                    modifier = Modifier.fillMaxWidth(),
                    title = item.title,
                    emoji = item.emoji,
                    subtitle = item.subtitle,
                    checked = selectedActivities.contains(item.title),
                    onClick = { onToggle(item.title) }
                )
            }
        }
    }
}

@Composable
private fun ActivityCheckboxItem(
    modifier: Modifier = Modifier,
    title: String,
    emoji: String,
    subtitle: String,
    checked: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = if (checked) Color(0xFFF1EAFF) else Color.White

    Card(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (checked) 3.dp else 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (checked) {
                    Icons.Default.CheckBox
                } else {
                    Icons.Default.CheckBoxOutlineBlank
                },
                contentDescription = null,
                tint = if (checked) PurpleSoft else Color(0xFFD5CCE9),
                modifier = Modifier.size(30.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "$title $emoji",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
    }
}
