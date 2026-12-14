package com.example.data.repository

import com.example.data.model.Course
import com.example.data.model.UserProfile
import kotlinx.coroutines.delay

/**
 * Single AI interface routing all Bharatiya Shiksha AI Study Tutor requests.
 * Currently backed by [PlaceholderAiTutorRepository] because Firebase AI Logic
 * provisioning was declined. When Firebase AI Logic is enabled, swap this
 * implementation for a Firebase.ai-backed repository without touching UI code.
 */
interface AiTutorRepository {
    val isLiveAiEnabled: Boolean
    suspend fun askTutor(
        prompt: String,
        student: UserProfile?,
        activeCourses: List<Course>,
    ): String
}

class PlaceholderAiTutorRepository : AiTutorRepository {
    override val isLiveAiEnabled: Boolean = false

    override suspend fun askTutor(
        prompt: String,
        student: UserProfile?,
        activeCourses: List<Course>,
    ): String {
        delay(450)
        val clean = prompt.trim()
        val lower = clean.lowercase()
        val courseList = activeCourses.take(3).joinToString(", ") { it.title }
            .ifBlank { "Class 10 Mathematics, Spoken English" }
        val greeting = student?.fullName?.takeIf { it.isNotBlank() }?.let { "Namaste $it" } ?: "Namaste"

        val body = when {
            lower.contains("plan") || lower.contains("schedule") || lower.contains("study") ->
                "Here is a sample 3-step study routine for $courseList:\n" +
                    "1. Watch one 15-minute video lesson with active note-taking.\n" +
                    "2. Revise key formulas or vocabulary from the lesson PDF notes.\n" +
                    "3. Complete the chapter check to keep your daily streak growing."

            lower.contains("quiz") || lower.contains("practice") || lower.contains("test") ->
                "Sample practice check:\n" +
                    "• Question: Break down your current chapter's core concept into 3 steps and explain why step 2 depends on step 1.\n" +
                    "• Tip: Mark lessons complete in your Course Player to unlock drip-gated assessments."

            lower.contains("math") || lower.contains("equation") || lower.contains("algebra") ->
                "Sample Math Breakdown:\n" +
                    "• Identify the knowns and unknowns first.\n" +
                    "• Simplify both sides step by step before substituting values.\n" +
                    "• Double-check units and boundary conditions at the end."

            lower.contains("english") || lower.contains("speak") || lower.contains("grammar") ->
                "Sample Spoken English Coaching:\n" +
                    "• Practice 5 minutes of aloud shadowing from today's lesson.\n" +
                    "• Focus on clear sentence rhythm (Subject → Verb → Object) before speed.\n" +
                    "• Record one 60-second summary of what you learned today."

            else ->
                "$greeting! Here is a sample study guide for \"$clean\" across your catalog ($courseList):\n" +
                    "• Start with the core concept summary in your active chapter.\n" +
                    "• Review the lesson video at 1x speed and bookmark tricky timestamps.\n" +
                    "• Try summarizing the concept in two simple sentences."
        }

        return "[Sample Tutor Response — Firebase AI Logic Disabled]\n\n$body"
    }
}
