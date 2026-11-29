package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Hearing
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.model.UserSession
import com.example.data.model.VoiceRoomEntity
import com.example.data.model.VoiceRoomMessageEntity
import com.example.data.model.VoiceRoomParticipantEntity
import com.example.ui.components.CommunitySafetyBadge
import com.example.ui.components.KindredAvatar
import com.example.ui.components.ReportAbuseDialog

@Composable
fun VoiceRoomsScreen(
    rooms: List<VoiceRoomEntity>,
    onJoinRoom: (String) -> Unit,
    onCreateRoom: (title: String, topic: String, language: String) -> Unit
) {
    var selectedTopic by remember { mutableStateOf("All") }
    var showCreateDialog by remember { mutableStateOf(false) }

    val topics = listOf("All", "Dating & Vibes", "Culture & Travel", "Music Lounge", "Film & Books")
    val filteredRooms = remember(rooms, selectedTopic) {
        if (selectedTopic == "All") rooms else rooms.filter { it.topic.equals(selectedTopic, ignoreCase = true) }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .clip(RoundedCornerShape(24.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_voice_lounge_banner),
                        contentDescription = "Voice lounge illustration",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xDD141013))))
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(18.dp)
                    ) {
                        CommunitySafetyBadge("Live Audio Socializing")
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Voice Rooms",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                        Text(
                            "Connect over voices and stories before meeting in person.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(topics) { topic ->
                        FilterChip(
                            selected = selectedTopic == topic,
                            onClick = { selectedTopic = topic },
                            label = { Text(topic) }
                        )
                    }
                }
            }

            items(filteredRooms, key = { it.id }) { room ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onJoinRoom(room.id) }
                        .testTag("voice_room_card_${room.id}"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(50)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        Icons.Filled.GraphicEq,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        "LIVE • ${room.topic}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Filled.Hearing,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text("${room.listenerCount} in room", style = MaterialTheme.typography.labelMedium)
                            }
                        }

                        Text(room.title, style = MaterialTheme.typography.titleLarge)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    "Hosted by ${room.hostName} ${room.hostFlag} ${room.hostCity}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    "Languages: ${room.language}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                            }
                            Button(
                                onClick = { onJoinRoom(room.id) },
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.testTag("join_room_button_${room.id}")
                            ) {
                                Text("Join Audio")
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(72.dp)) }
        }

        FloatingActionButton(
            onClick = { showCreateDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("create_voice_room_fab"),
            containerColor = MaterialTheme.colorScheme.primary
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Host a Voice Room")
        }
    }

    if (showCreateDialog) {
        CreateVoiceRoomDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { title, topic, lang ->
                onCreateRoom(title, topic, lang)
                showCreateDialog = false
            }
        )
    }
}

