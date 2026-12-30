package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.data.model.AppLanguage
import com.example.data.model.ConnectionTransport
import com.example.data.model.NetworkStatus
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.BrightViolet
import com.example.ui.theme.ElectricOrchid
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassCardElevated
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.StatusOnlineContainer
import com.example.ui.theme.StatusOnlineGreen
import com.example.ui.theme.StatusWarningAmber
import com.example.ui.theme.StatusWarningContainer

@Composable
fun SettingsScreen(
    language: AppLanguage,
    networkStatus: NetworkStatus,
    onSelectLanguage: (AppLanguage) -> Unit,
    contentPadding: PaddingValues,
) {
    val strings = LocalAppStrings.current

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
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Text(
                    text = strings.settingsTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = PureWhite,
                )
            }

            // 1. Language Switcher (Bengali / English)
            item {
                GlassCard(accentBorder = true) {
                    SectionHeader(title = strings.languageSectionTitle, icon = Icons.Rounded.Translate)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        LanguageChoiceCard(
                            title = strings.bengaliOption,
                            selected = language == AppLanguage.BN,
                            onClick = { onSelectLanguage(AppLanguage.BN) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("lang_option_bn"),
                        )
                        LanguageChoiceCard(
                            title = strings.englishOption,
                            selected = language == AppLanguage.EN,
                            onClick = { onSelectLanguage(AppLanguage.EN) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("lang_option_en"),
                        )
                    }
                }
            }

            // 2. Internet Diagnostics Card
            item {
                GlassCard {
                    SectionHeader(title = strings.connectionDiagTitle, icon = Icons.Rounded.Wifi)
                    Spacer(modifier = Modifier.height(10.dp))
                    InfoRow(
                        label = strings.connectionStateLabel,
                        value = if (networkStatus.isConnected) strings.onlineLabel else strings.offlineLabel,
                    )
                    HorizontalDivider(color = GlassBorderSubtle.copy(alpha = 0.6f))
                    InfoRow(
                        label = strings.transportLabel,
                        value = when (networkStatus.transport) {
                            ConnectionTransport.WIFI -> strings.wifiLabel
                            ConnectionTransport.CELLULAR -> strings.cellularLabel
                            ConnectionTransport.ETHERNET -> strings.ethernetLabel
                            ConnectionTransport.OTHER -> strings.onlineLabel
                            ConnectionTransport.NONE -> strings.offlineLabel
                        },
                    )
                    HorizontalDivider(color = GlassBorderSubtle.copy(alpha = 0.6f))
                    InfoRow(
                        label = strings.validationLabel,
                        value = if (networkStatus.isValidated) strings.validatedYes else strings.validatedNo,
                    )
                }
            }

            // 3. BIGO Integration Transparency Matrix
            item {
                GlassCard {
                    SectionHeader(title = strings.integrationTransparencyTitle, icon = Icons.Rounded.Policy)
                    Spacer(modifier = Modifier.height(10.dp))
                    CapabilityRow(strings.capabilityPublicLookupLabel, available = true)
                    HorizontalDivider(color = GlassBorderSubtle.copy(alpha = 0.6f))
                    CapabilityRow(strings.capabilityOpenGraphLabel, available = true)
                    HorizontalDivider(color = GlassBorderSubtle.copy(alpha = 0.6f))
                    CapabilityRow(strings.capabilityLiveVideoLabel, available = false)
                    HorizontalDivider(color = GlassBorderSubtle.copy(alpha = 0.6f))
                    CapabilityRow(strings.capabilityLiveAudioLabel, available = false)
                    HorizontalDivider(color = GlassBorderSubtle.copy(alpha = 0.6f))
                    CapabilityRow(strings.capabilityViewersLabel, available = false)
                    HorizontalDivider(color = GlassBorderSubtle.copy(alpha = 0.6f))
                    CapabilityRow(strings.capabilityCommentsLabel, available = false)
                    HorizontalDivider(color = GlassBorderSubtle.copy(alpha = 0.6f))
                    CapabilityRow(strings.capabilitySeatsLabel, available = false)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = strings.authorizedAccessRequiredNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = SoftLavender,
                    )
                }
            }

            // 4. Privacy & Security Guarantee
            item {
                GlassCard {
                    SectionHeader(title = strings.privacyTitle, icon = Icons.Rounded.Security)
                    Spacer(modifier = Modifier.height(10.dp))
                    strings.privacyBullets.forEach { bullet ->
                        Row(
                            modifier = Modifier.padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = StatusOnlineGreen,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(16.dp),
                            )
                            Text(
                                text = bullet,
                                style = MaterialTheme.typography.bodySmall,
                                color = PureWhite.copy(alpha = 0.92f),
                            )
                        }
                    }
                }
            }

            // 5. Minimal Permissions Used
            item {
                GlassCard {
                    SectionHeader(title = strings.permissionsTitle, icon = Icons.Rounded.Lock)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = strings.permissionsBody,
                        style = MaterialTheme.typography.bodySmall,
                        color = SoftLavender,
                    )
                }
            }

            // 6. Build Info
            item {
                GlassCard {
                    SectionHeader(title = strings.buildInfoTitle, icon = Icons.Rounded.Info)
                    Spacer(modifier = Modifier.height(8.dp))
                    InfoRow(label = strings.versionLabel, value = BuildConfig.VERSION_NAME, mono = true)
                    HorizontalDivider(color = GlassBorderSubtle.copy(alpha = 0.6f))
                    InfoRow(label = strings.packageLabel, value = BuildConfig.APPLICATION_ID, mono = true)
                    HorizontalDivider(color = GlassBorderSubtle.copy(alpha = 0.6f))
                    InfoRow(label = strings.observerLockLabel, value = strings.observerLockActive)
                }
            }

            item { Spacer(modifier = Modifier.height(14.dp)) }
        }
    }
}

@Composable
private fun LanguageChoiceCard(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) RoyalPurple.copy(alpha = 0.6f) else GlassCardElevated.copy(alpha = 0.6f),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) NeonViolet else GlassBorderSubtle,
        ),
        modifier = modifier.minimumInteractiveComponentSize(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = ElectricOrchid,
                    modifier = Modifier
                        .padding(end = 6.dp)
                        .size(16.dp),
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                ),
                color = if (selected) PureWhite else SoftLavender,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun CapabilityRow(
    label: String,
    available: Boolean,
) {
    val strings = LocalAppStrings.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = PureWhite,
            modifier = Modifier
                .weight(1f)
                .padding(end = 10.dp),
        )
        StatusBadge(
            text = if (available) strings.availableBadge else strings.unavailableExact,
            color = if (available) StatusOnlineGreen else StatusWarningAmber,
            containerColor = if (available) StatusOnlineContainer else StatusWarningContainer,
            icon = if (available) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
        )
    }
}

@Composable
private fun InfoRow(
    label: String,
    value: String,
    mono: Boolean = false,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = SoftLavender,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = if (mono) JetBrainsMonoFontFamily else MaterialTheme.typography.bodySmall.fontFamily,
                fontWeight = FontWeight.Medium,
            ),
            color = BrightViolet.takeIf { mono } ?: PureWhite,
        )
    }
}
