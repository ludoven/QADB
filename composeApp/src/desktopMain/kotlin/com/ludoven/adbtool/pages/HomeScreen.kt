package com.ludoven.adbtool.pages

import com.ludoven.adbtool.ui.mac.*
import com.ludoven.adbtool.QadbColors
import com.ludoven.adbtool.UiTokens
import com.ludoven.adbtool.entity.MsgContent
import com.ludoven.adbtool.entity.DeviceCenterInfoData
import com.ludoven.adbtool.widget.FeedbackToast
import com.ludoven.adbtool.util.tr

import adbtool_desktop.composeapp.generated.resources.Res
import adbtool_desktop.composeapp.generated.resources.*
import adbtool_desktop.composeapp.generated.resources.battery_level
import adbtool_desktop.composeapp.generated.resources.connected
import adbtool_desktop.composeapp.generated.resources.connection_type
import adbtool_desktop.composeapp.generated.resources.cpu_usage
import adbtool_desktop.composeapp.generated.resources.device_info
import adbtool_desktop.composeapp.generated.resources.android_version
import adbtool_desktop.composeapp.generated.resources.build_fingerprint
import adbtool_desktop.composeapp.generated.resources.device_model
import adbtool_desktop.composeapp.generated.resources.disconnected
import adbtool_desktop.composeapp.generated.resources.disconnect
import adbtool_desktop.composeapp.generated.resources.font_scale
import adbtool_desktop.composeapp.generated.resources.ip_address
import adbtool_desktop.composeapp.generated.resources.key_screenshot_short
import adbtool_desktop.composeapp.generated.resources.kernel_version
import adbtool_desktop.composeapp.generated.resources.last_refresh
import adbtool_desktop.composeapp.generated.resources.mac_address
import adbtool_desktop.composeapp.generated.resources.manufacturer
import adbtool_desktop.composeapp.generated.resources.memory_usage
import adbtool_desktop.composeapp.generated.resources.no_device
import adbtool_desktop.composeapp.generated.resources.no_device_available
import adbtool_desktop.composeapp.generated.resources.offline
import adbtool_desktop.composeapp.generated.resources.online
import adbtool_desktop.composeapp.generated.resources.quick_actions
import adbtool_desktop.composeapp.generated.resources.refresh
import adbtool_desktop.composeapp.generated.resources.port
import adbtool_desktop.composeapp.generated.resources.rom_version
import adbtool_desktop.composeapp.generated.resources.screen_resolution
import adbtool_desktop.composeapp.generated.resources.storage_usage
import adbtool_desktop.composeapp.generated.resources.updated_ago
import adbtool_desktop.composeapp.generated.resources.latency
import adbtool_desktop.composeapp.generated.resources.usb_connection
import adbtool_desktop.composeapp.generated.resources.wireless_connection
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.VerticalScrollbar
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.rememberScrollbarAdapter
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Android
import com.ludoven.adbtool.ui.mac.CircularProgressIndicator
import com.ludoven.adbtool.ui.mac.DropdownMenu
import com.ludoven.adbtool.ui.mac.DropdownMenuItem
import com.ludoven.adbtool.ui.mac.ExperimentalMaterial3Api
import com.ludoven.adbtool.ui.mac.Icon
import com.ludoven.adbtool.ui.mac.MaterialTheme
import com.ludoven.adbtool.ui.mac.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ludoven.adbtool.entity.DeviceInfoData
import com.ludoven.adbtool.ui.icons.IconParkIcons
import com.ludoven.adbtool.util.AdbTool
import com.ludoven.adbtool.util.CommandHistoryRecord
import com.ludoven.adbtool.util.CommandHistoryStore
import com.ludoven.adbtool.util.CommandHistoryTask
import com.ludoven.adbtool.util.isWirelessAdbConnection
import com.ludoven.adbtool.util.tr
import com.ludoven.adbtool.viewmodel.DevicesViewModel
import com.ludoven.adbtool.widget.ConnectionStatusBadge
import java.time.Duration
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.stringResource

internal fun homeDeviceConnected(selectedDevice: String?): Boolean =
    !selectedDevice.isNullOrBlank()

private object HomeVisualTokens {
    val AndroidGreen = Color(0xFF3DDC84)
    val Primary: Color @Composable get() = QadbColors.primary
    val Text: Color @Composable get() = QadbColors.textPrimary
    val Muted: Color @Composable get() = QadbColors.textSecondary
    val Border: Color @Composable get() = QadbColors.border
    val Soft: Color @Composable get() = QadbColors.surfaceVariant
    val Divider: Color @Composable get() = QadbColors.divider
    val Success: Color @Composable get() = QadbColors.success
    val Warning: Color @Composable get() = QadbColors.warning
    val Danger: Color @Composable get() = QadbColors.danger
    val Purple: Color @Composable get() = QadbColors.purple
    val Teal: Color @Composable get() = QadbColors.teal
    val Cyan: Color @Composable get() = QadbColors.cyan
}

