package com.example.parentingsupport.ui.screens

import android.Manifest
import android.app.TimePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.parentingsupport.R
import com.example.parentingsupport.data.UserPrefs
import com.example.parentingsupport.navigation.Routes
import com.example.parentingsupport.notifications.DailyReminderScheduler
import com.example.parentingsupport.ui.components.BottomNavBar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

private val ProfileBg = Color(0xFFFBF9FF)
private val ProfileCard = Color(0xFFFFFFFF)
private val ProfileText = Color(0xFF24184F)
private val ProfileMuted = Color(0xFF8B7AA8)
private val ProfilePurple = Color(0xFF8E62F2)
private val ProfilePurpleSoft = Color(0xFFF1E9FF)
private val ProfileGreen = Color(0xFF36B36B)
private const val ReminderPrefsName = "daily_reminder_preferences"
private const val ReminderEnabledKey = "enabled"
private const val ReminderTimeKey = "time"
private const val ReminderConfiguredKey = "configured_by_user"

private fun reminderEnabledKey(uid: String) = "${ReminderEnabledKey}_$uid"
private fun reminderTimeKey(uid: String) = "${ReminderTimeKey}_$uid"
private fun reminderConfiguredKey(uid: String) = "${ReminderConfiguredKey}_$uid"

private data class ParentProfileUi(
    val firstName: String = "Parent",
    val email: String = "",
    val memberSince: String = "Today"
)

private data class ChildProfileUi(
    val name: String = "Add your child",
    val ageText: String = "No age yet",
    val gender: String = "",
    val description: String = "",
    val generatedPhotoPath: String = "",
    val hasProfile: Boolean = false
)

