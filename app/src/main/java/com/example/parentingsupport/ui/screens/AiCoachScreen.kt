package com.example.parentingsupport.ui.screens

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.runtime.rememberCoroutineScope
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

private val BgTop = Color(0xFFFBF8FF)
private val BgBottom = Color(0xFFFFFFFF)
private val Ink = Color(0xFF090B56)
private val Muted = Color(0xFF8580B1)
private val Purple = Color(0xFF8B49F5)
private val PurpleDeep = Color(0xFF612BE4)
private val Lavender = Color(0xFFEBDDFF)
private val Line = Color(0xFFEDE8F8)
private val White = Color(0xFFFFFFFF)

private data class CoachCategory(
    val label: String,
    val icon: String,
    val bg: Color
)

private data class RecentQuestion(
    val icon: String,
    val bg: Color,
    val text: String
)

private data class HistoryItem(
    val question: String,
    val time: String,
    val createdAt: Long = System.currentTimeMillis()
)

private data class ConversationTurn(
    val question: String,
    val answer: String? = null,
    val error: String? = null,
    val isLoading: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Composable
fun AiCoachScreen(navController: NavController) {
    val context = LocalContext.current
    val currentUser = FirebaseAuth.getInstance().currentUser
    val historyOwnerId = currentUser?.uid ?: currentUser?.email.orEmpty().lowercase().ifBlank { "guest" }

    var input by remember { mutableStateOf("") }
    var showAllRecent by remember { mutableStateOf(false) }
    var showAllHistory by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var aiAnswer by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var activeConversationCreatedAt by remember { mutableStateOf<Long?>(null) }
    var selectedHistoryItem by remember { mutableStateOf<HistoryItem?>(null) }

    val history = remember { mutableStateListOf<HistoryItem>() }
    val conversation = remember { mutableStateListOf<ConversationTurn>() }
    val selectedHistoryConversation = remember { mutableStateListOf<ConversationTurn>() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(historyOwnerId) {
        history.clear()
        history.addAll(AiCoachHistoryLocalStore.load(context, historyOwnerId))
    }

    fun sendToAi(question: String) {
        val clean = question.trim()
        if (clean.isEmpty() || isLoading) return

        val previousTurns = conversation
            .filter { !it.isLoading && it.answer != null }
            .takeLast(8)

        val conversationCreatedAt = activeConversationCreatedAt ?: System.currentTimeMillis()
        activeConversationCreatedAt = conversationCreatedAt
        val historyIndex = history.indexOfFirst { it.createdAt == conversationCreatedAt }
        val historyItem = HistoryItem(clean, "Now", conversationCreatedAt)
        if (historyIndex >= 0) {
            history[historyIndex] = historyItem
            if (historyIndex != 0) {
                history.removeAt(historyIndex)
                history.add(0, historyItem)
            }
        } else {
            history.add(0, historyItem)
        }
        AiCoachHistoryLocalStore.save(context, historyOwnerId, history)

        val pendingTurn = ConversationTurn(question = clean)
        conversation.add(pendingTurn)
        AiCoachHistoryLocalStore.saveConversation(
            context,
            historyOwnerId,
            conversationCreatedAt,
            conversation
        )

        input = ""
        aiAnswer = null
        errorMessage = null
        isLoading = true

        scope.launch {
            val result = askAiCoach(clean, previousTurns)
            val turnIndex = conversation.indexOfFirst {
                it.createdAt == pendingTurn.createdAt && it.isLoading
            }

            isLoading = false

            if (result.isSuccess) {
                val answer = result.getOrNull().orEmpty()
                aiAnswer = answer
                if (turnIndex >= 0) {
                    conversation[turnIndex] = conversation[turnIndex].copy(
                        answer = answer,
                        isLoading = false
                    )
                    AiCoachHistoryLocalStore.saveConversation(
                        context,
                        historyOwnerId,
                        conversationCreatedAt,
                        conversation
                    )
                }
            } else {
                val message = result.exceptionOrNull()?.message
                    ?: "I could not get an answer. Please check if the AI Coach server is running."
                errorMessage = message
                if (turnIndex >= 0) {
                    conversation[turnIndex] = conversation[turnIndex].copy(
                        error = message,
                        isLoading = false
                    )
                    AiCoachHistoryLocalStore.saveConversation(
                        context,
                        historyOwnerId,
                        conversationCreatedAt,
                        conversation
                    )
                }
            }
        }
    }

    val hasActiveConversation = conversation.isNotEmpty()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(BgTop, BgBottom)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .padding(horizontal = 18.dp)
                .padding(bottom = if (hasActiveConversation) 118.dp else 22.dp)
        ) {
            CoachHeader(onBack = { navController.popBackStack() })
            HeroCard()

            if (!hasActiveConversation) {
                        AskBar(
                            value = input,
                            onValueChange = { input = it },
                            onSend = { sendToAi(input) },
                            topPadding = 0.dp
                        )
            }

            ConversationSection(turns = conversation)

            CategoryRow(onCategoryClick = { question -> input = question })

            RecentQuestionsExpanded(
                showAll = showAllRecent,
                onQuestionClick = { question -> input = question },
                onSeeAllClick = { showAllRecent = !showAllRecent }
            )

            HistorySection(
                history = history,
                onHistoryClick = { item ->
                    selectedHistoryItem = item
                    selectedHistoryConversation.clear()
                    selectedHistoryConversation.addAll(
                        AiCoachHistoryLocalStore.loadConversation(
                            context,
                            historyOwnerId,
                            item.createdAt
                        )
                    )
                    showAllHistory = true
                },
                onSeeAllClick = {
                    selectedHistoryItem = null
                    selectedHistoryConversation.clear()
                    showAllHistory = true
                }
            )
        }

        if (hasActiveConversation) {
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth(),
                color = BgBottom,
                shadowElevation = 14.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 18.dp, vertical = 8.dp)
                ) {
                    AskBar(
                        value = input,
                        onValueChange = { input = it },
                        onSend = { sendToAi(input) }
                    )
                }
            }
        }

        if (showAllHistory) {
            HistoryLibraryOverlay(
                history = history,
                selectedItem = selectedHistoryItem,
                selectedTurns = selectedHistoryConversation,
                onClose = {
                    showAllHistory = false
                    selectedHistoryItem = null
                    selectedHistoryConversation.clear()
                },
                onBackToList = {
                    selectedHistoryItem = null
                    selectedHistoryConversation.clear()
                },
                onSelect = { item ->
                    selectedHistoryItem = item
                    selectedHistoryConversation.clear()
                    selectedHistoryConversation.addAll(
                        AiCoachHistoryLocalStore.loadConversation(
                            context,
                            historyOwnerId,
                            item.createdAt
                        )
                    )
                }
            )
        }
    }
}

