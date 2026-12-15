package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.platform.DeepLinkTarget
import com.example.platform.PickedMediaPayload
import com.example.ui.AppUiState
import com.example.ui.components.AppleCard
import com.example.ui.components.AppleDarkModeToggle
import com.example.ui.components.ApplePillBadge
import com.example.ui.components.ApplePrimaryButton
import com.example.ui.components.AppleSecondaryButton
import com.example.ui.components.AppleTextField
import com.example.ui.components.InlineMessageBanner
import com.example.ui.components.MobileCapabilitiesCard
import com.example.ui.components.SupabaseConfigBanner

@Composable
fun AccountAuthScreen(
    state: AppUiState,
    isDarkMode: Boolean,
    onToggleDarkMode: (Boolean) -> Unit,
    onOpenPolicies: () -> Unit,
    onSignIn: (String, String) -> Unit,
    onSignUp: (String, String, String, String) -> Unit,
    onResetPassword: (String) -> Unit,
    onUpdateProfile: (String, String) -> Unit,
    onSignOut: () -> Unit,
    onOpenRolePortal: () -> Unit,
    onRetryConfig: () -> Unit,
    onMediaPicked: (PickedMediaPayload) -> Unit,
    onMediaError: (String) -> Unit,
    onDeepLinkTrigger: (DeepLinkTarget) -> Unit,
    modifier: Modifier = Modifier,
) {
    val user = state.currentUser

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (!state.isSupabaseConfigured) {
            item {
                Box(modifier = Modifier.widthIn(max = 520.dp)) {
                    SupabaseConfigBanner(onRetry = onRetryConfig)
                }
            }
        }

        if (user == null) {
            item {
                AuthFormCard(
                    state = state,
                    onSignIn = onSignIn,
                    onSignUp = onSignUp,
                    onResetPassword = onResetPassword,
                    onOpenPolicies = onOpenPolicies,
                    modifier = Modifier.widthIn(max = 520.dp),
                )
            }
        } else {
            item {
                SignedInProfileCard(
                    state = state,
                    onUpdateProfile = onUpdateProfile,
                    onSignOut = onSignOut,
                    onOpenRolePortal = onOpenRolePortal,
                    modifier = Modifier.widthIn(max = 520.dp),
                )
            }
        }

        // Apple White + Black Animated Dark Mode Card
        item {
            AppleCard(modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (isDarkMode) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                            contentDescription = "Theme mode",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(21.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Appearance",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = if (isDarkMode) "Pure Black Dark Mode is On" else "Pure White Light Mode is On",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    AppleDarkModeToggle(
                        isDarkMode = isDarkMode,
                        onToggle = onToggleDarkMode,
                        testTagName = "account_dark_mode_toggle",
                    )
                }
            }
        }

        // Google Play Policy & Government of India Legal Center Card (always accessible)
        item {
            AppleCard(
                onClick = onOpenPolicies,
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .testTag("account_policy_center_card"),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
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
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = "Google Play and Government policies",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(21.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Google Play & Govt. Policies",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = "Privacy, Data Safety, DPDP Act 2023, IT Rules 2021, Refunds & Account Deletion",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = "Open policies",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ApplePillBadge(
                        text = if (state.policyAcceptedAt != null) "Acknowledged" else "Review Required",
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.primary,
                    )
                    ApplePillBadge(text = "DPDP 2023")
                    ApplePillBadge(text = "IT Rules 2021")
                }
            }
        }

        item {
            MobileCapabilitiesCard(
                state = state,
                onMediaPicked = onMediaPicked,
                onMediaError = onMediaError,
                onDeepLinkTrigger = onDeepLinkTrigger,
                modifier = Modifier.widthIn(max = 520.dp),
            )
        }
    }
}

