package com.example.data.network

import com.example.data.model.LookupStatus
import com.example.data.model.ParsedBigoInput
import com.example.data.model.PublicRoomSnapshot
import com.example.data.parser.BigoInputParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.URI
import java.util.concurrent.TimeUnit

/**
 * Looks up public BIGO ID profile pages (https://www.bigo.tv/<bigoId>) and extracts
 * standard Open Graph metadata (og:title, og:description, og:image, og:url, <title>).
 *
 * Strictly NO invented/private APIs, NO anti-bot bypass, NO stream decryption,
 * and NO fabricated live room metrics.
 */
class BigoPublicResolver(
    private val client: OkHttpClient = defaultHttpClient(),
) {

    suspend fun resolvePublicRoom(parsed: ParsedBigoInput): PublicRoomSnapshot =
        withContext(Dispatchers.IO) {
            if (!parsed.isValid) {
                return@withContext PublicRoomSnapshot(
                    roomKey = parsed.primaryKey,
                    queryText = parsed.rawInput,
                    inputKind = parsed.kind,
                    lookupStatus = LookupStatus.INVALID_INPUT,
                    errorDetail = parsed.validationErrorKey,
                )
            }

            val initialUrl = parsed.normalizedUrl ?: return@withContext PublicRoomSnapshot(
                roomKey = parsed.primaryKey,
                queryText = parsed.rawInput,
                inputKind = parsed.kind,
                bigoId = parsed.bigoId,
                roomId = parsed.roomId,
                lookupStatus = LookupStatus.INVALID_INPUT,
                errorDetail = "invalid_id",
            )

            val startNs = System.nanoTime()
            var currentUrl = initialUrl
            var redirectCount = 0
            val maxRedirects = 5
            var detectedBigoId = parsed.bigoId
            var detectedRoomId = parsed.roomId

            try {
                while (redirectCount <= maxRedirects) {
                    if (!BigoInputParser.isAllowedHttpsUrl(currentUrl)) {
                        return@withContext buildBaseSnapshot(parsed, detectedBigoId, detectedRoomId).copy(
                            resolvedUrl = currentUrl,
                            redirectCount = redirectCount,
                            latencyMs = elapsedMs(startNs),
                            lookupStatus = LookupStatus.UNSUPPORTED_HOST,
                            errorDetail = "redirect_blocked",
                        )
                    }

                    val request = Request.Builder()
                        .url(currentUrl)
                        .get()
                        .header("Accept", "text/html,application/xhtml+xml")
                        .header("Accept-Language", "en-US,en;q=0.9,bn;q=0.8")
                        .header("User-Agent", USER_AGENT)
                        .build()

                    client.newCall(request).execute().use { response ->
                        val code = response.code
                        if (code in 300..399) {
                            val location = response.header("Location")
                            if (location.isNullOrBlank()) {
                                return@withContext buildBaseSnapshot(parsed, detectedBigoId, detectedRoomId).copy(
                                    resolvedUrl = currentUrl,
                                    httpStatusCode = code,
                                    latencyMs = elapsedMs(startNs),
                                    redirectCount = redirectCount,
                                    lookupStatus = LookupStatus.RESTRICTED_OR_REDIRECT_ONLY,
                                )
                            }
                            val nextUrl = resolveRelativeUrl(currentUrl, location)
                            if (!BigoInputParser.isAllowedHttpsUrl(nextUrl)) {
                                return@withContext buildBaseSnapshot(parsed, detectedBigoId, detectedRoomId).copy(
                                    resolvedUrl = nextUrl ?: currentUrl,
                                    httpStatusCode = code,
                                    latencyMs = elapsedMs(startNs),
                                    redirectCount = redirectCount,
                                    lookupStatus = LookupStatus.RESTRICTED_OR_REDIRECT_ONLY,
                                )
                            }
                            val (rBigoId, rRoomId) = BigoInputParser.extractIdsFromResolvedUrl(nextUrl!!)
                            if (detectedBigoId == null && rBigoId != null) detectedBigoId = rBigoId
                            if (detectedRoomId == null && rRoomId != null) detectedRoomId = rRoomId
                            currentUrl = nextUrl
                            redirectCount++
                        } else {
                            val (uBigoId, uRoomId) = BigoInputParser.extractIdsFromResolvedUrl(currentUrl)
                            if (detectedBigoId == null && uBigoId != null) detectedBigoId = uBigoId
                            if (detectedRoomId == null && uRoomId != null) detectedRoomId = uRoomId

                            val latency = elapsedMs(startNs)
                            if (code == 404) {
                                return@withContext buildBaseSnapshot(parsed, detectedBigoId, detectedRoomId).copy(
                                    resolvedUrl = currentUrl,
                                    httpStatusCode = code,
                                    latencyMs = latency,
                                    redirectCount = redirectCount,
                                    lookupStatus = LookupStatus.NOT_FOUND,
                                    errorDetail = "HTTP 404",
                                )
                            }
                            if (code !in 200..299) {
                                return@withContext buildBaseSnapshot(parsed, detectedBigoId, detectedRoomId).copy(
                                    resolvedUrl = currentUrl,
                                    httpStatusCode = code,
                                    latencyMs = latency,
                                    redirectCount = redirectCount,
                                    lookupStatus = LookupStatus.HTTP_ERROR,
                                    errorDetail = "HTTP $code",
                                )
                            }

                            val contentType = response.header("Content-Type").orEmpty()
                            val htmlSnippet = if (contentType.contains("html", ignoreCase = true) || contentType.isBlank()) {
                                readBoundedBody(response.body?.byteStream())
                            } else {
                                ""
                            }

                            val og = OpenGraphParser.parse(htmlSnippet)
                            val safePreviewImg = og.image?.takeIf { it.startsWith("https://", ignoreCase = true) }
                            val safeCanonical = og.url?.takeIf { BigoInputParser.isAllowedHttpsUrl(it) }
                            if (safeCanonical != null) {
                                val (cBigoId, cRoomId) = BigoInputParser.extractIdsFromResolvedUrl(safeCanonical)
                                if (detectedBigoId == null && cBigoId != null) detectedBigoId = cBigoId
                                if (detectedRoomId == null && cRoomId != null) detectedRoomId = cRoomId
                            }

                            val hasPublicMeta = !og.title.isNullOrBlank() ||
                                !og.description.isNullOrBlank() ||
                                !safePreviewImg.isNullOrBlank()

                            return@withContext buildBaseSnapshot(parsed, detectedBigoId, detectedRoomId).copy(
                                resolvedUrl = currentUrl,
                                publicTitle = og.title,
                                publicDescription = og.description,
                                previewImageUrl = safePreviewImg,
                                canonicalUrl = safeCanonical,
                                httpStatusCode = code,
                                latencyMs = latency,
                                redirectCount = redirectCount,
                                lookupStatus = if (hasPublicMeta) {
                                    LookupStatus.PUBLIC_METADATA_FETCHED
                                } else {
                                    LookupStatus.RESTRICTED_OR_REDIRECT_ONLY
                                },
                            )
                        }
                    }
                }

                buildBaseSnapshot(parsed, detectedBigoId, detectedRoomId).copy(
                    resolvedUrl = currentUrl,
                    latencyMs = elapsedMs(startNs),
                    redirectCount = redirectCount,
                    lookupStatus = LookupStatus.RESTRICTED_OR_REDIRECT_ONLY,
                )
            } catch (_: SocketTimeoutException) {
                buildBaseSnapshot(parsed, detectedBigoId, detectedRoomId).copy(
                    resolvedUrl = currentUrl,
                    latencyMs = elapsedMs(startNs),
                    redirectCount = redirectCount,
                    lookupStatus = LookupStatus.TIMEOUT,
                    errorDetail = "timeout",
                )
            } catch (e: IOException) {
                buildBaseSnapshot(parsed, detectedBigoId, detectedRoomId).copy(
                    resolvedUrl = currentUrl,
                    latencyMs = elapsedMs(startNs),
                    redirectCount = redirectCount,
                    lookupStatus = LookupStatus.OFFLINE,
                    errorDetail = e.message?.take(120),
                )
            }
        }

    private fun buildBaseSnapshot(
        parsed: ParsedBigoInput,
        detectedBigoId: String?,
        detectedRoomId: String?,
    ): PublicRoomSnapshot = PublicRoomSnapshot(
        roomKey = parsed.primaryKey,
        queryText = parsed.rawInput,
        inputKind = parsed.kind,
        bigoId = detectedBigoId,
        roomId = detectedRoomId,
        inviteCode = parsed.bigoId ?: parsed.roomId,
        inviteUrl = parsed.normalizedUrl,
        checkedAtMillis = System.currentTimeMillis(),
    )

    private fun resolveRelativeUrl(baseUrl: String, location: String): String? {
        return try {
            URI(baseUrl).resolve(location.trim()).toString()
        } catch (_: Exception) {
            null
        }
    }

    private fun readBoundedBody(stream: java.io.InputStream?, maxBytes: Int = MAX_HTML_BYTES): String {
        if (stream == null) return ""
        val buffer = ByteArray(4096)
        val output = java.io.ByteArrayOutputStream()
        var total = 0
        while (total < maxBytes) {
            val read = stream.read(buffer, 0, minOf(buffer.size, maxBytes - total))
            if (read <= 0) break
            output.write(buffer, 0, read)
            total += read
        }
        return output.toString(Charsets.UTF_8.name())
    }

    private fun elapsedMs(startNs: Long): Long = ((System.nanoTime() - startNs) / 1_000_000L).coerceAtLeast(1L)

    companion object {
        private const val MAX_HTML_BYTES = 262_144 // 256 KB cap
        private const val USER_AGENT = "SohanBigoLiveObserver/1.0 (Android; Read-Only Public Lookup)"

        fun defaultHttpClient(): OkHttpClient = OkHttpClient.Builder()
            .followRedirects(false)
            .followSslRedirects(false)
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(12, TimeUnit.SECONDS)
            .callTimeout(20, TimeUnit.SECONDS)
            .build()
    }
}
