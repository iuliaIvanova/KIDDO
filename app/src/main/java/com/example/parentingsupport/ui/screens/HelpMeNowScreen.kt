package com.example.parentingsupport.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import com.example.parentingsupport.data.ai.CrisisRepository

private val HelpBg = Color(0xFFF8F3EC)
private val HelpCardWhite = Color(0xFFFFFCFA)
private val HelpTextPrimary = Color(0xFF453A73)
private val HelpTextSecondary = Color(0xFF6F698A)
private val HelpPurple = Color(0xFF8E7AE6)
private val HelpPurpleLight = Color(0xFFB9A8F3)
private val HelpPinkCard = Color(0xFFF7DDE0)
private val HelpLavenderBox = Color(0xFFECE2FF)
private val HelpRedSoft = Color(0xFFE96D63)


@Composable
fun HelpMeNowScreen(navController: NavController) {

    var message by remember { mutableStateOf("") }
    var aiResponse by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HelpBg)
            .verticalScroll(rememberScrollState())
            .padding(WindowInsets.safeDrawing.asPaddingValues())
            .imePadding()
            .padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        TopBar(onBack = { navController.popBackStack() })

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Help Me Now",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = HelpTextPrimary
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Get instant support when you need it most",
                    style = MaterialTheme.typography.bodyLarge,
                    color = HelpTextSecondary
                )
            }

            CrisisBadge()
        }

        Spacer(modifier = Modifier.height(18.dp))

        HeroSupportCard()

        Spacer(modifier = Modifier.height(18.dp))

        InputSupportCard(
            value = message,
            onValueChange = { newText ->
                if (newText.length <= 500) {
                    message = newText
                }
            },
            onSubmit = {
                if (message.isBlank()) {
                    errorMessage = "Please describe what is happening."
                    return@InputSupportCard
                }

                isLoading = true
                errorMessage = null
                aiResponse = ""

                scope.launch {
                    try {
                        val result = CrisisRepository().getHelp(message.trim())
                        aiResponse = result
                    } catch (e: Exception) {
                        errorMessage = e.message ?: "Something went wrong."
                    } finally {
                        isLoading = false
                    }
                }
            },
            isLoading = isLoading
        )

        Spacer(modifier = Modifier.height(18.dp))

        if (isLoading) {
            ResponseCard(
                text = "One moment... I'm preparing support for you 💛"
            )
            Spacer(modifier = Modifier.height(18.dp))
        }

        errorMessage?.let { error ->
            ResponseCard(
                text = "Something went wrong: $error"
            )
            Spacer(modifier = Modifier.height(18.dp))
        }

        if (aiResponse.isNotBlank()) {
            ResponseCard(
                text = aiResponse
            )
            Spacer(modifier = Modifier.height(18.dp))
        }

        QuickSupportSection(
            onTopicClick = { topic ->
                message = topic
            }
        )

        Spacer(modifier = Modifier.height(18.dp))

        ReminderCard()

        Spacer(modifier = Modifier.height(18.dp))
    }
}

@Composable
private fun TopBar(onBack: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = HelpTextPrimary
            )
        }
    }
}

@Composable
private fun CrisisBadge() {
    Box(
        modifier = Modifier
            .background(
                color = Color(0xFFFBE2E1),
                shape = RoundedCornerShape(24.dp)
            )
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Text(
            text = "🚨 Crisis Support",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = HelpRedSoft
        )
    }
}

