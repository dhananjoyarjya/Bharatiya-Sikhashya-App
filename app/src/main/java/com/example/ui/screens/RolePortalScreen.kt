package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.config.AppConfig
import com.example.data.model.CrmLead
import com.example.data.model.PlatformSettingsUpdate
import com.example.data.model.StaffPermissions
import com.example.data.model.StaffProfileDto
import com.example.ui.AppUiState
import com.example.ui.components.AppleCard
import com.example.ui.components.AppleEmptyState
import com.example.ui.components.ApplePillBadge
import com.example.ui.components.ApplePrimaryButton
import com.example.ui.components.AppleSecondaryButton
import com.example.ui.components.AppleTextField
import com.example.ui.components.InlineMessageBanner
import com.example.ui.components.StatusPill
import com.example.ui.components.formatInr
import java.net.URLEncoder

private val CRM_STATUSES = listOf("New", "Contacted", "Demo Attended", "Converted", "Lost")

@Composable
fun RolePortalScreen(
    state: AppUiState,
    onRefresh: () -> Unit,
    onFilterLeads: (String) -> Unit,
    onUpdateLead: (String, String, String, String) -> Unit,
    onCreateLead: (String, String, String, String, String) -> Unit,
    onUpdateStaffPermissions: (StaffPermissions) -> Unit,
    onSavePlatformSettings: (PlatformSettingsUpdate) -> Unit,
    onScheduleWebinar: (String, String, String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val user = state.currentUser
    if (user == null || user.role !in setOf("admin", "teacher", "employee")) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(20.dp),
            contentAlignment = Alignment.Center,
        ) {
            AppleEmptyState(
                icon = Icons.Rounded.AdminPanelSettings,
                title = "Staff & Admin Portal",
                subtitle = "Sign in with an Admin, Teacher, or Employee account to manage KPIs, staff permissions, CRM leads, live classes, and white-label settings.",
            )
        }
        return
    }

    when (user.role) {
        "admin" -> AdminPortalContent(
            state = state,
            onRefresh = onRefresh,
            onFilterLeads = onFilterLeads,
            onUpdateLead = onUpdateLead,
            onCreateLead = onCreateLead,
            onUpdateStaffPermissions = onUpdateStaffPermissions,
            onSavePlatformSettings = onSavePlatformSettings,
            modifier = modifier,
        )

        "teacher" -> TeacherPortalContent(
            state = state,
            onRefresh = onRefresh,
            onScheduleWebinar = onScheduleWebinar,
            modifier = modifier,
        )

        else -> EmployeePortalContent(
            state = state,
            onRefresh = onRefresh,
            onFilterLeads = onFilterLeads,
            onUpdateLead = onUpdateLead,
            onCreateLead = onCreateLead,
            modifier = modifier,
        )
    }
}

