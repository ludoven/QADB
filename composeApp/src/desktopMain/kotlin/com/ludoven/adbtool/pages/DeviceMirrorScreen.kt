package com.ludoven.adbtool.pages

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.TooltipArea
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeDown
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.text.font.FontFamily
import com.ludoven.adbtool.QadbTokens
import com.ludoven.adbtool.widget.FramedStateSurface
import com.ludoven.adbtool.entity.DeviceMirrorSettings
import com.ludoven.adbtool.QadbColors
import com.ludoven.adbtool.UiTokens
import com.ludoven.adbtool.ui.icons.IconParkIcons
import com.ludoven.adbtool.entity.MirrorLaunchProfile
import com.ludoven.adbtool.entity.MsgContent
import com.ludoven.adbtool.ui.icons.CompatIconVectors
import com.ludoven.adbtool.ui.mac.Button
import com.ludoven.adbtool.ui.mac.ButtonDefaults
import com.ludoven.adbtool.ui.mac.DropdownMenu
import com.ludoven.adbtool.ui.mac.DropdownMenuItem
import com.ludoven.adbtool.ui.mac.HorizontalDivider
import com.ludoven.adbtool.ui.mac.Icon
import com.ludoven.adbtool.ui.mac.IconButton
import com.ludoven.adbtool.ui.mac.MaterialTheme
import com.ludoven.adbtool.ui.mac.OutlinedButton
import com.ludoven.adbtool.ui.mac.Surface
import com.ludoven.adbtool.ui.mac.Switch
import com.ludoven.adbtool.ui.mac.Text
import com.ludoven.adbtool.ui.mac.TextButton
import com.ludoven.adbtool.ui.mac.bodyMedium
import com.ludoven.adbtool.ui.mac.bodySmall
import com.ludoven.adbtool.ui.mac.headlineSmall
import com.ludoven.adbtool.ui.mac.titleMedium
import com.ludoven.adbtool.util.isWirelessAdbConnection
import com.ludoven.adbtool.util.tr
import com.ludoven.adbtool.viewmodel.DeviceMirrorViewModel
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource

private object MirrorKeyCode {
    const val BACK = 4
    const val HOME = 3
    const val RECENT = 187
    const val POWER = 26
    const val VOLUME_UP = 24
    const val VOLUME_DOWN = 25
}

internal object ControlVisualTokens {
    val Primary: Color @Composable get() = QadbTokens.brand
    val BrandAction: Color @Composable get() = QadbTokens.brandAction
    val BrandSoft: Color @Composable get() = QadbTokens.brandSoft
    val Text: Color @Composable get() = QadbTokens.textPrimary
    val Muted: Color @Composable get() = QadbTokens.textSecondary
    val Tertiary: Color @Composable get() = QadbTokens.textTertiary
    val Border: Color @Composable get() = QadbTokens.border
    val BorderStrong: Color @Composable get() = QadbTokens.borderStrong
    val Divider: Color @Composable get() = QadbTokens.divider
    val Surface: Color @Composable get() = QadbTokens.bg1
    val Soft: Color @Composable get() = QadbTokens.bg2
    val Inset: Color @Composable get() = QadbTokens.bg3
    val Selected: Color @Composable get() = QadbTokens.brandSoft
    val Success: Color @Composable get() = QadbTokens.success
    val Warning: Color @Composable get() = QadbTokens.warning
    val Danger: Color @Composable get() = QadbTokens.danger
}

private data class MirrorColorsData(
    val PageBackground: Color,
    val ContentBackground: Color,
    val PrimaryText: Color,
    val SecondaryText: Color,
    val Divider: Color,
    val Primary: Color,
    val SelectedBackground: Color,
    val DisabledText: Color,
    val DisabledBackground: Color,
    val Danger: Color,
    val Success: Color
)

@Composable
private fun mirrorColors() = MirrorColorsData(
    PageBackground = ControlVisualTokens.Surface,
    ContentBackground = ControlVisualTokens.Surface,
    PrimaryText = ControlVisualTokens.Text,
    SecondaryText = ControlVisualTokens.Muted,
    Divider = ControlVisualTokens.Divider,
    Primary = ControlVisualTokens.Primary,
    SelectedBackground = ControlVisualTokens.Selected,
    DisabledText = ControlVisualTokens.Tertiary,
    DisabledBackground = ControlVisualTokens.Soft,
    Danger = ControlVisualTokens.Danger,
    Success = ControlVisualTokens.Success
)

internal data class IntOption(
    val label: String,
    val value: Int?
)