private const val AiCoachHistoryPrefsName = "ai_coach_history_store"
private const val AiCoachHistoryKeyPrefix = "ai_coach_history_"
private const val AiCoachConversationKeyPrefix = "ai_coach_conversation_"
private const val AiCoachHistoryLimit = 50

private object AiCoachHistoryLocalStore {
    fun load(context: Context, ownerId: String): List<HistoryItem> {
        val json = context
            .getSharedPreferences(AiCoachHistoryPrefsName, Context.MODE_PRIVATE)
            .getString(AiCoachHistoryKeyPrefix + ownerId, null)
            ?: return emptyList()

        return runCatching {
            val array = JSONArray(json)
            List(array.length()) { index ->
                val item = array.getJSONObject(index)
                HistoryItem(
                    question = item.optString("question"),
                    time = item.optString("time", "Now"),
                    createdAt = item.optLong("createdAt", 0L)
                )
            }.filter { it.question.isNotBlank() }
                .sortedByDescending { it.createdAt }
        }.getOrDefault(emptyList())
    }

    fun save(context: Context, ownerId: String, history: List<HistoryItem>) {
        val array = JSONArray()
        history
            .sortedByDescending { it.createdAt }
            .take(AiCoachHistoryLimit)
            .forEach { item ->
                array.put(
                    JSONObject()
                        .put("question", item.question)
                        .put("time", item.time)
                        .put("createdAt", item.createdAt)
                )
            }

        context
            .getSharedPreferences(AiCoachHistoryPrefsName, Context.MODE_PRIVATE)
            .edit()
            .putString(AiCoachHistoryKeyPrefix + ownerId, array.toString())
            .apply()
    }

