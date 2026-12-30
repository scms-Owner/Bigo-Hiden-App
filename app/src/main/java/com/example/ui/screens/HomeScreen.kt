package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MeetingRoom
import androidx.compose.material.icons.rounded.Numbers
import androidx.compose.material.icons.rounded.PersonSearch
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RemoveRedEye
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.FavoriteRoomEntity
import com.example.data.local.SearchHistoryEntity
import com.example.data.model.AppLanguage
import com.example.data.model.InputKind
import com.example.data.model.LookupStatus
import com.example.data.model.NetworkStatus
import com.example.data.model.PublicRoomSnapshot
import com.example.data.model.SearchMode
import com.example.ui.components.AppBrandLogo
import com.example.ui.components.GlassCard
import com.example.ui.components.LanguageToggleChip
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.components.NetworkStatusPill
import com.example.ui.components.ReadOnlyShieldPill
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.BrightViolet
import com.example.ui.theme.DeepRoyalPurple
import com.example.ui.theme.ElectricOrchid
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassBorderViolet
import com.example.ui.theme.GlassCardElevated
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.StatusErrorContainer
import com.example.ui.theme.StatusErrorRose
import com.example.ui.theme.StatusOnlineContainer
import com.example.ui.theme.StatusOnlineGreen
import com.example.ui.theme.StatusWarningAmber
import com.example.ui.theme.StatusWarningContainer
import com.example.ui.util.SystemActions
import com.example.ui.viewmodel.ObserverUiState

