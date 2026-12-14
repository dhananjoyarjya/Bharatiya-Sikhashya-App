package com.example.data.repository

import android.util.Log
import com.example.data.config.AppConfig
import com.example.data.local.SessionStore
import com.example.data.model.AdminDashboardStats
import com.example.data.model.BackendCreateOrderRequest
import com.example.data.model.CheckoutQuote
import com.example.data.model.CommunityPost
import com.example.data.model.CommunityPostInsertRequest
import com.example.data.model.Course
import com.example.data.model.CourseCategory
import com.example.data.model.CourseLesson
import com.example.data.model.CrmLead
import com.example.data.model.CrmLeadInsertRequest
import com.example.data.model.CrmLeadUpdateRequest
import com.example.data.model.Enrollment
import com.example.data.model.EnrollmentInsertRequest
import com.example.data.model.LessonProgress
import com.example.data.model.LessonWithAccess
import com.example.data.model.LiveWebinar
import com.example.data.model.LiveWebinarInsertRequest
import com.example.data.model.PasswordLoginRequest
import com.example.data.model.PlatformSettings
import com.example.data.model.PlatformSettingsUpdate
import com.example.data.model.ProfileUpdateRequest
import com.example.data.model.PublicBranding
import com.example.data.model.RecoverPasswordRequest
import com.example.data.model.RefreshTokenRequest
import com.example.data.model.SignUpRequest
import com.example.data.model.StaffPermissions
import com.example.data.model.StaffProfileDto
import com.example.data.model.UserProfile
import com.example.data.remote.SupabaseApi
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private const val TAG = "BharatiyaRepository"

sealed interface RepoResult<out T> {
    data class Success<T>(val data: T) : RepoResult<T>
    data class Error(val message: String, val isConfigError: Boolean = false) : RepoResult<Nothing>
}