@Composable
private fun AdminPortalContent(
    state: AppUiState,
    onRefresh: () -> Unit,
    onFilterLeads: (String) -> Unit,
    onUpdateLead: (String, String, String, String) -> Unit,
    onCreateLead: (String, String, String, String, String) -> Unit,
    onUpdateStaffPermissions: (StaffPermissions) -> Unit,
    onSavePlatformSettings: (PlatformSettingsUpdate) -> Unit,
    modifier: Modifier = Modifier,
) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val tabs = listOf("KPIs", "Leads", "Staff", "Settings")

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(text = "Admin Command", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        text = state.branding.brandName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = onRefresh, modifier = Modifier.testTag("admin_refresh_button")) {
                    Icon(imageVector = Icons.Rounded.Refresh, contentDescription = "Refresh admin data")
                }
            }
        }

        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                tabs.forEachIndexed { idx, label ->
                    SegmentedButton(
                        selected = tab == idx,
                        onClick = { tab = idx },
                        shape = SegmentedButtonDefaults.itemShape(index = idx, count = tabs.size),
                        modifier = Modifier.testTag("admin_tab_$idx"),
                    ) {
                        Text(label, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        if (!state.portalError.isNullOrBlank()) {
            item { InlineMessageBanner(message = state.portalError, isError = true) }
        }
        if (!state.portalSuccess.isNullOrBlank()) {
            item { InlineMessageBanner(message = state.portalSuccess, isError = false) }
        }

        if (state.isLoadingPortal) {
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
            return@LazyColumn
        }

        when (tab) {
            // Mirrors app/admin/dashboard/page.tsx (Revenue, Students, Enrollments, New leads)
            0 -> {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            KpiMetricCard(
                                label = "Revenue (₹)",
                                value = formatInr(state.adminStats.revenueInr),
                                modifier = Modifier.weight(1f),
                            )
                            KpiMetricCard(
                                label = "Students",
                                value = state.adminStats.totalStudents.toString(),
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            KpiMetricCard(
                                label = "Enrollments",
                                value = state.adminStats.totalEnrollments.toString(),
                                modifier = Modifier.weight(1f),
                            )
                            KpiMetricCard(
                                label = "New Leads",
                                value = state.adminStats.newLeads.toString(),
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            // Mirrors components/Leads.tsx & app/admin/leads/page.tsx
            1 -> {
                item {
                    LeadsToolbarAndAddCard(
                        filterCourse = state.crmFilterCourse,
                        onFilterLeads = onFilterLeads,
                        onCreateLead = onCreateLead,
                    )
                }
                if (state.crmLeads.isEmpty()) {
                    item {
                        AppleEmptyState(
                            icon = Icons.Rounded.Groups,
                            title = "No CRM leads found",
                            subtitle = "Add a lead above or adjust the course filter.",
                        )
                    }
                } else {
                    items(state.crmLeads, key = { it.id }) { lead ->
                        CrmLeadEditorCard(
                            lead = lead,
                            canViewContacts = true,
                            onSave = onUpdateLead,
                        )
                    }
                }
            }

            // Mirrors app/admin/staff/page.tsx
            2 -> {
                if (state.staffList.isEmpty()) {
                    item {
                        AppleEmptyState(
                            icon = Icons.Rounded.Groups,
                            title = "No teachers or employees yet",
                            subtitle = "Staff accounts with role 'teacher' or 'employee' in Supabase profiles will appear here for permission management.",
                        )
                    }
                } else {
                    items(state.staffList, key = { it.id }) { member ->
                        StaffPermissionsCard(
                            member = member,
                            onSavePermissions = onUpdateStaffPermissions,
                        )
                    }
                }
            }

            // White-Label /admin/settings backed by Supabase platform_settings
            3 -> {
                item {
                    AdminWhiteLabelSettingsCard(
                        state = state,
                        onSave = onSavePlatformSettings,
                    )
                }
            }
        }
    }
}

@Composable
private fun TeacherPortalContent(
    state: AppUiState,
    onRefresh: () -> Unit,
    onScheduleWebinar: (String, String, String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var webinarTitle by rememberSaveable { mutableStateOf("") }
    var webinarUrl by rememberSaveable { mutableStateOf("") }
    var webinarTime by rememberSaveable { mutableStateOf("2026-12-20T18:00:00+05:30") }
    val defaultCourseId = state.teacherCourses.firstOrNull()?.id.orEmpty()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(text = "Teacher Studio", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        text = "Assigned courses & live sessions",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = onRefresh) {
                    Icon(imageVector = Icons.Rounded.Refresh, contentDescription = "Refresh teacher portal")
                }
            }
        }

        if (!state.portalError.isNullOrBlank()) {
            item { InlineMessageBanner(message = state.portalError, isError = true) }
        }
        if (!state.portalSuccess.isNullOrBlank()) {
            item { InlineMessageBanner(message = state.portalSuccess, isError = false) }
        }

        if (state.permissions.canManageLive && defaultCourseId.isNotBlank()) {
            item {
                AppleCard(modifier = Modifier.fillMaxWidth()) {
                    Text(text = "Schedule Live Webinar", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(10.dp))
                    AppleTextField(
                        value = webinarTitle,
                        onValueChange = { webinarTitle = it },
                        label = "Session title",
                        placeholder = "Weekly Doubt Clearing Session",
                    )
                    Spacer(Modifier.height(10.dp))
                    AppleTextField(
                        value = webinarUrl,
                        onValueChange = { webinarUrl = it },
                        label = "Join URL (HTTPS)",
                        placeholder = "https://zoom.us/j/...",
                    )
                    Spacer(Modifier.height(10.dp))
                    AppleTextField(
                        value = webinarTime,
                        onValueChange = { webinarTime = it },
                        label = "Scheduled time (ISO IST)",
                        placeholder = "2026-12-20T18:00:00+05:30",
                    )
                    Spacer(Modifier.height(12.dp))
                    ApplePrimaryButton(
                        text = "Schedule Session",
                        leadingIcon = Icons.Rounded.Videocam,
                        onClick = {
                            onScheduleWebinar(defaultCourseId, webinarTitle, webinarUrl, webinarTime)
                            webinarTitle = ""
                            webinarUrl = ""
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        if (state.teacherCourses.isEmpty()) {
            item {
                AppleEmptyState(
                    icon = Icons.Rounded.School,
                    title = "No courses assigned yet",
                    subtitle = "Courses where your profile is assigned as teacher_id will appear here.",
                )
            }
        } else {
            items(state.teacherCourses, key = { it.id }) { course ->
                AppleCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(text = course.title, style = MaterialTheme.typography.titleMedium)
                        if (!course.levelTag.isNullOrBlank()) {
                            ApplePillBadge(text = course.levelTag)
                        }
                    }
                    val webinars = course.liveWebinars.orEmpty()
                    if (webinars.isEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "No live webinars scheduled.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        Spacer(Modifier.height(10.dp))
                        webinars.forEach { w ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = w.title, style = MaterialTheme.typography.bodyMedium)
                                    Text(
                                        text = w.scheduledAt.orEmpty().replace("T", " ").take(16),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                if (AppConfig.isSafeExternalUrl(w.joinUrl)) {
                                    AppleSecondaryButton(
                                        text = "Join",
                                        onClick = {
                                            runCatching {
                                                context.startActivity(
                                                    Intent(Intent.ACTION_VIEW, Uri.parse(w.joinUrl))
                                                )
                                            }
                                        },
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

@Composable
private fun EmployeePortalContent(
    state: AppUiState,
    onRefresh: () -> Unit,
    onFilterLeads: (String) -> Unit,
    onUpdateLead: (String, String, String, String) -> Unit,
    onCreateLead: (String, String, String, String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(text = "Employee CRM", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        text = "Assigned student inquiries & follow-ups",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = onRefresh) {
                    Icon(imageVector = Icons.Rounded.Refresh, contentDescription = "Refresh leads")
                }
            }
        }

        if (!state.portalError.isNullOrBlank()) {
            item { InlineMessageBanner(message = state.portalError, isError = true) }
        }
        if (!state.portalSuccess.isNullOrBlank()) {
            item { InlineMessageBanner(message = state.portalSuccess, isError = false) }
        }

        if (state.permissions.canManageCrm) {
            item {
                LeadsToolbarAndAddCard(
                    filterCourse = state.crmFilterCourse,
                    onFilterLeads = onFilterLeads,
                    onCreateLead = onCreateLead,
                )
            }
            if (state.crmLeads.isEmpty()) {
                item {
                    AppleEmptyState(
                        icon = Icons.Rounded.Groups,
                        title = "No leads assigned",
                        subtitle = "Unassigned leads or leads assigned to you will show up here.",
                    )
                }
            } else {
                items(state.crmLeads, key = { it.id }) { lead ->
                    CrmLeadEditorCard(
                        lead = lead,
                        canViewContacts = state.permissions.canViewStudentContacts,
                        onSave = onUpdateLead,
                    )
                }
            }
        }
    }
}

@Composable
private fun KpiMetricCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    AppleCard(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
        )
    }
}

@Composable
private fun LeadsToolbarAndAddCard(
    filterCourse: String,
    onFilterLeads: (String) -> Unit,
    onCreateLead: (String, String, String, String, String) -> Unit,
) {
    var showAdd by rememberSaveable { mutableStateOf(false) }
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var course by rememberSaveable { mutableStateOf("") }
    var notes by rememberSaveable { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppleTextField(
                value = filterCourse,
                onValueChange = onFilterLeads,
                placeholder = "Filter by course",
                leadingIcon = Icons.Rounded.FilterList,
                modifier = Modifier.weight(1f),
                testTagName = "crm_filter_input",
            )
            AppleSecondaryButton(
                text = if (showAdd) "Close" else "Add",
                leadingIcon = Icons.Rounded.Add,
                onClick = { showAdd = !showAdd },
                testTagName = "crm_toggle_add_button",
            )
        }

        if (showAdd) {
            AppleCard(modifier = Modifier.fillMaxWidth()) {
                Text(text = "Add CRM Lead", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(10.dp))
                AppleTextField(value = name, onValueChange = { name = it }, label = "Full name", placeholder = "Student name")
                Spacer(Modifier.height(8.dp))
                AppleTextField(value = email, onValueChange = { email = it }, label = "Email", placeholder = "student@email.com")
                Spacer(Modifier.height(8.dp))
                AppleTextField(value = phone, onValueChange = { phone = it }, label = "Phone", placeholder = "+919876543210")
                Spacer(Modifier.height(8.dp))
                AppleTextField(value = course, onValueChange = { course = it }, label = "Interested course", placeholder = "Class 10 Mathematics")
                Spacer(Modifier.height(8.dp))
                AppleTextField(value = notes, onValueChange = { notes = it }, label = "Notes", placeholder = "Call back after 5 PM")
                Spacer(Modifier.height(12.dp))
                ApplePrimaryButton(
                    text = "Save Lead",
                    onClick = {
                        onCreateLead(name, email, phone, course, notes)
                        name = ""; email = ""; phone = ""; course = ""; notes = ""
                        showAdd = false
                    },
                    enabled = name.isNotBlank(),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CrmLeadEditorCard(
    lead: CrmLead,
    canViewContacts: Boolean,
    onSave: (String, String, String, String) -> Unit,
) {
    val context = LocalContext.current
    var status by remember(lead.id, lead.status) { mutableStateOf(lead.status) }
    var notes by remember(lead.id, lead.notes) { mutableStateOf(lead.notes.orEmpty()) }
    var followUp by remember(lead.id, lead.followUpDate) { mutableStateOf(lead.followUpDate.orEmpty()) }

    AppleCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = lead.fullName?.takeIf { it.isNotBlank() } ?: "Unnamed Lead",
                    style = MaterialTheme.typography.titleMedium,
                )
                if (!lead.interestedCourse.isNullOrBlank()) {
                    Text(
                        text = lead.interestedCourse,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            StatusPill(status = status)
        }

        Spacer(Modifier.height(10.dp))

        if (canViewContacts && !lead.phone.isNullOrBlank()) {
            AppleSecondaryButton(
                text = "WhatsApp ${lead.phone}",
                leadingIcon = Icons.AutoMirrored.Rounded.Chat,
                onClick = {
                    val digits = lead.phone.replace(Regex("[^0-9]"), "")
                    val msg = URLEncoder.encode(
                        "Hi ${lead.fullName.orEmpty()}, following up on ${lead.interestedCourse.orEmpty()}.",
                        "UTF-8",
                    )
                    val waUrl = "https://wa.me/$digits?text=$msg"
                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(waUrl))) }
                },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(10.dp))
        } else if (!canViewContacts) {
            Text(
                text = "Contact masked (requires can_view_student_contacts)",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            CRM_STATUSES.forEach { s ->
                FilterChip(
                    selected = status == s,
                    onClick = { status = s },
                    label = { Text(s, style = MaterialTheme.typography.labelSmall) },
                    shape = RoundedCornerShape(999.dp),
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        AppleTextField(
            value = notes,
            onValueChange = { notes = it },
            label = "Notes",
            placeholder = "Follow-up notes",
        )
        Spacer(Modifier.height(8.dp))
        AppleTextField(
            value = followUp,
            onValueChange = { followUp = it },
            label = "Follow-up date (YYYY-MM-DD)",
            placeholder = "2026-12-20",
        )
        Spacer(Modifier.height(12.dp))
        ApplePrimaryButton(
            text = "Save Lead Changes",
            leadingIcon = Icons.Rounded.Save,
            useSecondaryInk = true,
            onClick = { onSave(lead.id, status, notes, followUp) },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun StaffPermissionsCard(
    member: StaffProfileDto,
    onSavePermissions: (StaffPermissions) -> Unit,
) {
    val existing = member.staffPermissions?.firstOrNull() ?: StaffPermissions(userId = member.id)
    var perms by remember(member.id, existing) { mutableStateOf(existing.copy(userId = member.id)) }

    AppleCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = member.fullName?.takeIf { it.isNotBlank() } ?: member.email.orEmpty(),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = member.email.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            ApplePillBadge(text = member.role.replaceFirstChar { it.uppercase() })
        }

        Spacer(Modifier.height(10.dp))
        PermissionCheckRow("Upload courses", perms.canUploadCourses) { perms = perms.copy(canUploadCourses = it) }
        PermissionCheckRow("Manage live webinars", perms.canManageLive) { perms = perms.copy(canManageLive = it) }
        PermissionCheckRow("View student contacts", perms.canViewStudentContacts) { perms = perms.copy(canViewStudentContacts = it) }
        PermissionCheckRow("Manage CRM leads", perms.canManageCrm) { perms = perms.copy(canManageCrm = it) }
        PermissionCheckRow("Issue refunds", perms.canIssueRefunds) { perms = perms.copy(canIssueRefunds = it) }
        PermissionCheckRow("Edit blog & pages", perms.canEditBlogPages) { perms = perms.copy(canEditBlogPages = it) }
        PermissionCheckRow("Manage store", perms.canManageStore) { perms = perms.copy(canManageStore = it) }

        Spacer(Modifier.height(10.dp))
        AppleSecondaryButton(
            text = "Save permissions",
            leadingIcon = Icons.Rounded.Save,
            onClick = { onSavePermissions(perms) },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun PermissionCheckRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun AdminWhiteLabelSettingsCard(
    state: AppUiState,
    onSave: (PlatformSettingsUpdate) -> Unit,
) {
    val current = state.platformSettings
    var brandName by remember(current) { mutableStateOf(current.brandName) }
    var tagline by remember(current) { mutableStateOf(current.tagline.orEmpty()) }
    var logoUrl by remember(current) { mutableStateOf(current.logoUrl.orEmpty()) }
    var primaryColor by remember(current) { mutableStateOf(current.primaryColor ?: "#FF6B00") }
    var secondaryColor by remember(current) { mutableStateOf(current.secondaryColor ?: "#0F172A") }
    var bunnyLibraryId by remember(current) { mutableStateOf(current.bunnyLibraryId.orEmpty()) }
    var bunnyCdnHost by remember(current) { mutableStateOf(current.bunnyCdnHostname.orEmpty()) }
    var razorpayKeyId by remember(current) { mutableStateOf(current.razorpayKeyId.orEmpty()) }
    var whatsappTemplate by remember(current) { mutableStateOf(current.whatsappTemplate ?: "otp_code") }

    AppleCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Palette,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = "White-Label & Platform Settings",
                style = MaterialTheme.typography.titleMedium,
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Updates Supabase platform_settings directly. Server-only secrets remain strictly on your backend environment.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(14.dp))
        AppleTextField(value = brandName, onValueChange = { brandName = it }, label = "Brand name", placeholder = "Bharatiya Shiksha")
        Spacer(Modifier.height(10.dp))
        AppleTextField(value = tagline, onValueChange = { tagline = it }, label = "Tagline", placeholder = "Modern Indian Learning")
        Spacer(Modifier.height(10.dp))
        AppleTextField(value = logoUrl, onValueChange = { logoUrl = it }, label = "Logo URL (HTTPS)", placeholder = "https://...")
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AppleTextField(
                value = primaryColor,
                onValueChange = { primaryColor = it },
                label = "Primary hex",
                placeholder = "#FF6B00",
                modifier = Modifier.weight(1f),
            )
            AppleTextField(
                value = secondaryColor,
                onValueChange = { secondaryColor = it },
                label = "Secondary hex",
                placeholder = "#0F172A",
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(10.dp))
        AppleTextField(value = bunnyLibraryId, onValueChange = { bunnyLibraryId = it }, label = "Bunny Library ID", placeholder = "841876")
        Spacer(Modifier.height(10.dp))
        AppleTextField(value = bunnyCdnHost, onValueChange = { bunnyCdnHost = it }, label = "Bunny CDN Hostname", placeholder = "vz-....b-cdn.net")
        Spacer(Modifier.height(10.dp))
        AppleTextField(value = razorpayKeyId, onValueChange = { razorpayKeyId = it }, label = "Razorpay Public Key ID", placeholder = "rzp_test_...")
        Spacer(Modifier.height(10.dp))
        AppleTextField(value = whatsappTemplate, onValueChange = { whatsappTemplate = it }, label = "WhatsApp Template", placeholder = "otp_code")

        Spacer(Modifier.height(16.dp))
        ApplePrimaryButton(
            text = "Save Platform Settings",
            leadingIcon = Icons.Rounded.Save,
            onClick = {
                onSave(
                    PlatformSettingsUpdate(
                        brandName = brandName.trim().ifBlank { "Bharatiya Shiksha" },
                        tagline = tagline.trim().ifBlank { null },
                        logoUrl = logoUrl.trim().ifBlank { null },
                        primaryColor = primaryColor.trim().ifBlank { "#FF6B00" },
                        secondaryColor = secondaryColor.trim().ifBlank { "#0F172A" },
                        bunnyLibraryId = bunnyLibraryId.trim().ifBlank { null },
                        bunnyCdnHostname = bunnyCdnHost.trim().ifBlank { null },
                        razorpayKeyId = razorpayKeyId.trim().ifBlank { null },
                        whatsappTemplate = whatsappTemplate.trim().ifBlank { null },
                    )
                )
            },
            modifier = Modifier.fillMaxWidth(),
            testTagName = "save_platform_settings_button",
        )
    }
}