    fun loadConversation(
        context: Context,
        ownerId: String,
        conversationCreatedAt: Long
    ): List<ConversationTurn> {
        val preferences = context.getSharedPreferences(AiCoachHistoryPrefsName, Context.MODE_PRIVATE)
        val json = context
            .getSharedPreferences(AiCoachHistoryPrefsName, Context.MODE_PRIVATE)
            .getString(conversationKey(ownerId, conversationCreatedAt), null)
            ?: preferences.getString(AiCoachConversationKeyPrefix + ownerId, null)
            ?: return emptyList()

        return runCatching {
            val array = JSONArray(json)
            List(array.length()) { index ->
                val item = array.getJSONObject(index)
                ConversationTurn(
                    question = item.optString("question"),
                    answer = item.optString("answer").takeIf { it.isNotBlank() },
                    error = item.optString("error").takeIf { it.isNotBlank() },
                    isLoading = false,
                    createdAt = item.optLong("createdAt", 0L)
                )
            }.filter { it.question.isNotBlank() }
                .sortedBy { it.createdAt }
        }.getOrDefault(emptyList())
    }

    fun saveConversation(
        context: Context,
        ownerId: String,
        conversationCreatedAt: Long,
        conversation: List<ConversationTurn>
    ) {
        val array = JSONArray()
        conversation
            .sortedBy { it.createdAt }
            .takeLast(AiCoachHistoryLimit)
            .forEach { turn ->
                array.put(
                    JSONObject()
                        .put("question", turn.question)
                        .put("answer", turn.answer.orEmpty())
                        .put("error", turn.error.orEmpty())
                        .put("createdAt", turn.createdAt)
                )
            }

        context
            .getSharedPreferences(AiCoachHistoryPrefsName, Context.MODE_PRIVATE)
            .edit()
            .putString(conversationKey(ownerId, conversationCreatedAt), array.toString())
            .apply()
    }

    private fun conversationKey(ownerId: String, conversationCreatedAt: Long): String {
        return "${AiCoachConversationKeyPrefix}${ownerId}_$conversationCreatedAt"
    }
}