@Composable
fun ProfileScreen(navController: NavController) {
    val context = LocalContext.current
    val prefs = remember { UserPrefs(context) }
    val scope = rememberCoroutineScope()
    val auth = remember { FirebaseAuth.getInstance() }
    val currentUserId = auth.currentUser?.uid.orEmpty()
    val localReminderEnabledKey = remember(currentUserId) { reminderEnabledKey(currentUserId) }
    val localReminderTimeKey = remember(currentUserId) { reminderTimeKey(currentUserId) }
    val localReminderConfiguredKey = remember(currentUserId) { reminderConfiguredKey(currentUserId) }
    val reminderPrefs = remember {
        context.getSharedPreferences(ReminderPrefsName, android.content.Context.MODE_PRIVATE)
    }
    val hadLocalReminderPreference = remember(currentUserId) {
        currentUserId.isNotBlank() &&
                reminderPrefs.getBoolean(localReminderConfiguredKey, false) &&
                reminderPrefs.contains(localReminderEnabledKey) &&
                reminderPrefs.contains(localReminderTimeKey)
    }

    var parent by remember { mutableStateOf(ParentProfileUi()) }
    var child by remember {
        mutableStateOf(
            ChildProfileLocalStore.load(context)?.toChildProfile() ?: ChildProfileUi()
        )
    }
    var notificationsEnabled by remember {
        mutableStateOf(
            currentUserId.isNotBlank() &&
                    reminderPrefs.getBoolean(localReminderConfiguredKey, false) &&
                    reminderPrefs.getBoolean(localReminderEnabledKey, false)
        )
    }
    var reminderTime by remember {
        mutableStateOf(
            if (currentUserId.isNotBlank()) {
                reminderPrefs
                    .takeIf { it.getBoolean(localReminderConfiguredKey, false) }
                    ?.getString(localReminderTimeKey, null)
                    .orEmpty()
            } else {
                ""
            }
        )
    }
    var pendingReminderTime by remember { mutableStateOf(reminderTime) }
    var reminderChangedThisSession by remember { mutableStateOf(false) }
    var showAccountDialog by remember { mutableStateOf(false) }
    var showNotificationsDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }

    fun openChildEditor(step: Int = 1) {
        navController.currentBackStackEntry?.savedStateHandle?.set("open_child_step", step)
        navController.navigate(Routes.CHILD_CREATE)
    }

    fun saveReminderPreference(enabled: Boolean, time: String) {
        notificationsEnabled = enabled
        reminderTime = time
        pendingReminderTime = time
        reminderChangedThisSession = true

        reminderPrefs.edit()
            .putBoolean(localReminderEnabledKey, enabled)
            .putString(localReminderTimeKey, time)
            .putBoolean(localReminderConfiguredKey, true)
            .apply()

        if (enabled) {
            DailyReminderScheduler.schedule(context, time, parent.firstName)
        } else {
            DailyReminderScheduler.cancel(context)
        }

        val uid = auth.currentUser?.uid ?: return
        FirebaseFirestore.getInstance()
            .collection("users")
            .document(uid)
            .collection("settings")
            .document("notifications")
            .set(
                mapOf(
                    "dailyReminders" to enabled,
                    "reminderTime" to time,
                    "configuredByUser" to true,
                    "updatedAt" to System.currentTimeMillis()
                ),
                SetOptions.merge()
            )
    }

    val exactAlarmPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        saveReminderPreference(true, pendingReminderTime)
    }

    fun requestExactAlarmAccessOrSave(time: String) {
        pendingReminderTime = time
        val needsExactAlarmAccess = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                !DailyReminderScheduler.canScheduleExactAlarms(context)

        if (needsExactAlarmAccess) {
            val intent = Intent(
                Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                Uri.parse("package:${context.packageName}")
            )
            exactAlarmPermissionLauncher.launch(intent)
        } else {
            saveReminderPreference(true, time)
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            requestExactAlarmAccessOrSave(pendingReminderTime)
        } else {
            saveReminderPreference(false, pendingReminderTime)
        }
    }

    fun enableReminders(selectedTime: String = reminderTime) {
        reminderTime = selectedTime
        pendingReminderTime = selectedTime
        val needsPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED

        if (needsPermission) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            requestExactAlarmAccessOrSave(selectedTime)
        }
    }

    LaunchedEffect(Unit) {
        val currentUser = auth.currentUser ?: return@LaunchedEffect
        val db = FirebaseFirestore.getInstance()
        val uid = currentUser.uid

        if (hadLocalReminderPreference) {
            saveReminderPreference(notificationsEnabled, reminderTime)
        }

        val navState = navController.previousBackStackEntry?.savedStateHandle
            ?: navController.currentBackStackEntry?.savedStateHandle
        val navigationChildName = navState?.get<String>("child_name").orEmpty()
        if (navigationChildName.isNotBlank()) {
            val navigationBirthDate = navState?.get<String>("child_birth_date").orEmpty()
            val navigationAge = navState?.get<Int>("child_age_years") ?: 0
            val navigationGender = navState?.get<String>("child_gender").orEmpty()
            val navigationDescription = navState?.get<String>("child_description").orEmpty()
            val navigationImagePath = navState?.get<String>("child_image_path")

            ChildProfileLocalStore.save(
                context = context,
                name = navigationChildName,
                birthDate = navigationBirthDate,
                age = navigationAge,
                gender = navigationGender,
                description = navigationDescription,
                imagePath = navigationImagePath,
                preferences = emptyList()
            )
        }

        ChildProfileLocalStore.load(context)?.let { localChild ->
            child = localChild.toChildProfile()
        }

        db.collection("users").document(uid).get()
            .addOnSuccessListener { doc ->
                val firstName = doc.getString("firstName")?.takeIf { it.isNotBlank() } ?: "Parent"
                val email = doc.getString("email")?.takeIf { it.isNotBlank() } ?: currentUser.email.orEmpty()
                parent = ParentProfileUi(
                    firstName = firstName,
                    email = email,
                    memberSince = formatMemberSince(
                        doc.getLong("createdAt") ?: currentUser.metadata?.creationTimestamp
                    )
                )
            }

        val childrenRef = db.collection("users").document(uid).collection("children")
        childrenRef.document("primary").get()
            .addOnSuccessListener { primaryDoc ->
                if (primaryDoc.exists()) {
                    child = primaryDoc.toChildProfile()
                } else {
                    childrenRef.limit(1).get().addOnSuccessListener { result ->
                        val firstChild = result.documents.firstOrNull()
                        child = firstChild?.toChildProfile()
                            ?: ChildProfileLocalStore.load(context)?.toChildProfile()
                            ?: ChildProfileUi()
                    }
                }
            }

        db.collection("users").document(uid)
            .collection("settings")
            .document("notifications")
            .get()
            .addOnSuccessListener { doc ->
                if (hadLocalReminderPreference || reminderChangedThisSession) {
                    return@addOnSuccessListener
                }

                val configuredByUser = doc.getBoolean("configuredByUser") ?: false
                val enabled = configuredByUser && (doc.getBoolean("dailyReminders") ?: false)
                val time = if (configuredByUser) doc.getString("reminderTime").orEmpty() else ""
                notificationsEnabled = enabled
                reminderTime = time
                pendingReminderTime = time
                reminderPrefs.edit()
                    .putBoolean(localReminderEnabledKey, enabled)
                    .putString(localReminderTimeKey, time)
                    .putBoolean(localReminderConfiguredKey, configuredByUser)
                    .apply()
                if (enabled) {
                    DailyReminderScheduler.schedule(context, time, parent.firstName)
                }
            }
    }

    Scaffold(
        containerColor = ProfileBg,
        bottomBar = { BottomNavBar(navController) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(ProfileBg)
                .padding(innerPadding)
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 22.dp)
        ) {
            ProfileTopBar(onSettingsClick = { showAccountDialog = true })

            Spacer(Modifier.height(18.dp))

            ParentProfileCard(
                parent = parent
            )

            Spacer(Modifier.height(22.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "My Child",
                    color = ProfileText,
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "+ Add Child",
                    color = ProfilePurple,
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.clickable { openChildEditor() }
                )
            }

            Spacer(Modifier.height(10.dp))

            ChildProfileCard(
                child = child,
                onClick = { openChildEditor() }
            )

            Spacer(Modifier.height(16.dp))

            ProfileStatusStrip(
                child = child,
                remindersEnabled = notificationsEnabled,
                reminderTime = reminderTime
            )

            Spacer(Modifier.height(16.dp))

            ProfileMenuCard(
                notificationsEnabled = notificationsEnabled,
                reminderTime = reminderTime,
                onAccount = { showAccountDialog = true },
                onNotifications = { showNotificationsDialog = true },
                onHelp = { showHelpDialog = true },
                onLogout = {
                    DailyReminderScheduler.cancel(context)
                    auth.signOut()
                    scope.launch { prefs.logout() }
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0)
                        launchSingleTop = true
                    }
                }
            )
            Spacer(Modifier.height(16.dp))

            ThankYouCard()

            Spacer(Modifier.height(18.dp))
        }
    }

    if (showAccountDialog) {
        AccountDialog(
            parent = parent,
            child = child,
            onDismiss = { showAccountDialog = false },
            onEditChild = {
                showAccountDialog = false
                openChildEditor()
            },
            onEditPhoto = {
                showAccountDialog = false
                openChildEditor(3)
            }
        )
    }

    if (showNotificationsDialog) {
        NotificationsDialog(
            enabled = notificationsEnabled,
            time = reminderTime,
            onDismiss = { showNotificationsDialog = false },
            onEnabledChange = { enabled ->
                if (enabled) enableReminders() else saveReminderPreference(false, reminderTime)
            },
            onTimeSelected = { time ->
                enableReminders(time)
            }
        )
    }

    if (showHelpDialog) {
        HelpSupportDialog(onDismiss = { showHelpDialog = false })
    }
}

