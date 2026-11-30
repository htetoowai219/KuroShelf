package com.kuroshelf.app.domain

import java.net.URI

data class SharedWishlistDraft(
    val name: String,
    val url: String?
)

object ShareIntentParser {

    private val urlRegex = Regex("""https?://\S+""", RegexOption.IGNORE_CASE)
    private val trailingPunctuation = charArrayOf('.', ',', ')', ']', '}', '!', '?', ';', '"', '\'')
    private val trailingSeparators = charArrayOf('-', '–', '—', '|', ':', '/')

    fun parse(subject: String?, text: String?): SharedWishlistDraft? {
        val cleanSubject = subject?.trim().orEmpty()
        val cleanText = text?.trim().orEmpty()
        if (cleanSubject.isEmpty() && cleanText.isEmpty()) return null

        val extractedUrl = extractFirstUrl(cleanText) ?: extractFirstUrl(cleanSubject)

        val subjectWithoutUrl = stripUrlAndClean(cleanSubject)
        val textWithoutUrl = stripUrlAndClean(cleanText)

        val derivedName = when {
            subjectWithoutUrl.isNotEmpty() -> subjectWithoutUrl
            textWithoutUrl.isNotEmpty() -> textWithoutUrl
            extractedUrl != null -> deriveNameFromUrl(extractedUrl)
            else -> ""
        }.take(120).trim()

        if (derivedName.isEmpty() && extractedUrl == null) return null

        return SharedWishlistDraft(
            name = derivedName.ifEmpty { "Saved Product" },
            url = extractedUrl
        )
    }

    private fun extractFirstUrl(input: String): String? {
        if (input.isEmpty()) return null
        val match = urlRegex.find(input) ?: return null
        return match.value.trimEnd(*trailingPunctuation).takeIf { it.isNotEmpty() }
    }

    private fun stripUrlAndClean(input: String): String {
        if (input.isEmpty()) return ""
        return urlRegex.replace(input, " ")
            .replace(Regex("""\s+"""), " ")
            .trim()
            .trimEnd(*trailingSeparators)
            .trim()
    }

    private fun deriveNameFromUrl(url: String): String {
        return try {
            val uri = URI(url)
            val segments = uri.path
                ?.split('/')
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() }
                .orEmpty()

            val candidateSegment = segments.lastOrNull { segment ->
                val lower = segment.lowercase()
                lower !in setOf("p", "dp", "product", "products", "item", "items", "shop")
            }

            if (candidateSegment != null) {
                val decoded = candidateSegment
                    .substringBefore('.')
                    .replace(Regex("""[-_+]+"""), " ")
                    .replace(Regex("""\s+"""), " ")
                    .trim()
                if (decoded.isNotEmpty()) {
                    return decoded.split(' ').joinToString(" ") { word ->
                        word.replaceFirstChar { ch ->
                            if (ch.isLowerCase()) ch.titlecase() else ch.toString()
                        }
                    }
                }
            }

            uri.host?.removePrefix("www.")?.takeIf { it.isNotBlank() } ?: "Saved Product"
        } catch (_: Exception) {
            "Saved Product"
        }
    }
}
