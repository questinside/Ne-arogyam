package com.example.ui.screens

import android.content.Intent
import java.util.Locale
import java.text.SimpleDateFormat
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AlarmItem
import com.example.ui.viewmodel.HealthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(
    viewModel: HealthViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val dailyProgress by viewModel.dailyProgress.collectAsStateWithLifecycle()
    val foodSummary by viewModel.foodSummary.collectAsStateWithLifecycle()
    val unlockedBadges by viewModel.unlockedBadges.collectAsStateWithLifecycle()
    val yogaRoutines by viewModel.yogaRoutines.collectAsStateWithLifecycle()
    val alarms by viewModel.alarms.collectAsStateWithLifecycle()
    val allDailyProgress by viewModel.allDailyProgress.collectAsStateWithLifecycle()
    val isAnalyzingSleep by viewModel.isAnalyzingSleep.collectAsStateWithLifecycle()
    val sleepInsights by viewModel.sleepInsights.collectAsStateWithLifecycle()

    var showAlarmDialog by remember { mutableStateOf(false) }
    var alarmLabel by remember { mutableStateOf("") }
    var alarmHour by remember { mutableStateOf("07") }
    var alarmMinute by remember { mutableStateOf("00") }

    val daysOfWeek = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    val selectedDays = remember { mutableStateListOf<String>() }
    var selectedTrendMetric by remember { mutableStateOf("Steps") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("analytics_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Title
        item {
            Text(
                text = "Performance & Alarms",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Observe weekly metrics progress, configure exercise and stretch alarms, and check earned gamified badges.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
            )
        }

        // 1. Social Sharing Achievement Card
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Share Your Yoga & Fitness Stats",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "Let your family and friends know how many yoga streaks and steps you have accomplished today!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            val activeStreaks = yogaRoutines.sumOf { it.currentStreak }
                            val textToShare = """
                                🧘 namaste! I'm progressing on my wellness journey using Yoga & Habit Tracker!
                                🔥 Yoga Streaks: $activeStreaks Days
                                🏃 Daily Steps: ${dailyProgress.stepsWalked} / ${dailyProgress.stepsGoal}
                                💧 Water Intake: ${dailyProgress.waterIntakeMl}ml / ${dailyProgress.waterGoalMl}ml
                                🏆 Unlocked Badges: ${unlockedBadges.joinToString { it.title }}
                                Join me and track your life flow!
                            """.trimIndent()

                            val sendIntent: Intent = Intent().apply {
                                action = Intent.ACTION_SEND
                                putExtra(Intent.EXTRA_TEXT, textToShare)
                                type = "text/plain"
                            }
                            val shareIntent = Intent.createChooser(sendIntent, "Share wellness statistics via")
                            context.startActivity(shareIntent)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("share_stats_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(imageVector = Icons.Default.Share, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Share Wellness Achievement Card")
                    }
                }
            }
        }

        // 2. Custom Canvas drawn Chart
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = CardDefaults.outlinedCardBorder(enabled = true),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Weekly Trends Report",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Filter metrics imported from wearables",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Metric Filter Chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val metrics = listOf("Steps", "Sleep", "Vitals", "BMI")
                        metrics.forEach { metric ->
                            FilterChip(
                                selected = selectedTrendMetric == metric,
                                onClick = { selectedTrendMetric = metric },
                                label = { Text(metric) },
                                modifier = Modifier.testTag("trend_chip_$metric")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    val primaryColor = MaterialTheme.colorScheme.primary
                    val secondaryColor = MaterialTheme.colorScheme.secondary

                    val sortedProgress = allDailyProgress.sortedBy { it.dateString }.takeLast(7)
                    val days = if (sortedProgress.isEmpty()) {
                        listOf("Mon" to 0.4f, "Tue" to 0.7f, "Wed" to 0.5f, "Thu" to 0.9f, "Fri" to 0.6f, "Sat" to 0.8f, "Sun" to 0.3f)
                    } else {
                        val sdfInput = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                        val sdfOutput = SimpleDateFormat("EEE", Locale.US)
                        sortedProgress.map { prog ->
                            val label = try {
                                val date = sdfInput.parse(prog.dateString)
                                if (date != null) sdfOutput.format(date) else prog.dateString
                            } catch (e: Exception) {
                                prog.dateString
                            }

                            val fraction = when (selectedTrendMetric) {
                                "Steps" -> (prog.stepsWalked.toFloat() / 10000f).coerceIn(0.1f, 1.2f)
                                "Sleep" -> (prog.sleepDurationHours.toFloat() / 8.0f).coerceIn(0.1f, 1.2f)
                                "Vitals" -> (prog.heartRateBpm.toFloat() / 100f).coerceIn(0.1f, 1.2f)
                                "BMI" -> {
                                    val profileBmi = viewModel.userProfile.value?.bmiValue ?: 22.4
                                    val variation = (prog.stepsWalked - 7000) / 100000.0
                                    (((profileBmi + variation).toFloat() - 10f) / 25f).coerceIn(0.1f, 1.2f)
                                }
                                else -> 0.5f
                            }
                            label to fraction
                        }
                    }

                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                    ) {
                        val canvasWidth = size.width
                        val canvasHeight = size.height

                        // Draw baseline
                        drawLine(
                            color = Color.LightGray,
                            start = Offset(0f, canvasHeight),
                            end = Offset(canvasWidth, canvasHeight),
                            strokeWidth = 2f
                        )

                        val barCount = days.size
                        val barWidth = 32.dp.toPx()
                        val spacing = (canvasWidth - (barWidth * barCount)) / (barCount + 1)

                        for (i in 0 until barCount) {
                            val xOffset = spacing + i * (barWidth + spacing)
                            val barHeight = days[i].second * canvasHeight * 0.8f // keep 20% negative space on top
                            val yOffset = canvasHeight - barHeight

                            drawRoundRect(
                                color = if (i == barCount - 1) primaryColor else secondaryColor.copy(alpha = 0.7f),
                                topLeft = Offset(xOffset, yOffset),
                                size = Size(barWidth, barHeight),
                                cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        days.forEach { dayInfo ->
                            Text(
                                text = dayInfo.first,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.width(36.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Metric summary values description
                    val latestDay = sortedProgress.lastOrNull()
                    if (latestDay != null) {
                        val metricText = when (selectedTrendMetric) {
                            "Steps" -> "${latestDay.stepsWalked} / ${latestDay.stepsGoal} steps"
                            "Sleep" -> "${latestDay.sleepDurationHours} hrs (Quality: ${latestDay.sleepQualityScore}%)"
                            "Vitals" -> "${latestDay.heartRateBpm} bpm (Wearable Average)"
                            "BMI" -> {
                                val bmi = viewModel.userProfile.value?.bmiValue ?: 22.4
                                "${String.format(Locale.US, "%.1f", bmi)} (${getBmiCategory(bmi)})"
                            }
                            else -> ""
                        }
                        Text(
                            text = "Today's Status: $metricText",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // 3. Alarms and schedules
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Daily Exercise & Rest Alarms",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                IconButton(
                    onClick = { showAlarmDialog = true },
                    modifier = Modifier.testTag("add_alarm_dialog_btn")
                ) {
                    Icon(imageVector = Icons.Default.AddCircle, contentDescription = "Add Alarm", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }

        if (alarms.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(imageVector = Icons.Default.Notifications, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("No active stretch or workout reminders scheduled.")
                    }
                }
            }
        } else {
            items(alarms) { alarm ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("alarm_item_${alarm.id}"),
                    colors = CardDefaults.cardColors(
                        containerColor = if (alarm.isEnabled) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = null,
                                tint = if (alarm.isEnabled) MaterialTheme.colorScheme.primary else Color.Gray,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(
                                    text = alarm.label,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (alarm.isEnabled) MaterialTheme.colorScheme.onSurface else Color.Gray
                                )
                                Text(
                                    text = "${String.format("%02d", alarm.hour)}:${String.format("%02d", alarm.minute)}  •  ${alarm.daysOfWeek}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (alarm.isEnabled) MaterialTheme.colorScheme.secondary else Color.Gray
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Switch(
                                checked = alarm.isEnabled,
                                onCheckedChange = { viewModel.toggleAlarm(alarm) },
                                modifier = Modifier.testTag("alarm_switch_${alarm.id}")
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            IconButton(
                                onClick = { viewModel.deleteAlarm(alarm) },
                                modifier = Modifier.testTag("delete_alarm_btn_${alarm.id}")
                            ) {
                                Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete alarm", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }

        // Sleep & Yoga Impact Correlation Coach
        item {
            val validSleepLogs = allDailyProgress.filter { it.sleepDurationHours > 0.0 }
            val avgSleep = if (validSleepLogs.isNotEmpty()) validSleepLogs.map { it.sleepDurationHours }.average() else 0.0
            val avgQuality = if (validSleepLogs.isNotEmpty()) validSleepLogs.map { it.sleepQualityScore }.average() else 0.0

            // Correlation check: steps walked on days with >= 7.5h sleep vs < 7.5h sleep
            val goodSleepDays = validSleepLogs.filter { it.sleepDurationHours >= 7.5 }
            val poorSleepDays = validSleepLogs.filter { it.sleepDurationHours < 7.5 }

            val avgStepsGoodSleep = if (goodSleepDays.isNotEmpty()) goodSleepDays.map { it.stepsWalked }.average() else 0.0
            val avgStepsPoorSleep = if (poorSleepDays.isNotEmpty()) poorSleepDays.map { it.stepsWalked }.average() else 0.0

            val avgWaterGoodSleep = if (goodSleepDays.isNotEmpty()) goodSleepDays.map { it.waterIntakeMl }.average() else 0.0
            val avgWaterPoorSleep = if (poorSleepDays.isNotEmpty()) poorSleepDays.map { it.waterIntakeMl }.average() else 0.0

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Sleep, Yoga & Habits Impact",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Track your restful hours to understand how sleep quality influences your daily stretching consistency and core stamina.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
                )

                // Sleep Scorecard Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Card(
                        modifier = Modifier.weight(1.5f),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "Avg Sleep Duration",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (avgSleep > 0.0) String.format(Locale.US, "%.1fh / day", avgSleep) else "No data yet",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Card(
                        modifier = Modifier.weight(1.5f),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "Avg Sleep Quality",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (avgQuality > 0.0) String.format(Locale.US, "%.0f%% score", avgQuality) else "No data yet",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Correlation & Consistency Table
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "Sleep-Habit Correlation Study",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Text(
                            text = "We compare days with good sleep (>= 7.5 hrs) against poor rest days to estimate your physiological alignment:",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                        // Steps Correlation Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("🏃 ", fontSize = 16.sp)
                                Column {
                                    Text("Steps with Good Sleep", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                    Text("Steps with Poor Sleep", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = if (avgStepsGoodSleep > 0.0) String.format(Locale.US, "%,.0f steps", avgStepsGoodSleep) else "N/A",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = if (avgStepsPoorSleep > 0.0) String.format(Locale.US, "%,.0f steps", avgStepsPoorSleep) else "N/A",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Water Correlation Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("💧 ", fontSize = 16.sp)
                                Column {
                                    Text("Water on Good Sleep days", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                    Text("Water on Poor Sleep days", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = if (avgWaterGoodSleep > 0.0) String.format(Locale.US, "%.0f ml", avgWaterGoodSleep) else "N/A",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = if (avgWaterPoorSleep > 0.0) String.format(Locale.US, "%.0f ml", avgWaterPoorSleep) else "N/A",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // AI Sleep Coach Card
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("ai_sleep_coach_card"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.2f)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("💡 ", fontSize = 20.sp)
                                Text(
                                    text = "AI Circadian Coach",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }

                            Button(
                                onClick = { viewModel.generateSleepPerformanceInsights() },
                                enabled = !isAnalyzingSleep,
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("analyze_sleep_impact_btn")
                            ) {
                                if (isAnalyzingSleep) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                                } else {
                                    Text("Analyze", fontSize = 12.sp)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Get personalized, doctor-grade correlation reviews explaining how your sleeping pattern matches your physical yoga fatigue level.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        AnimatedVisibility(visible = isAnalyzingSleep) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp)
                                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                LinearProgressIndicator(modifier = Modifier.fillMaxWidth().height(4.dp), color = MaterialTheme.colorScheme.secondary)
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "Analyzing rest trends, daily hydration levels, and yoga session lengths...",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.secondary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        AnimatedVisibility(visible = !isAnalyzingSleep && sleepInsights != null) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp)
                                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
                                    .padding(16.dp)
                            ) {
                                Text(
                                    text = "Clinical Rest & Performance Insights",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = sleepInsights ?: "",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Badges & Rewards
        item {
            Text(
                text = "Gamified Badges & Milestones",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        item {
            val allBadgeTemplates = listOf(
                BadgeTemplate("FIRST_ASANA", "Yoga Novice", "Completed first active yoga pose routine", "self_improvement"),
                BadgeTemplate("HYDRATION_HERO", "Hydration Hero", "Achieved daily water intake goal", "water_drop"),
                BadgeTemplate("STEP_CHAMPION", "Step Champion", "Walked over target step distance today", "directions_walk"),
                BadgeTemplate("WEARABLE_SYNC", "Device Synced", "Successfully synchronised Fitbit/Garmin data", "watch"),
                BadgeTemplate("YOGA_STREAK_7", "7-Day Yoga Streak", "Practiced yoga regularly across 7 unique days", "star"),
                BadgeTemplate("PERFECT_CALORIE_WEEK", "Perfect Calorie Week", "Logged calorie intake for 7 unique days", "restaurant"),
                BadgeTemplate("FIRST_100_COMPLETION", "First 100% Routine", "Completed a full yoga routine session", "check_circle"),
                BadgeTemplate("CONSISTENT_HYDRATION", "Consistent Hydration", "Met daily water goals for 3 consecutive days", "opacity")
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                allBadgeTemplates.chunked(2).forEach { rowList ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowList.forEach { badge ->
                            val isUnlocked = unlockedBadges.any { it.id == badge.id }
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("badge_card_${badge.id}"),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isUnlocked) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                ),
                                border = BorderStroke(
                                    width = if (isUnlocked) 2.dp else 1.dp,
                                    color = if (isUnlocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isUnlocked) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                                else Color.LightGray.copy(alpha = 0.3f)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = getIconForBadge(badge.iconName),
                                            contentDescription = badge.title,
                                            tint = if (isUnlocked) MaterialTheme.colorScheme.primary else Color.Gray,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = badge.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isUnlocked) MaterialTheme.colorScheme.onSurface else Color.Gray
                                    )
                                    Text(
                                        text = badge.description,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isUnlocked) MaterialTheme.colorScheme.onSurfaceVariant else Color.Gray.copy(alpha = 0.7f),
                                        textAlign = TextAlign.Center,
                                        fontSize = 10.sp,
                                        lineHeight = 12.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = if (isUnlocked) "UNLOCKED 🏆" else "LOCKED 🔒",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isUnlocked) MaterialTheme.colorScheme.primary else Color.Gray,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 9.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // --- Add Alarm Dialog ---
    if (showAlarmDialog) {
        AlertDialog(
            onDismissRequest = { showAlarmDialog = false },
            title = { Text("Schedule Exercise Alarm") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = alarmLabel,
                        onValueChange = { alarmLabel = it },
                        label = { Text("Alarm Label (e.g., Morning Sun Salutation)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("alarm_label_field")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = alarmHour,
                            onValueChange = { alarmHour = it },
                            label = { Text("Hour (00-23)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("alarm_hour_field")
                        )
                        OutlinedTextField(
                            value = alarmMinute,
                            onValueChange = { alarmMinute = it },
                            label = { Text("Minute (00-59)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("alarm_minute_field")
                        )
                    }

                    Text("Repeat Days:")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        daysOfWeek.forEach { day ->
                            val selected = selectedDays.contains(day)
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    if (selected) selectedDays.remove(day) else selectedDays.add(day)
                                },
                                label = { Text(day, fontSize = 10.sp) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val hr = alarmHour.toIntOrNull() ?: 7
                        val min = alarmMinute.toIntOrNull() ?: 0
                        val lbl = if (alarmLabel.isEmpty()) "Stretch Routine" else alarmLabel
                        viewModel.addAlarm(
                            label = lbl,
                            hour = hr,
                            minute = min,
                            days = selectedDays.toList()
                        )
                        // Reset & Close
                        alarmLabel = ""
                        selectedDays.clear()
                        showAlarmDialog = false
                    },
                    modifier = Modifier.testTag("confirm_add_alarm_btn")
                ) {
                    Text("Save Alarm")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAlarmDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

data class BadgeTemplate(
    val id: String,
    val title: String,
    val description: String,
    val iconName: String
)

private fun getBmiCategory(bmi: Double): String {
    return when {
        bmi <= 0.0 -> "Unknown"
        bmi < 18.5 -> "Underweight"
        bmi < 25.0 -> "Healthy"
        bmi < 30.0 -> "Overweight"
        else -> "Obese"
    }
}
