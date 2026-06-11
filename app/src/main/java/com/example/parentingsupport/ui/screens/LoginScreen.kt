package com.example.parentingsupport.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.parentingsupport.LoginLogger
import com.example.parentingsupport.data.UserPrefs
import com.example.parentingsupport.navigation.Routes
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.example.parentingsupport.R
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

private val LoginBgTop = Color(0xFFFFFAF7)
private val LoginBgMiddle = Color(0xFFF7F1FF)
private val LoginBgBottom = Color(0xFFF1E8FF)

private val PurpleMain = Color(0xFF7B5CF0)
private val PurpleSoft = Color(0xFF9E8AF0)
private val PurpleLight = Color(0xFFEDE6FF)
private val PurpleVeryLight = Color(0xFFF7F3FF)

private val TextDark = Color(0xFF33285F)
private val TextMuted = Color(0xFF8B82A8)
private val CardWhite = Color(0xFFFFFFFF)
private val InputBg = Color(0xFFFAF8FF)
private val BorderSoft = Color(0xFFE8DFFF)
private val ErrorRed = Color(0xFFD32F2F)

@Composable
fun LoginScreen(navController: NavController) {
    val context = LocalContext.current
    val prefs = remember { UserPrefs(context) }
    val scope = rememberCoroutineScope()
    val auth = remember { FirebaseAuth.getInstance() }

    var email by remember { mutableStateOf("ivanovaiulia062@gmail.com") }
    var password by remember { mutableStateOf("qtUTVF7J5CL9qh2") }
    var passwordVisible by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        LoginBgTop,
                        LoginBgMiddle,
                        LoginBgBottom
                    )
                )
            )
            .padding(WindowInsets.safeDrawing.asPaddingValues())
    ) {

        // forme decorative sus
        Box(
            modifier = Modifier
                .size(210.dp)
                .offset(x = (-70).dp, y = (-80).dp)
                .background(
                    Color(0xFFEADFFF),
                    RoundedCornerShape(90.dp)
                )
        )

        Box(
            modifier = Modifier
                .size(190.dp)
                .align(Alignment.TopEnd)
                .offset(x = 65.dp, y = (-70).dp)
                .background(
                    Color(0xFFE4D6FF),
                    RoundedCornerShape(90.dp)
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(78.dp))

            Image(
                painter = painterResource(id = R.drawable.inima2),
                contentDescription = null,
                modifier = Modifier.size(118.dp)
            )

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "Good to see you! ✨",
                fontSize = 30.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextDark,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Let’s continue building beautiful\nmemories together.",
                fontSize = 16.sp,
                color = TextMuted,
                lineHeight = 23.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(38.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(32.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
                border = BorderStroke(1.dp, Color(0xFFF0EAFF))
            ) {
                Column(
                    modifier = Modifier.padding(22.dp)
                ) {

                    LoginInputField(
                        value = email,
                        onValueChange = {
                            email = it
                            error = null
                        },
                        placeholder = "Email address",
                        icon = Icons.Default.Email,
                        enabled = !loading
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    LoginInputField(
                        value = password,
                        onValueChange = {
                            password = it
                            error = null
                        },
                        placeholder = "Password",
                        icon = Icons.Default.Lock,
                        enabled = !loading,
                        isPassword = true,
                        passwordVisible = passwordVisible,
                        onTogglePassword = {
                            passwordVisible = !passwordVisible
                        }
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Forgot password?",
                        color = PurpleMain,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .align(Alignment.End)
                            .clickable {
                                navController.navigate(Routes.RESET_PASSWORD)
                            }
                    )

                    if (error != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = error!!,
                            color = ErrorRed,
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            val e = email.trim()
                            val p = password

                            if (e.isBlank() || p.isBlank()) {
                                error = "Please complete email and password."
                                return@Button
                            }

                            loading = true
                            error = null

                            auth.signInWithEmailAndPassword(e, p)
                                .addOnSuccessListener {
                                    val user = auth.currentUser

                                    if (user != null && !user.isEmailVerified) {
                                        auth.signOut()
                                        loading = false
                                        error = "Please verify your email before logging in."
                                        return@addOnSuccessListener
                                    }

                                    LoginLogger.logLoginEvent()

                                    scope.launch {
                                        prefs.login(e)
                                        loading = false
                                        navController.navigate(Routes.HOME) {
                                            popUpTo(Routes.LOGIN) { inclusive = true }
                                        }
                                    }
                                }
                                .addOnFailureListener { ex ->
                                    loading = false
                                    error = ex.message ?: "Login failed."
                                }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp),
                        enabled = !loading,
                        shape = RoundedCornerShape(20.dp),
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
                                            PurpleSoft,
                                            PurpleMain,
                                            Color(0xFF5E45D8)
                                        )
                                    ),
                                    RoundedCornerShape(20.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (loading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    color = Color.White,
                                    strokeWidth = 2.5.dp
                                )
                            } else {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Sign in",
                                        color = Color.White,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Bold
                                    )

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Icon(
                                        imageVector = Icons.Default.ArrowForward,
                                        contentDescription = null,
                                        tint = Color.White
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Divider(
                            modifier = Modifier.weight(1f),
                            color = Color(0xFFE7E1F3)
                        )

                        Text(
                            text = "  or continue with  ",
                            color = TextMuted,
                            fontSize = 13.sp
                        )

                        Divider(
                            modifier = Modifier.weight(1f),
                            color = Color(0xFFE7E1F3)
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    OutlinedButton(
                        onClick = {
                            navController.navigate(Routes.REGISTER_NAME)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.3.dp, BorderSoft),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = PurpleVeryLight
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.PersonAdd,
                            contentDescription = null,
                            tint = PurpleMain,
                            modifier = Modifier.size(22.dp)
                        )

                        Spacer(modifier = Modifier.width(10.dp))

                        Text(
                            text = "Create new account",
                            color = PurpleMain,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFF6F0FF)
                ),
                border = BorderStroke(1.dp, BorderSoft),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier.size(48.dp),
                        shape = CircleShape,
                        color = CardWhite
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = null,
                                tint = PurpleMain,
                                modifier = Modifier.size(25.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Your data is safe with us",
                            color = TextDark,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "We never share your personal information.",
                            color = TextMuted,
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = PurpleMain
                    )
                }
            }
        }
    }
}

