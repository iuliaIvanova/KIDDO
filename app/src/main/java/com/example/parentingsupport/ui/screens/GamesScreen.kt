package com.example.parentingsupport.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import com.example.parentingsupport.navigation.Routes
import androidx.compose.foundation.layout.fillMaxHeight

private val ScreenBackground = Color(0xFFF6F1E8)
private val CardWhite = Color(0xFFFFFCFA)
private val TextPrimary = Color(0xFF4C3F73)
private val TextSecondary = Color(0xFF8B7FA9)
private val PurpleSoft = Color(0xFF8E7AE6)
private val PurpleLight = Color(0xFFB9A8F3)
private val PurpleVeryLight = Color(0xFFEFE8FB)
private val PurpleTab = Color(0xFFE9E0FF)


data class GameOption(
    val title: String,
    val emoji: String,
    val subtitle: String
)
@Composable
fun GamesScreen(navController: NavController) {
    val currentBackStackEntry =
        navController.previousBackStackEntry ?: navController.currentBackStackEntry
    val childName = currentBackStackEntry?.savedStateHandle?.get<String>("child_name") ?: "Emma"
    val childAge = currentBackStackEntry?.savedStateHandle?.get<Int>("child_age") ?: 6

    val selectedGames = remember {
        mutableStateListOf<String>()
    }

    val allGames = listOf(
        GameOption("Memory Game", "🃏", "Improves concentration"),
        GameOption("Puzzle Game", "🧩", "Builds problem-solving skills"),
        GameOption("Balloon Game", "🎈", "Fun active play"),
        GameOption("Simon Says", "👆", "Improves listening skills"),
        GameOption("Follow the Leader", "🚶", "Movement and coordination"),
        GameOption("Guess the Emotion", "😊", "Emotional learning"),
        GameOption("Team Challenge", "🤝", "Teamwork and confidence"),
        GameOption("Calm Focus Game", "🧘", "Relaxation and attention"),
        GameOption("Coloring Game", "🎨", "Creativity and calm"),
        GameOption("Treasure Hunt", "🗺️", "Exploration and curiosity"),
        GameOption("Story Game", "📖", "Imagination and language"),
        GameOption("Role Play", "🎭", "Social and creative skills"),
        GameOption("Dance Freeze", "💃", "Movement and rhythm"),
        GameOption("Hide and Seek", "🙈", "Excitement and exploration"),
        GameOption("Animal Guessing Game", "🐾", "Fun learning and imagination"),
        GameOption("Building Challenge", "🧱", "Creative construction play"),
        GameOption("Mini Chef Game", "👩‍🍳", "Pretend cooking and fun"),
        GameOption("Space Mission Game", "🚀", "Adventure and imagination"),
        GameOption("Superhero Mission", "🦸", "Confidence and pretend play"),
        GameOption("Music Guessing Game", "🎵", "Listening and memory"),
        GameOption("Obstacle Course", "🏃", "Active movement and coordination"),
        GameOption("Shadow Game", "🌙", "Calm imaginative play"),
        GameOption("Treasure Game", "💎", "Adventure and discovery"),
        GameOption("Train Game", "🚂", "Imagination and sequencing"),
        GameOption("Doctor Game", "🩺", "Empathy and role play"),
        GameOption("Robot Game", "🤖", "Creative building fun"),
        GameOption("Pirate Game", "🏴‍☠️", "Adventure and imagination"),
        GameOption("Camping Game", "⛺", "Cozy pretend play"),
        GameOption("Monster Shapes", "👾", "Creative drawing fun"),
        GameOption("Jungle Mission", "🌿", "Exploration and movement"),
        GameOption("Color Detective", "🌈", "Observation and learning"),
        GameOption("Castle Builder", "🏰", "Creative construction"),
        GameOption("Photo Story Game", "📸", "Storytelling and imagination"),
        GameOption("Bakery Shop", "🧁", "Pretend play and fun")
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
            HeaderSection(
                childName = childName,
                childAge = childAge,
                onBack = { navController.popBackStack() }
            )

            Spacer(modifier = Modifier.height(18.dp))

            SharedTopTabs(selectedTab = "games")

            Spacer(modifier = Modifier.height(18.dp))

            GamesSelectionCard(
                allGames = allGames,
                selectedGames = selectedGames,
                onToggle = { title ->
                    if (selectedGames.contains(title)) {
                        selectedGames.remove(title)
                    } else {
                        selectedGames.add(title)
                    }
                }
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    navController.currentBackStackEntry?.savedStateHandle?.set(
                        "selected_games",
                        ArrayList(selectedGames)
                    )
                    navController.navigate(Routes.ACTIVITIES)
                },
                enabled = selectedGames.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(66.dp),
                shape = RoundedCornerShape(32.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    contentColor = Color.White,
                    disabledContainerColor = Color.Transparent
                ),
                contentPadding = PaddingValues()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = if (selectedGames.isNotEmpty()) {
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
                        text = "Next",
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
private fun HeaderSection(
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
                imageVector = Icons.Default.ArrowBack,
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
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)
            ) {
                Text(
                    text = "Let’s find fun games\nfor your child ✨",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Tell me what your child is interested in today!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(16.dp))

                ChildInfoCard(
                    childName = childName,
                    childAge = childAge
                )
            }
        }
    }
}

@Composable
private fun ChildInfoCard(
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
                Box(contentAlignment = Alignment.Center) {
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
                    text = "Based on your choices, we'll suggest fun games that match $childName's favorite activities.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GamesSelectionCard(
    allGames: List<GameOption>,
    selectedGames: List<String>,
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
            allGames.forEach { item ->
                GameCheckboxItem(
                    modifier = Modifier.fillMaxWidth(),
                    title = item.title,
                    emoji = item.emoji,
                    subtitle = item.subtitle,
                    checked = selectedGames.contains(item.title),
                    onClick = { onToggle(item.title) }
                )
            }
        }
    }
}
@Composable
private fun GameCheckboxItem(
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