@Composable
private fun ConversationSection(turns: List<ConversationTurn>) {
    if (turns.isEmpty()) return

    Column(
        modifier = Modifier.padding(top = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        turns.forEach { turn ->
            ParentQuestionBubble(question = turn.question)

            when {
                turn.isLoading -> AiThinkingBubble()
                turn.answer != null -> AiResponseBubble(answer = turn.answer)
                turn.error != null -> ConversationErrorBubble(message = turn.error)
            }
        }
    }
}

@Composable
private fun ParentQuestionBubble(question: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.86f),
            shape = RoundedCornerShape(
                topStart = 22.dp,
                topEnd = 22.dp,
                bottomStart = 22.dp,
                bottomEnd = 8.dp
            ),
            color = Purple,
            shadowElevation = 4.dp
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp)) {
                Text(
                    text = "Parent",
                    color = White.copy(alpha = 0.82f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = question,
                    color = White,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun AiThinkingBubble() {
    AiCoachBubble {
        Text(
            text = "AI Coach is thinking and preparing a personalized answer...",
            color = Muted,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun AiResponseBubble(answer: String) {
    AiCoachBubble {
        Text(
            text = "AI Coach",
            color = Purple,
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = answer,
            color = Ink,
            fontSize = 15.sp,
            lineHeight = 22.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun ConversationErrorBubble(message: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = Color(0xFFFFF3F6),
        border = BorderStroke(1.dp, Color(0xFFFFD6E1)),
        shadowElevation = 3.dp
    ) {
        Text(
            text = message,
            color = Color(0xFFB3261E),
            fontSize = 14.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Composable
private fun AiCoachBubble(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(0.92f),
        shape = RoundedCornerShape(
            topStart = 8.dp,
            topEnd = 22.dp,
            bottomStart = 22.dp,
            bottomEnd = 22.dp
        ),
        color = White,
        border = BorderStroke(1.dp, Color(0xFFEADDFC)),
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

private suspend fun askAiCoach(
    question: String,
    previousTurns: List<ConversationTurn>
): Result<String> {
    return withContext(Dispatchers.IO) {
        try {
            val url = URL("http://10.158.115.46:8001/generate-ai-coach")

            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "POST"
            connection.setRequestProperty("Content-Type", "application/json")
            connection.doOutput = true
            connection.connectTimeout = 30000
            connection.readTimeout = 180000

            val body = JSONObject()
                .put("question", buildContextualCoachQuestion(question, previousTurns))
                .toString()

            connection.outputStream.use { outputStream ->
                outputStream.write(body.toByteArray())
            }

            val responseCode = connection.responseCode

            if (responseCode in 200..299) {
                val response = connection.inputStream.bufferedReader().use { it.readText() }
                println("AI COACH RAW RESPONSE:")
                println(response)

                val json = JSONObject(response)
                val answer = json.optString("answer", "")
                println("ANSWER = $answer")

                if (answer.isNotBlank()) {
                    Result.success(answer)
                } else {
                    Result.failure(Exception("Empty response from AI Coach."))
                }
            } else {
                Result.failure(Exception("Server error: $responseCode"))
            }

        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

private fun buildContextualCoachQuestion(
    question: String,
    previousTurns: List<ConversationTurn>
): String {
    if (previousTurns.isEmpty()) return question

    val context = previousTurns.joinToString(separator = "\n\n") { turn ->
        "Parent: ${turn.question}\nAI Coach: ${turn.answer.orEmpty()}"
    }

    return """
        Continue this parenting-coach conversation naturally.

        Conversation so far:
        $context

        Parent's next message:
        $question

        Respond to the parent's latest message while using the previous conversation as context. 
        Do not restart the conversation unless the parent changes topic.
    """.trimIndent()
}

@Composable
private fun LoadingAnswerCard() {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 18.dp),
        shape = RoundedCornerShape(22.dp),
        color = White,
        border = BorderStroke(1.dp, Line),
        shadowElevation = 4.dp
    ) {
        Text(
            text = "AI Coach is preparing a safe, personalized answer...",
            color = Muted,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(18.dp)
        )
    }
}

@Composable
private fun AiAnswerCard(answer: String) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 18.dp),
        shape = RoundedCornerShape(22.dp),
        color = White,
        border = BorderStroke(1.dp, Color(0xFFEADDFC)),
        shadowElevation = 5.dp
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Text(
                text = "AI Coach answer",
                color = Purple,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = answer,
                color = Ink,
                fontSize = 15.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun ErrorCard(message: String) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 18.dp),
        shape = RoundedCornerShape(22.dp),
        color = Color(0xFFFFF3F6),
        border = BorderStroke(1.dp, Color(0xFFFFD6E1)),
        shadowElevation = 3.dp
    ) {
        Text(
            text = message,
            color = Color(0xFFB3261E),
            fontSize = 14.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(18.dp)
        )
    }
}

@Composable
private fun CoachHeader(onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HeaderButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = Ink,
                modifier = Modifier.size(26.dp)
            )
        }

        Column(
            modifier = Modifier
                .padding(start = 12.dp, top = 12.dp)
                .weight(1f)
        ) {
            Text(
                text = "AI Coach",
                color = Ink,
                fontSize = 27.sp,
                lineHeight = 30.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "Your parenting assistant 💜",
                color = Muted,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.size(12.dp))
    }
}

@Composable
private fun HeaderButton(
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.size(42.dp)
    ) {
        content()
    }
}

@Composable
private fun HeroCard() {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(252.dp)
            .shadow(10.dp, RoundedCornerShape(24.dp), clip = false),
        shape = RoundedCornerShape(24.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, Color(0xFFF4DFFF))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFFFFF9FF), Color(0xFFF6E3FF), Color(0xFFFDEEFF))
                    )
                )
                .padding(start = 20.dp, top = 20.dp, bottom = 18.dp)
        ) {
            HeroGlow()
            Sparkle(x = 186.dp, y = 30.dp, size = 24.sp)
            Sparkle(x = 190.dp, y = 86.dp, size = 17.sp)
            Sparkle(x = 340.dp, y = 154.dp, size = 18.sp)
            Sparkle(x = 318.dp, y = 49.dp, size = 20.sp, color = Color.White)

            Column(modifier = Modifier.width(184.dp)) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFFEEDBFF),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.85f))
                ) {
                    Text(
                        text = "PARENTING ASSISTANT",
                        color = Purple,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                    )
                }

                Spacer(modifier = Modifier.height(13.dp))

                Text(
                    text = "Expert guidance\nfor every step of\nyour parenting\njourney.",
                    color = Ink,
                    fontSize = 23.sp,
                    lineHeight = 27.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Ask absolutely anything about\nyour child. Get personalized,\nexpert-backed answers 24/7.",
                    color = Ink,
                    fontSize = 11.5.sp,
                    lineHeight = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            ParentChildArt(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 20.dp)
                    .size(width = 154.dp, height = 180.dp)
            )
        }
    }
}

