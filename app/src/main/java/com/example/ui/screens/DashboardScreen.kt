package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.DailyProgress
import com.example.data.model.YogaRoutine
import com.example.ui.theme.*
import com.example.ui.viewmodel.HealthViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: HealthViewModel,
    onNavigateToYoga: () -> Unit,
    onNavigateToFood: () -> Unit,
    onNavigateToWearables: () -> Unit,
    onNavigateToChat: () -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
    val dailyProgress by viewModel.dailyProgress.collectAsStateWithLifecycle()
    val yogaRoutines by viewModel.yogaRoutines.collectAsStateWithLifecycle()
    val foodSummary by viewModel.foodSummary.collectAsStateWithLifecycle()
    val unlockedBadges by viewModel.unlockedBadges.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()

    val dateList = remember { getRecentDates() }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("dashboard_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Header & Welcome (Bento Grid theme)
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "HealthSync",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = BentoOnBg
                    )
                    Text(
                        text = SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(Date()),
                        style = MaterialTheme.typography.labelSmall,
                        color = BentoTextSecondary
                    )
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(BentoAvatarBg),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "AS",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = BentoAvatarText
                    )
                }
            }
        }

        // 2. Horizontal Date Selector (Bento style)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                dateList.forEach { dateObj ->
                    val isSelected = dateObj.dateStr == selectedDate
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) BentoNavPill else Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 4.dp)
                            .clickable { viewModel.selectDate(dateObj.dateStr) }
                            .testTag("date_card_${dateObj.dayLabel}"),
                        shape = RoundedCornerShape(16.dp),
                        border = if (isSelected) null else BorderStroke(1.dp, BentoBorderLight)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = dateObj.dayLabel,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) BentoOnBg else BentoTextSecondary
                            )
                            Text(
                                text = dateObj.dayNum,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = BentoOnBg
                            )
                        }
                    }
                }
            }
        }

        // 3. Bento Grid Row 1 (Yoga Streak & BMI)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Yoga Streak Bento Card (Weight 3.5f)
                val firstRoutine = yogaRoutines.firstOrNull()
                val streakDays = firstRoutine?.currentStreak ?: 12
                val routineName = firstRoutine?.name ?: "Vinyasa Morning Routine"
                
                Card(
                    modifier = Modifier
                        .weight(3.5f)
                        .height(160.dp)
                        .clickable { onNavigateToYoga() },
                    colors = CardDefaults.cardColors(containerColor = BentoYogaBg),
                    shape = RoundedCornerShape(28.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Yoga Streak",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = BentoYogaText
                            )
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(BentoYogaText)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "Day $streakDays",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        
                        Column {
                            Text(
                                text = "85%",
                                style = MaterialTheme.typography.headlineLarge.copy(fontSize = 32.sp),
                                fontWeight = FontWeight.Black,
                                color = BentoYogaText
                            )
                            Text(
                                text = routineName,
                                style = MaterialTheme.typography.bodySmall,
                                color = BentoYogaText.copy(alpha = 0.8f),
                                maxLines = 1
                            )
                        }
                        
                        // Progress Bar
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.3f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(0.85f)
                                    .clip(CircleShape)
                                    .background(BentoYogaText)
                            )
                        }
                    }
                }

                // BMI Bento Card (Weight 2.5f)
                Card(
                    modifier = Modifier
                        .weight(2.5f)
                        .height(160.dp)
                        .clickable { onNavigateToYoga() },
                    colors = CardDefaults.cardColors(containerColor = BentoBmiBg),
                    shape = RoundedCornerShape(28.dp),
                    border = BorderStroke(1.dp, BentoBorderDark)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(BentoBmiPinkIconBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("⚖️", fontSize = 20.sp)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        val bmiVal = userProfile?.bmiValue ?: 22.4
                        val bmiCategory = if (userProfile != null && userProfile!!.bmiValue > 0) getBmiCategory(userProfile!!.bmiValue) else "Normal BMI"
                        Text(
                            text = String.format(Locale.US, "%.1f", bmiVal),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = BentoOnBg
                        )
                        Text(
                            text = bmiCategory.uppercase(Locale.US),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, letterSpacing = 0.5.sp),
                            fontWeight = FontWeight.Bold,
                            color = BentoTextSecondary,
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // 4. Fitness Bento Cards (Steps & Hydration side-by-side)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Steps Card
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(150.dp)
                        .clickable { onNavigateToWearables() }
                        .testTag("dashboard_steps_card"),
                    colors = CardDefaults.cardColors(containerColor = BentoStepsBg),
                    shape = RoundedCornerShape(28.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Steps",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = BentoStepsText
                        )
                        
                        Column {
                            Text(
                                text = String.format(Locale.US, "%,d", dailyProgress.stepsWalked),
                                style = MaterialTheme.typography.titleLarge.copy(fontSize = 24.sp),
                                fontWeight = FontWeight.Black,
                                color = BentoStepsText
                            )
                            Text(
                                text = "Goal: ${dailyProgress.stepsGoal}",
                                style = MaterialTheme.typography.labelSmall,
                                color = BentoStepsText.copy(alpha = 0.7f)
                            )
                        }

                        // Compact step adjusters inside the card
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(BentoStepsText.copy(alpha = 0.12f))
                                    .clickable { viewModel.recordSteps(dailyProgress.stepsWalked + 500) }
                                    .testTag("add_steps_500_btn")
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "+500",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BentoStepsText,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(BentoStepsText.copy(alpha = 0.12f))
                                    .clickable { viewModel.recordSteps(dailyProgress.stepsWalked + 2000) }
                                    .testTag("add_steps_2000_btn")
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "+2k",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BentoStepsText,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Water Card
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(150.dp)
                        .clickable { /* Handled in buttons */ }
                        .testTag("dashboard_water_card"),
                    colors = CardDefaults.cardColors(containerColor = BentoWaterBg),
                    shape = RoundedCornerShape(28.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Hydration",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = BentoWaterText
                        )
                        
                        Column {
                            val waterL = dailyProgress.waterIntakeMl.toFloat() / 1000f
                            Text(
                                text = String.format(Locale.US, "%.1fL", waterL),
                                style = MaterialTheme.typography.titleLarge.copy(fontSize = 24.sp),
                                fontWeight = FontWeight.Black,
                                color = BentoWaterText
                            )
                            Row(
                                modifier = Modifier.padding(top = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                val activeDots = (dailyProgress.waterIntakeMl / 250).coerceIn(0, 5)
                                for (i in 0 until 5) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (i < activeDots) BentoWaterText else Color.White.copy(alpha = 0.5f)
                                            )
                                    )
                                }
                            }
                        }

                        // Compact water adjusters
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(BentoWaterText.copy(alpha = 0.12f))
                                    .clickable { viewModel.addWater(250) }
                                    .testTag("add_water_250_btn")
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "+250ml",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BentoWaterText,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(BentoWaterText.copy(alpha = 0.12f))
                                    .clickable { viewModel.addWater(500) }
                                    .testTag("add_water_500_btn")
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "+500ml",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BentoWaterText,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4c. Wearable Vitals Bento Cards (Heart Rate & Active Minutes side-by-side)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Heart Rate Card
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(150.dp)
                        .clickable { onNavigateToWearables() }
                        .testTag("dashboard_heart_rate_card"),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF2F2)), // Warm light pink-red for heart rate
                    shape = RoundedCornerShape(28.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Heart Rate",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF6B1B1B)
                        )
                        
                        Column {
                            val bpmValue = dailyProgress.heartRateBpm.coerceAtLeast(60)
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = "$bpmValue",
                                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 28.sp),
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFF6B1B1B)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "bpm",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF6B1B1B).copy(alpha = 0.7f),
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                            }
                            Text(
                                text = "Resting/Active Sync",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF6B1B1B).copy(alpha = 0.6f)
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "❤️", fontSize = 16.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Live Wearable",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF6B1B1B)
                            )
                        }
                    }
                }

                // Active Minutes Card
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(150.dp)
                        .clickable { onNavigateToWearables() }
                        .testTag("dashboard_active_minutes_card"),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)), // Fresh light green for active minutes
                    shape = RoundedCornerShape(28.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Activity",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF14532D)
                        )
                        
                        Column {
                            val activeMin = dailyProgress.activeMinutes
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = "$activeMin",
                                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 28.sp),
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFF14532D)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "mins",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF14532D).copy(alpha = 0.7f),
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                            }
                            Text(
                                text = "Target: 45 mins",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF14532D).copy(alpha = 0.6f)
                            )
                        }

                        // Compact activity progress indicator
                        LinearProgressIndicator(
                            progress = { (dailyProgress.activeMinutes.toFloat() / 45f).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = Color(0xFF16A34A),
                            trackColor = Color(0xFFDCFCE7)
                        )
                    }
                }
            }
        }

        // 4b. Sleep Tracking Card (Bento Style)
        item {
            var showSleepDialog by remember { mutableStateOf(false) }
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clickable { showSleepDialog = true }
                    .testTag("dashboard_sleep_card"),
                colors = CardDefaults.cardColors(containerColor = BentoSleepBg),
                shape = RoundedCornerShape(28.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Sleep & Circadian Rest",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = BentoSleepText
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (dailyProgress.sleepDurationHours > 0.0) {
                                    String.format(Locale.US, "%.1f hrs", dailyProgress.sleepDurationHours)
                                } else {
                                    "No sleep log"
                                },
                                style = MaterialTheme.typography.titleLarge.copy(fontSize = 24.sp),
                                fontWeight = FontWeight.Black,
                                color = BentoSleepText
                            )
                            if (dailyProgress.sleepDurationHours > 0.0) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(BentoSleepText.copy(alpha = 0.1f))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "Quality: ${dailyProgress.sleepQualityScore}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BentoSleepText,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Daily Target: ${dailyProgress.sleepGoalHours} hrs",
                            style = MaterialTheme.typography.labelSmall,
                            color = BentoSleepText.copy(alpha = 0.7f)
                        )
                    }
                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(text = "🛌", fontSize = 36.sp)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(BentoSleepText.copy(alpha = 0.12f))
                                .clickable { showSleepDialog = true }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "Log Sleep",
                                style = MaterialTheme.typography.labelMedium,
                                color = BentoSleepText,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            if (showSleepDialog) {
                var durationStr by remember { mutableStateOf(if (dailyProgress.sleepDurationHours > 0.0) dailyProgress.sleepDurationHours.toString() else "") }
                var qualityVal by remember { mutableStateOf(if (dailyProgress.sleepQualityScore > 0) dailyProgress.sleepQualityScore.toFloat() else 80f) }

                AlertDialog(
                    onDismissRequest = { showSleepDialog = false },
                    title = { Text("Log Sleep & Circadian Rest") },
                    text = {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = durationStr,
                                onValueChange = { durationStr = it },
                                label = { Text("Duration (hours)") },
                                placeholder = { Text("e.g. 7.5") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("sleep_duration_input")
                            )

                            Column {
                                Text("Sleep Quality Score: ${qualityVal.toInt()}%", style = MaterialTheme.typography.bodyMedium)
                                Slider(
                                    value = qualityVal,
                                    onValueChange = { qualityVal = it },
                                    valueRange = 0f..100f,
                                    modifier = Modifier.fillMaxWidth().testTag("sleep_quality_slider")
                                )
                            }
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                val dur = durationStr.toDoubleOrNull() ?: 0.0
                                viewModel.recordSleepManual(dur, qualityVal.toInt())
                                showSleepDialog = false
                            },
                            modifier = Modifier.testTag("save_sleep_btn")
                        ) {
                            Text("Save")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showSleepDialog = false }) {
                            Text("Cancel")
                        }
                    }
                )
            }
        }

        // 5. Food Calories Overview (Bento style)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateToFood() }
                    .testTag("dashboard_food_card"),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.dp, BentoBorderLight)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0xFFF3F3F3))
                            .border(BorderStroke(1.dp, BentoBorderDark), RoundedCornerShape(20.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("📸", fontSize = 28.sp)
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Dietary Calorie Intake",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = BentoOnBg
                            )
                            Text(
                                text = "AI Detect",
                                style = MaterialTheme.typography.labelSmall,
                                color = BentoChatBg,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        
                        Text(
                            text = "Total Logged Today: ${foodSummary.calories} kcal",
                            style = MaterialTheme.typography.bodySmall,
                            color = BentoTextSecondary
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(top = 2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(BentoNavPill)
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "${foodSummary.calories} kcal",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BentoOnBg,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(BentoNavPill)
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "AI Verified",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BentoOnBg,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }

        // 6. Section Title: Workout & Yoga Plan
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Daily Yoga Routines Plan",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "View All",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onNavigateToYoga() }
                )
            }
        }

        // 7. Yoga Routines Completion List
        if (yogaRoutines.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        } else {
            items(yogaRoutines) { routine ->
                // Simple simulated completed state for the list that users can toggle
                var simulatedChecked by remember(routine.id, selectedDate) { mutableStateOf(routine.currentStreak > 0) }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("yoga_routine_item_${routine.id}"),
                    colors = CardDefaults.cardColors(
                        containerColor = if (simulatedChecked) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f) else MaterialTheme.colorScheme.surface
                    ),
                    shape = RoundedCornerShape(12.dp),
                    border = CardDefaults.outlinedCardBorder(enabled = true)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Checkbox(
                                checked = simulatedChecked,
                                onCheckedChange = { isChecked ->
                                    simulatedChecked = isChecked
                                    viewModel.toggleYogaDayDirect(routine.id, isChecked)
                                },
                                modifier = Modifier.testTag("yoga_checkbox_${routine.id}")
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = routine.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (simulatedChecked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${routine.durationMinutes} mins  |  ${routine.difficulty}  |  Streak: ${routine.currentStreak} 🔥",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                                )
                            }
                        }
                        IconButton(
                            onClick = {
                                viewModel.startYogaSession(routine)
                                onNavigateToYoga()
                            },
                            modifier = Modifier.testTag("start_yoga_session_${routine.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Start Routine",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        // 8. Badge highlights
        if (unlockedBadges.isNotEmpty()) {
            item {
                Text(
                    text = "Unlocked Achievements",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    unlockedBadges.take(3).forEach { badge ->
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.secondary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = getIconForBadge(badge.iconName),
                                        contentDescription = badge.title,
                                        tint = MaterialTheme.colorScheme.onSecondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = badge.title,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// Helpers for BMI and Date representation
data class DateSelectorObj(
    val dateStr: String,
    val dayLabel: String,
    val dayNum: String
)

private fun getRecentDates(): List<DateSelectorObj> {
    val list = mutableListOf<DateSelectorObj>()
    val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val labelFormatter = SimpleDateFormat("EEE", Locale.getDefault())
    val numFormatter = SimpleDateFormat("d", Locale.getDefault())

    val cal = Calendar.getInstance()
    // Let's capture: yesterday, today, tomorrow, day-after-tomorrow
    cal.add(Calendar.DAY_OF_YEAR, -1)
    
    for (i in 0..3) {
        val date = cal.time
        list.add(
            DateSelectorObj(
                dateStr = formatter.format(date),
                dayLabel = when (i) {
                    0 -> "Yesterday"
                    1 -> "Today"
                    2 -> "Tomorrow"
                    else -> labelFormatter.format(date)
                },
                dayNum = numFormatter.format(date)
            )
        )
        cal.add(Calendar.DAY_OF_YEAR, 1)
    }
    return list
}

private fun getBmiCategory(bmi: Double): String {
    return when {
        bmi <= 0.0 -> "Unknown"
        bmi < 18.5 -> "Underweight"
        bmi < 25.0 -> "Healthy Weight"
        bmi < 30.0 -> "Overweight"
        else -> "Obese"
    }
}

fun getIconForBadge(iconName: String): androidx.compose.ui.graphics.vector.ImageVector {
    return when (iconName) {
        "water_drop" -> Icons.Default.Star
        "directions_walk" -> Icons.Default.LocationOn
        "self_improvement" -> Icons.Default.Favorite
        "watch" -> Icons.Default.Refresh
        "star" -> Icons.Default.Star
        "restaurant" -> Icons.Default.Favorite
        "check_circle" -> Icons.Default.CheckCircle
        "opacity" -> Icons.Default.Favorite
        else -> Icons.Default.Star
    }
}
