package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Comment
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.rounded.Chair
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.VideocamOff
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.LookupStatus
import com.example.data.model.NetworkStatus
import com.example.data.model.PublicRoomSnapshot
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.components.NetworkStatusPill
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.components.UnavailableFeatureBanner
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.BrightViolet
import com.example.ui.theme.ElectricOrchid
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassBorderViolet
import com.example.ui.theme.GlassCardBase
import com.example.ui.theme.GlassCardElevated
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.StatusErrorContainer
import com.example.ui.theme.StatusErrorRose
import com.example.ui.theme.StatusOnlineContainer
import com.example.ui.theme.StatusOnlineGreen
import com.example.ui.theme.StatusWarningAmber
import com.example.ui.theme.StatusWarningContainer
import com.example.ui.util.SystemActions

@Composable
fun ObserverScreen(
    snapshot: PublicRoomSnapshot,
    isFavorite: Boolean,
    isRefreshing: Boolean,
    isFullscreenStage: Boolean,
    networkStatus: NetworkStatus,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleFullscreen: () -> Unit,
    onEnterRoom: () -> Unit,
    contentPadding: PaddingValues,
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current

    BackHandler(enabled = true) {
        if (isFullscreenStage) onToggleFullscreen() else onBack()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
        ) {
            // Top Observer App Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    IconButton(
                        onClick = {
                            if (isFullscreenStage) onToggleFullscreen() else onBack()
                        },
                        modifier = Modifier.testTag("observer_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = strings.backLabel,
                            tint = PureWhite,
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.observerModeTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = snapshot.displayIdentifier,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                            ),
                            color = BrightViolet,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onRefresh,
                        enabled = !isRefreshing,
                        modifier = Modifier.testTag("observer_refresh_button"),
                    ) {
                        if (isRefreshing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = BrightViolet,
                                strokeWidth = 2.dp,
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = strings.refreshLabel,
                                tint = PureWhite,
                            )
                        }
                    }
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.testTag("observer_favorite_button"),
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                            contentDescription = if (isFavorite) strings.removeFavouriteLabel else strings.addFavouriteLabel,
                            tint = if (isFavorite) StatusWarningAmber else PureWhite,
                        )
                    }
                    IconButton(
                        onClick = {
                            val shareUrl = snapshot.displayShareUrl
                            if (shareUrl.isNotBlank()) {
                                SystemActions.shareText(
                                    context,
                                    shareUrl,
                                    strings.shareLinkLabel,
                                )
                            } else {
                                Toast.makeText(context, strings.noLinkToShare, Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.testTag("observer_share_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = strings.shareLinkLabel,
                            tint = PureWhite,
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // 1. Read-Only Safety Lock Strip
                item {
                    Surface(
                        color = RoyalPurple.copy(alpha = 0.24f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, NeonViolet.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(NeonViolet.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = ElectricOrchid,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.readOnlyBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ElectricOrchid,
                                )
                                Text(
                                    text = strings.readOnlyShieldDetail,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SoftLavender,
                                )
                            }
                            NetworkStatusPill(status = networkStatus)
                        }
                    }
                }

                // 2. Video Observation Area + Primary In-App Enter Room Action
                item {
                    VideoObservationStage(
                        snapshot = snapshot,
                        isExpanded = isFullscreenStage,
                        onEnterRoom = onEnterRoom,
                        onToggleFullscreen = onToggleFullscreen,
                        onAudioClick = onEnterRoom,
                        onRefresh = onRefresh,
                        isRefreshing = isRefreshing,
                    )
                }

                // 3. Action Quick Bar (Copy ID, Refresh, Enter Room In-App)
                if (!isFullscreenStage) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            QuickActionTile(
                                label = strings.copyIdLabel,
                                icon = Icons.Rounded.ContentCopy,
                                onClick = {
                                    val id = snapshot.bigoId ?: snapshot.roomId ?: snapshot.inviteCode
                                    if (!id.isNullOrBlank()) {
                                        SystemActions.copyToClipboard(context, "BIGO ID", id, strings.copiedToast)
                                    } else {
                                        Toast.makeText(context, strings.noIdToCopy, Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                testTag = "copy_id_button",
                            )
                            QuickActionTile(
                                label = strings.refreshLabel,
                                icon = Icons.Rounded.Refresh,
                                onClick = onRefresh,
                                modifier = Modifier.weight(1f),
                                testTag = "quick_refresh_button",
                            )
                            QuickActionTile(
                                label = strings.shareLinkLabel,
                                icon = Icons.Rounded.Share,
                                onClick = {
                                    val target = snapshot.displayShareUrl
                                    if (target.isNotBlank()) {
                                        SystemActions.shareText(context, target, strings.shareLinkLabel)
                                    } else {
                                        Toast.makeText(context, strings.noLinkToShare, Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                testTag = "quick_share_button",
                            )
                        }
                    }

                    // 4. Offline / Not Found Alert if applicable
                    if (snapshot.lookupStatus == LookupStatus.OFFLINE) {
                        item {
                            GlassCard(accentBorder = false) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.WifiOff,
                                        contentDescription = null,
                                        tint = StatusErrorRose,
                                        modifier = Modifier.size(22.dp),
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = strings.offlineErrorTitle,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = StatusErrorRose,
                                        )
                                        Text(
                                            text = strings.offlineErrorBody,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = SoftLavender,
                                        )
                                    }
                                }
                            }
                        }
                    } else if (snapshot.lookupStatus == LookupStatus.NOT_FOUND) {
                        item {
                            GlassCard(accentBorder = false) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Info,
                                        contentDescription = null,
                                        tint = StatusWarningAmber,
                                        modifier = Modifier.size(22.dp),
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = strings.notFoundBadge,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = StatusWarningAmber,
                                        )
                                        Text(
                                            text = strings.notFoundDetailNote,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = SoftLavender,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 5. Host & Public Room Info Card (Real retrieved values only)
                    item {
                        GlassCard(accentBorder = true) {
                            SectionHeader(
                                title = strings.hostInfoTitle,
                                icon = Icons.Rounded.Info,
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            MetadataRow(
                                label = strings.fieldBigoId,
                                value = snapshot.bigoId ?: strings.fieldNotAvailable,
                                monospace = true,
                            )
                            MetadataDivider()
                            MetadataRow(
                                label = strings.fieldRoomId,
                                value = snapshot.roomId ?: strings.fieldNotAvailable,
                                monospace = true,
                            )
                            MetadataDivider()
                            MetadataRow(
                                label = strings.fieldPublicTitle,
                                value = snapshot.publicTitle ?: strings.fieldNotAvailable,
                            )
                            MetadataDivider()
                            MetadataRow(
                                label = strings.fieldPublicDesc,
                                value = snapshot.publicDescription ?: strings.fieldNotAvailable,
                            )
                            MetadataDivider()
                            MetadataRow(
                                label = strings.fieldResolvedUrl,
                                value = snapshot.resolvedUrl ?: snapshot.inviteUrl ?: strings.fieldNotAvailable,
                                monospace = true,
                            )
                            MetadataDivider()
                            MetadataRow(
                                label = strings.fieldHttpStatus,
                                value = snapshot.httpStatusCode?.toString() ?: strings.fieldNotAvailable,
                                monospace = true,
                            )
                            MetadataDivider()
                            MetadataRow(
                                label = strings.fieldLatency,
                                value = snapshot.latencyMs?.let { "${it} ms" } ?: strings.fieldNotAvailable,
                                monospace = true,
                            )
                            MetadataDivider()
                            MetadataRow(
                                label = strings.fieldRedirects,
                                value = snapshot.redirectCount.toString(),
                                monospace = true,
                            )
                            MetadataDivider()
                            MetadataRow(
                                label = strings.fieldLastChecked,
                                value = SystemActions.formatTimestamp(snapshot.checkedAtMillis),
                            )
                        }
                    }

                    // 6. Live Status & Public Viewer Count (Honestly unavailable without authorized API)
                    item {
                        GlassCard {
                            SectionHeader(title = strings.liveStatusTitle, icon = Icons.Rounded.LiveTv)
                            Spacer(modifier = Modifier.height(10.dp))
                            UnavailableFeatureBanner(
                                icon = Icons.Rounded.LiveTv,
                                title = strings.liveStatusTitle,
                            )
                        }
                    }

                    item {
                        GlassCard {
                            SectionHeader(title = strings.viewerCountTitle, icon = Icons.Rounded.Groups)
                            Spacer(modifier = Modifier.height(10.dp))
                            UnavailableFeatureBanner(
                                icon = Icons.Rounded.Groups,
                                title = strings.viewerCountTitle,
                            )
                        }
                    }

                    // 7. Guest Seat Section (Strictly Read-Only, never requests a seat)
                    item {
                        GlassCard {
                            SectionHeader(title = strings.guestSeatsTitle, icon = Icons.Rounded.Chair)
                            Spacer(modifier = Modifier.height(10.dp))
                            StatusBadge(
                                text = strings.guestSeatReadOnlyBadge,
                                color = ElectricOrchid,
                                containerColor = RoyalPurple.copy(alpha = 0.35f),
                                icon = Icons.Rounded.Lock,
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                (1..4).forEach { slot ->
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(GlassCardElevated.copy(alpha = 0.6f))
                                            .border(1.dp, GlassBorderSubtle, RoundedCornerShape(12.dp))
                                            .padding(vertical = 12.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Lock,
                                                contentDescription = null,
                                                tint = SoftLavender.copy(alpha = 0.6f),
                                                modifier = Modifier.size(16.dp),
                                            )
                                            Text(
                                                text = "${strings.seatSlotLabel} $slot",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = SoftLavender.copy(alpha = 0.7f),
                                                maxLines = 1,
                                            )
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            UnavailableFeatureBanner(
                                icon = Icons.Rounded.Chair,
                                title = strings.guestSeatsTitle,
                                subtitle = strings.readOnlyGuestSeatNote,
                            )
                        }
                    }

                    // 8. Public Comments Section (Strictly Read-Only, no send box)
                    item {
                        GlassCard {
                            SectionHeader(
                                title = strings.publicCommentsTitle,
                                icon = Icons.AutoMirrored.Rounded.Comment,
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            UnavailableFeatureBanner(
                                icon = Icons.AutoMirrored.Rounded.Comment,
                                title = strings.publicCommentsTitle,
                                subtitle = strings.readOnlyCommentsNote,
                            )
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(18.dp)) }
            }
        }
    }
}

@Composable
private fun VideoObservationStage(
    snapshot: PublicRoomSnapshot,
    isExpanded: Boolean,
    onEnterRoom: () -> Unit,
    onToggleFullscreen: () -> Unit,
    onAudioClick: () -> Unit,
    onRefresh: () -> Unit,
    isRefreshing: Boolean,
) {
    val strings = LocalAppStrings.current
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_empty_stage)
    } else {
        null
    }
    val hasOgImage = !snapshot.previewImageUrl.isNullOrBlank()
    val aspect = if (isExpanded) 9f / 11f else 16f / 10f

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(ObsidianBlack)
            .border(
                1.2.dp,
                Brush.linearGradient(listOf(NeonViolet.copy(alpha = 0.75f), GlassBorderViolet)),
                RoundedCornerShape(22.dp),
            ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(aspect),
        ) {
            AsyncImage(
                model = if (hasOgImage) snapshot.previewImageUrl else R.drawable.img_empty_stage,
                contentDescription = strings.videoStageTitle,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            // Subtle bottom/top vignette so badges are legible without cluttering the host cover photo
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                ObsidianBlack.copy(alpha = 0.58f),
                                ObsidianBlack.copy(alpha = 0.14f),
                                ObsidianBlack.copy(alpha = 0.78f),
                            ),
                        ),
                    ),
            )

            // Top overlay badges
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StatusBadge(
                    text = if (hasOgImage) strings.publicPreviewBadge else strings.noMicCamStatus,
                    color = if (hasOgImage) StatusOnlineGreen else ElectricOrchid,
                    containerColor = if (hasOgImage) StatusOnlineContainer else RoyalPurple.copy(alpha = 0.6f),
                    icon = if (hasOgImage) Icons.Rounded.Public else Icons.Rounded.VideocamOff,
                )
                StatusBadge(
                    text = "MIC OFF",
                    color = SoftLavender,
                    containerColor = GlassCardBase.copy(alpha = 0.85f),
                    icon = Icons.Rounded.MicOff,
                )
            }

            // Center clean Enter-Room play trigger (no text overlap over thumbnail art!)
            Surface(
                onClick = onEnterRoom,
                shape = CircleShape,
                color = RoyalPurple.copy(alpha = 0.88f),
                border = BorderStroke(1.5.dp, ElectricOrchid.copy(alpha = 0.85f)),
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(64.dp)
                    .testTag("stage_enter_room_play"),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = strings.enterRoomButton,
                        tint = PureWhite,
                        modifier = Modifier.size(36.dp),
                    )
                }
            }
        }

        // Primary In-App Enter Room CTA directly below the clean preview
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(GlassCardBase.copy(alpha = 0.96f))
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            NeonPrimaryButton(
                text = strings.enterRoomButton,
                icon = Icons.Rounded.PlayArrow,
                onClick = onEnterRoom,
                testTag = "enter_room_in_app_button",
            )
            Text(
                text = strings.enterRoomHint,
                style = MaterialTheme.typography.bodySmall,
                color = SoftLavender,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        // Read-Only Media Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(GlassCardBase.copy(alpha = 0.95f))
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                IconButton(
                    onClick = onAudioClick,
                    modifier = Modifier.testTag("audio_status_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeOff,
                        contentDescription = strings.audioStageLabel,
                        tint = StatusWarningAmber,
                    )
                }
                Text(
                    text = strings.audioStageLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = SoftLavender,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onRefresh,
                    enabled = !isRefreshing,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = strings.refreshLabel,
                        tint = ElectricOrchid,
                    )
                }
                IconButton(
                    onClick = onToggleFullscreen,
                    modifier = Modifier.testTag("fullscreen_toggle_button"),
                ) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                        contentDescription = if (isExpanded) strings.exitFullscreenLabel else strings.fullscreenLabel,
                        tint = ElectricOrchid,
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String? = null,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = GlassCardElevated.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, GlassBorderViolet.copy(alpha = 0.55f)),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = BrightViolet,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = PureWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun MetadataRow(
    label: String,
    value: String,
    monospace: Boolean = false,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = SoftLavender,
            modifier = Modifier.weight(0.38f),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = if (monospace) JetBrainsMonoFontFamily else MaterialTheme.typography.bodySmall.fontFamily,
                fontWeight = FontWeight.Medium,
            ),
            color = PureWhite,
            textAlign = TextAlign.End,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(0.62f),
        )
    }
}

@Composable
private fun MetadataDivider() {
    HorizontalDivider(
        color = GlassBorderSubtle.copy(alpha = 0.65f),
        thickness = 1.dp,
    )
}
