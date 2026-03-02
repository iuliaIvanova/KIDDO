package com.example.parentingsupport.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.parentingsupport.ui.components.CenteredOutlinedTextField
import com.example.parentingsupport.viewmodel.RegisterViewModel
import androidx.compose.ui.graphics.graphicsLayer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterNameScreen(
    navController: NavController,
    vm: RegisterViewModel = viewModel()
) {
    val state by vm.uiState.collectAsState()
    val uriHandler = LocalUriHandler.current

    // ---- Progress (pasul 1 din 4) ----
    val step = 1
    val totalSteps = 4
    val progress = step.toFloat() / totalSteps.toFloat()

    // ---- Validare ----
    var triedContinue by remember { mutableStateOf(false) }

    val isNameValid = state.firstName.isNotBlank() && state.lastName.isNotBlank()
    val areAllChecked = state.acceptTerms && state.acceptMarketing

    val canContinue = isNameValid && areAllChecked

    val buttonAlpha by animateFloatAsState(
        targetValue = if (canContinue) 1f else 0.45f,
        label = "btnAlpha"
    )
    val buttonScale by animateFloatAsState(
        targetValue = if (canContinue) 1f else 0.98f,
        label = "btnScale"
    )

    // ---- Text legal clickable inline (2026 style) ----
    val termsUrl = "https://example.com/terms"   // TODO: pune linkul real
    val privacyUrl = "https://example.com/privacy" // TODO: pune linkul real

    val legalText = remember {
        buildAnnotatedString {
            append("Sunt de acord cu ")

            pushStringAnnotation(tag = "TERMS", annotation = termsUrl)
            pushStyle(
                SpanStyle(
                    color = androidx.compose.ui.graphics.Color(0xFF3F51B5),
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = TextDecoration.Underline
                )
            )
            append("Termenii și Condițiile")
            pop()
            pop()

            append(" și am citit ")

            pushStringAnnotation(tag = "PRIVACY", annotation = privacyUrl)
            pushStyle(
                SpanStyle(
                    color = androidx.compose.ui.graphics.Color(0xFF3F51B5),
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = TextDecoration.Underline
                )
            )
            append("Politica de Confidențialitate")
            pop()
            pop()

            append(".")
        }
    }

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

            // ---- Step indicator ----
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
                    .height(6.dp),
            )

            Spacer(Modifier.height(18.dp))

            Text(
                text = "Prenumele și numele",
                style = MaterialTheme.typography.headlineSmall
            )

            Spacer(Modifier.height(6.dp))

            Spacer(Modifier.height(16.dp))

            // ---- Inputs ----
            CenteredOutlinedTextField(
                value = state.firstName,
                onValueChange = { vm.setFirstName(it); if (triedContinue) triedContinue = false },
                label = { Text("Prenume") }
            )

            Spacer(Modifier.height(12.dp))

            CenteredOutlinedTextField(
                value = state.lastName,
                onValueChange = { vm.setLastName(it); if (triedContinue) triedContinue = false },
                label = { Text("Nume") }
            )

            Spacer(Modifier.height(16.dp))

            // ---- Checkbox 1 + clickable legal inline ----
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Checkbox(
                    checked = state.acceptTerms,
                    onCheckedChange = { vm.setAcceptTerms(it); if (triedContinue) triedContinue = false },
                    colors = CheckboxDefaults.colors(
                        checkedColor = MaterialTheme.colorScheme.primary,
                        uncheckedColor = MaterialTheme.colorScheme.outline
                    )
                )

                Spacer(Modifier.width(8.dp))

                ClickableText(
                    text = legalText,
                    style = TextStyle(
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    onClick = { offset ->
                        legalText.getStringAnnotations("TERMS", offset, offset)
                            .firstOrNull()?.let { uriHandler.openUri(it.item) }
                        legalText.getStringAnnotations("PRIVACY", offset, offset)
                            .firstOrNull()?.let { uriHandler.openUri(it.item) }
                    }
                )
            }

            Spacer(Modifier.height(6.dp))

            // ---- Checkbox 2 ----
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Checkbox(
                    checked = state.acceptMarketing,
                    onCheckedChange = { vm.setAcceptMarketing(it); if (triedContinue) triedContinue = false },
                    colors = CheckboxDefaults.colors(
                        checkedColor = MaterialTheme.colorScheme.primary,
                        uncheckedColor = MaterialTheme.colorScheme.outline
                    )
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "Sunt de acord să primesc comunicări comerciale.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            // ---- Error feedback (2026: clar și prietenos) ----
            if (triedContinue) {
                Spacer(Modifier.height(10.dp))

                val msg = when {
                    !isNameValid -> "Completează prenumele și numele pentru a continua."
                    !areAllChecked -> "Bifează toate căsuțele pentru a continua."
                    else -> null
                }

                if (msg != null) {
                    Text(
                        text = msg,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            // ---- CTA Button with micro-interaction ----
            Button(
                onClick = {
                    triedContinue = true
                    if (canContinue) navController.navigate(Routes.REGISTER_PHONE)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                enabled = true, // îl lăsăm apăsabil ca să arătăm mesaj de eroare (UX mai bun)
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // mic “fake animation”: alpha/scale (vizual premium)
                    Text(
                        text = "Următorul pas",
                        modifier = Modifier
                            .graphicsLayer {
                                alpha = buttonAlpha
                                scaleX = buttonScale
                                scaleY = buttonScale
                            },
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }

            // păstrăm restul spațiului liber jos
            Spacer(Modifier.weight(1f))
        }
    }
}