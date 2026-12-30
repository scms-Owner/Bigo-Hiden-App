package com.example

import com.example.data.model.InputKind
import com.example.data.model.SearchMode
import com.example.data.network.OpenGraphParser
import com.example.data.parser.BigoInputParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BigoParserAndOgTest {

    @Test
    fun parsesNumericBigoId() {
        val result = BigoInputParser.parse("1145460024")
        assertTrue(result.isValid)
        assertEquals(InputKind.BIGO_ID, result.kind)
        assertEquals("1145460024", result.bigoId)
        assertEquals("https://www.bigo.tv/1145460024", result.normalizedUrl)
    }

    @Test
    fun parsesCustomBigoIdWithMultipleDots() {
        val result = BigoInputParser.parse("khan.2......")
        assertTrue(result.isValid)
        assertEquals(InputKind.CUSTOM_BIGO_ID, result.kind)
        assertEquals("khan.2......", result.bigoId)
        assertEquals("https://www.bigo.tv/khan.2......", result.normalizedUrl)
    }

    @Test
    fun parsesCustomBigoIdWithMixedCaseAndDot() {
        val result = BigoInputParser.parse("Nirob.Prothik")
        assertTrue(result.isValid)
        assertEquals(InputKind.CUSTOM_BIGO_ID, result.kind)
        assertEquals("Nirob.Prothik", result.bigoId)
        assertEquals("https://www.bigo.tv/Nirob.Prothik", result.normalizedUrl)
    }

    @Test
    fun parsesRoomIdModeStrictlyNumeric() {
        val valid = BigoInputParser.parse("123456789", mode = SearchMode.ROOM_ID)
        assertTrue(valid.isValid)
        assertEquals(InputKind.ROOM_ID, valid.kind)
        assertEquals("123456789", valid.roomId)

        val invalid = BigoInputParser.parse("Nirob.Prothik", mode = SearchMode.ROOM_ID)
        assertFalse(invalid.isValid)
        assertEquals("invalid_room_id", invalid.validationErrorKey)
    }

    @Test
    fun extractsIdFromSharedOfficialUrlOnly() {
        val allowed = BigoInputParser.parse("https://www.bigo.tv/Nirob.Prothik")
        assertTrue(allowed.isValid)
        assertEquals("Nirob.Prothik", allowed.bigoId)

        val numericUrl = BigoInputParser.parse("https://www.bigo.tv/942297297")
        assertTrue(numericUrl.isValid)
        assertEquals("942297297", numericUrl.bigoId)
        assertEquals("https://www.bigo.tv/942297297", numericUrl.normalizedUrl)

        assertTrue(BigoInputParser.isAllowedHttpsUrl("https://live.bigo.tv/942297297"))
        assertFalse(BigoInputParser.isAllowedHttpsUrl("https://evilbigo.tv/942297297"))

        val blocked = BigoInputParser.parse("https://example.com/fake-room")
        assertFalse(blocked.isValid)
        assertFalse(BigoInputParser.isAllowedHttpsUrl("http://www.bigo.tv/1145460024"))
    }

    @Test
    fun rejectsEmptyDotsOnlyAndWhitespace() {
        assertEquals(InputKind.EMPTY, BigoInputParser.parse("   ").kind)
        assertFalse(BigoInputParser.parse("......").isValid)
        assertFalse(BigoInputParser.parse("hello world").isValid)
    }

    @Test
    fun parsesOpenGraphMetadataAndDecodesEntities() {
        val html = """
            <html><head>
            <meta property="og:title" content="Nirob.Prothik&#39;s Live &amp; Profile" />
            <meta property="og:description" content="Watch &quot;BIGO LIVE&quot; now" />
            <meta property="og:image" content="https://static-web.bigovideo.tv/preview.jpg" />
            <meta property="og:url" content="https://www.bigo.tv/Nirob.Prothik" />
            </head></html>
        """.trimIndent()

        val og = OpenGraphParser.parse(html)
        assertEquals("Nirob.Prothik's Live & Profile", og.title)
        assertEquals("Watch \"BIGO LIVE\" now", og.description)
        assertEquals("https://static-web.bigovideo.tv/preview.jpg", og.image)
        assertEquals("https://www.bigo.tv/Nirob.Prothik", og.url)
    }

    @Test
    fun fallsBackToTitleTagWhenNoOgTitle() {
        val html = "<html><head><title>  BIGO LIVE   Profile  </title></head></html>"
        val og = OpenGraphParser.parse(html)
        assertEquals("BIGO LIVE Profile", og.title)
        assertNull(og.image)
    }
}
