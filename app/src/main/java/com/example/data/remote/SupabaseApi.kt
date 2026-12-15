package com.example.data.remote

import com.example.data.model.AuthSessionResponse
import com.example.data.model.BackendCreateOrderRequest
import com.example.data.model.BackendCreateOrderResponse
import com.example.data.model.CommunityPost
import com.example.data.model.CommunityPostInsertRequest
import com.example.data.model.Coupon
import com.example.data.model.Course
import com.example.data.model.CourseCategory
import com.example.data.model.CourseChapter
import com.example.data.model.CrmLead
import com.example.data.model.CrmLeadInsertRequest
import com.example.data.model.CrmLeadUpdateRequest
import com.example.data.model.Enrollment
import com.example.data.model.EnrollmentInsertRequest
import com.example.data.model.LessonProgress
import com.example.data.model.LiveWebinar
import com.example.data.model.LiveWebinarInsertRequest
import com.example.data.model.OrderRecord
import com.example.data.model.PasswordLoginRequest
import com.example.data.model.PlatformSettings
import com.example.data.model.PlatformSettingsUpdate
import com.example.data.model.ProfileUpdateRequest
import com.example.data.model.PublicBranding
import com.example.data.model.RecoverPasswordRequest
import com.example.data.model.RefreshTokenRequest
import com.example.data.model.SignUpRequest
import com.example.data.model.SignedVideoResponse
import com.example.data.model.StaffPermissions
import com.example.data.model.StaffProfileDto
import com.example.data.model.UserProfile
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Url

interface SupabaseApi {
    // --- GoTrue Auth ---
    @POST("auth/v1/token?grant_type=password")
    suspend fun signInWithPassword(
        @Body body: PasswordLoginRequest,
    ): Response<AuthSessionResponse>

    @POST("auth/v1/token?grant_type=refresh_token")
    suspend fun refreshSession(
        @Body body: RefreshTokenRequest,
    ): Response<AuthSessionResponse>

    @POST("auth/v1/signup")
    suspend fun signUp(
        @Body body: SignUpRequest,
    ): Response<AuthSessionResponse>

    @POST("auth/v1/recover")
    suspend fun recoverPassword(
        @Body body: RecoverPasswordRequest,
    ): Response<Unit>

    @POST("auth/v1/logout")
    suspend fun logout(): Response<Unit>

    // --- White-Label Branding & Platform Settings ---
    @GET("rest/v1/public_branding")
    suspend fun getPublicBranding(
        @Query("select") select: String = "*",
    ): Response<List<PublicBranding>>

    @GET("rest/v1/platform_settings")
    suspend fun getPlatformSettings(
        @Query("id") idFilter: String = "eq.1",
        @Query("select") select: String = "id,brand_name,tagline,logo_url,primary_color,secondary_color,bunny_library_id,bunny_cdn_hostname,razorpay_key_id,whatsapp_template",
    ): Response<List<PlatformSettings>>

    @PATCH("rest/v1/platform_settings")
    suspend fun updatePlatformSettings(
        @Query("id") idFilter: String = "eq.1",
        @Header("Prefer") prefer: String = "return=representation",
        @Body update: PlatformSettingsUpdate,
    ): Response<List<PlatformSettings>>

    // --- Profiles & Staff Permissions ---
    @GET("rest/v1/profiles")
    suspend fun getProfile(
        @Query("id") idFilter: String,
        @Query("select") select: String = "*",
    ): Response<List<UserProfile>>

    @GET("rest/v1/profiles")
    suspend fun getProfilesByRole(
        @Query("role") roleFilter: String,
        @Query("select") select: String = "id,full_name,email,role,staff_permissions(*)",
    ): Response<List<StaffProfileDto>>

    @GET("rest/v1/profiles")
    suspend fun listStudents(
        @Query("role") roleFilter: String = "eq.student",
        @Query("select") select: String = "id,full_name,email,phone,role,xp_points,streak_days",
    ): Response<List<UserProfile>>

    @PATCH("rest/v1/profiles")
    suspend fun updateProfile(
        @Query("id") idFilter: String,
        @Header("Prefer") prefer: String = "return=representation",
        @Body body: ProfileUpdateRequest,
    ): Response<List<UserProfile>>

    @GET("rest/v1/staff_permissions")
    suspend fun getStaffPermissions(
        @Query("user_id") userIdFilter: String,
        @Query("select") select: String = "*",
    ): Response<List<StaffPermissions>>

    @POST("rest/v1/staff_permissions")
    suspend fun upsertStaffPermissions(
        @Header("Prefer") prefer: String = "resolution=merge-duplicates,return=representation",
        @Body permissions: StaffPermissions,
    ): Response<List<StaffPermissions>>

    // --- Catalog: Categories, Courses, Chapters, Lessons ---
    @GET("rest/v1/course_categories")
    suspend fun getCategories(
        @Query("is_active") isActive: String = "eq.true",
        @Query("select") select: String = "id,name,is_active",
    ): Response<List<CourseCategory>>

    @GET("rest/v1/courses")
    suspend fun getPublishedCourses(
        @Query("is_published") isPublished: String = "eq.true",
        @Query("title") titleSearch: String? = null,
        @Query("category_id") categoryIdFilter: String? = null,
        @Query("select") select: String = "id,category_id,teacher_id,title,slug,description,level_tag,price,is_published",
        @Query("limit") limit: Int = 40,
    ): Response<List<Course>>

