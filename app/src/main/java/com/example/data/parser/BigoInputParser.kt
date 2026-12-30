package com.example.data.parser

import com.example.data.model.InputKind
import com.example.data.model.ParsedBigoInput
import com.example.data.model.SearchMode
import java.net.URI

/**
 * Pure Kotlin parser & HTTPS allowlist validator for numeric BIGO IDs (e.g. 1145460024),
 * custom alphanumeric BIGO IDs with dots/underscores/hyphens (e.g. khan.2......, Nirob.Prothik),
 * and numeric Room IDs.
 */
object BigoInputParser {

    val ALLOWED_HOSTS: Set<String> = setOf(
        "www.bigo.tv",
        "bigo.tv",
        "m.bigo.tv",
        "s.bigo.tv",
        "slink.bigovideo.tv",
        "bigovideo.tv",
        "www.bigovideo.tv",
    )

    private val NUMERIC_ID_REGEX = Regex("""^\d{4,20}$""")
    // Supports real BIGO custom IDs including letters, digits, dots, underscores, and hyphens
    // while disallowing path traversal ("/"), spaces, quotes, or query injection characters.
    private val CUSTOM_BIGO_ID_REGEX = Regex("""^[A-Za-z0-9._-]{3,40}$""")
    private val BIGO_TV_ID_PATH_REGEX = Regex("""^/(?:[a-z]{2}/)?([A-Za-z0-9._-]{3,40})/?$""", RegexOption.IGNORE_CASE)
    private val BIGO_USER_PATH_REGEX = Regex("""^/(?:user|room|live)/([A-Za-z0-9._-]{3,40})/?$""", RegexOption.IGNORE_CASE)

    fun isAllowedHost(host: String?): Boolean {
        if (host.isNullOrBlank()) return false
        val normalized = host.trim().lowercase().removeSuffix(".")
        return normalized in ALLOWED_HOSTS ||
            normalized == "bigo.tv" ||
            normalized.endsWith(".bigo.tv") ||
            normalized == "bigovideo.tv" ||
            normalized.endsWith(".bigovideo.tv")
    }

    fun isAllowedHttpsUrl(url: String?): Boolean {
        if (url.isNullOrBlank()) return false
        return try {
            val uri = URI(url.trim())
            uri.scheme.equals("https", ignoreCase = true) && isAllowedHost(uri.host)
        } catch (_: Exception) {
            false
        }
    }

    fun parse(
        rawIdInput: String,
        mode: SearchMode = SearchMode.BIGO_ID,
    ): ParsedBigoInput {
        val cleaned = rawIdInput.trim()
        if (cleaned.isEmpty()) {
            return ParsedBigoInput(
                rawInput = "",
                kind = InputKind.EMPTY,
                validationErrorKey = "empty_input",
            )
        }

        // Prevent whitespace, slashes, scheme prefixes, or path traversal sequences inside an ID
        if (cleaned.contains("://") || cleaned.contains('/') || cleaned.contains('?') || cleaned.contains('#')) {
            // Gracefully accept only if the user pasted an official BIGO HTTPS URL via Android Share
            val extracted = extractIdFromOfficialUrl(cleaned)
            if (extracted != null) {
                return buildParsedId(extracted, mode)
            }
            return ParsedBigoInput(
                rawInput = cleaned,
                kind = InputKind.INVALID,
                validationErrorKey = "invalid_id",
            )
        }

        return buildParsedId(cleaned, mode)
    }

    private fun buildParsedId(
        id: String,
        mode: SearchMode,
    ): ParsedBigoInput {
        val trimmed = id.trim()

        // Guard against purely dots or illegal characters
        val hasAlphanumeric = trimmed.any { it.isLetterOrDigit() }
        if (!hasAlphanumeric || trimmed.contains("..") && trimmed.all { it == '.' } || trimmed.contains(Regex("""\s"""))) {
            return ParsedBigoInput(
                rawInput = trimmed,
                kind = InputKind.INVALID,
                validationErrorKey = "invalid_id",
            )
        }

        return when (mode) {
            SearchMode.ROOM_ID -> {
                if (!NUMERIC_ID_REGEX.matches(trimmed)) {
                    ParsedBigoInput(
                        rawInput = trimmed,
                        kind = InputKind.INVALID,
                        validationErrorKey = "invalid_room_id",
                    )
                } else {
                    ParsedBigoInput(
                        rawInput = trimmed,
                        kind = InputKind.ROOM_ID,
                        roomId = trimmed,
                        normalizedUrl = buildPublicProfileUrl(trimmed),
                    )
                }
            }
            SearchMode.BIGO_ID -> {
                when {
                    NUMERIC_ID_REGEX.matches(trimmed) -> {
                        ParsedBigoInput(
                            rawInput = trimmed,
                            kind = InputKind.BIGO_ID,
                            bigoId = trimmed,
                            inviteCode = trimmed,
                            normalizedUrl = buildPublicProfileUrl(trimmed),
                        )
                    }
                    CUSTOM_BIGO_ID_REGEX.matches(trimmed) -> {
                        ParsedBigoInput(
                            rawInput = trimmed,
                            kind = InputKind.CUSTOM_BIGO_ID,
                            bigoId = trimmed,
                            inviteCode = trimmed,
                            normalizedUrl = buildPublicProfileUrl(trimmed),
                        )
                    }
                    else -> {
                        ParsedBigoInput(
                            rawInput = trimmed,
                            kind = InputKind.INVALID,
                            validationErrorKey = "invalid_id",
                        )
                    }
                }
            }
        }
    }

    fun buildPublicProfileUrl(bigoId: String): String {
        // RFC 3986 unreserved characters (A-Z, a-z, 0-9, -, ., _, ~) stay literal inside URL paths
        return "https://www.bigo.tv/$bigoId"
    }

    private fun extractIdFromOfficialUrl(text: String): String? {
        return try {
            val uri = URI(text.trim())
            if (!isAllowedHost(uri.host)) return null
            val (bigoId, roomId) = extractIdsFromResolvedUrl(uri.toString())
            bigoId ?: roomId
        } catch (_: Exception) {
            null
        }
    }

    fun extractIdsFromResolvedUrl(url: String): Pair<String?, String?> {
        return try {
            val uri = URI(url)
            val params = parseQueryParams(uri.rawQuery)
            val path = uri.path ?: ""
            val bigoId = (
                params["bigoid"]
                    ?: params["bigo_id"]
                    ?: params["siteid"]
                    ?: params["uid"]
                    ?: params["userid"]
                    ?: BIGO_USER_PATH_REGEX.find(path)?.groupValues?.get(1)
                    ?: BIGO_TV_ID_PATH_REGEX.find(path)?.groupValues?.get(1)
                )?.takeIf { CUSTOM_BIGO_ID_REGEX.matches(it) && it.any { c -> c.isLetterOrDigit() } }
            val roomId = (
                params["roomid"]
                    ?: params["room_id"]
                    ?: params["sid"]
                )?.takeIf { NUMERIC_ID_REGEX.matches(it) }
            bigoId to roomId
        } catch (_: Exception) {
            null to null
        }
    }

    private fun parseQueryParams(rawQuery: String?): Map<String, String> {
        if (rawQuery.isNullOrBlank()) return emptyMap()
        return rawQuery.split('&')
            .mapNotNull { pair ->
                val idx = pair.indexOf('=')
                if (idx <= 0) null
                else pair.substring(0, idx).lowercase() to pair.substring(idx + 1)
            }
            .toMap()
    }
}
