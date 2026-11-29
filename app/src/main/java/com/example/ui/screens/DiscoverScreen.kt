package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.model.CountryCodeOption
import com.example.data.model.GlobalCountryOptions
import com.example.data.model.MatchFilters
import com.example.data.model.MatchScope
import com.example.data.model.UserProfileEntity
import com.example.data.model.UserSession
import com.example.ui.components.CommunitySafetyBadge
import com.example.ui.components.KindredAvatar
import com.example.ui.components.ReportAbuseDialog
import com.example.ui.viewmodel.ProfileWithDistance

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DiscoverScreen(
    session: UserSession,
    profiles: List<ProfileWithDistance>,
    filters: MatchFilters,
    celebratedMatch: UserProfileEntity?,
    onLike: (UserProfileEntity, Boolean) -> Unit,
    onPass: (String) -> Unit,
    onResetPasses: () -> Unit,
    onUpdateFilters: (MatchFilters) -> Unit,
    onRefreshGps: () -> Unit,
    onSelectLocationHub: (CountryCodeOption) -> Unit,
    onReportAndBan: (UserProfileEntity, String, String, Boolean) -> Unit,
    onDismissCelebration: () -> Unit,
    onOpenChat: (String) -> Unit,
    onStartVideoCall: (String) -> Unit
) {
    val context = LocalContext.current
    var showFilterSheet by remember { mutableStateOf(false) }
    var showLocationSheet by remember { mutableStateOf(false) }
    var expandedProfile by remember { mutableStateOf<ProfileWithDistance?>(null) }
    var reportTarget by remember { mutableStateOf<UserProfileEntity?>(null) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onRefreshGps()
        } else {
            showLocationSheet = true
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Bar: Brand + Location Hub + Match Filters
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Kindred", style = MaterialTheme.typography.headlineMedium)
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { showLocationSheet = true }
                            .padding(vertical = 2.dp)
                            .testTag("location_hub_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = "Current matching location",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${session.city}, ${session.country} • ${filters.scope.label}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                FilledTonalButton(
                    onClick = { showFilterSheet = true },
                    modifier = Modifier.testTag("match_filters_button"),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Filled.FilterList, contentDescription = "Open match filters", modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Match Filters")
                }
            }

            // Quick Scope Strip
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MatchScope.entries.forEach { scope ->
                    FilterChip(
                        selected = filters.scope == scope,
                        onClick = { onUpdateFilters(filters.copy(scope = scope)) },
                        leadingIcon = if (scope == MatchScope.GLOBAL) {
                            { Icon(Icons.Filled.Public, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        } else null,
                        label = { Text(scope.label) }
                    )
                }
            }

            val topItem = profiles.firstOrNull()
            if (topItem == null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    shape = RoundedCornerShape(28.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Public,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(Modifier.height(14.dp))
                        Text(
                            "You've explored everyone in this filter",
                            style = MaterialTheme.typography.titleLarge,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Switch to Worldwide mode or reset passed profiles to discover more friendly voices.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(18.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(onClick = { onUpdateFilters(filters.copy(scope = MatchScope.GLOBAL)) }) {
                                Text("Go Worldwide")
                            }
                            Button(
                                onClick = onResetPasses,
                                modifier = Modifier.testTag("reset_passes_button")
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Refresh Stack")
                            }
                        }
                    }
                }
            } else {
                val p = topItem.profile
                val baseColor = Color(p.avatarColorHex)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clickable { expandedProfile = topItem }
                        .testTag("discover_profile_card"),
                    shape = RoundedCornerShape(28.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        baseColor.copy(alpha = 0.85f),
                                        baseColor.copy(alpha = 0.65f),
                                        Color(0xFF1A1416)
                                    )
                                )
                            )
                    ) {
                        // Top badges
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = Color.Black.copy(alpha = 0.35f),
                                shape = RoundedCornerShape(50)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        Icons.Filled.LocationOn,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        "${p.countryFlag} ${p.city} • ${topItem.distanceKm} km",
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }

                            IconButton(
                                onClick = { reportTarget = p },
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(Color.Black.copy(alpha = 0.35f), CircleShape)
                                    .testTag("discover_report_button")
                            ) {
                                Icon(
                                    Icons.Filled.Flag,
                                    contentDescription = "Report abusive profile",
                                    tint = Color.White
                                )
                            }
                        }

                        // Center Portrait Avatar
                        Column(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(bottom = 84.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            KindredAvatar(
                                name = p.displayName,
                                colorHex = p.avatarColorHex,
                                size = 128.dp,
                                verified = p.verified,
                                online = p.online
                            )
                            if (p.online) {
                                Surface(
                                    color = MaterialTheme.colorScheme.tertiary,
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        "Active now",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        // Bottom Editorial Bio Overlay
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    "${p.displayName}, ${p.age}",
                                    style = MaterialTheme.typography.displaySmall,
                                    color = Color.White
                                )
                                if (p.verified) {
                                    Icon(
                                        Icons.Filled.Verified,
                                        contentDescription = "Verified member",
                                        tint = Color(0xFF4FD1C5),
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Text(
                                "${p.pronouns} • ${p.lookingFor} • Speaks ${p.languages.replace(",", ", ")}",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            Text(
                                p.bio,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.94f),
                                maxLines = 3
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                p.interests.split(",").filter { it.isNotBlank() }.take(4).forEach { tag ->
                                    Surface(
                                        color = Color.White.copy(alpha = 0.18f),
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Text(
                                            tag.trim(),
                                            color = Color.White,
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Action Dock
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilledIconButton(
                        onClick = { onPass(p.id) },
                        modifier = Modifier
                            .size(58.dp)
                            .testTag("pass_profile_button"),
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                        )
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "Pass profile", modifier = Modifier.size(28.dp))
                    }

                    Button(
                        onClick = { onLike(p, true) },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                        modifier = Modifier
                            .height(54.dp)
                            .testTag("super_connect_button")
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Super Connect")
                    }

                    FilledIconButton(
                        onClick = { onLike(p, false) },
                        modifier = Modifier
                            .size(62.dp)
                            .testTag("like_profile_button"),
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(Icons.Filled.Favorite, contentDescription = "Like profile", modifier = Modifier.size(30.dp))
                    }
                }
            }
        }
    }

    // Full Profile Sheet
    expandedProfile?.let { item ->
        val p = item.profile
        ModalBottomSheet(onDismissRequest = { expandedProfile = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    KindredAvatar(p.displayName, p.avatarColorHex, 72.dp, verified = p.verified, online = p.online)
                    Column {
                        Text("${p.displayName}, ${p.age}", style = MaterialTheme.typography.headlineSmall)
                        Text(
                            "${p.countryFlag} ${p.city}, ${p.country} (${item.distanceKm} km away)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(p.lookingFor, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    }
                }
                CommunitySafetyBadge("Verified Friendly Profile")
                Text("About", style = MaterialTheme.typography.titleMedium)
                Text(p.bio, style = MaterialTheme.typography.bodyLarge)
                Text("Languages: ${p.languages.replace(",", ", ")}", style = MaterialTheme.typography.bodyMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    p.interests.split(",").forEach { tag ->
                        AssistChip(onClick = {}, label = { Text(tag.trim()) })
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            expandedProfile = null
                            reportTarget = p
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.Flag, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Report / Ban")
                    }
                    Button(
                        onClick = {
                            expandedProfile = null
                            onLike(p, true)
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.Favorite, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Connect")
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    // Location & GPS Sheet
    if (showLocationSheet) {
        ModalBottomSheet(onDismissRequest = { showLocationSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Your Matching Location", style = MaterialTheme.typography.titleLarge)
                Button(
                    onClick = {
                        val hasPermission = ContextCompat.checkSelfPermission(
                            context, Manifest.permission.ACCESS_COARSE_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED
                        if (hasPermission) {
                            onRefreshGps()
                            showLocationSheet = false
                        } else {
                            locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sync_gps_button")
                ) {
                    Icon(Icons.Filled.MyLocation, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Use Device GPS Location")
                }
                Text(
                    "Or explore a global city hub:",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LazyColumn(modifier = Modifier.height(260.dp)) {
                    items(GlobalCountryOptions) { hub ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectLocationHub(hub)
                                    showLocationSheet = false
                                }
                                .padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${hub.flag}  ${hub.defaultCity}, ${hub.country}", style = MaterialTheme.typography.bodyLarge)
                            if (hub.defaultCity == session.city) {
                                Text("Active", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }
    }

    // Match Filters Modal Sheet
    if (showFilterSheet) {
        var tempScope by remember(filters) { mutableStateOf(filters.scope) }
        var tempDistance by remember(filters) { mutableFloatStateOf(filters.maxDistanceKm) }
        var tempAgeRange by remember(filters) { mutableStateOf(filters.minAge.toFloat()..filters.maxAge.toFloat()) }
        var tempVerified by remember(filters) { mutableStateOf(filters.verifiedOnly) }
        var tempLang by remember(filters) { mutableStateOf(filters.languageFilter) }

        ModalBottomSheet(onDismissRequest = { showFilterSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("Advanced Location & Match Filters", style = MaterialTheme.typography.titleLarge)

                Text("Discovery Scope", style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MatchScope.entries.forEach { scope ->
                        FilterChip(
                            selected = tempScope == scope,
                            onClick = { tempScope = scope },
                            label = { Text(scope.label) }
                        )
                    }
                }

                if (tempScope == MatchScope.NEARBY) {
                    Text("Max Distance: ${tempDistance.toInt()} km", style = MaterialTheme.typography.titleSmall)
                    Slider(
                        value = tempDistance,
                        onValueChange = { tempDistance = it },
                        valueRange = 25f..15000f
                    )
                }

                Text(
                    "Age Range: ${tempAgeRange.start.toInt()} – ${tempAgeRange.endInclusive.toInt()}",
                    style = MaterialTheme.typography.titleSmall
                )
                RangeSlider(
                    value = tempAgeRange,
                    onValueChange = { tempAgeRange = it },
                    valueRange = 18f..65f
                )

                Text("Language Preference", style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("All", "English", "Spanish", "French", "Japanese", "Hindi", "Korean").forEach { lang ->
                        FilterChip(
                            selected = tempLang == lang,
                            onClick = { tempLang = lang },
                            label = { Text(lang) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Verified Profiles Only", style = MaterialTheme.typography.titleSmall)
                        Text("Phone & community-checked accounts", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = tempVerified, onCheckedChange = { tempVerified = it })
                }

                Button(
                    onClick = {
                        onUpdateFilters(
                            MatchFilters(
                                scope = tempScope,
                                maxDistanceKm = tempDistance,
                                minAge = tempAgeRange.start.toInt(),
                                maxAge = tempAgeRange.endInclusive.toInt(),
                                verifiedOnly = tempVerified,
                                languageFilter = tempLang
                            )
                        )
                        showFilterSheet = false
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("apply_filters_button")
                ) {
                    Text("Apply Filters")
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    // Match Celebration Dialog
    celebratedMatch?.let { match ->
        AlertDialog(
            onDismissRequest = onDismissCelebration,
            icon = {
                KindredAvatar(match.displayName, match.avatarColorHex, 76.dp, verified = match.verified, online = true)
            },
            title = {
                Text("It's a Connection!", style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
            },
            text = {
                Text(
                    "You and ${match.displayName} (${match.countryFlag} ${match.city}) connected! Start a friendly chat or jump into a live video date.",
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDismissCelebration()
                        onOpenChat(match.id)
                    },
                    modifier = Modifier.testTag("match_open_chat_button")
                ) {
                    Text("Send Message")
                }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = onDismissCelebration) {
                        Text("Keep Exploring")
                    }
                    TextButton(onClick = {
                        onDismissCelebration()
                        onStartVideoCall(match.id)
                    }) {
                        Icon(Icons.Filled.Videocam, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Video Date")
                    }
                }
            }
        )
    }

    // Report / Ban Abusive Profile
    reportTarget?.let { target ->
        ReportAbuseDialog(
            targetName = target.displayName,
            onDismiss = { reportTarget = null },
            onSubmitReport = { reason, details, ban ->
                onReportAndBan(target, reason, details, ban)
                reportTarget = null
            }
        )
    }
}
