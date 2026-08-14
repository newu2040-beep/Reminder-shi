package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.QueryStats
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.ui.theme.NaturalLilacLight
import com.example.ui.theme.NaturalPurple
import com.example.ui.theme.NaturalPurpleDark
import com.example.ui.theme.NaturalTeal
import com.example.ui.theme.NaturalTealBorder
import com.example.ui.theme.NaturalTealContainer
import com.example.ui.theme.NaturalTealDark
import com.example.util.PermissionHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class PermissionRequestType {
    NONE,
    RUNTIME_CAMERA,
    RUNTIME_NOTIFICATION,
    INTENT_SETTINGS
}

data class OnboardingStep(
    val id: String,
    val title: String,
    val headline: String,
    val rationale: String,
    val icon: ImageVector,
    val actionText: String,
    val disclosureTag: String,
    val requestType: PermissionRequestType,
    val checkGranted: (Context) -> Boolean,
    val onRequestIntent: ((Context, Activity?) -> Unit)? = null
)

@Composable
fun OnboardingScreen(
    onFinishOnboarding: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val scope = rememberCoroutineScope()

    var currentStepIndex by remember { mutableIntStateOf(0) }
    var resumeTrigger by remember { mutableIntStateOf(0) }
    var isAutoAdvancing by remember { mutableStateOf(false) }

    // Runtime Permission Launchers for Instant Permission Detection
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            resumeTrigger++
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            resumeTrigger++
        }
    }

    // Auto-detect permissions on app lifecycle resume (when returning from System Settings)
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                resumeTrigger++
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val steps = remember {
        listOf(
            OnboardingStep(
                id = "welcome",
                title = "Welcome to REMINDERSHI",
                headline = "Lock Distractions. Prove Success.",
                rationale = "Beat procrastination with real-time app & game locking and verified photo completion proof for every focus session.",
                icon = Icons.Default.Lock,
                actionText = "Get Started",
                disclosureTag = "Accountability Core",
                requestType = PermissionRequestType.NONE,
                checkGranted = { true }
            ),
            OnboardingStep(
                id = "usage_stats",
                title = "App & Game Detection",
                headline = "Detect Real-time Apps",
                rationale = "Usage access enables REMINDERSHI to immediately detect when distracting apps or games are launched on your device.",
                icon = Icons.Default.QueryStats,
                actionText = "Grant Usage Access",
                disclosureTag = "Usage Stats Permission",
                requestType = PermissionRequestType.INTENT_SETTINGS,
                checkGranted = { PermissionHelper.hasUsageStatsPermission(it) },
                onRequestIntent = { ctx, _ -> PermissionHelper.openUsageStatsSettings(ctx) }
            ),
            OnboardingStep(
                id = "overlay",
                title = "Lock Overlay",
                headline = "Display Accountability Card",
                rationale = "Overlay permission displays the full-screen 'Stop Scrolling' block screen over locked apps and games until tasks are done.",
                icon = Icons.Default.Layers,
                actionText = "Enable Display Overlay",
                disclosureTag = "System Alert Window",
                requestType = PermissionRequestType.INTENT_SETTINGS,
                checkGranted = { PermissionHelper.hasOverlayPermission(it) },
                onRequestIntent = { ctx, _ -> PermissionHelper.openOverlaySettings(ctx) }
            ),
            OnboardingStep(
                id = "accessibility",
                title = "Instant Interception",
                headline = "Accessibility Protection",
                rationale = "Used strictly to identify blocked app and game launches in real-time and immediately present the completion prompt.",
                icon = Icons.Default.AccessibilityNew,
                actionText = "Enable Accessibility",
                disclosureTag = "Accessibility Service Disclosure (Google Play Policy)",
                requestType = PermissionRequestType.INTENT_SETTINGS,
                checkGranted = { PermissionHelper.isAccessibilityServiceEnabled(it) },
                onRequestIntent = { ctx, _ -> PermissionHelper.openAccessibilitySettings(ctx) }
            ),
            OnboardingStep(
                id = "camera",
                title = "Photo Proof Verification",
                headline = "Live Camera Proof",
                rationale = "Live camera access is needed so you can take real-time photos showing task completion (gallery uploads are restricted for integrity).",
                icon = Icons.Default.PhotoCamera,
                actionText = "Allow Camera Access",
                disclosureTag = "Camera Hardware",
                requestType = PermissionRequestType.RUNTIME_CAMERA,
                checkGranted = { PermissionHelper.hasCameraPermission(it) }
            ),
            OnboardingStep(
                id = "notifications",
                title = "Escalating Reminders",
                headline = "Stay On Track",
                rationale = "Required to send timely focus reminders, task countdowns, and escalating nudges so you never miss a deadline.",
                icon = Icons.Default.NotificationsActive,
                actionText = "Enable Notifications",
                disclosureTag = "Notification Channel",
                requestType = PermissionRequestType.RUNTIME_NOTIFICATION,
                checkGranted = { PermissionHelper.hasNotificationPermission(it) }
            ),
            OnboardingStep(
                id = "commitment",
                title = "Commitment Lock (Optional)",
                headline = "Device Admin Protection",
                rationale = "Protects against impulsive uninstalls during active focus lock sessions to ensure absolute accountability.",
                icon = Icons.Default.Security,
                actionText = "Enable Commitment Lock",
                disclosureTag = "Device Administrator",
                requestType = PermissionRequestType.INTENT_SETTINGS,
                checkGranted = { PermissionHelper.isDeviceAdminActive(it) },
                onRequestIntent = { _, act ->
                    if (act != null) {
                        PermissionHelper.requestDeviceAdmin(act)
                    }
                }
            )
        )
    }

    val currentStep = steps.getOrElse(currentStepIndex) { steps.first() }
    val isGranted = currentStep.checkGranted(context)

    // AUTOMATIC ADVANCE ENGINE:
    // Periodically and reactively checks if the current permission step has been granted.
    // As soon as user allows the permission (or returns from settings), it automatically shifts to the next permission!
    LaunchedEffect(currentStepIndex, resumeTrigger) {
        if (currentStepIndex == 0) return@LaunchedEffect

        // Realtime Polling Loop while on permission step
        while (isActive) {
            val granted = currentStep.checkGranted(context)
            if (granted && !isAutoAdvancing) {
                isAutoAdvancing = true
                delay(450) // brief celebratory pause for user feedback
                isAutoAdvancing = false

                if (currentStepIndex < steps.size - 1) {
                    currentStepIndex++
                } else {
                    onFinishOnboarding()
                }
                break
            }
            delay(350)
        }
    }

    fun requestCurrentStepPermission() {
        when (currentStep.requestType) {
            PermissionRequestType.RUNTIME_CAMERA -> {
                cameraPermissionLauncher.launch(android.Manifest.permission.CAMERA)
            }
            PermissionRequestType.RUNTIME_NOTIFICATION -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    resumeTrigger++
                }
            }
            PermissionRequestType.INTENT_SETTINGS -> {
                currentStep.onRequestIntent?.invoke(context, activity)
            }
            PermissionRequestType.NONE -> {
                if (currentStepIndex < steps.size - 1) {
                    currentStepIndex++
                } else {
                    onFinishOnboarding()
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Progress Bar & Steps
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "PERMISSIONS SETUP",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = NaturalPurple,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Step ${currentStepIndex + 1} of ${steps.size}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                LinearProgressIndicator(
                    progress = { (currentStepIndex + 1).toFloat() / steps.size },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = NaturalPurple,
                    trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                )
            }

            // Central Permission Card
            AnimatedContent(
                targetState = currentStepIndex,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "onboarding_step_content"
            ) { targetIndex ->
                val step = steps[targetIndex]
                val stepGranted = step.checkGranted(context)

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    // Circle Icon with Animated Success Badge
                    Box(
                        modifier = Modifier
                            .size(104.dp)
                            .clip(CircleShape)
                            .background(if (stepGranted) NaturalTealContainer else NaturalLilacLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (stepGranted && targetIndex > 0) Icons.Default.CheckCircle else step.icon,
                            contentDescription = null,
                            tint = if (stepGranted && targetIndex > 0) NaturalTealDark else NaturalPurple,
                            modifier = Modifier.size(52.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = step.title,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = NaturalPurple,
                        letterSpacing = 0.8.sp
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = step.headline,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (stepGranted && targetIndex > 0) NaturalTealBorder else MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = step.rationale,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                lineHeight = 22.sp
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            // Policy Badge
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = NaturalTealContainer,
                                border = BorderStroke(1.dp, NaturalTealBorder)
                            ) {
                                Text(
                                    text = step.disclosureTag,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NaturalTealDark,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    // Real-time Permission Granted Status Notice
                    AnimatedVisibility(
                        visible = (stepGranted && targetIndex > 0) || isAutoAdvancing,
                        enter = fadeIn() + scaleIn(),
                        exit = fadeOut() + scaleOut()
                    ) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 14.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = NaturalTealContainer,
                            border = BorderStroke(1.dp, NaturalTealBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = NaturalTealDark,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Permission allowed! Shifting to next step...",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = NaturalTealDark
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Action Area
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (currentStepIndex == 0) {
                    Button(
                        onClick = { currentStepIndex++ },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("start_onboarding_btn"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NaturalPurple,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = currentStep.actionText,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(imageVector = Icons.Default.ArrowForward, contentDescription = null)
                    }
                } else {
                    if (isGranted) {
                        Button(
                            onClick = {
                                if (currentStepIndex < steps.size - 1) {
                                    currentStepIndex++
                                } else {
                                    onFinishOnboarding()
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("continue_onboarding_btn"),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NaturalTeal,
                                contentColor = Color.White
                            )
                        ) {
                            Icon(imageVector = Icons.Default.Check, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (currentStepIndex == steps.size - 1) "Enter REMINDERSHI" else "Shift to Next Permission",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        Button(
                            onClick = { requestCurrentStepPermission() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("grant_permission_btn"),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NaturalPurple,
                                contentColor = Color.White
                            )
                        ) {
                            Text(
                                text = currentStep.actionText,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        TextButton(
                            onClick = {
                                if (currentStepIndex < steps.size - 1) {
                                    currentStepIndex++
                                } else {
                                    onFinishOnboarding()
                                }
                            }
                        ) {
                            Text(
                                text = if (currentStep.id == "commitment") "Skip Optional Admin" else "Skip for Now",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
