package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.platform.DeepLinkTarget
import com.example.ui.screens.AccountAuthScreen
import com.example.ui.screens.AiTutorScreen
import com.example.ui.screens.CatalogScreen
import com.example.ui.screens.CheckoutScreen
import com.example.ui.screens.CoursePlayerScreen
import com.example.ui.screens.PolicyCenterScreen
import com.example.ui.screens.RolePortalScreen
import com.example.ui.screens.StudentDashboardScreen
import com.example.ui.theme.BharatiyaShikshaTheme

enum class AppTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String,
) {
    EXPLORE("Explore", Icons.Rounded.Explore, Icons.Outlined.Explore, "nav_explore"),
    LEARNING("Learning", Icons.Rounded.School, Icons.Outlined.School, "nav_learning"),
    TUTOR("AI Tutor", Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_tutor"),
    PORTAL("Portal", Icons.Rounded.AdminPanelSettings, Icons.Outlined.AdminPanelSettings, "nav_portal"),
    ACCOUNT("Account", Icons.Rounded.Person, Icons.Outlined.Person, "nav_account"),
}

private enum class ActiveOverlay {
    NONE,
    COURSE_PLAYER,
    CHECKOUT,
    POLICY_CENTER,
}

@Composable
fun BharatiyaApp(viewModel: BharatiyaViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val systemDark = isSystemInDarkTheme()
    val isDarkMode = state.isDarkModeOverride ?: systemDark

    var currentTab by rememberSaveable { mutableStateOf(AppTab.EXPLORE) }
    var overlay by rememberSaveable { mutableStateOf(ActiveOverlay.NONE) }

    val showPortalTab = state.currentUser?.role in setOf("admin", "teacher", "employee")

    LaunchedEffect(state.pendingDeepLink) {
        when (state.pendingDeepLink) {
            is DeepLinkTarget.CoursePlayer -> {
                overlay = ActiveOverlay.COURSE_PLAYER
                viewModel.consumePendingDeepLink()
            }
            is DeepLinkTarget.Checkout -> {
                overlay = ActiveOverlay.CHECKOUT
                viewModel.consumePendingDeepLink()
            }
            DeepLinkTarget.AiTutor -> {
                overlay = ActiveOverlay.NONE
                currentTab = AppTab.TUTOR
                viewModel.consumePendingDeepLink()
            }
            DeepLinkTarget.RolePortal -> {
                overlay = ActiveOverlay.NONE
                currentTab = if (showPortalTab) AppTab.PORTAL else AppTab.ACCOUNT
                viewModel.consumePendingDeepLink()
            }
            DeepLinkTarget.Login -> {
                overlay = ActiveOverlay.NONE
                currentTab = AppTab.ACCOUNT
                viewModel.consumePendingDeepLink()
            }
            DeepLinkTarget.Explore -> {
                overlay = ActiveOverlay.NONE
                currentTab = AppTab.EXPLORE
                viewModel.consumePendingDeepLink()
            }
            null -> Unit
        }
    }

    val visibleTabs = if (showPortalTab) {
        AppTab.entries
    } else {
        AppTab.entries.filter { it != AppTab.PORTAL }
    }
    if (!showPortalTab && currentTab == AppTab.PORTAL) {
        currentTab = AppTab.EXPLORE
    }

    BharatiyaShikshaTheme(
        branding = state.branding,
        darkTheme = isDarkMode,
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    if (!useNavigationRail && overlay == ActiveOverlay.NONE) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 0.dp,
                            windowInsets = WindowInsets.navigationBars,
                        ) {
                            visibleTabs.forEach { tab ->
                                val selected = tab == currentTab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label,
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelSmall,
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    ),
                                    modifier = Modifier.testTag(tab.tag),
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    if (useNavigationRail && overlay == ActiveOverlay.NONE) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                        ) {
                            visibleTabs.forEach { tab ->
                                val selected = tab == currentTab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label,
                                        )
                                    },
                                    label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                    modifier = Modifier.testTag(tab.tag),
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        AnimatedContent(
                            targetState = overlay,
                            transitionSpec = {
                                if (targetState != ActiveOverlay.NONE) {
                                    (fadeIn(tween(240, easing = FastOutSlowInEasing)) +
                                        slideInVertically(
                                            animationSpec = spring(
                                                dampingRatio = Spring.DampingRatioNoBouncy,
                                                stiffness = Spring.StiffnessMediumLow,
                                            ),
                                            initialOffsetY = { it / 14 },
                                        )).togetherWith(fadeOut(tween(180)))
                                } else {
                                    fadeIn(tween(220)).togetherWith(
                                        fadeOut(tween(180)) +
                                            slideOutVertically(
                                                animationSpec = tween(200),
                                                targetOffsetY = { it / 16 },
                                            )
                                    )
                                }
                            },
                            label = "appleOverlayTransition",
                        ) { activeOverlay ->
                            when (activeOverlay) {
                                ActiveOverlay.COURSE_PLAYER -> {
                                    CoursePlayerScreen(
                                        state = state,
                                        onBack = { overlay = ActiveOverlay.NONE },
                                        onSelectLesson = { viewModel.selectLesson(it) },
                                        onMarkComplete = {
                                            viewModel.syncLessonProgress(
                                                positionSeconds = state.selectedLesson?.lastPositionSeconds ?: 0,
                                                markCompleted = true,
                                            )
                                        },
                                        onEnrollCourse = { course ->
                                            viewModel.startCheckout(course)
                                            overlay = ActiveOverlay.CHECKOUT
                                        },
                                    )
                                }

                                ActiveOverlay.CHECKOUT -> {
                                    CheckoutScreen(
                                        state = state,
                                        onBack = { overlay = ActiveOverlay.NONE },
                                        onApplyCoupon = { viewModel.applyCoupon(it) },
                                        onConfirmCheckout = { viewModel.confirmCheckout() },
                                        onSignInClick = {
                                            overlay = ActiveOverlay.NONE
                                            currentTab = AppTab.ACCOUNT
                                        },
                                        onEnrollmentSuccessOpenCourse = { course ->
                                            viewModel.openCourse(course)
                                            overlay = ActiveOverlay.COURSE_PLAYER
                                        },
                                    )
                                }

                                ActiveOverlay.POLICY_CENTER -> {
                                    PolicyCenterScreen(
                                        state = state,
                                        onBack = { overlay = ActiveOverlay.NONE },
                                        onAcceptPolicies = { viewModel.acceptPolicies() },
                                    )
                                }

                                ActiveOverlay.NONE -> {
                                    AnimatedContent(
                                        targetState = currentTab,
                                        transitionSpec = {
                                            (fadeIn(tween(240, easing = FastOutSlowInEasing)) +
                                                scaleIn(
                                                    initialScale = 0.985f,
                                                    animationSpec = spring(
                                                        dampingRatio = Spring.DampingRatioNoBouncy,
                                                        stiffness = Spring.StiffnessMediumLow,
                                                    ),
                                                )).togetherWith(fadeOut(tween(160)))
                                        },
                                        label = "appleTabTransition",
                                    ) { tab ->
                                        when (tab) {
                                            AppTab.EXPLORE -> CatalogScreen(
                                                state = state,
                                                isDarkMode = isDarkMode,
                                                onToggleDarkMode = { viewModel.setDarkMode(it) },
                                                onOpenPolicies = { overlay = ActiveOverlay.POLICY_CENTER },
                                                onSearchChange = { viewModel.updateSearchQuery(it) },
                                                onSelectCategory = { viewModel.selectCategory(it) },
                                                onRefresh = { viewModel.bootstrap() },
                                                onCourseEnrollClick = { course ->
                                                    viewModel.startCheckout(course)
                                                    overlay = ActiveOverlay.CHECKOUT
                                                },
                                                onCourseOpenPlayer = { course ->
                                                    viewModel.openCourse(course)
                                                    overlay = ActiveOverlay.COURSE_PLAYER
                                                },
                                                onSignInClick = { currentTab = AppTab.ACCOUNT },
                                            )

                                            AppTab.LEARNING -> StudentDashboardScreen(
                                                state = state,
                                                onRefresh = { viewModel.refreshStudentWorkspace() },
                                                onOpenCourse = { course ->
                                                    viewModel.openCourse(course)
                                                    overlay = ActiveOverlay.COURSE_PLAYER
                                                },
                                                onExploreCourses = { currentTab = AppTab.EXPLORE },
                                                onSignInClick = { currentTab = AppTab.ACCOUNT },
                                                onPublishPost = { viewModel.postToCommunity(it) },
                                            )

                                            AppTab.TUTOR -> AiTutorScreen(
                                                state = state,
                                                onSendPrompt = { viewModel.sendTutorPrompt(it) },
                                            )

                                            AppTab.PORTAL -> RolePortalScreen(
                                                state = state,
                                                onRefresh = { viewModel.refreshPortal() },
                                                onFilterLeads = { viewModel.filterCrmLeads(it) },
                                                onUpdateLead = { id, status, notes, date ->
                                                    viewModel.updateLead(id, status, notes, date)
                                                },
                                                onCreateLead = { name, email, phone, course, notes ->
                                                    viewModel.createLead(name, email, phone, course, notes)
                                                },
                                                onUpdateStaffPermissions = { viewModel.updateStaffPermissions(it) },
                                                onSavePlatformSettings = { viewModel.savePlatformSettings(it) },
                                                onScheduleWebinar = { cid, title, url, time ->
                                                    viewModel.scheduleWebinar(cid, title, url, time)
                                                },
                                            )

                                            AppTab.ACCOUNT -> AccountAuthScreen(
                                                state = state,
                                                isDarkMode = isDarkMode,
                                                onToggleDarkMode = { viewModel.setDarkMode(it) },
                                                onOpenPolicies = { overlay = ActiveOverlay.POLICY_CENTER },
                                                onSignIn = { email, pwd ->
                                                    viewModel.signIn(email, pwd)
                                                },
                                                onSignUp = { name, email, pwd, interest ->
                                                    viewModel.signUp(name, email, pwd, interest)
                                                },
                                                onResetPassword = { viewModel.requestPasswordReset(it) },
                                                onUpdateProfile = { name, interest ->
                                                    viewModel.updateProfile(name, interest)
                                                },
                                                onSignOut = { viewModel.signOut() },
                                                onOpenRolePortal = { currentTab = AppTab.PORTAL },
                                                onRetryConfig = { viewModel.bootstrap() },
                                                onMediaPicked = { viewModel.uploadPickedMedia(it) },
                                                onMediaError = { viewModel.reportMediaError(it) },
                                                onDeepLinkTrigger = { viewModel.handleDeepLinkTarget(it) },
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
    }
}