class BharatiyaRepository(
    private val api: SupabaseApi,
    private val sessionStore: SessionStore,
) {
    private fun <T> requireSupabaseConfigured(): RepoResult.Error? {
        if (!AppConfig.isSupabaseConfigured) {
            return RepoResult.Error(
                message = "Configure SUPABASE_URL and SUPABASE_ANON_KEY in AI Studio Secrets to connect live data.",
                isConfigError = true,
            )
        }
        return null
    }

    private fun extractErrorMessage(response: Response<*>): String {
        val raw = runCatching { response.errorBody()?.string() }.getOrNull().orEmpty()
        if (raw.isNotBlank()) {
            runCatching {
                val json = JSONObject(raw)
                val msg = json.optString("error_description")
                    .ifBlank { json.optString("msg") }
                    .ifBlank { json.optString("message") }
                    .ifBlank { json.optString("error") }
                if (msg.isNotBlank()) return msg
            }
        }
        return when (response.code()) {
            400 -> "Invalid request. Please check your input."
            401 -> "Session expired or invalid credentials. Please sign in again."
            403 -> "Access restricted by your account permissions."
            404 -> "Requested record was not found."
            409 -> "This record already exists."
            else -> "Server error (HTTP ${response.code()}). Please try again."
        }
    }

    // --- White-Label Public Branding ---
    suspend fun fetchPublicBranding(): RepoResult<PublicBranding> {
        requireSupabaseConfigured<PublicBranding>()?.let { return it }
        return try {
            val res = api.getPublicBranding()
            if (res.isSuccessful) {
                RepoResult.Success(res.body()?.firstOrNull() ?: PublicBranding())
            } else {
                RepoResult.Error(extractErrorMessage(res))
            }
        } catch (e: Exception) {
            Log.e(TAG, "fetchPublicBranding failed", e)
            RepoResult.Error(e.localizedMessage ?: "Unable to reach Supabase branding.")
        }
    }

    suspend fun fetchPlatformSettings(): RepoResult<PlatformSettings> {
        requireSupabaseConfigured<PlatformSettings>()?.let { return it }
        return try {
            val res = api.getPlatformSettings()
            if (res.isSuccessful) {
                RepoResult.Success(res.body()?.firstOrNull() ?: PlatformSettings())
            } else {
                RepoResult.Error(extractErrorMessage(res))
            }
        } catch (e: Exception) {
            Log.e(TAG, "fetchPlatformSettings failed", e)
            RepoResult.Error(e.localizedMessage ?: "Failed to load platform settings.")
        }
    }

    suspend fun updatePlatformSettings(update: PlatformSettingsUpdate): RepoResult<PlatformSettings> {
        requireSupabaseConfigured<PlatformSettings>()?.let { return it }
        return try {
            val res = api.updatePlatformSettings(update = update)
            if (res.isSuccessful) {
                RepoResult.Success(res.body()?.firstOrNull() ?: PlatformSettings())
            } else {
                RepoResult.Error(extractErrorMessage(res))
            }
        } catch (e: Exception) {
            Log.e(TAG, "updatePlatformSettings failed", e)
            RepoResult.Error(e.localizedMessage ?: "Failed to save platform settings.")
        }
    }

    // --- Auth & Session ---
    suspend fun restoreSession(): RepoResult<Pair<UserProfile, StaffPermissions>?> {
        val stored = sessionStore.getSession()
        if (!stored.isAuthenticated) return RepoResult.Success(null)
        requireSupabaseConfigured<Pair<UserProfile, StaffPermissions>?>()?.let { return it }

        val userId = stored.userId ?: return RepoResult.Success(null)
        return try {
            var profileRes = api.getProfile(idFilter = "eq.$userId")
            if (profileRes.code() == 401 && !stored.refreshToken.isNullOrBlank()) {
                val refreshed = api.refreshSession(RefreshTokenRequest(stored.refreshToken))
                val newAccess = refreshed.body()?.accessToken
                val newUserId = refreshed.body()?.user?.id ?: userId
                if (refreshed.isSuccessful && !newAccess.isNullOrBlank()) {
                    sessionStore.saveSession(
                        accessToken = newAccess,
                        refreshToken = refreshed.body()?.refreshToken ?: stored.refreshToken,
                        userId = newUserId,
                        email = refreshed.body()?.user?.email ?: stored.email,
                    )
                    profileRes = api.getProfile(idFilter = "eq.$newUserId")
                } else {
                    sessionStore.clearSession()
                    return RepoResult.Success(null)
                }
            }
            if (!profileRes.isSuccessful) {
                return RepoResult.Error(extractErrorMessage(profileRes))
            }
            val profile = profileRes.body()?.firstOrNull()
                ?: UserProfile(id = userId, email = stored.email, fullName = stored.email?.substringBefore("@"))
            val perms = fetchMyPermissions(userId)
            RepoResult.Success(profile to perms)
        } catch (e: Exception) {
            Log.e(TAG, "restoreSession failed", e)
            RepoResult.Error(e.localizedMessage ?: "Could not restore session.")
        }
    }

    suspend fun signIn(email: String, password: String): RepoResult<Pair<UserProfile, StaffPermissions>> {
        requireSupabaseConfigured<Pair<UserProfile, StaffPermissions>>()?.let { return it }
        return try {
            val res = api.signInWithPassword(PasswordLoginRequest(email.trim(), password))
            if (!res.isSuccessful) {
                return RepoResult.Error(extractErrorMessage(res))
            }
            val body = res.body()
            val token = body?.accessToken
            val userId = body?.user?.id
            if (token.isNullOrBlank() || userId.isNullOrBlank()) {
                return RepoResult.Error("Sign-in succeeded without a valid session token.")
            }
            sessionStore.saveSession(
                accessToken = token,
                refreshToken = body.refreshToken,
                userId = userId,
                email = body.user.email ?: email.trim(),
            )
            val profileRes = api.getProfile(idFilter = "eq.$userId")
            val profile = profileRes.body()?.firstOrNull()
                ?: UserProfile(id = userId, email = email.trim(), fullName = email.substringBefore("@"))
            val perms = fetchMyPermissions(userId)
            RepoResult.Success(profile to perms)
        } catch (e: Exception) {
            Log.e(TAG, "signIn failed", e)
            RepoResult.Error(e.localizedMessage ?: "Network error while signing in.")
        }
    }

    suspend fun signUp(
        fullName: String,
        email: String,
        password: String,
        interestedCourse: String?,
    ): RepoResult<Pair<UserProfile, StaffPermissions>?> {
        requireSupabaseConfigured<Pair<UserProfile, StaffPermissions>?>()?.let { return it }
        return try {
            val res = api.signUp(
                SignUpRequest(
                    email = email.trim(),
                    password = password,
                    data = mapOf("full_name" to fullName.trim()),
                )
            )
            if (!res.isSuccessful) {
                return RepoResult.Error(extractErrorMessage(res))
            }
            val body = res.body()
            val token = body?.accessToken
            val userId = body?.user?.id
            if (!token.isNullOrBlank() && !userId.isNullOrBlank()) {
                sessionStore.saveSession(token, body.refreshToken, userId, email.trim())
                if (!interestedCourse.isNullOrBlank()) {
                    runCatching {
                        api.updateProfile(
                            idFilter = "eq.$userId",
                            body = ProfileUpdateRequest(fullName.trim(), interestedCourse.trim()),
                        )
                    }
                }
                val profile = api.getProfile(idFilter = "eq.$userId").body()?.firstOrNull()
                    ?: UserProfile(
                        id = userId,
                        fullName = fullName.trim(),
                        email = email.trim(),
                        interestedCourse = interestedCourse?.trim(),
                    )
                RepoResult.Success(profile to StaffPermissions(userId = userId))
            } else {
                // Email confirmation required by Supabase Auth
                RepoResult.Success(null)
            }
        } catch (e: Exception) {
            Log.e(TAG, "signUp failed", e)
            RepoResult.Error(e.localizedMessage ?: "Network error while creating account.")
        }
    }

    suspend fun sendPasswordReset(email: String): RepoResult<Unit> {
        requireSupabaseConfigured<Unit>()?.let { return it }
        return try {
            val res = api.recoverPassword(RecoverPasswordRequest(email.trim()))
            if (res.isSuccessful) RepoResult.Success(Unit) else RepoResult.Error(extractErrorMessage(res))
        } catch (e: Exception) {
            Log.e(TAG, "sendPasswordReset failed", e)
            RepoResult.Error(e.localizedMessage ?: "Failed to request password reset.")
        }
    }

    suspend fun updateMyProfile(userId: String, fullName: String, interestedCourse: String?): RepoResult<UserProfile> {
        requireSupabaseConfigured<UserProfile>()?.let { return it }
        return try {
            val res = api.updateProfile(
                idFilter = "eq.$userId",
                body = ProfileUpdateRequest(fullName.trim(), interestedCourse?.trim()?.ifBlank { null }),
            )
            if (res.isSuccessful) {
                val updated = res.body()?.firstOrNull()
                if (updated != null) RepoResult.Success(updated)
                else RepoResult.Error("Profile updated, please refresh.")
            } else {
                RepoResult.Error(extractErrorMessage(res))
            }
        } catch (e: Exception) {
            Log.e(TAG, "updateMyProfile failed", e)
            RepoResult.Error(e.localizedMessage ?: "Could not update profile.")
        }
    }

    suspend fun signOut() {
        runCatching { api.logout() }
        sessionStore.clearSession()
    }

    private suspend fun fetchMyPermissions(userId: String): StaffPermissions {
        return runCatching {
            val res = api.getStaffPermissions(userIdFilter = "eq.$userId")
            res.body()?.firstOrNull() ?: StaffPermissions(userId = userId)
        }.getOrElse { StaffPermissions(userId = userId) }
    }

    // --- Storefront & Catalog ---
    suspend fun fetchCategories(): RepoResult<List<CourseCategory>> {
        requireSupabaseConfigured<List<CourseCategory>>()?.let { return it }
        return try {
            val res = api.getCategories()
            if (res.isSuccessful) RepoResult.Success(res.body().orEmpty())
            else RepoResult.Error(extractErrorMessage(res))
        } catch (e: Exception) {
            Log.e(TAG, "fetchCategories failed", e)
            RepoResult.Error(e.localizedMessage ?: "Could not load categories.")
        }
    }

    suspend fun fetchPublishedCourses(query: String = "", categoryId: String? = null): RepoResult<List<Course>> {
        requireSupabaseConfigured<List<Course>>()?.let { return it }
        return try {
            val sanitized = query.trim().replace("*", "").replace("%", "")
            val titleFilter = sanitized.takeIf { it.isNotBlank() }?.let { "ilike.*$it*" }
            val catFilter = categoryId?.takeIf { it.isNotBlank() }?.let { "eq.$it" }
            val res = api.getPublishedCourses(titleSearch = titleFilter, categoryIdFilter = catFilter)
            if (res.isSuccessful) RepoResult.Success(res.body().orEmpty())
            else RepoResult.Error(extractErrorMessage(res))
        } catch (e: Exception) {
            Log.e(TAG, "fetchPublishedCourses failed", e)
            RepoResult.Error(e.localizedMessage ?: "Could not load courses.")
        }
    }

    // --- Student Dashboard, Course Access Engine & Progress ---
    suspend fun fetchMyEnrollments(userId: String): RepoResult<List<Enrollment>> {
        requireSupabaseConfigured<List<Enrollment>>()?.let { return it }
        return try {
            val res = api.getEnrollments(userIdFilter = "eq.$userId")
            if (res.isSuccessful) RepoResult.Success(res.body().orEmpty())
            else RepoResult.Error(extractErrorMessage(res))
        } catch (e: Exception) {
            Log.e(TAG, "fetchMyEnrollments failed", e)
            RepoResult.Error(e.localizedMessage ?: "Could not load enrollments.")
        }
    }

    /**
     * Exact native port of lib/access.ts courseLessons():
     * Evaluates enrollment expiry, level_tag access, drip_unlock_days, and sequential completion.
     */
    suspend fun fetchCourseLessonsWithAccess(
        userId: String?,
        courseId: String,
    ): RepoResult<List<LessonWithAccess>> {
        requireSupabaseConfigured<List<LessonWithAccess>>()?.let { return it }
        return try {
            val chaptersRes = api.getCourseChapters(courseIdFilter = "eq.$courseId")
            if (!chaptersRes.isSuccessful) {
                return RepoResult.Error(extractErrorMessage(chaptersRes))
            }
            val chapters = chaptersRes.body().orEmpty().sortedBy { it.position }

            val enrollment: Enrollment? = if (!userId.isNullOrBlank()) {
                api.getEnrollments(userIdFilter = "eq.$userId", courseIdFilter = "eq.$courseId")
                    .body()?.firstOrNull()
            } else null

            val progressMap: Map<String, LessonProgress> = if (!userId.isNullOrBlank()) {
                api.getLessonProgress(userIdFilter = "eq.$userId")
                    .body().orEmpty().associateBy { it.lessonId }
            } else emptyMap()

            val nowMs = System.currentTimeMillis()
            val enrolledAtMs = parseIsoTimestamp(enrollment?.enrolledAt)
            val expiresAtMs = parseIsoTimestamp(enrollment?.expiresAt)
            val isActiveEnrollment = enrollment != null && (expiresAtMs == null || expiresAtMs > nowMs)

            var previousDone = true
            val result = mutableListOf<LessonWithAccess>()

            for (chapter in chapters) {
                val sortedLessons = chapter.lessons.sortedBy { it.position }
                for (lesson in sortedLessons) {
                    val progress = progressMap[lesson.id]
                    var lockReason: String? = null
                    if (!lesson.isPreview) {
                        if (!isActiveEnrollment) {
                            lockReason = "Not enrolled"
                        } else if (!lesson.levelTag.isNullOrBlank() &&
                            !enrollment.levelAccess.isNullOrBlank() &&
                            lesson.levelTag != enrollment.levelAccess
                        ) {
                            lockReason = "Level not purchased"
                        } else if (lesson.dripUnlockDays > 0 && enrolledAtMs != null &&
                            enrolledAtMs + lesson.dripUnlockDays * 86_400_000L > nowMs
                        ) {
                            lockReason = "Opens on day ${lesson.dripUnlockDays}"
                        } else if (lesson.requirePreviousCompletion && !previousDone) {
                            lockReason = "Finish the previous lesson"
                        }
                    }
                    val done = !progress?.completedAt.isNullOrBlank()
                    previousDone = done
                    result += LessonWithAccess(
                        lesson = lesson,
                        chapterTitle = chapter.title,
                        lockReason = lockReason,
                        isCompleted = done,
                        lastPositionSeconds = progress?.lastPositionSeconds ?: 0,
                    )
                }
            }
            RepoResult.Success(result)
        } catch (e: Exception) {
            Log.e(TAG, "fetchCourseLessonsWithAccess failed", e)
            RepoResult.Error(e.localizedMessage ?: "Could not load course lessons.")
        }
    }

    /**
     * Resolves a secure playback embed URL for Bunny Stream or YouTube.
     * If API_BASE_URL is configured, fetches a server-signed Bunny token from /api/video/sign-bunny;
     * otherwise constructs validated YouTube nocookie or Bunny embed URLs safely.
     */
    suspend fun resolveVideoEmbedUrl(
        lesson: CourseLesson,
        startSeconds: Int,
        bunnyLibraryId: String?,
    ): RepoResult<String> {
        val safeStart = (startSeconds - 3).coerceAtLeast(0)
        if (AppConfig.isBackendApiConfigured) {
            val signedRes = runCatching {
                api.getSignedBunnyVideo("${AppConfig.apiBaseUrl}/api/video/sign-bunny?lessonId=${lesson.id}")
            }.getOrNull()
            val signedSrc = signedRes?.body()?.src
            if (signedRes?.isSuccessful == true && AppConfig.isAllowedVideoEmbedUrl(signedSrc)) {
                return RepoResult.Success(signedSrc!!)
            }
        }

        if (lesson.videoSource == "youtube" || !lesson.youtubeUrl.isNullOrBlank()) {
            val ytId = extractYoutubeId(lesson.youtubeUrl)
                ?: return RepoResult.Error("Invalid YouTube lesson link.")
            return RepoResult.Success(
                "https://www.youtube-nocookie.com/embed/$ytId?enablejsapi=1&rel=0&playsinline=1&start=$safeStart"
            )
        }

        val videoId = lesson.bunnyVideoId?.trim()
        val library = bunnyLibraryId?.takeIf { it.isNotBlank() } ?: AppConfig.defaultBunnyLibraryId
        if (!videoId.isNullOrBlank() && library.isNotBlank()) {
            return RepoResult.Success(
                "https://iframe.mediadelivery.net/embed/$library/$videoId?autoplay=false&preload=true&t=$safeStart"
            )
        }
        return RepoResult.Error("Video source is not configured for this lesson yet.")
    }

    suspend fun saveLessonProgress(
        userId: String,
        lessonId: String,
        positionSeconds: Int,
        markCompleted: Boolean,
    ): RepoResult<LessonProgress> {
        requireSupabaseConfigured<LessonProgress>()?.let { return it }
        return try {
            val completedAt = if (markCompleted) currentIsoUtc() else null
            val payload = LessonProgress(
                userId = userId,
                lessonId = lessonId,
                lastPositionSeconds = positionSeconds.coerceAtLeast(0),
                completedAt = completedAt,
            )
            val res = api.upsertLessonProgress(body = payload)
            if (res.isSuccessful) {
                RepoResult.Success(res.body()?.firstOrNull() ?: payload)
            } else {
                RepoResult.Error(extractErrorMessage(res))
            }
        } catch (e: Exception) {
            Log.e(TAG, "saveLessonProgress failed", e)
            RepoResult.Error(e.localizedMessage ?: "Failed to sync lesson progress.")
        }
    }

    // --- Checkout & Coupons ---
    suspend fun evaluateCoupon(course: Course, rawCode: String): RepoResult<CheckoutQuote> {
        val code = rawCode.trim().uppercase(Locale.US)
        if (code.isBlank()) {
            return RepoResult.Success(CheckoutQuote(course = course, finalTotal = course.price))
        }
        requireSupabaseConfigured<CheckoutQuote>()?.let { return it }
        return try {
            val res = api.getCoupon(codeFilter = "eq.$code")
            if (!res.isSuccessful) return RepoResult.Error(extractErrorMessage(res))
            val coupon = res.body()?.firstOrNull()
                ?: return RepoResult.Error("This coupon is not valid.")

            val expiresMs = parseIsoTimestamp(coupon.expiresAt)
            if (expiresMs != null && expiresMs < System.currentTimeMillis()) {
                return RepoResult.Error("This coupon has expired.")
            }
            if (coupon.usageLimit != null && coupon.usedCount >= coupon.usageLimit) {
                return RepoResult.Error("This coupon has reached its usage limit.")
            }
            if (!coupon.courseId.isNullOrBlank() && coupon.courseId != course.id) {
                return RepoResult.Error("This coupon does not apply to this course.")
            }

            val discount = if (coupon.discountType == "percent") {
                (course.price * coupon.value) / 100.0
            } else {
                coupon.value
            }
            val rawTotal = (course.price - discount).coerceAtLeast(0.0)
            val finalTotal = if (rawTotal < 1.0) 0.0 else kotlin.math.round(rawTotal * 100.0) / 100.0
            RepoResult.Success(
                CheckoutQuote(
                    course = course,
                    appliedCoupon = coupon.code,
                    discountAmount = (course.price - finalTotal).coerceAtLeast(0.0),
                    finalTotal = finalTotal,
                )
            )
        } catch (e: Exception) {
            Log.e(TAG, "evaluateCoupon failed", e)
            RepoResult.Error(e.localizedMessage ?: "Could not verify coupon.")
        }
    }

    suspend fun enrollFreeOrCreateOrder(
        userId: String,
        quote: CheckoutQuote,
    ): RepoResult<String> {
        requireSupabaseConfigured<String>()?.let { return it }
        return try {
            if (AppConfig.isBackendApiConfigured) {
                val res = api.createBackendOrder(
                    fullUrl = "${AppConfig.apiBaseUrl}/api/payments/create-order",
                    body = BackendCreateOrderRequest(
                        courseId = quote.course.id,
                        coupon = quote.appliedCoupon.orEmpty(),
                        preview = false,
                    ),
                )
                val body = res.body()
                if (res.isSuccessful && body != null) {
                    return if (body.free == true) {
                        RepoResult.Success("ENROLLED_FREE")
                    } else if (!body.orderId.isNullOrBlank()) {
                        RepoResult.Success("RAZORPAY_ORDER:${body.orderId}")
                    } else {
                        RepoResult.Error(body.error ?: "Could not initiate payment.")
                    }
                }
            }

            if (quote.finalTotal <= 0.0) {
                val enrolRes = api.createEnrollment(
                    body = EnrollmentInsertRequest(userId = userId, courseId = quote.course.id)
                )
                if (enrolRes.isSuccessful) {
                    RepoResult.Success("ENROLLED_FREE")
                } else {
                    RepoResult.Error(extractErrorMessage(enrolRes))
                }
            } else {
                RepoResult.Error(
                    "Paid Razorpay checkout requires API_BASE_URL to create server-signed Razorpay orders securely."
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "enrollFreeOrCreateOrder failed", e)
            RepoResult.Error(e.localizedMessage ?: "Checkout failed.")
        }
    }

    // --- Webinars & Community ---
    suspend fun fetchLiveWebinars(): RepoResult<List<LiveWebinar>> {
        requireSupabaseConfigured<List<LiveWebinar>>()?.let { return it }
        return try {
            val res = api.getLiveWebinars()
            if (res.isSuccessful) RepoResult.Success(res.body().orEmpty())
            else RepoResult.Error(extractErrorMessage(res))
        } catch (e: Exception) {
            Log.e(TAG, "fetchLiveWebinars failed", e)
            RepoResult.Error(e.localizedMessage ?: "Could not load live webinars.")
        }
    }

    suspend fun fetchCommunityPosts(): RepoResult<List<CommunityPost>> {
        requireSupabaseConfigured<List<CommunityPost>>()?.let { return it }
        return try {
            val res = api.getCommunityPosts()
            if (res.isSuccessful) RepoResult.Success(res.body().orEmpty())
            else RepoResult.Error(extractErrorMessage(res))
        } catch (e: Exception) {
            Log.e(TAG, "fetchCommunityPosts failed", e)
            RepoResult.Error(e.localizedMessage ?: "Could not load community feed.")
        }
    }

    suspend fun publishCommunityPost(userId: String, bodyText: String): RepoResult<CommunityPost> {
        requireSupabaseConfigured<CommunityPost>()?.let { return it }
        return try {
            val res = api.createCommunityPost(body = CommunityPostInsertRequest(userId, bodyText.trim()))
            if (res.isSuccessful) {
                RepoResult.Success(res.body()?.firstOrNull() ?: CommunityPost(id = "", userId = userId, body = bodyText))
            } else {
                RepoResult.Error(extractErrorMessage(res))
            }
        } catch (e: Exception) {
            Log.e(TAG, "publishCommunityPost failed", e)
            RepoResult.Error(e.localizedMessage ?: "Could not post message.")
        }
    }

    // --- Admin, Teacher & Employee Dashboards ---
    suspend fun fetchAdminStats(): RepoResult<AdminDashboardStats> {
        requireSupabaseConfigured<AdminDashboardStats>()?.let { return it }
        return try {
            val paidOrders = api.getOrders(statusFilter = "eq.paid").body().orEmpty()
            val students = api.listStudents().body().orEmpty()
            val enrollments = api.getEnrollments().body().orEmpty()
            val leads = api.getCrmLeads().body().orEmpty()
            RepoResult.Success(
                AdminDashboardStats(
                    revenueInr = paidOrders.sumOf { it.amount },
                    totalStudents = students.size,
                    totalEnrollments = enrollments.size,
                    newLeads = leads.count { it.status == "New" },
                )
            )
        } catch (e: Exception) {
            Log.e(TAG, "fetchAdminStats failed", e)
            RepoResult.Error(e.localizedMessage ?: "Could not load admin metrics.")
        }
    }

    suspend fun fetchStaffMembers(): RepoResult<List<StaffProfileDto>> {
        requireSupabaseConfigured<List<StaffProfileDto>>()?.let { return it }
        return try {
            val res = api.getProfilesByRole(roleFilter = "in.(teacher,employee)")
            if (res.isSuccessful) RepoResult.Success(res.body().orEmpty())
            else RepoResult.Error(extractErrorMessage(res))
        } catch (e: Exception) {
            Log.e(TAG, "fetchStaffMembers failed", e)
            RepoResult.Error(e.localizedMessage ?: "Could not load staff directory.")
        }
    }

    suspend fun saveStaffPermissions(permissions: StaffPermissions): RepoResult<StaffPermissions> {
        requireSupabaseConfigured<StaffPermissions>()?.let { return it }
        return try {
            val res = api.upsertStaffPermissions(permissions = permissions)
            if (res.isSuccessful) RepoResult.Success(res.body()?.firstOrNull() ?: permissions)
            else RepoResult.Error(extractErrorMessage(res))
        } catch (e: Exception) {
            Log.e(TAG, "saveStaffPermissions failed", e)
            RepoResult.Error(e.localizedMessage ?: "Could not update staff permissions.")
        }
    }

    suspend fun fetchCrmLeads(courseQuery: String = ""): RepoResult<List<CrmLead>> {
        requireSupabaseConfigured<List<CrmLead>>()?.let { return it }
        return try {
            val clean = courseQuery.trim().replace("*", "").replace("%", "")
            val filter = clean.takeIf { it.isNotBlank() }?.let { "ilike.*$it*" }
            val res = api.getCrmLeads(courseFilter = filter)
            if (res.isSuccessful) RepoResult.Success(res.body().orEmpty())
            else RepoResult.Error(extractErrorMessage(res))
        } catch (e: Exception) {
            Log.e(TAG, "fetchCrmLeads failed", e)
            RepoResult.Error(e.localizedMessage ?: "Could not load CRM leads.")
        }
    }

    suspend fun updateCrmLead(
        leadId: String,
        status: String,
        notes: String?,
        followUpDate: String?,
    ): RepoResult<CrmLead> {
        requireSupabaseConfigured<CrmLead>()?.let { return it }
        return try {
            val res = api.updateCrmLead(
                idFilter = "eq.$leadId",
                body = CrmLeadUpdateRequest(
                    status = status,
                    notes = notes?.trim()?.ifBlank { null },
                    followUpDate = followUpDate?.trim()?.ifBlank { null },
                ),
            )
            if (res.isSuccessful) {
                RepoResult.Success(res.body()?.firstOrNull() ?: CrmLead(id = leadId, status = status))
            } else {
                RepoResult.Error(extractErrorMessage(res))
            }
        } catch (e: Exception) {
            Log.e(TAG, "updateCrmLead failed", e)
            RepoResult.Error(e.localizedMessage ?: "Could not update lead.")
        }
    }

    suspend fun createCrmLead(request: CrmLeadInsertRequest): RepoResult<CrmLead> {
        requireSupabaseConfigured<CrmLead>()?.let { return it }
        return try {
            val res = api.createCrmLead(body = request)
            if (res.isSuccessful) {
                RepoResult.Success(res.body()?.firstOrNull() ?: CrmLead(id = "", fullName = request.fullName))
            } else {
                RepoResult.Error(extractErrorMessage(res))
            }
        } catch (e: Exception) {
            Log.e(TAG, "createCrmLead failed", e)
            RepoResult.Error(e.localizedMessage ?: "Could not add CRM lead.")
        }
    }

    suspend fun fetchTeacherCourses(teacherId: String): RepoResult<List<Course>> {
        requireSupabaseConfigured<List<Course>>()?.let { return it }
        return try {
            val res = api.getTeacherCourses(teacherIdFilter = "eq.$teacherId")
            if (res.isSuccessful) RepoResult.Success(res.body().orEmpty())
            else RepoResult.Error(extractErrorMessage(res))
        } catch (e: Exception) {
            Log.e(TAG, "fetchTeacherCourses failed", e)
            RepoResult.Error(e.localizedMessage ?: "Could not load assigned courses.")
        }
    }

    suspend fun scheduleLiveWebinar(request: LiveWebinarInsertRequest): RepoResult<LiveWebinar> {
        requireSupabaseConfigured<LiveWebinar>()?.let { return it }
        return try {
            val res = api.createLiveWebinar(body = request)
            if (res.isSuccessful) {
                RepoResult.Success(res.body()?.firstOrNull() ?: LiveWebinar(id = "", title = request.title))
            } else {
                RepoResult.Error(extractErrorMessage(res))
            }
        } catch (e: Exception) {
            Log.e(TAG, "scheduleLiveWebinar failed", e)
            RepoResult.Error(e.localizedMessage ?: "Could not schedule live webinar.")
        }
    }

    suspend fun fetchCourseById(courseId: String): RepoResult<Course> {
        requireSupabaseConfigured<Course>()?.let { return it }
        return try {
            val res = api.getCourseById(idFilter = "eq.$courseId")
            if (res.isSuccessful) {
                val course = res.body()?.firstOrNull()
                if (course != null) RepoResult.Success(course)
                else RepoResult.Error("Course not found.")
            } else {
                RepoResult.Error(extractErrorMessage(res))
            }
        } catch (e: Exception) {
            Log.e(TAG, "fetchCourseById failed", e)
            RepoResult.Error(e.localizedMessage ?: "Unable to fetch course.")
        }
    }

    suspend fun uploadMediaToStorage(
        userId: String,
        displayName: String,
        mimeType: String,
        bytes: ByteArray,
        bucket: String = "uploads",
    ): RepoResult<String> {
        requireSupabaseConfigured<String>()?.let { return it }
        return try {
            val safeName = displayName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
            val objectPath = "$userId/${System.currentTimeMillis()}_$safeName"
            val body = bytes.toRequestBody(mimeType.toMediaTypeOrNull())
            val res = api.uploadStorageObject(bucket = bucket, objectPath = objectPath, fileBody = body)
            if (res.isSuccessful) {
                RepoResult.Success("${AppConfig.supabaseUrl}/storage/v1/object/public/$bucket/$objectPath")
            } else {
                RepoResult.Error(extractErrorMessage(res))
            }
        } catch (e: Exception) {
            Log.e(TAG, "uploadMediaToStorage failed", e)
            RepoResult.Error(e.localizedMessage ?: "File upload failed.")
        }
    }

    // --- Utilities ---
    private fun extractYoutubeId(url: String?): String? {
        if (url.isNullOrBlank()) return null
        val regex = Regex("""(?:v=|youtu\.be/|embed/|live/)([\w-]{11})""")
        return regex.find(url)?.groupValues?.getOrNull(1)
    }

    private fun parseIsoTimestamp(iso: String?): Long? {
        if (iso.isNullOrBlank()) return null
        val patterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSSSSSXXX",
            "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
            "yyyy-MM-dd'T'HH:mm:ssXXX",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
        )
        for (p in patterns) {
            runCatching {
                val sdf = SimpleDateFormat(p, Locale.US)
                sdf.timeZone = TimeZone.getTimeZone("UTC")
                return sdf.parse(iso)?.time
            }
        }
        return null
    }

    private fun currentIsoUtc(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(Date())
    }
}
