package com.example.parentingsupport.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.parentingsupport.navigation.Routes
import com.example.parentingsupport.viewmodel.RegisterViewModel

private val RegisterBgTop = Color(0xFFFFFAFF)
private val RegisterBgBottom = Color(0xFFF2E9FF)
private val RegisterPurple = Color(0xFF7B4EF3)
private val RegisterPurpleSoft = Color(0xFF9E7BFF)
private val RegisterText = Color(0xFF17112F)
private val RegisterMuted = Color(0xFF746B95)
private val RegisterInput = Color.White
private val RegisterBorder = Color(0xFFE7DFFF)
private val RegisterIconBg = Color(0xFFF1E9FF)

@Composable
fun RegisterNameScreen(
    navController: NavController,
    vm: RegisterViewModel = viewModel()
) {
    val state by vm.uiState.collectAsState()
    val uriHandler = LocalUriHandler.current

    val step = 1
    val totalSteps = 3

    var triedContinue by remember { mutableStateOf(false) }

    val isNameValid = state.firstName.isNotBlank() && state.lastName.isNotBlank()
    val hasAcceptedTerms = state.acceptTerms
    val canContinue = isNameValid && hasAcceptedTerms

    val buttonAlpha by animateFloatAsState(
        targetValue = if (canContinue) 1f else 0.55f,
        label = "btnAlpha"
    )

    val buttonScale by animateFloatAsState(
        targetValue = if (canContinue) 1f else 0.98f,
        label = "btnScale"
    )

    val termsUrl = "https://example.com/terms"
    val privacyUrl = "https://example.com/privacy"

    val legalText = remember {
        buildAnnotatedString {
            append("I agree to the ")

            pushStringAnnotation(tag = "TERMS", annotation = termsUrl)
            pushStyle(
                SpanStyle(
                    color = RegisterPurple,
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = TextDecoration.Underline
                )
            )
            append("Terms & Conditions")
            pop()
            pop()

            append(" and ")

            pushStringAnnotation(tag = "PRIVACY", annotation = privacyUrl)
            pushStyle(
                SpanStyle(
                    color = RegisterPurple,
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = TextDecoration.Underline
                )
            )
            append("Privacy Policy")
            pop()
            pop()

            append(".")
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        RegisterBgTop,
                        Color.White,
                        RegisterBgBottom
                    )
                )
            )
            .padding(WindowInsets.safeDrawing.asPaddingValues())
    ) {
        Box(
            modifier = Modifier
                .size(190.dp)
                .align(Alignment.TopEnd)
                .offset(x = 72.dp, y = (-78).dp)
                .background(
                    Color(0xFFE9D9FF),
                    RoundedCornerShape(95.dp)
                )
        )

        Box(
            modifier = Modifier
                .size(150.dp)
                .align(Alignment.BottomEnd)
                .offset(x = 62.dp, y = 62.dp)
                .background(
                    Color(0xFFE9D9FF),
                    RoundedCornerShape(80.dp)
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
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
                    tint = RegisterText,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            RegisterProgressBar(
                currentStep = step,
                totalSteps = totalSteps
            )

            Spacer(modifier = Modifier.height(58.dp))

            Text(
                text = "Your name",
                color = RegisterText,
                fontSize = 25.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Tell us your name so we can personalize your experience.",
                color = RegisterMuted,
                fontSize = 15.sp,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(28.dp))

            RegisterInputField(
                value = state.firstName,
                onValueChange = {
                    vm.setFirstName(it)
                    if (triedContinue) triedContinue = false
                },
                placeholder = "First name"
            )

            Spacer(modifier = Modifier.height(18.dp))

            RegisterInputField(
                value = state.lastName,
                onValueChange = {
                    vm.setLastName(it)
                    if (triedContinue) triedContinue = false
                },
                placeholder = "Last name"
            )

            Spacer(modifier = Modifier.height(34.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = state.acceptTerms,
                    onCheckedChange = {
                        vm.setAcceptTerms(it)
                        if (triedContinue) triedContinue = false
                    },
                    modifier = Modifier.size(40.dp),
                    colors = CheckboxDefaults.colors(
                        checkedColor = RegisterPurple,
                        uncheckedColor = RegisterBorder
                    )
                )

                Spacer(modifier = Modifier.width(6.dp))

                ClickableText(
                    text = legalText,
                    style = TextStyle(
                        fontSize = 14.sp,
                        color = RegisterText,
                        lineHeight = 20.sp
                    ),
                    onClick = { offset ->
                        legalText.getStringAnnotations("TERMS", offset, offset)
                            .firstOrNull()?.let { uriHandler.openUri(it.item) }

                        legalText.getStringAnnotations("PRIVACY", offset, offset)
                            .firstOrNull()?.let { uriHandler.openUri(it.item) }
                    }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Checkbox(
                    checked = state.acceptMarketing,
                    onCheckedChange = {
                        vm.setAcceptMarketing(it)
                        if (triedContinue) triedContinue = false
                    },
                    modifier = Modifier.size(40.dp),
                    colors = CheckboxDefaults.colors(
                        checkedColor = RegisterPurple,
                        uncheckedColor = RegisterBorder
                    )
                )

                Spacer(modifier = Modifier.width(6.dp))

                Text(
                    text = "I agree to receive updates and promotional communications.",
                    color = RegisterText,
                    fontSize = 13.sp,
                    lineHeight = 20.sp
                )
            }

            if (triedContinue) {
                Spacer(modifier = Modifier.height(12.dp))

                val msg = when {
                    !isNameValid -> "Please enter your first and last name to continue."
                    !hasAcceptedTerms -> "You must accept the terms to continue."
                    else -> null
                }

                if (msg != null) {
                    Text(
                        text = msg,
                        color = Color(0xFFD32F2F),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            RegisterGradientButton(
                text = "Continue",
                enabled = true,
                alpha = buttonAlpha,
                scale = buttonScale,
                onClick = {
                    triedContinue = true
                    if (canContinue) {
                        navController.navigate(Routes.REGISTER_PHONE)
                    }
                }
            )

            Spacer(modifier = Modifier.height(34.dp))
        }
    }
}

@Composable
private fun RegisterProgressBar(
    currentStep: Int,
    totalSteps: Int
) {
    Column {
        Text(
            text = "Step $currentStep of $totalSteps",
            color = RegisterText,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            repeat(totalSteps) { index ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(5.dp)
                        .background(
                            color = if (index < currentStep)
                                RegisterPurple
                            else
                                Color(0xFFE6DFF2),
                            shape = RoundedCornerShape(50.dp)
                        )
                )
            }
        }
    }
}

@Composable
private fun RegisterInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 5.dp,
                shape = RoundedCornerShape(18.dp),
                ambientColor = Color(0x11000000),
                spotColor = Color(0x11000000)
            ),
        singleLine = true,
        shape = RoundedCornerShape(18.dp),
        prefix = {
            Box(
                modifier = Modifier
                    .padding(end = 12.dp)
                    .size(34.dp)
                    .background(
                        RegisterIconBg,
                        RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = RegisterPurple,
                    modifier = Modifier.size(17.dp)
                )
            }
        },
        placeholder = {
            Text(
                text = placeholder,
                color = RegisterMuted,
                fontSize = 15.sp
            )
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = RegisterBorder,
            unfocusedBorderColor = RegisterBorder,
            focusedContainerColor = RegisterInput,
            unfocusedContainerColor = RegisterInput,
            cursorColor = RegisterPurple,
            focusedTextColor = RegisterText,
            unfocusedTextColor = RegisterText
        )
    )
}

@Composable
private fun RegisterGradientButton(
    text: String,
    enabled: Boolean,
    alpha: Float,
    scale: Float,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp),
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
                    brush = Brush.horizontalGradient(
                        listOf(
                            RegisterPurpleSoft,
                            RegisterPurple,
                            Color(0xFF5D36E8)
                        )
                    ),
                    shape = RoundedCornerShape(18.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.graphicsLayer {
                    this.alpha = alpha
                    scaleX = scale
                    scaleY = scale
                }
            )
        }
    }
}