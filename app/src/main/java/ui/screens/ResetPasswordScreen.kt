package com.example.parentingsupport.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import com.example.parentingsupport.navigation.Routes
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException

@Composable
fun ResetPasswordScreen(navController: NavController) {

    val auth = FirebaseAuth.getInstance()

    var email by remember { mutableStateOf(TextFieldValue("")) }
    var loading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }
    var sent by remember { mutableStateOf(false) }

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
                modifier = Modifier.padding(end = 12.dp).clickable { navController.popBackStack() }
            )

            Text(text = "Resetează parola", fontSize = 18.sp, color = Color(0xFF2E3A4A))
        }

        Divider(color = Color(0xFFE0E0E0), thickness = 1.dp)
        Spacer(Modifier.height(16.dp))

        Text(
            text = "Resetează parola",
            fontSize = 30.sp,
            color = Color(0xFF1F2A3A),
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Text(
            text = "Introdu adresa ta de email. Îți vom trimite un link pentru resetarea parolei.",
            fontSize = 15.sp,
            color = Color(0xFF7A8797),
            modifier = Modifier.padding(bottom = 24.dp)
        )

        OutlinedTextField(
            value = email,
            onValueChange = { email = it; errorMessage = null; successMessage = null },
            label = { Text("Email", fontSize = 15.sp, color = Color(0xFF5E6B7C)) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            enabled = !loading,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFF1F2F45),
                unfocusedBorderColor = Color(0xFF1F2F45)
            )
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                val emailText = email.text.trim()

                if (emailText.isBlank()) {
                    errorMessage = "Introdu email-ul."
                    return@Button
                }

                loading = true
                errorMessage = null
                successMessage = null

                auth.sendPasswordResetEmail(emailText)
                    .addOnSuccessListener {
                        loading = false
                        sent = true
                        successMessage = "Ți-am trimis un link de resetare pe email."
                    }
                    .addOnFailureListener { e ->
                        loading = false
                        errorMessage = when (e) {
                            is FirebaseAuthInvalidUserException -> "Contul nu a fost găsit."
                            is FirebaseAuthInvalidCredentialsException -> "Email invalid."
                            else -> "A apărut o eroare. Încearcă din nou."
                        }
                    }
            },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4E86F7)),
            enabled = !loading && !sent
        ) {
            Text(
                text = if (loading) "Se trimite..."
                else if (sent) "Trimis"
                else "Recuperează parola",
                fontSize = 17.sp,
                color = Color.White
            )
        }
    }
}