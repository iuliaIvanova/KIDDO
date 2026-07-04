package com.example.parentingsupport.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.parentingsupport.R
import java.text.SimpleDateFormat
import java.util.*
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import android.content.Context
import java.io.File
import java.io.FileOutputStream
import okhttp3.MultipartBody
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import com.example.parentingsupport.data.ai.ImageRetrofitInstance
import okhttp3.RequestBody.Companion.asRequestBody
import androidx.compose.ui.window.Dialog
import com.example.parentingsupport.data.ai.ImageGenerateRequest
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.LaunchedEffect
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.storage.FirebaseStorage


private val WizardBg = Color(0xFFF6F1E8)
private val WizardCard = Color(0xFFF9F5EE)
private val WizardInner = Color(0xFFF3EDF9)
private val PurpleSoft = Color(0xFF8E7AE6)
private val PurpleLight = Color(0xFFB9A8F3)
private val PurpleVeryLight = Color(0xFFEFE8FB)
private val TextPrimary = Color(0xFF4C3F73)
private val TextSecondary = Color(0xFF8B7FA9)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChildCreateScreen(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val previousEntry = navController.previousBackStackEntry
    val editedDescription = previousEntry?.savedStateHandle?.get<String>("edit_child_description")
    val openChildStep = previousEntry?.savedStateHandle?.get<Int>("open_child_step")
    var currentStep by remember { mutableIntStateOf(1) }

    var childName by remember { mutableStateOf("") }
    var childAge by remember { mutableStateOf("") }
    var childGender by remember { mutableStateOf("none") }

    var hasOlderSibling by remember { mutableStateOf(false) }
    var isGeneratingAI by remember { mutableStateOf(false) }

    var siblingName by remember { mutableStateOf("") }
    var siblingAge by remember { mutableStateOf("") }
    var siblingGender by remember { mutableStateOf("none") }
    var generatedImagePath by remember { mutableStateOf<String?>(null) }
    val selectedPreferences = remember { mutableStateListOf<String>() }

    var familyPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var generatedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var generationError by remember { mutableStateOf<String?>(null) }
    var childDescription by remember { mutableStateOf("") }
    // Keeps the URI or bitmap for the photo preview.
    var fullScreenImageData by remember { mutableStateOf<Any?>(null) }
    var stepTwoDescription by remember { mutableStateOf("") }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            familyPhotoUri = uri
            generatedBitmap = null
            generatedImagePath = null
            generationError = null
            isGeneratingAI = true

            scope.launch {
                try {
                    val multipartBody = uriToMultipart(context, uri)
                    val response = ImageRetrofitInstance.api.transformToCartoon(multipartBody)

                    if (response.isSuccessful) {
                        // Read the stream directly for efficiency.
                        val inputStream = response.body()?.byteStream()
                        val bitmap = BitmapFactory.decodeStream(inputStream)

                        if (bitmap != null) {
                            generatedBitmap = bitmap
                            generatedImagePath = saveBitmapToFile(context, bitmap)
                            generationError = null
                        } else {
                            generationError = "The generated image could not be processed."
                        }
                    } else {
                        val errorText = response.errorBody()?.string() ?: "Unknown error"
                        generationError = "Server error: $errorText"
                    }
                } catch (e: Exception) {
                    generationError = "Network error: ${e.localizedMessage}"
                } finally {
                    isGeneratingAI = false
                }
            }
        }
    }
    LaunchedEffect(Unit) {
        ChildProfileLocalStore.load(context)?.let { localChild ->
            childName = localChild.childCreateString("name")
            childAge = localChild.childCreateString("birthDate")
            childGender = localChild.childCreateString("gender").ifBlank { "none" }
            val localImagePath = localChild.childCreateString("imagePath")
            val localImageUrl = localChild.childCreateString("imageUrl")
            generatedImagePath = preferredChildImageSource(localImagePath, localImageUrl)

            val savedDescription = localChild.childCreateString("description")
            if (savedDescription.isNotBlank()) {
                childDescription = savedDescription
                stepTwoDescription = savedDescription
            }
        }

        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return@LaunchedEffect
        FirebaseFirestore.getInstance()
            .collection("users")
            .document(uid)
            .collection("children")
            .document("primary")
            .get()
            .addOnSuccessListener { doc ->
                if (!doc.exists()) return@addOnSuccessListener

                childName = doc.getString("name").orEmpty()
                childAge = doc.getString("birthDate").orEmpty()
                childGender = doc.getString("gender") ?: "none"
                val cloudImage = preferredChildImageSource(
                    generatedImagePath,
                    doc.getString("imageUrl").orEmpty()
                )
                if (!cloudImage.isNullOrBlank()) generatedImagePath = cloudImage

                val savedDescription = doc.getString("description").orEmpty()
                if (savedDescription.isNotBlank()) {
                    childDescription = savedDescription
                    stepTwoDescription = savedDescription
                }

                val savedPreferences = doc.get("preferences") as? List<*>
                selectedPreferences.clear()
                savedPreferences
                    ?.filterIsInstance<String>()
                    ?.forEach { selectedPreferences.add(it) }
            }
    }

    LaunchedEffect(editedDescription, openChildStep) {
        if (!editedDescription.isNullOrBlank()) {
            childDescription = editedDescription
        }

        if (openChildStep != null) {
            currentStep = openChildStep
        }
    }

    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()
    var showSiblingDatePicker by remember { mutableStateOf(false) }
    val siblingDatePickerState = rememberDatePickerState()

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                        childAge = formatter.format(Date(millis))
                    }
                    showDatePicker = false
                }) { Text("Confirm") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) { DatePicker(state = datePickerState) }
    }

    if (showSiblingDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showSiblingDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    siblingDatePickerState.selectedDateMillis?.let { millis ->
                        val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                        siblingAge = formatter.format(Date(millis))
                    }
                    showSiblingDatePicker = false
                }) { Text("Confirm") }
            },
            dismissButton = {
                TextButton(onClick = { showSiblingDatePicker = false }) { Text("Cancel") }
            }
        ) { DatePicker(state = siblingDatePickerState) }
    }

    Scaffold(containerColor = WizardBg) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(WizardBg)
                .padding(innerPadding)
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 18.dp)
        ) {
            TopStepBar(
                step = currentStep,
                onBack = {
                    if (currentStep == 1) {
                        navController.popBackStack()
                    } else {
                        currentStep -= 1
                    }
                },
                onNext = if (currentStep < 3) {
                    { currentStep += 1 }
                } else {
                    null
                }
            )

            Spacer(modifier = Modifier.height(18.dp))

            when (currentStep) {
                1 -> StepOneContent(
                    childName = childName,
                    onChildNameChange = { childName = it },
                    childAge = childAge,
                    childGender = childGender,
                    onGenderChange = { childGender = it },
                    onOpenCalendar = { showDatePicker = true },
                    hasOlderSibling = hasOlderSibling,
                    onSiblingChange = { hasOlderSibling = it },
                    siblingName = siblingName,
                    onSiblingNameChange = { siblingName = it },
                    siblingAge = siblingAge,
                    onSiblingAgeChange = { siblingAge = it },
                    siblingGender = siblingGender,
                    onSiblingGenderChange = { siblingGender = it },
                    onOpenSiblingCalendar = { showSiblingDatePicker = true },
                    onBack = {
                        navController.popBackStack()
                    },
                    onContinue = { currentStep = 2 }
                )

                2 -> StepTwoContent(
                    selectedPreferences = selectedPreferences,
                    customDescription = stepTwoDescription,
                    onCustomDescriptionChange = { stepTwoDescription = it },
                    onTogglePreference = { pref ->
                        if (selectedPreferences.contains(pref)) selectedPreferences.remove(pref)
                        else selectedPreferences.add(pref)
                    },
                    onContinue = { currentStep = 3 }
                )

                3 -> StepThreeContent(
                    familyPhotoUri = familyPhotoUri,
                    generatedBitmap = generatedBitmap,
                    generatedImagePath = generatedImagePath,
                    isGeneratingAi = isGeneratingAI,
                    generationError = generationError,
                    childDescription = childDescription,
                    onChildDescriptionChange = { childDescription = it },
                    onUploadClick = { photoPickerLauncher.launch("image/*") },
                    onRemovePhoto = {
                        familyPhotoUri = null
                        generatedBitmap = null
                        generatedImagePath = null
                        generationError = null
                        isGeneratingAI = false
                    },
                    onSkipUpload = {
                        familyPhotoUri = null
                        generatedBitmap = null
                        generationError = null
                        isGeneratingAI = false
                    },
                    onGenerateFromText = { prompt ->
                        generationError = null
                        generatedBitmap = null
                        familyPhotoUri = null
                        isGeneratingAI = true

                        scope.launch {
                            try {
                                val response = ImageRetrofitInstance.api.generateChildImage(
                                    ImageGenerateRequest(prompt = prompt)
                                )

                                if (response.isSuccessful) {
                                    val inputStream = response.body()?.byteStream()
                                    val bitmap = BitmapFactory.decodeStream(inputStream)

                                    if (bitmap != null) {
                                        generatedBitmap = bitmap
                                        generatedImagePath = saveBitmapToFile(context, bitmap)
                                        generationError = null
                                    } else {
                                        generationError =
                                            "The generated image could not be processed."
                                    }
                                } else {
                                    val errorText =
                                        response.errorBody()?.string() ?: "Unknown error"
                                    generationError = "Server error: $errorText"
                                }

                            } catch (e: Exception) {
                                generationError = "Network error: ${e.localizedMessage}"
                            } finally {
                                isGeneratingAI = false
                            }
                        }
                    },

                    onContinue = {
                        val fallbackFromPreferences = if (selectedPreferences.isNotEmpty()) {
                            "They like ${selectedPreferences.joinToString(", ").lowercase()}."
                        } else {
                            "The child profile is ready."
                        }

                        val finalDescription = when {
                            stepTwoDescription.isNotBlank() -> stepTwoDescription
                            childDescription.isNotBlank() -> childDescription
                            else -> fallbackFromPreferences
                        }
                        val calculatedAge = calculateAgeYears(childAge)

                        ChildProfileLocalStore.save(
                            context = context,
                            name = childName,
                            birthDate = childAge,
                            age = calculatedAge,
                            gender = childGender,
                            description = finalDescription,
                            imagePath = generatedImagePath,
                            preferences = selectedPreferences.toList()
                        )

                        saveChildProfileToFirebase(
                            context = context,
                            childName = childName,
                            birthDate = childAge,
                            childGender = childGender,
                            description = finalDescription,
                            imagePath = generatedImagePath,
                            preferences = selectedPreferences.toList()
                        )

                        navController.previousBackStackEntry?.savedStateHandle?.set("child_name", childName)
                        navController.previousBackStackEntry?.savedStateHandle?.set("child_description", finalDescription)
                        navController.previousBackStackEntry?.savedStateHandle?.set("child_image_path", generatedImagePath)
                        navController.previousBackStackEntry?.savedStateHandle?.set("child_birth_date", childAge)
                        navController.previousBackStackEntry?.savedStateHandle?.set("child_age_years", calculatedAge)
                        navController.previousBackStackEntry?.savedStateHandle?.set("child_gender", childGender)
                        navController.popBackStack()
                    },

                    onImageExpand = { data ->
                        fullScreenImageData = data
                    }
                )
            }
        }
    }
}


