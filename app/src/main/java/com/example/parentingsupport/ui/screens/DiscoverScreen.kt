package com.example.parentingsupport.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@Composable
fun DiscoverScreen(
    navController: NavController
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF6F1E8)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Discover Nearby 🌿",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF4C3F73)
        )
    }
}