internal data class StringOption(
    val label: String,
    val value: String
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DeviceMirrorScreen(
    viewModel: DeviceMirrorViewModel,
    selectedDevice: String?,
    deviceDisplayName: String? = null,
    modifier: Modifier = Modifier,
    embedded: Boolean = false,
    showHeader: Boolean = true,
    collapseSettings: Boolean = false,
    showRuntimeControls: Boolean = true,
    useInternalScroll: Boolean = true
) {
    val settings by viewModel.settings.collectAsState()
    val mirrorRunning by viewModel.mirrorRunning.collectAsState()
    val showDialog by viewModel.showDialog.collectAsState()
    val dialogMessage by viewModel.dialogMessage.collectAsState()
    val activeDeviceId by viewModel.activeDeviceId.collectAsState()
    val mirrorStartedAt by viewModel.mirrorStartedAt.collectAsState()
    val mirrorErrorMessage by viewModel.mirrorErrorMessage.collectAsState()
    val deviceConnectionState by viewModel.deviceConnectionState.collectAsState()
    val inputInjectionBlocked by viewModel.inputInjectionBlocked.collectAsState()

    var MirrorColors = mirrorColors()
    var showSettingsDialog by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()
    val statusDeviceId = selectedDevice?.takeIf { it.isNotBlank() }
    val runningDeviceId = activeDeviceId?.takeIf { it.isNotBlank() } ?: statusDeviceId
    val hasDevice = statusDeviceId != null
    val runtimeText = rememberRuntimeText(mirrorRunning, mirrorStartedAt)
    val mirrorErrorText = resolveMessageText(mirrorErrorMessage)
    val connectionStateLabel = resolveConnectionStateLabel(deviceConnectionState)
    val controlsEnabled = mirrorRunning &&
        runningDeviceId != null &&
        deviceConnectionState == "device" &&
        !inputInjectionBlocked

    LaunchedEffect(runningDeviceId) {
        viewModel.watchDeviceConnectionState(runningDeviceId)
    }

    val maxSizeOptions = listOf(
        IntOption("720", 720),
        IntOption("1080", 1080),
        IntOption("1280", 1280),
        IntOption("1920", 1920),
        IntOption(tr("device_mirror.no_limit"), null)
    )
    val maxFpsOptions = listOf(
        IntOption("30", 30),
        IntOption("45", 45),
        IntOption("60", 60),
        IntOption("90", 90),
        IntOption("120", 120)
    )
    val bitRateOptions = listOf(
        StringOption("4M", "4M"),
        StringOption("8M", "8M"),
        StringOption("12M", "12M"),
        StringOption("16M", "16M"),
        StringOption("24M", "24M")
    )

    val rootModifier = if (useInternalScroll) {
        modifier.fillMaxSize()
    } else {
        modifier.fillMaxWidth()
    }
    val contentModifier = if (useInternalScroll) {
        Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
    } else {
        Modifier.fillMaxWidth()
    }

    Box(
        modifier = rootModifier.background(MirrorColors.PageBackground)
    ) {
        Column(
            modifier = contentModifier
                .padding(
                    horizontal = if (embedded && collapseSettings) 0.dp else if (embedded) 16.dp else 32.dp,
                    vertical = if (embedded && collapseSettings) 0.dp else if (embedded) 16.dp else 28.dp
                ),
            verticalArrangement = Arrangement.spacedBy(if (embedded) 14.dp else 18.dp)
        ) {
            if (showHeader) {
                HeaderSection(
                    connected = hasDevice,
                    connectionType = resolveConnectionType(statusDeviceId)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = if (embedded && collapseSettings) 0.dp else UiTokens.SpaceXSmall),
                verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceXXLarge)
            ) {
                if (collapseSettings) {
                    MirrorStatusSettingsPanel(
                        hasDevice = hasDevice,
                        currentDevice = runningDeviceId,
                        deviceDisplayName = deviceDisplayName,
                        connectionType = resolveConnectionType(runningDeviceId),
                        mirrorRunning = mirrorRunning,
                        settings = settings,
                        onOpenSettings = { showSettingsDialog = true }
                    )
                } else {
                    MirrorStatusPanel(
                        hasDevice = hasDevice,
                        currentDevice = runningDeviceId,
                        connectionType = resolveConnectionType(runningDeviceId),
                        deviceConnectionStateLabel = connectionStateLabel,
                        connected = deviceConnectionState == "device",
                        mirrorRunning = mirrorRunning,
                        runtimeText = runtimeText,
                        onPrimaryAction = {
                            if (mirrorRunning) {
                                viewModel.stopMirror()
                            } else {
                                viewModel.openMirror(statusDeviceId)
                            }
                        }
                    )
                }

                if (mirrorErrorText != null) {
                    Text(
                        text = mirrorErrorText,
                        color = MirrorColors.Danger,
                        style = MaterialTheme.typography.bodyMedium,
                        fontSize = UiTokens.TextBody
                    )
                } else if (!hasDevice && !collapseSettings) {
                    Text(
                        text = tr("device_mirror.connect_an_android_device_to_start_mirroring"),
                        color = MirrorColors.SecondaryText,
                        style = MaterialTheme.typography.bodyMedium,
                        fontSize = UiTokens.TextBody
                    )
                }

                if (!collapseSettings) {
                    MirrorSettingsSections(
                        settings = settings,
                        maxSizeOptions = maxSizeOptions,
                        maxFpsOptions = maxFpsOptions,
                        bitRateOptions = bitRateOptions,
                        onSelectProfile = viewModel::selectProfile,
                        onUpdateSettings = viewModel::updateSettings
                    )
                }

                if (showRuntimeControls) {
                    Section(
                        title = tr("device_mirror.quick_controls")
                    ) {
                        if (inputInjectionBlocked) {
                            Text(
                                text = tr("device_mirror.input_injection_is_blocked_enable_usb_debugging"),
                                color = MirrorColors.Danger,
                                style = MaterialTheme.typography.bodyMedium,
                                fontSize = UiTokens.TextBody
                            )
                        } else {
                            RuntimeControls(
                                selectedDevice = runningDeviceId,
                                enabled = controlsEnabled,
                                viewModel = viewModel
                            )
                        }
                    }
                } else {
                    Spacer(Modifier.height(UiTokens.SpaceXSmall))
                }

            }
        }

        if (showSettingsDialog) {
            MirrorSettingsDialog(
                settings = settings,
                maxSizeOptions = maxSizeOptions,
                maxFpsOptions = maxFpsOptions,
                bitRateOptions = bitRateOptions,
                onSelectProfile = viewModel::selectProfile,
                onUpdateSettings = viewModel::updateSettings,
                onDismiss = { showSettingsDialog = false }
            )
        }

        MirrorToast(visible = showDialog, message = dialogMessage)
    }
}