@Composable
private fun HeroGlow() {
    Box(
        modifier = Modifier
            .offset(x = 218.dp, y = 44.dp)
            .size(140.dp)
            .blur(15.dp)
            .clip(CircleShape)
            .background(Color(0xFFECC7FF).copy(alpha = 0.68f))
    )
    Box(
        modifier = Modifier
            .offset(x = 222.dp, y = 118.dp)
            .size(width = 150.dp, height = 56.dp)
            .blur(11.dp)
            .clip(RoundedCornerShape(40.dp))
            .background(Color.White.copy(alpha = 0.72f))
    )
}

@Composable
private fun Sparkle(x: Dp, y: Dp, size: androidx.compose.ui.unit.TextUnit, color: Color = Color(0xFFB277EC)) {
    Text(
        text = "✦",
        color = color,
        fontSize = size,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.offset(x = x, y = y)
    )
}

@Composable
private fun ParentChildArt(modifier: Modifier = Modifier) {
    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(x = 1.dp, y = 0.dp)
                .size(72.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(Color.White, Color(0xFFD286FF), Color(0xFF9348EA))
                    )
                )
        )
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset(x = 6.dp, y = 6.dp)
                .size(width = 96.dp, height = 112.dp)
                .clip(RoundedCornerShape(58.dp))
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFFE9BDFF), Color(0xFFB05CF1), Color(0xFF7D39D9))
                    )
                )
        )
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .offset(x = 10.dp, y = 13.dp)
                .size(width = 96.dp, height = 40.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFFE6B9FF))
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-25).dp, y = 52.dp)
                .size(56.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(Color.White, Color(0xFF8B5AF9), Color(0xFF581ED1))
                    )
                )
        )
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .offset(x = (-4).dp, y = 18.dp)
                .size(width = 44.dp, height = 72.dp)
                .clip(RoundedCornerShape(32.dp))
                .background(
                    Brush.linearGradient(listOf(Color(0xFFC68CFF), Color(0xFF763BDD)))
                )
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = (-5).dp)
                .size(width = 132.dp, height = 72.dp)
                .clip(RoundedCornerShape(56.dp))
                .background(Color.White.copy(alpha = 0.22f))
        )
    }
}

