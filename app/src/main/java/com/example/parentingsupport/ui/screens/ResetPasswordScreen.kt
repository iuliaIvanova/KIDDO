package com.example.parentingsupport.ui.screens

import android.util.Patterns
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException

private val ResetBg = Color(0xFFFBF7FF)
private val ResetPurple = Color(0xFF7B4EF3)
private val ResetPurpleSoft = Color(0xFF9E7BFF)
private val ResetPurpleStrong = Color(0xFF5D36E8)
private val ResetText = Color(0xFF17112F)
private val ResetMuted = Color(0xFF746B95)
private val ResetBorder = Color(0xFFE7DFFF)
private val ResetIconBg = Color(0xFFF1E9FF)

@Composable
fun ResetPasswordScreen(navController: NavController) {
    val auth = remember { FirebaseAuth.getInstance() }

    var email by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }
    var sent by remember { mutableStateOf(false) }

    val emailValid = Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
    val canSend = emailValid && !loading && !sent

    val buttonAlpha by animateFloatAsState(
        targetValue = if (canSend) 1f else 0.45f,
        label = "buttonAlpha"
    )

    val buttonScale by animateFloatAsState(
        targetValue = if (canSend) 1f else 0.98f,
        label = "buttonScale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ResetBg)
    ) {
        Box(
            modifier = Modifier
                .size(180.dp)
                .align(Alignment.TopEnd)
                .offset(x = 58.dp, y = (-58).dp)
                .background(Color(0xFFE6D6FF), CircleShape)
        )

        Box(
            modifier = Modifier
                .size(155.dp)
                .align(Alignment.BottomEnd)
                .offset(x = 54.dp, y = 54.dp)
                .background(Color(0xFFEFE4FF), CircleShape)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            IconButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = ResetText
                )
            }

            Spacer(Modifier.height(36.dp))

            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(ResetIconBg, RoundedCornerShape(22.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (sent) Icons.Default.MarkEmailRead else Icons.Default.Email,
                    contentDescription = null,
                    tint = ResetPurple,
                    modifier = Modifier.size(30.dp)
                )
            }

            Spacer(Modifier.height(24.dp))

            Text(
                text = if (sent) "Check your email" else "Forgot password?",
                color = ResetText,
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Spacer(Modifier.height(10.dp))

            Text(
                text = if (sent)
                    "We sent a password reset link to your email address."
                else
                    "Enter your email and we’ll send you a secure link to reset your password.",
                color = ResetMuted,
                fontSize = 15.sp,
                lineHeight = 21.sp
            )

            Spacer(Modifier.height(34.dp))

            PremiumResetEmailField(
                value = email,
                onValueChange = {
                    email = it
                    errorMessage = null
                    successMessage = null
                    sent = false
                },
                isError = errorMessage != null
            )

            if (email.isNotBlank() && !emailValid && errorMessage == null) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Please enter a valid email address.",
                    color = Color(0xFFD32F2F),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            if (errorMessage != null) {
                Spacer(Modifier.height(14.dp))
                MessageCard(
                    text = errorMessage!!,
                    success = false
                )
            }

            if (successMessage != null) {
                Spacer(Modifier.height(14.dp))
                MessageCard(
                    text = successMessage!!,
                    success = true
                )
            }

            Spacer(Modifier.weight(1f))

            Button(
                onClick = {
                    val emailText = email.trim()

                    if (emailText.isBlank()) {
                        errorMessage = "Please enter your email address."
                        return@Button
                    }

                    if (!emailValid) {
                        errorMessage = "Please enter a valid email address."
                        return@Button
                    }

                    loading = true
                    errorMessage = null
                    successMessage = null

                    auth.sendPasswordResetEmail(emailText)
                        .addOnSuccessListener {
                            loading = false
                            sent = true
                            successMessage = "Password reset link sent successfully."
                        }
                        .addOnFailureListener { e ->
                            loading = false
                            errorMessage = when (e) {
                                is FirebaseAuthInvalidUserException -> "No account was found for this email."
                                is FirebaseAuthInvalidCredentialsException -> "This email address is invalid."
                                else -> "Something went wrong. Please try again."
                            }
                        }
                },
                enabled = !loading && !sent,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .graphicsLayer {
                        alpha = buttonAlpha
                        scaleX = buttonScale
                        scaleY = buttonScale
                    },
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent
                ),
                contentPadding = PaddingValues(0.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    ResetPurpleSoft,
                                    ResetPurple,
                                    ResetPurpleStrong
                                )
                            ),
                            RoundedCornerShape(18.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (loading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(23.dp)
                        )
                    } else {
                        Text(
                            text = if (sent) "Link sent" else "Send reset link",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            Text(
                text = "Back to sign in",
                color = ResetPurple,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .clickable { navController.popBackStack() }
                    .padding(8.dp)
            )

            Spacer(Modifier.height(18.dp))
        }
    }
}

@Composable
private fun PremiumResetEmailField(
    value: String,
    onValueChange: (String) -> Unit,
    isError: Boolean
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        placeholder = {
            Text(
                text = "Email address",
                color = ResetMuted,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        },
        leadingIcon = {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(ResetIconBg, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Email,
                    contentDescription = null,
                    tint = ResetPurple,
                    modifier = Modifier.size(18.dp)
                )
            }
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        isError = isError,
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .shadow(
                elevation = 7.dp,
                shape = RoundedCornerShape(18.dp),
                ambientColor = Color(0x12000000),
                spotColor = Color(0x12000000)
            ),
        shape = RoundedCornerShape(18.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            errorContainerColor = Color.White,

            focusedBorderColor = ResetPurple,
            unfocusedBorderColor = ResetBorder,
            errorBorderColor = Color(0xFFD32F2F),

            focusedTextColor = ResetText,
            unfocusedTextColor = ResetText,

            focusedPlaceholderColor = ResetMuted,
            unfocusedPlaceholderColor = ResetMuted,

            cursorColor = ResetPurple
        )
    )
}

@Composable
private fun MessageCard(
    text: String,
    success: Boolean
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = if (success) Color(0xFFEAF8EF) else Color(0xFFFFEFEF),
        border = BorderStroke(
            1.dp,
            if (success) Color(0xFFBFE7CC) else Color(0xFFFFC7C7)
        )
    ) {
        Text(
            text = text,
            color = if (success) Color(0xFF2E7D32) else Color(0xFFD32F2F),
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            lineHeight = 19.sp,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
        )
    }
}