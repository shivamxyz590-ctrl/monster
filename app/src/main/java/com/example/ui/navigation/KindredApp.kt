package com.example.ui.navigation

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.components.ModerationWarningDialog
import com.example.ui.screens.BannedAccountScreen
import com.example.ui.screens.ChatDetailScreen
import com.example.ui.screens.ChatListScreen
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.EventDetailScreen
import com.example.ui.screens.EventsScreen
import com.example.ui.screens.PhoneAuthScreen
import com.example.ui.screens.ProfileOnboardingScreen
import com.example.ui.screens.ProfileSafetyScreen
import com.example.ui.screens.VideoCallScreen
import com.example.ui.screens.VoiceRoomDetailScreen
import com.example.ui.screens.VoiceRoomsScreen
import com.example.ui.viewmodel.KindredViewModel

object KindredRoutes {
    const val DISCOVER = "discover"
    const val VOICE_ROOMS = "voice_rooms"
    const val VOICE_ROOM_DETAIL = "voice_room/{roomId}"
    const val EVENTS = "events"
    const val EVENT_DETAIL = "event/{eventId}"
    const val CHATS = "chats"
    const val CHAT_DETAIL = "chat/{matchId}"
    const val VIDEO_CALL = "video_call/{matchId}"
    const val PROFILE = "profile"

    fun voiceRoomDetail(roomId: String) = "voice_room/$roomId"
    fun eventDetail(eventId: String) = "event/$eventId"
    fun chatDetail(matchId: String) = "chat/$matchId"
    fun videoCall(matchId: String) = "video_call/$matchId"
}

private data class NavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
fun KindredApp(viewModel: KindredViewModel) {
    val session by viewModel.session.collectAsStateWithLifecycle()
    val otpState by viewModel.otpState.collectAsStateWithLifecycle()
    val moderationAlert by viewModel.moderationAlert.collectAsStateWithLifecycle()
    val bannerMessage by viewModel.bannerMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(bannerMessage) {
        bannerMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearBanner()
        }
    }

    when {
        session.isBanned -> {
            BannedAccountScreen(
                session = session,
                onSignOut = viewModel::signOut
            )
        }
        !session.isLoggedIn -> {
            PhoneAuthScreen(
                otpState = otpState,
                onSelectCountry = viewModel::selectCountry,
                onPhoneChange = viewModel::updatePhoneInput,
                onRequestOtp = viewModel::requestOtp,
                onOtpChange = viewModel::updateOtpInput,
                onVerifyOtp = viewModel::verifyOtp,
                onChangePhone = viewModel::resetPhoneStep
            )
        }
        !session.isOnboarded -> {
            ProfileOnboardingScreen(
                session = session,
                onSaveProfile = viewModel::saveOnboardingProfile
            )
        }
        else -> {
            KindredMainShell(
                viewModel = viewModel,
                snackbarHostState = snackbarHostState
            )
        }
    }

    moderationAlert?.let { alert ->
        ModerationWarningDialog(
            alert = alert,
            onDismiss = viewModel::dismissModerationAlert
        )
    }
}

