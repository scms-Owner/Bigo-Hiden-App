package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.Numbers
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.data.local.FavoriteRoomEntity
import com.example.data.local.SearchHistoryEntity
import com.example.data.model.InputKind
import com.example.ui.components.GlassCard
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.BrightViolet
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassCardElevated
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.StatusErrorRose
import com.example.ui.theme.StatusWarningAmber
import com.example.ui.util.SystemActions

@Composable
fun LibraryScreen(
    favorites: List<FavoriteRoomEntity>,
    history: List<SearchHistoryEntity>,
    filterQuery: String,
    onFilterChange: (String) -> Unit,
    onOpenFavorite: (FavoriteRoomEntity) -> Unit,
    onRemoveFavorite: (String) -> Unit,
    onOpenHistory: (SearchHistoryEntity) -> Unit,
    onDeleteHistory: (String) -> Unit,
    onClearHistory: () -> Unit,
    contentPadding: PaddingValues,
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Favourites, 1 = History
    var showClearDialog by remember { mutableStateOf(false) }

    val filteredFavorites = remember(favorites, filterQuery) {
        if (filterQuery.isBlank()) favorites
        else favorites.filter {
            it.label.contains(filterQuery, ignoreCase = true) ||
                it.bigoId.orEmpty().contains(filterQuery, ignoreCase = true) ||
                it.inviteUrl.orEmpty().contains(filterQuery, ignoreCase = true)
        }
    }

    val filteredHistory = remember(history, filterQuery) {
        if (filterQuery.isBlank()) history
        else history.filter {
            it.queryText.contains(filterQuery, ignoreCase = true) ||
                it.publicTitle.orEmpty().contains(filterQuery, ignoreCase = true) ||
                it.bigoId.orEmpty().contains(filterQuery, ignoreCase = true) ||
                it.inviteUrl.orEmpty().contains(filterQuery, ignoreCase = true)
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = GlassCardElevated,
            titleContentColor = PureWhite,
            textContentColor = SoftLavender,
            title = { Text(strings.clearHistoryConfirmTitle) },
            text = { Text(strings.clearHistoryConfirmBody) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearHistory()
                        showClearDialog = false
                    },
                    modifier = Modifier.testTag("confirm_clear_history_button"),
                ) {
                    Text(strings.confirmClearLabel, color = StatusErrorRose, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text(strings.cancelLabel, color = SoftLavender)
                }
            },
        )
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
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = strings.navLibrary,
                        style = MaterialTheme.typography.headlineMedium,
                        color = PureWhite,
                    )
                    if (selectedTab == 1 && history.isNotEmpty()) {
                        Surface(
                            onClick = { showClearDialog = true },
                            color = StatusErrorRose.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, StatusErrorRose.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("clear_history_button"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteSweep,
                                    contentDescription = strings.clearHistoryLabel,
                                    tint = StatusErrorRose,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = strings.clearHistoryLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StatusErrorRose,
                                )
                            }
                        }
                    }
                }
            }

            // Segmented Tab Toggle
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(GlassCardElevated.copy(alpha = 0.55f))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    LibraryTabPill(
                        label = "${strings.favouritesTitle} (${favorites.size})",
                        icon = Icons.Rounded.Star,
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tab_favorites"),
                    )
                    LibraryTabPill(
                        label = "${strings.recentSearchesTitle} (${history.size})",
                        icon = Icons.Rounded.History,
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tab_history"),
                    )
                }
            }

            // Filter bar
            item {
                OutlinedTextField(
                    value = filterQuery,
                    onValueChange = onFilterChange,
                    placeholder = { Text(strings.libraryFilterPlaceholder) },
                    leadingIcon = {
                        Icon(Icons.Rounded.Search, contentDescription = null, tint = BrightViolet)
                    },
                    trailingIcon = {
                        if (filterQuery.isNotEmpty()) {
                            IconButton(onClick = { onFilterChange("") }) {
                                Icon(Icons.Rounded.Clear, contentDescription = strings.clearLabel, tint = SoftLavender)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = observerTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("library_filter_input"),
                )
            }

            if (selectedTab == 0) {
                if (filteredFavorites.isEmpty()) {
                    item {
                        EmptyLibraryCard(
                            title = strings.emptyFavouritesTitle,
                            body = strings.emptyFavouritesBody,
                        )
                    }
                } else {
                    items(filteredFavorites, key = { it.roomKey }) { fav ->
                        SavedItemCard(
                            title = fav.label,
                            identifier = fav.bigoId ?: fav.roomId ?: fav.inviteCode ?: fav.inviteUrl.orEmpty(),
                            subtitle = SystemActions.formatTimestamp(fav.addedAtMillis),
                            leadingIcon = Icons.Rounded.Star,
                            leadingTint = StatusWarningAmber,
                            onOpen = { onOpenFavorite(fav) },
                            onCopy = {
                                val id = fav.bigoId ?: fav.roomId ?: fav.inviteCode
                                if (!id.isNullOrBlank()) {
                                    SystemActions.copyToClipboard(context, "BIGO ID", id, strings.copiedToast)
                                } else {
                                    Toast.makeText(context, strings.noIdToCopy, Toast.LENGTH_SHORT).show()
                                }
                            },
                            onShare = {
                                val link = fav.inviteUrl ?: fav.resolvedUrl ?: fav.bigoId?.let { "https://www.bigo.tv/$it" }.orEmpty()
                                if (link.isNotBlank()) SystemActions.shareText(context, link, strings.shareLinkLabel)
                                else Toast.makeText(context, strings.noLinkToShare, Toast.LENGTH_SHORT).show()
                            },
                            onDelete = { onRemoveFavorite(fav.roomKey) },
                        )
                    }
                }
            } else {
                if (filteredHistory.isEmpty()) {
                    item {
                        EmptyLibraryCard(
                            title = strings.emptyHistoryTitle,
                            body = strings.emptyHistoryBody,
                        )
                    }
                } else {
                    items(filteredHistory, key = { it.roomKey }) { entry ->
                        SavedItemCard(
                            title = entry.publicTitle?.takeIf { it.isNotBlank() } ?: entry.queryText,
                            identifier = entry.bigoId ?: entry.roomId ?: entry.inviteCode ?: entry.queryText,
                            subtitle = SystemActions.formatTimestamp(entry.checkedAtMillis),
                            leadingIcon = if (entry.inputKind == InputKind.CUSTOM_BIGO_ID.name) Icons.Rounded.AlternateEmail else Icons.Rounded.Numbers,
                            leadingTint = BrightViolet,
                            onOpen = { onOpenHistory(entry) },
                            onCopy = {
                                val id = entry.bigoId ?: entry.roomId ?: entry.inviteCode
                                if (!id.isNullOrBlank()) {
                                    SystemActions.copyToClipboard(context, "BIGO ID", id, strings.copiedToast)
                                } else {
                                    Toast.makeText(context, strings.noIdToCopy, Toast.LENGTH_SHORT).show()
                                }
                            },
                            onShare = {
                                val link = entry.inviteUrl ?: entry.resolvedUrl ?: entry.bigoId?.let { "https://www.bigo.tv/$it" }.orEmpty()
                                if (link.isNotBlank()) SystemActions.shareText(context, link, strings.shareLinkLabel)
                                else Toast.makeText(context, strings.noLinkToShare, Toast.LENGTH_SHORT).show()
                            },
                            onDelete = { onDeleteHistory(entry.roomKey) },
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(14.dp)) }
        }
    }
}

@Composable
private fun LibraryTabPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) RoyalPurple.copy(alpha = 0.72f) else androidx.compose.ui.graphics.Color.Transparent,
        border = if (selected) BorderStroke(1.dp, NeonViolet.copy(alpha = 0.6f)) else null,
        modifier = modifier.minimumInteractiveComponentSize(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) PureWhite else SoftLavender,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.size(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) PureWhite else SoftLavender,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SavedItemCard(
    title: String,
    identifier: String,
    subtitle: String,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector,
    leadingTint: androidx.compose.ui.graphics.Color,
    onOpen: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit,
) {
    val strings = LocalAppStrings.current
    GlassCard(cornerRadius = 16.dp, onClick = onOpen) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(RoyalPurple.copy(alpha = 0.28f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(leadingIcon, contentDescription = null, tint = leadingTint, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = PureWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = identifier,
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = BrightViolet,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = SoftLavender,
                    maxLines = 1,
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onCopy) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = strings.copyIdLabel, tint = SoftLavender, modifier = Modifier.size(18.dp))
            }
            IconButton(onClick = onShare) {
                Icon(Icons.Rounded.Share, contentDescription = strings.shareLinkLabel, tint = SoftLavender, modifier = Modifier.size(18.dp))
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = strings.deleteItemLabel, tint = StatusErrorRose, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun EmptyLibraryCard(
    title: String,
    body: String,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_empty_stage)
    } else {
        null
    }
    GlassCard(cornerRadius = 20.dp) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            AsyncImage(
                model = R.drawable.img_empty_stage,
                contentDescription = title,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth(0.78f)
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(14.dp)),
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = PureWhite,
                textAlign = TextAlign.Center,
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = SoftLavender,
                textAlign = TextAlign.Center,
            )
        }
    }
}