@Composable
internal fun MirrorSettingsSections(
    settings: DeviceMirrorSettings,
    maxSizeOptions: List<IntOption>,
    maxFpsOptions: List<IntOption>,
    bitRateOptions: List<StringOption>,
    onSelectProfile: (MirrorLaunchProfile) -> Unit,
    onUpdateSettings: (DeviceMirrorSettings) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceLarge)
    ) {
        // Preset Profile Cards Section
        MirrorSettingsGroupCard(
            title = tr("device_mirror.mirror_quality_mode"),
            subtitle = tr("device_mirror.select_a_preset_quality_strategy_or_configure"),
            icon = IconParkIcons.CastScreen
        ) {
            MirrorProfileCards(
                selectedProfile = settings.launchProfile,
                onSelectProfile = onSelectProfile,
                modifier = Modifier.fillMaxWidth()
            )

            if (settings.launchProfile == MirrorLaunchProfile.CUSTOM) {
                CustomAdvancedParameters(
                    maxSize = settings.maxSize,
                    maxFps = settings.maxFps,
                    bitRate = settings.videoBitRate,
                    maxSizeOptions = maxSizeOptions,
                    maxFpsOptions = maxFpsOptions,
                    bitRateOptions = bitRateOptions,
                    onMaxSizeSelected = {
                        onUpdateSettings(settings.copy(maxSize = it, launchProfile = MirrorLaunchProfile.CUSTOM))
                    },
                    onMaxFpsSelected = {
                        onUpdateSettings(settings.copy(maxFps = it, launchProfile = MirrorLaunchProfile.CUSTOM))
                    },
                    onBitRateSelected = {
                        onUpdateSettings(settings.copy(videoBitRate = it, launchProfile = MirrorLaunchProfile.CUSTOM))
                    }
                )
            }
        }

        // Basic experience options
        MirrorSettingsGroupCard(
            title = tr("device_mirror.basic_experience"),
            subtitle = tr("device_mirror.basic_desktop_and_device_interaction_settings"),
            icon = IconParkIcons.Setting
        ) {
            MirrorSwitchPairRow(
                title = tr("device_mirror.always_on_top"),
                description = tr("device_mirror.keep_mirror_window_above_all_other_windows"),
                checked = settings.alwaysOnTop,
                onCheckedChange = { onUpdateSettings(settings.copy(alwaysOnTop = it)) },
                second = MirrorSwitchItemData(
                    title = tr("device_mirror.sync_device_audio"),
                    description = tr("device_mirror.stream_device_audio_to_desktop_speakers"),
                    checked = settings.audioEnabled,
                    onCheckedChange = { onUpdateSettings(settings.copy(audioEnabled = it)) }
                )
            )
            MirrorSwitchPairRow(
                title = tr("device_mirror.keep_device_awake"),
                description = tr("device_mirror.prevent_screen_timeout_while_mirroring"),
                checked = settings.stayAwake,
                onCheckedChange = { onUpdateSettings(settings.copy(stayAwake = it)) },
                second = MirrorSwitchItemData(
                    title = tr("device_mirror.show_touch_feedback"),
                    description = tr("device_mirror.show_touch_position_dots_on_device"),
                    checked = settings.showTouches,
                    onCheckedChange = { onUpdateSettings(settings.copy(showTouches = it)) }
                )
            )
        }

        // Window behavior options
        MirrorSettingsGroupCard(
            title = tr("device_mirror.window_behavior"),
            subtitle = tr("device_mirror.window_appearance_and_fullscreen_behavior"),
            icon = IconParkIcons.CastScreen
        ) {
            MirrorSwitchPairRow(
                title = tr("device_mirror.start_in_fullscreen"),
                description = tr("device_mirror.automatically_expand_mirror_to_fullscreen"),
                checked = settings.fullscreen,
                onCheckedChange = { onUpdateSettings(settings.copy(fullscreen = it)) },
                second = MirrorSwitchItemData(
                    title = tr("device_mirror.hide_window_borders"),
                    description = tr("device_mirror.borderless_clean_window_presentation"),
                    checked = settings.borderless,
                    onCheckedChange = { onUpdateSettings(settings.copy(borderless = it)) }
                )
            )
        }

        // Power and screen options
        MirrorSettingsGroupCard(
            title = tr("device_mirror.device_screen_power"),
            subtitle = tr("device_mirror.control_device_screen_power_state_during_mirroring"),
            icon = Icons.Default.PowerSettingsNew
        ) {
            MirrorSwitchPairRow(
                title = tr("device_mirror.turn_off_screen_while_mirroring"),
                description = tr("device_mirror.turn_off_device_display_to_save_battery"),
                checked = settings.turnScreenOffOnStart,
                onCheckedChange = { onUpdateSettings(settings.copy(turnScreenOffOnStart = it)) },
                second = MirrorSwitchItemData(
                    title = tr("device_mirror.power_off_screen_when_mirror_ends"),
                    description = tr("device_mirror.automatically_lock_device_on_mirror_close"),
                    checked = settings.powerOffOnClose,
                    onCheckedChange = { onUpdateSettings(settings.copy(powerOffOnClose = it)) }
                )
            )
        }
    }
}

@Composable
internal fun MirrorProfileCards(
    selectedProfile: MirrorLaunchProfile,
    onSelectProfile: (MirrorLaunchProfile) -> Unit,
    modifier: Modifier = Modifier
) {
    val profiles = listOf(
        Triple(
            MirrorLaunchProfile.SMOOTH,
            Pair(tr("device_mirror.smooth"), tr("device_mirror.recommended")),
            Pair("1280 × 720 · 60 fps · 8M", IconParkIcons.Speed)
        ),
        Triple(
            MirrorLaunchProfile.CLEAR,
            Pair(tr("device_mirror.clear"), tr("device_mirror.high_def")),
            Pair("1920 × 1080 · 60 fps · 16M", IconParkIcons.Eye)
        ),
        Triple(
            MirrorLaunchProfile.LOW_LATENCY,
            Pair(tr("device_mirror.low_latency"), tr("device_mirror.wi_fi")),
            Pair("1280 × 720 · 60 fps · 4M", IconParkIcons.Wifi)
        ),
        Triple(
            MirrorLaunchProfile.CUSTOM,
            Pair(tr("device_mirror.custom"), tr("device_mirror.advanced")),
            Pair(tr("device_mirror.manual_resolution_fps_bitrate"), IconParkIcons.Setting)
        )
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall)
    ) {
        val rows = profiles.chunked(2)
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall)
            ) {
                row.forEach { (profile, labels, meta) ->
                    val (title, tag) = labels
                    val (subtitle, icon) = meta
                    val selected = selectedProfile == profile
                    val shape = RoundedCornerShape(UiTokens.RadiusMedium)
                    val interactionSource = remember { MutableInteractionSource() }
                    val isHovered by interactionSource.collectIsHoveredAsState()

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(shape)
                            .background(
                                when {
                                    selected -> ControlVisualTokens.BrandSoft
                                    isHovered -> ControlVisualTokens.Soft.copy(alpha = 0.7f)
                                    else -> ControlVisualTokens.Soft.copy(alpha = 0.4f)
                                }
                            )
                            .border(
                                1.dp,
                                when {
                                    selected -> ControlVisualTokens.Primary.copy(alpha = 0.55f)
                                    isHovered -> ControlVisualTokens.Primary.copy(alpha = 0.3f)
                                    else -> ControlVisualTokens.Border
                                },
                                shape
                            )
                            .clickable(interactionSource = interactionSource, indication = null) {
                                onSelectProfile(profile)
                            }
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(RoundedCornerShape(UiTokens.RadiusSmall))
                                            .background(
                                                if (selected) ControlVisualTokens.Primary.copy(alpha = 0.15f)
                                                else ControlVisualTokens.Soft
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = null,
                                            tint = if (selected) ControlVisualTokens.Primary else ControlVisualTokens.Muted,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                        color = if (selected) ControlVisualTokens.Primary else ControlVisualTokens.Text,
                                        fontSize = 13.sp
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(UiTokens.BadgeRadius))
                                        .background(
                                            if (selected) ControlVisualTokens.Primary.copy(alpha = 0.12f)
                                            else ControlVisualTokens.Soft.copy(alpha = 0.8f)
                                        )
                                        .padding(horizontal = 6.dp, vertical = 1.5.dp)
                                ) {
                                    Text(
                                        text = tag,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = if (selected) ControlVisualTokens.Primary else ControlVisualTokens.Muted
                                    )
                                }
                            }

                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                                fontSize = 11.5.sp,
                                color = if (selected) ControlVisualTokens.Text.copy(alpha = 0.85f) else ControlVisualTokens.Muted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun MirrorSettingsGroupCard(
    title: String,
    subtitle: String? = null,
    icon: ImageVector? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    FramedStateSurface(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(UiTokens.SpaceLarge),
            verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceMedium)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (icon != null) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(RoundedCornerShape(UiTokens.RadiusSmall))
                            .background(ControlVisualTokens.Primary.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = ControlVisualTokens.Primary,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = ControlVisualTokens.Text,
                        fontSize = 13.5.sp
                    )
                    if (subtitle != null) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = ControlVisualTokens.Muted,
                            fontSize = 11.5.sp
                        )
                    }
                }
            }
            HorizontalDivider(color = ControlVisualTokens.Divider.copy(alpha = 0.4f))
            content()
        }
    }
}

