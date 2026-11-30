package com.kuroshelf.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ShareIntentParserTest {

    @Test
    fun parse_returnsNullForBlankInputs() {
        assertNull(ShareIntentParser.parse(null, null))
        assertNull(ShareIntentParser.parse("   ", "\n\t"))
    }

    @Test
    fun parse_usesSubjectAndExtractsUrlFromText() {
        val draft = ShareIntentParser.parse(
            subject = "COSRX Snail Mucin Essence",
            text = "Check this out: https://example.com/products/cosrx-snail-mucin."
        )
        assertEquals(
            SharedWishlistDraft(
                name = "COSRX Snail Mucin Essence",
                url = "https://example.com/products/cosrx-snail-mucin"
            ),
            draft
        )
    }

    @Test
    fun parse_extractsTitleAndUrlFromCombinedText() {
        val draft = ShareIntentParser.parse(
            subject = null,
            text = "Beauty of Joseon Relief Sun - https://shop.example.com/relief-sun?utm=share"
        )
        assertEquals(
            SharedWishlistDraft(
                name = "Beauty of Joseon Relief Sun",
                url = "https://shop.example.com/relief-sun?utm=share"
            ),
            draft
        )
    }

    @Test
    fun parse_derivesReadableNameFromUrlSlugWhenUrlOnly() {
        val draft = ShareIntentParser.parse(
            subject = null,
            text = "https://www.yesstyle.com/products/anua-heartleaf-77-soothing-toner"
        )
        assertEquals(
            SharedWishlistDraft(
                name = "Anua Heartleaf 77 Soothing Toner",
                url = "https://www.yesstyle.com/products/anua-heartleaf-77-soothing-toner"
            ),
            draft
        )
    }

    @Test
    fun parse_fallsBackToHostForRootUrl() {
        val draft = ShareIntentParser.parse(
            subject = null,
            text = "https://www.oliveyoung.com/"
        )
        assertEquals(
            SharedWishlistDraft(
                name = "oliveyoung.com",
                url = "https://www.oliveyoung.com/"
            ),
            draft
        )
    }

    @Test
    fun parse_handlesPlainTextWithoutUrl() {
        val draft = ShareIntentParser.parse(
            subject = null,
            text = "Torriden Dive-In Serum"
        )
        assertEquals(
            SharedWishlistDraft(
                name = "Torriden Dive-In Serum",
                url = null
            ),
            draft
        )
    }
}
