package com.example.parentingsupport.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.shadow
import androidx.navigation.NavController
import com.example.parentingsupport.R
import com.example.parentingsupport.navigation.Routes

import kotlinx.coroutines.delay

@Composable
fun WelcomeScreen(navController: NavController) {

    // 🔥 Navigare automată după 2 secunde
    LaunchedEffect(Unit) {
        delay(2000)
        navController.navigate(Routes.LOGIN) {
            popUpTo(Routes.WELCOME) { inclusive = true }
        }
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {

        Image(
            painter = painterResource(id = R.drawable.mama_copil),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(top = 120.dp, start = 100.dp)
        ) {

            Box {

                Box(
                    modifier = Modifier
                        .background(
                            color = Color(0xFF6D4C41),
                            shape = RoundedCornerShape(19.dp)
                        )
                        .padding(horizontal = 40.dp, vertical = 28.dp)
                ) {
                    Text(
                        text = "ACUM GRIJA\nARE UN NUME",
                        color = Color.White,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Box(
                    modifier = Modifier
                        .size(width = 80.dp, height = 40.dp)
                        .offset(x = 189.dp, y = 85.dp)
                        .background(
                            color = Color(0xFFE8D8C3),
                            shape = RoundedCornerShape(18.dp)
                        )
                ) {

                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .shadow(elevation = 8.dp, shape = CircleShape)
                                .background(Color.White, CircleShape)
                        )
                    }
                }
            }
        }
    }
}

