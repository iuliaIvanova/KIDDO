package com.example.parentingsupport.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.parentingsupport.navigation.Routes
import com.google.firebase.auth.FirebaseAuth

@Composable
fun JournalAllEntriesScreen(navController: NavController) {
    var entries by remember { mutableStateOf<List<JournalEntry>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var refreshKey by remember { mutableStateOf(0) }
    val context = LocalContext.current

    val userId = FirebaseAuth.getInstance().currentUser?.uid

    LaunchedEffect(userId, refreshKey) {
        if (userId == null) {
            isLoading = false
            return@LaunchedEffect
        }

        entries = JournalLocalStore
            .loadEntries(context, userId)
            .mapNotNull { it.toJournalEntry(userId) }
            .sortedByDescending { it.createdAt }

        isLoading = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(JournalBg)
            .verticalScroll(rememberScrollState())
            .padding(WindowInsets.safeDrawing.asPaddingValues())
            .padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        IconButton(onClick = { navController.popBackStack() }) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = JournalTextPrimary
            )
        }

        Text(
            text = "All journal entries",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.ExtraBold,
            color = JournalTextPrimary
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = JournalPurple)
            }
        } else {
            entries.forEach { entry ->
                JournalEntryCard(
                    entry = entry,
                    onClick = {
                        navController.navigate("${Routes.JOURNAL_ENTRY_DETAIL}/${entry.id}")
                    },
                    onDeleted = {
                        refreshKey++
                    }
                )
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}
