package com.example.parentingsupport.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.parentingsupport.data.UserPrefs
import com.example.parentingsupport.navigation.Routes
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(navController: NavController) {
    val context = LocalContext.current
    val prefs = remember { UserPrefs(context) }
    val scope = rememberCoroutineScope()

    val email by prefs.email.collectAsState(initial = "")

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Ești logat ca:")
            Spacer(Modifier.height(8.dp))
            Text(email, style = MaterialTheme.typography.headlineSmall)

            Spacer(Modifier.height(24.dp))

            Button(onClick = {
                scope.launch {
                    prefs.logout()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.HOME) { inclusive = true }
                    }
                }
            }) {
                Text("Logout")
            }
        }
    }
}