package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.KindredDatabase
import com.example.data.local.SessionPreferences
import com.example.data.location.LocationHelper
import com.example.data.model.BannedAccountEntity
import com.example.data.model.CountryCodeOption
import com.example.data.model.DatingEventEntity
import com.example.data.model.GlobalCountryOptions
import com.example.data.model.MatchFilters
import com.example.data.model.MatchScope
import com.example.data.model.MessageEntity
import com.example.data.model.ModerationReportEntity
import com.example.data.model.UserProfileEntity
import com.example.data.model.UserSession
import com.example.data.model.VoiceRoomEntity
import com.example.data.model.VoiceRoomMessageEntity
import com.example.data.model.VoiceRoomParticipantEntity
import com.example.data.repository.KindredRepository
import com.example.data.repository.ModeratedActionResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

data class ProfileWithDistance(
    val profile: UserProfileEntity,
    val distanceKm: Int
)

data class OtpAuthUiState(
    val selectedCountry: CountryCodeOption = GlobalCountryOptions.first(),
    val phoneInput: String = "",
    val otpSent: Boolean = false,
    val generatedOtp: String = "",
    val otpInput: String = "",
    val resendSeconds: Int = 0,
    val errorMessage: String? = null,
    val bannedNotice: BannedAccountEntity? = null
)

data class ModerationAlert(
    val title: String,
    val message: String,
    val isBan: Boolean
)

class KindredViewModel(private val repository: KindredRepository) : ViewModel() {

