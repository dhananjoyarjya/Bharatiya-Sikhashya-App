package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.config.AppConfig
import com.example.data.local.SessionStore
import com.example.data.model.AdminDashboardStats
import com.example.data.model.CheckoutQuote
import com.example.data.model.CommunityPost
import com.example.data.model.Course
import com.example.data.model.CourseCategory
import com.example.data.model.CrmLead
import com.example.data.model.CrmLeadInsertRequest
import com.example.data.model.Enrollment
import com.example.data.model.LessonWithAccess
import com.example.data.model.LiveWebinar
import com.example.data.model.LiveWebinarInsertRequest
import com.example.data.model.PlatformSettings
import com.example.data.model.PlatformSettingsUpdate
import com.example.data.model.PublicBranding
import com.example.data.model.StaffPermissions
import com.example.data.model.StaffProfileDto
import com.example.data.model.TutorMessage
import com.example.data.model.UserProfile
import com.example.data.remote.SupabaseClientFactory
import com.example.data.repository.AiTutorRepository
import com.example.data.repository.BharatiyaRepository
import com.example.data.repository.PlaceholderAiTutorRepository
import com.example.data.repository.RepoResult
import com.example.platform.DeepLinkRouter
import com.example.platform.DeepLinkTarget
import com.example.platform.PickedMediaPayload
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class AppUiState(
    val isSupabaseConfigured: Boolean = AppConfig.isSupabaseConfigured,
    val branding: PublicBranding = PublicBranding(),
    val platformSettings: PlatformSettings = PlatformSettings(),
    val isLoadingCatalog: Boolean = false,
    val catalogError: String? = null,
    val categories: List<CourseCategory> = emptyList(),
    val selectedCategoryId: String? = null,
    val searchQuery: String = "",
    val courses: List<Course> = emptyList(),

    // Session & Profile
    val isRestoringSession: Boolean = true,
    val isAuthBusy: Boolean = false,
    val authError: String? = null,
    val authInfo: String? = null,
    val currentUser: UserProfile? = null,
    val permissions: StaffPermissions = StaffPermissions(),

    // Student Learning
    val isLoadingStudent: Boolean = false,
    val enrollments: List<Enrollment> = emptyList(),
    val webinars: List<LiveWebinar> = emptyList(),
    val communityPosts: List<CommunityPost> = emptyList(),
    val studentBanner: String? = null,

    // Course Player
    val activeCourse: Course? = null,
    val isLoadingLessons: Boolean = false,
    val lessons: List<LessonWithAccess> = emptyList(),
    val selectedLesson: LessonWithAccess? = null,
    val videoEmbedUrl: String? = null,
    val videoError: String? = null,
    val playerNotice: String? = null,

    // Checkout
    val checkoutQuote: CheckoutQuote? = null,
    val isCheckoutBusy: Boolean = false,
    val checkoutMessage: String? = null,
    val checkoutSuccessCourseId: String? = null,

    // AI Tutor
    val isLiveAiEnabled: Boolean = false,
    val isTutorThinking: Boolean = false,
    val tutorMessages: List<TutorMessage> = emptyList(),

    // Admin, Teacher & Employee Portals
    val isLoadingPortal: Boolean = false,
    val portalError: String? = null,
    val portalSuccess: String? = null,
    val adminStats: AdminDashboardStats = AdminDashboardStats(),
    val staffList: List<StaffProfileDto> = emptyList(),
    val crmLeads: List<CrmLead> = emptyList(),
    val crmFilterCourse: String = "",
    val teacherCourses: List<Course> = emptyList(),

    // Native Mobile Features (Deep Links, Camera/File Upload, Notifications)
    val pendingDeepLink: DeepLinkTarget? = null,
    val isUploadingMedia: Boolean = false,
    val lastPickedMediaUri: Uri? = null,
    val mediaUploadMessage: String? = null,
    val mediaUploadIsError: Boolean = false,

    // Appearance (Apple White + Black Dark Mode) & Legal Policy Consent
    val isDarkModeOverride: Boolean? = null,
    val policyAcceptedAt: String? = null,
)

class BharatiyaViewModel(application: Application) : AndroidViewModel(application) {
    private val sessionStore = SessionStore(application.applicationContext)
    private val api = SupabaseClientFactory.create(sessionStore)
    private val repository = BharatiyaRepository(api, sessionStore)
    private val aiTutorRepository: AiTutorRepository = PlaceholderAiTutorRepository()