@Composable
private fun AuthFormCard(
    state: AppUiState,
    onSignIn: (String, String) -> Unit,
    onSignUp: (String, String, String, String) -> Unit,
    onResetPassword: (String) -> Unit,
    onOpenPolicies: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var mode by rememberSaveable { mutableIntStateOf(0) } // 0 = Sign in, 1 = Create Account
    var fullName by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var interestedCourse by rememberSaveable { mutableStateOf("") }

    AppleCard(modifier = modifier.fillMaxWidth()) {
        Text(
            text = if (mode == 0) "Sign in to ${state.branding.brandName}" else "Create your account",
            style = MaterialTheme.typography.headlineSmall,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Authenticated directly against your Supabase PostgreSQL LMS.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(14.dp))

        val modes = listOf("Sign in", "Sign up")
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            modes.forEachIndexed { idx, label ->
                SegmentedButton(
                    selected = mode == idx,
                    onClick = { mode = idx },
                    shape = SegmentedButtonDefaults.itemShape(index = idx, count = modes.size),
                    modifier = Modifier.testTag("auth_mode_$idx"),
                ) {
                    Text(label, style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        if (mode == 1) {
            AppleTextField(
                value = fullName,
                onValueChange = { fullName = it },
                label = "Full name",
                placeholder = "Aarav Sharma",
                leadingIcon = Icons.Rounded.Person,
                testTagName = "signup_fullname_input",
            )
            Spacer(Modifier.height(12.dp))
        }

        AppleTextField(
            value = email,
            onValueChange = { email = it },
            label = "Email",
            placeholder = "student@bharatiyashiksha.in",
            leadingIcon = Icons.Rounded.Email,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            testTagName = "auth_email_input",
        )
        Spacer(Modifier.height(12.dp))

        AppleTextField(
            value = password,
            onValueChange = { password = it },
            label = "Password",
            placeholder = "Enter password",
            leadingIcon = Icons.Rounded.Lock,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            testTagName = "auth_password_input",
        )

        if (mode == 1) {
            Spacer(Modifier.height(12.dp))
            AppleTextField(
                value = interestedCourse,
                onValueChange = { interestedCourse = it },
                label = "Interested course (optional)",
                placeholder = "e.g., Class 10 Mathematics",
                leadingIcon = Icons.Rounded.Book,
                testTagName = "signup_interest_input",
            )
        }

        if (!state.authError.isNullOrBlank()) {
            Spacer(Modifier.height(12.dp))
            InlineMessageBanner(message = state.authError, isError = true)
        }
        if (!state.authInfo.isNullOrBlank()) {
            Spacer(Modifier.height(12.dp))
            InlineMessageBanner(message = state.authInfo, isError = false)
        }

        Spacer(Modifier.height(16.dp))

        ApplePrimaryButton(
            text = if (mode == 0) "Sign in" else "Create Account",
            loading = state.isAuthBusy,
            useSecondaryInk = true,
            onClick = {
                if (mode == 0) onSignIn(email, password)
                else onSignUp(fullName, email, password, interestedCourse)
            },
            modifier = Modifier.fillMaxWidth(),
            testTagName = "auth_submit_button",
        )

        if (mode == 0) {
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
            ) {
                TextButton(
                    onClick = { onResetPassword(email) },
                    modifier = Modifier.testTag("forgot_password_button"),
                ) {
                    Text(
                        text = "Forgot password? Send recovery link",
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }
        } else {
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
            ) {
                TextButton(
                    onClick = onOpenPolicies,
                    modifier = Modifier.testTag("signup_policies_link"),
                ) {
                    Text(
                        text = "By signing up, review Google Play & Govt. Policies",
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }
        }
    }
}

@Composable
private fun SignedInProfileCard(
    state: AppUiState,
    onUpdateProfile: (String, String) -> Unit,
    onSignOut: () -> Unit,
    onOpenRolePortal: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val user = state.currentUser ?: return
    var fullName by rememberSaveable(user.id) { mutableStateOf(user.fullName.orEmpty()) }
    var interestedCourse by rememberSaveable(user.id) { mutableStateOf(user.interestedCourse.orEmpty()) }

    LaunchedEffect(user.fullName, user.interestedCourse) {
        fullName = user.fullName.orEmpty()
        interestedCourse = user.interestedCourse.orEmpty()
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        AppleCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.secondary),
                    contentAlignment = Alignment.Center,
                ) {
                    val initials = (user.fullName ?: user.email ?: "B")
                        .trim()
                        .take(1)
                        .uppercase()
                    Text(
                        text = initials,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSecondary,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = user.fullName?.takeIf { it.isNotBlank() } ?: "Learner",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = user.email.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(6.dp))
                    ApplePillBadge(
                        text = "Role: ${user.role.replaceFirstChar { it.uppercase() }}",
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            if (user.role in setOf("admin", "teacher", "employee")) {
                Spacer(Modifier.height(16.dp))
                ApplePrimaryButton(
                    text = "Open ${user.role.replaceFirstChar { it.uppercase() }} Portal",
                    leadingIcon = Icons.Rounded.AdminPanelSettings,
                    onClick = onOpenRolePortal,
                    modifier = Modifier.fillMaxWidth(),
                    testTagName = "open_role_portal_button",
                )
            }
        }

        AppleCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Profile Settings",
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(Modifier.height(12.dp))
            AppleTextField(
                value = fullName,
                onValueChange = { fullName = it },
                label = "Full name",
                placeholder = "Your full name",
                leadingIcon = Icons.Rounded.Person,
                testTagName = "profile_fullname_input",
            )
            Spacer(Modifier.height(12.dp))
            AppleTextField(
                value = interestedCourse,
                onValueChange = { interestedCourse = it },
                label = "Interested course",
                placeholder = "e.g., Spoken English",
                leadingIcon = Icons.Rounded.Book,
                testTagName = "profile_interest_input",
            )

            if (!state.authError.isNullOrBlank()) {
                Spacer(Modifier.height(12.dp))
                InlineMessageBanner(message = state.authError, isError = true)
            }
            if (!state.authInfo.isNullOrBlank()) {
                Spacer(Modifier.height(12.dp))
                InlineMessageBanner(message = state.authInfo, isError = false)
            }

            Spacer(Modifier.height(14.dp))
            ApplePrimaryButton(
                text = "Save Profile",
                leadingIcon = Icons.Rounded.Save,
                loading = state.isAuthBusy,
                onClick = { onUpdateProfile(fullName, interestedCourse) },
                modifier = Modifier.fillMaxWidth(),
                testTagName = "save_profile_button",
            )
        }

        AppleSecondaryButton(
            text = "Sign out",
            leadingIcon = Icons.AutoMirrored.Rounded.Logout,
            onClick = onSignOut,
            modifier = Modifier.fillMaxWidth(),
            testTagName = "sign_out_button",
        )
    }
}
