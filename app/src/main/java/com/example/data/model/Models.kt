package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "profiles")
data class UserProfileEntity(
    @PrimaryKey val id: String,
    val displayName: String,
    val age: Int,
    val pronouns: String,
    val city: String,
    val country: String,
    val countryFlag: String,
    val latitude: Double,
    val longitude: Double,
    val bio: String,
    val interests: String, // comma-separated
    val languages: String, // comma-separated
    val lookingFor: String,
    val verified: Boolean,
    val avatarColorHex: Long,
    val online: Boolean,
    val likedByMe: Boolean = false,
    val passedByMe: Boolean = false,
    val matched: Boolean = false,
    val blocked: Boolean = false,
    val banned: Boolean = false,
    val banReason: String? = null,
    val strikeCount: Int = 0,
    val lastMessagePreview: String = "",
    val lastMessageTime: Long = 0L
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val matchId: String,
    val senderId: String,
    val senderName: String,
    val text: String,
    val type: String = "TEXT", // TEXT, ICEBREAKER, DATE_INVITE, SYSTEM
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "voice_rooms")
data class VoiceRoomEntity(
    @PrimaryKey val id: String,
    val title: String,
    val topic: String,
    val language: String,
    val hostId: String,
    val hostName: String,
    val hostCity: String,
    val hostFlag: String,
    val listenerCount: Int,
    val maxSpeakers: Int = 6,
    val isLive: Boolean = true,
    val createdByMe: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "voice_room_participants")
data class VoiceRoomParticipantEntity(
    @PrimaryKey val id: String,
    val roomId: String,
    val userId: String,
    val displayName: String,
    val city: String,
    val countryFlag: String,
    val role: String, // HOST, SPEAKER, LISTENER
    val speaking: Boolean = false,
    val muted: Boolean = false,
    val handRaised: Boolean = false,
    val bannedFromRoom: Boolean = false,
    val avatarColorHex: Long = 0xFFD94F4F
)

@Entity(tableName = "voice_room_messages")
data class VoiceRoomMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val roomId: String,
    val senderId: String,
    val senderName: String,
    val text: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "dating_events")
data class DatingEventEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val category: String, // Speed Audio, Mixer, Cultural, Workshop
    val city: String,
    val country: String,
    val countryFlag: String,
    val isVirtual: Boolean,
    val dateLabel: String,
    val timeLabel: String,
    val hostName: String,
    val linkedRoomId: String? = null,
    val attendeeCount: Int,
    val maxAttendees: Int,
    val joined: Boolean = false,
    val createdByMe: Boolean = false,
    val reported: Boolean = false
)

@Entity(tableName = "moderation_reports")
data class ModerationReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val reporterId: String,
    val targetUserId: String,
    val targetName: String,
    val reason: String,
    val context: String, // CHAT, VOICE_ROOM, EVENT, PROFILE, VIDEO_CALL
    val details: String,
    val actionTaken: String, // ID_BANNED, STRIKE_ADDED, BLOCKED
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "banned_accounts")
data class BannedAccountEntity(
    @PrimaryKey val phoneNumber: String,
    val userId: String,
    val displayName: String,
    val reason: String,
    val strikeCount: Int,
    val bannedAt: Long = System.currentTimeMillis()
)

enum class MatchScope(val label: String) {
    GLOBAL("Worldwide"),
    COUNTRY("My Country"),
    NEARBY("Nearby")
}

data class MatchFilters(
    val scope: MatchScope = MatchScope.GLOBAL,
    val maxDistanceKm: Float = 5000f,
    val minAge: Int = 18,
    val maxAge: Int = 60,
    val verifiedOnly: Boolean = false,
    val languageFilter: String = "All"
)

data class UserSession(
    val isLoggedIn: Boolean = false,
    val isOnboarded: Boolean = false,
    val userId: String = "",
    val phoneNumber: String = "",
    val countryCode: String = "+1",
    val displayName: String = "",
    val age: Int = 25,
    val pronouns: String = "They/Them",
    val city: String = "San Francisco",
    val country: String = "United States",
    val countryFlag: String = "🇺🇸",
    val latitude: Double = 37.7749,
    val longitude: Double = -122.4194,
    val bio: String = "",
    val interests: String = "Travel,Coffee,Music",
    val languages: String = "English",
    val lookingFor: String = "Meaningful Connection",
    val photoUri: String = "",
    val strikeCount: Int = 0,
    val isBanned: Boolean = false,
    val banReason: String = ""
)

data class CountryCodeOption(
    val code: String,
    val country: String,
    val flag: String,
    val defaultCity: String,
    val lat: Double,
    val lon: Double
)

val GlobalCountryOptions = listOf(
    CountryCodeOption("+1", "United States", "🇺🇸", "San Francisco", 37.7749, -122.4194),
    CountryCodeOption("+44", "United Kingdom", "🇬🇧", "London", 51.5072, -0.1276),
    CountryCodeOption("+91", "India", "🇮🇳", "Mumbai", 19.0760, 72.8777),
    CountryCodeOption("+81", "Japan", "🇯🇵", "Tokyo", 35.6762, 139.6503),
    CountryCodeOption("+33", "France", "🇫🇷", "Paris", 48.8566, 2.3522),
    CountryCodeOption("+49", "Germany", "🇩🇪", "Berlin", 52.5200, 13.4050),
    CountryCodeOption("+55", "Brazil", "🇧🇷", "São Paulo", -23.5505, -46.6333),
    CountryCodeOption("+82", "South Korea", "🇰🇷", "Seoul", 37.5665, 126.9780),
    CountryCodeOption("+34", "Spain", "🇪🇸", "Barcelona", 41.3874, 2.1686),
    CountryCodeOption("+61", "Australia", "🇦🇺", "Sydney", -33.8688, 151.2093),
    CountryCodeOption("+254", "Kenya", "🇰🇪", "Nairobi", -1.2921, 36.8219),
    CountryCodeOption("+52", "Mexico", "🇲🇽", "Mexico City", 19.4326, -99.1332)
)