    private val _uiState = MutableStateFlow(
        AppUiState(
            isSupabaseConfigured = AppConfig.isSupabaseConfigured,
            isLiveAiEnabled = aiTutorRepository.isLiveAiEnabled,
            tutorMessages = listOf(
                TutorMessage(
                    id = "welcome",
                    isFromStudent = false,
                    text = "Namaste! I am your Bharatiya Shiksha Study Tutor. Ask for a study schedule, chapter revision tips, or practice questions.",
                    timestampLabel = formatTimeNow(),
                )
            ),
        )
    )
    val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            sessionStore.darkModeFlow.collect { pref ->
                _uiState.update { it.copy(isDarkModeOverride = pref) }
            }
        }
        viewModelScope.launch {
            sessionStore.policyAcceptedAtFlow.collect { acceptedAt ->
                _uiState.update { it.copy(policyAcceptedAt = acceptedAt) }
            }
        }
        bootstrap()
    }

    fun setDarkMode(enabled: Boolean) {
        _uiState.update { it.copy(isDarkModeOverride = enabled) }
        viewModelScope.launch {
            sessionStore.setDarkMode(enabled)
        }
    }

    fun acceptPolicies() {
        val stamp = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale("en", "IN")).format(Date())
        _uiState.update { it.copy(policyAcceptedAt = stamp) }
        viewModelScope.launch {
            sessionStore.setPolicyAcceptedAt(stamp)
        }
    }

    fun bootstrap() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSupabaseConfigured = AppConfig.isSupabaseConfigured,
                    isRestoringSession = true,
                    catalogError = null,
                )
            }
            loadBranding()
            loadCategoriesAndCourses()
            when (val res = repository.restoreSession()) {
                is RepoResult.Success -> {
                    val pair = res.data
                    _uiState.update {
                        it.copy(
                            isRestoringSession = false,
                            currentUser = pair?.first,
                            permissions = pair?.second ?: StaffPermissions(),
                        )
                    }
                    if (pair != null) {
                        loadStudentWorkspace(pair.first.id)
                        loadPortalForRole(pair.first, pair.second)
                    }
                }
                is RepoResult.Error -> {
                    _uiState.update { it.copy(isRestoringSession = false) }
                }
            }
        }
    }

    private suspend fun loadBranding() {
        when (val res = repository.fetchPublicBranding()) {
            is RepoResult.Success -> _uiState.update { it.copy(branding = res.data) }
            is RepoResult.Error -> Unit
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        refreshCatalog()
    }

    fun selectCategory(categoryId: String?) {
        _uiState.update { it.copy(selectedCategoryId = categoryId) }
        refreshCatalog()
    }

    fun refreshCatalog() {
        viewModelScope.launch {
            loadCategoriesAndCourses()
        }
    }

    private suspend fun loadCategoriesAndCourses() {
        _uiState.update { it.copy(isLoadingCatalog = true, catalogError = null) }
        val catResult = repository.fetchCategories()
        val courseResult = repository.fetchPublishedCourses(
            query = _uiState.value.searchQuery,
            categoryId = _uiState.value.selectedCategoryId,
        )
        _uiState.update { state ->
            state.copy(
                isLoadingCatalog = false,
                categories = (catResult as? RepoResult.Success)?.data ?: state.categories,
                courses = (courseResult as? RepoResult.Success)?.data ?: state.courses,
                catalogError = (courseResult as? RepoResult.Error)?.message,
            )
        }
    }

    // --- Authentication ---
    fun signIn(email: String, password: String, onSuccess: () -> Unit = {}) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(authError = "Please enter both email and password.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthBusy = true, authError = null, authInfo = null) }
            when (val res = repository.signIn(email, password)) {
                is RepoResult.Success -> {
                    val (profile, perms) = res.data
                    _uiState.update {
                        it.copy(
                            isAuthBusy = false,
                            currentUser = profile,
                            permissions = perms,
                            authError = null,
                            authInfo = "Welcome back, ${profile.fullName ?: profile.email}.",
                        )
                    }
                    loadStudentWorkspace(profile.id)
                    loadPortalForRole(profile, perms)
                    onSuccess()
                }
                is RepoResult.Error -> {
                    _uiState.update { it.copy(isAuthBusy = false, authError = res.message) }
                }
            }
        }
    }

    fun signUp(
        fullName: String,
        email: String,
        password: String,
        interestedCourse: String,
        onSuccess: () -> Unit = {},
    ) {
        if (fullName.isBlank() || email.isBlank() || password.length < 8) {
            _uiState.update {
                it.copy(authError = "Enter your full name, valid email, and an 8+ character password.")
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthBusy = true, authError = null, authInfo = null) }
            when (val res = repository.signUp(fullName, email, password, interestedCourse)) {
                is RepoResult.Success -> {
                    val pair = res.data
                    if (pair != null) {
                        _uiState.update {
                            it.copy(
                                isAuthBusy = false,
                                currentUser = pair.first,
                                permissions = pair.second,
                                authInfo = "Account created! Welcome to ${_uiState.value.branding.brandName}.",
                            )
                        }
                        loadStudentWorkspace(pair.first.id)
                        onSuccess()
                    } else {
                        _uiState.update {
                            it.copy(
                                isAuthBusy = false,
                                authInfo = "Verification email sent. Confirm your email and sign in.",
                            )
                        }
                    }
                }
                is RepoResult.Error -> {
                    _uiState.update { it.copy(isAuthBusy = false, authError = res.message) }
                }
            }
        }
    }

    fun requestPasswordReset(email: String) {
        if (email.isBlank()) {
            _uiState.update { it.copy(authError = "Enter your email address to reset your password.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthBusy = true, authError = null, authInfo = null) }
            when (val res = repository.sendPasswordReset(email)) {
                is RepoResult.Success -> _uiState.update {
                    it.copy(isAuthBusy = false, authInfo = "Password reset link sent to $email.")
                }
                is RepoResult.Error -> _uiState.update {
                    it.copy(isAuthBusy = false, authError = res.message)
                }
            }
        }
    }

    fun updateProfile(fullName: String, interestedCourse: String) {
        val user = _uiState.value.currentUser ?: return
        if (fullName.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthBusy = true, authError = null, authInfo = null) }
            when (val res = repository.updateMyProfile(user.id, fullName, interestedCourse)) {
                is RepoResult.Success -> _uiState.update {
                    it.copy(
                        isAuthBusy = false,
                        currentUser = res.data,
                        authInfo = "Profile updated.",
                    )
                }
                is RepoResult.Error -> _uiState.update {
                    it.copy(isAuthBusy = false, authError = res.message)
                }
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            repository.signOut()
            _uiState.update {
                it.copy(
                    currentUser = null,
                    permissions = StaffPermissions(),
                    enrollments = emptyList(),
                    webinars = emptyList(),
                    communityPosts = emptyList(),
                    staffList = emptyList(),
                    crmLeads = emptyList(),
                    teacherCourses = emptyList(),
                    authInfo = "Signed out.",
                    authError = null,
                )
            }
        }
    }

    // --- Student Workspace ---
    fun refreshStudentWorkspace() {
        val userId = _uiState.value.currentUser?.id ?: return
        viewModelScope.launch { loadStudentWorkspace(userId) }
    }

    private suspend fun loadStudentWorkspace(userId: String) {
        _uiState.update { it.copy(isLoadingStudent = true, studentBanner = null) }
        val enrolRes = repository.fetchMyEnrollments(userId)
        val webinarRes = repository.fetchLiveWebinars()
        val communityRes = repository.fetchCommunityPosts()
        _uiState.update { state ->
            state.copy(
                isLoadingStudent = false,
                enrollments = (enrolRes as? RepoResult.Success)?.data ?: state.enrollments,
                webinars = (webinarRes as? RepoResult.Success)?.data ?: state.webinars,
                communityPosts = (communityRes as? RepoResult.Success)?.data ?: state.communityPosts,
                studentBanner = (enrolRes as? RepoResult.Error)?.message,
            )
        }
    }

    fun postToCommunity(body: String) {
        val userId = _uiState.value.currentUser?.id ?: return
        if (body.isBlank()) return
        viewModelScope.launch {
            when (val res = repository.publishCommunityPost(userId, body)) {
                is RepoResult.Success -> {
                    val refreshed = repository.fetchCommunityPosts()
                    _uiState.update {
                        it.copy(
                            communityPosts = (refreshed as? RepoResult.Success)?.data
                                ?: listOf(res.data) + it.communityPosts,
                            studentBanner = "Posted to community.",
                        )
                    }
                }
                is RepoResult.Error -> _uiState.update { it.copy(studentBanner = res.message) }
            }
        }
    }

    // --- Course Player ---
    fun openCourse(course: Course) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    activeCourse = course,
                    isLoadingLessons = true,
                    lessons = emptyList(),
                    selectedLesson = null,
                    videoEmbedUrl = null,
                    videoError = null,
                    playerNotice = null,
                )
            }
            val userId = _uiState.value.currentUser?.id
            when (val res = repository.fetchCourseLessonsWithAccess(userId, course.id)) {
                is RepoResult.Success -> {
                    val list = res.data
                    val initial = list.firstOrNull { it.lockReason == null && !it.isCompleted }
                        ?: list.firstOrNull { it.lockReason == null }
                    _uiState.update {
                        it.copy(
                            isLoadingLessons = false,
                            lessons = list,
                            selectedLesson = initial,
                        )
                    }
                    if (initial != null) {
                        resolveVideoForLesson(initial)
                    }
                }
                is RepoResult.Error -> {
                    _uiState.update { it.copy(isLoadingLessons = false, videoError = res.message) }
                }
            }
        }
    }

    fun selectLesson(item: LessonWithAccess) {
        if (item.lockReason != null) {
            _uiState.update { it.copy(playerNotice = "Lesson locked: ${item.lockReason}") }
            return
        }
        _uiState.update {
            it.copy(
                selectedLesson = item,
                videoEmbedUrl = null,
                videoError = null,
                playerNotice = null,
            )
        }
        viewModelScope.launch { resolveVideoForLesson(item) }
    }

    private suspend fun resolveVideoForLesson(item: LessonWithAccess) {
        val libraryId = _uiState.value.platformSettings.bunnyLibraryId
        when (val res = repository.resolveVideoEmbedUrl(item.lesson, item.lastPositionSeconds, libraryId)) {
            is RepoResult.Success -> _uiState.update { it.copy(videoEmbedUrl = res.data, videoError = null) }
            is RepoResult.Error -> _uiState.update { it.copy(videoEmbedUrl = null, videoError = res.message) }
        }
    }

    fun syncLessonProgress(positionSeconds: Int, markCompleted: Boolean) {
        val user = _uiState.value.currentUser ?: return
        val activeLesson = _uiState.value.selectedLesson ?: return
        val activeCourse = _uiState.value.activeCourse ?: return
        viewModelScope.launch {
            when (
                val res = repository.saveLessonProgress(
                    userId = user.id,
                    lessonId = activeLesson.lesson.id,
                    positionSeconds = positionSeconds,
                    markCompleted = markCompleted,
                )
            ) {
                is RepoResult.Success -> {
                    if (markCompleted) {
                        _uiState.update { it.copy(playerNotice = "Lesson marked complete! Progress saved.") }
                        // Reload lessons to unlock sequential next lessons
                        when (val refreshed = repository.fetchCourseLessonsWithAccess(user.id, activeCourse.id)) {
                            is RepoResult.Success -> {
                                val updatedSelected = refreshed.data.find { it.lesson.id == activeLesson.lesson.id }
                                _uiState.update {
                                    it.copy(
                                        lessons = refreshed.data,
                                        selectedLesson = updatedSelected ?: it.selectedLesson,
                                    )
                                }
                            }
                            is RepoResult.Error -> Unit
                        }
                    }
                }
                is RepoResult.Error -> {
                    if (markCompleted) {
                        _uiState.update { it.copy(playerNotice = res.message) }
                    }
                }
            }
        }
    }

    // --- Checkout & Coupons ---
    fun startCheckout(course: Course) {
        _uiState.update {
            it.copy(
                checkoutQuote = CheckoutQuote(course = course, finalTotal = course.price),
                checkoutMessage = null,
                checkoutSuccessCourseId = null,
                isCheckoutBusy = false,
            )
        }
    }

    fun applyCoupon(code: String) {
        val currentQuote = _uiState.value.checkoutQuote ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isCheckoutBusy = true, checkoutMessage = null) }
            when (val res = repository.evaluateCoupon(currentQuote.course, code)) {
                is RepoResult.Success -> _uiState.update {
                    it.copy(
                        isCheckoutBusy = false,
                        checkoutQuote = res.data,
                        checkoutMessage = res.data.appliedCoupon?.let { applied ->
                            "Coupon $applied applied!"
                        },
                    )
                }
                is RepoResult.Error -> _uiState.update {
                    it.copy(
                        isCheckoutBusy = false,
                        checkoutQuote = CheckoutQuote(
                            course = currentQuote.course,
                            finalTotal = currentQuote.course.price,
                        ),
                        checkoutMessage = res.message,
                    )
                }
            }
        }
    }

    fun confirmCheckout() {
        val user = _uiState.value.currentUser
        if (user == null) {
            _uiState.update { it.copy(checkoutMessage = "Please sign in first to enroll in this course.") }
            return
        }
        val quote = _uiState.value.checkoutQuote ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isCheckoutBusy = true, checkoutMessage = null) }
            when (val res = repository.enrollFreeOrCreateOrder(user.id, quote)) {
                is RepoResult.Success -> {
                    if (res.data == "ENROLLED_FREE") {
                        loadStudentWorkspace(user.id)
                        _uiState.update {
                            it.copy(
                                isCheckoutBusy = false,
                                checkoutMessage = "Enrollment confirmed!",
                                checkoutSuccessCourseId = quote.course.id,
                            )
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                isCheckoutBusy = false,
                                checkoutMessage = "Razorpay Order created (${res.data.removePrefix("RAZORPAY_ORDER:")}). Complete payment on checkout web bridge.",
                            )
                        }
                    }
                }
                is RepoResult.Error -> {
                    _uiState.update { it.copy(isCheckoutBusy = false, checkoutMessage = res.message) }
                }
            }
        }
    }

    // --- AI Study Tutor ---
    fun sendTutorPrompt(prompt: String) {
        val clean = prompt.trim()
        if (clean.isBlank() || _uiState.value.isTutorThinking) return
        val studentMsg = TutorMessage(
            id = UUID.randomUUID().toString(),
            isFromStudent = true,
            text = clean,
            timestampLabel = formatTimeNow(),
        )
        _uiState.update {
            it.copy(
                tutorMessages = it.tutorMessages + studentMsg,
                isTutorThinking = true,
            )
        }
        viewModelScope.launch {
            val activeCourses = _uiState.value.enrollments.mapNotNull { it.course }
                .ifEmpty { _uiState.value.courses }
            val reply = aiTutorRepository.askTutor(clean, _uiState.value.currentUser, activeCourses)
            val botMsg = TutorMessage(
                id = UUID.randomUUID().toString(),
                isFromStudent = false,
                text = reply,
                timestampLabel = formatTimeNow(),
            )
            _uiState.update {
                it.copy(
                    tutorMessages = it.tutorMessages + botMsg,
                    isTutorThinking = false,
                )
            }
        }
    }

    // --- Role-Based Portals (Admin / Teacher / Employee) ---
    fun refreshPortal() {
        val user = _uiState.value.currentUser ?: return
        viewModelScope.launch { loadPortalForRole(user, _uiState.value.permissions) }
    }

    private suspend fun loadPortalForRole(user: UserProfile, perms: StaffPermissions) {
        _uiState.update { it.copy(isLoadingPortal = true, portalError = null, portalSuccess = null) }
        when (user.role) {
            "admin" -> {
                val stats = repository.fetchAdminStats()
                val staff = repository.fetchStaffMembers()
                val leads = repository.fetchCrmLeads(_uiState.value.crmFilterCourse)
                val settings = repository.fetchPlatformSettings()
                _uiState.update { state ->
                    state.copy(
                        isLoadingPortal = false,
                        adminStats = (stats as? RepoResult.Success)?.data ?: state.adminStats,
                        staffList = (staff as? RepoResult.Success)?.data ?: state.staffList,
                        crmLeads = (leads as? RepoResult.Success)?.data ?: state.crmLeads,
                        platformSettings = (settings as? RepoResult.Success)?.data ?: state.platformSettings,
                        portalError = (stats as? RepoResult.Error)?.message,
                    )
                }
            }
            "teacher" -> {
                val courses = repository.fetchTeacherCourses(user.id)
                _uiState.update { state ->
                    state.copy(
                        isLoadingPortal = false,
                        teacherCourses = (courses as? RepoResult.Success)?.data ?: state.teacherCourses,
                        portalError = (courses as? RepoResult.Error)?.message,
                    )
                }
            }
            "employee" -> {
                if (perms.canManageCrm) {
                    val leads = repository.fetchCrmLeads(_uiState.value.crmFilterCourse)
                    _uiState.update { state ->
                        state.copy(
                            isLoadingPortal = false,
                            crmLeads = (leads as? RepoResult.Success)?.data ?: state.crmLeads,
                            portalError = (leads as? RepoResult.Error)?.message,
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoadingPortal = false,
                            portalError = "You do not have CRM access. Ask your admin to enable can_manage_crm.",
                        )
                    }
                }
            }
            else -> _uiState.update { it.copy(isLoadingPortal = false) }
        }
    }

    fun filterCrmLeads(courseQuery: String) {
        _uiState.update { it.copy(crmFilterCourse = courseQuery) }
        viewModelScope.launch {
            when (val res = repository.fetchCrmLeads(courseQuery)) {
                is RepoResult.Success -> _uiState.update { it.copy(crmLeads = res.data, portalError = null) }
                is RepoResult.Error -> _uiState.update { it.copy(portalError = res.message) }
            }
        }
    }

    fun updateLead(leadId: String, status: String, notes: String, followUpDate: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(portalError = null, portalSuccess = null) }
            when (val res = repository.updateCrmLead(leadId, status, notes, followUpDate)) {
                is RepoResult.Success -> {
                    _uiState.update { state ->
                        state.copy(
                            crmLeads = state.crmLeads.map { if (it.id == leadId) res.data else it },
                            portalSuccess = "Lead updated.",
                        )
                    }
                }
                is RepoResult.Error -> _uiState.update { it.copy(portalError = res.message) }
            }
        }
    }

    fun createLead(fullName: String, email: String, phone: String, course: String, notes: String) {
        if (fullName.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(portalError = null, portalSuccess = null) }
            val req = CrmLeadInsertRequest(
                fullName = fullName.trim(),
                email = email.trim().ifBlank { null },
                phone = phone.trim().ifBlank { null },
                interestedCourse = course.trim().ifBlank { null },
                notes = notes.trim().ifBlank { null },
            )
            when (val res = repository.createCrmLead(req)) {
                is RepoResult.Success -> {
                    val refreshed = repository.fetchCrmLeads(_uiState.value.crmFilterCourse)
                    _uiState.update { state ->
                        state.copy(
                            crmLeads = (refreshed as? RepoResult.Success)?.data
                                ?: listOf(res.data) + state.crmLeads,
                            portalSuccess = "New lead added to CRM.",
                        )
                    }
                }
                is RepoResult.Error -> _uiState.update { it.copy(portalError = res.message) }
            }
        }
    }

    fun updateStaffPermissions(updated: StaffPermissions) {
        viewModelScope.launch {
            _uiState.update { it.copy(portalError = null, portalSuccess = null) }
            when (val res = repository.saveStaffPermissions(updated)) {
                is RepoResult.Success -> {
                    val refreshed = repository.fetchStaffMembers()
                    _uiState.update { state ->
                        state.copy(
                            staffList = (refreshed as? RepoResult.Success)?.data ?: state.staffList,
                            portalSuccess = "Staff permissions saved.",
                        )
                    }
                }
                is RepoResult.Error -> _uiState.update { it.copy(portalError = res.message) }
            }
        }
    }

    fun savePlatformSettings(update: PlatformSettingsUpdate) {
        viewModelScope.launch {
            _uiState.update { it.copy(portalError = null, portalSuccess = null) }
            when (val res = repository.updatePlatformSettings(update)) {
                is RepoResult.Success -> {
                    val saved = res.data
                    _uiState.update { state ->
                        state.copy(
                            platformSettings = saved,
                            branding = PublicBranding(
                                brandName = saved.brandName,
                                tagline = saved.tagline,
                                logoUrl = saved.logoUrl,
                                primaryColor = saved.primaryColor,
                                secondaryColor = saved.secondaryColor,
                            ),
                            portalSuccess = "White-label branding & settings updated live.",
                        )
                    }
                }
                is RepoResult.Error -> _uiState.update { it.copy(portalError = res.message) }
            }
        }
    }

    fun scheduleWebinar(courseId: String, title: String, joinUrl: String, scheduledAtIso: String) {
        if (courseId.isBlank() || title.isBlank() || !AppConfig.isSafeExternalUrl(joinUrl)) {
            _uiState.update { it.copy(portalError = "Enter a valid course, title, and https:// join link.") }
            return
        }
        viewModelScope.launch {
            when (
                val res = repository.scheduleLiveWebinar(
                    LiveWebinarInsertRequest(courseId, title.trim(), joinUrl.trim(), scheduledAtIso.trim())
                )
            ) {
                is RepoResult.Success -> {
                    _uiState.update { it.copy(portalSuccess = "Live webinar scheduled!") }
                    refreshPortal()
                }
                is RepoResult.Error -> _uiState.update { it.copy(portalError = res.message) }
            }
        }
    }

    fun clearPortalNotices() {
        _uiState.update { it.copy(portalError = null, portalSuccess = null) }
    }

    // --- Deep Link & Native Mobile Media Upload ---
    fun handleIncomingUri(uri: Uri?) {
        val target = DeepLinkRouter.parse(uri) ?: return
        handleDeepLinkTarget(target)
    }

    fun handleDeepLinkTarget(target: DeepLinkTarget) {
        _uiState.update { it.copy(pendingDeepLink = target) }
        when (target) {
            is DeepLinkTarget.CoursePlayer -> {
                val existing = _uiState.value.courses.find { it.id == target.courseId }
                    ?: _uiState.value.enrollments.mapNotNull { it.course }.find { it.id == target.courseId }
                if (existing != null) {
                    openCourse(existing)
                } else {
                    viewModelScope.launch {
                        when (val res = repository.fetchCourseById(target.courseId)) {
                            is RepoResult.Success -> openCourse(res.data)
                            is RepoResult.Error -> openCourse(Course(id = target.courseId, title = "Course"))
                        }
                    }
                }
            }
            is DeepLinkTarget.Checkout -> {
                val existing = _uiState.value.courses.find { it.id == target.courseId }
                if (existing != null) {
                    startCheckout(existing)
                } else {
                    viewModelScope.launch {
                        when (val res = repository.fetchCourseById(target.courseId)) {
                            is RepoResult.Success -> startCheckout(res.data)
                            is RepoResult.Error -> _uiState.update {
                                it.copy(checkoutMessage = res.message)
                            }
                        }
                    }
                }
            }
            else -> Unit
        }
    }

    fun consumePendingDeepLink() {
        _uiState.update { it.copy(pendingDeepLink = null) }
    }

    fun uploadPickedMedia(payload: PickedMediaPayload) {
        _uiState.update {
            it.copy(
                lastPickedMediaUri = payload.sourceUri,
                isUploadingMedia = true,
                mediaUploadMessage = null,
                mediaUploadIsError = false,
            )
        }
        val user = _uiState.value.currentUser
        if (user == null) {
            _uiState.update {
                it.copy(
                    isUploadingMedia = false,
                    mediaUploadMessage = "Captured ${payload.displayName} (${payload.sizeKb} KB). Sign in to upload to Supabase Storage.",
                    mediaUploadIsError = false,
                )
            }
            return
        }
        viewModelScope.launch {
            when (
                val res = repository.uploadMediaToStorage(
                    userId = user.id,
                    displayName = payload.displayName,
                    mimeType = payload.mimeType,
                    bytes = payload.bytes,
                )
            ) {
                is RepoResult.Success -> _uiState.update {
                    it.copy(
                        isUploadingMedia = false,
                        mediaUploadMessage = "Uploaded ${payload.displayName} (${payload.sizeKb} KB) to Supabase Storage.",
                        mediaUploadIsError = false,
                    )
                }
                is RepoResult.Error -> _uiState.update {
                    it.copy(
                        isUploadingMedia = false,
                        mediaUploadMessage = res.message,
                        mediaUploadIsError = true,
                    )
                }
            }
        }
    }

    fun reportMediaError(message: String) {
        _uiState.update {
            it.copy(
                isUploadingMedia = false,
                mediaUploadMessage = message,
                mediaUploadIsError = true,
            )
        }
    }

    private fun formatTimeNow(): String {
        return SimpleDateFormat("hh:mm a", Locale("en", "IN")).format(Date())
    }
}
