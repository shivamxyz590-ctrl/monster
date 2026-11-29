package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.BannedAccountEntity
import com.example.data.model.DatingEventEntity
import com.example.data.model.MessageEntity
import com.example.data.model.ModerationReportEntity
import com.example.data.model.UserProfileEntity
import com.example.data.model.VoiceRoomEntity
import com.example.data.model.VoiceRoomMessageEntity
import com.example.data.model.VoiceRoomParticipantEntity

@Database(
    entities = [
        UserProfileEntity::class,
        MessageEntity::class,
        VoiceRoomEntity::class,
        VoiceRoomParticipantEntity::class,
        VoiceRoomMessageEntity::class,
        DatingEventEntity::class,
        ModerationReportEntity::class,
        BannedAccountEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class KindredDatabase : RoomDatabase() {
    abstract fun kindredDao(): KindredDao

    companion object {
        @Volatile
        private var INSTANCE: KindredDatabase? = null

        fun getInstance(context: Context): KindredDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    KindredDatabase::class.java,
                    "kindred_community.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

object KindredSeedData {

    fun initialProfiles(now: Long): List<UserProfileEntity> = listOf(
        UserProfileEntity(
            id = "usr_hana",
            displayName = "Hana Sato",
            age = 26,
            pronouns = "She/Her",
            city = "Tokyo",
            country = "Japan",
            countryFlag = "🇯🇵",
            latitude = 35.6762,
            longitude = 139.6503,
            bio = "Architectural photographer who loves jazz vinyl bars, matcha walks in Shimokitazawa, and meeting thoughtful travelers.",
            interests = "Photography,Jazz Vinyl,Matcha,Architecture,Languages",
            languages = "Japanese,English",
            lookingFor = "Meaningful Connection",
            verified = true,
            avatarColorHex = 0xFFD94F4F,
            online = true,
            likedByMe = true,
            matched = true,
            lastMessagePreview = "Would love to practice Japanese & English in the Tokyo-Paris voice lounge tonight!",
            lastMessageTime = now - 420_000L
        ),
        UserProfileEntity(
            id = "usr_lucas",
            displayName = "Lucas Moreau",
            age = 29,
            pronouns = "He/Him",
            city = "Paris",
            country = "France",
            countryFlag = "🇫🇷",
            latitude = 48.8566,
            longitude = 2.3522,
            bio = "Pastry chef & acoustic guitarist. Always down for an evening audio chat before planning a real coffee date.",
            interests = "Baking,Acoustic Guitar,Cinema,Cycling,Travel",
            languages = "French,English,Spanish",
            lookingFor = "Long-term Dating",
            verified = true,
            avatarColorHex = 0xFF2B7A78,
            online = true,
            likedByMe = true,
            matched = true,
            lastMessagePreview = "Salut! How is your week going? Want to hop on a quick video call later?",
            lastMessageTime = now - 1_800_000L
        ),
        UserProfileEntity(
            id = "usr_amara",
            displayName = "Amara Okafor",
            age = 27,
            pronouns = "She/Her",
            city = "London",
            country = "United Kingdom",
            countryFlag = "🇬🇧",
            latitude = 51.5072,
            longitude = -0.1276,
            bio = "Product designer & weekend museum explorer. Big believer in respectful conversations and voice chemistry first.",
            interests = "Design,Museums,Afrobeats,Cooking,Hiking",
            languages = "English,Yoruba",
            lookingFor = "Meaningful Connection",
            verified = true,
            avatarColorHex = 0xFFE08E36,
            online = true
        ),
        UserProfileEntity(
            id = "usr_mateo",
            displayName = "Mateo Silva",
            age = 31,
            pronouns = "He/Him",
            city = "São Paulo",
            country = "Brazil",
            countryFlag = "🇧🇷",
            latitude = -23.5505,
            longitude = -46.6333,
            bio = "Marine conservationist and samba percussionist. Looking for kind, curious souls anywhere on Earth.",
            interests = "Ocean Conservation,Samba,Surfing,Coffee,Travel",
            languages = "Portuguese,English,Spanish",
            lookingFor = "Global Romance",
            verified = true,
            avatarColorHex = 0xFF3E6B89,
            online = true
        ),
        UserProfileEntity(
            id = "usr_ananya",
            displayName = "Ananya Rao",
            age = 25,
            pronouns = "She/Her",
            city = "Mumbai",
            country = "India",
            countryFlag = "🇮🇳",
            latitude = 19.0760,
            longitude = 72.8777,
            bio = "Indie filmmaker & chai connoisseur. Love hosting cozy book & film voice rooms on Friday evenings.",
            interests = "Cinema,Books,Chai,Stand-up Comedy,Travel",
            languages = "Hindi,English,Marathi",
            lookingFor = "Friends & Dating",
            verified = true,
            avatarColorHex = 0xFF9E4770,
            online = true
        ),
        UserProfileEntity(
            id = "usr_minjun",
            displayName = "Min-jun Park",
            age = 28,
            pronouns = "He/Him",
            city = "Seoul",
            country = "South Korea",
            countryFlag = "🇰🇷",
            latitude = 37.5665,
            longitude = 126.9780,
            bio = "Specialty coffee roaster in Seongsu-dong. Let's swap favorite playlists and talk about dream travel spots.",
            interests = "Coffee,Indie Music,Running,Food Markets,Design",
            languages = "Korean,English",
            lookingFor = "Long-term Dating",
            verified = true,
            avatarColorHex = 0xFF5D6D7E,
            online = false
        ),
        UserProfileEntity(
            id = "usr_sofia",
            displayName = "Sofía Navarro",
            age = 26,
            pronouns = "She/Her",
            city = "Barcelona",
            country = "Spain",
            countryFlag = "🇪🇸",
            latitude = 41.3874,
            longitude = 2.1686,
            bio = "Ceramics artist & sunset beach volleyball regular. Warm energy only — kindness is my biggest green flag.",
            interests = "Pottery,Volleyball,Tapas,Art Galleries,Sailing",
            languages = "Spanish,Catalan,English",
            lookingFor = "Meaningful Connection",
            verified = true,
            avatarColorHex = 0xFFC05746,
            online = true
        ),
        UserProfileEntity(
            id = "usr_elena",
            displayName = "Elena Vance",
            age = 30,
            pronouns = "They/Them",
            city = "San Francisco",
            country = "United States",
            countryFlag = "🇺🇸",
            latitude = 37.7849,
            longitude = -122.4094,
            bio = "Botanical illustrator & trail runner around Marin Headlands. Always up for local coffee or global audio mixers.",
            interests = "Illustration,Trail Running,Botany,Board Games,Coffee",
            languages = "English,German",
            lookingFor = "Long-term Dating",
            verified = true,
            avatarColorHex = 0xFF2E6F40,
            online = true
        ),
        UserProfileEntity(
            id = "usr_zuri",
            displayName = "Zuri Mwangi",
            age = 27,
            pronouns = "She/Her",
            city = "Nairobi",
            country = "Kenya",
            countryFlag = "🇰🇪",
            latitude = -1.2921,
            longitude = 36.8219,
            bio = "Wildlife storyteller & jazz vocalist. Join my Sunday acoustic lounge to chat before grabbing coffee!",
            interests = "Jazz,Storytelling,Wildlife,Podcasts,Cooking",
            languages = "Swahili,English,French",
            lookingFor = "Global Romance",
            verified = true,
            avatarColorHex = 0xFF8E5572,
            online = true
        ),
        UserProfileEntity(
            id = "usr_liam",
            displayName = "Liam Mercer",
            age = 32,
            pronouns = "He/Him",
            city = "Sydney",
            country = "Australia",
            countryFlag = "🇦🇺",
            latitude = -33.8688,
            longitude = 151.2093,
            bio = "Ocean swimmer & sustainable architect. Looking for warm, genuine people who love deep late-night talks.",
            interests = "Swimming,Architecture,Astronomy,Vinyl,Cooking",
            languages = "English",
            lookingFor = "Meaningful Connection",
            verified = false,
            avatarColorHex = 0xFF3A7CA5,
            online = false
        )
    )

    fun initialMessages(now: Long): List<MessageEntity> = listOf(
        MessageEntity(
            matchId = "usr_hana",
            senderId = "usr_hana",
            senderName = "Hana Sato",
            text = "Konbanwa! Loved seeing photography & travel on your profile.",
            type = "TEXT",
            createdAt = now - 900_000L
        ),
        MessageEntity(
            matchId = "usr_hana",
            senderId = "usr_hana",
            senderName = "Hana Sato",
            text = "Would love to practice Japanese & English in the Tokyo-Paris voice lounge tonight!",
            type = "TEXT",
            createdAt = now - 420_000L
        ),
        MessageEntity(
            matchId = "usr_lucas",
            senderId = "usr_lucas",
            senderName = "Lucas Moreau",
            text = "Salut! How is your week going? Want to hop on a quick video call later?",
            type = "TEXT",
            createdAt = now - 1_800_000L
        )
    )

    fun initialVoiceRooms(now: Long): List<VoiceRoomEntity> = listOf(
        VoiceRoomEntity(
            id = "room_tokyo_paris",
            title = "Coffee & Languages: Tokyo ↔ Paris",
            topic = "Culture & Travel",
            language = "English / Japanese / French",
            hostId = "usr_hana",
            hostName = "Hana Sato",
            hostCity = "Tokyo",
            hostFlag = "🇯🇵",
            listenerCount = 18,
            createdAt = now - 3_600_000L
        ),
        VoiceRoomEntity(
            id = "room_icebreakers",
            title = "Friendly First-Date Icebreakers",
            topic = "Dating & Vibes",
            language = "English",
            hostId = "usr_amara",
            hostName = "Amara Okafor",
            hostCity = "London",
            hostFlag = "🇬🇧",
            listenerCount = 24,
            createdAt = now - 2_400_000L
        ),
        VoiceRoomEntity(
            id = "room_acoustic",
            title = "Acoustic Sunset & Story Swap",
            topic = "Music Lounge",
            language = "English / Swahili",
            hostId = "usr_zuri",
            hostName = "Zuri Mwangi",
            hostCity = "Nairobi",
            hostFlag = "🇰🇪",
            listenerCount = 15,
            createdAt = now - 1_800_000L
        ),
        VoiceRoomEntity(
            id = "room_cinema",
            title = "Indie Films & Late Night Chai",
            topic = "Film & Books",
            language = "English / Hindi",
            hostId = "usr_ananya",
            hostName = "Ananya Rao",
            hostCity = "Mumbai",
            hostFlag = "🇮🇳",
            listenerCount = 11,
            createdAt = now - 1_200_000L
        )
    )

    fun initialParticipants(): List<VoiceRoomParticipantEntity> = listOf(
        VoiceRoomParticipantEntity("p1", "room_tokyo_paris", "usr_hana", "Hana Sato", "Tokyo", "🇯🇵", "HOST", speaking = true, muted = false, avatarColorHex = 0xFFD94F4F),
        VoiceRoomParticipantEntity("p2", "room_tokyo_paris", "usr_lucas", "Lucas Moreau", "Paris", "🇫🇷", "SPEAKER", speaking = false, muted = false, avatarColorHex = 0xFF2B7A78),
        VoiceRoomParticipantEntity("p3", "room_tokyo_paris", "usr_minjun", "Min-jun Park", "Seoul", "🇰🇷", "SPEAKER", speaking = true, muted = false, avatarColorHex = 0xFF5D6D7E),
        VoiceRoomParticipantEntity("p4", "room_tokyo_paris", "usr_sofia", "Sofía Navarro", "Barcelona", "🇪🇸", "LISTENER", speaking = false, muted = true, avatarColorHex = 0xFFC05746),

        VoiceRoomParticipantEntity("p5", "room_icebreakers", "usr_amara", "Amara Okafor", "London", "🇬🇧", "HOST", speaking = true, muted = false, avatarColorHex = 0xFFE08E36),
        VoiceRoomParticipantEntity("p6", "room_icebreakers", "usr_elena", "Elena Vance", "San Francisco", "🇺🇸", "SPEAKER", speaking = false, muted = false, avatarColorHex = 0xFF2E6F40),
        VoiceRoomParticipantEntity("p7", "room_icebreakers", "usr_mateo", "Mateo Silva", "São Paulo", "🇧🇷", "LISTENER", speaking = false, muted = true, avatarColorHex = 0xFF3E6B89),

        VoiceRoomParticipantEntity("p8", "room_acoustic", "usr_zuri", "Zuri Mwangi", "Nairobi", "🇰🇪", "HOST", speaking = true, muted = false, avatarColorHex = 0xFF8E5572),
        VoiceRoomParticipantEntity("p9", "room_acoustic", "usr_liam", "Liam Mercer", "Sydney", "🇦🇺", "SPEAKER", speaking = false, muted = false, avatarColorHex = 0xFF3A7CA5),

        VoiceRoomParticipantEntity("p10", "room_cinema", "usr_ananya", "Ananya Rao", "Mumbai", "🇮🇳", "HOST", speaking = true, muted = false, avatarColorHex = 0xFF9E4770),
        VoiceRoomParticipantEntity("p11", "room_cinema", "usr_lucas", "Lucas Moreau", "Paris", "🇫🇷", "LISTENER", speaking = false, muted = true, avatarColorHex = 0xFF2B7A78)
    )

    fun initialRoomMessages(now: Long): List<VoiceRoomMessageEntity> = listOf(
        VoiceRoomMessageEntity(roomId = "room_tokyo_paris", senderId = "usr_hana", senderName = "Hana Sato", text = "Welcome everyone! Share your favorite local café from your city.", createdAt = now - 300_000L),
        VoiceRoomMessageEntity(roomId = "room_tokyo_paris", senderId = "usr_lucas", senderName = "Lucas Moreau", text = "Bonjour! Café de Flore in Paris, or any quiet bakery at 7am.", createdAt = now - 180_000L),
        VoiceRoomMessageEntity(roomId = "room_icebreakers", senderId = "usr_amara", senderName = "Amara Okafor", text = "Zero-tolerance kindness rule active — introduce yourself warmly!", createdAt = now - 240_000L)
    )

    fun initialEvents(): List<DatingEventEntity> = listOf(
        DatingEventEntity(
            id = "evt_speed_audio",
            title = "Global Speed Audio Dating Night",
            description = "Meet 6 curated matches across time zones in 4-minute guided audio rounds before deciding who to video chat with.",
            category = "Speed Audio",
            city = "Global Live",
            country = "Worldwide",
            countryFlag = "🌍",
            isVirtual = true,
            dateLabel = "Tonight",
            timeLabel = "8:00 PM UTC",
            hostName = "Amara Okafor",
            linkedRoomId = "room_icebreakers",
            attendeeCount = 42,
            maxAttendees = 60
        ),
        DatingEventEntity(
            id = "evt_sf_coffee",
            title = "Mission Espresso & Art Walk",
            description = "Casual Sunday morning coffee meetup followed by an easy gallery stroll. Great for meeting locals in person.",
            category = "Mixer",
            city = "San Francisco",
            country = "United States",
            countryFlag = "🇺🇸",
            isVirtual = false,
            dateLabel = "Sun, Dec 6",
            timeLabel = "10:30 AM PST",
            hostName = "Elena Vance",
            linkedRoomId = null,
            attendeeCount = 19,
            maxAttendees = 28
        ),
        DatingEventEntity(
            id = "evt_cooking",
            title = "Two-Continent Pasta & Stories",
            description = "Cook your favorite comfort pasta from your kitchen while socializing in a warm small-group video & audio lounge.",
            category = "Cultural",
            city = "Paris & Worldwide",
            country = "Worldwide",
            countryFlag = "🇫🇷",
            isVirtual = true,
            dateLabel = "Fri, Dec 4",
            timeLabel = "7:00 PM CET",
            hostName = "Lucas Moreau",
            linkedRoomId = "room_tokyo_paris",
            attendeeCount = 31,
            maxAttendees = 40
        ),
        DatingEventEntity(
            id = "evt_tokyo_jazz",
            title = "Tokyo Listening Bar Social",
            description = "Meet fellow vinyl and jazz enthusiasts in person in Shibuya. Pre-mingle in our Tokyo-Paris audio room first!",
            category = "Cultural",
            city = "Tokyo",
            country = "Japan",
            countryFlag = "🇯🇵",
            isVirtual = false,
            dateLabel = "Sat, Dec 5",
            timeLabel = "7:30 PM JST",
            hostName = "Hana Sato",
            linkedRoomId = "room_tokyo_paris",
            attendeeCount = 14,
            maxAttendees = 20
        ),
        DatingEventEntity(
            id = "evt_trivia",
            title = "World Cinema & Travel Trivia",
            description = "Friendly team trivia for singles! Get paired into cozy 4-person audio teams and spark effortless conversations.",
            category = "Workshop",
            city = "Global Live",
            country = "Worldwide",
            countryFlag = "🇮🇳",
            isVirtual = true,
            dateLabel = "Wed, Dec 2",
            timeLabel = "6:30 PM UTC",
            hostName = "Ananya Rao",
            linkedRoomId = "room_cinema",
            attendeeCount = 27,
            maxAttendees = 48
        )
    )
}
