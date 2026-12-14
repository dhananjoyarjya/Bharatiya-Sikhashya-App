package com.example.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class PublicBranding(
    @Json(name = "brand_name") val brandName: String = "Bharatiya Shiksha",
    @Json(name = "tagline") val tagline: String? = "Modern Indian Learning, Crafted with Clarity",
    @Json(name = "logo_url") val logoUrl: String? = null,
    @Json(name = "primary_color") val primaryColor: String? = "#FF6B00",
    @Json(name = "secondary_color") val secondaryColor: String? = "#0F172A",
)

@JsonClass(generateAdapter = true)
data class PlatformSettings(
    @Json(name = "id") val id: Int = 1,
    @Json(name = "brand_name") val brandName: String = "Bharatiya Shiksha",
    @Json(name = "tagline") val tagline: String? = null,
    @Json(name = "logo_url") val logoUrl: String? = null,
    @Json(name = "primary_color") val primaryColor: String? = "#FF6B00",
    @Json(name = "secondary_color") val secondaryColor: String? = "#0F172A",
    @Json(name = "bunny_library_id") val bunnyLibraryId: String? = null,
    @Json(name = "bunny_cdn_hostname") val bunnyCdnHostname: String? = null,
    @Json(name = "razorpay_key_id") val razorpayKeyId: String? = null,
    @Json(name = "whatsapp_template") val whatsappTemplate: String? = "otp_code",
)

@JsonClass(generateAdapter = true)
data class PlatformSettingsUpdate(
    @Json(name = "brand_name") val brandName: String,
    @Json(name = "tagline") val tagline: String?,
    @Json(name = "logo_url") val logoUrl: String?,
    @Json(name = "primary_color") val primaryColor: String,
    @Json(name = "secondary_color") val secondaryColor: String,
    @Json(name = "bunny_library_id") val bunnyLibraryId: String?,
    @Json(name = "bunny_cdn_hostname") val bunnyCdnHostname: String?,
    @Json(name = "razorpay_key_id") val razorpayKeyId: String?,
    @Json(name = "whatsapp_template") val whatsappTemplate: String?,
)

@JsonClass(generateAdapter = true)
data class UserProfile(
    @Json(name = "id") val id: String,
    @Json(name = "full_name") val fullName: String? = null,
    @Json(name = "email") val email: String? = null,
    @Json(name = "phone") val phone: String? = null,
    @Json(name = "role") val role: String = "student",
    @Json(name = "interested_course") val interestedCourse: String? = null,
    @Json(name = "avatar_url") val avatarUrl: String? = null,
    @Json(name = "xp_points") val xpPoints: Int = 0,
    @Json(name = "streak_days") val streakDays: Int = 0,
    @Json(name = "active_device_id") val activeDeviceId: String? = null,
    @Json(name = "created_at") val createdAt: String? = null,
)

@JsonClass(generateAdapter = true)
data class ProfileUpdateRequest(
    @Json(name = "full_name") val fullName: String,
    @Json(name = "interested_course") val interestedCourse: String?,
)

@JsonClass(generateAdapter = true)
data class StaffPermissions(
    @Json(name = "user_id") val userId: String = "",
    @Json(name = "can_upload_courses") val canUploadCourses: Boolean = false,
    @Json(name = "can_manage_live") val canManageLive: Boolean = false,
    @Json(name = "can_view_student_contacts") val canViewStudentContacts: Boolean = false,
    @Json(name = "can_manage_crm") val canManageCrm: Boolean = false,
    @Json(name = "can_issue_refunds") val canIssueRefunds: Boolean = false,
    @Json(name = "can_edit_blog_pages") val canEditBlogPages: Boolean = false,
    @Json(name = "can_manage_store") val canManageStore: Boolean = false,
)

@JsonClass(generateAdapter = true)
data class StaffProfileDto(
    @Json(name = "id") val id: String,
    @Json(name = "full_name") val fullName: String? = null,
    @Json(name = "email") val email: String? = null,
    @Json(name = "role") val role: String = "employee",
    @Json(name = "staff_permissions") val staffPermissions: List<StaffPermissions>? = null,
)

@JsonClass(generateAdapter = true)
data class CourseCategory(
    @Json(name = "id") val id: String,
    @Json(name = "name") val name: String,
    @Json(name = "is_active") val isActive: Boolean = true,
)