@Composable
private fun MirrorStatusSettingsPanel(
    hasDevice: Boolean,
    currentDevice: String?,
    deviceDisplayName: String?,
    connectionType: String,
    mirrorRunning: Boolean,
    settings: DeviceMirrorSettings,
    onOpenSettings: () -> Unit
) {
    FramedStateSurface(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = UiTokens.SpaceLarge, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceMedium)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = tr("device_mirror.device_overview"),
                    style = MaterialTheme.typography.titleMedium,
                    color = ControlVisualTokens.Text,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                if (hasDevice) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(UiTokens.BadgeRadius))
                            .background(ControlVisualTokens.Success.copy(alpha = 0.12f))
                            .padding(horizontal = 8.dp, vertical = 2.5.dp)
                    ) {
                        Text(
                            text = tr("device_mirror.connected", connectionType),
                            color = ControlVisualTokens.Success,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 54.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1.5f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceMedium)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(UiTokens.RadiusMedium))
                            .background(ControlVisualTokens.Primary.copy(alpha = 0.10f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = IconParkIcons.Devices,
                            contentDescription = null,
                            tint = ControlVisualTokens.Primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = deviceDisplayName?.takeIf { it.isNotBlank() }
                                ?: currentDevice
                                ?: tr("device_mirror.no_device_selected"),
                            color = ControlVisualTokens.Text,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = currentDevice ?: "--",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                            color = ControlVisualTokens.Tertiary,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                OverviewDivider()
                OverviewMetric(
                    modifier = Modifier.weight(0.75f),
                    icon = IconParkIcons.Wifi,
                    label = tr("device_mirror.connection"),
                    value = if (hasDevice) connectionType else "--",
                    cardText = ControlVisualTokens.Text,
                    secondaryText = ControlVisualTokens.Muted
                )

                OverviewDivider()
                OverviewMetric(
                    modifier = Modifier.weight(0.75f),
                    icon = Icons.Default.ViewAgenda,
                    label = tr("device_mirror.mirror_status"),
                    value = if (mirrorRunning) tr("device_mirror.running") else tr("device_mirror.not_started"),
                    cardText = if (mirrorRunning) ControlVisualTokens.Success else ControlVisualTokens.Text,
                    secondaryText = ControlVisualTokens.Muted
                )

                OverviewDivider()
                Row(
                    modifier = Modifier
                        .weight(1.2f)
                        .clip(RoundedCornerShape(UiTokens.RadiusMedium))
                        .background(ControlVisualTokens.Soft.copy(alpha = 0.5f))
                        .clickable(onClick = onOpenSettings)
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = IconParkIcons.Setting,
                        contentDescription = null,
                        tint = ControlVisualTokens.Primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        Text(
                            text = tr("device_mirror.mirror_settings"),
                            color = ControlVisualTokens.Muted,
                            fontSize = 11.5.sp
                        )
                        Text(
                            text = mirrorSettingsSummary(settings),
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                            color = ControlVisualTokens.Text,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = IconParkIcons.Right,
                        contentDescription = null,
                        tint = ControlVisualTokens.Muted,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun OverviewMetric(
    label: String,
    value: String,
    icon: ImageVector,
    cardText: Color,
    secondaryText: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = ControlVisualTokens.Primary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = label,
                color = secondaryText,
                fontSize = 11.5.sp,
                maxLines = 1
            )
            Text(
                text = value,
                color = cardText,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun OverviewDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(36.dp)
            .background(ControlVisualTokens.Divider.copy(alpha = 0.5f))
    )
}

@Composable
private fun mirrorSettingsSummary(settings: DeviceMirrorSettings): String {
    val size = settings.maxSize?.toString() ?: tr("device_mirror.original")
    return "$size × ${settings.maxFps}fps · ${settings.videoBitRate}"
}

@Composable
internal fun MirrorSettingsDialog(
    settings: DeviceMirrorSettings,
    maxSizeOptions: List<IntOption>,
    maxFpsOptions: List<IntOption>,
    bitRateOptions: List<StringOption>,
    onSelectProfile: (MirrorLaunchProfile) -> Unit,
    onUpdateSettings: (DeviceMirrorSettings) -> Unit,
    onDismiss: () -> Unit
) {
    val dialogScrollState = rememberScrollState()

    LaunchedEffect(settings.launchProfile) {
        dialogScrollState.scrollTo(0)
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .width(680.dp)
                .heightIn(max = 680.dp),
            shape = RoundedCornerShape(UiTokens.RadiusXLarge),
            color = ControlVisualTokens.Surface,
            border = androidx.compose.foundation.BorderStroke(1.dp, ControlVisualTokens.Border),
            shadowElevation = 0.dp
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header: title + subtitle + close button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = UiTokens.SpaceXXLarge, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceMedium)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(UiTokens.RadiusMedium))
                                .background(ControlVisualTokens.Primary.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = IconParkIcons.CastScreen,
                                contentDescription = null,
                                tint = ControlVisualTokens.Primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(
                                text = tr("device_mirror.mirror_control_settings"),
                                style = MaterialTheme.typography.titleMedium,
                                color = ControlVisualTokens.Text,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.5.sp
                            )
                            Text(
                                text = tr("device_mirror.adjust_quality_presets_resolution_bitrate_and_window"),
                                style = MaterialTheme.typography.bodySmall,
                                color = ControlVisualTokens.Muted,
                                fontSize = 12.sp
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(UiTokens.RadiusSmall))
                            .background(ControlVisualTokens.Soft.copy(alpha = 0.6f))
                            .clickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = tr("device_mirror.close"),
                            tint = ControlVisualTokens.Muted,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
                HorizontalDivider(color = ControlVisualTokens.Divider.copy(alpha = 0.6f))

                // Scrollable Content
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = UiTokens.SpaceXXLarge)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(dialogScrollState)
                            .padding(vertical = UiTokens.SpaceLarge),
                        verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceLarge)
                    ) {
                        MirrorSettingsSections(
                            settings = settings,
                            maxSizeOptions = maxSizeOptions,
                            maxFpsOptions = maxFpsOptions,
                            bitRateOptions = bitRateOptions,
                            onSelectProfile = onSelectProfile,
                            onUpdateSettings = onUpdateSettings
                        )
                    }
                }

                // Footer action bar
                HorizontalDivider(color = ControlVisualTokens.Divider.copy(alpha = 0.6f))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = UiTokens.SpaceXXLarge, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = { onSelectProfile(MirrorLaunchProfile.SMOOTH) }
                    ) {
                        Text(
                            text = tr("device_mirror.reset_default"),
                            color = ControlVisualTokens.Muted,
                            fontSize = 12.5.sp
                        )
                    }

                    Button(
                        onClick = onDismiss,
                        modifier = Modifier.height(34.dp).widthIn(min = 90.dp),
                        shape = RoundedCornerShape(UiTokens.RadiusMedium),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ControlVisualTokens.Primary,
                            contentColor = QadbColors.onPrimary
                        )
                    ) {
                        Text(
                            text = tr("device_mirror.done"),
                            fontWeight = FontWeight.SemiBold,
                            color = QadbColors.onPrimary,
                            fontSize = 12.5.sp
                        )
                    }
                }
            }
        }
    }
}