@Composable
private fun AskBar(
    value: String,
    onValueChange: (String) -> Unit,
    onSend: () -> Unit,
    topPadding: Dp = 18.dp
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = topPadding)
            .height(66.dp)
            .shadow(9.dp, RoundedCornerShape(34.dp), clip = false),
        shape = RoundedCornerShape(34.dp),
        color = White,
        border = BorderStroke(
            width = if (value.isBlank()) 1.dp else 2.dp,
            color = if (value.isBlank()) Line else Purple.copy(alpha = 0.72f)
        )
    ) {
        TextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            placeholder = {
                Text(
                    text = "Write your question here...",
                    color = Muted,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            },
            trailingIcon = {
                IconButton(
                    onClick = onSend,
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(Purple, PurpleDeep)))
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send",
                        tint = White,
                        modifier = Modifier.size(27.dp)
                    )
                }
            },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = White,
                unfocusedContainerColor = White,
                disabledContainerColor = White,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                cursorColor = Purple
            ),
            textStyle = androidx.compose.ui.text.TextStyle(
                color = Ink,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold
            ),
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun CategoryRow(onCategoryClick: (String) -> Unit) {
    val categories = listOf(
        CoachCategory("Nutrition", "🍏", Color(0xFFE8F9EA)),
        CoachCategory("Sleep", "☾", Color(0xFFF0EAFF)),
        CoachCategory("Growth", "★", Color(0xFFEAF4FF)),
        CoachCategory("Education", "📖", Color(0xFFFFF0D9)),
        CoachCategory("More", "••\n••", Color(0xFFF4F0FF))
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 18.dp)
            .padding(horizontal = 4.dp)
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        categories.forEach { category ->
            val interactionSource = remember { MutableInteractionSource() }
            val pressed by interactionSource.collectIsPressedAsState()
            val cardShape = RoundedCornerShape(18.dp)
            Surface(
                modifier = Modifier
                    .size(width = 78.dp, height = 78.dp)
                    .shadow(
                        elevation = if (pressed) 2.dp else 8.dp,
                        shape = cardShape,
                        ambientColor = Purple.copy(alpha = 0.16f),
                        spotColor = Purple.copy(alpha = 0.14f)
                    )
                    .clip(cardShape)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null
                    ) { onCategoryClick(questionForCategory(category.label)) },
                shape = cardShape,
                color = if (pressed) Color(0xFFF8F1FF) else White,
                border = BorderStroke(
                    width = if (pressed) 2.dp else 1.dp,
                    color = if (pressed) Purple.copy(alpha = 0.42f) else Line
                ),
                shadowElevation = 0.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 8.dp, bottom = 7.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .size(if (pressed) 38.dp else 36.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(White.copy(alpha = 0.7f), category.bg)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = category.icon,
                            color = if (category.label == "More") Color(0xFF69659C) else Purple,
                            fontSize = if (category.label == "More") 15.sp else 22.sp,
                            lineHeight = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )
                    }
                    Text(
                        text = category.label,
                        color = Ink,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
private fun RecentQuestions(onQuestionClick: (String) -> Unit) {
    val questions = listOf(
        RecentQuestion("zzz", Color(0xFFF1E6FF), "How can I help\nwith better sleep?"),
        RecentQuestion("🍓", Color(0xFFFFEDF6), "Healthy meal\nideas?"),
        RecentQuestion("☑", Color(0xFFE9F2FF), "How do I build an\neffective routine?"),
        RecentQuestion("🥦", Color(0xFFE8F8EA), "How can I build\nmore confidence?")
    )

    SectionTitle(title = "Frequent questions", top = 28.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        questions.forEach { question ->
            Surface(
                modifier = Modifier
                    .size(width = 88.dp, height = 96.dp)
                    .clickable { onQuestionClick(question.text.replace("\n", " ")) },
                shape = RoundedCornerShape(18.dp),
                color = White,
                border = BorderStroke(1.dp, Line),
                shadowElevation = 3.dp
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(question.bg),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = question.icon,
                            color = Purple,
                            fontSize = if (question.icon == "zzz") 20.sp else 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = question.text,
                        color = Ink,
                        fontSize = 10.sp,
                        lineHeight = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun RecentQuestionsExpanded(
    showAll: Boolean,
    onQuestionClick: (String) -> Unit,
    onSeeAllClick: () -> Unit
) {
    val questions = listOf(
        RecentQuestion("zzz", Color(0xFFF1E6FF), "How can I help\nwith better sleep?"),
        RecentQuestion("🍓", Color(0xFFFFEDF6), "Healthy meal\nideas?"),
        RecentQuestion("☑", Color(0xFFE9F2FF), "How do I build an\neffective routine?"),
        RecentQuestion("🥦", Color(0xFFE8F8EA), "How can I build\nmore confidence?")
    ) + if (showAll) {
        listOf(
            RecentQuestion("🧩", Color(0xFFFFEDF5), "How can we make\ntransitions easier?"),
            RecentQuestion("🌙", Color(0xFFF0EAFF), "A calm evening\nsleep routine?"),
            RecentQuestion("🥕", Color(0xFFE8F9EA), "What if vegetables\nare refused?"),
            RecentQuestion("🚀", Color(0xFFEAF4FF), "How do I encourage\nindependence?")
        )
    } else {
        emptyList()
    }

    SectionTitleAction(
        title = "Frequent questions",
        top = 28.dp,
        actionText = if (showAll) "Show less" else "See all",
        onSeeAllClick = onSeeAllClick
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        questions.forEach { question ->
            FrequentQuestionCard(question = question, onQuestionClick = onQuestionClick)
        }
    }
}

@Composable
private fun FrequentQuestionCard(
    question: RecentQuestion,
    onQuestionClick: (String) -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val cardShape = RoundedCornerShape(20.dp)

    Surface(
        modifier = Modifier
            .size(width = 104.dp, height = 118.dp)
            .shadow(
                elevation = if (pressed) 2.dp else 7.dp,
                shape = cardShape,
                ambientColor = Purple.copy(alpha = 0.12f),
                spotColor = Purple.copy(alpha = 0.12f)
            )
            .clip(cardShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) { onQuestionClick(question.text.replace("\n", " ")) },
        shape = cardShape,
        color = if (pressed) Color(0xFFF9F3FF) else White,
        border = BorderStroke(
            width = if (pressed) 2.dp else 1.dp,
            color = if (pressed) Purple.copy(alpha = 0.38f) else Line
        ),
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 13.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(if (pressed) 50.dp else 48.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(White.copy(alpha = 0.72f), question.bg)
                        )
                    )
                    .border(
                        width = 1.dp,
                        color = White.copy(alpha = 0.9f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = question.icon,
                    color = Purple,
                    fontSize = if (question.icon == "zzz") 22.sp else 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
            }
            Text(
                text = question.text,
                color = Ink,
                fontSize = 11.sp,
                lineHeight = 14.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun SectionTitleAction(
    title: String,
    top: Dp,
    actionText: String = "See all",
    onSeeAllClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = top),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            color = Ink,
            fontSize = 19.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Row(
            modifier = Modifier.clickable { onSeeAllClick() },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = actionText,
                color = Purple,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = Purple,
                modifier = Modifier
                    .padding(start = 4.dp)
                    .size(20.dp)
            )
        }
    }
}

private fun questionForCategory(label: String): String {
    return when {
        label.contains("Sleep", ignoreCase = true) -> "How can I help my child sleep better?"
        label.contains("Growth", ignoreCase = true) -> "How can I support healthy development?"
        label.contains("Education", ignoreCase = true) -> "How can I support learning at home?"
        label.contains("More", ignoreCase = true) -> "What parenting tip do you recommend today?"
        else -> "What healthy nutrition ideas do you recommend?"
    }
}

@Composable
private fun HistorySection(
    history: List<HistoryItem>,
    onHistoryClick: (HistoryItem) -> Unit,
    onSeeAllClick: () -> Unit
) {
    SectionTitleAction(
        title = "Your history",
        top = 28.dp,
        onSeeAllClick = onSeeAllClick
    )

    if (history.isEmpty()) {
        EmptyHistoryCard()
    } else {
        Column(
            modifier = Modifier.padding(top = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            HistoryRow(item = history.first(), onClick = { onHistoryClick(history.first()) })
        }
    }
}

@Composable
private fun HistoryRow(
    item: HistoryItem,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val rowShape = RoundedCornerShape(20.dp)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
            .shadow(
                elevation = if (pressed) 1.dp else 5.dp,
                shape = rowShape,
                ambientColor = Purple.copy(alpha = 0.10f),
                spotColor = Purple.copy(alpha = 0.10f)
            )
            .clip(rowShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) { onClick() },
        shape = rowShape,
        color = if (pressed) Color(0xFFF9F3FF) else White,
        border = BorderStroke(
            width = if (pressed) 2.dp else 1.dp,
            color = if (pressed) Purple.copy(alpha = 0.35f) else Line
        ),
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(Color(0xFFF9F2FF), Color(0xFFEFDFFF))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text("◷", color = Purple, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
            Text(
                text = item.question,
                color = Ink,
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp)
            )
            Text(
                text = item.time,
                color = Muted,
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(end = 6.dp)
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = Purple,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun HistoryLibraryOverlay(
    history: List<HistoryItem>,
    selectedItem: HistoryItem?,
    selectedTurns: List<ConversationTurn>,
    onClose: () -> Unit,
    onBackToList: () -> Unit,
    onSelect: (HistoryItem) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFFFCF9FF)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = if (selectedItem == null) onClose else onBackToList) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null,
                        tint = Ink
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 4.dp)
                ) {
                    Text(
                        text = if (selectedItem == null) "AI Coach history" else "Saved conversation",
                        color = Ink,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = if (selectedItem == null) {
                            "All your saved conversations in one calm place"
                        } else {
                            selectedItem.question
                        },
                        color = Muted,
                        fontSize = 13.sp,
                        lineHeight = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (selectedItem == null) {
                if (history.isEmpty()) {
                    EmptyHistoryCard()
                } else {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 20.dp),
                        shape = RoundedCornerShape(28.dp),
                        color = White,
                        border = BorderStroke(1.dp, Line),
                        shadowElevation = 8.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            history.forEach { item ->
                                HistoryRow(item = item, onClick = { onSelect(item) })
                            }
                        }
                    }
                }
            } else {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 20.dp),
                    shape = RoundedCornerShape(28.dp),
                    color = White,
                    border = BorderStroke(1.dp, Line),
                    shadowElevation = 8.dp
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        if (selectedTurns.isEmpty()) {
                            Text(
                                text = "This saved conversation is not available yet.",
                                color = Muted,
                                fontSize = 14.sp,
                                lineHeight = 19.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(18.dp)
                            )
                        } else {
                            ConversationSection(turns = selectedTurns)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyHistoryCard() {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
            .height(170.dp),
        shape = RoundedCornerShape(24.dp),
        color = White,
        border = BorderStroke(1.dp, Line),
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.size(width = 140.dp, height = 82.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "✦",
                    color = Color(0xFFC39AF9),
                    fontSize = 13.sp,
                    modifier = Modifier.align(Alignment.CenterStart)
                )
                Text(
                    text = "✦",
                    color = Color(0xFFC39AF9),
                    fontSize = 13.sp,
                    modifier = Modifier.align(Alignment.CenterEnd)
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .size(width = 56.dp, height = 38.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xFFF0E4FF)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("•••", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset(y = (-2).dp)
                        .size(width = 80.dp, height = 44.dp)
                        .clip(RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp))
                        .background(
                            Brush.linearGradient(listOf(Color(0xFFB986FF), Color(0xFF7D44E9)))
                        )
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset(x = (-30).dp, y = (-15).dp)
                        .size(width = 42.dp, height = 18.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFFD9B9FF))
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset(x = 30.dp, y = (-15).dp)
                        .size(width = 42.dp, height = 18.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFFD9B9FF))
                )
            }
            Text(
                text = "No questions yet",
                color = Ink,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Ask your first question and start\nyour journey with AI Coach.",
                color = Muted,
                fontSize = 15.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun SectionTitle(title: String, top: Dp) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = top),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            color = Ink,
            fontSize = 19.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "See all",
                color = Purple,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = Purple,
                modifier = Modifier
                    .padding(start = 4.dp)
                    .size(20.dp)
            )
        }
    }
}
