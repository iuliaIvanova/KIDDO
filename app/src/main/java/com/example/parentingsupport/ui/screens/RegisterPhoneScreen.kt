package com.example.parentingsupport.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Phone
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.parentingsupport.data.countries
import com.example.parentingsupport.navigation.Routes
import com.example.parentingsupport.util.iso2ToFlagEmoji
import com.example.parentingsupport.viewmodel.RegisterViewModel
import com.example.parentingsupport.model.Country
import androidx.compose.foundation.lazy.items
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.ui.platform.LocalContext
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import java.util.concurrent.TimeUnit

private val RegisterBgTop = Color(0xFFFFFAFF)
private val RegisterBgBottom = Color(0xFFF2E9FF)
private val RegisterPurple = Color(0xFF7B4EF3)
private val RegisterPurpleSoft = Color(0xFF9E7BFF)
private val RegisterText = Color(0xFF17112F)
private val RegisterMuted = Color(0xFF746B95)
private val RegisterInput = Color.White
private val RegisterBorder = Color(0xFFE7DFFF)
private val RegisterIconBg = Color(0xFFF1E9FF)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterPhoneScreen(
    navController: NavController,
    vm: RegisterViewModel = viewModel()
) {
    val state by vm.uiState.collectAsState()

    val context = LocalContext.current
    val auth = remember { FirebaseAuth.getInstance() }

    var sendingCode by remember { mutableStateOf(false) }
    var smsError by remember { mutableStateOf<String?>(null) }

    var showPrefixSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var query by remember { mutableStateOf("") }

    val filteredCountries = remember(query) {
        val q = query.trim().lowercase()
        if (q.isBlank()) {
            countries
        } else {
            countries.filter {
                it.name.lowercase().contains(q) || it.dialCode.contains(q)
            }
        }
    }

    val step = 2
    val totalSteps = 3

    var triedContinue by remember { mutableStateOf(false) }
    val phoneError = vm.phoneError()
    val isValid = vm.isPhoneValid()

    if (smsError != null) {
        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = smsError!!,
            color = Color(0xFFD32F2F),
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
    }

    val buttonAlpha by animateFloatAsState(
        targetValue = if (isValid) 1f else 0.55f,
        label = "buttonAlpha"
    )

    val buttonScale by animateFloatAsState(
        targetValue = if (isValid) 1f else 0.98f,
        label = "buttonScale"
    )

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
        DecorativeRegisterCircles()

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

            RegisterPhoneProgressBar(
                currentStep = step,
                totalSteps = totalSteps
            )

            Spacer(modifier = Modifier.height(58.dp))

            Text(
                text = "Phone number",
                color = RegisterText,
                fontSize = 25.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Enter your phone number so we can keep your account secure.",
                color = RegisterMuted,
                fontSize = 15.sp,
                lineHeight = 21.sp
            )

            Spacer(modifier = Modifier.height(32.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                PrefixSelector(
                    prefix = state.phonePrefix,
                    onClick = { showPrefixSheet = true }
                )

                Spacer(modifier = Modifier.width(12.dp))

                PhoneInputField(
                    value = state.phoneNumber,
                    onValueChange = {
                        vm.setPhoneNumber(it)
                        if (triedContinue) triedContinue = false
                    },
                    isError = triedContinue && phoneError != null
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            SmsInfoCard()

            if (triedContinue && phoneError != null) {
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = phoneError,
                    color = Color(0xFFD32F2F),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            RegisterPhoneGradientButton(
                text = if (sendingCode) "Sending code..." else "Continue",
                alpha = buttonAlpha,
                scale = buttonScale,
                onClick = {
                    triedContinue = true
                    if (isValid) {
                        sendingCode = true
                        smsError = null

                        val fullPhoneNumber = state.phonePrefix + state.phoneNumber

                        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                                sendingCode = false
                            }

                            override fun onVerificationFailed(e: FirebaseException) {
                                sendingCode = false
                                smsError = e.message ?: "Could not send verification code."
                            }

                            override fun onCodeSent(
                                verificationId: String,
                                token: PhoneAuthProvider.ForceResendingToken
                            ) {
                                sendingCode = false

                                navController.currentBackStackEntry
                                    ?.savedStateHandle
                                    ?.set("verificationId", verificationId)

                                navController.navigate(Routes.REGISTER_OTP)
                            }
                        }

                        val options = PhoneAuthOptions.newBuilder(auth)
                            .setPhoneNumber(fullPhoneNumber)
                            .setTimeout(60L, TimeUnit.SECONDS)
                            .setActivity(context.findActivity())
                            .setCallbacks(callbacks)
                            .build()

                        PhoneAuthProvider.verifyPhoneNumber(options)
                    }
                }
            )

            Spacer(modifier = Modifier.height(34.dp))
        }
    }

    if (showPrefixSheet) {
        CountryPrefixBottomSheet(
            sheetState = sheetState,
            query = query,
            onQueryChange = { query = it },
            countriesList = filteredCountries,
            onDismiss = { showPrefixSheet = false },
            onSelectCountry = { country ->
                vm.setPhonePrefix(country.dialCode)
                query = ""
                showPrefixSheet = false
            }
        )
    }
}

