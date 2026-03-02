package com.example.parentingsupport.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.parentingsupport.LoginLogger
import com.example.parentingsupport.data.UserPrefs
import com.example.parentingsupport.navigation.Routes
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import androidx.compose.material.icons.Icons
import com.example.parentingsupport.ui.components.CenteredOutlinedTextField
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.clickable
import androidx.compose.ui.unit.sp
import android.widget.Toast
import androidx.compose.ui.Alignment
import com.example.parentingsupport.ui.screens.RegisterScreen


@Composable
fun LoginScreen(navController: NavController) {
    val context = LocalContext.current
    val prefs = remember { UserPrefs(context) }
    val scope = rememberCoroutineScope()
    val auth = remember { FirebaseAuth.getInstance() }

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Login",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // --- CÂMP EMAIL ---
        CenteredOutlinedTextField(
            value = email,
            onValueChange = { email = it; error = null },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth(),
            enabled = !loading,
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(Modifier.height(16.dp))

        // --- CÂMP PAROLĂ ---
        CenteredOutlinedTextField(
            value = password,
            onValueChange = { password = it; error = null },
            label = { Text("Parolă") },
            modifier = Modifier.fillMaxWidth(),
            enabled = !loading,
            shape = RoundedCornerShape(12.dp),
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                        contentDescription = "Toggle password visibility"
                    )
                }
            }
        )

        // --- AI UITAT PAROLA? ---
        Text(
            text = "Ai uitat parola?",
            color = Color(0xFF3F51B5),
            fontSize = 14.sp,
            modifier = Modifier
                .padding(top = 6.dp)
                .align(Alignment.End)
                .clickable {
                    navController.navigate(Routes.RESET_PASSWORD)
                }
        )

        if (error != null) {
            Spacer(Modifier.height(8.dp))
            Text(error!!, color = MaterialTheme.colorScheme.error)
        }

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = {
                val e = email.trim()
                val p = password

                if (e.isBlank() || p.isBlank()) {
                    error = "Completează email și parola."
                    return@Button
                }

                loading = true
                error = null

                auth.signInWithEmailAndPassword(e, p)
                    .addOnSuccessListener {
                        val user = auth.currentUser

                        // ✅ dacă emailul NU e verificat, nu intră în aplicație
                        if (user != null && !user.isEmailVerified) {
                            auth.signOut()
                            loading = false
                            error = "Te rog verifică emailul înainte să te loghezi."
                            return@addOnSuccessListener
                        }

                        LoginLogger.logLoginEvent()

                        scope.launch {
                            prefs.login(e)
                            loading = false
                            navController.navigate(Routes.PARENT_HOME){
                                popUpTo(Routes.LOGIN) { inclusive = true }
                            }
                        }
                    }
                    .addOnFailureListener { ex ->
                        loading = false
                        error = ex.message ?: "Login eșuat."
                    }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            enabled = !loading,
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(if (loading) "Se autentifică..." else "Autentificare")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Creează cont",
            color = Color(0xFF3F51B5),
            fontSize = 14.sp,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .clickable {
                    navController.navigate(Routes.REGISTER_NAME)
                }
        )
    }
}
