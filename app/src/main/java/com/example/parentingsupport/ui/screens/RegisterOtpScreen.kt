package com.example.parentingsupport.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.parentingsupport.navigation.Routes
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthProvider

private val OtpBgTop = Color(0xFFFFFAFF)
private val OtpBgBottom = Color(0xFFF2E9FF)
private val OtpPurple = Color(0xFF7B4EF3)
private val OtpPurpleSoft = Color(0xFF9E7BFF)
private val OtpText = Color(0xFF17112F)
private val OtpMuted = Color(0xFF746B95)
private val OtpBorder = Color(0xFFE7DFFF)

@Composable
fun RegisterOtpScreen(navController: NavController) {
    val auth = remember { FirebaseAuth.getInstance() }

    val verificationId = navController.previousBackStackEntry
        ?.savedStateHandle
        ?.get<String>("verificationId")

    var code by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(OtpBgTop, Color.White, OtpBgBottom)
                )
            )
            .padding(WindowInsets.safeDrawing.asPaddingValues())
            .padding(horizontal = 24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.Start
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            IconButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier.size(44.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = OtpText
                )
            }

            Spacer(modifier = Modifier.height(42.dp))

            Text(
                text = "Verify your phone",
                color = OtpText,
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Enter the 6-digit code sent by SMS.",
                color = OtpMuted,
                fontSize = 15.sp,
                lineHeight = 21.sp
            )

            Spacer(modifier = Modifier.height(34.dp))

            OutlinedTextField(
                value = code,
                onValueChange = {
                    code = it.filter { ch -> ch.isDigit() }.take(6)
                    error = null
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = {
                    Text("Verification code", color = OtpMuted)
                },
                shape = RoundedCornerShape(18.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = OtpPurple,
                    unfocusedBorderColor = OtpBorder,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    cursorColor = OtpPurple,
                    focusedTextColor = OtpText,
                    unfocusedTextColor = OtpText
                )
            )

            if (error != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = error!!,
                    color = Color(0xFFD32F2F),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    if (verificationId.isNullOrBlank()) {
                        error = "Verification session expired. Please request a new code."
                        return@Button
                    }

                    if (code.length < 6) {
                        error = "Please enter the 6-digit code."
                        return@Button
                    }

                    loading = true
                    error = null

                    val credential = PhoneAuthProvider.getCredential(
                        verificationId,
                        code
                    )

                    auth.signInWithCredential(credential)
                        .addOnSuccessListener {
                            loading = false
                            navController.navigate(Routes.REGISTER_EMAIL)
                        }
                        .addOnFailureListener {
                            loading = false
                            error = "Invalid verification code. Please try again."
                        }
                },
                enabled = !loading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues(0.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(OtpPurpleSoft, OtpPurple, Color(0xFF5D36E8))
                            ),
                            RoundedCornerShape(18.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (loading) "Verifying..." else "Verify code",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(34.dp))
        }
    }
}