@Composable
private fun KindredMainShell(
    viewModel: KindredViewModel,
    snackbarHostState: SnackbarHostState
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val session by viewModel.session.collectAsStateWithLifecycle()
    val filters by viewModel.filters.collectAsStateWithLifecycle()
    val discoverProfiles by viewModel.discoverProfiles.collectAsStateWithLifecycle()
    val celebratedMatch by viewModel.celebratedMatch.collectAsStateWithLifecycle()
    val matches by viewModel.matches.collectAsStateWithLifecycle()
    val voiceRooms by viewModel.voiceRooms.collectAsStateWithLifecycle()
    val events by viewModel.events.collectAsStateWithLifecycle()
    val restrictedProfiles by viewModel.restrictedProfiles.collectAsStateWithLifecycle()
    val reports by viewModel.reports.collectAsStateWithLifecycle()
    val bannedAccounts by viewModel.bannedAccounts.collectAsStateWithLifecycle()

    val tabs = remember {
        listOf(
            NavTab(KindredRoutes.DISCOVER, "Discover", Icons.Filled.Explore, Icons.Outlined.Explore, "nav_discover"),
            NavTab(KindredRoutes.VOICE_ROOMS, "Voice", Icons.Filled.GraphicEq, Icons.Outlined.GraphicEq, "nav_voice"),
            NavTab(KindredRoutes.EVENTS, "Events", Icons.Filled.Event, Icons.Outlined.Event, "nav_events"),
            NavTab(KindredRoutes.CHATS, "Chats", Icons.Filled.ChatBubble, Icons.Outlined.ChatBubbleOutline, "nav_chats"),
            NavTab(KindredRoutes.PROFILE, "Safety", Icons.Filled.Shield, Icons.Outlined.Shield, "nav_profile")
        )
    }

    val topLevelRoutes = remember { tabs.map { it.route }.toSet() }
    val showNavigationChrome = currentRoute in topLevelRoutes

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (showNavigationChrome && !useRail) {
                    NavigationBar {
                        tabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    if (!selected) {
                                        navController.navigate(tab.route) {
                                            popUpTo(KindredRoutes.DISCOVER) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                icon = {
                                    if (tab.route == KindredRoutes.CHATS && matches.isNotEmpty()) {
                                        BadgedBox(badge = { Badge { Text("${matches.size}") } }) {
                                            Icon(
                                                if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.label
                                            )
                                        }
                                    } else {
                                        Icon(
                                            if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    }
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showNavigationChrome && useRail) {
                    NavigationRail {
                        tabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    if (!selected) {
                                        navController.navigate(tab.route) {
                                            popUpTo(KindredRoutes.DISCOVER) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                icon = {
                                    Icon(
                                        if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = KindredRoutes.DISCOVER,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(KindredRoutes.DISCOVER) {
                        DiscoverScreen(
                            session = session,
                            profiles = discoverProfiles,
                            filters = filters,
                            celebratedMatch = celebratedMatch,
                            onLike = viewModel::likeProfile,
                            onPass = viewModel::passProfile,
                            onResetPasses = viewModel::resetPasses,
                            onUpdateFilters = viewModel::updateFilters,
                            onRefreshGps = { viewModel.refreshGpsLocation(context) },
                            onSelectLocationHub = viewModel::setLocationHub,
                            onReportAndBan = { target, reason, details, ban ->
                                viewModel.reportAndBanUser(target.id, target.displayName, reason, "PROFILE", details, ban)
                            },
                            onDismissCelebration = viewModel::dismissCelebratedMatch,
                            onOpenChat = { matchId -> navController.navigate(KindredRoutes.chatDetail(matchId)) },
                            onStartVideoCall = { matchId -> navController.navigate(KindredRoutes.videoCall(matchId)) }
                        )
                    }

                    composable(KindredRoutes.VOICE_ROOMS) {
                        VoiceRoomsScreen(
                            rooms = voiceRooms,
                            onJoinRoom = { roomId -> navController.navigate(KindredRoutes.voiceRoomDetail(roomId)) },
                            onCreateRoom = viewModel::createVoiceRoom
                        )
                    }

                    composable(
                        route = KindredRoutes.VOICE_ROOM_DETAIL,
                        arguments = listOf(navArgument("roomId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val roomId = backStackEntry.arguments?.getString("roomId") ?: return@composable
                        val room by viewModel.observeVoiceRoom(roomId).collectAsStateWithLifecycle(initialValue = null)
                        val participants by viewModel.observeRoomParticipants(roomId).collectAsStateWithLifecycle(initialValue = emptyList())
                        val roomMessages by viewModel.observeRoomMessages(roomId).collectAsStateWithLifecycle(initialValue = emptyList())

                        VoiceRoomDetailScreen(
                            roomId = roomId,
                            room = room,
                            participants = participants,
                            messages = roomMessages,
                            session = session,
                            onEnterRoom = { viewModel.joinVoiceRoom(roomId) },
                            onCleanupRoom = { viewModel.leaveVoiceRoom(roomId) },
                            onNavigateBack = { navController.popBackStack() },
                            onToggleStageRole = { currentlySpeaker -> viewModel.toggleStageRole(roomId, currentlySpeaker) },
                            onToggleMic = { currentlyMuted -> viewModel.toggleVoiceMic(roomId, currentlyMuted) },
                            onSendRoomMessage = { text -> viewModel.sendRoomMessage(roomId, text) },
                            onReportAndBanParticipant = { participant, reason, details, ban ->
                                viewModel.reportAndBanUser(
                                    participant.userId,
                                    participant.displayName,
                                    reason,
                                    "VOICE_ROOM",
                                    details,
                                    ban
                                )
                            }
                        )
                    }

                    composable(KindredRoutes.EVENTS) {
                        EventsScreen(
                            events = events,
                            onOpenEvent = { eventId -> navController.navigate(KindredRoutes.eventDetail(eventId)) },
                            onToggleJoin = viewModel::toggleEventJoin,
                            onCreateEvent = viewModel::createDatingEvent
                        )
                    }

                    composable(
                        route = KindredRoutes.EVENT_DETAIL,
                        arguments = listOf(navArgument("eventId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val eventId = backStackEntry.arguments?.getString("eventId") ?: return@composable
                        val event by viewModel.observeEvent(eventId).collectAsStateWithLifecycle(initialValue = null)

                        EventDetailScreen(
                            event = event,
                            onBack = { navController.popBackStack() },
                            onToggleJoin = viewModel::toggleEventJoin,
                            onOpenLinkedRoom = { roomId -> navController.navigate(KindredRoutes.voiceRoomDetail(roomId)) },
                            onReportEvent = viewModel::reportEvent
                        )
                    }

                    composable(KindredRoutes.CHATS) {
                        ChatListScreen(
                            matches = matches,
                            onOpenChat = { matchId -> navController.navigate(KindredRoutes.chatDetail(matchId)) },
                            onStartVideoCall = { matchId -> navController.navigate(KindredRoutes.videoCall(matchId)) }
                        )
                    }

                    composable(
                        route = KindredRoutes.CHAT_DETAIL,
                        arguments = listOf(navArgument("matchId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val matchId = backStackEntry.arguments?.getString("matchId") ?: return@composable
                        val matchProfile by viewModel.observeProfile(matchId).collectAsStateWithLifecycle(initialValue = null)
                        val messages by viewModel.observeMessages(matchId).collectAsStateWithLifecycle(initialValue = emptyList())

                        ChatDetailScreen(
                            session = session,
                            matchProfile = matchProfile,
                            messages = messages,
                            onBack = { navController.popBackStack() },
                            onSendMessage = viewModel::sendChatMessage,
                            onStartVideoCall = { id -> navController.navigate(KindredRoutes.videoCall(id)) },
                            onReportAndBan = { target, reason, details, ban ->
                                viewModel.reportAndBanUser(target.id, target.displayName, reason, "CHAT", details, ban)
                            }
                        )
                    }

                    composable(
                        route = KindredRoutes.VIDEO_CALL,
                        arguments = listOf(navArgument("matchId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val matchId = backStackEntry.arguments?.getString("matchId") ?: return@composable
                        val matchProfile by viewModel.observeProfile(matchId).collectAsStateWithLifecycle(initialValue = null)

                        VideoCallScreen(
                            matchProfile = matchProfile,
                            onEndCall = { navController.popBackStack() },
                            onReportAndBan = { target, reason, details, ban ->
                                viewModel.reportAndBanUser(target.id, target.displayName, reason, "VIDEO_CALL", details, ban)
                            }
                        )
                    }

                    composable(KindredRoutes.PROFILE) {
                        ProfileSafetyScreen(
                            session = session,
                            restrictedProfiles = restrictedProfiles,
                            reports = reports,
                            bannedAccounts = bannedAccounts,
                            onUpdatePhotoUri = viewModel::updatePhotoUri,
                            onUnblockUser = viewModel::unblockUser,
                            onSignOut = viewModel::signOut
                        )
                    }
                }
            }
        }
    }
}