@Composable
private fun DecorativeRegisterCircles() {
    Box(
        modifier = Modifier
            .size(190.dp)
            .offset(x = 290.dp, y = (-78).dp)
            .background(
                Color(0xFFE9D9FF),
                RoundedCornerShape(95.dp)
            )
    )

    Box(
        modifier = Modifier
            .size(150.dp)
            .offset(x = 315.dp, y = 735.dp)
            .background(
                Color(0xFFE9D9FF),
                RoundedCornerShape(80.dp)
            )
    )
}

@Composable
private fun PrefixSelector(
    prefix: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .width(112.dp)
            .height(64.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        color = RegisterInput,
        border = BorderStroke(1.dp, RegisterBorder),
        shadowElevation = 5.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = prefix,
                color = RegisterText,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )

            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint = RegisterPurple,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun PhoneInputField(
    value: String,
    onValueChange: (String) -> Unit,
    isError: Boolean
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier
            .height(64.dp)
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
                    .padding(end = 10.dp)
                    .size(34.dp)
                    .background(
                        RegisterIconBg,
                        RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Phone,
                    contentDescription = null,
                    tint = RegisterPurple,
                    modifier = Modifier.size(17.dp)
                )
            }
        },
        placeholder = {
            Text(
                text = "Phone",
                color = RegisterMuted,
                fontSize = 15.sp
            )
        },
        isError = isError,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = RegisterPurple,
            unfocusedBorderColor = RegisterBorder,
            errorBorderColor = Color(0xFFD32F2F),
            focusedContainerColor = RegisterInput,
            unfocusedContainerColor = RegisterInput,
            errorContainerColor = RegisterInput,
            cursorColor = RegisterPurple,
            focusedTextColor = RegisterText,
            unfocusedTextColor = RegisterText
        )
    )
}

@Composable
private fun SmsInfoCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFFF8F3FF),
        border = BorderStroke(1.dp, RegisterBorder)
    ) {
        Text(
            text = "You will receive a short verification code by SMS.",
            color = RegisterMuted,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CountryPrefixBottomSheet(
    sheetState: SheetState,
    query: String,
    onQueryChange: (String) -> Unit,
    countriesList: List<Country>,
    onDismiss: () -> Unit,
    onSelectCountry: (Country) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Text(
                text = "Choose your country",
                color = RegisterText,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = {
                    Text(
                        text = "Search country or prefix",
                        color = RegisterMuted
                    )
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = RegisterPurple,
                    unfocusedBorderColor = RegisterBorder,
                    focusedContainerColor = Color(0xFFFAF8FF),
                    unfocusedContainerColor = Color(0xFFFAF8FF),
                    cursorColor = RegisterPurple,
                    focusedTextColor = RegisterText,
                    unfocusedTextColor = RegisterText
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(countriesList) { country ->
                    val flag = iso2ToFlagEmoji(country.iso2)

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSelectCountry(country)
                            },
                        shape = RoundedCornerShape(18.dp),
                        color = Color(0xFFFAF8FF),
                        border = BorderStroke(1.dp, RegisterBorder),
                        shadowElevation = 2.dp
                    )
                    {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = flag,
                                fontSize = 22.sp
                            )

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = country.name,
                                    color = RegisterText,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold
                                )

                                Spacer(modifier = Modifier.height(3.dp))

                                Text(
                                    text = country.dialCode,
                                    color = RegisterMuted,
                                    fontSize = 13.sp
                                )
                            }

                            Text(
                                text = "Select",
                                color = RegisterPurple,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@Composable
private fun RegisterPhoneProgressBar(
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
private fun RegisterPhoneGradientButton(
    text: String,
    alpha: Float,
    scale: Float,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = true,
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
private tailrec fun Context.findActivity(): Activity {
    return when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> error("Activity not found.")
    }
}