@Composable
private fun Modifier.homeNoRippleClickable(
    enabled: Boolean = true,
    onClick: () -> Unit
): Modifier = clickable(
    enabled = enabled,
    interactionSource = remember { MutableInteractionSource() },
    indication = null,
    onClick = onClick
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: DevicesViewModel,
    onScreenshot: () -> Unit = {},
    onScreenRecord: () -> Unit = {},
    onInstallApk: () -> Unit = {},
    onMirrorDevice: () -> Unit = {},
    onOpenShell: () -> Unit = {},
    onOpenLogcat: () -> Unit = {},
    onOpenFileManager: () -> Unit = {},
    onOpenAppManager: () -> Unit = {},
    onOpenDiagnostics: () -> Unit = {},
    onOpenWirelessConnection: () -> Unit = {},
    onOpenAppDetails: (String) -> Unit = {}
) {
    val devices by viewModel.devices.collectAsState()
    val deviceDisplayNames by viewModel.deviceDisplayNames.collectAsState()
    val selectedDevice by viewModel.selectedDevice.collectAsState()
    val deviceInfo by viewModel.deviceInfo.collectAsState()
    val centerInfo by viewModel.centerInfo.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val lastRefreshTime by viewModel.lastRefreshTime.collectAsState()
    val showDialog by viewModel.showDialog.collectAsState()
    val dialogMessage by viewModel.dialogMessage.collectAsState()
    val toastMessage by viewModel.feedbackToastMessage.collectAsState()

    var showDropdown by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()
    var foregroundApp by remember { mutableStateOf<HomeForegroundAppModel?>(null) }
    var foregroundError by remember { mutableStateOf<String?>(null) }
    var isForegroundLoading by remember { mutableStateOf(false) }
    val commandHistory by CommandHistoryStore.records.collectAsState()

    if (showDialog) {
        dialogMessage?.let { message ->
            TipDialog(
                dialogText = when (message) {
                    is MsgContent.Resource -> stringResource(message.stringResource, *message.args.toTypedArray())
                    is MsgContent.Text -> message.text
                }
            ) { viewModel.dismissTipDialog() }
        }
    }
    FeedbackToast(toastMessage)

    LaunchedEffect(Unit) {
        if (devices.isEmpty()) {
            viewModel.refreshDevices()
        }
    }

    val isConnected = homeDeviceConnected(selectedDevice)
    val wirelessConnection = isWirelessAdbConnection(selectedDevice, deviceInfo?.ipAddress)
    val connectionType = stringResource(
        if (wirelessConnection) Res.string.wireless_connection else Res.string.usb_connection
    )
    val connectionStatus = stringResource(
        if (isConnected) Res.string.online else Res.string.offline
    )
    val noConnectedDeviceMessage = tr("home.no_connected_device")
    val foregroundUnavailableMessage = tr("home.current_app_not_found")

    suspend fun loadForegroundAppForDevice(deviceId: String) {
        isForegroundLoading = true
        foregroundError = null
        val result = withContext(Dispatchers.IO) {
            AdbTool.execShellAsync("dumpsys window | grep mCurrentFocus", deviceId)
        }
        if (result.success) {
            val parsedApp = parseForegroundAppFocus(result.output)
            foregroundApp = parsedApp
            foregroundError = if (parsedApp == null) foregroundUnavailableMessage else null
        } else {
            foregroundApp = null
            foregroundError = result.errorMessage ?: result.output.ifBlank { foregroundUnavailableMessage }
        }
        isForegroundLoading = false
    }

    fun refreshForegroundApp() {
        val deviceId = selectedDevice
        if (deviceId.isNullOrBlank()) {
            foregroundApp = null
            foregroundError = noConnectedDeviceMessage
            return
        }
        coroutineScope.launch {
            loadForegroundAppForDevice(deviceId)
        }
    }

    LaunchedEffect(selectedDevice) {
        val deviceId = selectedDevice
        if (deviceId.isNullOrBlank()) {
            foregroundApp = null
            foregroundError = null
        } else {
            loadForegroundAppForDevice(deviceId)
        }
    }

    val batterySupporting = centerInfo?.batteryStatus?.let { stringResource(it.stringResource) }.orEmpty()
    val batteryValue = buildInlineMetricValue(
        primary = centerInfo?.batteryLevel.orDash(),
        suffix = batterySupporting
    )
    val batteryProgress = parsePercentProgress(centerInfo?.batteryLevel)
    val batteryAccent = if ((batteryProgress ?: 1f) <= 0.2f) HomeVisualTokens.Warning else HomeVisualTokens.Success
    val headerBatteryInfo = centerInfo?.batteryLevel.orDash()
    val selectedDeviceLabel = selectedDevice
        ?.let { formatPrimaryDeviceName(deviceInfo?.deviceModel, deviceDisplayNames[it], it) }
        ?: stringResource(Res.string.no_device)
    val androidHeadline = formatAndroidVersionWithApi(deviceInfo?.androidVersion, deviceInfo?.sdkVersion)
    val relativeUpdated = formatRelativeRefresh(lastRefreshTime)
    val trackedOpenShell = onOpenShell
    val trackedInstallApk = onInstallApk
    val trackedScreenshot = onScreenshot
    val trackedScreenRecord = onScreenRecord
    val trackedMirrorDevice = onMirrorDevice
    val trackedOpenLogcat = onOpenLogcat
    val trackedOpenFileManager = onOpenFileManager
    val trackedOpenAppManager = onOpenAppManager
    val trackedOpenDiagnostics = onOpenDiagnostics
    val statusCards = listOf(
        HomeStatusCardModel(
            title = stringResource(Res.string.cpu_usage),
            value = centerInfo?.cpuUsage.orDash(),
            supporting = tr("home.current_cpu_usage"),
            icon = IconParkIcons.Cpu,
            accentColor = HomeVisualTokens.Purple,
            progress = parsePercentProgress(centerInfo?.cpuUsage),
            chartStyle = HomeStatusChartStyle.SPARKLINE
        ),
        HomeStatusCardModel(
            title = stringResource(Res.string.storage_usage),
            value = centerInfo?.storageUsage.orDash("-- / --"),
            supporting = formatStorageSupporting(centerInfo?.storageUsage),
            icon = IconParkIcons.HardDisk,
            accentColor = HomeVisualTokens.Teal,
            progress = parseStorageProgress(centerInfo?.storageUsage)
        ),
        HomeStatusCardModel(
            title = stringResource(Res.string.memory_usage),
            value = centerInfo?.memoryUsage.orDash(),
            supporting = formatMemorySupporting(centerInfo?.memoryUsage),
            icon = IconParkIcons.StorageCard,
            accentColor = HomeVisualTokens.Cyan,
            progress = parsePercentProgress(centerInfo?.memoryUsage),
            chartStyle = HomeStatusChartStyle.SPARKLINE
        ),
        HomeStatusCardModel(
            title = stringResource(Res.string.battery_status),
            value = centerInfo?.batteryLevel.orDash(),
            supporting = batterySupporting.ifBlank { tr("home.status_not_collected") },
            icon = IconParkIcons.BatteryFull,
            accentColor = batteryAccent,
            progress = batteryProgress,
            chartStyle = HomeStatusChartStyle.LINEAR
        )
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        val compactLayout = maxWidth < 760.dp
        val mediumLayout = maxWidth < 1080.dp
        val spacing = when {
            compactLayout -> 12.dp
            mediumLayout -> 10.dp
            else -> 16.dp
        }
        val horizontalPadding = when {
            compactLayout -> 14.dp
            mediumLayout -> 26.dp
            else -> 28.dp
        }
        val verticalPadding = if (mediumLayout) 12.dp else 18.dp
        val topPadding = if (compactLayout) UiTokens.SpaceXSmall else 10.dp
        val scrollBarEndPadding = 0.dp
        val scrollContentEndPadding = when {
            compactLayout -> 22.dp
            mediumLayout -> 0.dp
            else -> 18.dp
        }

        if (!isConnected) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val availableHeight = maxHeight
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(
                            start = horizontalPadding,
                            end = horizontalPadding + scrollContentEndPadding,
                            top = topPadding,
                            bottom = verticalPadding
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = (availableHeight - topPadding - verticalPadding).coerceAtLeast(0.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        EmptyDeviceStatePanel(
                            compactLayout = compactLayout,
                            relativeUpdated = relativeUpdated,
                            isLoading = isLoading,
                            onOpenWirelessConnection = onOpenWirelessConnection,
                            onRefresh = { viewModel.refreshDevices() },
                            modifier = Modifier.widthIn(max = 980.dp).fillMaxWidth()
                        )
                    }
                }

                if (scrollState.maxValue > 0) {
                    VerticalScrollbar(
                        adapter = rememberScrollbarAdapter(scrollState),
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = scrollBarEndPadding, top = UiTokens.SpaceSmall, bottom = UiTokens.SpaceSmall)
                            .width(8.dp)
                            .fillMaxHeight()
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = horizontalPadding)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(
                                start = 0.dp,
                                end = horizontalPadding + scrollContentEndPadding
                            )
                            .padding(top = topPadding, bottom = spacing)
                            .verticalScroll(scrollState),
                        verticalArrangement = Arrangement.spacedBy(spacing)
                    ) {
                    HomeTopCommandPanel(
                        compactLayout = compactLayout,
                        denseLayout = mediumLayout,
                        deviceName = selectedDeviceLabel,
                        androidVersion = androidHeadline,
                        connectionType = connectionType,
                        batteryInfo = headerBatteryInfo,
                        isConnected = true,
                        isLoading = isLoading,
                        devices = devices,
                        deviceDisplayNames = deviceDisplayNames,
                        selectorExpanded = showDropdown,
                        onSelectorExpandedChange = { showDropdown = it },
                        onDeviceSelected = { viewModel.selectDevice(it) },
                        onRefresh = { viewModel.refreshDevices() },
                        onDisconnect = { viewModel.disconnectSelectedDevice() }
                    )

                    HomeStatusCardsSection(
                        cards = statusCards,
                        compactLayout = compactLayout,
                        denseLayout = mediumLayout
                    )

                    if (compactLayout) {
                        Column(verticalArrangement = Arrangement.spacedBy(spacing)) {
	                            HomeQuickActionsSection(
	                                modifier = Modifier.fillMaxWidth(),
	                                compactLayout = true,
	                                onInstallApk = trackedInstallApk,
	                                onScreenshot = trackedScreenshot,
	                                onScreenRecord = trackedScreenRecord,
	                                onOpenFileManager = trackedOpenFileManager,
	                                onOpenAppManager = trackedOpenAppManager,
	                                onMirrorDevice = trackedMirrorDevice,
	                            )
                            HomeDeviceInfoSummarySection(
                                compactLayout = true,
                                deviceInfo = deviceInfo,
                                centerInfo = centerInfo,
                                selectedDevice = selectedDevice,
                                connectionType = connectionType,
                                ipAddress = deviceInfo?.ipAddress.orDash(),
                                port = extractPort(selectedDevice, deviceInfo?.ipAddress),
                                relativeUpdated = relativeUpdated
                            )
                            HomeForegroundAppSection(
                                compactLayout = true,
                                foregroundApp = foregroundApp,
                                isLoading = isForegroundLoading,
                                errorMessage = foregroundError,
                                onRefresh = { refreshForegroundApp() },
                                onOpenDetails = onOpenAppDetails,
                                onScreenshot = trackedScreenshot
                            )
                            HomeCommandHistorySection(history = commandHistory)
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(spacing)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(if (mediumLayout) 20.dp else 16.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(
                                    modifier = Modifier.weight(if (mediumLayout) 1.66f else 1.55f),
                                    verticalArrangement = Arrangement.spacedBy(if (mediumLayout) 16.dp else spacing)
                                ) {
                                    HomeQuickActionsSection(
                                        modifier = Modifier.fillMaxWidth(),
                                        compactLayout = mediumLayout,
                                        onInstallApk = trackedInstallApk,
                                        onScreenshot = trackedScreenshot,
                                        onScreenRecord = trackedScreenRecord,
                                        onOpenFileManager = trackedOpenFileManager,
                                        onOpenAppManager = trackedOpenAppManager,
                                        onMirrorDevice = trackedMirrorDevice,
                                    )
                                    HomeForegroundAppSection(
                                        modifier = Modifier.fillMaxWidth(),
                                        compactLayout = mediumLayout,
                                        foregroundApp = foregroundApp,
                                        isLoading = isForegroundLoading,
                                        errorMessage = foregroundError,
                                        onRefresh = { refreshForegroundApp() },
                                        onOpenDetails = onOpenAppDetails,
                                        onScreenshot = trackedScreenshot
                                    )
                                    HomeCommandHistorySection(history = commandHistory)
                                }
                                HomeDeviceInfoSummarySection(
                                    modifier = Modifier
                                        .weight(if (mediumLayout) 0.84f else 0.9f)
                                        .offset(y = if (mediumLayout) (-8).dp else 0.dp),
                                    compactLayout = mediumLayout,
                                    deviceInfo = deviceInfo,
                                    centerInfo = centerInfo,
                                    selectedDevice = selectedDevice,
                                    connectionType = connectionType,
                                    ipAddress = deviceInfo?.ipAddress.orDash(),
                                    port = extractPort(selectedDevice, deviceInfo?.ipAddress),
                                    relativeUpdated = relativeUpdated
                                )
                            }
                        }
                    }
                }

                    if (scrollState.maxValue > 0) {
                        VerticalScrollbar(
                            adapter = rememberScrollbarAdapter(scrollState),
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .padding(end = scrollBarEndPadding, top = UiTokens.SpaceSmall, bottom = UiTokens.SpaceSmall)
                                .width(8.dp)
                                .fillMaxHeight()
                        )
                    }
                }

            }
        }
    }
}

