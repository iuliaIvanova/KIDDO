package com.example.parentingsupport.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.parentingsupport.data.countries
import com.example.parentingsupport.navigation.Routes
import com.example.parentingsupport.viewmodel.RegisterViewModel
import com.example.parentingsupport.util.iso2ToFlagEmoji
import androidx.compose.foundation.lazy.items

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterPhoneScreen(
    navController: NavController,
    vm: RegisterViewModel = viewModel()
) {
    val state by vm.uiState.collectAsState()

    // Prefix picker
    var showPrefixSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var query by remember { mutableStateOf("") }

    val filteredCountries = remember(query) {
        val q = query.trim().lowercase()
        if (q.isBlank()) countries
        else countries.filter {
            it.name.lowercase().contains(q) || it.dialCode.contains(q)
        }
    }

    // Progress
    val step = 2
    val totalSteps = 4
    val progress = step.toFloat() / totalSteps.toFloat()

    // Validare
    var triedContinue by remember { mutableStateOf(false) }
    val expected = vm.phoneExpectedDigits()
    val phoneError = vm.phoneError()
    val isValid = vm.isPhoneValid()

    val buttonAlpha by animateFloatAsState(
        targetValue = if (isValid) 1f else 0.45f,
        label = "btnAlpha"
    )
    val buttonScale by animateFloatAsState(
        targetValue = if (isValid) 1f else 0.98f,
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

            Text("Numărul de telefon", style = MaterialTheme.typography.headlineSmall)

            Spacer(Modifier.height(6.dp))

            Text(
                "Ca să putem lua legătura cu tine introdu numărul tău de telefon.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(16.dp))

            Row(Modifier.fillMaxWidth()) {

                // ✅ PREFIX (readOnly + clickable -> open sheet)
                Box(modifier = Modifier.width(100.dp)) {

                    OutlinedTextField(
                        value = state.phonePrefix,
                        onValueChange = {},
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Prefix") },
                        singleLine = true,
                        readOnly = true,
                        shape = RoundedCornerShape(12.dp),
                        trailingIcon = { Text("▾") }
                    )

                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable { showPrefixSheet = true }
                    )
                }

                Spacer(Modifier.width(10.dp))

                // ✅ TELEFON + helper/error modern
                OutlinedTextField(
                    value = state.phoneNumber,
                    onValueChange = { vm.setPhoneNumber(it) },
                    modifier = Modifier.weight(1f),
                    label = { Text("Telefon") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    isError = triedContinue && phoneError != null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    supportingText = {


                    }
                )
            }

            Spacer(Modifier.height(10.dp))

            Text(
                "Vei primi un SMS cu un cod scurt de verificare la numărul indicat.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(20.dp))

            Button(
                onClick = {
                    triedContinue = true
                    if (isValid) {
                        navController.navigate(Routes.REGISTER_EMAIL)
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

    // ✅ BOTTOM SHEET pentru toate prefixurile
    if (showPrefixSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPrefixSheet = false },
            sheetState = sheetState
        ) {
            Column(Modifier.padding(16.dp)) {

                Text("Alege țara", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("Caută țară sau prefix") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(Modifier.height(12.dp))

                LazyColumn {
                    items(filteredCountries) { c ->

                        val flag = iso2ToFlagEmoji(c.iso2)

                        ListItem(
                            headlineContent = { Text("$flag  ${c.name}") },
                            supportingContent = { Text(c.dialCode) },
                            modifier = Modifier.clickable {
                                vm.setPhonePrefix(c.dialCode)
                                query = ""
                                showPrefixSheet = false
                            }
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))
            }
        }
    }
}