package com.repit.ui.onboarding

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.repit.core.TimeBank
import com.repit.ui.theme.AccentOrange
import com.repit.ui.theme.AccentRed
import com.repit.ui.theme.Background
import com.repit.ui.theme.Border
import com.repit.ui.theme.SuccessGreen
import com.repit.ui.theme.Surface
import com.repit.ui.theme.SurfaceVariant
import com.repit.ui.theme.TextMuted
import com.repit.ui.theme.TextPrimary
import com.repit.ui.theme.bebasNeueFamily

@Composable
fun OnboardingScreen(
    onComplete: () -> Unit
) {
    var step by remember { mutableIntStateOf(0) }
    val context = LocalContext.current
    val repsPerMinute by TimeBank.repsPerMinute.collectAsState()
    val dailyCapMinutes by TimeBank.dailyCapMinutes.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {
        AnimatedContent(
            targetState = step,
            transitionSpec = {
                (slideInHorizontally { it } + fadeIn()) togetherWith
                        (slideOutHorizontally { -it } + fadeOut())
            },
            label = "onboardingStep"
        ) { currentStep ->
            when (currentStep) {
                0 -> OnboardingStep1(onNext = { step = 1 })
                1 -> OnboardingStep2(onNext = { step = 2 })
                2 -> OnboardingStep3(
                    repsPerMinute = repsPerMinute,
                    dailyCap = dailyCapMinutes,
                    onSetRate = { TimeBank.setRepsPerMinute(it) },
                    onSetCap = { TimeBank.setDailyCapMinutes(it) },
                    onComplete = {
                        TimeBank.setOnboardingComplete(true)
                        onComplete()
                    }
                )
            }
        }

        // Progress indicator
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            repeat(3) { index ->
                Box(
                    modifier = Modifier
                        .size(if (index == step) 24.dp else 8.dp, 8.dp)
                        .clip(CircleShape)
                        .background(if (index == step) AccentOrange else Border)
                )
            }
        }
    }
}

@Composable
private fun OnboardingStep1(onNext: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Default.FitnessCenter,
            contentDescription = null,
            tint = AccentOrange,
            modifier = Modifier.size(80.dp)
        )

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "REPIT",
            fontFamily = bebasNeueFamily,
            fontSize = 48.sp,
            letterSpacing = 4.sp,
            color = TextPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Earn Instagram time through push-ups",
            style = MaterialTheme.typography.bodyLarge,
            color = TextMuted,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "The app uses your camera to count push-ups in real-time. " +
                    "Every set of push-ups earns you minutes of Instagram access. " +
                    "When your time runs out, Instagram is blocked until you exercise!",
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted,
            textAlign = TextAlign.Center,
            lineHeight = 22.sp
        )

        Spacer(modifier = Modifier.height(48.dp))

        Button(
            onClick = onNext,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AccentOrange),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = "GET STARTED",
                fontFamily = bebasNeueFamily,
                fontSize = 20.sp,
                letterSpacing = 1.sp,
                color = TextPrimary
            )
        }
    }
}

@Composable
private fun OnboardingStep2(onNext: () -> Unit) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(40.dp))

        Icon(
            Icons.Default.Security,
            contentDescription = null,
            tint = AccentOrange,
            modifier = Modifier.size(60.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "PERMISSIONS",
            fontFamily = bebasNeueFamily,
            fontSize = 36.sp,
            letterSpacing = 3.sp,
            color = TextPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "RepIT needs a few permissions to work properly",
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        PermissionCard(
            icon = Icons.Default.Visibility,
            title = "Accessibility Service",
            description = "Detects when Instagram is opened",
            onClick = {
                context.startActivity(
                    Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        PermissionCard(
            icon = Icons.Default.Lock,
            title = "Overlay Permission",
            description = "Shows block screen over Instagram",
            onClick = {
                context.startActivity(
                    Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:${context.packageName}")
                    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        PermissionCard(
            icon = Icons.Default.CameraAlt,
            title = "Camera",
            description = "Counts push-ups using pose detection",
            onClick = { /* Will be requested at runtime */ }
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Spacer(modifier = Modifier.height(12.dp))
            PermissionCard(
                icon = Icons.Default.Notifications,
                title = "Notifications",
                description = "Shows timer while Instagram is unlocked",
                onClick = { /* Will be requested at runtime */ }
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = onNext,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AccentOrange),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = "CONTINUE",
                fontFamily = bebasNeueFamily,
                fontSize = 20.sp,
                letterSpacing = 1.sp,
                color = TextPrimary
            )
        }

        Spacer(modifier = Modifier.height(60.dp))
    }
}

@Composable
private fun PermissionCard(
    icon: ImageVector,
    title: String,
    description: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Surface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = AccentOrange, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
            OutlinedButton(
                onClick = onClick,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = AccentOrange)
            ) {
                Text("Grant", fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun OnboardingStep3(
    repsPerMinute: Int,
    dailyCap: Int,
    onSetRate: (Int) -> Unit,
    onSetCap: (Int) -> Unit,
    onComplete: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(40.dp))

        Icon(
            Icons.Default.Settings,
            contentDescription = null,
            tint = AccentOrange,
            modifier = Modifier.size(60.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "CONFIGURE",
            fontFamily = bebasNeueFamily,
            fontSize = 36.sp,
            letterSpacing = 3.sp,
            color = TextPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Set your earn rate and daily limit",
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Earn rate
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Surface),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Push-ups per minute",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextMuted
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(5, 10, 15, 20).forEach { rate ->
                        val isSelected = repsPerMinute == rate
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) AccentOrange else SurfaceVariant)
                                .padding(vertical = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$rate",
                                fontFamily = bebasNeueFamily,
                                fontSize = 22.sp,
                                color = if (isSelected) Background else TextPrimary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .then(
                                        if (!isSelected) Modifier.background(SurfaceVariant)
                                        else Modifier
                                    )
                                    .padding(horizontal = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Daily cap
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Surface),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Daily time cap",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextMuted
                    )
                    Text(
                        text = "${dailyCap} min",
                        fontFamily = bebasNeueFamily,
                        fontSize = 18.sp,
                        color = AccentOrange
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                androidx.compose.material3.Slider(
                    value = dailyCap.toFloat(),
                    onValueChange = { onSetCap(it.toInt()) },
                    valueRange = 5f..120f,
                    steps = 22,
                    colors = androidx.compose.material3.SliderDefaults.colors(
                        thumbColor = AccentOrange,
                        activeTrackColor = AccentOrange,
                        inactiveTrackColor = SurfaceVariant
                    )
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = onComplete,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = "LET'S GO!",
                fontFamily = bebasNeueFamily,
                fontSize = 22.sp,
                letterSpacing = 1.sp,
                color = Background
            )
        }

        Spacer(modifier = Modifier.height(60.dp))
    }
}