@Composable
private fun EmptyDeviceStatePanel(
    compactLayout: Boolean,
    relativeUpdated: String,
    isLoading: Boolean,
    onOpenWirelessConnection: () -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(if (compactLayout) 16.dp else 20.dp)
    ) {
        // 1. Primary hero visual and three-step onboarding card.
        EmptyDeviceMainCard(
            compactLayout = compactLayout,
            relativeUpdated = relativeUpdated,
            isLoading = isLoading,
            onOpenWirelessConnection = onOpenWirelessConnection,
            onRefresh = onRefresh
        )

        // 2. Quick reference cards for USB and Wi-Fi connection modes.
        EmptyDeviceConnectionModesSection(
            compactLayout = compactLayout,
            onOpenWirelessConnection = onOpenWirelessConnection
        )

        // 3. Common troubleshooting and diagnostics banner.
        EmptyDeviceTroubleshootingBanner(
            compactLayout = compactLayout,
            onRefresh = onRefresh
        )
    }
}

@Composable
private fun EmptyDeviceMainCard(
    compactLayout: Boolean,
    relativeUpdated: String,
    isLoading: Boolean,
    onOpenWirelessConnection: () -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f), shape)
            .padding(if (compactLayout) 20.dp else 32.dp)
    ) {
        if (compactLayout) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                EmptyDeviceHero(
                    compactLayout = true,
                    relativeUpdated = relativeUpdated,
                    isLoading = isLoading,
                    onOpenWirelessConnection = onOpenWirelessConnection,
                    onRefresh = onRefresh
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                )
                EmptyConnectGuidePanel(
                    modifier = Modifier.fillMaxWidth(),
                    onRefresh = onRefresh
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(36.dp)
            ) {
                EmptyDeviceHero(
                    modifier = Modifier.weight(1.05f),
                    compactLayout = false,
                    relativeUpdated = relativeUpdated,
                    isLoading = isLoading,
                    onOpenWirelessConnection = onOpenWirelessConnection,
                    onRefresh = onRefresh
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(260.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                )
                EmptyConnectGuidePanel(
                    modifier = Modifier.weight(1.15f),
                    onRefresh = onRefresh
                )
            }
        }
    }
}

@Composable
private fun EmptyDeviceHero(
    compactLayout: Boolean,
    relativeUpdated: String,
    isLoading: Boolean,
    onOpenWirelessConnection: () -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        EmptyDeviceIllustration()
        EmptyDeviceIdentity(relativeUpdated = relativeUpdated)
        EmptyDeviceActions(
            compactLayout = compactLayout,
            isLoading = isLoading,
            onOpenWirelessConnection = onOpenWirelessConnection,
            onRefresh = onRefresh
        )
    }
}

@Composable
private fun EmptyDeviceIdentity(
    relativeUpdated: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(Res.string.home_no_device_alert),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            // Modern status badge
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f))
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f), RoundedCornerShape(999.dp))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color(0xFFFF9F0A))
                    )
                    Text(
                        text = tr("home.waiting"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Text(
            text = tr("home.connect_your_android_device_via_usb_or"),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = IconParkIcons.Time,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = stringResource(Res.string.updated_ago, relativeUpdated),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                maxLines = 1
            )
        }
    }
}

/**
 * Modern layered device illustration:
 * Outer ambient halo + inner brand-tinted disc + device mobile glyph + pulsating status badge.
 */
@Composable
private fun EmptyDeviceIllustration() {
    val brand = QadbColors.primary
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Box(
        modifier = Modifier.size(88.dp),
        contentAlignment = Alignment.Center
    ) {
        // Outer ambient glow ring
        Box(
            modifier = Modifier
                .size(88.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(brand.copy(alpha = 0.06f))
                .border(1.dp, brand.copy(alpha = 0.14f), RoundedCornerShape(999.dp))
        )

        // Mid container
        Box(
            modifier = Modifier
                .size(60.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(brand.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = IconParkIcons.Phone,
                contentDescription = null,
                tint = brand,
                modifier = Modifier.size(30.dp)
            )
        }

        // Floating status chip badge (offline / waiting)
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = (-2).dp, y = (-2).dp)
                .size(22.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.5.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(999.dp)),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color(0xFFFF9F0A).copy(alpha = pulseAlpha))
            )
        }
    }
}

