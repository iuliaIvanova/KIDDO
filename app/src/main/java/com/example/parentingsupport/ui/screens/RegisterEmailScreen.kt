package com.example.parentingsupport.ui.screens

import android.util.Patterns
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.parentingsupport.navigation.Routes
import com.example.parentingsupport.viewmodel.RegisterViewModel

private val BeigeBackground = Color(0xFFFBF7FF)
private val PurpleSoft = Color(0xFF8E6AF7)
private val PurpleStrong = Color(0xFF5E35E8)
private val PurpleLight = Color(0xFFEFE7FF)
private val TextDark = Color(0xFF191336)
private val TextMuted = Color(0xFF82789E)

@Composable
fun RegisterEmailScreen(
    navController: NavController,
    vm: RegisterViewModel = viewModel()
) {
    val state by vm.uiState.collectAsState()

    val step = 3
    val totalSteps = 3

    var triedContinue by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }

    val emailValid = Patterns.EMAIL_ADDRESS.matcher(state.email.trim()).matches()
    val passwordValid = state.password.length >= 8

    val canContinue = emailValid && passwordValid && !state.isLoading

    val buttonAlpha by animateFloatAsState(
        targetValue = if (canContinue) 1f else 0.45f,
        label = "buttonAlpha"
    )

    val buttonScale by animateFloatAsState(
        targetValue = if (canContinue) 1f else 0.98f,
        label = "buttonScale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BeigeBackground)
    ) {
        Box(
            modifier = Modifier
                .size(170.dp)
                .align(Alignment.TopEnd)
                .offset(x = 55.dp, y = (-45).dp)
                .background(Color(0xFFE2D2FF), CircleShape)
        )

        Box(
            modifier = Modifier
                .size(150.dp)
                .align(Alignment.BottomEnd)
                .offset(x = 55.dp, y = 55.dp)
                .background(Color(0xFFEFE4FF), CircleShape)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp)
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
                    tint = TextDark
                )
            }

            Spacer(Modifier.height(24.dp))

            Text(
                text = "Step $step of $totalSteps",
                color = TextDark,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                repeat(totalSteps) { index ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(5.dp)
                            .background(
                                color = if (index < step) PurpleSoft else Color(0xFFE7DFF2),
                                shape = RoundedCornerShape(100.dp)
                            )
                    )
                }
            }

            Spacer(Modifier.height(56.dp))

            Text(
                text = "Secure your account",
                color = TextDark,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Add your email and create a strong password to finish your account.",
                color = TextMuted,
                fontSize = 15.sp,
                lineHeight = 20.sp
            )

            Spacer(Modifier.height(32.dp))

            PremiumInputField(
                value = state.email,
                onValueChange = {
                    vm.setEmail(it)
                    triedContinue = false
                },
                placeholder = "Email address",
                leadingIcon = {
                    Icon(Icons.Default.Email, contentDescription = null, tint = PurpleSoft)
                },
                keyboardType = KeyboardType.Email,
                isError = triedContinue && !emailValid
            )

            if (triedContinue && !emailValid) {
                ErrorText("Please enter a valid email address.")
            }

            Spacer(Modifier.height(18.dp))

            PremiumInputField(
                value = state.password,
                onValueChange = {
                    vm.setPassword(it)
                    triedContinue = false
                },
                placeholder = "Password",
                leadingIcon = {
                    Icon(Icons.Default.Lock, contentDescription = null, tint = PurpleSoft)
                },
                keyboardType = KeyboardType.Password,
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = null,
                            tint = TextMuted
                        )
                    }
                },
                isError = triedContinue && !passwordValid
            )

            if (triedContinue && !passwordValid) {
                ErrorText("Password must have at least 8 characters.")
            }

            Spacer(Modifier.height(18.dp))

            PasswordInfoCard(password = state.password)

            if (state.errorMessage != null) {
                Spacer(Modifier.height(14.dp))
                ErrorText(state.errorMessage!!)
            }

            Spacer(Modifier.weight(1f))

            Button(
                onClick = {
                    triedContinue = true

                    if (canContinue) {
                        vm.registerUser(
                            onSuccess = {
                                navController.navigate(Routes.HOME) {
                                    popUpTo(Routes.LOGIN) { inclusive = true }
                                }
                            }
                        )
                    }
                },
                enabled = !state.isLoading,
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
                    containerColor = Color.Transparent
                ),
                contentPadding = PaddingValues()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFFA27BFF), PurpleStrong)
                            ),
                            RoundedCornerShape(18.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (state.isLoading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        Text(
                            text = "Create account",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(Modifier.height(38.dp))
        }
    }
}

@Composable
private fun PremiumInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leadingIcon: @Composable () -> Unit,
    keyboardType: KeyboardType,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: @Composable (() -> Unit)? = null,
    isError: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        placeholder = {
            Text(
                text = placeholder,
                color = TextMuted,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        },
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        visualTransformation = visualTransformation,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        isError = isError,
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(18.dp),
                ambientColor = Color(0x1A8E6AF7),
                spotColor = Color(0x1A8E6AF7)
            ),
        shape = RoundedCornerShape(18.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            errorContainerColor = Color.White,

            focusedBorderColor = PurpleSoft,
            unfocusedBorderColor = Color(0xFFE4D7FF),
            errorBorderColor = MaterialTheme.colorScheme.error,

            focusedTextColor = Color(0xFF1C1635),
            unfocusedTextColor = Color(0xFF1C1635),

            focusedPlaceholderColor = TextMuted,
            unfocusedPlaceholderColor = TextMuted,

            focusedLeadingIconColor = PurpleSoft,
            unfocusedLeadingIconColor = PurpleSoft,

            cursorColor = PurpleSoft
        )
    )
}

@Composable
private fun PasswordInfoCard(password: String) {
    val hasMin = password.length >= 8
    val hasDigit = password.any { it.isDigit() }
    val hasUpper = password.any { it.isUpperCase() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.92f)),
        border = BorderStroke(1.dp, Color(0xFFE4D7FF))
    ) {
        Column(
            modifier = Modifier.padding(18.dp, vertical = 14.dp),
            Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Password strength",
                color = TextDark,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )

            RuleLine("At least 8 characters", hasMin)
            RuleLine("Contains a number", hasDigit)
            RuleLine("Contains an uppercase letter", hasUpper)
        }
    }
}

@Composable
private fun RuleLine(text: String, checked: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = null,
            tint = if (checked) PurpleSoft else Color(0xFFD8CFF0),
            modifier = Modifier.size(18.dp)
        )

        Spacer(Modifier.width(10.dp))

        Text(
            text = text,
            color = if (checked) TextDark else TextMuted,
            fontSize = 13.sp,
            fontWeight = if (checked) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

@Composable
private fun ErrorText(text: String) {
    Text(
        text = text,
        color = MaterialTheme.colorScheme.error,
        fontSize = 12.sp,
        modifier = Modifier.padding(top = 6.dp, start = 6.dp)
    )
}