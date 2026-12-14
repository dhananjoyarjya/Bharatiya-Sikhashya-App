package com.example

import androidx.compose.ui.graphics.Color
import com.example.data.config.AppConfig
import com.example.data.model.Course
import com.example.data.repository.PlaceholderAiTutorRepository
import com.example.platform.DeepLinkRouter
import com.example.platform.DeepLinkTarget
import com.example.platform.MediaFileHelper
import com.example.ui.components.formatInr
import com.example.ui.theme.BrandSaffron
import com.example.ui.theme.parseBrandColor
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BharatiyaCoreLogicTest {

    @Test
    fun `custom scheme deep links route accurately`() {
        assertEquals(
            DeepLinkTarget.CoursePlayer(courseId = "class-10-maths", lessonId = "lesson_01"),
            DeepLinkRouter.parseUrl("bharatiyashiksha://course/class-10-maths?lesson=lesson_01"),
        )
        assertEquals(
            DeepLinkTarget.Checkout(courseId = "course_42"),
            DeepLinkRouter.parseUrl("bharatiyashiksha://checkout/course_42"),
        )
        assertEquals(DeepLinkTarget.AiTutor, DeepLinkRouter.parseUrl("bharatiyashiksha://tutor"))
        assertEquals(DeepLinkTarget.RolePortal, DeepLinkRouter.parseUrl("bharatiyashiksha://portal"))
    }

    @Test
    fun `https app links route accurately and reject untrusted hosts or traversal`() {
        assertEquals(
            DeepLinkTarget.CoursePlayer(courseId = "spoken-english", lessonId = null),
            DeepLinkRouter.parseUrl("https://bharatiyashiksha.in/student/courses/spoken-english"),
        )
        assertEquals(
            DeepLinkTarget.Checkout(courseId = "spoken-english"),
            DeepLinkRouter.parseUrl("https://bharatiyashiksha.in/checkout?course=spoken-english"),
        )
        assertNull(DeepLinkRouter.parseUrl("https://evil.example.com/student/courses/abc"))
        assertNull(DeepLinkRouter.parseUrl("bharatiyashiksha://course/..%2Fetc%2Fpasswd"))
        assertNull(DeepLinkRouter.parseUrl("javascript:alert(1)"))
    }

    @Test
    fun `media filename sanitizer strips unsafe characters`() {
        assertEquals("homework_notes_1.pdf", MediaFileHelper.sanitizeFileName("homework notes 1.pdf"))
        assertEquals(".._.._secret.png", MediaFileHelper.sanitizeFileName("../../secret.png"))
    }

    @Test
    fun `video embed allowlist blocks unsafe schemes and untrusted hosts`() {
        assertTrue(AppConfig.isAllowedVideoEmbedUrl("https://iframe.mediadelivery.net/embed/841876/vid123"))
        assertTrue(AppConfig.isAllowedVideoEmbedUrl("https://www.youtube-nocookie.com/embed/dQw4w9WgXcQ"))
        assertFalse(AppConfig.isAllowedVideoEmbedUrl("http://iframe.mediadelivery.net/embed/841876/vid123"))
        assertFalse(AppConfig.isAllowedVideoEmbedUrl("javascript:alert(1)"))
        assertFalse(AppConfig.isAllowedVideoEmbedUrl("https://untrusted.example.com/embed/123"))
    }

    @Test
    fun `inr formatter and brand hex parser work reliably`() {
        assertEquals("Free", formatInr(0.0))
        assertEquals("₹1,499", formatInr(1499.0))
        assertEquals(Color(0xFFFF6B00), parseBrandColor("#FF6B00", BrandSaffron))
        assertEquals(BrandSaffron, parseBrandColor("not-a-hex", BrandSaffron))
    }

    @Test
    fun `placeholder ai tutor returns labeled sample study plan`() = runTest {
        val repo = PlaceholderAiTutorRepository()
        assertFalse(repo.isLiveAiEnabled)
        val reply = repo.askTutor(
            prompt = "Create a study plan",
            student = null,
            activeCourses = listOf(Course(id = "1", title = "Class 10 Mathematics")),
        )
        assertTrue(reply.contains("Sample Tutor Response"))
        assertTrue(reply.contains("Class 10 Mathematics"))
    }
}