@JsonClass(generateAdapter = true)
data class Course(
    @Json(name = "id") val id: String,
    @Json(name = "category_id") val categoryId: String? = null,
    @Json(name = "teacher_id") val teacherId: String? = null,
    @Json(name = "title") val title: String,
    @Json(name = "slug") val slug: String? = null,
    @Json(name = "description") val description: String? = null,
    @Json(name = "level_tag") val levelTag: String? = null,
    @Json(name = "price") val price: Double = 0.0,
    @Json(name = "is_published") val isPublished: Boolean = true,
    @Json(name = "live_webinars") val liveWebinars: List<LiveWebinar>? = null,
)

@JsonClass(generateAdapter = true)
data class CourseChapter(
    @Json(name = "id") val id: String,
    @Json(name = "course_id") val courseId: String? = null,
    @Json(name = "title") val title: String,
    @Json(name = "position") val position: Int = 0,
    @Json(name = "course_lessons") val lessons: List<CourseLesson> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class CourseLesson(
    @Json(name = "id") val id: String,
    @Json(name = "chapter_id") val chapterId: String? = null,
    @Json(name = "title") val title: String,
    @Json(name = "position") val position: Int = 0,
    @Json(name = "level_tag") val levelTag: String? = null,
    @Json(name = "drip_unlock_days") val dripUnlockDays: Int = 0,
    @Json(name = "require_previous_completion") val requirePreviousCompletion: Boolean = false,
    @Json(name = "video_source") val videoSource: String? = null,
    @Json(name = "bunny_video_id") val bunnyVideoId: String? = null,
    @Json(name = "youtube_url") val youtubeUrl: String? = null,
    @Json(name = "pdf_notes_url") val pdfNotesUrl: String? = null,
    @Json(name = "allow_pdf_download") val allowPdfDownload: Boolean = false,
    @Json(name = "is_preview") val isPreview: Boolean = false,
)

data class LessonWithAccess(
    val lesson: CourseLesson,
    val chapterTitle: String,
    val lockReason: String?,
    val isCompleted: Boolean,
    val lastPositionSeconds: Int,
)

@JsonClass(generateAdapter = true)
data class Enrollment(
    @Json(name = "id") val id: String,
    @Json(name = "user_id") val userId: String,
    @Json(name = "course_id") val courseId: String,
    @Json(name = "level_access") val levelAccess: String? = null,
    @Json(name = "completion_percent") val completionPercent: Double = 0.0,
    @Json(name = "enrolled_at") val enrolledAt: String? = null,
    @Json(name = "expires_at") val expiresAt: String? = null,
    @Json(name = "courses") val course: Course? = null,
)

@JsonClass(generateAdapter = true)
data class EnrollmentInsertRequest(
    @Json(name = "user_id") val userId: String,
    @Json(name = "course_id") val courseId: String,
)

@JsonClass(generateAdapter = true)
data class LessonProgress(
    @Json(name = "user_id") val userId: String,
    @Json(name = "lesson_id") val lessonId: String,
    @Json(name = "last_position_seconds") val lastPositionSeconds: Int = 0,
    @Json(name = "completed_at") val completedAt: String? = null,
)

@JsonClass(generateAdapter = true)
data class LiveWebinar(
    @Json(name = "id") val id: String,
    @Json(name = "course_id") val courseId: String? = null,
    @Json(name = "title") val title: String,
    @Json(name = "join_url") val joinUrl: String? = null,
    @Json(name = "scheduled_at") val scheduledAt: String? = null,
    @Json(name = "level_restriction") val levelRestriction: String? = null,
)

@JsonClass(generateAdapter = true)
data class LiveWebinarInsertRequest(
    @Json(name = "course_id") val courseId: String,
    @Json(name = "title") val title: String,
    @Json(name = "join_url") val joinUrl: String,
    @Json(name = "scheduled_at") val scheduledAt: String,
)

@JsonClass(generateAdapter = true)
data class CommunityPost(
    @Json(name = "id") val id: String,
    @Json(name = "user_id") val userId: String? = null,
    @Json(name = "body") val body: String? = null,
    @Json(name = "created_at") val createdAt: String? = null,
)

@JsonClass(generateAdapter = true)
data class CommunityPostInsertRequest(
    @Json(name = "user_id") val userId: String,
    @Json(name = "body") val body: String,
)

@JsonClass(generateAdapter = true)
data class Coupon(
    @Json(name = "code") val code: String,
    @Json(name = "discount_type") val discountType: String,
    @Json(name = "value") val value: Double,
    @Json(name = "expires_at") val expiresAt: String? = null,
    @Json(name = "usage_limit") val usageLimit: Int? = null,
    @Json(name = "used_count") val usedCount: Int = 0,
    @Json(name = "course_id") val courseId: String? = null,
)

@JsonClass(generateAdapter = true)
data class OrderRecord(
    @Json(name = "id") val id: String? = null,
    @Json(name = "user_id") val userId: String? = null,
    @Json(name = "course_id") val courseId: String? = null,
    @Json(name = "coupon_code") val couponCode: String? = null,
    @Json(name = "amount") val amount: Double = 0.0,
    @Json(name = "status") val status: String = "created",
    @Json(name = "created_at") val createdAt: String? = null,
)

@JsonClass(generateAdapter = true)
data class CrmLead(
    @Json(name = "id") val id: String,
    @Json(name = "full_name") val fullName: String? = null,
    @Json(name = "email") val email: String? = null,
    @Json(name = "phone") val phone: String? = null,
    @Json(name = "interested_course") val interestedCourse: String? = null,
    @Json(name = "source") val source: String? = null,
    @Json(name = "assigned_to") val assignedTo: String? = null,
    @Json(name = "status") val status: String = "New",
    @Json(name = "follow_up_date") val followUpDate: String? = null,
    @Json(name = "notes") val notes: String? = null,
    @Json(name = "created_at") val createdAt: String? = null,
)

@JsonClass(generateAdapter = true)
data class CrmLeadUpdateRequest(
    @Json(name = "status") val status: String,
    @Json(name = "notes") val notes: String?,
    @Json(name = "follow_up_date") val followUpDate: String?,
)

@JsonClass(generateAdapter = true)
data class CrmLeadInsertRequest(
    @Json(name = "full_name") val fullName: String,
    @Json(name = "email") val email: String?,
    @Json(name = "phone") val phone: String?,
    @Json(name = "interested_course") val interestedCourse: String?,
    @Json(name = "source") val source: String = "Android App",
    @Json(name = "status") val status: String = "New",
    @Json(name = "notes") val notes: String? = null,
)

data class AdminDashboardStats(
    val revenueInr: Double = 0.0,
    val totalStudents: Int = 0,
    val totalEnrollments: Int = 0,
    val newLeads: Int = 0,
)

// Auth DTOs
@JsonClass(generateAdapter = true)
data class PasswordLoginRequest(
    @Json(name = "email") val email: String,
    @Json(name = "password") val password: String,
)

@JsonClass(generateAdapter = true)
data class RefreshTokenRequest(
    @Json(name = "refresh_token") val refreshToken: String,
)

@JsonClass(generateAdapter = true)
data class SignUpRequest(
    @Json(name = "email") val email: String,
    @Json(name = "password") val password: String,
    @Json(name = "data") val data: Map<String, String> = emptyMap(),
)

@JsonClass(generateAdapter = true)
data class RecoverPasswordRequest(
    @Json(name = "email") val email: String,
)

@JsonClass(generateAdapter = true)
data class AuthUserDto(
    @Json(name = "id") val id: String,
    @Json(name = "email") val email: String? = null,
)

@JsonClass(generateAdapter = true)
data class AuthSessionResponse(
    @Json(name = "access_token") val accessToken: String? = null,
    @Json(name = "refresh_token") val refreshToken: String? = null,
    @Json(name = "user") val user: AuthUserDto? = null,
)

@JsonClass(generateAdapter = true)
data class BackendCreateOrderRequest(
    @Json(name = "courseId") val courseId: String,
    @Json(name = "coupon") val coupon: String = "",
    @Json(name = "preview") val preview: Boolean = false,
)

@JsonClass(generateAdapter = true)
data class BackendCreateOrderResponse(
    @Json(name = "free") val free: Boolean? = null,
    @Json(name = "total") val total: Double? = null,
    @Json(name = "key") val key: String? = null,
    @Json(name = "orderId") val orderId: String? = null,
    @Json(name = "error") val error: String? = null,
)

@JsonClass(generateAdapter = true)
data class SignedVideoResponse(
    @Json(name = "src") val src: String? = null,
    @Json(name = "watermark") val watermark: String? = null,
    @Json(name = "error") val error: String? = null,
)

data class CheckoutQuote(
    val course: Course,
    val appliedCoupon: String? = null,
    val discountAmount: Double = 0.0,
    val finalTotal: Double = course.price,
)

data class TutorMessage(
    val id: String,
    val isFromStudent: Boolean,
    val text: String,
    val timestampLabel: String,
)
