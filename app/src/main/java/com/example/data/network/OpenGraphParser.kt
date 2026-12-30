package com.example.data.network

/**
 * Lightweight, dependency-free HTML Open Graph metadata parser for public link previews.
 */
object OpenGraphParser {

    data class OgMetadata(
        val title: String? = null,
        val description: String? = null,
        val image: String? = null,
        val url: String? = null,
    )

    private val META_TAG_REGEX = Regex("""<meta\s+[^>]*>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
    private val ATTR_REGEX = Regex("""([a-zA-Z_:.-]+)\s*=\s*(?:"([^"]*)"|'([^']*)'|([^\s"'=<>`]+))""")
    private val TITLE_TAG_REGEX = Regex("""<title[^>]*>(.*?)</title>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))

    fun parse(html: String): OgMetadata {
        if (html.isBlank()) return OgMetadata()

        var title: String? = null
        var description: String? = null
        var image: String? = null
        var url: String? = null

        for (match in META_TAG_REGEX.findAll(html)) {
            val tag = match.value
            val attrs = mutableMapOf<String, String>()
            for (attrMatch in ATTR_REGEX.findAll(tag)) {
                val key = attrMatch.groupValues[1].lowercase()
                val value = attrMatch.groupValues[2]
                    .ifEmpty { attrMatch.groupValues[3] }
                    .ifEmpty { attrMatch.groupValues[4] }
                attrs[key] = value
            }
            val prop = (attrs["property"] ?: attrs["name"])?.lowercase() ?: continue
            val content = decodeEntities(attrs["content"].orEmpty()).trim()
            if (content.isBlank()) continue

            when (prop) {
                "og:title", "twitter:title" -> if (title == null) title = content.take(180)
                "og:description", "twitter:description", "description" -> if (description == null) description = content.take(400)
                "og:image", "twitter:image" -> if (image == null) image = content.take(512)
                "og:url" -> if (url == null) url = content.take(512)
            }
        }

        if (title == null) {
            val fallbackTitle = TITLE_TAG_REGEX.find(html)?.groupValues?.get(1)
                ?.let { decodeEntities(it).replace(Regex("""\s+"""), " ").trim() }
            if (!fallbackTitle.isNullOrBlank()) {
                title = fallbackTitle.take(180)
            }
        }

        return OgMetadata(
            title = title,
            description = description,
            image = image,
            url = url,
        )
    }

    internal fun decodeEntities(input: String): String {
        if (!input.contains('&')) return input
        return input
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&apos;", "'")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&nbsp;", " ")
            .replace(Regex("""&#(\d+);""")) { m ->
                m.groupValues[1].toIntOrNull()?.toChar()?.toString() ?: m.value
            }
            .replace(Regex("""&#x([0-9a-fA-F]+);""")) { m ->
                m.groupValues[1].toIntOrNull(16)?.toChar()?.toString() ?: m.value
            }
    }
}