    val session: StateFlow<UserSession> = repository.sessionFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserSession())

    val filters: StateFlow<MatchFilters> = repository.filtersFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MatchFilters())

    val discoverProfiles: StateFlow<List<ProfileWithDistance>> = combine(
        repository.discoverProfilesFlow,
        session,
        filters
    ) { profiles, currentSession, currentFilters ->
        profiles.map { profile ->
            val dist = LocationHelper.distanceKm(
                currentSession.latitude,
                currentSession.longitude,
                profile.latitude,
                profile.longitude
            )
            ProfileWithDistance(profile, dist)
        }.filter { item ->
            val p = item.profile
            val ageMatch = p.age in currentFilters.minAge..currentFilters.maxAge
            val verifiedMatch = !currentFilters.verifiedOnly || p.verified
            val langMatch = currentFilters.languageFilter == "All" ||
                p.languages.contains(currentFilters.languageFilter, ignoreCase = true)
            val scopeMatch = when (currentFilters.scope) {
                MatchScope.GLOBAL -> true
                MatchScope.COUNTRY -> p.country.equals(currentSession.country, ignoreCase = true)
                MatchScope.NEARBY -> item.distanceKm <= currentFilters.maxDistanceKm.toInt()
            }
            ageMatch && verifiedMatch && langMatch && scopeMatch
        }.sortedWith(
            compareBy<ProfileWithDistance> {
                if (currentFilters.scope == MatchScope.NEARBY) it.distanceKm else if (it.profile.online) 0 else 1
            }.thenBy { it.distanceKm }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val matches: StateFlow<List<UserProfileEntity>> = repository.matchedProfilesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val restrictedProfiles: StateFlow<List<UserProfileEntity>> = repository.restrictedProfilesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val voiceRooms: StateFlow<List<VoiceRoomEntity>> = repository.voiceRoomsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val events: StateFlow<List<DatingEventEntity>> = repository.eventsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val reports: StateFlow<List<ModerationReportEntity>> = repository.reportsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bannedAccounts: StateFlow<List<BannedAccountEntity>> = repository.bannedAccountsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _otpState = MutableStateFlow(OtpAuthUiState())
    val otpState: StateFlow<OtpAuthUiState> = _otpState.asStateFlow()

    private val _celebratedMatch = MutableStateFlow<UserProfileEntity?>(null)
    val celebratedMatch: StateFlow<UserProfileEntity?> = _celebratedMatch.asStateFlow()

    private val _moderationAlert = MutableStateFlow<ModerationAlert?>(null)
    val moderationAlert: StateFlow<ModerationAlert?> = _moderationAlert.asStateFlow()

    private val _bannerMessage = MutableStateFlow<String?>(null)
    val bannerMessage: StateFlow<String?> = _bannerMessage.asStateFlow()

    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun selectCountry(option: CountryCodeOption) {
        _otpState.value = _otpState.value.copy(selectedCountry = option, errorMessage = null)
    }

    fun updatePhoneInput(input: String) {
        val cleaned = input.filter { it.isDigit() || it == ' ' || it == '-' }.take(15)
        _otpState.value = _otpState.value.copy(
            phoneInput = cleaned,
            errorMessage = null,
            bannedNotice = null
        )
    }

    fun updateOtpInput(input: String) {
        val cleaned = input.filter { it.isDigit() }.take(6)
        _otpState.value = _otpState.value.copy(otpInput = cleaned, errorMessage = null)
    }

    fun requestOtp() {
        val state = _otpState.value
        val digits = state.phoneInput.filter { it.isDigit() }
        if (digits.length < 7) {
            _otpState.value = state.copy(errorMessage = "Please enter at least 7 digits for your phone number.")
            return
        }
        val fullPhone = "${state.selectedCountry.code}$digits"
        viewModelScope.launch {
            val banned = repository.checkPhoneBanned(fullPhone)
            if (banned != null) {
                _otpState.value = _otpState.value.copy(
                    bannedNotice = banned,
                    errorMessage = "This phone number is permanently banned for community abuse."
                )
                return@launch
            }
            val code = (100000 + Random.nextInt(900000)).toString()
            _otpState.value = _otpState.value.copy(
                otpSent = true,
                generatedOtp = code,
                otpInput = "",
                resendSeconds = 30,
                errorMessage = null,
                bannedNotice = null
            )
            startResendTimer()
        }
    }

    fun resetPhoneStep() {
        timerJob?.cancel()
        _otpState.value = _otpState.value.copy(
            otpSent = false,
            generatedOtp = "",
            otpInput = "",
            resendSeconds = 0,
            errorMessage = null
        )
    }

    fun verifyOtp() {
        val state = _otpState.value
        if (state.otpInput.length != 6 || state.otpInput != state.generatedOtp) {
            _otpState.value = state.copy(errorMessage = "Invalid 6-digit OTP code. Please check the verification banner and try again.")
            return
        }
        val digits = state.phoneInput.filter { it.isDigit() }
        val fullPhone = "${state.selectedCountry.code}$digits"
        viewModelScope.launch {
            val banned = repository.checkPhoneBanned(fullPhone)
            if (banned != null) {
                _otpState.value = _otpState.value.copy(bannedNotice = banned)
                return@launch
            }
            timerJob?.cancel()
            repository.completePhoneLogin(fullPhone, state.selectedCountry)
            _otpState.value = OtpAuthUiState()
        }
    }

    private fun startResendTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_otpState.value.resendSeconds > 0) {
                delay(1000L)
                _otpState.value = _otpState.value.copy(
                    resendSeconds = (_otpState.value.resendSeconds - 1).coerceAtLeast(0)
                )
            }
        }
    }

    fun saveOnboardingProfile(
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
    ) {
        viewModelScope.launch {
            val result = repository.saveOnboardingProfile(
                session = session.value,
                displayName = displayName,
                age = age,
                pronouns = pronouns,
                city = city,
                country = country,
                bio = bio,
                interests = interests,
                languages = languages,
                lookingFor = lookingFor,
                photoUri = photoUri
            )
            handleModerationOutcome(result)
        }
    }

    fun updatePhotoUri(uri: String) {
        viewModelScope.launch {
            repository.updatePhotoUri(uri)
            _bannerMessage.value = "Profile photo updated"
        }
    }

    fun refreshGpsLocation(context: Context) {
        viewModelScope.launch {
            val ok = repository.refreshLocation(context)
            _bannerMessage.value = if (ok) {
                "Location synced for distance-based matching"
            } else {
                "Using selected city hub (GPS fix unavailable)"
            }
        }
    }

    fun setLocationHub(option: CountryCodeOption) {
        viewModelScope.launch {
            repository.setLocationHub(option)
            _bannerMessage.value = "Location set to ${option.defaultCity}, ${option.country}"
        }
    }

    fun updateFilters(newFilters: MatchFilters) {
        viewModelScope.launch {
            repository.updateFilters(newFilters)
        }
    }

    fun likeProfile(profile: UserProfileEntity, isSuperConnect: Boolean = false) {
        viewModelScope.launch {
            val isMatch = repository.likeProfile(profile, isSuperConnect)
            if (isMatch) {
                _celebratedMatch.value = profile
            }
        }
    }

    fun dismissCelebratedMatch() {
        _celebratedMatch.value = null
    }

    fun passProfile(profileId: String) {
        viewModelScope.launch {
            repository.passProfile(profileId)
        }
    }

    fun resetPasses() {
        viewModelScope.launch {
            repository.resetPasses()
        }
    }

    fun observeMessages(matchId: String): Flow<List<MessageEntity>> =
        repository.observeMessages(matchId)

    fun observeProfile(profileId: String): Flow<UserProfileEntity?> =
        repository.observeProfile(profileId)

    fun sendChatMessage(matchProfile: UserProfileEntity, text: String, type: String = "TEXT") {
        viewModelScope.launch {
            val result = repository.sendChatMessage(session.value, matchProfile, text, type)
            if (result is ModeratedActionResult.Success) {
                repository.generateMatchReply(matchProfile, text)
            } else {
                handleModerationOutcome(result)
            }
        }
    }

    fun observeVoiceRoom(roomId: String): Flow<VoiceRoomEntity?> =
        repository.observeVoiceRoom(roomId)

    fun observeRoomParticipants(roomId: String): Flow<List<VoiceRoomParticipantEntity>> =
        repository.observeRoomParticipants(roomId)

    fun observeRoomMessages(roomId: String): Flow<List<VoiceRoomMessageEntity>> =
        repository.observeRoomMessages(roomId)

    fun joinVoiceRoom(roomId: String) {
        viewModelScope.launch {
            repository.joinVoiceRoom(roomId, session.value)
        }
    }

    fun leaveVoiceRoom(roomId: String) {
        viewModelScope.launch {
            repository.leaveVoiceRoom(roomId, session.value.userId)
        }
    }

    fun toggleStageRole(roomId: String, currentlySpeaker: Boolean) {
        viewModelScope.launch {
            repository.toggleStageRole(roomId, session.value.userId, currentlySpeaker)
        }
    }

    fun toggleVoiceMic(roomId: String, currentlyMuted: Boolean) {
        viewModelScope.launch {
            repository.toggleVoiceMic(roomId, session.value.userId, currentlyMuted)
        }
    }

    fun sendRoomMessage(roomId: String, text: String) {
        viewModelScope.launch {
            val result = repository.sendRoomMessage(session.value, roomId, text)
            handleModerationOutcome(result)
        }
    }

    fun createVoiceRoom(title: String, topic: String, language: String) {
        viewModelScope.launch {
            val result = repository.createVoiceRoom(session.value, title, topic, language)
            if (result is ModeratedActionResult.Success) {
                _bannerMessage.value = "Voice room is now live!"
            } else {
                handleModerationOutcome(result)
            }
        }
    }

    fun observeEvent(eventId: String): Flow<DatingEventEntity?> =
        repository.observeEvent(eventId)

    fun toggleEventJoin(eventId: String, join: Boolean) {
        viewModelScope.launch {
            repository.toggleEventJoin(eventId, join)
            _bannerMessage.value = if (join) "You joined this dating event!" else "Left event RSVP"
        }
    }

    fun createDatingEvent(
        title: String,
        description: String,
        category: String,
        dateLabel: String,
        timeLabel: String,
        isVirtual: Boolean
    ) {
        viewModelScope.launch {
            val result = repository.createDatingEvent(
                session.value, title, description, category, dateLabel, timeLabel, isVirtual
            )
            if (result is ModeratedActionResult.Success) {
                _bannerMessage.value = "Dating event published!"
            } else {
                handleModerationOutcome(result)
            }
        }
    }

    fun reportEvent(event: DatingEventEntity, reason: String) {
        viewModelScope.launch {
            repository.reportEvent(session.value.userId, event, reason)
            _bannerMessage.value = "Event removed for safety review."
        }
    }

    fun reportAndBanUser(
        targetUserId: String,
        targetName: String,
        reason: String,
        context: String,
        details: String,
        banAbusiveUser: Boolean
    ) {
        viewModelScope.launch {
            repository.reportAndBanUser(
                reporterId = session.value.userId,
                targetUserId = targetUserId,
                targetName = targetName,
                reason = reason,
                context = context,
                details = details,
                banAbusiveUser = banAbusiveUser
            )
            _bannerMessage.value = if (banAbusiveUser) {
                "$targetName's ID has been banned and removed from your community."
            } else {
                "$targetName has been blocked."
            }
        }
    }

    fun unblockUser(profileId: String) {
        viewModelScope.launch {
            repository.unblockUser(profileId)
            _bannerMessage.value = "User unblocked"
        }
    }

    fun dismissModerationAlert() {
        _moderationAlert.value = null
    }

    fun clearBanner() {
        _bannerMessage.value = null
    }

    fun signOut() {
        viewModelScope.launch {
            repository.signOut()
        }
    }

    private fun handleModerationOutcome(result: ModeratedActionResult) {
        when (result) {
            is ModeratedActionResult.Success -> Unit
            is ModeratedActionResult.StrikeIssued -> {
                _moderationAlert.value = ModerationAlert(
                    title = "Abuse Blocked (Strike ${result.strikeCount}/${result.maxStrikes})",
                    message = result.reason,
                    isBan = false
                )
            }
            is ModeratedActionResult.AccountBanned -> {
                _moderationAlert.value = ModerationAlert(
                    title = "ID Permanently Banned",
                    message = result.reason,
                    isBan = true
                )
            }
        }
    }

    class Factory(private val context: Context) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val db = KindredDatabase.getInstance(context)
            val prefs = SessionPreferences(context)
            val repo = KindredRepository(db.kindredDao(), prefs)
            return KindredViewModel(repo) as T
        }
    }
}
