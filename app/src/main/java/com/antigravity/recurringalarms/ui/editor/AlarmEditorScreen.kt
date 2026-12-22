package com.antigravity.recurringalarms.ui.editor

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.antigravity.recurringalarms.domain.model.ActiveHoursMode
import com.antigravity.recurringalarms.domain.model.IntervalUnit
import com.antigravity.recurringalarms.domain.model.RecurringAlarm
import com.antigravity.recurringalarms.domain.model.RingMode
import com.antigravity.recurringalarms.domain.scheduler.AlarmFormatters
import com.antigravity.recurringalarms.domain.scheduler.NextTriggerCalculator
import java.time.DayOfWeek
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

private enum class TimePickTarget { START, END }

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AlarmEditorScreen(
    initialAlarm: RecurringAlarm,
    onClose: () -> Unit,
    onSave: (RecurringAlarm) -> Unit,
    onDelete: ((Long) -> Unit)?
) {
    var draft by remember(initialAlarm.id) { mutableStateOf(initialAlarm) }
    var timePickTarget by remember { mutableStateOf<TimePickTarget?>(null) }

    val now = remember { ZonedDateTime.now() }
    val previewTriggers = remember(draft, now) {
        NextTriggerCalculator.upcomingTriggers(draft, now, count = 5)
    }

    val isScheduleValid = draft.activeDays.isNotEmpty() &&
        (draft.activeHoursMode != ActiveHoursMode.SELECTED_HOURS || draft.selectedHours.isNotEmpty())

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (initialAlarm.id == 0L) "New Recurring Alarm" else "Edit Alarm",
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close")
                    }
                },
                actions = {
                    if (initialAlarm.id > 0L && onDelete != null) {
                        IconButton(onClick = { onDelete(initialAlarm.id) }) {
                            Icon(
                                Icons.Rounded.Delete,
                                contentDescription = "Delete alarm",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                    Button(
                        onClick = { onSave(draft) },
                        enabled = isScheduleValid,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Text("Save", fontWeight = FontWeight.SemiBold)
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
            // Live upcoming triggers preview
            UpcomingPreviewCard(
                alarm = draft,
                triggers = previewTriggers,
                now = now
            )

            // Optional label
            OutlinedTextField(
                value = draft.label,
                onValueChange = { draft = draft.copy(label = it.take(60)) },
                label = { Text("Label (optional)") },
                placeholder = { Text("e.g., Drink water, Stretch, Check posture") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            // 1. Frequency & Minute Offset
            SectionCard(title = "Frequency & Minute Offset") {
                val presets = listOf(
                    15 to IntervalUnit.MINUTES,
                    30 to IntervalUnit.MINUTES,
                    1 to IntervalUnit.HOURS,
                    2 to IntervalUnit.HOURS,
                    4 to IntervalUnit.HOURS
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    presets.forEach { (value, unit) ->
                        val selected = draft.intervalValue == value && draft.intervalUnit == unit
                        val chipText = if (unit == IntervalUnit.HOURS) "${value}h" else "${value}m"
                        FilterChip(
                            selected = selected,
                            onClick = { draft = draft.copy(intervalValue = value, intervalUnit = unit) },
                            label = { Text(chipText) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val maxInterval = if (draft.intervalUnit == IntervalUnit.HOURS) 24 else 720
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StepperButton(
                            text = "−",
                            enabled = draft.intervalValue > 1,
                            onClick = {
                                draft = draft.copy(
                                    intervalValue = (draft.intervalValue - 1).coerceAtLeast(1)
                                )
                            }
                        )
                        Text(
                            text = "${draft.intervalValue}",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.width(44.dp),
                            textAlign = TextAlign.Center
                        )
                        StepperButton(
                            text = "+",
                            enabled = draft.intervalValue < maxInterval,
                            onClick = {
                                draft = draft.copy(
                                    intervalValue = (draft.intervalValue + 1).coerceAtMost(maxInterval)
                                )
                            }
                        )
                    }

                    SingleChoiceSegmentedButtonRow {
                        val units = listOf(IntervalUnit.HOURS to "Hours", IntervalUnit.MINUTES to "Minutes")
                        units.forEachIndexed { index, (unit, label) ->
                            SegmentedButton(
                                selected = draft.intervalUnit == unit,
                                onClick = {
                                    val newMax = if (unit == IntervalUnit.HOURS) 24 else 720
                                    draft = draft.copy(
                                        intervalUnit = unit,
                                        intervalValue = draft.intervalValue.coerceIn(1, newMax)
                                    )
                                },
                                shape = SegmentedButtonDefaults.itemShape(index = index, count = units.size),
                                label = { Text(label) }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Minute offset",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = String.format(Locale.US, "xx:%02d", draft.normalizedOffsetMinutes),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StepperButton(
                            text = "−",
                            enabled = true,
                            onClick = {
                                val next = (draft.normalizedOffsetMinutes + 59) % 60
                                draft = draft.copy(offsetMinutes = next)
                            }
                        )
                        StepperButton(
                            text = "+",
                            enabled = true,
                            onClick = {
                                val next = (draft.normalizedOffsetMinutes + 1) % 60
                                draft = draft.copy(offsetMinutes = next)
                            }
                        )
                    }
                }

                Slider(
                    value = draft.normalizedOffsetMinutes.toFloat(),
                    onValueChange = { draft = draft.copy(offsetMinutes = it.roundToInt().coerceIn(0, 59)) },
                    valueRange = 0f..59f,
                    modifier = Modifier.fillMaxWidth()
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(0, 5, 15, 30, 45).forEach { minute ->
                        FilterChip(
                            selected = draft.normalizedOffsetMinutes == minute,
                            onClick = { draft = draft.copy(offsetMinutes = minute) },
                            label = { Text(String.format(Locale.US, ":%02d", minute)) }
                        )
                    }
                }
            }

            // 2. Alert Type, Vibration & DND/Silent
            SectionCard(title = "Alert & Sound") {
                val modes = listOf(
                    RingMode.ALARM to "Alarm",
                    RingMode.NOTIFICATION to "Notification",
                    RingMode.SILENT to "Not at all"
                )
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    modes.forEachIndexed { index, (mode, title) ->
                        SegmentedButton(
                            selected = draft.ringMode == mode,
                            onClick = { draft = draft.copy(ringMode = mode) },
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = modes.size),
                            label = { Text(title, maxLines = 1) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = when (draft.ringMode) {
                        RingMode.ALARM -> "Rings as a looping alarm with a full-screen dismiss prompt."
                        RingMode.NOTIFICATION -> "Sends a standard notification chime and banner."
                        RingMode.SILENT -> "No sound at all (triggers a quiet vibration pulse if Vibration is ON)."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                Spacer(modifier = Modifier.height(4.dp))

                ToggleRow(
                    title = "Vibration",
                    subtitle = "Vibrate when this recurring schedule fires",
                    checked = draft.vibrate,
                    onCheckedChange = { draft = draft.copy(vibrate = it) }
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

                ToggleRow(
                    title = "Turn off during DND / Silent",
                    subtitle = "Suppress sound and vibration while Do Not Disturb or Silent mode is active",
                    checked = draft.skipDuringDndOrSilent,
                    onCheckedChange = { draft = draft.copy(skipDuringDndOrSilent = it) }
                )
            }

            // 3. Active Days
            SectionCard(title = "Active Days") {
                val allDays = DayOfWeek.entries.toSet()
                val weekdays = setOf(
                    DayOfWeek.MONDAY,
                    DayOfWeek.TUESDAY,
                    DayOfWeek.WEDNESDAY,
                    DayOfWeek.THURSDAY,
                    DayOfWeek.FRIDAY
                )
                val weekends = setOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = draft.activeDays == allDays,
                        onClick = { draft = draft.copy(activeDays = allDays) },
                        label = { Text("Every day") }
                    )
                    FilterChip(
                        selected = draft.activeDays == weekdays,
                        onClick = { draft = draft.copy(activeDays = weekdays) },
                        label = { Text("Weekdays") }
                    )
                    FilterChip(
                        selected = draft.activeDays == weekends,
                        onClick = { draft = draft.copy(activeDays = weekends) },
                        label = { Text("Weekends") }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    DayOfWeek.entries.forEach { day ->
                        val selected = day in draft.activeDays
                        Surface(
                            modifier = Modifier
                                .size(40.dp)
                                .clickable {
                                    val updated = draft.activeDays.toMutableSet()
                                    if (selected) updated.remove(day) else updated.add(day)
                                    draft = draft.copy(activeDays = updated)
                                },
                            shape = CircleShape,
                            color = if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = AlarmFormatters.singleLetterDay(day),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // 4. Active Hours (All Day / Time Window / Pick Individual Hours)
            SectionCard(title = "Active Hours") {
                val hourModes = listOf(
                    ActiveHoursMode.ALL_DAY to "All Day",
                    ActiveHoursMode.TIME_WINDOW to "Window",
                    ActiveHoursMode.SELECTED_HOURS to "Pick Hours"
                )
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    hourModes.forEachIndexed { index, (mode, label) ->
                        SegmentedButton(
                            selected = draft.activeHoursMode == mode,
                            onClick = { draft = draft.copy(activeHoursMode = mode) },
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = hourModes.size),
                            label = { Text(label, maxLines = 1) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                when (draft.activeHoursMode) {
                    ActiveHoursMode.ALL_DAY -> {
                        Text(
                            text = "Active across all 24 hours (00:00 – 23:59).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    ActiveHoursMode.TIME_WINDOW -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            TimeWindowTile(
                                label = "From",
                                timeText = AlarmFormatters.formatMinuteOfDay(draft.windowStartMinute),
                                onClick = { timePickTarget = TimePickTarget.START },
                                modifier = Modifier.weight(1f)
                            )
                            TimeWindowTile(
                                label = "To",
                                timeText = AlarmFormatters.formatMinuteOfDay(draft.windowEndMinute),
                                onClick = { timePickTarget = TimePickTarget.END },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (draft.windowStartMinute > draft.windowEndMinute) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Overnight window active (${AlarmFormatters.formatMinuteOfDay(draft.windowStartMinute)} through midnight until ${AlarmFormatters.formatMinuteOfDay(draft.windowEndMinute)}).",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    ActiveHoursMode.SELECTED_HOURS -> {
                        val allHours = (0..23).toSet()
                        val workHours = (8..18).toSet()
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = draft.selectedHours == allHours,
                                onClick = { draft = draft.copy(selectedHours = allHours) },
                                label = { Text("All") }
                            )
                            FilterChip(
                                selected = draft.selectedHours == workHours,
                                onClick = { draft = draft.copy(selectedHours = workHours) },
                                label = { Text("08–18") }
                            )
                            FilterChip(
                                selected = draft.selectedHours.isEmpty(),
                                onClick = { draft = draft.copy(selectedHours = emptySet()) },
                                label = { Text("Clear") }
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))

                        // 4 rows x 6 columns hour toggle grid (00..23)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            for (row in 0 until 4) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    for (col in 0 until 6) {
                                        val hour = row * 6 + col
                                        val selected = hour in draft.selectedHours
                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(40.dp)
                                                .clickable {
                                                    val updated = draft.selectedHours.toMutableSet()
                                                    if (selected) updated.remove(hour) else updated.add(hour)
                                                    draft = draft.copy(selectedHours = updated)
                                                },
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (selected) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.surfaceVariant
                                            }
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = String.format(Locale.US, "%02d", hour),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = if (selected) {
                                                        MaterialTheme.colorScheme.onPrimary
                                                    } else {
                                                        MaterialTheme.colorScheme.onSurfaceVariant
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    timePickTarget?.let { target ->
        val initialMinute = if (target == TimePickTarget.START) {
            draft.windowStartMinute
        } else {
            draft.windowEndMinute
        }
        TimePickerModalDialog(
            title = if (target == TimePickTarget.START) "Start time" else "End time",
            initialHour = initialMinute / 60,
            initialMinute = initialMinute % 60,
            onDismiss = { timePickTarget = null },
            onConfirm = { hour, minute ->
                val minuteOfDay = hour * 60 + minute
                draft = if (target == TimePickTarget.START) {
                    draft.copy(windowStartMinute = minuteOfDay)
                } else {
                    draft.copy(windowEndMinute = minuteOfDay)
                }
                timePickTarget = null
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun UpcomingPreviewCard(
    alarm: RecurringAlarm,
    triggers: List<ZonedDateTime>,
    now: ZonedDateTime
) {
    val timeFmt = remember { DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault()) }
    val dayTimeFmt = remember { DateTimeFormatter.ofPattern("EEE HH:mm", Locale.getDefault()) }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = AlarmFormatters.formatCadence(alarm),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Spacer(modifier = Modifier.height(6.dp))
            if (triggers.isEmpty()) {
                Text(
                    text = "Select at least one day and active hour to schedule.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            } else {
                Text(
                    text = "Next rings:",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    triggers.forEach { trigger ->
                        val text = if (trigger.toLocalDate() == now.toLocalDate()) {
                            trigger.format(timeFmt)
                        } else {
                            trigger.format(dayTimeFmt)
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Text(
                                text = text,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionCard(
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
private fun StepperButton(
    text: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        contentPadding = PaddingValues(0.dp),
        modifier = Modifier.size(40.dp)
    ) {
        Text(text = text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun TimeWindowTile(
    label: String,
    timeText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = timeText,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimePickerModalDialog(
    title: String,
    initialHour: Int,
    initialMinute: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int, Int) -> Unit
) {
    val state = rememberTimePickerState(
        initialHour = initialHour.coerceIn(0, 23),
        initialMinute = initialMinute.coerceIn(0, 59),
        is24Hour = true
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.SemiBold) },
        text = { TimePicker(state = state) },
        confirmButton = {
            TextButton(onClick = { onConfirm(state.hour, state.minute) }) {
                Text("OK", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