private fun profileLabel(profile: MirrorLaunchProfile): String {
    return when (profile) {
        MirrorLaunchProfile.SMOOTH -> tr("device_mirror.smooth")
        MirrorLaunchProfile.CLEAR -> tr("device_mirror.clear")
        MirrorLaunchProfile.LOW_LATENCY -> tr("device_mirror.low_latency")
        MirrorLaunchProfile.CUSTOM -> tr("device_mirror.custom_2")
    }
}

@Composable
private fun HeaderSection(
    connected: Boolean,
    connectionType: String
) {
    var MirrorColors = mirrorColors()
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall)) {
            Text(
                text = tr("device_mirror.device_mirror"),
                style = MaterialTheme.typography.headlineSmall,
                color = MirrorColors.PrimaryText,
                fontWeight = FontWeight.SemiBold,
                fontSize = UiTokens.TextPageTitle
            )
            Text(
                text = tr("device_mirror.use_scrcpy_to_view_and_control_android"),
                style = MaterialTheme.typography.bodyMedium,
                color = MirrorColors.SecondaryText,
                fontSize = UiTokens.TextBody
            )
        }

        Surface(
            shape = RoundedCornerShape(UiTokens.BadgeRadius),
            color = if (connected) MirrorColors.SelectedBackground else QadbColors.surfaceVariant,
            border = androidx.compose.foundation.BorderStroke(1.dp, MirrorColors.Divider)
        ) {
            Text(
                text = if (connected) tr("device_mirror.connected", connectionType)
                else tr("device_mirror.disconnected"),
                modifier = Modifier.padding(horizontal = UiTokens.SpaceMedium, vertical = UiTokens.SpaceSmall),
                style = MaterialTheme.typography.bodyMedium,
                color = if (connected) MirrorColors.Primary else MirrorColors.SecondaryText,
                fontSize = UiTokens.TextBody
            )
        }
    }
}

@Composable
private fun MirrorStatusPanel(
    hasDevice: Boolean,
    currentDevice: String?,
    connectionType: String,
    deviceConnectionStateLabel: String,
    connected: Boolean,
    mirrorRunning: Boolean,
    runtimeText: String,
    onPrimaryAction: () -> Unit
) {
    var MirrorColors = mirrorColors()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 104.dp)
            .background(MirrorColors.ContentBackground, RoundedCornerShape(UiTokens.RadiusMedium))
            .border(1.dp, MirrorColors.Divider, RoundedCornerShape(UiTokens.RadiusMedium))
            .padding(horizontal = UiTokens.SpaceLarge, vertical = UiTokens.SpaceMedium),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceLarge)
    ) {
        Column(
            modifier = Modifier.weight(1.35f),
            verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall)
        ) {
            StatusLine(
                label = tr("device_mirror.current_device"),
                value = currentDevice ?: tr("device_mirror.disconnected"),
                ellipsize = true
            )
            StatusLine(
                label = tr("device_mirror.connection"),
                value = if (hasDevice) connectionType else "--"
            )
            StatusLine(
                label = tr("device_mirror.connection_state"),
                value = if (hasDevice) deviceConnectionStateLabel else "--",
                statusColor = when {
                    !hasDevice -> MirrorColors.SecondaryText
                    connected -> MirrorColors.Success
                    else -> MirrorColors.Danger
                }
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall)
        ) {
            StatusLine(
                label = tr("device_mirror.mirror_status_2"),
                value = if (mirrorRunning) tr("device_mirror.running_2") else tr("device_mirror.not_started"),
                statusColor = if (mirrorRunning) MirrorColors.Success else MirrorColors.SecondaryText,
                withStatusDot = mirrorRunning
            )
            StatusLine(
                label = tr("device_mirror.runtime"),
                value = if (mirrorRunning) runtimeText else "--"
            )
        }

        val buttonEnabled = mirrorRunning || hasDevice
        Button(
            onClick = onPrimaryAction,
            enabled = buttonEnabled,
            shape = RoundedCornerShape(UiTokens.RadiusMedium),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (mirrorRunning) MirrorColors.Danger else MirrorColors.Primary,
                contentColor = QadbColors.onPrimary,
                disabledContainerColor = MirrorColors.DisabledBackground,
                disabledContentColor = MirrorColors.DisabledText
            )
        ) {
            Icon(
                imageVector = if (mirrorRunning) Icons.Default.Stop else Icons.Default.PlayArrow,
                contentDescription = null,
                tint = if (buttonEnabled) QadbColors.onPrimary else MirrorColors.DisabledText,
                modifier = Modifier.size(UiTokens.IconSmall)
            )
            Spacer(Modifier.width(UiTokens.SpaceSmall))
            Text(
                text = when {
                    mirrorRunning -> tr("device_mirror.stop_mirror")
                    hasDevice -> tr("device_mirror.open_mirror")
                    else -> tr("device_mirror.select_device")
                },
                color = if (buttonEnabled) QadbColors.onPrimary else MirrorColors.DisabledText,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                fontSize = UiTokens.TextBody
            )
        }
    }
}

