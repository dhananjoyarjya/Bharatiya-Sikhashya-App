package com.example.ui.screens

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.view.WindowManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.config.AppConfig
import com.example.data.model.Course
import com.example.data.model.LessonWithAccess
import com.example.ui.AppUiState
import com.example.ui.components.AppleCard
import com.example.ui.components.AppleEmptyState
import com.example.ui.components.ApplePillBadge
import com.example.ui.components.ApplePrimaryButton
import com.example.ui.components.AppleSecondaryButton
import com.example.ui.components.InlineMessageBanner
import com.example.ui.theme.SuccessEmerald
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToInt
import kotlin.random.Random

@Composable
fun CoursePlayerScreen(
    state: AppUiState,
    onBack: () -> Unit,
    onSelectLesson: (LessonWithAccess) -> Unit,
    onMarkComplete: () -> Unit,
    onEnrollCourse: (Course) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    var isExpandedVideo by remember { mutableStateOf(false) }

    // Anti-piracy screen protection while Course Player is mounted
    DisposableEffect(Unit) {
        val window = (context as? Activity)?.window
        window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }

    // Dynamic moving watermark matching app/student/courses/[courseId]/Player.tsx (moves every 4s)
    var markXFraction by remember { mutableFloatStateOf(0.08f) }
    var markYFraction by remember { mutableFloatStateOf(0.12f) }
    var istTimestamp by remember { mutableStateOf(formatIstNow()) }

    LaunchedEffect(state.selectedLesson?.lesson?.id) {
        while (true) {
            delay(4000)
            markXFraction = Random.nextFloat() * 0.48f + 0.04f
            markYFraction = Random.nextFloat() * 0.72f + 0.06f
            istTimestamp = formatIstNow()
        }
    }

    val animX by animateFloatAsState(targetValue = markXFraction, animationSpec = tween(700), label = "wmX")
    val animY by animateFloatAsState(targetValue = markYFraction, animationSpec = tween(700), label = "wmY")

    val watermarkIdentity = state.currentUser?.let { u ->
        val name = u.fullName?.takeIf { it.isNotBlank() } ?: "Student"
        val contact = u.phone?.takeIf { it.isNotBlank() } ?: u.email.orEmpty()
        "$name · $contact · $istTimestamp"
    } ?: "${state.branding.brandName} · Preview · $istTimestamp"

    val course = state.activeCourse
    val activeLesson = state.selectedLesson

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Top navigation bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("player_back_button")) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = course?.title ?: "Course Player",
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = SuccessEmerald,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "DRM & Screen-Capture Protected",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        // Video Player Stage
        item {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (isExpandedVideo) Modifier.height(340.dp)
                        else Modifier.aspectRatio(16f / 9f)
                    )
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color(0xFF090D16)),
            ) {
                val stageWidthPx = constraints.maxWidth.toFloat()
                val stageHeightPx = constraints.maxHeight.toFloat()

                when {
                    state.isLoadingLessons -> {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.align(Alignment.Center),
                        )
                    }

                    !state.videoEmbedUrl.isNullOrBlank() && AppConfig.isAllowedVideoEmbedUrl(state.videoEmbedUrl) -> {
                        SecureLessonWebView(
                            url = state.videoEmbedUrl,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }

                    else -> {
                        Column(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = if (activeLesson == null) Icons.Rounded.Lock else Icons.Rounded.PlayCircle,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.7f),
                                modifier = Modifier.size(38.dp),
                            )
                            Text(
                                text = state.videoError
                                    ?: if (activeLesson == null) "Enroll to unlock full course lessons."
                                    else "Preparing secure lesson stream...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.85f),
                            )
                        }
                    }
                }

                // Dynamic moving anti-piracy watermark overlay
                Text(
                    text = watermarkIdentity,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.45f),
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = (stageWidthPx * animX).roundToInt(),
                                y = (stageHeightPx * animY).roundToInt(),
                            )
                        }
                        .background(Color.Black.copy(alpha = 0.25f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                )
            }
        }

        // Active Lesson Info & Controls
        if (activeLesson != null) {
            item {
                AppleCard(modifier = Modifier.fillMaxWidth()) {
                    ApplePillBadge(text = activeLesson.chapterTitle)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = activeLesson.lesson.title,
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (state.currentUser != null) {
                            ApplePrimaryButton(
                                text = if (activeLesson.isCompleted) "Completed" else "Mark Complete",
                                leadingIcon = Icons.Rounded.CheckCircle,
                                useSecondaryInk = activeLesson.isCompleted,
                                onClick = onMarkComplete,
                                modifier = Modifier.weight(1f),
                                testTagName = "mark_lesson_complete_button",
                            )
                        }
                        AppleSecondaryButton(
                            text = if (isExpandedVideo) "Compact" else "Expand",
                            leadingIcon = if (isExpandedVideo) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                            onClick = { isExpandedVideo = !isExpandedVideo },
                            testTagName = "toggle_fullscreen_button",
                        )
                    }

                    if (AppConfig.isSafeExternalUrl(activeLesson.lesson.pdfNotesUrl)) {
                        Spacer(Modifier.height(10.dp))
                        AppleSecondaryButton(
                            text = "Open Lesson PDF Notes",
                            leadingIcon = Icons.Rounded.Description,
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(activeLesson.lesson.pdfNotesUrl))
                                runCatching { context.startActivity(intent) }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            testTagName = "open_pdf_notes_button",
                        )
                    }
                }
            }
        } else if (course != null && !state.isLoadingLessons) {
            item {
                AppleEmptyState(
                    icon = Icons.Rounded.Lock,
                    title = "Unlock All Lessons",
                    subtitle = "Enroll in ${course.title} to access protected HD video lessons, PDF notes, and live webinars.",
                    actionLabel = "Proceed to Checkout",
                    onAction = { onEnrollCourse(course) },
                )
            }
        }

        if (!state.playerNotice.isNullOrBlank()) {
            item {
                InlineMessageBanner(
                    message = state.playerNotice,
                    isError = state.playerNotice.startsWith("Lesson locked"),
                )
            }
        }

        // Syllabus / Lesson List (exact match to app/student/courses/[courseId]/page.tsx)
        item {
            Text(
                text = "Course Curriculum (${state.lessons.size})",
                style = MaterialTheme.typography.titleMedium,
            )
        }

        if (state.lessons.isNotEmpty()) {
            item {
                AppleCard(contentPadding = PaddingValues(0.dp), modifier = Modifier.fillMaxWidth()) {
                    state.lessons.forEachIndexed { index, item ->
                        val isSelected = item.lesson.id == activeLesson?.lesson?.id
                        val isLocked = item.lockReason != null
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                    else Color.Transparent
                                )
                                .clickable { onSelectLesson(item) }
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                                .testTag("lesson_row_${item.lesson.id}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                imageVector = when {
                                    isLocked -> Icons.Rounded.Lock
                                    item.isCompleted -> Icons.Rounded.CheckCircle
                                    else -> Icons.Rounded.PlayCircle
                                },
                                contentDescription = when {
                                    isLocked -> "Locked lesson"
                                    item.isCompleted -> "Completed lesson"
                                    else -> "Available lesson"
                                },
                                tint = when {
                                    isLocked -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                    item.isCompleted -> SuccessEmerald
                                    else -> MaterialTheme.colorScheme.primary
                                },
                                modifier = Modifier.size(22.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.lesson.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (isLocked) {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                )
                                Text(
                                    text = if (isLocked) {
                                        "${item.chapterTitle} · ${item.lockReason}"
                                    } else {
                                        item.chapterTitle
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (item.lesson.isPreview) {
                                ApplePillBadge(
                                    text = "Preview",
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                        if (index < state.lessons.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                    }
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun SecureLessonWebView(
    url: String,
    modifier: Modifier = Modifier,
) {
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            WebView(ctx).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.mediaPlaybackRequiresUserGesture = false
                settings.allowFileAccess = false
                settings.allowContentAccess = false
                webChromeClient = WebChromeClient()
                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(
                        view: WebView?,
                        request: WebResourceRequest?,
                    ): Boolean {
                        val nextUrl = request?.url?.toString()
                        // Strictly confine playback navigation to allowlisted video embed hosts
                        return !AppConfig.isAllowedVideoEmbedUrl(nextUrl)
                    }
                }
                loadUrl(url)
            }
        },
        update = { webView ->
            if (webView.url != url && AppConfig.isAllowedVideoEmbedUrl(url)) {
                webView.loadUrl(url)
            }
        },
    )
}

private fun formatIstNow(): String {
    val sdf = SimpleDateFormat("dd MMM, hh:mm:ss a", Locale("en", "IN"))
    sdf.timeZone = TimeZone.getTimeZone("Asia/Kolkata")
    return sdf.format(Date())
}