private fun uriToMultipart(
    context: Context,
    uri: Uri
): MultipartBody.Part {
    val input = context.contentResolver.openInputStream(uri)
        ?: throw IllegalArgumentException("The file cannot be opened")

    val file = File.createTempFile("upload", ".jpg", context.cacheDir)

    FileOutputStream(file).use { output ->
        input.copyTo(output)
    }

    val body = file.asRequestBody("image/*".toMediaTypeOrNull())

    return MultipartBody.Part.createFormData(
        "photo",
        file.name,
        body
    )
}

private fun saveChildProfileToFirebase(
    context: Context,
    childName: String,
    birthDate: String,
    childGender: String,
    description: String,
    imagePath: String?,
    preferences: List<String>
) {
    val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
    val localImageFile = imagePath
        ?.takeUnless { it.startsWith("http://") || it.startsWith("https://") }
        ?.let(::File)
        ?.takeIf { it.exists() }
    val existingImageUrl = imagePath
        ?.takeIf { it.startsWith("http://") || it.startsWith("https://") }
        .orEmpty()
    val data = mapOf(
        "name" to childName.trim(),
        "birthDate" to birthDate,
        "age" to calculateAgeYears(birthDate),
        "gender" to childGender,
        "description" to description,
        "imagePath" to "",
        "imageUrl" to existingImageUrl,
        "preferences" to preferences,
        "updatedAt" to System.currentTimeMillis()
    )

    FirebaseFirestore.getInstance()
        .collection("users")
        .document(uid)
        .collection("children")
        .document("primary")
        .set(data, SetOptions.merge())

    val imageReference = FirebaseStorage.getInstance().reference
        .child("users/$uid/children/primary/profile_image.png")

    if (localImageFile != null) {
        imageReference.putFile(Uri.fromFile(localImageFile))
            .continueWithTask { uploadTask ->
                if (!uploadTask.isSuccessful) {
                    throw uploadTask.exception ?: IllegalStateException("Image upload failed")
                }
                imageReference.downloadUrl
            }
            .addOnSuccessListener { downloadUri ->
                val imageUrl = downloadUri.toString()
                FirebaseFirestore.getInstance()
                    .collection("users").document(uid)
                    .collection("children").document("primary")
                    .set(
                        mapOf(
                            "imageUrl" to imageUrl,
                            "imageUpdatedAt" to System.currentTimeMillis()
                        ),
                        SetOptions.merge()
                    )
                ChildProfileLocalStore.updateImageUrl(context, imageUrl)
            }
    } else if (imagePath.isNullOrBlank()) {
        imageReference.delete()
    }
}

