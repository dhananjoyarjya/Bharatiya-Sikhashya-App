package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.AppUiState
import com.example.ui.components.AppleCard
import com.example.ui.components.ApplePillBadge
import com.example.ui.components.ApplePrimaryButton
import com.example.ui.components.AppleSecondaryButton
import com.example.ui.components.InlineMessageBanner

private enum class PolicyFilter(val label: String) {
    ALL("All Policies"),
    GOOGLE_PLAY("Google Play"),
    GOVT_INDIA("Govt. of India"),
    TERMS("Terms & Data"),
}

private data class PolicyDocument(
    val id: String,
    val category: PolicyFilter,
    val badge: String,
    val title: String,
    val summary: String,
    val icon: ImageVector,
    val clauses: List<Pair<String, String>>,
)

@Composable
fun PolicyCenterScreen(
    state: AppUiState,
    onBack: () -> Unit,
    onAcceptPolicies: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val brandName = state.branding.brandName.ifBlank { "Bharatiya Shiksha" }
    val userEmail = state.currentUser?.email ?: "Not signed in"

    var selectedFilter by rememberSaveable { mutableStateOf(PolicyFilter.ALL) }
    var expandedId by rememberSaveable { mutableStateOf("play_privacy") }
    var showDeletionDialog by rememberSaveable { mutableStateOf(false) }
    var actionNotice by rememberSaveable { mutableStateOf<String?>(null) }

    val documents = remember(brandName) {
        listOf(
            PolicyDocument(
                id = "play_privacy",
                category = PolicyFilter.GOOGLE_PLAY,
                badge = "Google Play Policy",
                title = "Privacy & Data Safety Policy",
                summary = "How $brandName collects, encrypts, and minimizes learner data in compliance with Google Play Developer Program Policies.",
                icon = Icons.Rounded.PrivacyTip,
                clauses = listOf(
                    "Data Collected" to "Only account credentials (name, email), course enrollments, lesson watch progress, and media you explicitly choose to upload.",
                    "Zero Broad Storage Permissions" to "This app uses the zero-permission Android Photo Picker and Storage Access Framework (SAF). It never requests broad external storage or media gallery read permissions.",
                    "Encryption & Security" to "All authentication tokens, course data, and uploads are encrypted in transit over HTTPS/TLS to Supabase.",
                    "No Ad Tracking or Dynamic Code" to "No third-party behavioral ad SDKs are bundled, and no external executable code (.dex/.jar/.so) is ever downloaded or executed at runtime.",
                    "Student & Family Safety" to "Learning spaces and community posts are moderated for respectful educational conduct with no deceptive dark patterns.",
                ),
            ),
            PolicyDocument(
                id = "play_payments",
                category = PolicyFilter.GOOGLE_PLAY,
                badge = "Google Play Policy",
                title = "Payments, Refunds & Account Deletion",
                summary = "Transparent INR course pricing, refund window, and permanent account & data deletion rights.",
                icon = Icons.Rounded.Payments,
                clauses = listOf(
                    "Transparent Pricing" to "All course fees, applicable coupon discounts, and taxes are shown clearly in INR before enrollment confirmation.",
                    "Refund & Cancellation Policy" to "Refund requests for eligible digital courses may be submitted within 7 days of purchase via the Grievance Officer, subject to minimal lesson consumption.",
                    "Account & Data Deletion Right" to "Per Google Play Account Deletion Policy, you may request permanent deletion of your profile, enrollments, and uploaded files at any time using the button below.",
                    "Statutory Retention" to "Invoice and tax records required under Indian GST/accounting laws may be retained securely only for the legally mandated period.",
                ),
            ),
            PolicyDocument(
                id = "govt_dpdp",
                category = PolicyFilter.GOVT_INDIA,
                badge = "Government of India",
                title = "DPDP Act, 2023 (Data Protection)",
                summary = "Your statutory rights as a Data Principal under the Digital Personal Data Protection Act, 2023 (India).",
                icon = Icons.Rounded.AccountBalance,
                clauses = listOf(
                    "Informed Consent & Purpose Limitation" to "Personal data is processed strictly for delivering courses, tracking learning progress, issuing certificates, and providing learner support.",
                    "Right to Access & Correction" to "You can review and update your profile name and course preferences directly in the Account tab at any time.",
                    "Right to Erasure & Withdrawal of Consent" to "You may withdraw consent or request full erasure of your personal data via our Data Protection & Grievance desk.",
                    "Protection of Minors" to "Learners under 18 years of age must use the platform with verifiable parental or guardian consent; no behavioral tracking or targeted ads are served to minors.",
                ),
            ),
            PolicyDocument(
                id = "govt_it_rules",
                category = PolicyFilter.GOVT_INDIA,
                badge = "Government of India",
                title = "IT Rules, 2021 & Grievance Officer",
                summary = "Mandatory disclosures under Information Technology (Intermediary Guidelines & Digital Media Ethics Code) Rules, 2021.",
                icon = Icons.Rounded.VerifiedUser,
                clauses = listOf(
                    "Grievance Redressal Mechanism" to "In accordance with the IT Act, 2000 and IT Rules, 2021, learner complaints regarding content, privacy, or billing are handled by our designated Grievance Officer.",
                    "Statutory Response SLA" to "All grievances are acknowledged within 24 hours and resolved within 15 days from the date of receipt.",
                    "Consumer Protection (E-Commerce) Rules, 2020" to "Course descriptions, instructor attribution, duration, pricing, and cancellation terms are presented honestly without hidden fees.",
                    "NEP 2020 Digital Learning Alignment" to "Curriculum delivery promotes equitable, accessible, and transparent digital education across Indian devices.",
                ),
            ),
            PolicyDocument(
                id = "terms_drm",
                category = PolicyFilter.TERMS,
                badge = "Terms & Anti-Piracy",
                title = "Terms of Service & Copyright Act, 1957",
                summary = "DRM content licensing, screen-recording prevention, and community standards.",
                icon = Icons.Rounded.Gavel,
                clauses = listOf(
                    "Personal Learning License" to "Enrolled videos, PDF notes, and live webinar links are licensed strictly for individual non-commercial study.",
                    "Indian Copyright Act, 1957 & Anti-Piracy" to "Recording, redistributing, or sharing copyrighted course streams is prohibited. Lessons use floating watermarks and Android FLAG_SECURE protection.",
                    "Community Code of Conduct" to "Harassment, spam, impersonation, or unlawful uploads in peer community feeds or live chats may result in account suspension.",
                    "Jurisdiction" to "These terms are governed by the laws of India, with disputes subject to competent courts in India.",
                ),
            ),
        )
    }

    val visibleDocs = remember(selectedFilter, documents) {
        if (selectedFilter == PolicyFilter.ALL) documents
        else documents.filter { it.category == selectedFilter }
    }

    fun launchSupportEmail(subject: String, body: String, fallbackNotice: String) {
        val mailUri = Uri.parse(
            "mailto:grievance@bharatiyashiksha.in" +
                "?subject=${Uri.encode(subject)}" +
                "&body=${Uri.encode(body)}"
        )
        val intent = Intent(Intent.ACTION_SENDTO, mailUri)
        val launched = runCatching { context.startActivity(intent) }.isSuccess
        actionNotice = if (launched) {
            "Opened your email app with a pre-filled request to grievance@bharatiyashiksha.in."
        } else {
            fallbackNotice
        }
    }

    if (showDeletionDialog) {
        AlertDialog(
            onDismissRequest = { showDeletionDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.DeleteForever,
                    contentDescription = "Account deletion",
                    tint = MaterialTheme.colorScheme.error,
                )
            },
            title = {
                Text(
                    text = "Request Account & Data Deletion",
                    style = MaterialTheme.typography.titleLarge,
                )
            },
            text = {
                Text(
                    text = "Under Google Play Policy and India's DPDP Act 2023, you can permanently delete your $brandName profile, progress, and uploaded files. Confirm to open a verified deletion request for $userEmail.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeletionDialog = false
                        launchSupportEmail(
                            subject = "Account & Data Deletion Request — $brandName",
                            body = "Please permanently delete my account and associated personal data.\nAccount Email: $userEmail\nPlatform: Android App",
                            fallbackNotice = "Email grievance@bharatiyashiksha.in from $userEmail with subject 'Account & Data Deletion Request' to complete deletion within 7 business days.",
                        )
                    },
                    modifier = Modifier.testTag("confirm_account_deletion_button"),
                ) {
                    Text(
                        text = "Send Request",
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeletionDialog = false }) {
                    Text("Cancel")
                }
            },
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Top Header Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("policy_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onBackground,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Google Play & Govt. Policies",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "Privacy, DPDP Act 2023, IT Rules 2021 & Terms",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Compliance Overview Banner Card
        item {
            AppleCard(modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = "Compliance shield",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "$brandName Trust & Compliance",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = "Effective: 2026 • Last updated for Google Play & Govt. of India regulations",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ApplePillBadge(
                        text = "Google Play Safe",
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.primary,
                    )
                    ApplePillBadge(text = "DPDP Act 2023")
                    ApplePillBadge(text = "IT Rules 2021")
                }

                Spacer(Modifier.height(14.dp))
                if (state.policyAcceptedAt != null) {
                    InlineMessageBanner(
                        message = "Acknowledged on ${state.policyAcceptedAt}",
                        isError = false,
                    )
                } else {
                    ApplePrimaryButton(
                        text = "Acknowledge & Accept Policies",
                        leadingIcon = Icons.Rounded.CheckCircle,
                        onClick = onAcceptPolicies,
                        modifier = Modifier.fillMaxWidth(),
                        testTagName = "accept_policies_button",
                    )
                }
            }
        }

        if (!actionNotice.isNullOrBlank()) {
            item {
                Box(modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth()) {
                    InlineMessageBanner(message = actionNotice!!, isError = false)
                }
            }
        }

        // Filter Chips
        item {
            LazyRow(
                modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(PolicyFilter.entries) { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter.label) },
                        shape = RoundedCornerShape(999.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondary,
                            selectedLabelColor = MaterialTheme.colorScheme.onSecondary,
                        ),
                        modifier = Modifier.testTag("policy_filter_${filter.name.lowercase()}"),
                    )
                }
            }
        }

        // Expandable Apple-HIG Policy Cards
        items(visibleDocs, key = { it.id }) { doc ->
            val isExpanded = expandedId == doc.id
            PolicyAccordionCard(
                document = doc,
                expanded = isExpanded,
                onToggle = { expandedId = if (isExpanded) "" else doc.id },
                modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
            )
        }

        // Grievance Officer & Account Deletion Action Card (Mandatory Play + IT Rules 2021)
        item {
            AppleCard(modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Security,
                        contentDescription = "Grievance officer",
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "Grievance Officer & Data Rights",
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Grievance & Data Protection Desk — $brandName\nEmail: grievance@bharatiyashiksha.in\nHours: Mon–Sat, 10:00 AM – 6:00 PM IST\nSLA: 24-hour acknowledgement • 15-day resolution",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(14.dp))
                AppleSecondaryButton(
                    text = "Contact Grievance Officer",
                    leadingIcon = Icons.Rounded.MailOutline,
                    onClick = {
                        launchSupportEmail(
                            subject = "Grievance / Policy Inquiry — $brandName",
                            body = "Account Email: $userEmail\nDescribe your concern or privacy inquiry below:\n\n",
                            fallbackNotice = "Please write to grievance@bharatiyashiksha.in (24h acknowledgement under IT Rules 2021).",
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTagName = "contact_grievance_button",
                )
                Spacer(Modifier.height(10.dp))
                AppleSecondaryButton(
                    text = "Request Account & Data Deletion",
                    leadingIcon = Icons.Rounded.DeleteForever,
                    onClick = { showDeletionDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    testTagName = "open_account_deletion_button",
                )
            }
        }
    }
}

@Composable
private fun PolicyAccordionCard(
    document: PolicyDocument,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "policyChevronRotation",
    )

    AppleCard(
        modifier = modifier
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                )
            )
            .testTag("policy_card_${document.id}"),
        contentPadding = PaddingValues(0.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggle)
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = document.icon,
                    contentDescription = document.title,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                ApplePillBadge(text = document.badge)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = document.title,
                    style = MaterialTheme.typography.titleMedium,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = document.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(
                imageVector = Icons.Rounded.ExpandMore,
                contentDescription = if (expanded) "Collapse" else "Expand",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .size(24.dp)
                    .rotate(chevronRotation),
            )
        }

        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 18.dp, bottom = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                document.clauses.forEach { (heading, detail) ->
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = heading,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = detail,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