@Composable
private fun ProfileTopBar(onSettingsClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Profile",
            color = ProfileText,
            fontWeight = FontWeight.ExtraBold,
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.Default.Settings,
            contentDescription = "Settings",
            tint = ProfileText,
            modifier = Modifier
                .size(27.dp)
                .clickable { onSettingsClick() }
        )
    }
}

@Composable
private fun ParentProfileCard(
    parent: ParentProfileUi
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = ProfileCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(15.dp))
                        .background(ProfilePurpleSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.FavoriteBorder,
                        contentDescription = null,
                        tint = ProfilePurple,
                        modifier = Modifier.size(25.dp)
                    )
                }

                Spacer(Modifier.width(14.dp))

                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Hi, ${parent.firstName}!",
                        color = ProfileText,
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Your space to support and understand your child.",
                        color = ProfileMuted,
                        fontWeight = FontWeight.Medium,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = null,
                    tint = ProfilePurple,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Member since ",
                    color = ProfileMuted,
                    style = MaterialTheme.typography.labelMedium
                )
                Text(
                    text = parent.memberSince,
                    color = ProfileText,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

@Composable
private fun ChildProfileCard(child: ChildProfileUi, onClick: () -> Unit) {
    val childPhotoModel: Any? = child.generatedPhotoPath
        .takeIf { it.isNotBlank() }
        ?.let { source ->
            if (source.startsWith("http://") || source.startsWith("https://")) source
            else File(source).takeIf { it.exists() }
        }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = ProfileCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (childPhotoModel != null) {
                AsyncImage(
                    model = childPhotoModel,
                    contentDescription = "Child profile photo",
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                Image(
                    painter = painterResource(id = childAvatarRes(child.gender)),
                    contentDescription = "Child avatar",
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(Modifier.width(14.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    text = child.name,
                    color = ProfileText,
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = child.ageText,
                    color = ProfileMuted,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(4.dp))
                Surface(
                    shape = RoundedCornerShape(50.dp),
                    color = if (child.hasProfile) Color(0xFFEAF8EF) else ProfilePurpleSoft
                ) {
                    Text(
                        text = if (child.hasProfile) "Active" else "Create profile",
                        color = if (child.hasProfile) ProfileGreen else ProfilePurple,
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }

            Icon(
                imageVector = Icons.Default.KeyboardArrowRight,
                contentDescription = null,
                tint = ProfileText
            )
        }
    }
}

@Composable
private fun ProfileStatusStrip(
    child: ChildProfileUi,
    remindersEnabled: Boolean,
    reminderTime: String
) {
    val completed = listOf(child.hasProfile, remindersEnabled).count { it }
    val progress = completed / 2f
    val title = if (completed == 2) "Family setup is ready" else "Complete your family setup"
    val subtitle = when (completed) {
        0 -> "Add your child profile and turn on daily reminders for a smarter experience."
        1 -> "One more step unlocks a smoother daily rhythm."
        else -> "Profile and reminders are synced for today."
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color(0xFFFFFFFF),
                            Color(0xFFF8F1FF),
                            Color(0xFFF5FFF8)
                        )
                    )
                )
                .border(1.dp, Color(0xFFE8DAFF), RoundedCornerShape(24.dp))
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(ProfilePurpleSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (completed == 2) Icons.Default.CheckCircle else Icons.Default.Settings,
                        contentDescription = null,
                        tint = if (completed == 2) ProfileGreen else ProfilePurple,
                        modifier = Modifier.size(23.dp)
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        color = ProfileText,
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        color = ProfileMuted,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50.dp),
                    color = if (completed == 2) Color(0xFFEAF8EF) else ProfilePurpleSoft
                ) {
                    Text(
                        text = "$completed/2",
                        color = if (completed == 2) ProfileGreen else ProfilePurple,
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50.dp))
                    .background(Color(0xFFEDE6F8))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .height(8.dp)
                        .clip(RoundedCornerShape(50.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(ProfilePurple, Color(0xFF35C474))
                            )
                        )
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SetupStatusChip(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.ChildCare,
                    title = "Child profile",
                    value = if (child.hasProfile) "Ready" else "Add details",
                    ready = child.hasProfile
                )
                SetupStatusChip(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.Alarm,
                    title = "Reminder",
                    value = if (remindersEnabled) reminderTime else "Off",
                    ready = remindersEnabled
                )
            }
        }
    }
}