@Composable
private fun StatusLine(
    label: String,
    value: String,
    statusColor: Color = Color.Unspecified,
    withStatusDot: Boolean = false,
    ellipsize: Boolean = false
) {
    var MirrorColors = mirrorColors()
    val resolvedStatusColor = if (statusColor == Color.Unspecified) MirrorColors.PrimaryText else statusColor
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MirrorColors.SecondaryText,
            fontSize = UiTokens.TextCaption
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall)
        ) {
            if (withStatusDot) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(resolvedStatusColor, RoundedCornerShape(UiTokens.BadgeRadius))
                )
            }
            if (ellipsize) {
                DeviceValueText(value = value, color = resolvedStatusColor)
            } else {
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyMedium,
                    color = resolvedStatusColor,
                    fontWeight = FontWeight.Medium,
                    fontSize = UiTokens.TextBody
                )
            }
        }
    }
}

@Composable
private fun Section(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    var MirrorColors = mirrorColors()
    Column(verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceMedium)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MirrorColors.PrimaryText,
            fontWeight = FontWeight.SemiBold,
            fontSize = UiTokens.TextAction
        )
        content()
    }
}

@Composable
internal fun MirrorProfileSegmentedControl(
    selectedProfile: MirrorLaunchProfile,
    onSelectProfile: (MirrorLaunchProfile) -> Unit,
    modifier: Modifier = Modifier
) {
    val profiles = listOf(
        MirrorLaunchProfile.SMOOTH to tr("device_mirror.smooth"),
        MirrorLaunchProfile.CLEAR to tr("device_mirror.clear"),
        MirrorLaunchProfile.LOW_LATENCY to tr("device_mirror.low_latency"),
        MirrorLaunchProfile.CUSTOM to tr("device_mirror.custom_2")
    )
    Row(
        modifier = modifier
            .height(38.dp)
            .clip(RoundedCornerShape(UiTokens.RadiusMedium))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(3.dp)
    ) {
        profiles.forEach { (profile, label) ->
            MirrorSegmentItem(
                modifier = Modifier.weight(1f),
                label = label,
                selected = selectedProfile == profile,
                onClick = { onSelectProfile(profile) }
            )
        }
    }
}

@Composable
private fun MirrorSegmentItem(
    modifier: Modifier,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    var MirrorColors = mirrorColors()
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val background by animateColorAsState(
        targetValue = when {
            selected -> MaterialTheme.colorScheme.surface
            hovered -> MaterialTheme.colorScheme.surface.copy(alpha = 0.55f)
            else -> Color.Transparent
        },
        animationSpec = tween(UiTokens.HoverDurationMillis),
        label = "segmentBg"
    )
    val contentColor = if (selected) MirrorColors.Primary else MirrorColors.SecondaryText
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(UiTokens.RadiusSmall))
            .then(if (selected) Modifier.shadow(1.dp, RoundedCornerShape(UiTokens.RadiusSmall)) else Modifier)
            .background(background)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            fontSize = UiTokens.TextBody,
            color = contentColor,
            maxLines = 1
        )
    }
}

