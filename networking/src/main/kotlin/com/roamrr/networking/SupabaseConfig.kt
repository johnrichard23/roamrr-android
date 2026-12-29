package com.roamrr.networking

import java.net.URI

/**
 * The Supabase address and public anon key the app was built with.
 */
data class SupabaseConfig(
    val url: URI,
    val anonKey: String
) {
    companion object {
        private val LOCAL_HOSTS = setOf("127.0.0.1", "localhost", "10.0.2.2")

        /**
         * Validates and builds a [SupabaseConfig]. Returns `null` when a value is blank,
         * looks like a placeholder, or uses plain HTTP for a non-local host.
         */
        fun parse(rawUrl: String?, rawAnonKey: String?): SupabaseConfig? {
            val urlText = rawUrl?.trim().orEmpty()
            val keyText = rawAnonKey?.trim().orEmpty()
            if (urlText.isEmpty() || keyText.isEmpty()) return null
            if (urlText.startsWith("$(") || keyText.startsWith("$(")) return null
            if (keyText.startsWith("paste-")) return null

            val uri = runCatching { URI(urlText) }.getOrNull() ?: return null
            val scheme = uri.scheme?.lowercase() ?: return null
            val host = uri.host?.lowercase() ?: return null

            val isLocal = host in LOCAL_HOSTS
            if (scheme != "https" && !(scheme == "http" && isLocal)) return null

            return SupabaseConfig(url = uri, anonKey = keyText)
        }
    }
}
