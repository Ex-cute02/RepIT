package com.repit.ui.settings

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.repit.core.TimeBank
import com.repit.service.BlockerAccessibilityService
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
fun SettingsScreen() {
    val context = LocalContext.current
    val repsPerMinute by TimeBank.repsPerMinute.collectAsState()
    val dailyCapMinutes by TimeBank.dailyCapMinutes.collectAsState()
    val blockOnCap by TimeBank.blockOnCap.collectAsState()
    val showNotification by TimeBank.showNotification.collectAsState()

    var howItWorksExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Text(
            text = "SETTINGS",
            style = MaterialTheme.typography.headlineLarge,
            fontFamily = bebasNeueFamily,
            letterSpacing = 3.sp,
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Earn rate selector
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Surface),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "EARN RATE",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextMuted,
                    letterSpacing = 2.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Push-ups needed per minute of Instagram",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(5, 10, 15, 20).forEach { rate ->
                        val isSelected = repsPerMinute == rate
                        val bgColor by animateColorAsState(
                            if (isSelected) AccentOrange else SurfaceVariant,
                            label = "ratePill"
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(bgColor)
                                .clickable { TimeBank.setRepsPerMinute(rate) }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$rate",
                                fontFamily = bebasNeueFamily,
                                fontSize = 20.sp,
                                color = if (isSelected) Background else TextPrimary
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Daily time cap
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Surface),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "DAILY TIME CAP",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextMuted,
                        letterSpacing = 2.sp
                    )
                    Text(
                        text = "${dailyCapMinutes}min",
                        fontFamily = bebasNeueFamily,
                        fontSize = 18.sp,
                        color = AccentOrange
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Slider(
                    value = dailyCapMinutes.toFloat(),
                    onValueChange = { TimeBank.setDailyCapMinutes(it.toInt()) },
                    valueRange = 5f..120f,
                    steps = 22,
                    colors = SliderDefaults.colors(
                        thumbColor = AccentOrange,
                        activeTrackColor = AccentOrange,
                        inactiveTrackColor = SurfaceVariant
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Toggles
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Surface),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                ToggleRow(
                    label = "Block on daily cap reached",
                    checked = blockOnCap,
                    onCheckedChange = { TimeBank.setBlockOnCap(it) }
                )
                Spacer(modifier = Modifier.height(16.dp))
                ToggleRow(
                    label = "Show notification while unlocked",
                    checked = showNotification,
                    onCheckedChange = { TimeBank.setShowNotification(it) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Permissions
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Surface),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "PERMISSIONS",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextMuted,
                    letterSpacing = 2.sp
                )
                Spacer(modifier = Modifier.height(16.dp))

                PermissionRow(
                    icon = Icons.Default.Visibility,
                    label = "Accessibility Service",
                    isGranted = isAccessibilityServiceEnabled(context),
                    onFix = {
                        context.startActivity(
                            Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        )
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))

                PermissionRow(
                    icon = Icons.Default.Security,
                    label = "Overlay Permission",
                    isGranted = Settings.canDrawOverlays(context),
                    onFix = {
                        context.startActivity(
                            Intent(
                                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                android.net.Uri.parse("package:${context.packageName}")
                            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        )
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))

                PermissionRow(
                    icon = Icons.Default.CameraAlt,
                    label = "Camera",
                    isGranted = context.checkSelfPermission(android.Manifest.permission.CAMERA) ==
                            android.content.pm.PackageManager.PERMISSION_GRANTED,
                    onFix = {
                        context.startActivity(
                            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                data = android.net.Uri.parse("package:${context.packageName}")
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                        )
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))

                PermissionRow(
                    icon = Icons.Default.Notifications,
                    label = "Notifications",
                    isGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) ==
                                android.content.pm.PackageManager.PERMISSION_GRANTED
                    } else true,
                    onFix = {
                        context.startActivity(
                            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                data = android.net.Uri.parse("package:${context.packageName}")
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                        )
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // How it works
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { howItWorksExpanded = !howItWorksExpanded },
            colors = CardDefaults.cardColors(containerColor = Surface),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = AccentOrange)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "How it works",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                    }
                    Icon(
                        Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = TextMuted
                    )
                }
                if (howItWorksExpanded) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "RepIT blocks Instagram until you earn time through push-ups. " +
                                "Use the camera to detect push-ups in real-time. Every set of push-ups " +
                                "earns you Instagram time based on your earn rate setting. When your time " +
                                "runs out, Instagram is blocked again until you do more push-ups!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Version
        Text(
            text = "RepIT v1.0.0",
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted,
            modifier = Modifier.fillMaxWidth(),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )

        Spacer(modifier = Modifier.height(80.dp))
    }
}

@Composable
private fun ToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = AccentOrange,
                checkedTrackColor = AccentOrange.copy(alpha = 0.3f),
                uncheckedThumbColor = TextMuted,
                uncheckedTrackColor = SurfaceVariant
            )
        )
    }
}

@Composable
private fun PermissionRow(
    icon: ImageVector,
    label: String,
    isGranted: Boolean,
    onFix: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = TextMuted, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary
            )
        }

        if (isGranted) {
            Icon(
                Icons.Default.CheckCircle,
                contentDescription = "Granted",
                tint = SuccessGreen,
                modifier = Modifier.size(20.dp)
            )
        } else {
            TextButton(onClick = onFix) {
                Icon(
                    Icons.Default.Error,
                    contentDescription = null,
                    tint = AccentRed,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Fix", color = AccentRed, fontSize = 12.sp)
            }
        }
    }
}

private fun isAccessibilityServiceEnabled(context: Context): Boolean {
    val am = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager
    val enabledServices = am.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
    return enabledServices.any {
        it.resolveInfo.serviceInfo.name == BlockerAccessibilityService::class.java.name
    }
}