@Composable
fun HomeScreen(
    uiState: ObserverUiState,
    networkStatus: NetworkStatus,
    language: AppLanguage,
    history: List<SearchHistoryEntity>,
    favorites: List<FavoriteRoomEntity>,
    onToggleLanguage: () -> Unit,
    onModeChange: (SearchMode) -> Unit,
    onIdChange: (String) -> Unit,
    onClearInputs: () -> Unit,
    onSearch: () -> Unit,
    onOpenCurrentSnapshot: () -> Unit,
    onOpenHistory: (SearchHistoryEntity) -> Unit,
    onOpenFavorite: (FavoriteRoomEntity) -> Unit,
    onViewLibrary: () -> Unit,
    contentPadding: PaddingValues,
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current

    // Instant live suggestions strictly from the user's OWN real saved history & favourites
    val matchingSaved = remember(uiState.idInput, history, favorites) {
        val q = uiState.idInput.trim()
        if (q.length < 2) emptyList()
        else {
            val favMatches = favorites.filter {
                it.bigoId.orEmpty().contains(q, ignoreCase = true) ||
                    it.roomId.orEmpty().contains(q, ignoreCase = true) ||
                    it.label.contains(q, ignoreCase = true)
            }.map { SavedMatch(it.roomKey, it.bigoId ?: it.roomId ?: it.label, it.label, true) }

            val histMatches = history.filter { h ->
                favMatches.none { it.key == h.roomKey } && (
                    h.bigoId.orEmpty().contains(q, ignoreCase = true) ||
                        h.roomId.orEmpty().contains(q, ignoreCase = true) ||
                        h.publicTitle.orEmpty().contains(q, ignoreCase = true)
                    )
            }.map {
                SavedMatch(
                    it.roomKey,
                    it.bigoId ?: it.roomId ?: it.queryText,
                    it.publicTitle ?: it.queryText,
                    false,
                )
            }
            (favMatches + histMatches).take(5)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // 1. Top Brand Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        AppBrandLogo(size = 42.dp)
                        Column {
                            Text(
                                text = strings.appShortTitle,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = SpaceGroteskFontFamily,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = PureWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = strings.searchTabSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = SoftLavender,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        NetworkStatusPill(status = networkStatus)
                        LanguageToggleChip(language = language, onToggle = onToggleLanguage)
                    }
                }
            }

            // 2. Hero Identity Banner
            item {
                val previewPainter = if (LocalInspectionMode.current) {
                    painterResource(R.drawable.img_observer_hero)
                } else {
                    null
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .border(
                            width = 1.dp,
                            brush = Brush.linearGradient(
                                listOf(NeonViolet.copy(alpha = 0.65f), GlassBorderSubtle),
                            ),
                            shape = RoundedCornerShape(24.dp),
                        ),
                ) {
                    AsyncImage(
                        model = R.drawable.img_observer_hero,
                        contentDescription = "Observer hero banner",
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        ObsidianBlack.copy(alpha = 0.90f),
                                        ObsidianBlack.copy(alpha = 0.68f),
                                        DeepRoyalPurple.copy(alpha = 0.25f),
                                    ),
                                ),
                            ),
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        ReadOnlyShieldPill()
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = strings.appTitle,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = SpaceGroteskFontFamily,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = PureWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = strings.appTagline,
                                style = MaterialTheme.typography.bodySmall,
                                color = ElectricOrchid.copy(alpha = 0.9f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            // 3. Real BIGO ID Search Engine Card (Zero URL field, Zero demo chips)
            item {
                GlassCard(accentBorder = true) {
                    SectionHeader(
                        title = strings.searchSectionTitle,
                        icon = Icons.Rounded.PersonSearch,
                        actionLabel = if (uiState.idInput.isNotBlank()) strings.clearLabel else null,
                        onActionClick = onClearInputs,
                        actionTestTag = "clear_search_button",
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Search Mode Pills: BIGO ID (numeric + custom) | Room ID
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val modes = listOf(
                            Triple(SearchMode.BIGO_ID, strings.modeBigoId, Icons.Rounded.Numbers),
                            Triple(SearchMode.ROOM_ID, strings.modeRoomId, Icons.Rounded.MeetingRoom),
                        )
                        modes.forEach { (mode, label, icon) ->
                            val selected = uiState.searchMode == mode
                            Surface(
                                onClick = { onModeChange(mode) },
                                shape = RoundedCornerShape(50),
                                color = if (selected) RoyalPurple.copy(alpha = 0.7f) else GlassCardElevated.copy(alpha = 0.65f),
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) BrightViolet else GlassBorderSubtle,
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("search_mode_${mode.name.lowercase()}"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = if (selected) PureWhite else SoftLavender,
                                        modifier = Modifier.size(15.dp),
                                    )
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) PureWhite else SoftLavender,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Unified BIGO ID Input (Numeric OR Custom IDs like Nirob.Prothik, khan.2......)
                    OutlinedTextField(
                        value = uiState.idInput,
                        onValueChange = onIdChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("bigo_id_input"),
                        label = {
                            Text(
                                if (uiState.searchMode == SearchMode.ROOM_ID) strings.roomIdLabel else strings.bigoIdLabel,
                            )
                        },
                        placeholder = {
                            Text(
                                if (uiState.searchMode == SearchMode.ROOM_ID) strings.roomIdPlaceholder else strings.bigoIdPlaceholder,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = when {
                                    uiState.searchMode == SearchMode.ROOM_ID -> Icons.Rounded.MeetingRoom
                                    uiState.parsedPreview?.kind == InputKind.CUSTOM_BIGO_ID -> Icons.Rounded.AlternateEmail
                                    else -> Icons.Rounded.Numbers
                                },
                                contentDescription = null,
                                tint = BrightViolet,
                            )
                        },
                        trailingIcon = {
                            if (uiState.idInput.isNotEmpty()) {
                                IconButton(onClick = { onIdChange("") }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Clear,
                                        contentDescription = strings.clearLabel,
                                        tint = SoftLavender,
                                    )
                                }
                            } else {
                                IconButton(
                                    onClick = {
                                        val clip = SystemActions.readFromClipboard(context)
                                        if (clip.isNotBlank()) onIdChange(clip)
                                    },
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ContentPaste,
                                        contentDescription = strings.pasteLabel,
                                        tint = ElectricOrchid,
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            color = PureWhite,
                        ),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = if (uiState.searchMode == SearchMode.ROOM_ID) KeyboardType.Number else KeyboardType.Ascii,
                            imeAction = ImeAction.Search,
                        ),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                focusManager.clearFocus()
                                onSearch()
                            },
                        ),
                        shape = RoundedCornerShape(16.dp),
                        colors = observerTextFieldColors(),
                    )

                    // Real-time ID type detection badge
                    AnimatedVisibility(
                        visible = uiState.parsedPreview != null,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically(),
                    ) {
                        uiState.parsedPreview?.let { parsed ->
                            val detectedText = when (parsed.kind) {
                                InputKind.ROOM_ID -> "${strings.detectedRoomId} ${parsed.roomId}"
                                InputKind.CUSTOM_BIGO_ID -> "${strings.detectedCustomId} ${parsed.bigoId}"
                                else -> "${strings.detectedNumericId} ${parsed.bigoId}"
                            }
                            Row(
                                modifier = Modifier
                                    .padding(top = 10.dp)
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(StatusOnlineContainer.copy(alpha = 0.65f))
                                    .border(1.dp, StatusOnlineGreen.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = StatusOnlineGreen,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = detectedText,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                    ),
                                    color = StatusOnlineGreen,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }

                    // Instant local matches from user's own real saved history & favourites
                    AnimatedVisibility(
                        visible = matchingSaved.isNotEmpty(),
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically(),
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(top = 10.dp)
                                .fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = strings.matchingSavedTitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = SoftLavender,
                            )
                            matchingSaved.forEach { match ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(GlassCardElevated.copy(alpha = 0.72f))
                                        .border(1.dp, GlassBorderSubtle, RoundedCornerShape(12.dp))
                                        .clickable {
                                            focusManager.clearFocus()
                                            val fav = favorites.firstOrNull { it.roomKey == match.key }
                                            if (fav != null) {
                                                onOpenFavorite(fav)
                                            } else {
                                                history.firstOrNull { it.roomKey == match.key }?.let(onOpenHistory)
                                            }
                                        }
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Icon(
                                            imageVector = if (match.isFavorite) Icons.Rounded.Star else Icons.Rounded.History,
                                            contentDescription = null,
                                            tint = if (match.isFavorite) StatusWarningAmber else BrightViolet,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Text(
                                            text = match.idText,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = FontWeight.Medium,
                                            ),
                                            color = PureWhite,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = null,
                                        tint = BrightViolet,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        }
                    }

                    // Validation Error Message
                    AnimatedVisibility(
                        visible = uiState.validationErrorKey != null,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically(),
                    ) {
                        val errorText = when (uiState.validationErrorKey) {
                            "invalid_room_id" -> strings.invalidRoomIdError
                            "unsupported_host" -> strings.unsupportedHostError
                            else -> strings.invalidIdError
                        }
                        Row(
                            modifier = Modifier
                                .padding(top = 10.dp)
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(StatusErrorContainer.copy(alpha = 0.7f))
                                .border(1.dp, StatusErrorRose.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = StatusErrorRose,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = errorText,
                                style = MaterialTheme.typography.bodySmall,
                                color = StatusErrorRose,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Primary Search Button
                    NeonPrimaryButton(
                        text = if (uiState.isSearching) strings.searchingLabel else strings.searchButton,
                        icon = Icons.Rounded.Search,
                        loading = uiState.isSearching,
                        onClick = {
                            focusManager.clearFocus()
                            onSearch()
                        },
                        testTag = "search_submit_button",
                    )
                }
            }

            // 4. Latest Real Lookup Result Card
            uiState.currentSnapshot?.let { snapshot ->
                item {
                    LastResultPreviewCard(
                        snapshot = snapshot,
                        onOpenObserver = onOpenCurrentSnapshot,
                    )
                }
            }

            // 5. Favourite IDs Preview
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = strings.favouritesTitle,
                        icon = Icons.Rounded.Star,
                        actionLabel = if (favorites.isNotEmpty()) strings.viewAllLabel else null,
                        onActionClick = onViewLibrary,
                    )
                    if (favorites.isEmpty()) {
                        GlassCard(cornerRadius = 16.dp) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = BrightViolet.copy(alpha = 0.7f),
                                    modifier = Modifier.size(24.dp),
                                )
                                Column {
                                    Text(
                                        text = strings.emptyFavouritesTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = PureWhite,
                                    )
                                    Text(
                                        text = strings.emptyFavouritesBody,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SoftLavender,
                                    )
                                }
                            }
                        }
                    } else {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(favorites.take(8), key = { it.roomKey }) { fav ->
                                GlassCard(
                                    cornerRadius = 16.dp,
                                    elevated = true,
                                    onClick = { onOpenFavorite(fav) },
                                    modifier = Modifier.width(196.dp),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Star,
                                            contentDescription = null,
                                            tint = StatusWarningAmber,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Text(
                                            text = fav.label,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = PureWhite,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = fav.bigoId ?: fav.roomId ?: fav.label,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                        ),
                                        color = BrightViolet,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 6. Recent Search History Preview
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = strings.recentSearchesTitle,
                        icon = Icons.Rounded.History,
                        actionLabel = if (history.isNotEmpty()) strings.viewAllLabel else null,
                        onActionClick = onViewLibrary,
                    )
                    if (history.isEmpty()) {
                        GlassCard(cornerRadius = 16.dp) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.History,
                                    contentDescription = null,
                                    tint = BrightViolet.copy(alpha = 0.7f),
                                    modifier = Modifier.size(24.dp),
                                )
                                Column {
                                    Text(
                                        text = strings.emptyHistoryTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = PureWhite,
                                    )
                                    Text(
                                        text = strings.emptyHistoryBody,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SoftLavender,
                                    )
                                }
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            history.take(5).forEach { entry ->
                                RecentHistoryRow(
                                    item = entry,
                                    onClick = { onOpenHistory(entry) },
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun LastResultPreviewCard(
    snapshot: PublicRoomSnapshot,
    onOpenObserver: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val (statusLabel, statusColor, statusBg, statusIcon) = when (snapshot.lookupStatus) {
        LookupStatus.PUBLIC_METADATA_FETCHED -> Quad(
            strings.metadataFetchedBadge,
            StatusOnlineGreen,
            StatusOnlineContainer,
            Icons.Rounded.Public,
        )
        LookupStatus.NOT_FOUND -> Quad(
            strings.notFoundBadge,
            StatusErrorRose,
            StatusErrorContainer,
            Icons.Rounded.ErrorOutline,
        )
        LookupStatus.OFFLINE -> Quad(
            strings.offlineErrorTitle,
            StatusErrorRose,
            StatusErrorContainer,
            Icons.Rounded.ErrorOutline,
        )
        LookupStatus.HTTP_ERROR, LookupStatus.TIMEOUT, LookupStatus.UNSUPPORTED_HOST, LookupStatus.INVALID_INPUT -> Quad(
            snapshot.errorDetail ?: strings.metadataRestrictedBadge,
            StatusErrorRose,
            StatusErrorContainer,
            Icons.Rounded.WarningAmber,
        )
        LookupStatus.RESTRICTED_OR_REDIRECT_ONLY -> Quad(
            strings.metadataRestrictedBadge,
            StatusWarningAmber,
            StatusWarningContainer,
            Icons.Rounded.Visibility,
        )
    }

    GlassCard(accentBorder = true, elevated = true, onClick = onOpenObserver) {
        SectionHeader(title = strings.lastResultTitle, icon = Icons.Rounded.RemoveRedEye)
        Spacer(modifier = Modifier.height(10.dp))
        StatusBadge(
            text = statusLabel,
            color = statusColor,
            containerColor = statusBg,
            icon = statusIcon,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = snapshot.displayTitle ?: snapshot.displayIdentifier,
            style = MaterialTheme.typography.titleMedium,
            color = PureWhite,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = snapshot.resolvedUrl ?: snapshot.displayShareUrl,
            style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
            color = SoftLavender,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(12.dp))
        NeonPrimaryButton(
            text = strings.openObserverButton,
            icon = Icons.AutoMirrored.Rounded.ArrowForward,
            onClick = onOpenObserver,
            testTag = "open_observer_button",
        )
    }
}

@Composable
private fun RecentHistoryRow(
    item: SearchHistoryEntity,
    onClick: () -> Unit,
) {
    GlassCard(
        cornerRadius = 14.dp,
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f),
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(RoyalPurple.copy(alpha = 0.3f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (item.inputKind == InputKind.CUSTOM_BIGO_ID.name) {
                            Icons.Rounded.AlternateEmail
                        } else {
                            Icons.Rounded.Numbers
                        },
                        contentDescription = null,
                        tint = BrightViolet,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.publicTitle?.takeIf { it.isNotBlank() }
                            ?: item.bigoId
                            ?: item.roomId
                            ?: item.queryText,
                        style = MaterialTheme.typography.titleSmall,
                        color = PureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${item.bigoId ?: item.roomId ?: item.queryText} • ${SystemActions.formatTimestamp(item.checkedAtMillis)}",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = SoftLavender,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = BrightViolet,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
fun observerTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = NeonViolet,
    unfocusedBorderColor = GlassBorderViolet.copy(alpha = 0.7f),
    focusedLabelColor = ElectricOrchid,
    unfocusedLabelColor = SoftLavender,
    cursorColor = BrightViolet,
    focusedTextColor = PureWhite,
    unfocusedTextColor = PureWhite,
    focusedContainerColor = ObsidianBlack.copy(alpha = 0.55f),
    unfocusedContainerColor = ObsidianBlack.copy(alpha = 0.4f),
    focusedPlaceholderColor = SoftLavender.copy(alpha = 0.55f),
    unfocusedPlaceholderColor = SoftLavender.copy(alpha = 0.55f),
)

private data class SavedMatch(
    val key: String,
    val idText: String,
    val title: String,
    val isFavorite: Boolean,
)

private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)
