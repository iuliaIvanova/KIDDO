package com.example.parentingsupport.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.parentingsupport.navigation.Routes
import com.google.firebase.auth.FirebaseAuth

@Composable
fun RegisterScreen(navController: NavController) {

    val auth = FirebaseAuth.getInstance()

    var email by remember { mutableStateOf(TextFieldValue("")) }
    var password by remember { mutableStateOf(TextFieldValue("")) }
    var loading by remember { mutableStateOf(false) }

    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 24.dp, end = 24.dp, top = 32.dp)
    ) {

        // SUCCESS
        if (successMessage != null) {
            Surface(
                color = Color(0xFFE3F7DF),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(successMessage!!, color = Color(0xFF2E7D32), fontSize = 14.sp)
                }
            }
        }

        // ERROR
        if (errorMessage != null) {
            Surface(
                color = Color(0xFFFFE5E5),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(errorMessage!!, color = Color(0xFFB00020), fontSize = 14.sp)
                }
            }
        }

        // TOP BAR
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "X",
                fontSize = 18.sp,
                color = Color(0xFF2E3A4A),
                modifier = Modifier.padding(end = 12.dp).clickable {
                    navController.popBackStack()
                }
            )

            Text(
                text = "Creează cont",
                fontSize = 18.sp,
                color = Color(0xFF2E3A4A)
            )
        }

        Divider(color = Color(0xFFE0E0E0), thickness = 1.dp)
        Spacer(Modifier.height(16.dp))

        Text(
            text = "Creează cont",
            fontSize = 30.sp,
            color = Color(0xFF1F2A3A),
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Text(
            text = "Introdu emailul și parola. Îți vom trimite un link pentru verificarea emailului.",
            fontSize = 15.sp,
            color = Color(0xFF7A8797),
            modifier = Modifier.padding(bottom = 24.dp)
        )

        OutlinedTextField(
            value = email,
            onValueChange = { email = it; errorMessage = null; successMessage = null },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            enabled = !loading
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it; errorMessage = null; successMessage = null },
            label = { Text("Parolă") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            enabled = !loading,
            visualTransformation = PasswordVisualTransformation()
        )

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = {
                val e = email.text.trim()
                val p = password.text

                if (e.isBlank() || p.isBlank()) {
                    errorMessage = "Completează email și parola."
                    return@Button
                }
                if (p.length < 6) {
                    errorMessage = "Parola trebuie să aibă minim 6 caractere."
                    return@Button
                }

                loading = true
                errorMessage = null
                successMessage = null

                auth.createUserWithEmailAndPassword(e, p)
                    .addOnSuccessListener {
                        // Trimite link de verificare
                        auth.currentUser?.sendEmailVerification()
                            ?.addOnSuccessListener {
                                loading = false
                                successMessage = "Ți-am trimis un link de verificare pe email."
                            }
                            ?.addOnFailureListener {
                                loading = false
                                errorMessage = "Nu am putut trimite emailul de verificare."
                            }
                    }
                    .addOnFailureListener { ex ->
                        loading = false
                        errorMessage = ex.message ?: "Nu am putut crea contul."
                    }
            },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4E86F7)),
            enabled = !loading
        ) {
            Text(
                text = if (loading) "Se creează..." else "Creează cont",
                fontSize = 17.sp,
                color = Color.White
            )
        }

        Spacer(Modifier.height(16.dp))

        Text(
            text = "Ai deja cont? Login",
            color = Color(0xFF3F51B5),
            fontSize = 14.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally).clickable {
                navController.navigate(Routes.LOGIN) {
                    popUpTo(Routes.REGISTER) { inclusive = true }
                }
            }
        )
    }
}