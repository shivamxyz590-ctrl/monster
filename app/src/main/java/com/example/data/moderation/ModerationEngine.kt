package com.example.data.moderation

enum class ModerationSeverity {
    CLEAN,
    STRIKE_WARNING,
    INSTANT_BAN
}

data class ModerationResult(
    val allowed: Boolean,
    val severity: ModerationSeverity,
    val reason: String = "",
    val matchedCategory: String = ""
)

object ModerationEngine {

    const val MAX_STRIKES = 3

    private val instantBanPatterns = listOf(
        Regex("\\b(kill\\s+yourself|kys|die\\b|murder|rape|assault|bomb|terrorist)\\b", RegexOption.IGNORE_CASE),
        Regex("\\b(hate\\s+you|go\\s+die|threaten|blackmail|extort)\\b", RegexOption.IGNORE_CASE),
        Regex("\\b(nigger|faggot|retard|cunt|whore|slut|bitch)\\b", RegexOption.IGNORE_CASE)
    )

    private val strikePatterns = listOf(
        Regex("\\b(fuck|shit|asshole|bastard|dick|cock|pussy|idiot|stupid|ugly|loser|trash|scum|creep|pervert)\\b", RegexOption.IGNORE_CASE),
        Regex("\\b(send\\s+nudes|nudes|onlyfans|sugar\\s+daddy|cashapp|venmo\\s+me|crypto\\s+invest|whatsapp\\s+me\\s+for\\s+money)\\b", RegexOption.IGNORE_CASE),
        Regex("\\b(shut\\s+up|get\\s+lost|nobody\\s+wants\\s+you|disgusting|worthless|pathetic)\\b", RegexOption.IGNORE_CASE),
        Regex("(https?://\\S+|www\\.\\S+|t\\.me/\\S+)", RegexOption.IGNORE_CASE)
    )

    val reportReasons = listOf(
        "Abusive language or insults",
        "Harassment or threats",
        "Hate speech or discrimination",
        "Unsolicited explicit content",
        "Scam, spam, or solicitation",
        "Fake or impersonated profile"
    )

    fun screenText(input: String): ModerationResult {
        val normalized = input.trim()
        if (normalized.isEmpty()) {
            return ModerationResult(allowed = true, severity = ModerationSeverity.CLEAN)
        }

        for (pattern in instantBanPatterns) {
            if (pattern.containsMatchIn(normalized)) {
                return ModerationResult(
                    allowed = false,
                    severity = ModerationSeverity.INSTANT_BAN,
                    matchedCategory = "Severe Abuse / Hate / Threat",
                    reason = "Severe abusive language, hate speech, or threats result in an immediate permanent ID ban."
                )
            }
        }

        for (pattern in strikePatterns) {
            if (pattern.containsMatchIn(normalized)) {
                return ModerationResult(
                    allowed = false,
                    severity = ModerationSeverity.STRIKE_WARNING,
                    matchedCategory = "Harassment / Profanity / Solicitation",
                    reason = "Message blocked by Kindred Safety Shield. Abusive or unsolicited content adds a strike; 3 strikes ban your ID."
                )
            }
        }

        return ModerationResult(allowed = true, severity = ModerationSeverity.CLEAN)
    }
}
