package com.example.parentingsupport.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import com.example.parentingsupport.R
import java.util.Calendar

private val Purple = Color(0xFF7B4EF3)
private val PurpleSoft = Color(0xFF9E7BFF)
private val TextDark = Color(0xFF17112F)
private val TextMuted = Color(0xFF746B95)
private val Border = Color(0xFFE7DFFF)

enum class InsightMoment {
    MORNING, AFTERNOON, EVENING, BEDTIME
}

data class ParentingInsight(
    val title: String,
    val greeting: String,
    val mainText: String,
    val supportText: String,
    val smallNote: String,
    val imageRes: Int
)

@Composable
fun SmartInsightCard(
    parentName: String = "Parent",
    childAge: Int? = null,
    onClick: () -> Unit = {}
) {
    val moment = remember { getCurrentInsightMoment() }

    val insight = remember(moment, childAge, parentName) {
        getInsightForMomentAndAge(
            moment = moment,
            childAge = childAge,
            parentName = parentName
        )
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 10.dp,
                shape = RoundedCornerShape(30.dp),
                ambientColor = Color(0x187B4EF3),
                spotColor = Color(0x187B4EF3)
            ),
        shape = RoundedCornerShape(30.dp),
        border = BorderStroke(1.dp, Border),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCFF))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color.White,
                            Color(0xFFFFFBF6),
                            Color(0xFFF7EEFF)
                        )
                    )
                )
                .padding(20.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .background(Color(0xFFEDE3FF), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lightbulb,
                            contentDescription = null,
                            tint = Purple,
                            modifier = Modifier.size(27.dp)
                        )
                    }

                    Spacer(Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = insight.title,
                            color = TextDark,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold
                        )

                        Spacer(Modifier.height(8.dp))

                        Surface(
                            shape = RoundedCornerShape(50.dp),
                            color = Color(0xFFF0E6FF)
                        ) {
                            Text(
                                text = insight.greeting,
                                color = Purple,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }

                    if (childAge != null) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color(0xFFF2E9FF),
                            border = BorderStroke(1.dp, Border)
                        ) {
                            Text(
                                text = "For ages\n$childAge",
                                color = TextDark,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(26.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = insight.mainText,
                            color = TextDark,
                            fontSize = 19.sp,
                            lineHeight = 27.sp,
                            fontWeight = FontWeight.ExtraBold
                        )

                        Spacer(Modifier.height(12.dp))

                        Text(
                            text = insight.supportText,
                            color = TextMuted,
                            fontSize = 14.sp,
                            lineHeight = 21.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Spacer(Modifier.width(10.dp))

                    Image(
                        painter = painterResource(id = insight.imageRes),
                        contentDescription = null,
                        modifier = Modifier
                            .size(145.dp)
                            .clip(RoundedCornerShape(35.dp)),
                        contentScale = ContentScale.Crop
                    )
                }

                Spacer(Modifier.height(16.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = Color.White.copy(alpha = 0.78f),
                    border = BorderStroke(1.dp, Border)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 15.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .background(Color(0xFFF1E7FF),RoundedCornerShape(32.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Favorite,
                                contentDescription = null,
                                tint = Purple,
                                modifier = Modifier.size(21.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Text(
                            text = insight.smallNote,
                            color = TextDark,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            text = "✧✦",
                            color = PurpleSoft,
                            fontSize = 17.sp
                        )
                    }
                }
            }
        }
    }
}
private fun getCurrentInsightMoment(): InsightMoment {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

    return when (hour) {
        in 5..11 -> InsightMoment.MORNING
        in 12..16 -> InsightMoment.AFTERNOON
        in 17..20 -> InsightMoment.EVENING
        else -> InsightMoment.BEDTIME
    }
}

private fun getDailyImage(images: List<Int>): Int {
    val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
    return images[dayOfYear % images.size]
}

private fun getInsightForMomentAndAge(
    moment: InsightMoment,
    childAge: Int?,
    parentName: String
): ParentingInsight {
    val dailyText = getDailyParentingInsightText(
        moment = moment,
        childAge = childAge
    )

    val morningImages = listOf(
        R.drawable.morning1,
        R.drawable.morning2,
        R.drawable.morning3,
        R.drawable.morning4,
        R.drawable.morning5,
        R.drawable.morninng6
    )

    val afternoonImages = listOf(
        R.drawable.aft1,
        R.drawable.aft2,
        R.drawable.aft3,
        R.drawable.aft4,
        R.drawable.aft5
    )

    val eveningImages = listOf(
        R.drawable.ev1,
        R.drawable.ev2,
        R.drawable.ev3,
        R.drawable.ev4,
        R.drawable.evi5,
        R.drawable.ev6
    )

    return when (moment) {
        InsightMoment.MORNING -> ParentingInsight(
            title = "Morning Insight",
            greeting = "☀️ Good morning, $parentName! ☀️",
            mainText = dailyText.mainText,
            supportText = dailyText.supportText,
            smallNote = dailyText.smallNote,
            imageRes = getDailyImage(morningImages)
        )

        InsightMoment.AFTERNOON -> ParentingInsight(
            title = "Afternoon Insight",
            greeting = "🌼 Afternoon check-in",
            mainText = dailyText.mainText,
            supportText = dailyText.supportText,
            smallNote = dailyText.smallNote,
            imageRes = getDailyImage(afternoonImages)
        )

        InsightMoment.EVENING -> ParentingInsight(
            title = "Evening Insight",
            greeting = " Slow evening moment",
            mainText = dailyText.mainText,
            supportText = dailyText.supportText,
            smallNote = dailyText.smallNote,
            imageRes = getDailyImage(eveningImages)
        )

        InsightMoment.BEDTIME -> ParentingInsight(
            title = "Bedtime Insight",
            greeting = "✨ Bedtime connection",
            mainText = dailyText.mainText,
            supportText = dailyText.supportText,
            smallNote = dailyText.smallNote,
            imageRes = getDailyImage(eveningImages)
        )
    }
}