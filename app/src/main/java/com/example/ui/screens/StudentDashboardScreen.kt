package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.config.AppConfig
import com.example.data.model.Course
import com.example.ui.AppUiState
import com.example.ui.components.AppleCard
import com.example.ui.components.AppleEmptyState
import com.example.ui.components.ApplePillBadge
import com.example.ui.components.ApplePrimaryButton
import com.example.ui.components.AppleSecondaryButton
import com.example.ui.components.AppleTextField
import com.example.ui.components.InlineMessageBanner
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningContainer

@Composable
fun StudentDashboardScreen(
    state: AppUiState,
    onRefresh: () -> Unit,
    onOpenCourse: (Course) -> Unit,
    onExploreCourses: () -> Unit,
    onSignInClick: () -> Unit,
    onPublishPost: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val user = state.currentUser
    val context = LocalContext.current
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var draftPost by rememberSaveable { mutableStateOf("") }

    if (user == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(20.dp),
            contentAlignment = Alignment.Center,
        ) {
            AppleEmptyState(
                icon = Icons.Rounded.School,
                title = "Your Learning Hub",
                subtitle = "Sign in to access your enrolled courses, daily streak, XP points, live webinars, and community discussions.",
                actionLabel = "Sign in to Continue",
                onAction = onSignInClick,
            )
        }
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Greeting + Refresh
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Namaste, ${user.fullName?.takeIf { it.isNotBlank() } ?: user.email?.substringBefore("@") ?: "Learner"}",
                        style = MaterialTheme.typography.headlineMedium,
                    )
                    Text(
                        text = "Keep your momentum going today",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = onRefresh, modifier = Modifier.testTag("refresh_student_button")) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Refresh dashboard",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Streak & XP Cards (matching app/student/dashboard/page.tsx)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AppleCard(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(WarningContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = "Learning streak",
                                tint = WarningAmber,
                            )
                        }
                        Column {
                            Text(
                                text = "${user.streakDays}",
                                style = MaterialTheme.typography.headlineSmall,
                            )
                            Text(
                                text = "Day streak",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                AppleCard(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = "XP points",
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Column {
                            Text(
                                text = "${user.xpPoints}",
                                style = MaterialTheme.typography.headlineSmall,
                            )
                            Text(
                                text = "Total XP",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        // Apple Segmented Switch
        item {
            val labels = listOf("My Courses", "Live", "Community")
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                labels.forEachIndexed { idx, label ->
                    SegmentedButton(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        shape = SegmentedButtonDefaults.itemShape(index = idx, count = labels.size),
                        modifier = Modifier.testTag("student_tab_$idx"),
                    ) {
                        Text(label, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        if (!state.studentBanner.isNullOrBlank()) {
            item {
                InlineMessageBanner(
                    message = state.studentBanner,
                    isError = !state.studentBanner.contains("Posted", ignoreCase = true),
                )
            }
        }

        if (state.isLoadingStudent) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 28.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }
        } else {
            when (selectedTab) {
                0 -> {
                    if (state.enrollments.isEmpty()) {
                        item {
                            AppleEmptyState(
                                icon = Icons.Rounded.PlayCircle,
                                title = "No enrolled courses yet",
                                subtitle = "Browse the catalog to enroll in your first course and start earning XP.",
                                actionLabel = "Explore Courses",
                                onAction = onExploreCourses,
                            )
                        }
                    } else {
                        items(state.enrollments, key = { it.id }) { enrollment ->
                            val course = enrollment.course
                            if (course != null) {
                                val pct = (enrollment.completionPercent / 100.0).toFloat().coerceIn(0f, 1f)
                                AppleCard(
                                    onClick = { onOpenCourse(course) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("enrolled_course_${course.id}"),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            if (!course.levelTag.isNullOrBlank()) {
                                                ApplePillBadge(text = course.levelTag)
                                                Spacer(Modifier.height(6.dp))
                                            }
                                            Text(
                                                text = course.title,
                                                style = MaterialTheme.typography.titleMedium,
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.Rounded.PlayCircle,
                                            contentDescription = "Open lesson player",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(34.dp),
                                        )
                                    }
                                    Spacer(Modifier.height(12.dp))
                                    LinearProgressIndicator(
                                        progress = { pct },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(999.dp)),
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = "${enrollment.completionPercent.toInt()}% completed",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }

                1 -> {
                    if (state.webinars.isEmpty()) {
                        item {
                            AppleEmptyState(
                                icon = Icons.Rounded.Videocam,
                                title = "No upcoming live classes",
                                subtitle = "Live webinars for your enrolled courses will appear here automatically.",
                            )
                        }
                    } else {
                        items(state.webinars, key = { it.id }) { webinar ->
                            AppleCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = webinar.title,
                                            style = MaterialTheme.typography.titleMedium,
                                        )
                                        if (!webinar.scheduledAt.isNullOrBlank()) {
                                            Text(
                                                text = webinar.scheduledAt.replace("T", " ").take(16),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                    if (AppConfig.isSafeExternalUrl(webinar.joinUrl)) {
                                        ApplePrimaryButton(
                                            text = "Join",
                                            onClick = {
                                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(webinar.joinUrl))
                                                runCatching { context.startActivity(intent) }
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    item {
                        AppleCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Student Community",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Spacer(Modifier.height(10.dp))
                            AppleTextField(
                                value = draftPost,
                                onValueChange = { draftPost = it },
                                placeholder = "Share a study question or insight with classmates...",
                                singleLine = false,
                                maxLines = 3,
                                testTagName = "community_post_input",
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                            ) {
                                ApplePrimaryButton(
                                    text = "Post",
                                    leadingIcon = Icons.AutoMirrored.Rounded.Send,
                                    enabled = draftPost.isNotBlank(),
                                    onClick = {
                                        onPublishPost(draftPost)
                                        draftPost = ""
                                    },
                                    testTagName = "community_post_submit",
                                )
                            }
                        }
                    }

                    if (state.communityPosts.isEmpty()) {
                        item {
                            AppleEmptyState(
                                icon = Icons.Rounded.Forum,
                                title = "Start the conversation",
                                subtitle = "No community posts yet. Ask the first question above.",
                            )
                        }
                    } else {
                        items(state.communityPosts, key = { it.id }) { post ->
                            AppleCard(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = post.body.orEmpty(),
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                                if (!post.createdAt.isNullOrBlank()) {
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = post.createdAt.replace("T", " ").take(16),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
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
