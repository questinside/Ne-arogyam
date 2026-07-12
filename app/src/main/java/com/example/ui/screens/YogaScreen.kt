package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import com.example.data.model.YogaRoutine
import com.example.ui.viewmodel.HealthViewModel
import kotlinx.coroutines.delay
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.ui.viewinterop.AndroidView
import android.webkit.WebView
import android.webkit.WebChromeClient
import android.webkit.WebViewClient

data class YogaShortReference(
    val title: String,
    val duration: String,
    val description: String,
    val videoId: String,
    val instructor: String,
    val category: String,
    val thumbnailEmoji: String = "🧘‍♀️"
)

val YOGA_SHORTS = listOf(
    YogaShortReference(
        title = "Perfect Sun Salutation Alignment",
        duration = "0:58",
        description = "Learn the exact alignment for the transition between Plank, Cobra, and Downward Dog in Surya Namaskar.",
        videoId = "7Iq_uWbL49w",
        instructor = "Elena Brower",
        category = "Postures",
        thumbnailEmoji = "☀️"
    ),
    YogaShortReference(
        title = "3 Golden Rules for Warrior Poses",
        duration = "0:45",
        description = "Avoid knee strain and open your hips fully with these simple adjustments for Warrior I and Warrior II.",
        videoId = "k1G03n9C1_4",
        instructor = "Michael James",
        category = "Strength",
        thumbnailEmoji = "🛡️"
    ),
    YogaShortReference(
        title = "Instant Lower Back Pain Relief",
        duration = "0:50",
        description = "Feeling stiff from sitting at your desk all day? Do this gentle 1-minute lower back release routine.",
        videoId = "4pKly2IpTDI",
        instructor = "Sarah Beth Yoga",
        category = "Therapeutic",
        thumbnailEmoji = "🩹"
    ),
    YogaShortReference(
        title = "Power Yoga: Master Boat Pose",
        duration = "0:55",
        description = "Is your core trembling? Learn how to scale Boat Pose (Navasana) from beginner to advanced with safety tips.",
        videoId = "v7AYK98SgTw",
        instructor = "Travis Eliot",
        category = "Core Strength",
        thumbnailEmoji = "🛶"
    ),
    YogaShortReference(
        title = "Pranayama: Alternate Nostril Breathing",
        duration = "1:00",
        description = "Harmonize the left and right hemispheres of your brain. Perfect short guide for active meditation.",
        videoId = "1G76R_k81eQ",
        instructor = "Swami Satchidananda",
        category = "Mindfulness",
        thumbnailEmoji = "🌬️"
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YogaScreen(
    viewModel: HealthViewModel,
    modifier: Modifier = Modifier
) {
    val yogaRoutines by viewModel.yogaRoutines.collectAsStateWithLifecycle()
    val activeRoutine by viewModel.activeYogaRoutine.collectAsStateWithLifecycle()
    val isRunning by viewModel.isYogaRunning.collectAsStateWithLifecycle()
    val timerSeconds by viewModel.yogaTimerSeconds.collectAsStateWithLifecycle()

    val context = androidx.compose.ui.platform.LocalContext.current
    var activeVideoIdForPlaying by remember { mutableStateOf<String?>(null) }
    var activeVideoTitleForPlaying by remember { mutableStateOf<String?>(null) }

    fun getRoutineVideoId(routineId: String): String {
        return when (routineId) {
            "sun_salutation" -> "7Iq_uWbL49w"
            "warrior_flow" -> "k1G03n9C1_4"
            "morning_energizer" -> "4pKly2IpTDI"
            "core_power" -> "v7AYK98SgTw"
            else -> "7Iq_uWbL49w"
        }
    }

    // Screen content splits based on whether an active session is in progress
    Box(modifier = modifier.fillMaxSize()) {
        if (activeRoutine != null && isRunning) {
            ActiveYogaSessionView(
                routine = activeRoutine!!,
                timerSeconds = timerSeconds,
                onTimerTick = { viewModel.updateYogaTimer(timerSeconds + 1) },
                onStop = { completed -> viewModel.stopYogaSession(completed) }
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("yoga_screen"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Title
                item {
                    Text(
                        text = "Asanas & Mindfulness",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Strengthen your core and breathe consciously. Complete a session below to advance streaks and track performance metrics.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
                    )
                }

                // Streak banner
                item {
                    val totalStreakCount = yogaRoutines.sumOf { it.currentStreak }
                    val longestStreakCount = yogaRoutines.maxOfOrNull { it.longestStreak } ?: 0
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "🧘",
                                    fontSize = 32.sp
                                )
                                Spacer(modifier = Modifier.width(16.dp))
                                Column {
                                    Text(
                                        text = "Your Total Yoga Flow",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = "Longest Streak: $longestStreakCount days",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                    )
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "$totalStreakCount Days",
                                    style = MaterialTheme.typography.headlineLarge,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Active Streak 🔥",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }
                }

                // Routines List Header
                item {
                    Text(
                        text = "Available Routines",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                items(yogaRoutines) { routine ->
                    YogaRoutineCard(
                        routine = routine,
                        onStartSession = { viewModel.startYogaSession(routine) },
                        onWatchGuide = {
                            activeVideoIdForPlaying = getRoutineVideoId(routine.id)
                            activeVideoTitleForPlaying = routine.name + " Tutorial"
                        }
                    )
                }

                // Video Guides & YouTube Shorts Section
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Curated Yoga Shorts & Guides",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Learn core alignments and breathing with these quick 1-minute YouTube Shorts video references.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                }

                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 24.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(YOGA_SHORTS) { shortVideo ->
                            YogaShortCard(
                                shortVideo = shortVideo,
                                onWatchClick = {
                                    activeVideoIdForPlaying = shortVideo.videoId
                                    activeVideoTitleForPlaying = shortVideo.title
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // Inline YouTube Video Player overlay Dialog
    if (activeVideoIdForPlaying != null) {
        AlertDialog(
            onDismissRequest = {
                activeVideoIdForPlaying = null
                activeVideoTitleForPlaying = null
            },
            title = {
                Text(
                    text = activeVideoTitleForPlaying ?: "Yoga Video Guide",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(340.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.Black)
                    ) {
                        YouTubeShortsPlayer(
                            videoId = activeVideoIdForPlaying!!,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Watch the quick guide above to perfect your alignment and posture. You can also view this in the official app.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val videoId = activeVideoIdForPlaying
                        if (videoId != null) {
                            try {
                                val intent = android.content.Intent(
                                    android.content.Intent.ACTION_VIEW,
                                    android.net.Uri.parse("https://www.youtube.com/shorts/$videoId")
                                )
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                val webIntent = android.content.Intent(
                                    android.content.Intent.ACTION_VIEW,
                                    android.net.Uri.parse("https://www.youtube.com/watch?v=$videoId")
                                )
                                context.startActivity(webIntent)
                            }
                        }
                    }
                ) {
                    Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Open on YouTube")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        activeVideoIdForPlaying = null
                        activeVideoTitleForPlaying = null
                    }
                ) {
                    Text("Close")
                }
            },
            shape = RoundedCornerShape(24.dp),
            containerColor = MaterialTheme.colorScheme.surface
        )
    }
}

@Composable
fun YogaRoutineCard(
    routine: YogaRoutine,
    onStartSession: () -> Unit,
    onWatchGuide: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("yoga_routine_card_${routine.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header: Name & Difficulty
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = routine.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                AssistChip(
                    onClick = {},
                    label = { Text(routine.difficulty, fontSize = 11.sp) },
                    colors = AssistChipDefaults.assistChipColors(
                        labelColor = when (routine.difficulty.lowercase()) {
                            "beginner" -> MaterialTheme.colorScheme.primary
                            "intermediate" -> MaterialTheme.colorScheme.secondary
                            else -> MaterialTheme.colorScheme.tertiary
                        }
                    )
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Description
            Text(
                text = routine.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Poses Highlight
            Text(
                text = "Key Postures:",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = routine.poses,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                modifier = Modifier.padding(top = 2.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Streaks & Stats
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Column {
                        Text(
                            text = "${routine.currentStreak} 🔥",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Streak",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Column {
                        Text(
                            text = String.format("%.0f%%", routine.completionPercentage),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Completed",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Column {
                        Text(
                            text = "${routine.durationMinutes}m",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Duration",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(
                        onClick = onWatchGuide,
                        modifier = Modifier.testTag("watch_guide_btn_${routine.id}"),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayCircle,
                            contentDescription = "Watch Guide",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Watch Guide", fontSize = 11.sp)
                    }

                    Button(
                        onClick = onStartSession,
                        modifier = Modifier.testTag("start_routine_btn_${routine.id}"),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Begin", fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun YogaShortCard(
    shortVideo: YogaShortReference,
    onWatchClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(260.dp)
            .height(200.dp)
            .clickable { onWatchClick() }
            .testTag("yoga_short_card_${shortVideo.videoId}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(shortVideo.thumbnailEmoji, fontSize = 20.sp)
                    }
                    
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = shortVideo.category,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(10.dp))
                
                Text(
                    text = shortVideo.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = shortVideo.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f),
                    maxLines = 3,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
            }
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "By ${shortVideo.instructor}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.6f)
                )
                
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = shortVideo.duration,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
fun YouTubeShortsPlayer(videoId: String, modifier: Modifier = Modifier) {
    AndroidView(
        factory = { context ->
            WebView(context).apply {
                settings.javaScriptEnabled = true
                settings.mediaPlaybackRequiresUserGesture = false
                settings.domStorageEnabled = true
                webChromeClient = WebChromeClient()
                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
                        return false
                    }
                }
                // HTML structure containing YouTube embed
                val html = """
                    <html>
                    <body style="margin:0;padding:0;background:#000;">
                        <iframe width="100%" height="100%" 
                            src="https://www.youtube.com/embed/$videoId?autoplay=1&modestbranding=1&rel=0" 
                            title="YouTube video player" 
                            frameborder="0" 
                            allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" 
                            allowfullscreen style="position:absolute;top:0;left:0;width:100%;height:100%;">
                        </iframe>
                    </body>
                    </html>
                """.trimIndent()
                loadDataWithBaseURL("https://www.youtube.com", html, "text/html", "UTF-8", null)
            }
        },
        modifier = modifier
    )
}

@Composable
fun ActiveYogaSessionView(
    routine: YogaRoutine,
    timerSeconds: Int,
    onTimerTick: () -> Unit,
    onStop: (Boolean) -> Unit
) {
    val posesList = remember(routine.poses) { routine.poses.split(",").map { it.trim() } }
    
    // Auto increment timer every second
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            onTimerTick()
        }
    }

    // Determine current pose based on timer elapsed
    val poseInterval = (routine.durationMinutes * 60) / posesList.size
    val currentPoseIndex = (timerSeconds / maxOf(1, poseInterval)).coerceAtMost(posesList.size - 1)
    val currentPoseName = posesList.getOrNull(currentPoseIndex) ?: "Final Rest (Savasana)"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .padding(24.dp)
            .testTag("active_yoga_session_view"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // 1. Title / Header
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = routine.name,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Active Mindful Yoga Workout Session",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
            )
        }

        // 2. Beautiful circular Timer & Progress Circle
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(220.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                .border(6.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), CircleShape)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Prana Flow",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = formatTimer(timerSeconds),
                    style = MaterialTheme.typography.headlineLarge,
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Target: ${routine.durationMinutes}:00",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
            }
        }

        // 3. Current active Pose Display
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "CURRENT ASANA POSTURE",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = currentPoseName,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Focus on slow, rhythmic diaphragmatic breathing. Maintain alignment and stretch gently on exhalations.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                // Progress along the pose list
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    posesList.forEachIndexed { idx, _ ->
                        val isCurrent = idx == currentPoseIndex
                        val isPassed = idx < currentPoseIndex
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .padding(horizontal = 2.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(
                                    when {
                                        isCurrent -> MaterialTheme.colorScheme.primary
                                        isPassed -> MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                                        else -> MaterialTheme.colorScheme.outlineVariant
                                    }
                                )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Pose ${currentPoseIndex + 1} of ${posesList.size}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // 4. Control buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedButton(
                onClick = { onStop(false) },
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
                    .testTag("quit_yoga_btn"),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
            ) {
                Icon(imageVector = Icons.Default.Close, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Quit Session")
            }

            Button(
                onClick = { onStop(true) },
                modifier = Modifier
                    .weight(1.5f)
                    .height(56.dp)
                    .testTag("complete_yoga_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(imageVector = Icons.Default.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Finish workout")
            }
        }
    }
}

private fun formatTimer(totalSeconds: Int): String {
    val mins = totalSeconds / 60
    val secs = totalSeconds % 60
    return String.format("%02d:%02d", mins, secs)
}