@Composable
private fun HeroSupportCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        colors = CardDefaults.cardColors(containerColor = HelpPinkCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(110.dp),
                    shape = RoundedCornerShape(26.dp),
                    color = Color(0xFFFFF3F2)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "🫂",
                            style = MaterialTheme.typography.displayMedium
                        )
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Is your child overwhelmed right now?",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = HelpRedSoft
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "You're not alone. Let's handle this together.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = HelpTextPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = HelpLavenderBox,
                        shape = RoundedCornerShape(24.dp)
                    )
                    .padding(16.dp)
            ) {
                Column {
                    Text(
                        text = "✨ Powered by AI • Private & Supportive",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = HelpTextPrimary
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Fast, calm support you can use in seconds.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = HelpTextPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun InputSupportCard(
    value: String,
    onValueChange: (String) -> Unit,
    onSubmit: () -> Unit,
    isLoading: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        colors = CardDefaults.cardColors(containerColor = HelpCardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Text(
                text = "What’s happening right now?",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = HelpTextPrimary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Tell me what's going on and I’ll help you",
                style = MaterialTheme.typography.bodyLarge,
                color = HelpTextSecondary
            )

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(135.dp)
                    .background(
                        color = Color.White,
                        shape = RoundedCornerShape(22.dp)
                    )
                    .padding(16.dp)
            ) {
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier.fillMaxSize(),
                    textStyle = TextStyle(
                        color = HelpTextPrimary,
                        fontSize = MaterialTheme.typography.bodyLarge.fontSize
                    ),
                    decorationBox = { innerTextField ->
                        Box(modifier = Modifier.fillMaxSize()) {
                            if (value.isEmpty()) {
                                Text(
                                    text = "Example: He’s screaming and won’t stop, I don’t know what to do...",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = HelpTextSecondary
                                )
                            }
                            innerTextField()
                        }
                    }
                )

                Text(
                    text = "${value.length}/500",
                    style = MaterialTheme.typography.bodyMedium,
                    color = HelpTextSecondary,
                    modifier = Modifier.align(Alignment.BottomEnd)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Button(
                onClick = onSubmit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                enabled = !isLoading,
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.horizontalGradient(
                                listOf(HelpPurpleLight, HelpPurple)
                            ),
                            shape = RoundedCornerShape(24.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isLoading) "⏳ Getting help..." else "✨ Help Me Right Now",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "💡 Quick support in just a few seconds",
                style = MaterialTheme.typography.bodyMedium,
                color = HelpTextSecondary,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

@Composable
private fun ResponseCard(text: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        colors = CardDefaults.cardColors(containerColor = HelpCardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Text(
                text = "Support for you 💛",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = HelpTextPrimary
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                color = HelpTextPrimary
            )
        }
    }
}

@Composable
private fun QuickSupportSection(
    onTopicClick: (String) -> Unit
) {
    Column {
        Text(
            text = "Quick Support Topics",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = HelpTextPrimary
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickTopicCard(
                modifier = Modifier.weight(1f),
                emoji = "😣",
                title = "Big Emotions",
                subtitle = "Tantrums & Meltdowns",
                background = Color(0xFFF9E7E8),
                onClick = {
                    onTopicClick("My child is having a tantrum and I need calm, step-by-step help right now.")
                }
            )

            QuickTopicCard(
                modifier = Modifier.weight(1f),
                emoji = "🌙",
                title = "Bedtime Struggles",
                subtitle = "Won’t sleep or resists",
                background = Color(0xFFF8EBDD),
                onClick = {
                    onTopicClick("My child refuses bedtime and I need gentle help right now.")
                }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickTopicCard(
                modifier = Modifier.weight(1f),
                emoji = "💔",
                title = "Separation Anxiety",
                subtitle = "Cries when we separate",
                background = Color(0xFFF0EAFE),
                onClick = {
                    onTopicClick("My child cries when we separate and I need support for this moment.")
                }
            )

            QuickTopicCard(
                modifier = Modifier.weight(1f),
                emoji = "💬",
                title = "Sibling Conflicts",
                subtitle = "Fighting & jealousy",
                background = Color(0xFFE8F1FB),
                onClick = {
                    onTopicClick("My children are fighting and I need calm guidance right now.")
                }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickTopicCard(
                modifier = Modifier.weight(1f),
                emoji = "😟",
                title = "Anxiety & Worries",
                subtitle = "Fear & nervousness",
                background = Color(0xFFEAF4E6),
                onClick = {
                    onTopicClick("My child seems anxious and worried, and I need gentle support right now.")
                }
            )

            QuickTopicCard(
                modifier = Modifier.weight(1f),
                emoji = "🎧",
                title = "Refusing & Power Struggles",
                subtitle = "Says no to everything",
                background = Color(0xFFF9F0D6),
                onClick = {
                    onTopicClick("My child is refusing everything and we are in a power struggle. Please help me respond calmly.")
                }
            )
        }
    }
}

@Composable
private fun QuickTopicCard(
    modifier: Modifier = Modifier,
    emoji: String,
    title: String,
    subtitle: String,
    background: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .heightIn(min = 128.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = background),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(46.dp),
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.5f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = emoji,
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = HelpTextPrimary
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = HelpTextSecondary
                )
            }
        }
    }
}

@Composable
private fun ReminderCard() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = Color(0xFFECE2FF),
                shape = RoundedCornerShape(24.dp)
            )
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Text(
            text = "💡 Remember: You're doing your best. Every parent needs support sometimes.",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = HelpTextPrimary
        )
    }
}