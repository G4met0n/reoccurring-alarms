package com.antigravity.recurringalarms.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.antigravity.recurringalarms.data.local.AppThemeMode
import com.antigravity.recurringalarms.platform.SystemHealthState

private val StatusGreen = Color(0xFF22C55E)
private val StatusRed = Color(0xFFEF4444)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    themeMode: AppThemeMode,
    appVersion: String,
    packageName: String,
    health: SystemHealthState,
    onBack: () -> Unit,
    onSelectTheme: (AppThemeMode) -> Unit,
    onRequestOrOpenNotifications: () -> Unit,
    onOpenExactAlarms: () -> Unit,
    onOpenFullScreenIntent: () -> Unit,
    onRequestBatteryUnrestricted: () -> Unit,
    onOpenBatteryOptimizationList: () -> Unit,
    onOpenAppInfo: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Theme selector: White / Black (default) / AMOLED
            SettingsCard(title = "Theme") {
                val modes = AppThemeMode.entries
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    modes.forEachIndexed { index, mode ->
                        SegmentedButton(
                            selected = themeMode == mode,
                            onClick = { onSelectTheme(mode) },
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = modes.size),
                            label = { Text(mode.label, maxLines = 1) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = when (themeMode) {
                        AppThemeMode.WHITE -> "Clean light theme."
                        AppThemeMode.BLACK -> "Default dark theme."
                        AppThemeMode.AMOLED -> "Pure #000000 black background optimized for OLED screens."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // 2. Permissions
            SettingsCard(title = "Permissions") {
                SettingActionRow(
                    title = "Notifications",
                    subtitle = "Required for recurring reminders and alarm dismiss controls.",
                    statusPositive = health.notificationsAllowed,
                    buttonLabel = if (health.notificationsAllowed) "Settings" else "Allow",
                    onClick = onRequestOrOpenNotifications
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                SettingActionRow(
                    title = "Exact Alarms & Reminders",
                    subtitle = "Ensures alarms ring at the exact scheduled minute (e.g. xx:00).",
                    statusPositive = health.exactAlarmsAllowed,
                    buttonLabel = "Open",
                    onClick = onOpenExactAlarms
                )

                if (health.supportsFullScreenIntentToggle) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    SettingActionRow(
                        title = "Full-Screen Alarms",
                        subtitle = "Allows the ringing dismiss screen to wake over the lock screen.",
                        statusPositive = health.fullScreenIntentAllowed,
                        buttonLabel = "Open",
                        onClick = onOpenFullScreenIntent
                    )
                }
            }

            // 3. Battery & Background Reliability (prevent force-stop / Doze throttling)
            SettingsCard(title = "Battery & Background Reliability") {
                Text(
                    text = "Set battery usage to Unrestricted so Android does not kill or delay recurring alarms in the background.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))

                SettingActionRow(
                    title = "Ignore Battery Optimization",
                    subtitle = "Directly exempts this app from Android Doze background restrictions.",
                    statusPositive = health.batteryUnrestricted,
                    buttonLabel = if (health.batteryUnrestricted) "Settings" else "Allow",
                    onClick = if (health.batteryUnrestricted) {
                        onOpenBatteryOptimizationList
                    } else {
                        onRequestBatteryUnrestricted
                    }
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                SettingActionRow(
                    title = "System Battery Optimization",
                    subtitle = "Opens Android's system battery optimization screen.",
                    statusPositive = null,
                    buttonLabel = "Open",
                    onClick = onOpenBatteryOptimizationList
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                SettingActionRow(
                    title = "App Info & Background Limits",
                    subtitle = "Opens this app's Android settings (Battery, Autostart, Permissions).",
                    statusPositive = null,
                    buttonLabel = "App Info",
                    onClick = onOpenAppInfo
                )
            }

            // 4. About / Version
            SettingsCard(title = "About") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "reoccurring alarms",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = packageName,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "v$appVersion",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun SettingActionRow(
    title: String,
    subtitle: String,
    statusPositive: Boolean?,
    buttonLabel: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (statusPositive != null) {
                    StatusIndicatorIcon(allowed = statusPositive)
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        FilledTonalButton(
            onClick = onClick,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text(text = buttonLabel, maxLines = 1)
        }
    }
}

@Composable
private fun StatusIndicatorIcon(allowed: Boolean) {
    val tint = if (allowed) StatusGreen else StatusRed
    Surface(
        shape = CircleShape,
        color = tint.copy(alpha = 0.18f),
        modifier = Modifier.size(22.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = if (allowed) Icons.Rounded.Check else Icons.Rounded.Close,
                contentDescription = if (allowed) "Allowed" else "Not allowed",
                tint = tint,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}