@Composable
private fun LoginInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    enabled: Boolean,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onTogglePassword: (() -> Unit)? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        enabled = enabled,
        singleLine = true,
        shape = RoundedCornerShape(20.dp),
        prefix = {
            Box(
                modifier = Modifier
                    .padding(end = 10.dp)
                    .size(28.dp)
                    .background(
                        color = PurpleLight,
                        shape = RoundedCornerShape(10.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = PurpleMain,
                    modifier = Modifier.size(14.dp)
                )
            }
        },
        trailingIcon = {
            if (isPassword && onTogglePassword != null) {
                IconButton(onClick = onTogglePassword) {
                    Icon(
                        imageVector = if (passwordVisible)
                            Icons.Default.VisibilityOff
                        else
                            Icons.Default.Visibility,
                        contentDescription = null,
                        tint = TextMuted
                    )
                }
            }
        },
        placeholder = {
            Text(
                text = placeholder,
                color = TextMuted,
                fontSize = 15.sp
            )
        },
        visualTransformation = if (isPassword && !passwordVisible)
            PasswordVisualTransformation()
        else
            VisualTransformation.None,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = BorderSoft,
            unfocusedBorderColor = Color.Transparent,
            focusedContainerColor = InputBg,
            unfocusedContainerColor = InputBg,
            disabledContainerColor = InputBg,
            cursorColor = PurpleMain,
            focusedTextColor = TextDark,
            unfocusedTextColor = TextDark
        )
    )
}