@Composable
private fun CreateVoiceRoomDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var topic by remember { mutableStateOf("Dating & Vibes") }
    var language by remember { mutableStateOf("English") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Host a Voice Room") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Start a friendly audio lounge so people can socialize before meeting in person.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(60) },
                    label = { Text("Room Title") },
                    placeholder = { Text("e.g., Cozy Coffee Chat & Travel Stories") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_room_title_input")
                )
                OutlinedTextField(
                    value = topic,
                    onValueChange = { topic = it.take(30) },
                    label = { Text("Topic") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = language,
                    onValueChange = { language = it.take(30) },
                    label = { Text("Language(s)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) onCreate(title, topic, language)
                },
                enabled = title.isNotBlank(),
                modifier = Modifier.testTag("confirm_create_room_button")
            ) {
                Text("Go Live")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun VoiceRoomDetailScreen(
    roomId: String,
    room: VoiceRoomEntity?,
    participants: List<VoiceRoomParticipantEntity>,
    messages: List<VoiceRoomMessageEntity>,
    session: UserSession,
    onEnterRoom: () -> Unit,
    onCleanupRoom: () -> Unit,
    onNavigateBack: () -> Unit,
    onToggleStageRole: (Boolean) -> Unit,
    onToggleMic: (Boolean) -> Unit,
    onSendRoomMessage: (String) -> Unit,
    onReportAndBanParticipant: (VoiceRoomParticipantEntity, String, String, Boolean) -> Unit
) {
    val context = LocalContext.current
    var chatInput by remember { mutableStateOf("") }
    var reportTarget by remember { mutableStateOf<VoiceRoomParticipantEntity?>(null) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onToggleStageRole(false)
        }
    }

    DisposableEffect(roomId) {
        onEnterRoom()
        onDispose {
            onCleanupRoom()
        }
    }

    val myParticipant = participants.find { it.userId == session.userId }
    val amSpeaker = myParticipant?.role == "HOST" || myParticipant?.role == "SPEAKER"
    val amMuted = myParticipant?.muted ?: true

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
    ) {
        TopAppBar(
            navigationIcon = {
                IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("leave_room_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Leave voice room")
                }
            },
            title = {
                Column {
                    Text(room?.title ?: "Voice Lounge", style = MaterialTheme.typography.titleMedium, maxLines = 1)
                    Text(
                        "${room?.topic ?: ""} • ${participants.size} active",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            actions = {
                TextButton(
                    onClick = onNavigateBack,
                    modifier = Modifier.testTag("leave_room_quietly_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Leave")
                }
            }
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 12.dp)
        ) {
            item {
                CommunitySafetyBadge("Tap any speaker to report/ban abusive behavior")
            }

            item {
                Text("On Stage", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(8.dp))
                val speakers = participants.filter { it.role == "HOST" || it.role == "SPEAKER" }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    speakers.forEach { person ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(84.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    if (person.userId != session.userId) reportTarget = person
                                }
                                .padding(4.dp)
                        ) {
                            KindredAvatar(
                                name = person.displayName,
                                colorHex = person.avatarColorHex,
                                size = 64.dp,
                                speakingPulse = person.speaking && !person.muted
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "${person.displayName.substringBefore(" ")} ${person.countryFlag}",
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1
                            )
                            Text(
                                if (person.role == "HOST") "Host" else if (person.muted) "Muted" else "Speaking",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (!person.muted) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            val listeners = participants.filter { it.role == "LISTENER" }
            if (listeners.isNotEmpty()) {
                item {
                    Text("Listening (${listeners.size})", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listeners.forEach { listener ->
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier.clickable {
                                    if (listener.userId != session.userId) reportTarget = listener
                                }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    KindredAvatar(listener.displayName, listener.avatarColorHex, 26.dp)
                                    Text("${listener.displayName.substringBefore(" ")} ${listener.countryFlag}", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text("Live Room Chat", style = MaterialTheme.typography.titleSmall)
            }

            items(messages, key = { it.id }) { msg ->
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(msg.senderName, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        Text(msg.text, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        // Room Controls & Live Text Input
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = chatInput,
                        onValueChange = { chatInput = it },
                        placeholder = { Text("Say something friendly in room...") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("room_chat_input"),
                        shape = RoundedCornerShape(24.dp)
                    )
                    FilledIconButton(
                        onClick = {
                            if (chatInput.isNotBlank()) {
                                onSendRoomMessage(chatInput)
                                chatInput = ""
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("room_chat_send_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send room message")
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            if (amSpeaker) {
                                onToggleStageRole(true)
                            } else {
                                val granted = ContextCompat.checkSelfPermission(
                                    context, Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) {
                                    onToggleStageRole(false)
                                } else {
                                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("voice_raise_hand_button")
                    ) {
                        Icon(Icons.Filled.PanTool, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (amSpeaker) "Step Down" else "Speak on Stage")
                    }

                    if (amSpeaker) {
                        FilledTonalButton(
                            onClick = { onToggleMic(amMuted) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("voice_mic_toggle_button")
                        ) {
                            Icon(
                                if (amMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(if (amMuted) "Unmute Mic" else "Mic Live")
                        }
                    }
                }
            }
        }
    }

    reportTarget?.let { participant ->
        ReportAbuseDialog(
            targetName = participant.displayName,
            onDismiss = { reportTarget = null },
            onSubmitReport = { reason, details, ban ->
                onReportAndBanParticipant(participant, reason, details, ban)
                reportTarget = null
            }
        )
    }
}
