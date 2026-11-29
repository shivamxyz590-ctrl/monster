package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material3.Button
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.model.UserProfileEntity
import com.example.ui.components.CommunitySafetyBadge
import com.example.ui.components.KindredAvatar
import com.example.ui.components.ReportAbuseDialog
import kotlinx.coroutines.delay

@Composable
fun VideoCallScreen(
    matchProfile: UserProfileEntity?,
    onEndCall: () -> Unit,
    onReportAndBan: (UserProfileEntity, String, String, Boolean) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    var hasAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        hasCameraPermission = result[Manifest.permission.CAMERA] ?: hasCameraPermission
        hasAudioPermission = result[Manifest.permission.RECORD_AUDIO] ?: hasAudioPermission
    }

    var micMuted by remember { mutableStateOf(false) }
    var cameraEnabled by remember { mutableStateOf(true) }
    var useFrontCamera by remember { mutableStateOf(true) }
    var elapsedSeconds by remember { mutableIntStateOf(0) }
    var cameraError by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission || !hasAudioPermission) {
            permissionLauncher.launch(
                arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
            )
        }
        while (true) {
            delay(1000L)
            elapsedSeconds++
        }
    }

    val formattedTime = remember(elapsedSeconds) {
        val mins = elapsedSeconds / 60
        val secs = elapsedSeconds % 60
        "%02d:%02d".format(mins, secs)
    }

    val displayName = matchProfile?.displayName ?: "Global Connection"
    val cityInfo = matchProfile?.let { "${it.countryFlag} ${it.city}, ${it.country}" } ?: "Worldwide"
    val avatarColor = matchProfile?.avatarColorHex ?: 0xFFD94F4F

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF141013), Color(0xFF281D22), Color(0xFF141013))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Remote Match Stage
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(bottom = 60.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            KindredAvatar(
                name = displayName,
                colorHex = avatarColor,
                size = 132.dp,
                verified = matchProfile?.verified == true,
                speakingPulse = true
            )
            Text(
                text = displayName,
                style = MaterialTheme.typography.displaySmall,
                color = Color.White
            )
            Text(
                text = cityInfo,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.8f)
            )
            Surface(
                color = Color.White.copy(alpha = 0.14f),
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    text = if (elapsedSeconds < 2) "Connecting video date..." else "Live Video • $formattedTime",
                    color = Color(0xFF4FD1C5),
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
        }

        // Top Safety Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CommunitySafetyBadge("Video Call Shield On")
            if (matchProfile != null) {
                FilledIconButton(
                    onClick = { showReportDialog = true },
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = Color.Black.copy(alpha = 0.45f),
                        contentColor = Color(0xFFFF897D)
                    ),
                    modifier = Modifier.testTag("video_report_button")
                ) {
                    Icon(Icons.Filled.Flag, contentDescription = "Report abuse in video call")
                }
            }
        }

        // Self-View CameraX Preview (PiP)
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 72.dp, end = 16.dp)
                .size(width = 112.dp, height = 160.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFF211A1E))
                .border(1.5.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(20.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (hasCameraPermission && cameraEnabled && !cameraError) {
                CameraXSelfPreview(
                    useFrontCamera = useFrontCamera,
                    lifecycleOwner = lifecycleOwner,
                    onCameraError = { cameraError = true }
                )
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.VideocamOff,
                        contentDescription = "Camera off",
                        tint = Color.White.copy(alpha = 0.7f)
                    )
                    Text(
                        text = if (!hasCameraPermission) "Enable Cam" else "Cam Off",
                        color = Color.White.copy(alpha = 0.8f),
                        style = MaterialTheme.typography.labelSmall
                    )
                    if (!hasCameraPermission) {
                        Button(
                            onClick = {
                                permissionLauncher.launch(
                                    arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
                                )
                            },
                            modifier = Modifier.height(32.dp)
                        ) {
                            Text("Allow", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }

        // Bottom Call Controls Dock
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(20.dp)
                .fillMaxWidth(),
            color = Color(0xCC211A1E),
            shape = RoundedCornerShape(32.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledIconButton(
                    onClick = { micMuted = !micMuted },
                    modifier = Modifier
                        .size(54.dp)
                        .testTag("video_mute_button"),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = if (micMuted) Color.White else Color.White.copy(alpha = 0.16f),
                        contentColor = if (micMuted) Color.Black else Color.White
                    )
                ) {
                    Icon(
                        if (micMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
                        contentDescription = if (micMuted) "Unmute microphone" else "Mute microphone"
                    )
                }

                FilledIconButton(
                    onClick = { cameraEnabled = !cameraEnabled },
                    modifier = Modifier
                        .size(54.dp)
                        .testTag("video_camera_toggle_button"),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = if (!cameraEnabled) Color.White else Color.White.copy(alpha = 0.16f),
                        contentColor = if (!cameraEnabled) Color.Black else Color.White
                    )
                ) {
                    Icon(
                        if (cameraEnabled) Icons.Filled.Videocam else Icons.Filled.VideocamOff,
                        contentDescription = "Toggle camera"
                    )
                }

                FilledIconButton(
                    onClick = { useFrontCamera = !useFrontCamera },
                    modifier = Modifier
                        .size(54.dp)
                        .testTag("video_flip_camera_button"),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = Color.White.copy(alpha = 0.16f),
                        contentColor = Color.White
                    )
                ) {
                    Icon(Icons.Filled.Cameraswitch, contentDescription = "Switch camera")
                }

                FilledIconButton(
                    onClick = onEndCall,
                    modifier = Modifier
                        .size(62.dp)
                        .testTag("end_video_call_button"),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = Color(0xFFD94F4F),
                        contentColor = Color.White
                    )
                ) {
                    Icon(Icons.Filled.CallEnd, contentDescription = "End video call", modifier = Modifier.size(28.dp))
                }
            }
        }
    }

    if (showReportDialog && matchProfile != null) {
        ReportAbuseDialog(
            targetName = matchProfile.displayName,
            onDismiss = { showReportDialog = false },
            onSubmitReport = { reason, details, ban ->
                onReportAndBan(matchProfile, reason, details, ban)
                showReportDialog = false
                onEndCall()
            }
        )
    }
}

@Composable
private fun CameraXSelfPreview(
    useFrontCamera: Boolean,
    lifecycleOwner: androidx.lifecycle.LifecycleOwner,
    onCameraError: () -> Unit
) {
    val context = LocalContext.current
    val previewView = remember { PreviewView(context) }

    DisposableEffect(useFrontCamera, lifecycleOwner) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        val executor = ContextCompat.getMainExecutor(context)
        cameraProviderFuture.addListener({
            try {
                val cameraProvider = cameraProviderFuture.get()
                val preview = Preview.Builder().build().apply {
                    setSurfaceProvider(previewView.surfaceProvider)
                }
                val selector = if (useFrontCamera) {
                    CameraSelector.DEFAULT_FRONT_CAMERA
                } else {
                    CameraSelector.DEFAULT_BACK_CAMERA
                }
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(lifecycleOwner, selector, preview)
            } catch (_: Exception) {
                onCameraError()
            }
        }, executor)

        onDispose {
            try {
                if (cameraProviderFuture.isDone) {
                    cameraProviderFuture.get().unbindAll()
                }
            } catch (_: Exception) {
            }
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = Modifier.fillMaxSize()
    )
}