@Composable
internal fun CustomAdvancedParameters(
    maxSize: Int?,
    maxFps: Int?,
    bitRate: String,
    maxSizeOptions: List<IntOption>,
    maxFpsOptions: List<IntOption>,
    bitRateOptions: List<StringOption>,
    onMaxSizeSelected: (Int?) -> Unit,
    onMaxFpsSelected: (Int?) -> Unit,
    onBitRateSelected: (String) -> Unit
) {
    val shape = RoundedCornerShape(UiTokens.RadiusMedium)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(ControlVisualTokens.Soft.copy(alpha = 0.4f))
            .border(1.dp, ControlVisualTokens.Border, shape)
            .padding(UiTokens.SpaceMedium),
        verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceMedium)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = IconParkIcons.Setting,
                contentDescription = null,
                tint = ControlVisualTokens.Primary,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = tr("device_mirror.advanced_resolution_bitrate_tuning"),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = ControlVisualTokens.Text
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceMedium)
        ) {
            IntSelectField(
                modifier = Modifier.weight(1f),
                label = tr("device_mirror.max_resolution"),
                value = maxSize,
                options = maxSizeOptions,
                onSelected = onMaxSizeSelected
            )
            IntSelectField(
                modifier = Modifier.weight(1f),
                label = tr("device_mirror.max_fps"),
                value = maxFps,
                options = maxFpsOptions,
                onSelected = onMaxFpsSelected
            )
            StringSelectField(
                modifier = Modifier.weight(1f),
                label = tr("device_mirror.video_bitrate"),
                value = bitRate,
                options = bitRateOptions,
                onSelected = onBitRateSelected
            )
        }

        Text(
            text = tr("device_mirror.recommended_1280_60fps_8m_provides_the_ideal"),
            color = ControlVisualTokens.Muted,
            style = MaterialTheme.typography.bodySmall,
            fontSize = 11.sp
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun RuntimeControls(
    selectedDevice: String?,
    enabled: Boolean,
    viewModel: DeviceMirrorViewModel
) {
    if (!enabled) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 40.dp)
                .background(ControlVisualTokens.Soft.copy(alpha = 0.5f), RoundedCornerShape(UiTokens.RadiusMedium))
                .border(1.dp, ControlVisualTokens.Border, RoundedCornerShape(UiTokens.RadiusMedium))
                .padding(horizontal = UiTokens.SpaceMedium, vertical = UiTokens.SpaceSmall),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall)
        ) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = null,
                tint = ControlVisualTokens.Tertiary,
                modifier = Modifier.size(UiTokens.IconSmall)
            )
            Text(
                text = tr("device_mirror.connect_a_device_and_start_mirroring_to"),
                color = ControlVisualTokens.Muted,
                style = MaterialTheme.typography.bodySmall,
                fontSize = 12.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall)
        ) {
            MirrorControlButton(modifier = Modifier.weight(1f), icon = Icons.AutoMirrored.Filled.ArrowBack, label = tr("device_mirror.back"), enabled = enabled) {
                viewModel.sendKeyEvent(selectedDevice, MirrorKeyCode.BACK)
            }
            MirrorControlButton(modifier = Modifier.weight(1f), icon = IconParkIcons.Home, label = tr("device_mirror.home"), enabled = enabled) {
                viewModel.sendKeyEvent(selectedDevice, MirrorKeyCode.HOME)
            }
            MirrorControlButton(modifier = Modifier.weight(1f), icon = Icons.Default.ViewAgenda, label = tr("device_mirror.recent"), enabled = enabled) {
                viewModel.sendKeyEvent(selectedDevice, MirrorKeyCode.RECENT)
            }
            MirrorControlButton(modifier = Modifier.weight(1f), icon = Icons.Default.PowerSettingsNew, label = tr("device_mirror.power"), enabled = enabled) {
                viewModel.sendKeyEvent(selectedDevice, MirrorKeyCode.POWER)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall)
        ) {
            MirrorControlButton(modifier = Modifier.weight(1f), icon = Icons.AutoMirrored.Filled.VolumeDown, label = tr("device_mirror.vol"), enabled = enabled) {
                viewModel.sendKeyEvent(selectedDevice, MirrorKeyCode.VOLUME_DOWN)
            }
            MirrorControlButton(modifier = Modifier.weight(1f), icon = Icons.AutoMirrored.Filled.VolumeUp, label = tr("device_mirror.vol_2"), enabled = enabled) {
                viewModel.sendKeyEvent(selectedDevice, MirrorKeyCode.VOLUME_UP)
            }
            MirrorControlButton(modifier = Modifier.weight(1f), icon = IconParkIcons.Camera, label = tr("device_mirror.screenshot"), enabled = enabled) {
                viewModel.takeScreenSnapshot(selectedDevice)
            }
            MirrorControlButton(modifier = Modifier.weight(1f), icon = Icons.Default.ScreenRotation, label = tr("device_mirror.rotate"), enabled = enabled) {
                viewModel.rotateScreen(selectedDevice)
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MirrorControlButton(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    TooltipArea(
        tooltip = {
            Surface(
                color = ControlVisualTokens.Surface,
                shape = RoundedCornerShape(UiTokens.RadiusMedium),
                border = androidx.compose.foundation.BorderStroke(1.dp, ControlVisualTokens.Border)
            ) {
                Text(
                    text = label,
                    modifier = Modifier.padding(horizontal = UiTokens.SpaceSmall, vertical = UiTokens.SpaceSmall),
                    style = MaterialTheme.typography.bodySmall,
                    color = ControlVisualTokens.Text,
                    fontSize = 11.5.sp
                )
            }
        }
    ) {
        IconButton(
            onClick = onClick,
            enabled = enabled,
            modifier = modifier
                .heightIn(min = 36.dp)
                .border(1.dp, ControlVisualTokens.Border, RoundedCornerShape(UiTokens.RadiusMedium))
                .background(
                    color = if (enabled) ControlVisualTokens.Surface else ControlVisualTokens.Soft,
                    shape = RoundedCornerShape(UiTokens.RadiusMedium)
                )
        ) {
            Icon(
                icon,
                contentDescription = label,
                modifier = Modifier.size(17.dp),
                tint = if (enabled) ControlVisualTokens.Text else ControlVisualTokens.Tertiary
            )
        }
    }
}

internal data class MirrorSwitchItemData(
    val title: String,
    val description: String? = null,
    val checked: Boolean,
    val onCheckedChange: (Boolean) -> Unit
)

@Composable
internal fun MirrorSwitchPairRow(
    title: String,
    checked: Boolean,
    description: String? = null,
    second: MirrorSwitchItemData? = null,
    onCheckedChange: (Boolean) -> Unit
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 44.dp),
            horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceMedium),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MirrorSwitchCell(
                modifier = Modifier.weight(1f),
                title = title,
                description = description,
                checked = checked,
                onCheckedChange = onCheckedChange
            )
            if (second != null) {
                MirrorSwitchCell(
                    modifier = Modifier.weight(1f),
                    title = second.title,
                    description = second.description,
                    checked = second.checked,
                    onCheckedChange = second.onCheckedChange
                )
            } else {
                Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
internal fun MirrorSwitchCell(
    modifier: Modifier,
    title: String,
    description: String?,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val shape = RoundedCornerShape(UiTokens.RadiusMedium)
    val background by animateColorAsState(
        targetValue = if (hovered) ControlVisualTokens.Soft.copy(alpha = 0.8f) else ControlVisualTokens.Soft.copy(alpha = 0.35f),
        animationSpec = tween(UiTokens.HoverDurationMillis),
        label = "switchRowBg"
    )
    Row(
        modifier = modifier
            .clip(shape)
            .background(background)
            .border(
                1.dp,
                if (hovered) ControlVisualTokens.Primary.copy(alpha = 0.35f) else ControlVisualTokens.Border,
                shape
            )
            .clickable(interactionSource = interactionSource, indication = null) { onCheckedChange(!checked) }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f).padding(end = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = ControlVisualTokens.Text,
                fontWeight = FontWeight.Medium,
                fontSize = 12.5.sp
            )
            if (!description.isNullOrBlank()) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = ControlVisualTokens.Muted,
                    fontSize = 11.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
internal fun IntSelectField(
    label: String,
    value: Int?,
    options: List<IntOption>,
    modifier: Modifier = Modifier,
    onSelected: (Int?) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        FieldLabel(label)
        Box {
            SelectFieldTrigger(
                text = options.find { it.value == value }?.label ?: tr("device_mirror.no_limit"),
                expanded = expanded,
                onClick = { expanded = true }
            )
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option.label, fontSize = 12.sp) },
                        onClick = {
                            expanded = false
                            onSelected(option.value)
                        }
                    )
                }
            }
        }
    }
}

