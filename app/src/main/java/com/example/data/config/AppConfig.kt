package com.example.data.config

import com.example.BuildConfig

object AppConfig {
    private const val FALLBACK_BASE_URL = "https://placeholder.supabase.co/"

    val supabaseUrl: String
        get() = BuildConfig.SUPABASE_URL.trim().removeSuffix("/")

    val supabaseAnonKey: String
        get() = BuildConfig.SUPABASE_ANON_KEY.trim()

    val apiBaseUrl: String
        get() = BuildConfig.API_BASE_URL.trim().removeSuffix("/")

    val defaultBunnyLibraryId: String
        get() = BuildConfig.BUNNY_LIBRARY_ID.trim().takeUnless { it.startsWith("YOUR_", ignoreCase = true) }.orEmpty()

    val defaultBunnyCdnHostname: String
        get() = BuildConfig.BUNNY_CDN_HOSTNAME.trim().takeUnless { it.startsWith("YOUR_", ignoreCase = true) }.orEmpty()

    val defaultRazorpayKeyId: String
        get() = BuildConfig.RAZORPAY_KEY_ID.trim().takeUnless { it.startsWith("YOUR_", ignoreCase = true) }.orEmpty()

    val isSupabaseConfigured: Boolean
        get() = supabaseUrl.startsWith("https://") &&
            !supabaseUrl.contains("your-project-ref", ignoreCase = true) &&
            !supabaseUrl.contains("placeholder", ignoreCase = true) &&
            supabaseAnonKey.isNotBlank() &&
            !supabaseAnonKey.startsWith("YOUR_", ignoreCase = true)

    val isBackendApiConfigured: Boolean
        get() = apiBaseUrl.startsWith("https://") &&
            !apiBaseUrl.contains("example.com", ignoreCase = true)

    fun normalizedSupabaseBaseUrl(): String {
        val raw = supabaseUrl
        if (!raw.startsWith("https://") && !raw.startsWith("http://")) {
            return FALLBACK_BASE_URL
        }
        return if (raw.endsWith("/")) raw else "$raw/"
    }

    fun isSafeExternalUrl(url: String?): Boolean {
        if (url.isNullOrBlank()) return false
        val trimmed = url.trim()
        return trimmed.startsWith("https://", ignoreCase = true)
    }

    fun isAllowedVideoEmbedUrl(url: String?): Boolean {
        if (url.isNullOrBlank()) return false
        val lower = url.trim().lowercase()
        if (!lower.startsWith("https://")) return false
        return lower.startsWith("https://iframe.mediadelivery.net/") ||
            lower.startsWith("https://www.youtube-nocookie.com/embed/") ||
            lower.startsWith("https://www.youtube.com/embed/") ||
            lower.contains(".b-cdn.net/")
    }
}
