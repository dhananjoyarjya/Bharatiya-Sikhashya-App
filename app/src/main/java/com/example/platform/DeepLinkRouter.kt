package com.example.platform

import android.net.Uri
import java.net.URI
import java.net.URLDecoder

sealed interface DeepLinkTarget {
    data class CoursePlayer(val courseId: String, val lessonId: String? = null) : DeepLinkTarget
    data class Checkout(val courseId: String) : DeepLinkTarget
    data object AiTutor : DeepLinkTarget
    data object RolePortal : DeepLinkTarget
    data object Login : DeepLinkTarget
    data object Explore : DeepLinkTarget
}

object DeepLinkRouter {
    private val SAFE_ID_REGEX = Regex("^[a-zA-Z0-9_-]{2,80}$")

    fun parse(uri: Uri?): DeepLinkTarget? = parseUrl(uri?.toString())

    fun parseUrl(raw: String?): DeepLinkTarget? {
        if (raw.isNullOrBlank()) return null
        val parsed = runCatching { URI(raw.trim()) }.getOrNull() ?: return null
        val scheme = parsed.scheme?.lowercase() ?: return null
        val host = parsed.host?.lowercase().orEmpty()
        val segments = (parsed.rawPath ?: "")
            .split("/")
            .filter { it.isNotBlank() }
            .map { runCatching { URLDecoder.decode(it, "UTF-8") }.getOrDefault(it) }
        val queryMap = parseQueryParams(parsed.rawQuery)

        return when (scheme) {
            "bharatiyashiksha" -> parseCustomScheme(host, segments, queryMap)
            "https" -> if (host == "bharatiyashiksha.in" || host == "www.bharatiyashiksha.in") {
                parseHttpsLink(segments, queryMap)
            } else null
            else -> null
        }
    }

    private fun parseCustomScheme(
        host: String,
        segments: List<String>,
        query: Map<String, String>,
    ): DeepLinkTarget? {
        return when (host) {
            "course", "courses" -> {
                val id = segments.firstOrNull()?.takeIf { isValidId(it) } ?: return null
                val lessonId = query["lesson"]?.takeIf { isValidId(it) }
                DeepLinkTarget.CoursePlayer(courseId = id, lessonId = lessonId)
            }
            "checkout" -> {
                val id = segments.firstOrNull()?.takeIf { isValidId(it) }
                    ?: query["course"]?.takeIf { isValidId(it) }
                    ?: return null
                DeepLinkTarget.Checkout(courseId = id)
            }
            "tutor", "ai-tutor" -> DeepLinkTarget.AiTutor
            "portal", "admin", "teacher", "employee" -> DeepLinkTarget.RolePortal
            "login", "account" -> DeepLinkTarget.Login
            "explore", "home" -> DeepLinkTarget.Explore
            else -> null
        }
    }

    private fun parseHttpsLink(
        segments: List<String>,
        query: Map<String, String>,
    ): DeepLinkTarget? {
        if (segments.isEmpty()) return DeepLinkTarget.Explore
        return when {
            segments.size >= 3 && segments[0] == "student" && segments[1] == "courses" -> {
                val id = segments[2].takeIf { isValidId(it) } ?: return null
                val lessonId = query["lesson"]?.takeIf { isValidId(it) }
                DeepLinkTarget.CoursePlayer(courseId = id, lessonId = lessonId)
            }
            segments[0] == "checkout" -> {
                val id = query["course"]?.takeIf { isValidId(it) }
                    ?: segments.getOrNull(1)?.takeIf { isValidId(it) }
                    ?: return null
                DeepLinkTarget.Checkout(courseId = id)
            }
            segments[0] == "login" -> DeepLinkTarget.Login
            segments[0] == "admin" || segments[0] == "teacher" || segments[0] == "employee" -> DeepLinkTarget.RolePortal
            else -> DeepLinkTarget.Explore
        }
    }

    private fun parseQueryParams(rawQuery: String?): Map<String, String> {
        if (rawQuery.isNullOrBlank()) return emptyMap()
        return rawQuery.split("&")
            .mapNotNull { part ->
                val idx = part.indexOf('=')
                if (idx <= 0) null
                else {
                    val k = runCatching { URLDecoder.decode(part.substring(0, idx), "UTF-8") }.getOrDefault("")
                    val v = runCatching { URLDecoder.decode(part.substring(idx + 1), "UTF-8") }.getOrDefault("")
                    if (k.isBlank()) null else k to v
                }
            }
            .toMap()
    }

    fun isValidId(value: String): Boolean = SAFE_ID_REGEX.matches(value)
}
