package com.example.parentingsupport.ui.screens

import android.util.Patterns
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.parentingsupport.navigation.Routes
import com.example.parentingsupport.viewmodel.RegisterViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterEmailScreen(
    navController: NavController,
    vm: RegisterViewModel = viewModel()
) {
    val state by vm.uiState.collectAsState()

    // Progress
    val step = 3
    val totalSteps = 3
    val progress = step.toFloat() / totalSteps.toFloat()

    // Local UI
    var triedContinue by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }

    val email = state.email
    val password = state.password

    val emailValid = remember(email) {
        Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
    }

    val passRules = remember(password) {
        PasswordRules(
            minLen = password.length >= 8,
            hasDigit = password.any { it.isDigit() },
            hasUpper = password.any { it.isUpperCase() },
            hasLower = password.any { it.isLowerCase() },
            hasSymbol = password.any { !it.isLetterOrDigit() }
        )
    }

    val strength = remember(password, passRules) {
        passRules.strength(password)
    }

    val canContinue = emailValid && passRules.minLen

    val buttonAlpha by animateFloatAsState(
        targetValue = if (canContinue) 1f else 0.45f,
        label = "btnAlpha"
    )
    val buttonScale by animateFloatAsState(
        targetValue = if (canContinue) 1f else 0.98f,
        label = "btnScale"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(
                        onClick = { navController.popBackStack() },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = "Back",
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 16.dp)
                .fillMaxSize()
        ) {

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Pasul $step din $totalSteps",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
            )

            Spacer(Modifier.height(18.dp))

            Text("Email și parolă", style = MaterialTheme.typography.headlineSmall)

            Spacer(Modifier.height(6.dp))

            Text(
                "Ca să poți recupera contul dacă uiți parola, introdu emailul tău și parola de acces.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(16.dp))

            // EMAIL
            OutlinedTextField(
                value = email,
                onValueChange = { vm.setEmail(it); if (triedContinue) triedContinue = false },
                label = { Text("Email") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                isError = triedContinue && !emailValid,

            )

            Spacer(Modifier.height(12.dp))

            // PASSWORD
            OutlinedTextField(
                value = password,
                onValueChange = { vm.setPassword(it); if (triedContinue) triedContinue = false },
                label = { Text("Parola") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                            contentDescription = "Toggle password"
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                isError = triedContinue && !passRules.minLen,
                supportingText = {
                    val msg = if (triedContinue && !passRules.minLen)
                        "Parola trebuie să aibă minim 8 caractere."
                    else "Minim 8 caractere. Recomandat: literă mare + cifră."
                    Text(
                        msg,
                        color = if (triedContinue && !passRules.minLen)
                            MaterialTheme.colorScheme.error
                        else
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            )

            Spacer(Modifier.height(12.dp))


            if (strength != null) {
                StrengthRow(strength = strength)
            }

            Spacer(Modifier.height(8.dp))

            // Checklist (compact, modern)


            Spacer(Modifier.height(18.dp))

            Button(
                onClick = {
                    triedContinue = true
                    if (canContinue) {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                enabled = true
            ) {
                Text(
                    text = "Următorul pas",
                    modifier = Modifier.graphicsLayer {
                        alpha = buttonAlpha
                        scaleX = buttonScale
                        scaleY = buttonScale
                    }
                )
            }

            Spacer(Modifier.weight(1f))
        }
    }
}

/* ---------------- Helpers ---------------- */

private data class PasswordRules(
    val minLen: Boolean,
    val hasDigit: Boolean,
    val hasUpper: Boolean,
    val hasLower: Boolean,
    val hasSymbol: Boolean
) {
    fun score(): Int = listOf(minLen, hasDigit, hasUpper, hasLower, hasSymbol).count { it }
    fun strength(password: String): String? {

        if (password.isBlank()) return null

        return when (score()) {
            0, 1, 2 -> "Slabă"
            3, 4 -> "Ok"
            else -> "Puternică"
        }
    }

    @Composable
    private fun StrengthRow(strength: String?) {
        if (strength == null) return
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Puterea parolei", style = MaterialTheme.typography.bodyMedium)
            Text(strength, style = MaterialTheme.typography.bodyMedium)
        }
    }
}



@Composable
private fun RuleLine(label: String, ok: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = if (ok) "✓" else "•",
            color = if (ok) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.width(8.dp))
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
@Composable
private fun StrengthRow(strength: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text("Puterea parolei", style = MaterialTheme.typography.bodyMedium)
        Text(
            strength,
            style = MaterialTheme.typography.bodyMedium,
            color = when (strength) {
                "Slabă" -> MaterialTheme.colorScheme.error
                "Ok" -> MaterialTheme.colorScheme.tertiary
                else -> MaterialTheme.colorScheme.primary
            }
        )
    }
}