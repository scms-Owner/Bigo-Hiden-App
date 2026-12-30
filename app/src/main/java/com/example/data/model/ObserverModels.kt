package com.example.data.model

enum class AppLanguage(val code: String) {
    BN("bn"),
    EN("en");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: BN
    }
}

enum class SearchMode {
    BIGO_ID,
    ROOM_ID,
}

enum class InputKind {
    BIGO_ID,
    CUSTOM_BIGO_ID,
    ROOM_ID,
    EMPTY,
    INVALID,
}

data class ParsedBigoInput(
    val rawInput: String,
    val kind: InputKind,
    val bigoId: String? = null,
    val roomId: String? = null,
    val inviteCode: String? = null,
    val normalizedUrl: String? = null,
    val shortLinkCode: String? = null,
    val validationErrorKey: String? = null,
) {
    val isValid: Boolean
        get() = kind == InputKind.BIGO_ID ||
            kind == InputKind.CUSTOM_BIGO_ID ||
            kind == InputKind.ROOM_ID

    val primaryKey: String
        get() = when {
            kind == InputKind.ROOM_ID && !roomId.isNullOrBlank() -> "room:$roomId"
            !bigoId.isNullOrBlank() -> "id:${bigoId.lowercase()}"
            else -> "raw:${rawInput.trim().lowercase()}"
        }
}

enum class ConnectionTransport {
    WIFI,
    CELLULAR,
    ETHERNET,
    OTHER,
    NONE,
}

data class NetworkStatus(
    val isConnected: Boolean = false,
    val transport: ConnectionTransport = ConnectionTransport.NONE,
    val isValidated: Boolean = false,
)

enum class LookupStatus {
    PUBLIC_METADATA_FETCHED,
    RESTRICTED_OR_REDIRECT_ONLY,
    NOT_FOUND,
    HTTP_ERROR,
    TIMEOUT,
    OFFLINE,
    UNSUPPORTED_HOST,
    INVALID_INPUT,
}

data class PublicRoomSnapshot(
    val roomKey: String,
    val queryText: String,
    val inputKind: InputKind,
    val bigoId: String? = null,
    val roomId: String? = null,
    val inviteCode: String? = null,
    val inviteUrl: String? = null,
    val resolvedUrl: String? = null,
    val publicTitle: String? = null,
    val publicDescription: String? = null,
    val previewImageUrl: String? = null,
    val canonicalUrl: String? = null,
    val httpStatusCode: Int? = null,
    val latencyMs: Long? = null,
    val checkedAtMillis: Long = System.currentTimeMillis(),
    val lookupStatus: LookupStatus = LookupStatus.RESTRICTED_OR_REDIRECT_ONLY,
    val redirectCount: Int = 0,
    val errorDetail: String? = null,
    // Strictly truthful capability flags: no unauthorized access or fabricated data
    val authorizedLiveVideoAvailable: Boolean = false,
    val authorizedLiveAudioAvailable: Boolean = false,
    val authorizedViewerCountAvailable: Boolean = false,
    val authorizedCommentsAvailable: Boolean = false,
    val authorizedGuestSeatsAvailable: Boolean = false,
) {
    val displayTitle: String?
        get() = publicTitle?.takeIf { it.isNotBlank() }

    val displayShareUrl: String
        get() = resolvedUrl
            ?: canonicalUrl
            ?: inviteUrl
            ?: bigoId?.let { "https://www.bigo.tv/$it" }
            ?: roomId?.let { "https://www.bigo.tv/$it" }
            ?: ""

    val displayIdentifier: String
        get() = bigoId
            ?: roomId
            ?: queryText
}
