package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.BannedAccountEntity
import com.example.data.model.DatingEventEntity
import com.example.data.model.MessageEntity
import com.example.data.model.ModerationReportEntity
import com.example.data.model.UserProfileEntity
import com.example.data.model.VoiceRoomEntity
import com.example.data.model.VoiceRoomMessageEntity
import com.example.data.model.VoiceRoomParticipantEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface KindredDao {

    // Profiles & Matching
    @Query("SELECT * FROM profiles WHERE blocked = 0 AND banned = 0 AND likedByMe = 0 AND passedByMe = 0 AND matched = 0 ORDER BY online DESC, verified DESC")
    fun observeDiscoverProfiles(): Flow<List<UserProfileEntity>>

    @Query("SELECT * FROM profiles WHERE matched = 1 AND blocked = 0 AND banned = 0 ORDER BY lastMessageTime DESC")
    fun observeMatchedProfiles(): Flow<List<UserProfileEntity>>

    @Query("SELECT * FROM profiles WHERE (blocked = 1 OR banned = 1)")
    fun observeRestrictedProfiles(): Flow<List<UserProfileEntity>>

    @Query("SELECT * FROM profiles WHERE id = :profileId LIMIT 1")
    fun observeProfile(profileId: String): Flow<UserProfileEntity?>

    @Query("SELECT * FROM profiles WHERE id = :profileId LIMIT 1")
    suspend fun getProfileOnce(profileId: String): UserProfileEntity?

    @Query("SELECT COUNT(*) FROM profiles")
    suspend fun countProfiles(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfiles(profiles: List<UserProfileEntity>)

    @Query("UPDATE profiles SET likedByMe = 1, matched = :isMatch, lastMessagePreview = :preview, lastMessageTime = :timestamp WHERE id = :profileId")
    suspend fun markLiked(profileId: String, isMatch: Boolean, preview: String, timestamp: Long)

    @Query("UPDATE profiles SET passedByMe = 1 WHERE id = :profileId")
    suspend fun markPassed(profileId: String)

    @Query("UPDATE profiles SET passedByMe = 0 WHERE passedByMe = 1 AND matched = 0 AND blocked = 0 AND banned = 0")
    suspend fun resetPassedProfiles()

    @Query("UPDATE profiles SET blocked = 1, banned = :banUser, banReason = :reason, strikeCount = strikeCount + :addedStrikes WHERE id = :profileId")
    suspend fun restrictProfile(profileId: String, banUser: Boolean, reason: String, addedStrikes: Int)

    @Query("UPDATE profiles SET blocked = 0 WHERE id = :profileId AND banned = 0")
    suspend fun unblockProfile(profileId: String)

    @Query("UPDATE profiles SET lastMessagePreview = :preview, lastMessageTime = :timestamp WHERE id = :profileId")
    suspend fun updateLastMessage(profileId: String, preview: String, timestamp: Long)

    // Messages
    @Query("SELECT * FROM messages WHERE matchId = :matchId ORDER BY createdAt ASC")
    fun observeMessages(matchId: String): Flow<List<MessageEntity>>

    @Insert
    suspend fun insertMessage(message: MessageEntity)

    // Voice Rooms
    @Query("SELECT * FROM voice_rooms ORDER BY isLive DESC, listenerCount DESC")
    fun observeVoiceRooms(): Flow<List<VoiceRoomEntity>>

    @Query("SELECT * FROM voice_rooms WHERE id = :roomId LIMIT 1")
    fun observeVoiceRoom(roomId: String): Flow<VoiceRoomEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVoiceRooms(rooms: List<VoiceRoomEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVoiceRoom(room: VoiceRoomEntity)

    @Query("SELECT * FROM voice_room_participants WHERE roomId = :roomId AND bannedFromRoom = 0 ORDER BY CASE role WHEN 'HOST' THEN 0 WHEN 'SPEAKER' THEN 1 ELSE 2 END")
    fun observeRoomParticipants(roomId: String): Flow<List<VoiceRoomParticipantEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoomParticipants(participants: List<VoiceRoomParticipantEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertParticipant(participant: VoiceRoomParticipantEntity)

    @Query("DELETE FROM voice_room_participants WHERE roomId = :roomId AND userId = :userId")
    suspend fun removeParticipant(roomId: String, userId: String)

    @Query("UPDATE voice_room_participants SET muted = :muted, speaking = :speaking WHERE roomId = :roomId AND userId = :userId")
    suspend fun updateParticipantMic(roomId: String, userId: String, muted: Boolean, speaking: Boolean)

    @Query("UPDATE voice_room_participants SET handRaised = :raised, role = :role WHERE roomId = :roomId AND userId = :userId")
    suspend fun updateParticipantHandAndRole(roomId: String, userId: String, raised: Boolean, role: String)

    @Query("UPDATE voice_room_participants SET bannedFromRoom = 1 WHERE userId = :userId")
    suspend fun banParticipantFromAllRooms(userId: String)

    @Query("SELECT * FROM voice_room_messages WHERE roomId = :roomId ORDER BY createdAt ASC")
    fun observeRoomMessages(roomId: String): Flow<List<VoiceRoomMessageEntity>>

    @Insert
    suspend fun insertRoomMessage(message: VoiceRoomMessageEntity)

    @Query("UPDATE voice_rooms SET listenerCount = listenerCount + :delta WHERE id = :roomId")
    suspend fun adjustRoomListenerCount(roomId: String, delta: Int)

    // Dating Events
    @Query("SELECT * FROM dating_events WHERE reported = 0 ORDER BY joined DESC, attendeeCount DESC")
    fun observeEvents(): Flow<List<DatingEventEntity>>

    @Query("SELECT * FROM dating_events WHERE id = :eventId LIMIT 1")
    fun observeEvent(eventId: String): Flow<DatingEventEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvents(events: List<DatingEventEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: DatingEventEntity)

    @Query("UPDATE dating_events SET joined = :joined, attendeeCount = CASE WHEN :joined = 1 THEN attendeeCount + 1 ELSE MAX(0, attendeeCount - 1) END WHERE id = :eventId")
    suspend fun setEventJoined(eventId: String, joined: Boolean)

    @Query("UPDATE dating_events SET reported = 1 WHERE id = :eventId")
    suspend fun markEventReported(eventId: String)

    // Moderation Reports & Banned Accounts
    @Query("SELECT * FROM moderation_reports ORDER BY createdAt DESC")
    fun observeReports(): Flow<List<ModerationReportEntity>>

    @Insert
    suspend fun insertReport(report: ModerationReportEntity)

    @Query("SELECT * FROM banned_accounts WHERE phoneNumber = :phoneNumber LIMIT 1")
    suspend fun getBannedAccountByPhone(phoneNumber: String): BannedAccountEntity?

    @Query("SELECT * FROM banned_accounts ORDER BY bannedAt DESC")
    fun observeBannedAccounts(): Flow<List<BannedAccountEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBannedAccount(banned: BannedAccountEntity)
}
