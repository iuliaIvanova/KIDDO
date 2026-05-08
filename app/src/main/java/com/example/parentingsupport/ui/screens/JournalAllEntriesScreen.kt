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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.parentingsupport.navigation.Routes
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

@Composable
fun JournalAllEntriesScreen(navController: NavController) {
    var entries by remember { mutableStateOf<List<JournalEntry>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    val userId = FirebaseAuth.getInstance().currentUser?.uid ?: "guest"

    LaunchedEffect(userId) {
        FirebaseFirestore.getInstance()
            .collection("journal_entries")
            .whereEqualTo("userId", userId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { result, error ->
                if (error != null) {
                    isLoading = false
                    return@addSnapshotListener
                }

                entries = result?.documents?.map { doc ->
                    JournalEntry(
                        id = doc.id,
                        emotions = doc.get("emotions") as? List<String> ?: emptyList(),
                        note = doc.getString("note") ?: "",
                        place = doc.getString("place") ?: "",
                        whatHappened = doc.getString("whatHappened") ?: "",
                        outcome = doc.getString("outcome") ?: "",
                        intensity = doc.getString("intensity") ?: "",
                        triggers = doc.get("triggers") as? List<String> ?: emptyList(),
                        duration = doc.getString("duration") ?: "",
                        recoverySpeed = doc.getString("recoverySpeed") ?: "",
                        forecastTitle = doc.getString("forecastTitle") ?: "",
                        forecastInsight = doc.getString("forecastInsight") ?: "",
                        createdAt = doc.getLong("createdAt") ?: 0L
                    )
                } ?: emptyList()

                isLoading = false
            }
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
                JournalEntryCard(entry = entry)
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}