    @GET("rest/v1/courses")
    suspend fun getTeacherCourses(
        @Query("teacher_id") teacherIdFilter: String,
        @Query("select") select: String = "id,category_id,teacher_id,title,slug,description,level_tag,price,is_published,live_webinars(id,course_id,title,join_url,scheduled_at,level_restriction)",
    ): Response<List<Course>>

    @GET("rest/v1/course_chapters")
    suspend fun getCourseChapters(
        @Query("course_id") courseIdFilter: String,
        @Query("select") select: String = "id,course_id,title,position,course_lessons(*)",
        @Query("order") order: String = "position.asc",
    ): Response<List<CourseChapter>>

    // --- Enrollments & Progress ---
    @GET("rest/v1/enrollments")
    suspend fun getEnrollments(
        @Query("user_id") userIdFilter: String? = null,
        @Query("course_id") courseIdFilter: String? = null,
        @Query("select") select: String = "id,user_id,course_id,level_access,completion_percent,enrolled_at,expires_at,courses(id,title,description,level_tag,price)",
    ): Response<List<Enrollment>>

    @POST("rest/v1/enrollments")
    suspend fun createEnrollment(
        @Query("on_conflict") onConflict: String = "user_id,course_id",
        @Header("Prefer") prefer: String = "resolution=merge-duplicates,return=representation",
        @Body body: EnrollmentInsertRequest,
    ): Response<List<Enrollment>>

    @GET("rest/v1/lesson_progress")
    suspend fun getLessonProgress(
        @Query("user_id") userIdFilter: String,
        @Query("select") select: String = "*",
    ): Response<List<LessonProgress>>

    @POST("rest/v1/lesson_progress")
    suspend fun upsertLessonProgress(
        @Header("Prefer") prefer: String = "resolution=merge-duplicates,return=representation",
        @Body body: LessonProgress,
    ): Response<List<LessonProgress>>

    // --- Live Webinars & Community ---
    @GET("rest/v1/live_webinars")
    suspend fun getLiveWebinars(
        @Query("select") select: String = "id,course_id,title,join_url,scheduled_at,level_restriction",
        @Query("order") order: String = "scheduled_at.asc",
        @Query("limit") limit: Int = 20,
    ): Response<List<LiveWebinar>>

    @POST("rest/v1/live_webinars")
    suspend fun createLiveWebinar(
        @Header("Prefer") prefer: String = "return=representation",
        @Body body: LiveWebinarInsertRequest,
    ): Response<List<LiveWebinar>>

    @GET("rest/v1/community_posts")
    suspend fun getCommunityPosts(
        @Query("select") select: String = "id,user_id,body,created_at",
        @Query("order") order: String = "created_at.desc",
        @Query("limit") limit: Int = 30,
    ): Response<List<CommunityPost>>

    @POST("rest/v1/community_posts")
    suspend fun createCommunityPost(
        @Header("Prefer") prefer: String = "return=representation",
        @Body body: CommunityPostInsertRequest,
    ): Response<List<CommunityPost>>

    // --- Coupons, Orders & CRM Leads ---
    @GET("rest/v1/coupons")
    suspend fun getCoupon(
        @Query("code") codeFilter: String,
        @Query("select") select: String = "*",
    ): Response<List<Coupon>>

    @GET("rest/v1/orders")
    suspend fun getOrders(
        @Query("status") statusFilter: String? = null,
        @Query("select") select: String = "id,user_id,course_id,coupon_code,amount,status,created_at",
        @Query("order") order: String = "created_at.desc",
        @Query("limit") limit: Int = 200,
    ): Response<List<OrderRecord>>

    @GET("rest/v1/crm_leads")
    suspend fun getCrmLeads(
        @Query("interested_course") courseFilter: String? = null,
        @Query("select") select: String = "*",
        @Query("order") order: String = "created_at.desc",
        @Query("limit") limit: Int = 100,
    ): Response<List<CrmLead>>

    @PATCH("rest/v1/crm_leads")
    suspend fun updateCrmLead(
        @Query("id") idFilter: String,
        @Header("Prefer") prefer: String = "return=representation",
        @Body body: CrmLeadUpdateRequest,
    ): Response<List<CrmLead>>

    @POST("rest/v1/crm_leads")
    suspend fun createCrmLead(
        @Header("Prefer") prefer: String = "return=representation",
        @Body body: CrmLeadInsertRequest,
    ): Response<List<CrmLead>>

    // --- Additional Course & Storage Endpoints ---
    @GET("rest/v1/courses")
    suspend fun getCourseById(
        @Query("id") idFilter: String,
        @Query("select") select: String = "id,category_id,teacher_id,title,slug,description,level_tag,price,is_published",
    ): Response<List<Course>>

    @POST("storage/v1/object/{bucket}/{objectPath}")
    suspend fun uploadStorageObject(
        @Path("bucket") bucket: String,
        @Path(value = "objectPath", encoded = true) objectPath: String,
        @Header("x-upsert") upsert: String = "true",
        @Body fileBody: RequestBody,
    ): Response<Unit>

    // --- Optional Hosted Next.js Backend Routes (for server-signed video tokens & Razorpay orders) ---
    @POST
    suspend fun createBackendOrder(
        @Url fullUrl: String,
        @Body body: BackendCreateOrderRequest,
    ): Response<BackendCreateOrderResponse>

    @GET
    suspend fun getSignedBunnyVideo(
        @Url fullUrl: String,
    ): Response<SignedVideoResponse>
}
