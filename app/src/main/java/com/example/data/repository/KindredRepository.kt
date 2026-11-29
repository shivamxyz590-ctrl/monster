package com.example.data.repository

import android.content.Context
import com.example.data.local.KindredDao
import com.example.data.local.KindredSeedData
import com.example.data.local.SessionPreferences
import com.example.data.location.LocationHelper
import com.example.data.model.BannedAccountEntity
import com.example.data.model.CountryCodeOption
import com.example.data.model.DatingEventEntity
import com.example.data.model.MatchFilters
import com.example.data.model.MessageEntity
import com.example.data.model.ModerationReportEntity
import com.example.data.model.UserProfileEntity
import com.example.data.model.UserSession
import com.example.data.model.VoiceRoomEntity
import com.example.data.model.VoiceRoomMessageEntity
import com.example.data.model.VoiceRoomParticipantEntity
import com.example.data.moderation.ModerationEngine
import com.example.data.moderation.ModerationSeverity
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import java.util.UUID

sealed class ModeratedActionResult {
    data object Success : ModeratedActionResult()
    data class StrikeIssued(val strikeCount: Int, val maxStrikes: Int, val reason: String) : ModeratedActionResult()
    data class AccountBanned(val reason: String) : ModeratedActionResult()
}

class KindredRepository(
    private val dao: KindredDao,
    private val prefs: SessionPreferences
) {
    val sessionFlow: Flow<UserSession> = prefs.sessionFlow
    val filtersFlow: Flow<MatchFilters> = prefs.filtersFlow
    val discoverProfilesFlow: Flow<List<UserProfileEntity>> = dao.observeDiscoverProfiles()
    val matchedProfilesFlow: Flow<List<UserProfileEntity>> = dao.observeMatchedProfiles()
    val restrictedProfilesFlow: Flow<List<UserProfileEntity>> = dao.observeRestrictedProfiles()
    val voiceRoomsFlow: Flow<List<VoiceRoomEntity>> = dao.observeVoiceRooms()
    val eventsFlow: Flow<List<DatingEventEntity>> = dao.observeEvents()
    val reportsFlow: Flow<List<ModerationReportEntity>> = dao.observeReports()
    val bannedAccountsFlow: Flow<List<BannedAccountEntity>> = dao.observeBannedAccounts()

    suspend fun ensureSeeded() {
        if (dao.countProfiles() == 0) {
            val now = System.currentTimeMillis()
            dao.insertProfiles(KindredSeedData.initialProfiles(now))
            KindredSeedData.initialMessages(now).forEach { dao.insertMessage(it) }
            dao.insertVoiceRooms(KindredSeedData.initialVoiceRooms(now))
            dao.insertRoomParticipants(KindredSeedData.initialParticipants())
            KindredSeedData.initialRoomMessages(now).forEach { dao.insertRoomMessage(it) }
            dao.insertEvents(KindredSeedData.initialEvents())
        }
    }

    suspend fun checkPhoneBanned(fullPhone: String): BannedAccountEntity? {
        return dao.getBannedAccountByPhone(fullPhone)
    }

    suspend fun completePhoneLogin(
        fullPhone: String,
        countryOption: CountryCodeOption
    ): String {
        val userId = "uid_" + fullPhone.filter { it.isDigit() }.takeLast(10)
        prefs.savePhoneLogin(
            userId = userId,
            fullPhone = fullPhone,
            countryCode = countryOption.code,
            city = countryOption.defaultCity,
            country = countryOption.country,
            flag = countryOption.flag,
            lat = countryOption.lat,
            lon = countryOption.lon
        )
        return userId
    }

    suspend fun saveOnboardingProfile(
        session: UserSession,
        displayName: String,
        age: Int,
        pronouns: String,
        city: String,
        country: String,
        bio: String,
        interests: String,
        languages: String,
        lookingFor: String,
        photoUri: String
    ): ModeratedActionResult {
        val modCheck = ModerationEngine.screenText("$displayName $bio")
        if (!modCheck.allowed) {
            return applyModerationPenalty(session, modCheck.severity, modCheck.reason, "PROFILE")
        }
        prefs.saveOnboardingProfile(
            displayName = displayName.trim(),
            age = age,
            pronouns = pronouns,
            city = city.trim(),
            country = country.trim(),
            bio = bio.trim(),
            interests = interests,
            languages = languages,
            lookingFor = lookingFor,
            photoUri = photoUri
        )
        return ModeratedActionResult.Success
    }

    suspend fun updatePhotoUri(uri: String) {
        prefs.updatePhotoUri(uri)
    }

    suspend fun refreshLocation(context: Context): Boolean {
        val resolved = LocationHelper.fetchCurrentLocation(context) ?: return false
        prefs.updateLocation(resolved.latitude, resolved.longitude, resolved.city, resolved.country)
        return true
    }

    suspend fun setLocationHub(option: CountryCodeOption) {
        prefs.updateLocation(option.lat, option.lon, option.defaultCity, option.country)
    }

    suspend fun updateFilters(filters: MatchFilters) {
        prefs.updateFilters(filters)
    }

    suspend fun likeProfile(profile: UserProfileEntity, isSuperConnect: Boolean): Boolean {
        val now = System.currentTimeMillis()
        val isMatch = isSuperConnect || profile.verified
        val greeting = if (isMatch) {
            "Hey! Excited we connected from ${profile.city} ${profile.countryFlag}. Would you like to chat or hop in a voice room?"
        } else {
            ""
        }
        dao.markLiked(profile.id, isMatch, greeting, now)
        if (isMatch) {
            dao.insertMessage(
                MessageEntity(
                    matchId = profile.id,
                    senderId = profile.id,
                    senderName = profile.displayName,
                    text = greeting,
                    type = "ICEBREAKER",
                    createdAt = now
                )
            )
        }
        return isMatch
    }

    suspend fun passProfile(profileId: String) {
        dao.markPassed(profileId)
    }

    suspend fun resetPasses() {
        dao.resetPassedProfiles()
    }

    fun observeMessages(matchId: String): Flow<List<MessageEntity>> = dao.observeMessages(matchId)

    fun observeProfile(profileId: String): Flow<UserProfileEntity?> = dao.observeProfile(profileId)

    suspend fun sendChatMessage(
        session: UserSession,
        matchProfile: UserProfileEntity,
        rawText: String,
        type: String = "TEXT"
    ): ModeratedActionResult {
        val text = rawText.trim()
        if (text.isEmpty()) return ModeratedActionResult.Success

        val check = ModerationEngine.screenText(text)
        if (!check.allowed) {
            return applyModerationPenalty(session, check.severity, check.reason, "CHAT")
        }

        val now = System.currentTimeMillis()
        dao.insertMessage(
            MessageEntity(
                matchId = matchProfile.id,
                senderId = session.userId,
                senderName = session.displayName.ifBlank { "You" },
                text = text,
                type = type,
                createdAt = now
            )
        )
        dao.updateLastMessage(matchProfile.id, text, now)
        return ModeratedActionResult.Success
    }

    suspend fun generateMatchReply(matchProfile: UserProfileEntity, userText: String) {
        delay(850L)
        val lower = userText.lowercase()
        val reply = when {
            "video" in lower || "call" in lower ->
                "I'd love a video date! Tap the video icon whenever you're ready."
            "voice" in lower || "room" in lower || "audio" in lower ->
                "A voice room sounds super fun — it's such a relaxed way to hear each other's vibe first!"
            "coffee" in lower || "meet" in lower || "event" in lower ->
                "Count me in! Let's check the upcoming Events tab or plan a hangout soon."
            "?" in userText ->
                "Great question! Out here in ${matchProfile.city} ${matchProfile.countryFlag}, I'm mostly into ${matchProfile.interests.split(",").take(2).joinToString(" & ")}. How about you?"
            else ->
                "Love that energy! Always refreshing meeting kind people from around the world on Kindred."
        }
        val now = System.currentTimeMillis()
        dao.insertMessage(
            MessageEntity(
                matchId = matchProfile.id,
                senderId = matchProfile.id,
                senderName = matchProfile.displayName,
                text = reply,
                type = "TEXT",
                createdAt = now
            )
        )
        dao.updateLastMessage(matchProfile.id, reply, now)
    }

    fun observeVoiceRoom(roomId: String): Flow<VoiceRoomEntity?> = dao.observeVoiceRoom(roomId)

    fun observeRoomParticipants(roomId: String): Flow<List<VoiceRoomParticipantEntity>> =
        dao.observeRoomParticipants(roomId)

    fun observeRoomMessages(roomId: String): Flow<List<VoiceRoomMessageEntity>> =
        dao.observeRoomMessages(roomId)

    suspend fun joinVoiceRoom(roomId: String, session: UserSession) {
        val participantId = "${roomId}_${session.userId}"
        dao.upsertParticipant(
            VoiceRoomParticipantEntity(
                id = participantId,
                roomId = roomId,
                userId = session.userId,
                displayName = session.displayName.ifBlank { "You" },
                city = session.city,
                countryFlag = session.countryFlag,
                role = "LISTENER",
                speaking = false,
                muted = true,
                handRaised = false
            )
        )
        dao.adjustRoomListenerCount(roomId, 1)
    }

    suspend fun leaveVoiceRoom(roomId: String, userId: String) {
        dao.removeParticipant(roomId, userId)
        dao.adjustRoomListenerCount(roomId, -1)
    }

    suspend fun toggleStageRole(roomId: String, userId: String, currentlySpeaker: Boolean) {
        val newRole = if (currentlySpeaker) "LISTENER" else "SPEAKER"
        dao.updateParticipantHandAndRole(roomId, userId, raised = !currentlySpeaker, role = newRole)
        dao.updateParticipantMic(roomId, userId, muted = currentlySpeaker, speaking = !currentlySpeaker)
    }

    suspend fun toggleVoiceMic(roomId: String, userId: String, currentlyMuted: Boolean) {
        val nextMuted = !currentlyMuted
        dao.updateParticipantMic(roomId, userId, muted = nextMuted, speaking = !nextMuted)
    }

    suspend fun sendRoomMessage(
        session: UserSession,
        roomId: String,
        rawText: String
    ): ModeratedActionResult {
        val text = rawText.trim()
        if (text.isEmpty()) return ModeratedActionResult.Success

        val check = ModerationEngine.screenText(text)
        if (!check.allowed) {
            return applyModerationPenalty(session, check.severity, check.reason, "VOICE_ROOM")
        }

        dao.insertRoomMessage(
            VoiceRoomMessageEntity(
                roomId = roomId,
                senderId = session.userId,
                senderName = session.displayName.ifBlank { "You" },
                text = text
            )
        )
        return ModeratedActionResult.Success
    }

    suspend fun createVoiceRoom(
        session: UserSession,
        title: String,
        topic: String,
        language: String
    ): ModeratedActionResult {
        val check = ModerationEngine.screenText("$title $topic")
        if (!check.allowed) {
            return applyModerationPenalty(session, check.severity, check.reason, "VOICE_ROOM")
        }
        val roomId = "room_${UUID.randomUUID().toString().take(8)}"
        dao.insertVoiceRoom(
            VoiceRoomEntity(
                id = roomId,
                title = title.trim(),
                topic = topic.trim(),
                language = language.trim(),
                hostId = session.userId,
                hostName = session.displayName.ifBlank { "You" },
                hostCity = session.city,
                hostFlag = session.countryFlag,
                listenerCount = 1,
                createdByMe = true
            )
        )
        dao.upsertParticipant(
            VoiceRoomParticipantEntity(
                id = "${roomId}_${session.userId}",
                roomId = roomId,
                userId = session.userId,
                displayName = session.displayName.ifBlank { "You" },
                city = session.city,
                countryFlag = session.countryFlag,
                role = "HOST",
                speaking = true,
                muted = false
            )
        )
        return ModeratedActionResult.Success
    }

    fun observeEvent(eventId: String): Flow<DatingEventEntity?> = dao.observeEvent(eventId)

    suspend fun toggleEventJoin(eventId: String, join: Boolean) {
        dao.setEventJoined(eventId, join)
    }

    suspend fun createDatingEvent(
        session: UserSession,
        title: String,
        description: String,
        category: String,
        dateLabel: String,
        timeLabel: String,
        isVirtual: Boolean
    ): ModeratedActionResult {
        val check = ModerationEngine.screenText("$title $description")
        if (!check.allowed) {
            return applyModerationPenalty(session, check.severity, check.reason, "EVENT")
        }
        val eventId = "evt_${UUID.randomUUID().toString().take(8)}"
        dao.insertEvent(
            DatingEventEntity(
                id = eventId,
                title = title.trim(),
                description = description.trim(),
                category = category,
                city = if (isVirtual) "Global Live" else session.city,
                country = if (isVirtual) "Worldwide" else session.country,
                countryFlag = if (isVirtual) "🌍" else session.countryFlag,
                isVirtual = isVirtual,
                dateLabel = dateLabel.ifBlank { "This Weekend" },
                timeLabel = timeLabel.ifBlank { "7:00 PM" },
                hostName = session.displayName.ifBlank { "You" },
                attendeeCount = 1,
                maxAttendees = 30,
                joined = true,
                createdByMe = true
            )
        )
        return ModeratedActionResult.Success
    }

    suspend fun reportEvent(reporterId: String, event: DatingEventEntity, reason: String) {
        dao.markEventReported(event.id)
        dao.insertReport(
            ModerationReportEntity(
                reporterId = reporterId,
                targetUserId = event.id,
                targetName = event.title,
                reason = reason,
                context = "EVENT",
                details = "Reported event hosted by ${event.hostName}",
                actionTaken = "EVENT_REMOVED"
            )
        )
    }

    suspend fun reportAndBanUser(
        reporterId: String,
        targetUserId: String,
        targetName: String,
        reason: String,
        context: String,
        details: String,
        banAbusiveUser: Boolean
    ) {
        dao.restrictProfile(
            profileId = targetUserId,
            banUser = banAbusiveUser,
            reason = reason,
            addedStrikes = if (banAbusiveUser) 3 else 1
        )
        if (banAbusiveUser) {
            dao.banParticipantFromAllRooms(targetUserId)
            dao.insertBannedAccount(
                BannedAccountEntity(
                    phoneNumber = "id:$targetUserId",
                    userId = targetUserId,
                    displayName = targetName,
                    reason = reason,
                    strikeCount = 3
                )
            )
        }
        dao.insertReport(
            ModerationReportEntity(
                reporterId = reporterId,
                targetUserId = targetUserId,
                targetName = targetName,
                reason = reason,
                context = context,
                details = details.ifBlank { "Community safety enforcement" },
                actionTaken = if (banAbusiveUser) "ID_BANNED" else "BLOCKED"
            )
        )
    }

    suspend fun unblockUser(profileId: String) {
        dao.unblockProfile(profileId)
    }

    private suspend fun applyModerationPenalty(
        session: UserSession,
        severity: ModerationSeverity,
        reason: String,
        context: String
    ): ModeratedActionResult {
        val nextStrikes = if (severity == ModerationSeverity.INSTANT_BAN) {
            ModerationEngine.MAX_STRIKES
        } else {
            session.strikeCount + 1
        }
        val shouldBan = severity == ModerationSeverity.INSTANT_BAN || nextStrikes >= ModerationEngine.MAX_STRIKES
        prefs.recordStrike(nextStrikes, shouldBan, if (shouldBan) reason else "")

        if (shouldBan) {
            dao.insertBannedAccount(
                BannedAccountEntity(
                    phoneNumber = session.phoneNumber,
                    userId = session.userId,
                    displayName = session.displayName.ifBlank { session.phoneNumber },
                    reason = reason,
                    strikeCount = nextStrikes
                )
            )
        }

        dao.insertReport(
            ModerationReportEntity(
                reporterId = "SYSTEM_SHIELD",
                targetUserId = session.userId,
                targetName = session.displayName.ifBlank { session.phoneNumber },
                reason = reason,
                context = context,
                details = "Automated abuse detection ($nextStrikes/${ModerationEngine.MAX_STRIKES} strikes)",
                actionTaken = if (shouldBan) "ID_BANNED" else "STRIKE_ADDED"
            )
        )

        return if (shouldBan) {
            ModeratedActionResult.AccountBanned(reason)
        } else {
            ModeratedActionResult.StrikeIssued(nextStrikes, ModerationEngine.MAX_STRIKES, reason)
        }
    }

    suspend fun signOut() {
        prefs.signOut()
    }
}