@Composable
private fun EmptyDeviceActions(
    compactLayout: Boolean,
    isLoading: Boolean,
    onOpenWirelessConnection: () -> Unit,
    onRefresh: () -> Unit
) {
    if (compactLayout) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall)
        ) {
            EmptyDeviceActionButton(
                text = stringResource(Res.string.wireless_open_action),
                icon = IconParkIcons.Wifi,
                primary = true,
                enabled = true,
                onClick = onOpenWirelessConnection,
                modifier = Modifier.fillMaxWidth()
            )
            EmptyDeviceActionButton(
                text = stringResource(Res.string.refresh),
                icon = IconParkIcons.Refresh,
                primary = false,
                enabled = !isLoading,
                loading = isLoading,
                onClick = onRefresh,
                modifier = Modifier.fillMaxWidth()
            )
        }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceMedium)
        ) {
            EmptyDeviceActionButton(
                text = stringResource(Res.string.wireless_open_action),
                icon = IconParkIcons.Wifi,
                primary = true,
                enabled = true,
                onClick = onOpenWirelessConnection,
                modifier = Modifier.weight(1f)
            )
            EmptyDeviceActionButton(
                text = stringResource(Res.string.refresh),
                icon = IconParkIcons.Refresh,
                primary = false,
                enabled = !isLoading,
                loading = isLoading,
                onClick = onRefresh,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

/**
 * Empty-state action button with full interaction coverage:
 * - content is centered both horizontally and vertically;
 * - hover: background tint shift + slight scale-up + elevation shadow;
 * - pressed: background deepens further;
 * - loading: spinner indicator;
 * - disabled: translucent content.
 */
@Composable
private fun EmptyDeviceActionButton(
    text: String,
    icon: ImageVector,
    primary: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    loading: Boolean = false
) {
    val shape = RoundedCornerShape(10.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    val isPressed by interactionSource.collectIsPressedAsState()
    val clickable = enabled && !loading

    val containerColor by animateColorAsState(
        targetValue = when {
            !clickable -> (if (primary) QadbColors.primary else MaterialTheme.colorScheme.surfaceVariant).copy(alpha = 0.45f)
            primary && isPressed -> Color(0xFF0039CB)
            primary && isHovered -> Color(0xFF1E53E5)
            primary -> QadbColors.primary
            isPressed -> MaterialTheme.colorScheme.surfaceVariant
            isHovered -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f)
            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        },
        animationSpec = tween(UiTokens.HoverDurationMillis)
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            !clickable -> Color.Transparent
            primary -> containerColor
            isHovered -> MaterialTheme.colorScheme.outlineVariant
            else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
        },
        animationSpec = tween(UiTokens.HoverDurationMillis)
    )

    val contentColor = if (primary) {
        Color.White
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    val iconColor = if (primary) {
        Color.White
    } else if (isHovered && clickable) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Box(
        modifier = modifier
            .height(UiTokens.InputHeight)
            .clip(shape)
            .background(containerColor)
            .border(1.dp, borderColor, shape)
            .hoverable(interactionSource)
            .pointerHoverIcon(if (clickable) PointerIcon.Hand else PointerIcon.Default)
            .clickable(
                enabled = clickable,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .alpha(if (clickable) 1f else 0.55f),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    color = if (primary) Color.White else MaterialTheme.colorScheme.primary,
                    strokeWidth = 2.dp
                )
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = text,
                    tint = iconColor,
                    modifier = Modifier.size(UiTokens.IconSmall)
                )
            }
            Spacer(modifier = Modifier.width(UiTokens.SpaceSmall))
            Text(
                text = text,
                color = contentColor,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun EmptyConnectGuidePanel(
    modifier: Modifier = Modifier,
    onRefresh: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(QadbColors.primary.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = IconParkIcons.Sparkles,
                        contentDescription = null,
                        tint = QadbColors.primary,
                        modifier = Modifier.size(14.dp)
                    )
                }
                Text(
                    text = stringResource(Res.string.home_connect_guide_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = tr("home.3_steps"),
                    style = MaterialTheme.typography.labelSmall,
                    color = QadbColors.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        EmptyConnectStep(
            index = "1",
            icon = IconParkIcons.Usb,
            title = stringResource(Res.string.home_connect_step_connect_title),
            description = stringResource(Res.string.home_connect_step_connect_desc)
        )
        EmptyConnectStep(
            index = "2",
            icon = IconParkIcons.ShieldCheck,
            title = stringResource(Res.string.home_connect_step_authorize_title),
            description = stringResource(Res.string.home_connect_step_authorize_desc)
        )
        EmptyConnectStep(
            index = "3",
            icon = IconParkIcons.CheckCircle,
            title = stringResource(Res.string.home_connect_step_refresh_title),
            description = stringResource(Res.string.home_connect_step_refresh_desc)
        )

        Spacer(modifier = Modifier.height(2.dp))
        EmptyDeviceRefreshHint(onRefresh = onRefresh)
    }
}

@Composable
private fun EmptyConnectStep(
    index: String,
    icon: ImageVector,
    title: String,
    description: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Step number container with icon
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f), RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = index,
                color = QadbColors.primary,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = title,
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = description,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun EmptyDeviceRefreshHint(
    onRefresh: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    val linkColor by animateColorAsState(
        targetValue = if (isHovered) {
            QadbColors.primary.copy(alpha = 0.85f)
        } else {
            QadbColors.primary
        },
        animationSpec = tween(UiTokens.HoverDurationMillis)
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(
                if (isHovered) QadbColors.primary.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
                RoundedCornerShape(8.dp)
            )
            .border(
                1.dp,
                if (isHovered) QadbColors.primary.copy(alpha = 0.25f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                RoundedCornerShape(8.dp)
            )
            .hoverable(interactionSource)
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onRefresh
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(Res.string.home_no_device_alert_desc),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = stringResource(Res.string.refresh),
                color = linkColor,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
            Icon(
                imageVector = IconParkIcons.Right,
                contentDescription = null,
                tint = linkColor,
                modifier = Modifier.size(12.dp)
            )
        }
    }
}

/**
 * Two side-by-side / stacked connection mode cards (USB Cable vs Wi-Fi Wireless).
 */
@Composable
private fun EmptyDeviceConnectionModesSection(
    compactLayout: Boolean,
    onOpenWirelessConnection: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (compactLayout) {
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            EmptyConnectionModeCard(
                icon = IconParkIcons.Usb,
                iconAccent = QadbColors.primary,
                title = tr("home.usb_cable_connection"),
                badge = tr("home.recommended_plug_play"),
                desc = tr("home.high_speed_data_ultra_low_latency_screen"),
                actionLabel = null,
                onAction = null,
                footerHint = tr("home.plug_play_ready_no_setup_needed"),
                modifier = Modifier.fillMaxWidth()
            )
            EmptyConnectionModeCard(
                icon = IconParkIcons.Wifi,
                iconAccent = QadbColors.teal,
                title = tr("home.wi_fi_wireless_debugging"),
                badge = tr("home.cable_free_lan"),
                desc = tr("home.debug_untethered_on_the_same_local_wi"),
                actionLabel = tr("home.setup_wireless"),
                onAction = onOpenWirelessConnection,
                footerHint = null,
                modifier = Modifier.fillMaxWidth()
            )
        }
    } else {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            EmptyConnectionModeCard(
                icon = IconParkIcons.Usb,
                iconAccent = QadbColors.primary,
                title = tr("home.usb_cable_connection"),
                badge = tr("home.recommended_plug_play"),
                desc = tr("home.high_speed_data_ultra_low_latency_screen"),
                actionLabel = null,
                onAction = null,
                footerHint = tr("home.plug_play_ready_no_setup_needed"),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
            EmptyConnectionModeCard(
                icon = IconParkIcons.Wifi,
                iconAccent = QadbColors.teal,
                title = tr("home.wi_fi_wireless_debugging"),
                badge = tr("home.cable_free_lan"),
                desc = tr("home.debug_untethered_on_the_same_local_wi"),
                actionLabel = tr("home.setup_wireless"),
                onAction = onOpenWirelessConnection,
                footerHint = null,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }
    }
}

@Composable
private fun EmptyConnectionModeCard(
    icon: ImageVector,
    iconAccent: Color,
    title: String,
    badge: String,
    desc: String,
    actionLabel: String?,
    onAction: (() -> Unit)?,
    footerHint: String?,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(14.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()

    val borderColor by animateColorAsState(
        targetValue = if (isHovered) iconAccent.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
        animationSpec = tween(UiTokens.HoverDurationMillis)
    )

    Box(
        modifier = modifier
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, borderColor, shape)
            .hoverable(interactionSource)
            .padding(18.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(iconAccent.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = iconAccent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(iconAccent.copy(alpha = 0.1f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = iconAccent,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Text(
                    text = desc,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (actionLabel != null && onAction != null) {
                    val actionInteractionSource = remember { MutableInteractionSource() }
                    val isActionHovered by actionInteractionSource.collectIsHoveredAsState()
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .hoverable(actionInteractionSource)
                            .pointerHoverIcon(PointerIcon.Hand)
                            .clickable(
                                interactionSource = actionInteractionSource,
                                indication = null,
                                onClick = onAction
                            )
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = actionLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isActionHovered) iconAccent.copy(alpha = 0.8f) else iconAccent,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                } else if (footerHint != null) {
                    Text(
                        text = footerHint,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                } else {
                    Spacer(Modifier.height(26.dp))
                }
            }
        }
    }
}

/**
 * Common troubleshooting tips banner for ADB connection.
 */
@Composable
private fun EmptyDeviceTroubleshootingBanner(
    compactLayout: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(14.dp)
    val warningTone = Color(0xFFFF9F0A)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), shape)
            .padding(18.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(warningTone.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = IconParkIcons.Bulb,
                        contentDescription = null,
                        tint = warningTone,
                        modifier = Modifier.size(15.dp)
                    )
                }
                Text(
                    text = tr("home.device_not_detected_quick_troubleshooting_tips"),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (compactLayout) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TroubleshootingItem(
                        text = tr("home.1_ensure_usb_cable_supports_data_transfer")
                    )
                    TroubleshootingItem(
                        text = tr("home.2_if_no_prompt_appears_reconnect_or")
                    )
                    TroubleshootingItem(
                        text = tr("home.3_close_other_phone_managers_or_emulators")
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    TroubleshootingItem(
                        text = tr("home.1_ensure_usb_cable_supports_data_transfer_2"),
                        modifier = Modifier.weight(1f)
                    )
                    TroubleshootingItem(
                        text = tr("home.2_if_no_prompt_appears_reconnect_or_2"),
                        modifier = Modifier.weight(1f)
                    )
                    TroubleshootingItem(
                        text = tr("home.3_close_other_assistants_emulators_to_avoid"),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun TroubleshootingItem(
    text: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .padding(top = 6.dp)
                .size(4.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeTopCommandPanel(
    compactLayout: Boolean,
    denseLayout: Boolean,
    deviceName: String,
    androidVersion: String,
    connectionType: String,
    batteryInfo: String,
    isConnected: Boolean,
    isLoading: Boolean,
    devices: List<String>,
    deviceDisplayNames: Map<String, String>,
    selectorExpanded: Boolean,
    onSelectorExpandedChange: (Boolean) -> Unit,
    onDeviceSelected: (String) -> Unit,
    onRefresh: () -> Unit,
    onDisconnect: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = if (denseLayout) 14.dp else 16.dp),
        verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceMedium)
    ) {
        if (compactLayout) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceMedium)
            ) {
                HomeHeaderDeviceIdentity(
                    compactLayout = true,
                    denseLayout = denseLayout,
                    deviceName = deviceName,
                    androidVersion = androidVersion,
                    connectionType = connectionType,
                    batteryInfo = batteryInfo,
                    isConnected = isConnected,
                    devices = devices,
                    deviceDisplayNames = deviceDisplayNames,
                    selectorExpanded = selectorExpanded,
                    onSelectorExpandedChange = onSelectorExpandedChange,
                    onDeviceSelected = onDeviceSelected,
                    modifier = Modifier.fillMaxWidth()
                )
                HomeHeaderDeviceActions(
                    isLoading = isLoading,
                    isConnected = isConnected,
                    onRefresh = onRefresh,
                    onDisconnect = onDisconnect,
                    modifier = Modifier.align(Alignment.End)
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(if (denseLayout) 16.dp else 24.dp)
            ) {
                HomeHeaderDeviceIdentity(
                    compactLayout = false,
                    denseLayout = denseLayout,
                    deviceName = deviceName,
                    androidVersion = androidVersion,
                    connectionType = connectionType,
                    batteryInfo = batteryInfo,
                    isConnected = isConnected,
                    devices = devices,
                    deviceDisplayNames = deviceDisplayNames,
                    selectorExpanded = selectorExpanded,
                    onSelectorExpandedChange = onSelectorExpandedChange,
                    onDeviceSelected = onDeviceSelected,
                    modifier = Modifier.weight(1f)
                )
                HomeHeaderDeviceActions(
                    isLoading = isLoading,
                    isConnected = isConnected,
                    onRefresh = onRefresh,
                    onDisconnect = onDisconnect
                )
            }
        }
    }
}

@Composable
private fun HomeHeaderDeviceActions(
    isLoading: Boolean,
    isConnected: Boolean,
    onRefresh: () -> Unit,
    onDisconnect: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HomeHeaderActionButton(
            icon = IconParkIcons.Refresh,
            label = stringResource(Res.string.refresh),
            tint = HomeVisualTokens.Primary,
            enabled = !isLoading,
            onClick = onRefresh
        )
        HomeHeaderActionButton(
            icon = IconParkIcons.LinkBreak,
            label = stringResource(Res.string.disconnect),
            tint = HomeVisualTokens.Danger,
            enabled = isConnected,
            onClick = onDisconnect
        )
    }
}

@Composable
private fun HomeHeaderActionButton(
    icon: ImageVector,
    label: String,
    tint: Color,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val effectiveTint = if (enabled) tint else HomeVisualTokens.Muted.copy(alpha = 0.45f)
    val shape = RoundedCornerShape(UiTokens.RadiusMedium)
    Row(
        modifier = Modifier
            .height(40.dp)
            .background(
                if (enabled) tint.copy(alpha = 0.055f) else HomeVisualTokens.Soft,
                shape
            )
            .border(1.dp, if (enabled) tint.copy(alpha = 0.28f) else HomeVisualTokens.Border, shape)
            .homeNoRippleClickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = effectiveTint,
            modifier = Modifier.size(UiTokens.IconSmall)
        )
        Text(
            text = label,
            color = effectiveTint,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun HomeHeaderDeviceIdentity(
    compactLayout: Boolean,
    denseLayout: Boolean,
    deviceName: String,
    androidVersion: String,
    connectionType: String,
    batteryInfo: String,
    isConnected: Boolean,
    devices: List<String>,
    deviceDisplayNames: Map<String, String>,
    selectorExpanded: Boolean,
    onSelectorExpandedChange: (Boolean) -> Unit,
    onDeviceSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .homeNoRippleClickable(enabled = devices.isNotEmpty()) { onSelectorExpandedChange(!selectorExpanded) },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (denseLayout) 14.dp else 16.dp)
        ) {
            OpenSourceDeviceIcon(active = isConnected, dense = denseLayout)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(if (denseLayout) 7.dp else 9.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall)
                ) {
                    Text(
                        text = deviceName,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    ConnectionStatusBadge(
                        text = stringResource(if (isConnected) Res.string.connected else Res.string.disconnected),
                        active = isConnected
                    )
                }
                val androidDisplay = when {
                    androidVersion.isBlank() || androidVersion == "--" -> androidVersion
                    androidVersion.startsWith("Android", ignoreCase = true) -> androidVersion
                    else -> "Android $androidVersion"
                }
                HomeHeaderMetaLine(
                    compactLayout = compactLayout,
                    items = listOf(
                        HomeHeaderMeta(androidDisplay, IconParkIcons.Phone),
                        HomeHeaderMeta(connectionType, IconParkIcons.Link),
                        HomeHeaderMeta(batteryInfo, IconParkIcons.BatteryFull)
                    )
                )
            }
            if (!compactLayout) {
                Icon(
                    imageVector = IconParkIcons.ArrowDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        DropdownMenu(
            expanded = selectorExpanded,
            onDismissRequest = { onSelectorExpandedChange(false) },
            modifier = Modifier.background(MaterialTheme.colorScheme.surface)
        ) {
            if (devices.isEmpty()) {
                DropdownMenuItem(
                    text = { Text(stringResource(Res.string.no_device_available)) },
                    onClick = { onSelectorExpandedChange(false) },
                    enabled = false
                )
            } else {
                devices.forEach { deviceId ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = formatDeviceDisplay(deviceId, deviceDisplayNames[deviceId]),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        onClick = {
                            onDeviceSelected(deviceId)
                            onSelectorExpandedChange(false)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeHeaderMetaLine(
    compactLayout: Boolean,
    items: List<HomeHeaderMeta>
) {
    val visibleItems = items.filter { it.text.isNotBlank() && it.text != "--" }
    if (compactLayout) {
        Column(verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceXSmall)) {
            visibleItems.chunked(2).forEach { rowItems ->
                Row(horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceMedium)) {
                    rowItems.forEach { item -> HomeHeaderMetaItem(item) }
                }
            }
        }
    } else {
        Row(
            horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceLarge),
            verticalAlignment = Alignment.CenterVertically
        ) {
            visibleItems.forEach { item -> HomeHeaderMetaItem(item) }
        }
    }
}

@Composable
private fun HomeHeaderMetaItem(item: HomeHeaderMeta) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall)
    ) {
        Icon(
            imageVector = item.icon,
            contentDescription = null,
            tint = QadbColors.textSecondary,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = item.text,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun OpenSourceDeviceIcon(active: Boolean = true, dense: Boolean = false) {
    val accent = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
    val backgroundAlpha = if (active) 0.14f else 0.08f
    val borderAlpha = if (active) 0.16f else 0.18f
    Box(
        modifier = Modifier
            .size(if (dense) 52.dp else 56.dp)
            .background(accent.copy(alpha = backgroundAlpha), RoundedCornerShape(if (dense) 10.dp else 18.dp))
            .border(1.dp, accent.copy(alpha = borderAlpha), RoundedCornerShape(if (dense) 10.dp else 18.dp)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = IconParkIcons.Phone,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(if (dense) 26.dp else 32.dp)
        )
    }
}

@Composable
private fun HomeForegroundAppSection(
    modifier: Modifier = Modifier,
    compactLayout: Boolean,
    foregroundApp: HomeForegroundAppModel?,
    isLoading: Boolean,
    errorMessage: String?,
    onRefresh: () -> Unit,
    onOpenDetails: (String) -> Unit,
    onScreenshot: () -> Unit
) {
    val detailsPackageName = foregroundApp?.packageName?.takeIf { it.isNotBlank() && it != "--" }
    HomePlainSection(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = if (compactLayout) 120.dp else 116.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (compactLayout) 14.dp else 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HomeSectionTitle(text = tr("home.current_open_app"))
                Spacer(modifier = Modifier.weight(1f))
                HomeRefreshIconButton(
                    enabled = !isLoading,
                    onClick = onRefresh
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .homeNoRippleClickable(enabled = detailsPackageName != null) {
                        detailsPackageName?.let(onOpenDetails)
                    },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(if (compactLayout) 10.dp else 12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(if (compactLayout) 48.dp else 44.dp)
                        .background(HomeVisualTokens.AndroidGreen.copy(alpha = 0.12f), RoundedCornerShape(UiTokens.RadiusMedium)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Android,
                        contentDescription = null,
                        tint = HomeVisualTokens.AndroidGreen,
                        modifier = Modifier.size(if (compactLayout) 26.dp else 24.dp)
                    )
                }

                SelectionContainer(
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceXSmall)
                    ) {
                        val title = when {
                            isLoading -> tr("home.reading_current_app")
                            foregroundApp != null -> foregroundApp.appName
                            else -> tr("home.app_information_not_loaded")
                        }
                        Text(
                            text = title,
                            color = MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (foregroundApp != null) {
                            Text(
                                text = foregroundApp.packageName,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        } else {
                            Text(
                                text = errorMessage ?: tr("home.the_current_app_is_read_once_after"),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                HomeIconActionButton(
                    text = tr("home.view_app"),
                    icon = IconParkIcons.Application,
                    enabled = detailsPackageName != null,
                    onClick = { detailsPackageName?.let(onOpenDetails) }
                )
                HomeIconActionButton(
                    text = tr("home.capture"),
                    icon = IconParkIcons.Camera,
                    enabled = !isLoading,
                    onClick = onScreenshot
                )
            }
        }
    }
}

@Composable
private fun HomeIconActionButton(
    text: String,
    icon: ImageVector,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val tint = if (enabled) HomeVisualTokens.Primary else HomeVisualTokens.Muted.copy(alpha = 0.45f)
    val shape = RoundedCornerShape(UiTokens.RadiusMedium)
    Box(
        modifier = Modifier
            .size(32.dp)
            .background(MaterialTheme.colorScheme.surface, shape)
            .border(1.dp, HomeVisualTokens.Border, shape)
            .homeNoRippleClickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = text,
            tint = tint,
            modifier = Modifier.size(17.dp)
        )
    }
}

@Composable
private fun HomeCommandHistorySection(
    history: List<CommandHistoryRecord>,
    modifier: Modifier = Modifier
) {
    HomePlainSection(
        modifier = modifier
            .fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall)
        ) {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                HomeSectionTitle(text = tr("home.command_history"))
            }
            if (history.isEmpty()) {
                Text(
                    text = tr("home.no_commands_executed_yet"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = UiTokens.SpaceSmall)
                )
            } else {
                history.take(3).forEach { entry ->
                    HomeCommandHistoryRow(entry = entry)
                }
            }
        }
    }
}

@Composable
private fun HomeCommandHistoryRow(entry: CommandHistoryRecord) {
    val status = if (entry.succeeded) tr("home.succeeded") else tr("home.failed")
    val statusColor = if (entry.succeeded) HomeVisualTokens.Success else HomeVisualTokens.Danger
    val time = DateTimeFormatter.ofPattern("HH:mm").format(
        LocalDateTime.ofInstant(
            java.time.Instant.ofEpochMilli(entry.occurredAtMillis),
            java.time.ZoneId.systemDefault()
        )
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(38.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall)
    ) {
        Text(
            text = "${entry.task.displayName()}: ${entry.target.ifBlank { entry.task.targetDisplayName() }}",
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = status,
            modifier = Modifier.width(64.dp),
            color = statusColor,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
        Text(
            text = time,
            modifier = Modifier.width(44.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1
        )
    }
}

private fun CommandHistoryTask.displayName(): String = when (this) {
    CommandHistoryTask.INSTALL_APK -> tr("home.install_app")
    CommandHistoryTask.UNINSTALL_APP -> tr("home.uninstall_app")
    CommandHistoryTask.SCREENSHOT -> tr("home.screenshot")
}

private fun CommandHistoryTask.targetDisplayName(): String = when (this) {
    CommandHistoryTask.INSTALL_APK -> tr("home.connected_device")
    CommandHistoryTask.UNINSTALL_APP -> tr("home.device_app")
    CommandHistoryTask.SCREENSHOT -> tr("home.current_screen")
}

@Composable
private fun HomeRefreshIconButton(
    enabled: Boolean,
    onClick: () -> Unit
) {
    val rotationTransition = rememberInfiniteTransition()
    val loadingRotation by rotationTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )
    val iconRotation = if (enabled) 0f else loadingRotation

    Box(
        modifier = Modifier
            .size(32.dp)
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(UiTokens.RadiusMedium))
            .border(1.dp, QadbColors.border, RoundedCornerShape(UiTokens.RadiusMedium))
            .homeNoRippleClickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = IconParkIcons.Refresh,
            contentDescription = stringResource(Res.string.refresh),
            tint = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
            modifier = Modifier
                .size(UiTokens.IconSmall)
                .rotate(iconRotation)
        )
    }
}

@Composable
private fun HomeStatusCardsSection(
    cards: List<HomeStatusCardModel>,
    compactLayout: Boolean,
    denseLayout: Boolean
) {
    Box(modifier = Modifier.fillMaxWidth()) {
        if (compactLayout) {
            val rows = cards.chunked(2)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = UiTokens.SpaceMedium),
                verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall)
            ) {
                rows.forEach { rowCards ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall)
                    ) {
                        rowCards.forEach { card ->
                            HomeStatusCard(
                                card = card,
                                denseLayout = denseLayout,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (rowCards.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = if (denseLayout) 11.dp else 18.dp, bottom = if (denseLayout) 10.dp else 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(if (denseLayout) 10.dp else 12.dp)
            ) {
                cards.forEach { card ->
                    HomeStatusCard(
                        card = card,
                        denseLayout = denseLayout,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeStatusCard(
    card: HomeStatusCardModel,
    denseLayout: Boolean,
    modifier: Modifier = Modifier
) {
    val cardShape = RoundedCornerShape(UiTokens.RadiusLarge)
    Row(
        modifier = modifier
            .height(if (denseLayout) 100.dp else 112.dp)
            .background(MaterialTheme.colorScheme.surface, cardShape)
            .border(1.dp, HomeVisualTokens.Border, cardShape)
            .padding(horizontal = if (denseLayout) 12.dp else 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (denseLayout) 9.dp else 11.dp)
    ) {
        Box(
            modifier = Modifier
                .size(if (denseLayout) 38.dp else 34.dp)
                .background(HomeVisualTokens.Soft, RoundedCornerShape(UiTokens.RadiusMedium)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = card.icon,
                contentDescription = card.title,
                tint = card.accentColor,
                modifier = Modifier.size(if (denseLayout) 21.dp else 19.dp)
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall)
        ) {
            Text(
                text = card.title,
                color = HomeVisualTokens.Muted,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = card.value,
                color = HomeVisualTokens.Text,
                style = if (denseLayout) {
                    MaterialTheme.typography.titleLarge
                } else {
                    MaterialTheme.typography.titleLarge
                },
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = card.supporting.ifBlank { "--" },
                color = HomeVisualTokens.Muted,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        when (card.chartStyle) {
            HomeStatusChartStyle.RING -> HomeStatusUsageChart(
                progress = card.progress,
                accentColor = card.accentColor,
                chartSize = if (denseLayout) 42.dp else 46.dp
            )
            HomeStatusChartStyle.SPARKLINE -> HomeStatusSparkline(
                progress = card.progress,
                accentColor = card.accentColor,
                modifier = Modifier.width(if (denseLayout) 48.dp else 58.dp)
            )
            HomeStatusChartStyle.LINEAR -> HomeStatusLinearChart(
                progress = card.progress,
                accentColor = card.accentColor,
                modifier = Modifier.width(if (denseLayout) 54.dp else 68.dp)
            )
        }
    }
}

@Composable
private fun HomeStatusSparkline(
    progress: Float?,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val base = progress?.coerceIn(0f, 1f) ?: 0.35f
    val points = listOf(0.22f, 0.30f, 0.26f, 0.38f, 0.32f, base, 0.28f, 0.44f, 0.34f)
    Canvas(modifier = modifier.height(34.dp)) {
        val step = size.width / (points.size - 1)
        points.zipWithNext().forEachIndexed { index, pair ->
            drawLine(
                color = accentColor,
                start = Offset(step * index, size.height * (1f - pair.first.coerceIn(0.08f, 0.92f))),
                end = Offset(step * (index + 1), size.height * (1f - pair.second.coerceIn(0.08f, 0.92f))),
                strokeWidth = 1.7.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun HomeStatusLinearChart(
    progress: Float?,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val normalized = progress?.coerceIn(0f, 1f) ?: 0f
    Box(
        modifier = modifier
            .height(4.dp)
            .background(HomeVisualTokens.Soft, RoundedCornerShape(UiTokens.BadgeRadius))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(normalized)
                .fillMaxHeight()
                .background(accentColor, RoundedCornerShape(UiTokens.BadgeRadius))
        )
    }
}

@Composable
private fun HomeStatusUsageChart(
    progress: Float?,
    accentColor: Color,
    chartSize: Dp
) {
    val normalizedProgress = progress?.coerceIn(0f, 1f)
    val trackColor = HomeVisualTokens.Soft
    val animatedProgress by animateFloatAsState(
        targetValue = normalizedProgress ?: 0f,
        animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing)
    )
    val percentText = normalizedProgress
        ?.let { "${(it * 100).roundToInt()}%" }
        ?: "--"

    Box(
        modifier = Modifier.size(chartSize),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 4.dp.toPx()
            val inset = strokeWidth / 2f
            val arcSize = Size(
                width = size.width - strokeWidth,
                height = size.height - strokeWidth
            )
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            drawArc(
                color = accentColor,
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }
        Text(
            text = percentText,
            color = HomeVisualTokens.Text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

@Composable
private fun HomePlainSection(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val sectionShape = RoundedCornerShape(UiTokens.RadiusLarge)
    Box(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surface, sectionShape)
            .border(1.dp, HomeVisualTokens.Border, sectionShape)
    ) {
        content()
    }
}

@Composable
private fun HomeSectionTitle(text: String) {
    Text(
        text = text,
        color = MaterialTheme.colorScheme.onSurface,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
private fun HomeQuickActionsSection(
    modifier: Modifier = Modifier,
    compactLayout: Boolean = false,
    onInstallApk: () -> Unit,
    onScreenshot: () -> Unit,
    onScreenRecord: () -> Unit,
    onOpenFileManager: () -> Unit,
    onOpenAppManager: () -> Unit,
    onMirrorDevice: () -> Unit
) {
    val actions = listOf(
        HomeToolbarAction(
            stringResource(Res.string.install_app),
            IconParkIcons.Download,
            HomeVisualTokens.Primary,
            onInstallApk,
            stringResource(Res.string.install_app_desc)
        ),
        HomeToolbarAction(
            stringResource(Res.string.key_screenshot_short),
            IconParkIcons.Camera,
            HomeVisualTokens.Cyan,
            onScreenshot,
            stringResource(Res.string.screenshot_desc)
        ),
        HomeToolbarAction(
            stringResource(Res.string.screen_record),
            IconParkIcons.Video,
            HomeVisualTokens.Danger,
            onScreenRecord,
            stringResource(Res.string.screen_record_desc)
        ),
        HomeToolbarAction(
            stringResource(Res.string.file_manager),
            IconParkIcons.Folder,
            HomeVisualTokens.Teal,
            onOpenFileManager,
            stringResource(Res.string.file_manager_desc)
        ),
        HomeToolbarAction(
            stringResource(Res.string.app),
            IconParkIcons.Application,
            HomeVisualTokens.Purple,
            onOpenAppManager,
            tr("home.view_apps")
        ),
        HomeToolbarAction(
            tr("home.mirror_control"),
            IconParkIcons.CastScreen,
            HomeVisualTokens.Success,
            onMirrorDevice,
            tr("home.mirror_to_desktop")
        )
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = if (compactLayout) 174.dp else 186.dp),
        verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceMedium)
    ) {
        HomeSectionTitle(text = stringResource(Res.string.quick_actions))
        actions.chunked(3).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(if (compactLayout) 10.dp else 12.dp)
            ) {
                rowItems.forEach { action ->
                    HomeCompactActionCell(
                        action = action,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (rowItems.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun HomeDeviceInfoSummarySection(
    modifier: Modifier = Modifier,
    compactLayout: Boolean,
    deviceInfo: DeviceInfoData?,
    centerInfo: DeviceCenterInfoData?,
    selectedDevice: String?,
    connectionType: String,
    ipAddress: String,
    port: String,
    relativeUpdated: String
) {
    val coreRows = listOf(
        HomeInfoSummaryRow(
            label = stringResource(Res.string.device_model),
            value = deviceInfo?.deviceModel.orDash()
        ),
        HomeInfoSummaryRow(
            label = stringResource(Res.string.manufacturer),
            value = deviceInfo?.manufacturer.orDash()
        ),
        HomeInfoSummaryRow(
            label = tr("home.device_serial"),
            value = selectedDevice.orDash()
        ),
        HomeInfoSummaryRow(
            label = stringResource(Res.string.screen_resolution),
            value = deviceInfo?.screenResolution.orDash()
        ),
        HomeInfoSummaryRow(
            label = tr("home.connection_speed"),
            value = deviceInfo?.connectionSpeed.orDash()
        ),
        HomeInfoSummaryRow(
            label = stringResource(Res.string.connection_type),
            value = connectionType
        ),
        HomeInfoSummaryRow(
            label = stringResource(Res.string.ip_address),
            value = ipAddress
        ),
        HomeInfoSummaryRow(
            label = stringResource(Res.string.port),
            value = port
        ),
        HomeInfoSummaryRow(
            label = stringResource(Res.string.latency),
            value = deviceInfo?.latency.orDash()
        ),
        HomeInfoSummaryRow(
            label = stringResource(Res.string.memory_usage),
            value = centerInfo?.memoryUsage.orDash()
        ),
        HomeInfoSummaryRow(
            label = stringResource(Res.string.storage_usage),
            value = centerInfo?.storageUsage.orDash()
        ),
        HomeInfoSummaryRow(
            label = stringResource(Res.string.battery_level),
            value = centerInfo?.batteryLevel.orDash()
        ),
        HomeInfoSummaryRow(
            label = stringResource(Res.string.last_refresh),
            value = stringResource(Res.string.updated_ago, relativeUpdated)
        )
    )
    val detailRows = listOf(
        HomeInfoSummaryRow(
            label = stringResource(Res.string.android_version),
            value = deviceInfo?.androidVersion.orDash()
        ),
        HomeInfoSummaryRow(
            label = "SDK / API",
            value = deviceInfo?.sdkVersion.orDash()
        ),
        HomeInfoSummaryRow(
            label = stringResource(Res.string.rom_version),
            value = deviceInfo?.romVersion.orDash()
        ),
        HomeInfoSummaryRow(
            label = stringResource(Res.string.kernel_version),
            value = deviceInfo?.kernelVersion.orDash()
        ),
        HomeInfoSummaryRow(
            label = stringResource(Res.string.mac_address),
            value = deviceInfo?.macAddress.orDash()
        ),
        HomeInfoSummaryRow(
            label = stringResource(Res.string.font_scale),
            value = deviceInfo?.fontScale.orDash()
        ),
        HomeInfoSummaryRow(
            label = stringResource(Res.string.build_fingerprint),
            value = deviceInfo?.buildFingerprint.orDash()
        )
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(if (compactLayout) 12.dp else 16.dp)
    ) {
        HomeInfoPanel(
            title = stringResource(Res.string.device_info),
            minHeight = if (compactLayout) 360.dp else 430.dp
        ) {
            SelectionContainer {
                Column(verticalArrangement = Arrangement.spacedBy(if (compactLayout) 7.dp else 8.dp)) {
                    coreRows.forEach { row -> HomeDeviceInfoSummaryRow(row = row) }
                }
            }
        }
        HomeInfoPanel(
            title = tr("home.system_details"),
            minHeight = if (compactLayout) 163.dp else 320.dp
        ) {
            SelectionContainer {
                Column(verticalArrangement = Arrangement.spacedBy(if (compactLayout) 7.dp else 8.dp)) {
                    val visibleRows = if (compactLayout) detailRows.take(3) else detailRows
                    visibleRows.forEach { row -> HomeDeviceInfoSummaryRow(row = row) }
                }
            }
        }
    }
}

@Composable
private fun HomeInfoPanel(
    title: String,
    minHeight: Dp,
    content: @Composable () -> Unit
) {
    HomePlainSection(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = minHeight)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceMedium)
        ) {
            HomeSectionTitle(text = title)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(HomeVisualTokens.Divider)
            )
            content()
        }
    }
}

@Composable
private fun HomeDeviceInfoSummaryRow(row: HomeInfoSummaryRow) {
    val stacked = row.label.length > 12 || row.value.length > 34
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = if (stacked) Alignment.Top else Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceMedium)
    ) {
        if (stacked) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceXSmall)
            ) {
                Text(
                    text = row.label,
                    color = HomeVisualTokens.Muted,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = row.value,
                    color = HomeVisualTokens.Text,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        } else {
            Text(
                text = row.label,
                color = HomeVisualTokens.Muted,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(0.72f)
            )
            Text(
                text = row.value,
                color = HomeVisualTokens.Text,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1.28f)
            )
        }
    }
}

@Composable
private fun HomeCompactActionCell(
    action: HomeToolbarAction,
    modifier: Modifier = Modifier
) {
    val cellShape = RoundedCornerShape(UiTokens.RadiusMedium)
    Row(
        modifier = modifier
            .height(74.dp)
            .background(MaterialTheme.colorScheme.surface, cellShape)
            .border(1.dp, HomeVisualTokens.Border, cellShape)
            .homeNoRippleClickable(onClick = action.onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(action.tint.copy(alpha = 0.10f), RoundedCornerShape(UiTokens.RadiusMedium)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = action.icon,
                contentDescription = action.title,
                tint = action.tint,
                modifier = Modifier.size(20.dp)
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceXSmall)
        ) {
            Text(
                text = action.title,
                color = HomeVisualTokens.Text,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = action.description,
                color = HomeVisualTokens.Muted,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            imageVector = IconParkIcons.Right,
            contentDescription = null,
            tint = HomeVisualTokens.Muted,
            modifier = Modifier.size(14.dp)
        )
    }
}

private data class HomeToolbarAction(
    val title: String,
    val icon: ImageVector,
    val tint: Color,
    val onClick: () -> Unit,
    val description: String = ""
)

private data class HomeStatusCardModel(
    val title: String,
    val value: String,
    val supporting: String,
    val icon: ImageVector,
    val accentColor: Color,
    val progress: Float? = null,
    val chartStyle: HomeStatusChartStyle = HomeStatusChartStyle.RING
)

private enum class HomeStatusChartStyle {
    RING,
    SPARKLINE,
    LINEAR
}

private data class HomeInfoSummaryRow(
    val label: String,
    val value: String
)

private data class HomeHeaderMeta(
    val text: String,
    val icon: ImageVector
)

private fun parseForegroundAppFocus(output: String): HomeForegroundAppModel? {
    val focusLine = output
        .lineSequence()
        .firstOrNull { it.contains("/") }
        ?.trim()
        .orEmpty()
    if (focusLine.isBlank()) return null
    val component = Regex("""([A-Za-z0-9_.$]+)/(?:([A-Za-z0-9_.$]+))""")
        .find(focusLine)
        ?.value
        ?: return null
    val packageName = component.substringBefore("/")
    val activityName = component.substringAfter("/")
    val appName = packageName.substringAfterLast('.').ifBlank { packageName }
    return HomeForegroundAppModel(
        appName = appName,
        packageName = packageName,
        activityName = activityName,
        focusWindow = focusLine,
        status = tr("home.loaded")
    )
}

private data class HomeForegroundAppModel(
    val appName: String = "--",
    val packageName: String = "--",
    val activityName: String = "--",
    val focusWindow: String = "--",
    val status: String = tr("home.not_collected")
) {
    fun rows(): List<Pair<String, String>> = listOf(
        tr("home.app_name") to appName,
        tr("home.package") to packageName,
        "Activity" to activityName,
        tr("home.window_focus") to focusWindow,
        tr("home.status") to status
    )
}

private fun parsePercentProgress(raw: String?): Float {
    val percent = raw?.trim()?.removeSuffix("%")?.toFloatOrNull() ?: return 0f
    return (percent / 100f).coerceIn(0f, 1f)
}

private fun parseStorageProgress(raw: String?): Float {
    if (raw.isNullOrBlank()) return 0f
    val match = Regex("""([\d.]+)\s*G?(?:B)?\s*/\s*([\d.]+)\s*G?(?:B)?""").find(raw) ?: return 0f
    val used = match.groupValues.getOrNull(1)?.toFloatOrNull() ?: return 0f
    val total = match.groupValues.getOrNull(2)?.toFloatOrNull() ?: return 0f
    if (total <= 0f) return 0f
    return (used / total).coerceIn(0f, 1f)
}

private fun formatMemorySupporting(raw: String?): String {
    return if (raw.isNullOrBlank() || raw == "--") {
        tr("home.capacity_not_collected")
    } else {
        tr("home.current_usage")
    }
}

private fun formatStorageSupporting(raw: String?): String {
    val values = parseStorageValues(raw) ?: return tr("home.free_space_not_collected")
    val available = (values.second - values.first).coerceAtLeast(0f)
    return tr("home.g_available", formatStorageNumber(available))
}

private fun parseStorageValues(raw: String?): Pair<Float, Float>? {
    if (raw.isNullOrBlank()) return null
    val match = Regex("""([\d.]+)\s*G?(?:B)?\s*/\s*([\d.]+)\s*G?(?:B)?""").find(raw) ?: return null
    val used = match.groupValues.getOrNull(1)?.toFloatOrNull() ?: return null
    val total = match.groupValues.getOrNull(2)?.toFloatOrNull() ?: return null
    return used to total
}

private fun formatStorageNumber(value: Float): String {
    val rounded = kotlin.math.round(value * 10f) / 10f
    return if (rounded % 1f == 0f) rounded.toInt().toString() else rounded.toString()
}

private fun buildInlineMetricValue(primary: String, suffix: String): String {
    if (suffix.isBlank()) return primary
    if (primary.isBlank() || primary == "--") return suffix
    return "$primary $suffix"
}

private fun formatAndroidVersionWithApi(androidVersion: String?, sdkVersion: String?): String {
    val version = androidVersion.orDash()
    val sdk = sdkVersion?.takeIf { it.isNotBlank() } ?: return version
    return if (androidVersion.isNullOrBlank()) "API $sdk" else "$version (API $sdk)"
}

private fun formatDeviceDisplay(deviceId: String, model: String?): String {
    val cleanModel = model?.trim().orEmpty()
    return if (cleanModel.isNotBlank()) "$cleanModel （$deviceId）" else deviceId
}

private fun formatPrimaryDeviceName(
    modelFromInfo: String?,
    modelFromMap: String?,
    deviceId: String
): String {
    val model = modelFromInfo?.takeIf { it.isNotBlank() }
        ?: modelFromMap?.takeIf { it.isNotBlank() }
    return model ?: deviceId
}

private fun formatRelativeRefresh(rawTime: String): String {
    val parsed = runCatching {
        LocalDateTime.parse(rawTime, REFRESH_TIME_FORMATTER)
    }.getOrNull() ?: return "--"
    val duration = Duration.between(parsed, LocalDateTime.now()).coerceAtLeast(Duration.ZERO)
    val seconds = duration.seconds
    return when {
        seconds < 10 -> "0s"
        seconds < 60 -> "${seconds}s"
        seconds < 3600 -> "${seconds / 60}m"
        else -> "${seconds / 3600}h"
    }
}

private fun extractPort(deviceId: String?, ipAddress: String?): String {
    val port = deviceId
        ?.substringAfterLast(':', "")
        ?.takeIf { it.all(Char::isDigit) && it.isNotBlank() }
    if (!port.isNullOrBlank()) return port
    return if (!ipAddress.isNullOrBlank()) "5555" else "--"
}

private fun String?.orDash(fallback: String = "--"): String {
    return if (this.isNullOrBlank()) fallback else this
}

private val REFRESH_TIME_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