private fun preferredChildImageSource(localPath: String?, imageUrl: String?): String? {
    val localFile = localPath
        ?.takeIf { it.isNotBlank() && !it.startsWith("http://") && !it.startsWith("https://") }
        ?.let(::File)
        ?.takeIf { it.exists() }
    return localFile?.absolutePath
        ?: imageUrl?.takeIf { it.isNotBlank() }
        ?: localPath?.takeIf { it.startsWith("http://") || it.startsWith("https://") }
}

private fun calculateAgeYears(birthDate: String): Int {
    return runCatching {
        val parsedDate = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).parse(birthDate) ?: return 0
        val birth = Calendar.getInstance().apply { time = parsedDate }
        val today = Calendar.getInstance()
        var age = today.get(Calendar.YEAR) - birth.get(Calendar.YEAR)
        if (
            today.get(Calendar.DAY_OF_YEAR) < birth.get(Calendar.DAY_OF_YEAR) &&
            today.get(Calendar.YEAR) == birth.get(Calendar.YEAR) + age
        ) {
            age--
        }
        age.coerceAtLeast(0)
    }.getOrDefault(0)
}

@Composable
private fun StepOneContent(
    childName: String,
    onChildNameChange: (String) -> Unit,
    childAge: String,
    childGender: String,
    onGenderChange: (String) -> Unit,
    onOpenCalendar: () -> Unit,
    hasOlderSibling: Boolean,
    onSiblingChange: (Boolean) -> Unit,
    siblingName: String,
    onSiblingNameChange: (String) -> Unit,
    siblingAge: String,
    onSiblingAgeChange: (String) -> Unit,
    siblingGender: String,
    onSiblingGenderChange: (String) -> Unit,
    onOpenSiblingCalendar: () -> Unit,
    onBack: () -> Unit,
    onContinue: () -> Unit
) {
    val isFirstChildValid = childName.isNotBlank() && childGender != "none" && childAge.isNotBlank()
    val isSiblingValid = if (hasOlderSibling) {
        siblingName.isNotBlank() && siblingAge.isNotBlank() && siblingGender != "none"
    } else {
        true
    }
    val isButtonEnabled = isFirstChildValid && isSiblingValid

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        colors = CardDefaults.cardColors(containerColor = WizardCard)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "Let's set up your child's profile!",
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(18.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = WizardInner)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(48.dp).clip(CircleShape).background(Color(0xFFE4D8FB)), contentAlignment = Alignment.Center) {
                            when(childGender) {
                                "fata" -> Text("👧", style = MaterialTheme.typography.titleLarge)
                                "baiat" -> Text("👦", style = MaterialTheme.typography.titleLarge)
                                else -> Icon(Icons.Default.Person, null, tint = PurpleSoft)
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(if(childName.isEmpty()) "Child name" else childName, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Is your child a girl or a boy?", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        GenderButton("Girl", "👧", childGender == "fata", { onGenderChange("fata") }, Modifier.weight(1f))
                        GenderButton("Boy", "👦", childGender == "baiat", { onGenderChange("baiat") }, Modifier.weight(1f))
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = childName,
                        onValueChange = onChildNameChange,
                        placeholder = { Text("Ex: Alex", color = Color.Gray) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedBorderColor = PurpleSoft,
                            unfocusedBorderColor = Color.Gray.copy(alpha = 0.5f)
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Box(modifier = Modifier.fillMaxWidth().height(56.dp)) {
                        OutlinedTextField(
                            value = childAge,
                            onValueChange = {},
                            placeholder = { Text("Date of birth", color = Color.Gray) },
                            readOnly = true,
                            enabled = false,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth(),
                            trailingIcon = { Icon(Icons.Default.CalendarMonth, null, tint = PurpleSoft) },
                            colors = OutlinedTextFieldDefaults.colors(
                                disabledTextColor = Color.Black,
                                disabledPlaceholderColor = Color.Gray,
                                disabledBorderColor = Color.Gray.copy(alpha = 0.5f)
                            )
                        )
                        Box(modifier = Modifier.matchParentSize().clickable { onOpenCalendar() })
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Do they have a sibling?", modifier = Modifier.weight(1f), color = TextPrimary)
                        Switch(checked = hasOlderSibling, onCheckedChange = onSiblingChange)
                    }

                    AnimatedVisibility(
                        visible = hasOlderSibling,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Column {
                            Spacer(modifier = Modifier.height(16.dp))
                            Divider(color = PurpleLight.copy(alpha = 0.3f))
                            Spacer(modifier = Modifier.height(16.dp))

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(Color(0xFFE4D8FB)), contentAlignment = Alignment.Center) {
                                    when(siblingGender) {
                                        "fata" -> Text("👧", style = MaterialTheme.typography.titleMedium)
                                        "baiat" -> Text("👦", style = MaterialTheme.typography.titleMedium)
                                        else -> Icon(Icons.Default.Face, null, tint = PurpleSoft)
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = if (siblingName.isEmpty()) "Sibling profile" else "$siblingName",
                                    color = PurpleSoft,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleSmall
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Text("Is the sibling a girl or a boy?", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                GenderButton("Girl", "👧", siblingGender == "fata", { onSiblingGenderChange("fata") }, Modifier.weight(1f))
                                GenderButton("Boy", "👦", siblingGender == "baiat", { onSiblingGenderChange("baiat") }, Modifier.weight(1f))
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            OutlinedTextField(
                                value = siblingName,
                                onValueChange = onSiblingNameChange,
                                placeholder = { Text("Sibling name", color = Color.Gray) },
                                leadingIcon = { Icon(Icons.Default.Face, null, tint = PurpleLight) },
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.Black,
                                    unfocusedTextColor = Color.Black,
                                    focusedBorderColor = PurpleSoft,
                                    unfocusedBorderColor = Color.Gray.copy(alpha = 0.5f)
                                )
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Box(modifier = Modifier.fillMaxWidth().height(56.dp)) {
                                OutlinedTextField(
                                    value = siblingAge,
                                    onValueChange = {},
                                    placeholder = { Text("Sibling date of birth", color = Color.Gray) },
                                    readOnly = true,
                                    enabled = false,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                    trailingIcon = { Icon(Icons.Default.CalendarMonth, null, tint = PurpleSoft) },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        disabledTextColor = Color.Black,
                                        disabledPlaceholderColor = Color.Gray,
                                        disabledBorderColor = Color.Gray.copy(alpha = 0.5f)
                                    )
                                )
                                Box(modifier = Modifier.matchParentSize().clickable { onOpenSiblingCalendar() })
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onContinue,
                enabled = isButtonEnabled,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = if (isButtonEnabled) Brush.horizontalGradient(listOf(PurpleSoft, PurpleLight))
                            else Brush.horizontalGradient(listOf(Color.LightGray, Color.Gray)),
                            shape = RoundedCornerShape(22.dp)
                        )
                        .padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Continue", color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun GenderButton(label: String, emoji: String, isSelected: Boolean, onClick: () -> Unit, modifier: Modifier) {
    Surface(
        onClick = onClick, shape = RoundedCornerShape(16.dp),
        color = if (isSelected) Color(0xFFE4D8FB) else Color.White,
        border = BorderStroke(2.dp, if (isSelected) PurpleSoft else Color(0xFFE3DDF6)),
        modifier = modifier.height(80.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text(emoji, style = MaterialTheme.typography.headlineSmall)
            Text(label, color = if (isSelected) PurpleSoft else TextPrimary, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun TopStepBar(
    step: Int,
    onBack: () -> Unit,
    onNext: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = WizardCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = TextPrimary
                    )
                }
                Text(
                    text = "Step $step of 3",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                if (onNext != null) {
                    IconButton(onClick = onNext) {
                        Icon(
                            Icons.Default.ArrowForward,
                            contentDescription = "Next",
                            tint = TextPrimary
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.size(48.dp))
                }
            }
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                repeat(3) { index ->
                    val stepNumber = index + 1
                    val circleColor = when {
                        stepNumber == step -> PurpleSoft
                        stepNumber < step -> PurpleLight
                        else -> Color(0xFFE0E0E0)
                    }
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 6.dp)
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(circleColor)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun StepTwoContent(
    selectedPreferences: List<String>,
    customDescription: String,
    onCustomDescriptionChange: (String) -> Unit,
    onTogglePreference: (String) -> Unit,
    onContinue: () -> Unit
) {
    val allOptions = listOf(
        "Animals" to "🐶", "Nature" to "🌳", "Space" to "🚀", "Dinosaurs" to "🦖",
        "Cooking" to "👨‍🍳", "Music" to "🎵", "Drawing" to "🎨", "Stories" to "📚",
        "Superheroes" to "🦸", "Cars" to "🚗"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        colors = CardDefaults.cardColors(containerColor = WizardCard)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "Tell us what your child likes!",
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(16.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                allOptions.forEach { option ->
                    val isSelected = selectedPreferences.contains(option.first)
                    FilterChip(
                        selected = isSelected,
                        onClick = { onTogglePreference(option.first) },
                        label = {
                            Text(
                                option.first,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        },
                        leadingIcon = { Text(option.second, style = MaterialTheme.typography.headlineSmall) },
                        shape = RoundedCornerShape(20.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PurpleSoft,
                            selectedLabelColor = Color.White,
                            containerColor = Color.White
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            borderColor = PurpleLight,
                            selectedBorderColor = PurpleSoft,
                            borderWidth = 1.dp,
                            enabled = true,
                            selected = isSelected
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Describe your child (optional)",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Add details about their personality or the superhero they love.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = customDescription,
                onValueChange = onCustomDescriptionChange,
                placeholder = { Text("Example: They pretend to be a little Spider-Man and love helping everyone...", color = Color.Gray) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                shape = RoundedCornerShape(16.dp),
                maxLines = 5,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    focusedBorderColor = PurpleSoft,
                    unfocusedBorderColor = Color.Gray.copy(alpha = 0.5f)
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Selected favorites", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Text("(${selectedPreferences.size})", color = TextSecondary)
            }

            Spacer(modifier = Modifier.height(8.dp))

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                selectedPreferences.forEach { pref ->
                    val emoji = allOptions.find { it.first == pref }?.second ?: "✨"
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(PurpleVeryLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(emoji, style = MaterialTheme.typography.headlineSmall)
                    }
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            val isReady = selectedPreferences.size >= 3
            Button(
                onClick = onContinue,
                enabled = isReady,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(25.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, disabledContainerColor = Color.Transparent),
                contentPadding = PaddingValues()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = if (isReady) Brush.horizontalGradient(listOf(PurpleSoft, PurpleLight))
                            else Brush.horizontalGradient(listOf(Color.LightGray, Color.Gray)),
                            shape = RoundedCornerShape(25.dp)
                        )
                        .padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isReady) "Continue" else "Choose at least 3",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun StepThreeContent(
    familyPhotoUri: Uri?,
    generatedBitmap: Bitmap?,
    generatedImagePath: String?,
    isGeneratingAi: Boolean,
    generationError: String?,
    childDescription: String,
    onChildDescriptionChange: (String) -> Unit,
    onUploadClick: () -> Unit,
    onRemovePhoto: () -> Unit,
    onSkipUpload: () -> Unit,
    onGenerateFromText: (String) -> Unit,
    onContinue: () -> Unit,
    onImageExpand: (Any) -> Unit
) {
    var showPreview by remember { mutableStateOf(false) }
    var showTextGenerator by remember { mutableStateOf(false) }
    val savedGeneratedPhoto = remember(generatedImagePath) {
        generatedImagePath?.takeIf { source ->
            source.startsWith("http://") || source.startsWith("https://") || File(source).exists()
        }?.let { source ->
            if (source.startsWith("http://") || source.startsWith("https://")) source else File(source)
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        colors = CardDefaults.cardColors(containerColor = WizardCard)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "Create your child’s image",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Upload a photo or let AI create a custom illustration from your description.",
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(20.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBF8))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(165.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color.White)
                        ) {
                            when {
                                familyPhotoUri != null -> {
                                    AsyncImage(
                                        model = familyPhotoUri,
                                        contentDescription = "Selected photo",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )

                                    IconButton(
                                        onClick = onRemovePhoto,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(8.dp)
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.92f))
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Remove photo",
                                            tint = TextPrimary
                                        )
                                    }
                                }
                                childDescription.isNotBlank() && (isGeneratingAi || generatedBitmap != null) -> {
                                    PromptCard(
                                        prompt = childDescription,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                else -> {
                                    Image(
                                        painter = painterResource(id = R.drawable.family_real),
                                        contentDescription = "Photo example",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Fit
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))

                        Column(
                            modifier = Modifier.width(44.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(width = 34.dp, height = 28.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFDCCFFD)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "AI",
                                    color = PurpleSoft,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Icon(
                                imageVector = Icons.Default.ArrowForward,
                                contentDescription = null,
                                tint = PurpleSoft,
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            // Helps Compose refresh when a new bitmap is generated.
                            val bitmapToDisplay = remember(generatedBitmap) { generatedBitmap }

                            when {
                                bitmapToDisplay != null -> {
                                    Image(
                                        bitmap = generatedBitmap!!.asImageBitmap(),
                                        contentDescription = "AI generated image",
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clickable { showPreview = true },
                                        contentScale = ContentScale.Crop
                                    )
                                }

                                isGeneratingAi -> {
                                    CircularProgressIndicator(color = PurpleSoft)
                                }

                                savedGeneratedPhoto != null -> {
                                    AsyncImage(
                                        model = savedGeneratedPhoto,
                                        contentDescription = "Child profile photo",
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clickable { showPreview = true },
                                        contentScale = ContentScale.Crop
                                    )
                                }

                                else -> {
                                    Image(
                                        painter = painterResource(id = R.drawable.family_ai),
                                        contentDescription = "AI illustration",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Fit
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color(0xFFF8F2FD))
                            .border(2.dp, Color(0xFFD6C4F3), RoundedCornerShape(24.dp))
                            .clickable { onUploadClick() }
                            .padding(vertical = 26.dp, horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFE6D7FB)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.CloudUpload,
                                    null,
                                    tint = PurpleSoft,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                "Upload photo",
                                style = MaterialTheme.typography.headlineSmall,
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                "Recommended: show their face clearly",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Surface(
                        onClick = { showTextGenerator = !showTextGenerator },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = Color(0xFFFFFAF4),
                        border = BorderStroke(1.5.dp, Color(0xFFE9D6C8)),
                        shadowElevation = 2.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFFFE8DA)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color(0xFFE0915B),
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Generate with AI",
                                    color = TextPrimary,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Skip photo and create a custom illustration",
                                    color = TextSecondary,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFF7EBDD)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (showTextGenerator) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = Color(0xFFE0915B)
                                )
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = showTextGenerator) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 14.dp)
                            .background(Color(0xFFF8F2FD))
                            .border(1.dp, Color(0xFFD6C4F3), RoundedCornerShape(24.dp))
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "Describe your child",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Add a few details to help AI create your child’s illustration.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        OutlinedTextField(
                            value = childDescription,
                            onValueChange = onChildDescriptionChange,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(190.dp),
                            shape = RoundedCornerShape(24.dp),
                            placeholder = {
                                Text(
                                    text = "Example:\n\n• 5 year old boy\n• loves dinosaurs and football\n• brown eyes\n• chestnut hair\n• cheerful personality",
                                    color = TextSecondary,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black,
                                focusedContainerColor = Color(0xFFF5EFFC),
                                unfocusedContainerColor = Color(0xFFF5EFFC),
                                focusedBorderColor = PurpleSoft,
                                unfocusedBorderColor = Color(0xFFD6C4F3)
                            )
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = {
                                onGenerateFromText(childDescription)
                            },
                            enabled = childDescription.isNotBlank(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(58.dp),
                            shape = RoundedCornerShape(28.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Transparent,
                                disabledContainerColor = Color.Transparent
                            ),
                            contentPadding = PaddingValues()
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        brush = if (childDescription.isNotBlank()) {
                                            Brush.horizontalGradient(
                                                listOf(
                                                    PurpleSoft,
                                                    PurpleLight
                                                )
                                            )
                                        } else {
                                            Brush.horizontalGradient(
                                                listOf(
                                                    Color.LightGray,
                                                    Color.Gray
                                                )
                                            )
                                        },
                                        shape = RoundedCornerShape(28.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {

                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )

                                    Spacer(modifier = Modifier.width(8.dp))

                                    Text(
                                        text = if (isGeneratingAi) "Generating..." else "Generate AI Image",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.titleMedium
                                    )

                                }
                            }
                        }
                    }
                }
            }

            generationError?.let {
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = it,
                    color = Color.Red,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onContinue,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.horizontalGradient(
                                listOf(
                                    Color(0xFFB28AF5),
                                    Color(0xFFD7A6F8)
                                )
                            ),
                            shape = RoundedCornerShape(26.dp)
                        )
                        .padding(vertical = 18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Continue",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            }
        }
    }

    if (showPreview && (generatedBitmap != null || savedGeneratedPhoto != null)) {
        Dialog(onDismissRequest = { showPreview = false }) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.Center),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    if (generatedBitmap != null) {
                        Image(
                            bitmap = generatedBitmap.asImageBitmap(),
                            contentDescription = null,
                            modifier = Modifier.fillMaxWidth(),
                            contentScale = ContentScale.Fit
                        )
                    } else {
                        AsyncImage(
                            model = savedGeneratedPhoto,
                            contentDescription = null,
                            modifier = Modifier.fillMaxWidth(),
                            contentScale = ContentScale.Fit
                        )
                    }
                }

                IconButton(
                    onClick = { showPreview = false },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = Color.Black
                    )
                }
            }
        }
    }
}
@Composable
private fun PromptCard(
    prompt: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFF4F0FF)
        ),
        border = BorderStroke(
            1.dp,
            Color(0xFFCBB8FF)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = PurpleSoft,
                        modifier = Modifier.size(18.dp)
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    Text(
                        text = "From your description",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = TextPrimary
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Divider(
                    color = Color(0xFFE3DAFA),
                    thickness = 1.dp
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = if (prompt.length > 55) prompt.take(55) + "..." else prompt,
                    fontSize = 11.sp,
                    color = TextPrimary,
                    lineHeight = 15.sp
                )
            }

            Text(
                text = "AI generated illustration",
                fontSize = 10.sp,
                color = PurpleSoft,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
private fun saveBitmapToFile(context: Context, bitmap: Bitmap): String? {
    return try {
        val file = File(context.filesDir, "generated_child_profile_${System.currentTimeMillis()}.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        file.absolutePath
    } catch (e: Exception) {
        null
    }
}

private fun saveUriToFile(context: Context, uri: Uri): String? {
    return try {
        val file = File(context.filesDir, "uploaded_child_profile.jpg")
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(file).use { output ->
                input.copyTo(output)
            }
        } ?: return null
        file.absolutePath
    } catch (e: Exception) {
        null
    }
}

private fun Map<String, Any>.childCreateString(key: String): String {
    return this[key] as? String ?: ""
}





