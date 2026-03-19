package com.example.parentingsupport.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CrisisScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ajută-mă acum") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            Text("Alege situația:", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(12.dp))

            CrisisOption("Copilul plânge")
            CrisisOption("Copilul nu vrea să doarmă")
            CrisisOption("Copilul e speriat")
            CrisisOption("Copilul nu vrea să mănânce")
            CrisisOption("Copilul țipă")
            CrisisOption("Copilul nu vrea la grădi")
        }
    }
}

@Composable
private fun CrisisOption(label: String) {
    Button(
        onClick = { /* MVP: după punem AI */ },
        modifier = Modifier.fillMaxWidth().height(52.dp),
        shape = RoundedCornerShape(14.dp)
    ) {
        Text(label)
    }
    Spacer(Modifier.height(10.dp))
}