@Composable
private fun SetupStatusChip(
    modifier: Modifier,
    icon: ImageVector,
    title: String,
    value: String,
    ready: Boolean
) {
    Surface(
        modifier = modifier.heightIn(min = 66.dp),
        shape = RoundedCornerShape(18.dp),
        color = Color.White.copy(alpha = 0.90f),
        border = BorderStroke(1.dp, if (ready) Color(0xFFD8F1E0) else Color(0xFFEDE5F8))
    ) {
        Row(
            modifier = Modifier.padding(11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(if (ready) Color(0xFFEAF8EF) else ProfilePurpleSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = if (ready) ProfileGreen else ProfilePurple,
                    modifier = Modifier.size(17.dp)
                )
            }
            Spacer(Modifier.width(9.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = ProfileMuted,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = value,
                    color = if (ready) ProfileGreen else ProfileText,
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ProfileMenuCard(
    notificationsEnabled: Boolean,
    reminderTime: String,
    onAccount: () -> Unit,
    onNotifications: () -> Unit,
    onHelp: () -> Unit,
    onLogout: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = ProfileCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column {
            ProfileMenuRow(
                icon = Icons.Default.PersonOutline,
                title = "Account",
                subtitle = "Edit your child profile and photo",
                onClick = onAccount
            )
            ProfileDivider()
            ProfileMenuRow(
                icon = Icons.Default.NotificationsNone,
                title = "Notifications",
                subtitle = if (notificationsEnabled) "Daily reminder at $reminderTime" else "Daily reminders are off",
                trailingText = if (notificationsEnabled) "On" else "Off",
                onClick = onNotifications
            )
            ProfileDivider()
            ProfileMenuRow(
                icon = Icons.Default.HelpOutline,
                title = "Help & Support",
                subtitle = "FAQ, safety note and contact",
                onClick = onHelp
            )
            ProfileDivider()
            ProfileMenuRow(
                icon = Icons.Default.Logout,
                title = "Log out",
                subtitle = "Exit your account safely",
                onClick = onLogout
            )
        }
    }
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    trailingText: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 18.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = ProfileText,
            modifier = Modifier.size(23.dp)
        )
        Spacer(Modifier.width(18.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = ProfileText,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = subtitle,
                color = ProfileMuted,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        trailingText?.let {
            Surface(
                shape = RoundedCornerShape(50.dp),
                color = if (it == "On") Color(0xFFEAF8EF) else ProfilePurpleSoft
            ) {
                Text(
                    text = it,
                    color = if (it == "On") ProfileGreen else ProfilePurple,
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            Spacer(Modifier.width(8.dp))
        }
        Icon(
            imageVector = Icons.Default.KeyboardArrowRight,
            contentDescription = null,
            tint = ProfileText
        )
    }
}

@Composable
private fun ProfileDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(Color(0xFFF0ECF8))
    )
}

@Composable
private fun ThankYouCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = ProfilePurpleSoft),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.padding(22.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.FavoriteBorder,
                    contentDescription = null,
                    tint = ProfilePurple,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(Modifier.width(16.dp))
            Column {
                Text(
                    text = "Thank you for being here",
                    color = ProfileText,
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    text = "Every small step matters.",
                    color = ProfileMuted,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
private fun AccountDialog(
    parent: ParentProfileUi,
    child: ChildProfileUi,
    onDismiss: () -> Unit,
    onEditChild: () -> Unit,
    onEditPhoto: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        containerColor = Color.White,
        title = {
            Text(
                text = "Account",
                color = ProfileText,
                fontWeight = FontWeight.ExtraBold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                DialogInfoRow(
                    icon = Icons.Default.PersonOutline,
                    title = parent.firstName,
                    subtitle = parent.email.ifBlank { "Parent account" }
                )
                DialogInfoRow(
                    icon = Icons.Default.ChildCare,
                    title = child.name,
                    subtitle = if (child.hasProfile) "${child.ageText} - ${childGenderLabel(child.gender)}" else "Create your child profile"
                )
                if (child.description.isNotBlank()) {
                    Text(
                        text = child.description,
                        color = ProfileMuted,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                DialogActionCard(
                    icon = Icons.Default.Edit,
                    title = "Edit child profile",
                    subtitle = "Update name, birth date, gender, interests and description.",
                    onClick = onEditChild
                )
                DialogActionCard(
                    icon = Icons.Default.CalendarMonth,
                    title = "Update family image",
                    subtitle = "Go to the photo step and generate or upload a new image.",
                    onClick = onEditPhoto
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = ProfilePurple, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun NotificationsDialog(
    enabled: Boolean,
    time: String,
    onDismiss: () -> Unit,
    onEnabledChange: (Boolean) -> Unit,
    onTimeSelected: (String) -> Unit
) {
    val context = LocalContext.current
    val timeParts = time.split(":")
    val selectedHour = timeParts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: 20
    val selectedMinute = timeParts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 0

    fun showTimePicker() {
        TimePickerDialog(
            context,
            { _, hour, minute ->
                onTimeSelected(String.format(Locale.getDefault(), "%02d:%02d", hour, minute))
            },
            selectedHour,
            selectedMinute,
            true
        ).apply {
            setTitle("Choose reminder time")
        }.show()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        containerColor = Color.White,
        title = {
            Text(
                text = "Notifications",
                color = ProfileText,
                fontWeight = FontWeight.ExtraBold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFFF8F3FF),
                    border = BorderStroke(1.dp, Color(0xFFE8DAFF))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Alarm, contentDescription = null, tint = ProfilePurple)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = "Daily reminder",
                                color = ProfileText,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "A gentle phone reminder for one small parenting moment.",
                                color = ProfileMuted,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Switch(
                            checked = enabled,
                            onCheckedChange = { shouldEnable ->
                                if (shouldEnable && time.isBlank()) {
                                    showTimePicker()
                                } else {
                                    onEnabledChange(shouldEnable)
                                }
                            }
                        )
                    }
                }

                Text(
                    text = "Reminder time",
                    color = ProfileText,
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.labelLarge
                )

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showTimePicker() },
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFFF8F3FF),
                    border = BorderStroke(1.dp, Color(0xFFE8DAFF))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = null,
                                tint = ProfilePurple,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = time.ifBlank { "Not set" },
                                color = ProfileText,
                                fontWeight = FontWeight.ExtraBold,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Tap to choose any time",
                                color = ProfileMuted,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowRight,
                            contentDescription = "Choose reminder time",
                            tint = ProfileMuted
                        )
                    }
                }

                Text(
                    text = if (enabled && time.isNotBlank()) {
                        "Saved and scheduled for every day at $time."
                    } else {
                        "Turn it on and choose a time when you want daily reminders."
                    },
                    color = ProfileMuted,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done", color = ProfilePurple, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun HelpSupportDialog(onDismiss: () -> Unit) {
    val uriHandler = LocalUriHandler.current

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        containerColor = Color.White,
        title = {
            Text(
                text = "Help & Support",
                color = ProfileText,
                fontWeight = FontWeight.ExtraBold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                DialogInfoRow(
                    icon = Icons.Default.Info,
                    title = "How profiles work",
                    subtitle = "The app personalizes content from your child's saved name, age, gender, interests and image."
                )
                DialogInfoRow(
                    icon = Icons.Default.Shield,
                    title = "Safety note",
                    subtitle = "Advice is supportive, not a medical diagnosis. Contact a professional for urgent concerns."
                )
                DialogActionCard(
                    icon = Icons.Default.Email,
                    title = "Contact support",
                    subtitle = "Send us a message if something does not work as expected.",
                    onClick = {
                        uriHandler.openUri("mailto:support@parentingsupport.app?subject=ParentingSupport%20Help")
                    }
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = ProfilePurple, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun DialogInfoRow(icon: ImageVector, title: String, subtitle: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(ProfilePurpleSoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = ProfilePurple, modifier = Modifier.size(21.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(text = title, color = ProfileText, fontWeight = FontWeight.ExtraBold)
            Text(
                text = subtitle,
                color = ProfileMuted,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DialogActionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFFFBF8FF),
        border = BorderStroke(1.dp, Color(0xFFEDE5F8))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = ProfilePurple, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(text = title, color = ProfileText, fontWeight = FontWeight.ExtraBold)
                Text(
                    text = subtitle,
                    color = ProfileMuted,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, tint = ProfileMuted)
        }
    }
}

private fun DocumentSnapshot.toChildProfile(): ChildProfileUi {
    val name = getString("name")?.takeIf { it.isNotBlank() } ?: "Your child"
    val gender = getString("gender").orEmpty()
    val birthDate = getString("birthDate")
    val ageYears = getLong("age")?.toInt()

    return ChildProfileUi(
        name = name,
        ageText = formatChildAge(birthDate, ageYears),
        gender = gender,
        description = getString("description").orEmpty(),
        generatedPhotoPath = getString("imageUrl")?.takeIf { it.isNotBlank() }
            ?: getString("imagePath").orEmpty(),
        hasProfile = true
    )
}

private fun Map<String, Any>.toChildProfile(): ChildProfileUi {
    val name = stringValue("name").takeIf { it.isNotBlank() } ?: "Your child"
    val gender = stringValue("gender")
    val birthDate = stringValue("birthDate").takeIf { it.isNotBlank() }
    val ageYears = numberValue("age")?.toInt()

    return ChildProfileUi(
        name = name,
        ageText = formatChildAge(birthDate, ageYears),
        gender = gender,
        description = stringValue("description"),
        generatedPhotoPath = stringValue("imagePath").takeIf { source ->
            source.isNotBlank() && (source.startsWith("http://") || source.startsWith("https://") || File(source).exists())
        } ?: stringValue("imageUrl"),
        hasProfile = true
    )
}

private fun Map<String, Any>.stringValue(key: String): String {
    return this[key] as? String ?: ""
}

private fun Map<String, Any>.numberValue(key: String): Number? {
    return this[key] as? Number
}

private fun childGenderLabel(gender: String): String {
    val normalized = gender.lowercase(Locale.ENGLISH)
    return when {
        normalized == "female" || normalized.contains("girl") || normalized.contains("fata") -> "Girl"
        normalized == "male" || normalized.contains("boy") || normalized.contains("baiat") -> "Boy"
        else -> "Child"
    }
}

private fun childAvatarRes(gender: String): Int {
    val normalized = gender.lowercase(Locale.ENGLISH)
    return when {
        normalized == "female" || normalized.contains("girl") || normalized.contains("fata") -> R.drawable.profile_child_girl
        normalized == "male" || normalized.contains("boy") || normalized.contains("baiat") -> R.drawable.profile_child_boy
        else -> R.drawable.profile_child_girl
    }
}

private fun formatMemberSince(timestamp: Long?): String {
    val date = timestamp?.let { Date(it) } ?: Date()
    return SimpleDateFormat("MMMM yyyy", Locale.ENGLISH).format(date)
}

private fun formatChildAge(birthDate: String?, ageYears: Int?): String {
    val parsed = birthDate
        ?.takeIf { it.isNotBlank() }
        ?.let { runCatching { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).parse(it) }.getOrNull() }

    if (parsed != null) {
        val birth = Calendar.getInstance().apply { time = parsed }
        val today = Calendar.getInstance()
        var years = today.get(Calendar.YEAR) - birth.get(Calendar.YEAR)
        var months = today.get(Calendar.MONTH) - birth.get(Calendar.MONTH)

        if (today.get(Calendar.DAY_OF_MONTH) < birth.get(Calendar.DAY_OF_MONTH)) {
            months -= 1
        }
        if (months < 0) {
            years -= 1
            months += 12
        }

        years = years.coerceAtLeast(0)
        months = months.coerceAtLeast(0)

        return when {
            years == 0 && months == 0 -> "under 1 month"
            years == 0 -> "$months ${plural(months, "month")}"
            months == 0 -> "$years ${plural(years, "year")}"
            else -> "$years ${plural(years, "year")} $months ${plural(months, "month")}"
        }
    }

    return ageYears?.let { "$it ${plural(it, "year")}" } ?: "No age yet"
}

private fun plural(value: Int, word: String): String {
    return if (value == 1) word else "${word}s"
}