@Composable
internal fun StringSelectField(
    label: String,
    value: String,
    options: List<StringOption>,
    modifier: Modifier = Modifier,
    onSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        FieldLabel(label)
        Box {
            SelectFieldTrigger(
                text = options.find { it.value == value }?.label ?: value,
                expanded = expanded,
                onClick = { expanded = true }
            )
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option.label, fontSize = 12.sp) },
                        onClick = {
                            expanded = false
                            onSelected(option.value)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SelectFieldTrigger(
    text: String,
    expanded: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val borderColor by animateColorAsState(
        targetValue = when {
            expanded -> ControlVisualTokens.Primary
            hovered -> ControlVisualTokens.Primary.copy(alpha = 0.45f)
            else -> ControlVisualTokens.Border
        },
        animationSpec = tween(UiTokens.HoverDurationMillis),
        label = "selectBorder"
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(34.dp)
            .clip(RoundedCornerShape(UiTokens.RadiusMedium))
            .background(ControlVisualTokens.Surface)
            .border(1.dp, borderColor, RoundedCornerShape(UiTokens.RadiusMedium))
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(horizontal = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
            fontSize = 12.sp,
            color = ControlVisualTokens.Text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Icon(
            imageVector = CompatIconVectors.KeyboardArrowDown,
            contentDescription = null,
            modifier = Modifier.size(UiTokens.IconSmall),
            tint = ControlVisualTokens.Muted
        )
    }
}

@Composable
internal fun FieldLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = ControlVisualTokens.Muted,
        fontSize = 11.5.sp,
        fontWeight = FontWeight.Medium
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DeviceValueText(
    value: String,
    color: Color,
    style: TextStyle = MaterialTheme.typography.bodyMedium
) {
    var MirrorColors = mirrorColors()
    TooltipArea(
        tooltip = {
            Surface(
                color = MirrorColors.ContentBackground,
                shape = RoundedCornerShape(UiTokens.RadiusMedium),
                border = androidx.compose.foundation.BorderStroke(1.dp, MirrorColors.Divider)
            ) {
                Text(
                    text = value,
                    modifier = Modifier.padding(horizontal = UiTokens.SpaceSmall, vertical = UiTokens.SpaceSmall),
                    style = MaterialTheme.typography.bodySmall,
                    color = MirrorColors.PrimaryText,
                    fontSize = UiTokens.TextCaption
                )
            }
        }
    ) {
        Text(
            text = value,
            color = color,
            style = style,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            fontWeight = FontWeight.Medium,
            fontSize = UiTokens.TextBody,
            modifier = Modifier.width(220.dp)
        )
    }
}

@Composable
internal fun resolveMessageText(message: MsgContent?): String? {
    if (message == null) return null
    return when (message) {
        is MsgContent.Resource -> stringResource(message.stringResource, *message.args.toTypedArray())
        is MsgContent.Text -> message.text
    }
}

private fun resolveConnectionType(deviceId: String?): String {
    if (deviceId.isNullOrBlank()) return "--"
    return if (isWirelessAdbConnection(deviceId)) "Wi‑Fi" else "USB"
}

private fun resolveConnectionStateLabel(state: String): String {
    return when (state.lowercase()) {
        "device" -> tr("device_mirror.device")
        "offline" -> tr("device_mirror.offline")
        "unauthorized" -> tr("device_mirror.unauthorized")
        "not_found" -> tr("device_mirror.not_found")
        "disconnected" -> tr("device_mirror.disconnected_2")
        "unknown" -> tr("device_mirror.unknown")
        else -> state
    }
}

internal fun profileHint(profile: MirrorLaunchProfile): String {
    return when (profile) {
        MirrorLaunchProfile.SMOOTH -> tr("device_mirror.smooth_1280_60_8m")
        MirrorLaunchProfile.CLEAR -> tr("device_mirror.clear_1920_60_16m")
        MirrorLaunchProfile.LOW_LATENCY -> tr("device_mirror.low_latency_1280_60_4m")
        MirrorLaunchProfile.CUSTOM -> tr("device_mirror.custom_configure_resolution_fps_and_bitrate_manually")
    }
}

@Composable
private fun rememberRuntimeText(mirrorRunning: Boolean, startedAtMillis: Long?): String {
    var seconds by remember(mirrorRunning, startedAtMillis) { mutableIntStateOf(0) }

    LaunchedEffect(mirrorRunning, startedAtMillis) {
        if (!mirrorRunning || startedAtMillis == null) {
            seconds = 0
            return@LaunchedEffect
        }
        while (true) {
            seconds = ((System.currentTimeMillis() - startedAtMillis) / 1000L).toInt().coerceAtLeast(0)
            delay(1000)
        }
    }

    val hour = seconds / 3600
    val minute = (seconds % 3600) / 60
    val second = seconds % 60
    return "%02d:%02d:%02d".format(hour, minute, second)
}

@Composable
internal fun MirrorToast(
    visible: Boolean,
    message: MsgContent?
) {
    var MirrorColors = mirrorColors()
    if (!visible || message == null) return
    val text = resolveMessageText(message) ?: return

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
        Surface(
            shape = RoundedCornerShape(UiTokens.RadiusMedium),
            color = MaterialTheme.colorScheme.inverseSurface,
            shadowElevation = 0.dp,
            border = androidx.compose.foundation.BorderStroke(1.dp, MirrorColors.Divider),
            modifier = Modifier.padding(bottom = UiTokens.SpaceXXLarge)
        ) {
            Text(
                text = text,
                modifier = Modifier.padding(horizontal = UiTokens.SpaceLarge, vertical = UiTokens.SpaceSmall),
                color = MaterialTheme.colorScheme.inverseOnSurface,
                style = MaterialTheme.typography.bodyMedium,
                fontSize = UiTokens.TextBody
            )
        }
    }
}
