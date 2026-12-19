package com.ludoven.adbtool.pages

import adbtool_desktop.composeapp.generated.resources.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerButton
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ludoven.adbtool.QadbColors
import com.ludoven.adbtool.QadbTokens
import com.ludoven.adbtool.UiTokens
import com.ludoven.adbtool.entity.AdbFunctionType
import com.ludoven.adbtool.entity.AppInfoData
import com.ludoven.adbtool.entity.MsgContent
import com.ludoven.adbtool.ui.icons.IconParkIcons
import com.ludoven.adbtool.ui.mac.*
import com.ludoven.adbtool.util.tr
import com.ludoven.adbtool.viewmodel.AppViewModel
import com.ludoven.adbtool.widget.FeedbackToast
import com.ludoven.adbtool.widget.FramedStateSurface
import com.ludoven.adbtool.widget.DeviceRequiredState
import kotlinx.coroutines.flow.distinctUntilChanged
import org.jetbrains.compose.resources.stringResource

private fun AppInfoData.toAppInfo(): AppInfo = AppInfo(
    appName = appName,
    packageName = packageName,
    apkPath = apkPath,
    isSystemApp = isSystemApp,
    isRunning = isRunning
)

private object AppVisualTokens {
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

internal fun appListEmptyReason(
    hasSelectedDevice: Boolean,
    displayedListIsEmpty: Boolean,
    isLoading: Boolean
): AppListEmptyReason? {
    if (isLoading || !displayedListIsEmpty) return null
    return if (hasSelectedDevice) AppListEmptyReason.NO_RESULTS else AppListEmptyReason.NO_DEVICE
}

internal fun filterApps(
    apps: List<AppInfo>,
    selectedFilter: AppFilter,
    searchText: String
): List<AppInfo> {
    val query = searchText.trim()
    return apps.filter { app ->
        val matchesSearch = query.isBlank() ||
            app.appName.contains(query, ignoreCase = true) ||
            app.packageName.contains(query, ignoreCase = true)
        matchesSearch && selectedFilter.matches(app)
    }
}

internal fun appFilterCounts(apps: List<AppInfo>): Map<AppFilter, Int> {
    return AppFilter.entries.associateWith { filter ->
        apps.count { app -> filter.matches(app) }
    }
}

@Composable
private fun AppAvatar(app: AppInfo, icon: ImageBitmap?, size: Int = 36) {
    val radius = (size * 0.18f).coerceIn(4f, 10f).dp
    val shape = RoundedCornerShape(radius)

    if (icon != null) {
        Box(
            modifier = Modifier
                .size(size.dp)
                .clip(shape),
            contentAlignment = Alignment.Center
        ) {
            Image(
                bitmap = icon,
                contentDescription = app.appName,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        }
    } else {
        val letter = app.appName.trimStart().take(1).uppercase().ifBlank { "?" }
        Box(
            modifier = Modifier
                .size(size.dp)
                .clip(shape)
                .background(AppVisualTokens.BrandSoft)
                .border(1.dp, AppVisualTokens.Border.copy(alpha = 0.6f), shape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = letter,
                color = AppVisualTokens.Primary,
                fontWeight = FontWeight.Bold,
                fontSize = (size * 0.38f).sp
            )
        }
    }
}

@Composable
private fun AppSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(UiTokens.RadiusMedium)
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    Row(
        modifier = modifier
            .height(34.dp)
            .clip(shape)
            .background(AppVisualTokens.Soft.copy(alpha = 0.5f))
            .border(
                width = 1.dp,
                color = if (isFocused) AppVisualTokens.Primary.copy(alpha = 0.65f) else AppVisualTokens.Border,
                shape = shape
            )
            .padding(horizontal = UiTokens.SpaceSmall),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = IconParkIcons.Search,
            contentDescription = null,
            tint = if (isFocused) AppVisualTokens.Primary else AppVisualTokens.Muted,
            modifier = Modifier.size(14.dp)
        )
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodySmall.copy(color = AppVisualTokens.Text),
            interactionSource = interactionSource,
            cursorBrush = SolidColor(AppVisualTokens.Primary),
            modifier = Modifier.weight(1f),
            decorationBox = { innerTextField ->
                if (value.isBlank()) {
                    Text(
                        text = tr("app.search_app_name_or_package"),
                        color = AppVisualTokens.Tertiary,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                innerTextField()
            }
        )
        if (value.isNotBlank()) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(AppVisualTokens.Muted.copy(alpha = 0.2f))
                    .clickable { onValueChange("") },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = tr("app.clear"),
                    tint = AppVisualTokens.Text,
                    modifier = Modifier.size(10.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppRefreshIconButton(onClick: () -> Unit, enabled: Boolean) {
    val shape = RoundedCornerShape(UiTokens.RadiusMedium)
    TooltipArea(
        tooltip = {
            Surface(
                shape = RoundedCornerShape(UiTokens.RadiusSmall),
                color = MaterialTheme.colorScheme.inverseSurface
            ) {
                Text(
                    text = tr("app.refresh_app_list"),
                    modifier = Modifier.padding(horizontal = UiTokens.SpaceSmall, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.inverseOnSurface
                )
            }
        },
        delayMillis = 350,
        tooltipPlacement = TooltipPlacement.CursorPoint(offset = DpOffset(0.dp, 10.dp))
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(shape)
                .background(if (enabled) AppVisualTokens.Soft.copy(alpha = 0.5f) else Color.Transparent)
                .border(
                    1.dp,
                    if (enabled) AppVisualTokens.Border else AppVisualTokens.Border.copy(alpha = 0.4f),
                    shape
                )
                .clickable(enabled = enabled, onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                IconParkIcons.Refresh,
                contentDescription = tr("app.refresh"),
                modifier = Modifier.size(UiTokens.IconSmall),
                tint = if (enabled) AppVisualTokens.Text else AppVisualTokens.Muted.copy(alpha = 0.35f)
            )
        }
    }
}

@Composable
private fun AppSortDropdownButton(
    sortMode: AppSortMode,
    onSortModeChange: (AppSortMode) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(UiTokens.RadiusMedium)

    Box {
        Row(
            modifier = Modifier
                .height(34.dp)
                .clip(shape)
                .background(AppVisualTokens.Soft.copy(alpha = 0.5f))
                .border(1.dp, AppVisualTokens.Border, shape)
                .clickable { expanded = true }
                .padding(horizontal = UiTokens.SpaceSmall),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                Icons.AutoMirrored.Filled.Sort,
                contentDescription = null,
                tint = AppVisualTokens.Muted,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = appSortModeLabel(sortMode),
                style = MaterialTheme.typography.bodySmall,
                color = AppVisualTokens.Text,
                fontWeight = FontWeight.Medium
            )
            Icon(
                IconParkIcons.ArrowDown,
                contentDescription = null,
                tint = AppVisualTokens.Muted,
                modifier = Modifier.size(12.dp)
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .background(AppVisualTokens.Surface, RoundedCornerShape(UiTokens.RadiusMedium))
                .border(1.dp, AppVisualTokens.Border, RoundedCornerShape(UiTokens.RadiusMedium))
        ) {
            AppSortMode.entries.forEach { mode ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = appSortModeLabel(mode),
                            color = if (mode == sortMode) AppVisualTokens.Primary else AppVisualTokens.Text,
                            fontWeight = if (mode == sortMode) FontWeight.SemiBold else FontWeight.Normal
                        )
                    },
                    onClick = {
                        onSortModeChange(mode)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun ViewModeSegmentedControl(
    isGridView: Boolean,
    onModeChange: (Boolean) -> Unit
) {
    val shape = RoundedCornerShape(UiTokens.RadiusMedium)
    Row(
        modifier = Modifier
            .height(34.dp)
            .clip(shape)
            .background(AppVisualTokens.Soft.copy(alpha = 0.5f))
            .border(1.dp, AppVisualTokens.Border, shape)
            .padding(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SegmentedIconButton(
            icon = Icons.AutoMirrored.Filled.ViewList,
            selected = !isGridView,
            tooltip = tr("app.list_view"),
            onClick = { onModeChange(false) }
        )
        SegmentedIconButton(
            icon = Icons.Default.GridView,
            selected = isGridView,
            tooltip = tr("app.grid_view"),
            onClick = { onModeChange(true) }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SegmentedIconButton(
    icon: ImageVector,
    selected: Boolean,
    tooltip: String,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(UiTokens.RadiusSmall)
    TooltipArea(
        tooltip = {
            Surface(
                shape = RoundedCornerShape(UiTokens.RadiusSmall),
                color = MaterialTheme.colorScheme.inverseSurface
            ) {
                Text(
                    text = tooltip,
                    modifier = Modifier.padding(horizontal = UiTokens.SpaceSmall, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.inverseOnSurface
                )
            }
        },
        delayMillis = 400
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(shape)
                .background(if (selected) AppVisualTokens.Surface else Color.Transparent)
                .border(
                    1.dp,
                    if (selected) AppVisualTokens.Border else Color.Transparent,
                    shape
                )
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = tooltip,
                tint = if (selected) AppVisualTokens.Primary else AppVisualTokens.Muted,
                modifier = Modifier.size(15.dp)
            )
        }
    }
}

@Composable
private fun AppFilterTabsRow(
    tabs: List<AppFilter>,
    selectedFilter: AppFilter,
    tabCountMap: Map<AppFilter, Int>,
    onSelectFilter: (AppFilter) -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items(tabs, key = { it.key }) { tab ->
            val isSelected = selectedFilter == tab
            val shape = RoundedCornerShape(UiTokens.RadiusMedium)
            val count = tabCountMap[tab] ?: 0

            Row(
                modifier = Modifier
                    .height(32.dp)
                    .clip(shape)
                    .background(
                        if (isSelected) AppVisualTokens.BrandSoft
                        else AppVisualTokens.Soft.copy(alpha = 0.35f)
                    )
                    .border(
                        1.dp,
                        if (isSelected) AppVisualTokens.Primary.copy(alpha = 0.45f)
                        else AppVisualTokens.Border.copy(alpha = 0.65f),
                        shape
                    )
                    .clickable { onSelectFilter(tab) }
                    .padding(horizontal = UiTokens.SpaceMedium),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = appTabLabel(tab),
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 12.5.sp,
                    color = if (isSelected) AppVisualTokens.Primary else AppVisualTokens.Text,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(UiTokens.BadgeRadius))
                        .background(
                            if (isSelected) AppVisualTokens.Primary.copy(alpha = 0.15f)
                            else AppVisualTokens.Muted.copy(alpha = 0.12f)
                        )
                        .padding(horizontal = 6.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = "$count",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        color = if (isSelected) AppVisualTokens.Primary else AppVisualTokens.Muted,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
    }
}

@Composable
fun AppScreen(
    viewModel: AppViewModel,
    selectedDevice: String?,
    onRefreshDevices: () -> Unit,
    onOpenWirelessConnection: () -> Unit,
    onOpenTroubleshooting: () -> Unit
) {
    val appList by viewModel.appList.collectAsState()
    val searchText by viewModel.searchText.collectAsState()
    val selectedTab by viewModel.selectedTab.collectAsState()
    val isGridView by viewModel.isGridView.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val appIcons by viewModel.appIcons.collectAsState()
    val dialogMessage by viewModel.dialogMessage.collectAsState()
    val showDialog by viewModel.showDialog.collectAsState()
    val toastMessage by viewModel.feedbackToastMessage.collectAsState()
    val appInfo by viewModel.appInfo.collectAsState()

    FeedbackToast(toastMessage)

    var pendingDangerAction by remember { mutableStateOf<Pair<AdbFunctionType, AppInfo>?>(null) }
    var confirmActionLabel by remember { mutableStateOf("") }
    var confirmActionMessage by remember { mutableStateOf("") }
    var sortMode by remember { mutableStateOf(AppSortMode.Name) }

    val hasSelectedDevice = !selectedDevice.isNullOrBlank()

    LaunchedEffect(selectedDevice) { viewModel.getAppList(selectedDevice) }
    DisposableEffect(Unit) {
        onDispose {
            viewModel.cancelPageLoads()
        }
    }

    val tabs = remember { AppFilter.entries.toList() }
    val selectedFilter = remember(selectedTab) { AppFilter.fromKey(selectedTab) }
    LaunchedEffect(selectedFilter, selectedDevice) {
        if (selectedFilter == AppFilter.RUNNING && hasSelectedDevice) {
            viewModel.refreshRunningStatusAsync()
        }
    }
    val filteredList = remember(appList, selectedFilter, searchText) {
        filterApps(appList, selectedFilter, searchText)
    }
    val displayedList = remember(filteredList, sortMode) {
        when (sortMode) {
            AppSortMode.Name -> filteredList.sortedBy { it.appName.lowercase() }
            AppSortMode.Size -> filteredList.sortedByDescending { it.sizeBytes ?: -1L }
            AppSortMode.Version -> filteredList.sortedByDescending { it.versionName }
            AppSortMode.InstallTime -> filteredList.sortedByDescending { it.installTimestamp ?: 0L }
            AppSortMode.Recent -> filteredList.sortedByDescending { it.lastUsedTimestamp ?: it.installTimestamp ?: 0L }
        }
    }
    val tabCountMap = remember(appList) {
        appFilterCounts(appList)
    }
    val isInstalling by viewModel.isInstalling.collectAsState()
    val installProgress by viewModel.currentInstallingProgress.collectAsState()

    Scaffold(containerColor = Color.Transparent) { paddingValues ->
        if (appInfo != null) {
            AppDetailPage(
                appInfo = appInfo!!,
                icon = appIcons[appInfo!!.packageName],
                onBack = { viewModel.clearAppInfo() },
                onAction = { type -> viewModel.executeAdbAction(type, appInfo!!.packageName) },
                onCopy = { text -> viewModel.copyToClipboard(text) },
                onRequestDangerAction = { type, label, message ->
                    pendingDangerAction = type to (appInfo!!.toAppInfo())
                    confirmActionLabel = label
                    confirmActionMessage = message
                },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(UiTokens.PagePaddingCompact)
            )
            if (showDialog) {
                dialogMessage?.let {
                    TipDialog(
                        dialogText = when (it) {
                            is MsgContent.Resource -> stringResource(it.stringResource, *it.args.toTypedArray())
                            is MsgContent.Text -> it.text
                        }
                    ) { viewModel.dismissTipDialog() }
                }
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = UiTokens.PagePadding, vertical = UiTokens.SectionSpacingCompact),
            verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceMedium)
        ) {
            // ── Header Toolbar ──────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f).padding(end = UiTokens.SpaceMedium),
                    verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceXSmall)
                ) {
                    Text(
                        text = tr("app.application_list"),
                        style = MaterialTheme.typography.titleMedium,
                        fontSize = UiTokens.TextSection,
                        fontWeight = FontWeight.SemiBold,
                        color = AppVisualTokens.Text,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = tr("app.view_search_and_manage_applications_on_the"),
                        style = MaterialTheme.typography.bodySmall,
                        color = AppVisualTokens.Muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (hasSelectedDevice) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AppSearchField(
                            value = searchText,
                            onValueChange = { viewModel.setSearchText(it) },
                            modifier = Modifier.width(220.dp)
                        )

                        AppRefreshIconButton(
                            onClick = { viewModel.getAppList(selectedDevice, forceRefresh = true) },
                            enabled = !isLoading
                        )

                        AppSortDropdownButton(
                            sortMode = sortMode,
                            onSortModeChange = { sortMode = it }
                        )

                        ViewModeSegmentedControl(
                            isGridView = isGridView,
                            onModeChange = { viewModel.setGridView(it) }
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            viewModel.batchInstallFromFolder(selectedDevice)
                        },
                        enabled = hasSelectedDevice && !isInstalling,
                        shape = RoundedCornerShape(UiTokens.RadiusMedium),
                        border = BorderStroke(1.dp, AppVisualTokens.BorderStrong),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = AppVisualTokens.Surface,
                            contentColor = AppVisualTokens.Text,
                            disabledContentColor = AppVisualTokens.Muted.copy(alpha = 0.45f)
                        ),
                        contentPadding = PaddingValues(horizontal = UiTokens.SpaceMedium, vertical = 0.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Icon(Icons.Default.Upload, contentDescription = null, modifier = Modifier.size(UiTokens.IconSmall))
                        Spacer(Modifier.width(UiTokens.SpaceSmall))
                        Text(
                            text = if (isInstalling) {
                                val progress = installProgress?.let { " ($it)" } ?: ""
                                tr("app.installing") + progress
                            } else {
                                tr("app.batch_install")
                            },
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // ── Filter Tabs Row ─────────────────────────────────────────
            if (hasSelectedDevice && appList.isNotEmpty()) {
                AppFilterTabsRow(
                    tabs = tabs,
                    selectedFilter = selectedFilter,
                    tabCountMap = tabCountMap,
                    onSelectFilter = { viewModel.setSelectedTab(it.key) }
                )
            }

            // ── Main Content Area ───────────────────────────────────────
            FramedStateSurface(
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) {
                val emptyReason = appListEmptyReason(hasSelectedDevice, displayedList.isEmpty(), isLoading)

                when {
                    isLoading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceMedium)
                            ) {
                                CircularProgressIndicator()
                                Text(
                                    text = tr("app.loading_installed_applications"),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = AppVisualTokens.Muted
                                )
                            }
                        }
                    }

                    emptyReason != null -> {
                        AppEmptyState(
                            reason = emptyReason,
                            onRefresh = { viewModel.getAppList(selectedDevice, forceRefresh = true) },
                            onRefreshDevices = onRefreshDevices,
                            onOpenWirelessConnection = onOpenWirelessConnection,
                            onOpenTroubleshooting = onOpenTroubleshooting
                        )
                    }

                    isGridView -> {
                        val gridState = rememberLazyGridState()
                        LaunchedEffect(gridState, displayedList) {
                            snapshotFlow {
                                gridState.layoutInfo.visibleItemsInfo
                                    .mapNotNull { item -> displayedList.getOrNull(item.index)?.packageName }
                            }.distinctUntilChanged().collect { visiblePackages ->
                                viewModel.ensureAppAssetsVisible(visiblePackages)
                            }
                        }
                        Column(modifier = Modifier.fillMaxSize().padding(UiTokens.SpaceMedium)) {
                            LazyVerticalGrid(
                                columns = GridCells.Adaptive(164.dp),
                                state = gridState,
                                horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall),
                                verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall),
                                modifier = Modifier.weight(1f)
                            ) {
                                items(displayedList, key = { it.packageName }) { app ->
                                    AppGridCard(
                                        app = app,
                                        icon = appIcons[app.packageName],
                                        onAction = { type -> viewModel.executeAdbAction(type, app.packageName) },
                                        onCopyPackageName = { viewModel.copyToClipboard(app.packageName) },
                                        onRequestDangerAction = { type, label, message ->
                                            pendingDangerAction = type to app
                                            confirmActionLabel = label
                                            confirmActionMessage = message
                                        },
                                        onOpen = { viewModel.openAppInfo(app.packageName) }
                                    )
                                }
                            }
                            AppListFooter(displayedList.size)
                        }
                    }

                    else -> {
                        val listState = rememberLazyListState()
                        LaunchedEffect(listState, displayedList) {
                            snapshotFlow {
                                listState.layoutInfo.visibleItemsInfo
                                    .mapNotNull { item -> displayedList.getOrNull(item.index)?.packageName }
                            }.distinctUntilChanged().collect { visiblePackages ->
                                viewModel.ensureAppAssetsVisible(visiblePackages)
                            }
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = UiTokens.SpaceMedium, vertical = UiTokens.SpaceSmall)
                        ) {
                            AppListColumnHeader()
                            HorizontalDivider(color = AppVisualTokens.Divider.copy(alpha = 0.6f))
                            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                LazyColumn(
                                    state = listState,
                                    modifier = Modifier.fillMaxSize().padding(end = UiTokens.SpaceSmall)
                                ) {
                                    items(displayedList, key = { it.packageName }) { app ->
                                        AppListRow(
                                            app = app,
                                            icon = appIcons[app.packageName],
                                            onAction = { type -> viewModel.executeAdbAction(type, app.packageName) },
                                            onCopyPackageName = { viewModel.copyToClipboard(app.packageName) },
                                            onRequestDangerAction = { type, label, message ->
                                                pendingDangerAction = type to app
                                                confirmActionLabel = label
                                                confirmActionMessage = message
                                            },
                                            onOpen = { viewModel.openAppInfo(app.packageName) }
                                        )
                                        HorizontalDivider(color = AppVisualTokens.Divider.copy(alpha = 0.35f))
                                    }
                                }
                                VerticalScrollbar(
                                    adapter = rememberScrollbarAdapter(listState),
                                    modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight()
                                )
                            }
                            AppListFooter(displayedList.size)
                        }
                    }
                }
            }
        }
    }

    pendingDangerAction?.let { (type, app) ->
        AlertDialog(
            onDismissRequest = { pendingDangerAction = null },
            title = { Text(confirmActionLabel) },
            text = { Text(confirmActionMessage) },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.executeAdbAction(type, app.packageName)
                        pendingDangerAction = null
                    }
                ) { Text(tr("app.confirm")) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDangerAction = null }) {
                    Text(tr("app.cancel"))
                }
            },
            containerColor = MaterialTheme.colorScheme.surface
        )
    }

    if (showDialog) {
        dialogMessage?.let {
            TipDialog(
                dialogText = when (it) {
                    is MsgContent.Resource -> stringResource(it.stringResource, *it.args.toTypedArray())
                    is MsgContent.Text -> it.text
                }
            ) { viewModel.dismissTipDialog() }
        }
    }
}

private fun appSortModeLabel(mode: AppSortMode): String {
    return when (mode) {
        AppSortMode.Name -> tr("app.by_name")
        AppSortMode.Size -> tr("app.by_size")
        AppSortMode.Version -> tr("app.by_version")
        AppSortMode.InstallTime -> tr("app.by_install_time")
        AppSortMode.Recent -> tr("app.by_recent")
    }
}

private fun appTabLabel(filter: AppFilter): String {
    return when (filter) {
        AppFilter.ALL -> tr("app.all")
        AppFilter.USER -> tr("app.user")
        AppFilter.SYSTEM -> tr("app.system")
        AppFilter.DEBUGGABLE -> tr("app.debuggable")
        AppFilter.RECENT -> tr("app.recent")
        AppFilter.RUNNING -> tr("app.running")
    }
}

@Composable
private fun AppTypeTag(
    text: String,
    accent: Color = AppVisualTokens.Muted
) {
    val isPrimary = accent == AppVisualTokens.Primary
    val isSystem = text.contains("系统") || text.contains("System")
    val bg = if (isPrimary) AppVisualTokens.BrandSoft
             else if (isSystem) AppVisualTokens.Soft.copy(alpha = 0.65f)
             else AppVisualTokens.BrandSoft.copy(alpha = 0.5f)
    val fg = if (isPrimary) AppVisualTokens.Primary
             else if (isSystem) AppVisualTokens.Tertiary
             else AppVisualTokens.BrandAction

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(UiTokens.BadgeRadius))
            .background(bg)
            .border(1.dp, fg.copy(alpha = 0.25f), RoundedCornerShape(UiTokens.BadgeRadius))
            .padding(horizontal = 8.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp
        )
    }
}

@Composable
private fun StatusPill(isRunning: Boolean, isDisabled: Boolean = false) {
    val text = when {
        isDisabled -> tr("app.disabled")
        isRunning -> tr("app.running")
        else -> tr("app.stopped")
    }
    val color = when {
        isDisabled -> AppVisualTokens.Danger
        isRunning -> AppVisualTokens.Success
        else -> AppVisualTokens.Tertiary
    }
    val bg = when {
        isDisabled -> AppVisualTokens.Danger.copy(alpha = 0.10f)
        isRunning -> AppVisualTokens.Success.copy(alpha = 0.12f)
        else -> AppVisualTokens.Soft.copy(alpha = 0.5f)
    }

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(UiTokens.BadgeRadius))
            .background(bg)
            .border(1.dp, color.copy(alpha = 0.25f), RoundedCornerShape(UiTokens.BadgeRadius))
            .padding(horizontal = 8.dp, vertical = 2.5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = text,
            color = color,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp
        )
    }
}

@Composable
private fun AppListColumnHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(32.dp)
            .padding(horizontal = UiTokens.SpaceSmall),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppColumnHeaderText(tr("app.app"), Modifier.weight(2.4f))
        AppColumnHeaderText(tr("app.type"), Modifier.weight(1.1f))
        AppColumnHeaderText(tr("app.version"), Modifier.weight(0.85f))
        AppColumnHeaderText(tr("app.size"), Modifier.weight(0.8f))
        AppColumnHeaderText(tr("app.status"), Modifier.weight(0.9f))
        AppColumnHeaderText(tr("app.actions"), Modifier.weight(0.55f))
    }
}

@Composable
private fun AppColumnHeaderText(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        modifier = modifier,
        style = MaterialTheme.typography.labelSmall,
        color = AppVisualTokens.Tertiary,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

@OptIn(ExperimentalComposeUiApi::class, ExperimentalFoundationApi::class)
@Composable
private fun AppListRow(
    app: AppInfo,
    icon: ImageBitmap?,
    onAction: (AdbFunctionType) -> Unit,
    onCopyPackageName: () -> Unit,
    onRequestDangerAction: (AdbFunctionType, String, String) -> Unit,
    onOpen: () -> Unit
) {
    val rowInteraction = remember { MutableInteractionSource() }
    val isRowHovered by rowInteraction.collectIsHoveredAsState()
    var contextMenuExpanded by remember { mutableStateOf(false) }
    var contextMenuOffset by remember { mutableStateOf(DpOffset.Zero) }
    val density = LocalDensity.current
    val appName = app.appName.takeIf { it.isNotBlank() && it != app.packageName } ?: app.packageName
    val shape = RoundedCornerShape(UiTokens.RadiusMedium)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .hoverable(rowInteraction)
            .clip(shape)
            .background(if (isRowHovered) AppVisualTokens.Soft.copy(alpha = 0.55f) else Color.Transparent)
            .combinedClickable(onClick = {}, onDoubleClick = onOpen)
            .pointerInput(app.packageName) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        if (event.button == PointerButton.Secondary && event.type == PointerEventType.Press) {
                            val point = event.changes.firstOrNull()?.position
                            if (point != null) {
                                contextMenuOffset = with(density) { DpOffset(point.x.toDp(), point.y.toDp()) }
                            }
                            contextMenuExpanded = true
                        }
                    }
                }
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .padding(horizontal = UiTokens.SpaceMedium, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // App & Package
            Row(
                modifier = Modifier.weight(2.4f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall)
            ) {
                AppAvatar(app = app, icon = icon, size = 34)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = appName,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = AppVisualTokens.Text,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = app.packageName,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                        fontSize = 11.sp,
                        color = AppVisualTokens.Tertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Type
            Row(
                modifier = Modifier.weight(1.1f),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppTypeTag(text = if (app.isSystemApp) tr("app.system_2") else tr("app.user_2"))
                if (app.isDebuggable) {
                    AppTypeTag(text = tr("app.debug"), accent = AppVisualTokens.Primary)
                }
            }

            // Version
            Text(
                text = app.versionName.takeIf { it.isNotBlank() && it != "-" } ?: "-",
                modifier = Modifier.weight(0.85f).padding(end = UiTokens.SpaceSmall),
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                fontSize = 12.sp,
                color = if (app.versionName.isNotBlank() && app.versionName != "-") AppVisualTokens.Text else AppVisualTokens.Tertiary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // Size
            Text(
                text = app.size.takeIf { it.isNotBlank() && it != "-" } ?: "-",
                modifier = Modifier.weight(0.8f),
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                fontSize = 12.sp,
                color = if (app.size.isNotBlank() && app.size != "-") AppVisualTokens.Text else AppVisualTokens.Tertiary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // Status
            Box(modifier = Modifier.weight(0.9f)) {
                StatusPill(isRunning = app.isRunning, isDisabled = app.isDisabled)
            }

            // Actions
            Box(
                modifier = Modifier.weight(0.55f),
                contentAlignment = Alignment.CenterStart
            ) {
                AppActionMenu(
                    app = app,
                    alpha = if (isRowHovered) 1f else 0.6f,
                    onAction = onAction,
                    onCopyPackageName = onCopyPackageName,
                    onRequestDangerAction = onRequestDangerAction
                )
            }
        }

        Box(modifier = Modifier.offset(x = contextMenuOffset.x, y = contextMenuOffset.y)) {
            AppActionDropdownMenu(
                expanded = contextMenuExpanded,
                onDismiss = { contextMenuExpanded = false },
                app = app,
                appName = appName,
                onAction = onAction,
                onCopyPackageName = onCopyPackageName,
                onRequestDangerAction = onRequestDangerAction
            )
        }
    }
}

@Composable
private fun AppActionMenu(
    app: AppInfo,
    onAction: (AdbFunctionType) -> Unit,
    onCopyPackageName: () -> Unit,
    onRequestDangerAction: (AdbFunctionType, String, String) -> Unit,
    alpha: Float = 1f
) {
    var expanded by remember { mutableStateOf(false) }
    val appName = app.appName.takeIf { it.isNotBlank() && it != app.packageName } ?: app.packageName
    val shape = RoundedCornerShape(UiTokens.RadiusMedium)

    Box {
        Box(
            modifier = Modifier
                .size(28.dp)
                .graphicsLayer { this.alpha = alpha }
                .clip(shape)
                .background(AppVisualTokens.Soft.copy(alpha = 0.6f))
                .border(1.dp, AppVisualTokens.Border, shape)
                .clickable { expanded = true },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = IconParkIcons.More,
                contentDescription = tr("app.more_actions"),
                tint = AppVisualTokens.Muted,
                modifier = Modifier.size(UiTokens.IconSmall)
            )
        }

        AppActionDropdownMenu(
            expanded = expanded,
            onDismiss = { expanded = false },
            app = app,
            appName = appName,
            onAction = onAction,
            onCopyPackageName = onCopyPackageName,
            onRequestDangerAction = onRequestDangerAction
        )
    }
}

@Composable
private fun AppActionDropdownMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    app: AppInfo,
    appName: String,
    onAction: (AdbFunctionType) -> Unit,
    onCopyPackageName: () -> Unit,
    onRequestDangerAction: (AdbFunctionType, String, String) -> Unit
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        modifier = Modifier
            .width(185.dp)
            .background(AppVisualTokens.Surface, RoundedCornerShape(UiTokens.RadiusMedium))
            .border(1.dp, AppVisualTokens.Border, RoundedCornerShape(UiTokens.RadiusMedium))
            .padding(vertical = UiTokens.SpaceXSmall)
    ) {
        AppActionMenuItem(
            icon = Icons.Default.ContentCopy,
            text = tr("app.copy_package"),
            iconTint = AppVisualTokens.Primary
        ) {
            onDismiss()
            onCopyPackageName()
        }
        AppActionMenuItem(
            icon = IconParkIcons.Right,
            text = tr("app.open_details"),
            iconTint = AppVisualTokens.Primary
        ) {
            onDismiss()
            onAction(AdbFunctionType.APP_INFO)
        }
        AppActionMenuItem(
            icon = if (app.isRunning) Icons.Default.Stop else Icons.Default.PlayArrow,
            text = if (app.isRunning) tr("app.force_stop") else tr("app.launch_app"),
            iconTint = if (app.isRunning) AppVisualTokens.Warning else AppVisualTokens.Success
        ) {
            onDismiss()
            if (app.isRunning) {
                onRequestDangerAction(
                    AdbFunctionType.FORCE_STOP,
                    tr("app.confirm_force_stop"),
                    tr("app.app_will_be_force_stopped", appName)
                )
            } else {
                onAction(AdbFunctionType.LAUNCH)
            }
        }
        AppActionMenuItem(
            icon = Icons.Default.DeleteSweep,
            text = tr("app.clear_data"),
            iconTint = AppVisualTokens.Primary
        ) {
            onDismiss()
            onRequestDangerAction(
                AdbFunctionType.CLEAR_DATA,
                tr("app.confirm_clear_app_data"),
                tr("app.this_will_clear_local_data_of_this", appName)
            )
        }
        AppActionMenuItem(
            icon = IconParkIcons.Download,
            text = tr("app.export_apk"),
            iconTint = AppVisualTokens.Success
        ) {
            onDismiss()
            onAction(AdbFunctionType.EXPORT_APK)
        }
        AppActionMenuItem(
            icon = Icons.Default.PrivacyTip,
            text = tr("app.view_permissions"),
            iconTint = AppVisualTokens.Primary
        ) {
            onDismiss()
            onAction(AdbFunctionType.APP_INFO)
        }
        HorizontalDivider(
            modifier = Modifier.padding(horizontal = UiTokens.SpaceMedium, vertical = UiTokens.SpaceXSmall),
            color = AppVisualTokens.Divider.copy(alpha = 0.5f)
        )
        AppActionMenuItem(
            icon = Icons.Default.Delete,
            text = tr("app.uninstall_app"),
            iconTint = AppVisualTokens.Danger,
            textColor = AppVisualTokens.Danger
        ) {
            onDismiss()
            onRequestDangerAction(
                AdbFunctionType.UNINSTALL,
                tr("app.confirm_uninstall"),
                tr("app.app_will_be_uninstalled_from_device_continue", appName)
            )
        }
    }
}

@Composable
private fun AppActionMenuItem(
    icon: ImageVector,
    text: String,
    iconTint: Color,
    textColor: Color = AppVisualTokens.Text,
    onClick: () -> Unit
) {
    DropdownMenuItem(
        text = {
            Text(
                text,
                style = MaterialTheme.typography.bodyMedium,
                color = textColor,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Medium
            )
        },
        onClick = onClick,
        leadingIcon = {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(RoundedCornerShape(UiTokens.RadiusSmall))
                    .background(iconTint.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(13.dp))
            }
        },
        contentPadding = PaddingValues(horizontal = UiTokens.SpaceMedium, vertical = 6.dp)
    )
}

@OptIn(ExperimentalComposeUiApi::class, ExperimentalFoundationApi::class)
@Composable
private fun AppGridCard(
    app: AppInfo,
    icon: ImageBitmap?,
    onAction: (AdbFunctionType) -> Unit,
    onCopyPackageName: () -> Unit,
    onRequestDangerAction: (AdbFunctionType, String, String) -> Unit,
    onOpen: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    var contextMenuExpanded by remember { mutableStateOf(false) }
    var contextMenuOffset by remember { mutableStateOf(DpOffset.Zero) }
    val density = LocalDensity.current
    val appName = app.appName.takeIf { it.isNotBlank() && it != app.packageName } ?: app.packageName
    val shape = RoundedCornerShape(UiTokens.RadiusLarge)

    Box(
        modifier = Modifier
            .hoverable(interactionSource)
            .clip(shape)
            .background(if (isHovered) AppVisualTokens.Soft.copy(alpha = 0.5f) else AppVisualTokens.Surface)
            .border(
                1.dp,
                if (isHovered) AppVisualTokens.Primary.copy(alpha = 0.45f) else AppVisualTokens.Border,
                shape
            )

            .pointerInput(app.packageName) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        if (event.button == PointerButton.Secondary && event.type == PointerEventType.Press) {
                            val point = event.changes.firstOrNull()?.position
                            if (point != null) {
                                contextMenuOffset = with(density) { DpOffset(point.x.toDp(), point.y.toDp()) }
                            }
                            contextMenuExpanded = true
                        }
                    }
                }
            }
            .combinedClickable(onClick = { onAction(AdbFunctionType.APP_INFO) }, onDoubleClick = onOpen)
            .padding(UiTokens.SpaceMedium)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Top row: Avatar + Action menu
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppAvatar(app = app, icon = icon, size = 38)
                AppActionMenu(
                    app = app,
                    alpha = if (isHovered) 1f else 0.7f,
                    onAction = onAction,
                    onCopyPackageName = onCopyPackageName,
                    onRequestDangerAction = onRequestDangerAction
                )
            }

            // Middle: Name & Package
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = appName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = AppVisualTokens.Text,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = app.packageName,
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                    fontSize = 11.sp,
                    color = AppVisualTokens.Tertiary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Bottom: Badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                AppTypeTag(text = if (app.isSystemApp) tr("app.system_2") else tr("app.user_2"))
                if (app.isRunning) {
                    StatusPill(isRunning = true)
                } else if (app.size.isNotBlank() && app.size != "-") {
                    Text(
                        text = app.size,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                        color = AppVisualTokens.Tertiary,
                        fontSize = 11.sp
                    )
                } else if (app.versionName.isNotBlank() && app.versionName != "-") {
                    Text(
                        text = "v${app.versionName}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                        color = AppVisualTokens.Tertiary,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Box(modifier = Modifier.offset(x = contextMenuOffset.x, y = contextMenuOffset.y)) {
            AppActionDropdownMenu(
                expanded = contextMenuExpanded,
                onDismiss = { contextMenuExpanded = false },
                app = app,
                appName = appName,
                onAction = onAction,
                onCopyPackageName = onCopyPackageName,
                onRequestDangerAction = onRequestDangerAction
            )
        }
    }
}

@Composable
private fun AppListFooter(count: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = UiTokens.SpaceSmall, start = UiTokens.SpaceXSmall, end = UiTokens.SpaceSmall),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = tr("app.apps_in_total", count),
            style = MaterialTheme.typography.bodySmall,
            color = AppVisualTokens.Tertiary,
            fontSize = 11.5.sp
        )
        Text(
            text = tr("app.right_click_any_item_for_quick_actions"),
            style = MaterialTheme.typography.bodySmall,
            color = AppVisualTokens.Tertiary.copy(alpha = 0.7f),
            fontSize = 11.sp
        )
    }
}

// ── Custom Canvas Empty State Illustrations ─────────────────────────────────

@Composable
private fun NoMatchingAppsIllustration() {
    val warning = QadbTokens.warning
    val muted = QadbTokens.textMuted

    Canvas(modifier = Modifier.size(80.dp, 64.dp)) {
        val w = size.width
        val h = size.height

        val gridSize = 16f
        val gridGap = 6f
        val startX = w * 0.12f
        val startY = h * 0.18f
        val stroke = Stroke(width = 1.5f, cap = StrokeCap.Round)

        for (row in 0..1) {
            for (col in 0..1) {
                val gx = startX + col * (gridSize + gridGap)
                val gy = startY + row * (gridSize + gridGap)
                drawRoundRect(
                    color = muted.copy(alpha = 0.35f),
                    topLeft = Offset(gx, gy),
                    size = Size(gridSize, gridSize),
                    cornerRadius = CornerRadius(4f),
                    style = stroke
                )
            }
        }

        val cx = w * 0.58f
        val cy = h * 0.42f
        val r = w * 0.22f
        val strokeW = 2.4f

        drawCircle(color = warning, radius = r, center = Offset(cx, cy), style = Stroke(width = strokeW, cap = StrokeCap.Round))
        val cos45 = 0.7071f
        val hx = cx + r * cos45
        val hy = cy + r * cos45
        drawLine(color = warning, start = Offset(hx, hy), end = Offset(hx + r * 0.55f, hy + r * 0.55f), strokeWidth = strokeW + 0.8f, cap = StrokeCap.Round)
        val off = r * 0.40f
        drawLine(color = muted, start = Offset(cx - off, cy - off), end = Offset(cx + off, cy + off), strokeWidth = strokeW * 0.8f, cap = StrokeCap.Round)
        drawLine(color = muted, start = Offset(cx - off, cy + off), end = Offset(cx + off, cy - off), strokeWidth = strokeW * 0.8f, cap = StrokeCap.Round)
    }
}

@Composable
private fun AppEmptyState(
    reason: AppListEmptyReason,
    onRefresh: (() -> Unit)? = null,
    onRefreshDevices: () -> Unit,
    onOpenWirelessConnection: () -> Unit,
    onOpenTroubleshooting: () -> Unit
) {
    if (reason == AppListEmptyReason.NO_DEVICE) {
        DeviceRequiredState(
            title = tr("app.no_device_connected"),
            description = tr("app.connect_and_select_a_device_to_view"),
            onRefreshDevices = onRefreshDevices,
            onOpenWirelessConnection = onOpenWirelessConnection,
            onOpenTroubleshooting = onOpenTroubleshooting,
            modifier = Modifier.fillMaxSize()
        )
        return
    }
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceMedium),
            modifier = Modifier.padding(UiTokens.SpaceXXLarge)
        ) {
            NoMatchingAppsIllustration()

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = tr("app.no_matching_apps_found"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = AppVisualTokens.Text,
                textAlign = TextAlign.Center
            )

            Text(
                text = tr("app.try_adjusting_your_search_terms_changing_filter"),
                style = MaterialTheme.typography.bodyMedium,
                color = AppVisualTokens.Muted,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 340.dp)
            )

            if (onRefresh != null) {
                Spacer(modifier = Modifier.height(UiTokens.SpaceSmall))
                Button(
                    onClick = onRefresh,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AppVisualTokens.Primary,
                        contentColor = QadbColors.onPrimary
                    ),
                    shape = RoundedCornerShape(UiTokens.RadiusMedium),
                    modifier = Modifier.height(34.dp)
                ) {
                    Icon(IconParkIcons.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(UiTokens.SpaceSmall))
                    Text(text = tr("app.refresh_app_list"), color = QadbColors.onPrimary, fontSize = 12.5.sp)
                }
            }
        }
    }
}

// ── Detail Page Components ──────────────────────────────────────────────────

private data class DetailTab(
    val title: String,
    val count: Int? = null
)

@Composable
private fun AppDetailPage(
    appInfo: AppInfoData,
    icon: ImageBitmap?,
    onBack: () -> Unit,
    onAction: (AdbFunctionType) -> Unit,
    onCopy: (String) -> Unit,
    onRequestDangerAction: (AdbFunctionType, String, String) -> Unit = { type, _, _ -> onAction(type) },
    modifier: Modifier = Modifier
) {
    val detailTabs = remember(appInfo, com.ludoven.adbtool.util.LocalAppLanguage.current) {
        listOf(
            DetailTab(tr("app.overview")),
            DetailTab(tr("app.permissions"), appInfo.totalPermissionCount.takeIf { it > 0 }),
            DetailTab("Activity", appInfo.activityDetails.size.takeIf { it > 0 }),
            DetailTab("Service", appInfo.serviceDetails.size.takeIf { it > 0 }),
            DetailTab("Receiver", appInfo.receiverDetails.size.takeIf { it > 0 }),
            DetailTab("Provider", appInfo.providerDetails.size.takeIf { it > 0 }),
            DetailTab(tr("app.signature"), appInfo.signatureDetails.size.takeIf { it > 0 })
        )
    }
    var selectedTab by remember { mutableStateOf(detailTabs.first().title) }
    val scrollState = rememberScrollState()

    Box(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(end = UiTokens.SpaceMedium),
            verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceLarge)
        ) {
            // Top Navigation Bar: Back button + Title
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceMedium)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(UiTokens.RadiusMedium))
                        .background(AppVisualTokens.Soft.copy(alpha = 0.6f))
                        .border(1.dp, AppVisualTokens.Border, RoundedCornerShape(UiTokens.RadiusMedium))
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = tr("app.back"),
                        tint = AppVisualTokens.Text,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = tr("app.application_details"),
                        style = MaterialTheme.typography.titleMedium,
                        color = AppVisualTokens.Text,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = appInfo.packageName,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                        fontSize = 11.5.sp,
                        color = AppVisualTokens.Tertiary
                    )
                }
            }

            // Hero Header Card
            DetailHeaderCard(
                appInfo = appInfo,
                icon = icon,
                onAction = onAction,
                onCopy = onCopy,
                onRequestDangerAction = onRequestDangerAction
            )

            // Sub-Tab Navigation Bar
            val tabListState = rememberLazyListState()
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                LazyRow(
                    state = tabListState,
                    horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(detailTabs) { tab ->
                        DetailTabItem(
                            title = tab.title,
                            badgeCount = tab.count,
                            selected = selectedTab == tab.title,
                            onClick = { selectedTab = tab.title }
                        )
                    }
                }
                HorizontalDivider(color = AppVisualTokens.Divider.copy(alpha = 0.5f))
            }

            // Tab Content
            when (selectedTab) {
                tr("app.overview") -> AppInfoDetailContent(appInfo, onCopy)
                tr("app.permissions") -> PermissionDetailContent(appInfo, onCopy)
                "Activity" -> ActivityDetailContent(appInfo, onCopy)
                "Service" -> ServiceDetailContent(appInfo, onCopy)
                "Receiver" -> ReceiverDetailContent(appInfo, onCopy)
                "Provider" -> ProviderDetailContent(appInfo, onCopy)
                tr("app.signature") -> SignatureDetailContent(appInfo, onCopy)
                else -> DetailPlaceholder(selectedTab)
            }
        }

        VerticalScrollbar(
            adapter = rememberScrollbarAdapter(scrollState),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight()
                .width(8.dp)
        )
    }
}

@Composable
private fun DetailHeaderCard(
    appInfo: AppInfoData,
    icon: ImageBitmap?,
    onAction: (AdbFunctionType) -> Unit,
    onCopy: (String) -> Unit,
    onRequestDangerAction: (AdbFunctionType, String, String) -> Unit = { type, _, _ -> onAction(type) }
) {
    FramedStateSurface(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(UiTokens.SpaceLarge),
            verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceLarge)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceLarge),
                verticalAlignment = Alignment.Top
            ) {
                // Left: Avatar + Identity + Meta Pills
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceLarge),
                    verticalAlignment = Alignment.Top
                ) {
                    AppAvatar(
                        app = AppInfo(appName = appInfo.appName.ifBlank { appInfo.packageName }, packageName = appInfo.packageName),
                        icon = icon,
                        size = 56
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Title row
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall)
                        ) {
                            Text(
                                text = appInfo.appName.ifBlank { appInfo.packageName },
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = AppVisualTokens.Text,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            StatusPill(isRunning = appInfo.isRunning)
                            AppTypeTag(text = if (appInfo.isSystemApp) tr("app.system") else tr("app.user"))
                        }

                        // Copyable Package Name pill
                        CopyableCodePill(
                            label = "package:",
                            value = appInfo.packageName,
                            copyText = appInfo.packageName,
                            onCopy = onCopy
                        )

                        // Quick info chips row
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (appInfo.versionName.isNotBlank() && appInfo.versionName != "-") {
                                MetaBadgeChip(
                                    label = "v${appInfo.versionName}" + if (appInfo.versionCode != "-" && appInfo.versionCode.isNotBlank()) " (${appInfo.versionCode})" else ""
                                )
                            }
                            if (appInfo.targetSdk.isNotBlank() && appInfo.targetSdk != "-") {
                                MetaBadgeChip(label = "Target SDK ${appInfo.targetSdk}")
                            }
                            if (appInfo.installLocation.isNotBlank() && appInfo.installLocation != "-") {
                                MetaBadgeChip(label = appInfo.installLocation)
                            }
                        }
                    }
                }

                // Right: Storage usage card
                HeaderStorageUsageCard(
                    appInfo = appInfo,
                    modifier = Modifier.widthIn(min = 250.dp, max = 285.dp)
                )
            }

            // Divider
            HorizontalDivider(color = AppVisualTokens.Divider.copy(alpha = 0.5f))

            // Action toolbar
            DetailActionsPanel(
                appInfo = appInfo,
                onAction = onAction,
                onRequestDangerAction = onRequestDangerAction
            )
        }
    }
}

@Composable
private fun CopyableCodePill(
    label: String,
    value: String,
    copyText: String,
    onCopy: (String) -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    val shape = RoundedCornerShape(UiTokens.RadiusSmall)

    Row(
        modifier = Modifier
            .hoverable(interactionSource)
            .clip(shape)
            .background(if (isHovered) AppVisualTokens.BrandSoft else AppVisualTokens.Soft.copy(alpha = 0.5f))
            .border(
                1.dp,
                if (isHovered) AppVisualTokens.Primary.copy(alpha = 0.4f) else AppVisualTokens.Border,
                shape
            )
            .clickable { onCopy(copyText) }
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
            fontSize = 11.sp,
            color = AppVisualTokens.Muted
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Medium,
            color = if (isHovered) AppVisualTokens.Primary else AppVisualTokens.Text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Icon(
            Icons.Default.ContentCopy,
            contentDescription = tr("app.copy"),
            tint = if (isHovered) AppVisualTokens.Primary else AppVisualTokens.Muted,
            modifier = Modifier.size(12.dp)
        )
    }
}

@Composable
private fun MetaBadgeChip(label: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(UiTokens.RadiusSmall))
            .background(AppVisualTokens.Soft.copy(alpha = 0.4f))
            .border(0.5.dp, AppVisualTokens.Border, RoundedCornerShape(UiTokens.RadiusSmall))
            .padding(horizontal = 7.dp, vertical = 2.5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
            fontSize = 11.sp,
            color = AppVisualTokens.Tertiary
        )
    }
}

@Composable
private fun HeaderStorageUsageCard(
    appInfo: AppInfoData,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall)
    ) {
        Text(
            text = tr("app.storage_breakdown"),
            style = MaterialTheme.typography.labelMedium,
            color = AppVisualTokens.Muted,
            fontWeight = FontWeight.SemiBold
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceMedium),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StorageRing(total = appInfo.totalSize, size = 68.dp, innerSize = 48.dp)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                StorageLegend(AppVisualTokens.Primary, tr("app.app_size"), appInfo.appSize)
                StorageLegend(AppVisualTokens.Warning, tr("app.app_data"), appInfo.dataSize)
                StorageLegend(AppVisualTokens.Muted, tr("app.cache"), appInfo.cacheSize)
                HorizontalDivider(color = AppVisualTokens.Divider.copy(alpha = 0.6f), modifier = Modifier.padding(vertical = 2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = tr("app.total"),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = AppVisualTokens.Text
                    )
                    Text(
                        text = appInfo.totalSize.takeIf { it.isNotBlank() && it != "-" } ?: "-",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                        fontWeight = FontWeight.Bold,
                        color = AppVisualTokens.Primary
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailActionsPanel(
    appInfo: AppInfoData,
    onAction: (AdbFunctionType) -> Unit,
    onRequestDangerAction: (AdbFunctionType, String, String) -> Unit = { type, _, _ -> onAction(type) }
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Main Launch / Stop action button
        DetailActionButton(
            icon = if (appInfo.isRunning) Icons.Default.Stop else Icons.Default.PlayArrow,
            text = if (appInfo.isRunning) tr("app.stop_app") else tr("app.launch_app"),
            tint = QadbColors.onPrimary,
            bgColor = if (appInfo.isRunning) AppVisualTokens.Warning else AppVisualTokens.Primary,
            modifier = Modifier.width(128.dp)
        ) {
            onAction(if (appInfo.isRunning) AdbFunctionType.FORCE_STOP else AdbFunctionType.LAUNCH)
        }

        // Refresh button
        DetailActionButton(
            icon = IconParkIcons.Refresh,
            text = tr("app.refresh"),
            tint = AppVisualTokens.Text,
            bgColor = AppVisualTokens.Soft.copy(alpha = 0.6f),
            modifier = Modifier.width(96.dp)
        ) { onAction(AdbFunctionType.APP_INFO) }

        // Clear Data button
        DetailActionButton(
            icon = Icons.Default.DeleteSweep,
            text = tr("app.clear_data"),
            tint = AppVisualTokens.Text,
            bgColor = AppVisualTokens.Soft.copy(alpha = 0.6f),
            modifier = Modifier.width(116.dp)
        ) {
            onRequestDangerAction(
                AdbFunctionType.CLEAR_DATA,
                tr("app.confirm_clear_data"),
                tr("app.this_will_clear_all_app_data_this")
            )
        }

        // Export APK button
        DetailActionButton(
            icon = IconParkIcons.Download,
            text = tr("app.export_apk"),
            tint = AppVisualTokens.Text,
            bgColor = AppVisualTokens.Soft.copy(alpha = 0.6f),
            modifier = Modifier.width(116.dp)
        ) { onAction(AdbFunctionType.EXPORT_APK) }

        Spacer(modifier = Modifier.weight(1f))

        // Danger uninstall button
        DetailActionButton(
            icon = Icons.Default.Delete,
            text = tr("app.uninstall"),
            tint = AppVisualTokens.Danger,
            bgColor = AppVisualTokens.Danger.copy(alpha = 0.08f),
            modifier = Modifier.width(110.dp)
        ) {
            onRequestDangerAction(
                AdbFunctionType.UNINSTALL,
                tr("app.confirm_uninstall_2"),
                tr("app.this_app_will_be_uninstalled_and_its")
            )
        }
    }
}

@Composable
private fun DetailActionButton(
    icon: ImageVector,
    text: String,
    tint: Color,
    bgColor: Color = MaterialTheme.colorScheme.surface,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(UiTokens.RadiusMedium)
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()

    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .height(34.dp)
            .hoverable(interactionSource),
        shape = shape,
        color = if (enabled) {
            if (isHovered && bgColor.alpha >= 0.9f) bgColor.copy(alpha = 0.88f)
            else if (isHovered) bgColor.copy(alpha = (bgColor.alpha + 0.15f).coerceAtMost(1f))
            else bgColor
        } else AppVisualTokens.Soft,
        border = BorderStroke(
            1.dp,
            if (isHovered && bgColor == AppVisualTokens.Soft.copy(alpha = 0.6f)) AppVisualTokens.Primary.copy(alpha = 0.4f)
            else if (bgColor == AppVisualTokens.Surface || bgColor.alpha < 0.9f) AppVisualTokens.Border
            else bgColor
        )
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = UiTokens.SpaceMedium),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                contentDescription = text,
                tint = if (enabled) tint else AppVisualTokens.Muted.copy(alpha = 0.5f),
                modifier = Modifier.size(14.dp)
            )
            Spacer(Modifier.width(UiTokens.SpaceSmall))
            Text(
                text,
                color = if (enabled) tint else AppVisualTokens.Muted.copy(alpha = 0.5f),
                style = MaterialTheme.typography.bodySmall,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun DetailTabItem(
    title: String,
    badgeCount: Int? = null,
    selected: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()

    Column(
        modifier = Modifier
            .hoverable(interactionSource)
            .clickable(onClick = onClick)
            .padding(horizontal = UiTokens.SpaceMedium, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                color = if (selected) AppVisualTokens.Primary else if (isHovered) AppVisualTokens.Text else AppVisualTokens.Muted,
                style = MaterialTheme.typography.bodyMedium,
                fontSize = 13.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
            )
            if (badgeCount != null && badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(UiTokens.BadgeRadius))
                        .background(
                            if (selected) AppVisualTokens.Primary.copy(alpha = 0.12f)
                            else AppVisualTokens.Soft
                        )
                        .padding(horizontal = 6.dp, vertical = 1.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = badgeCount.toString(),
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) AppVisualTokens.Primary else AppVisualTokens.Muted
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .height(2.5.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(UiTokens.BadgeRadius))
                .background(if (selected) AppVisualTokens.Primary else Color.Transparent)
        )
    }
}

@Composable
private fun AppInfoDetailContent(appInfo: AppInfoData, onCopy: (String) -> Unit) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        if (maxWidth < 980.dp) {
            Column(verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceLarge)) {
                BasicInfoCard(appInfo, onCopy)
                ProcessInfoCard(appInfo)
                PermissionSummaryCard(appInfo)
                OperationLogCard(appInfo)
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceLarge)) {
                Row(horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceLarge)) {
                    BasicInfoCard(appInfo, onCopy, Modifier.weight(1.08f))
                    ProcessInfoCard(appInfo, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceLarge)) {
                    PermissionSummaryCard(appInfo, Modifier.weight(1f))
                    OperationLogCard(appInfo, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun DetailSectionCard(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    FramedStateSurface(
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(UiTokens.SpaceLarge),
            verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceMedium)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = AppVisualTokens.Text
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = AppVisualTokens.Muted
                    )
                }
            }
            content()
        }
    }
}

@Composable
private fun BasicInfoCard(appInfo: AppInfoData, onCopy: (String) -> Unit, modifier: Modifier = Modifier) {
    val infoItems = listOf(
        tr("app.app_name") to (appInfo.appName.ifBlank { appInfo.packageName } to false),
        tr("app.package") to (appInfo.packageName to true),
        tr("app.version_name") to (appInfo.versionName to true),
        tr("app.version_code") to (appInfo.versionCode to true),
        tr("app.min_sdk") to (appInfo.minSdk to true),
        tr("app.target_sdk") to (appInfo.targetSdk to true),
        tr("app.install_location") to (appInfo.installLocation to false),
        tr("app.app_type") to ((if (appInfo.isSystemApp) tr("app.system_app") else tr("app.user_app")) to false),
        tr("app.app_size") to (appInfo.appSize to true),
        tr("app.data_dir") to (appInfo.dataDir to true),
        tr("app.apk_path") to (appInfo.apkPath to true)
    )
    DetailSectionCard(title = tr("app.basic_info"), modifier = modifier) {
        DetailInfoGrid(items = infoItems, onCopy = onCopy)
    }
}

@Composable
private fun DetailInfoGrid(items: List<Pair<String, Pair<String, Boolean>>>, onCopy: (String) -> Unit) {
    val rows = items.chunked(2)
    Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
        rows.forEachIndexed { index, row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceXLarge)
            ) {
                row.forEach { (label, valuePair) ->
                    val (value, isMono) = valuePair
                    DetailInfoGridCell(
                        label = label,
                        value = value,
                        isMono = isMono,
                        onCopy = onCopy,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (row.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
            if (index != rows.lastIndex) {
                HorizontalDivider(color = AppVisualTokens.Divider.copy(alpha = 0.4f))
            }
        }
    }
}

@Composable
private fun DetailInfoGridCell(
    label: String,
    value: String,
    isMono: Boolean = false,
    onCopy: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    val canCopy = isMono && value.isNotBlank() && value != "-"

    Row(
        modifier = modifier
            .heightIn(min = 40.dp)
            .hoverable(interactionSource)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = AppVisualTokens.Muted
            )
            SelectionContainer {
                Text(
                    text = value.ifBlank { "-" },
                    style = if (isMono) MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace) else MaterialTheme.typography.bodySmall,
                    color = AppVisualTokens.Text,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (canCopy && isHovered) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(RoundedCornerShape(UiTokens.RadiusSmall))
                    .background(AppVisualTokens.Soft)
                    .clickable { onCopy(value) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.ContentCopy,
                    contentDescription = tr("app.copy"),
                    tint = AppVisualTokens.Primary,
                    modifier = Modifier.size(13.dp)
                )
            }
        }
    }
}

@Composable
private fun StorageRing(
    total: String,
    size: Dp = 126.dp,
    innerSize: Dp = 92.dp
) {
    val compact = size <= 92.dp
    val normalized = total.takeIf { it.isNotBlank() && it != "-" } ?: "-"
    val valueText = normalized.substringBefore(" ").ifBlank { normalized }
    val unitText = normalized.substringAfter(" ", "")

    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(AppVisualTokens.Selected),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(innerSize)
                .clip(CircleShape)
                .background(AppVisualTokens.Surface),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = if (compact) 2.dp else 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = valueText,
                    style = if (compact) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = AppVisualTokens.Text,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (unitText.isNotBlank()) {
                    Text(
                        text = unitText,
                        style = MaterialTheme.typography.labelSmall,
                        color = AppVisualTokens.Muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun StorageLegend(color: Color, label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(7.dp).background(color, CircleShape))
            Spacer(Modifier.width(UiTokens.SpaceSmall))
            Text(label, style = MaterialTheme.typography.bodySmall, color = AppVisualTokens.Muted)
        }
        Text(value.takeIf { it.isNotBlank() && it != "-" } ?: "-", style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace), color = AppVisualTokens.Text)
    }
}

@Composable
private fun ProcessInfoCard(appInfo: AppInfoData, modifier: Modifier = Modifier) {
    DetailSectionCard(title = tr("app.process_info"), modifier = modifier) {
        DetailInfoRow(tr("app.main_process"), appInfo.packageName, isMono = true)
        DetailInfoRow(tr("app.process_id_pid"), appInfo.processId, isMono = true)
        DetailInfoRow(tr("app.memory_usage"), appInfo.memoryUsage, isMono = true)
        DetailInfoRow(tr("app.status"), if (appInfo.isRunning) tr("app.running") else tr("app.stopped"))
        DetailInfoRow(tr("app.start_time"), appInfo.startTime)
    }
}

@Composable
private fun PermissionSummaryCard(appInfo: AppInfoData, modifier: Modifier = Modifier) {
    DetailSectionCard(title = tr("app.permission_summary"), modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceMedium)
        ) {
            PermissionTile(tr("app.dangerous"), appInfo.dangerousPermissionCount, Icons.Default.GppMaybe, AppVisualTokens.Danger, Modifier.weight(1f))
            PermissionTile(tr("app.privacy"), appInfo.privacyPermissionCount, Icons.Default.Lock, AppVisualTokens.Primary, Modifier.weight(1f))
            PermissionTile(tr("app.normal"), appInfo.normalPermissionCount, IconParkIcons.Info, AppVisualTokens.Muted, Modifier.weight(1f))
            PermissionTile(tr("app.all_2"), appInfo.totalPermissionCount, IconParkIcons.Application, AppVisualTokens.Tertiary, Modifier.weight(1f))
        }
    }
}

@Composable
private fun PermissionTile(
    label: String,
    value: Int,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(UiTokens.RadiusMedium)
    Box(
        modifier = modifier
            .height(76.dp)
            .clip(shape)
            .background(color.copy(alpha = 0.08f))
            .border(1.dp, color.copy(alpha = 0.22f), shape)
            .padding(horizontal = UiTokens.SpaceSmall, vertical = UiTokens.SpaceSmall),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceXSmall, Alignment.CenterVertically)
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(17.dp)
            )
            Text(label, style = MaterialTheme.typography.labelSmall, color = AppVisualTokens.Muted)
            Text(
                value.toString(),
                style = MaterialTheme.typography.titleMedium,
                color = AppVisualTokens.Text,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun OperationLogCard(appInfo: AppInfoData, modifier: Modifier = Modifier) {
    DetailSectionCard(title = tr("app.operation_log"), modifier = modifier) {
        OperationRow(tr("app.installed"), appInfo.firstInstallTime)
        OperationRow(tr("app.updated"), appInfo.lastUpdateTime)
        OperationRow(tr("app.inspected"), tr("app.current_session"))
        OperationRow(tr("app.state"), if (appInfo.isRunning) tr("app.running") else tr("app.stopped"))
    }
}

@Composable
private fun OperationRow(action: String, time: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(AppVisualTokens.Primary.copy(alpha = 0.7f)))
            Text(action, style = MaterialTheme.typography.bodySmall, color = AppVisualTokens.Text)
        }
        Text(time.ifBlank { "-" }, style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace), color = AppVisualTokens.Muted)
    }
}

@Composable
private fun DetailInfoRow(label: String, value: String, isMono: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            modifier = Modifier.width(104.dp),
            style = MaterialTheme.typography.bodySmall,
            color = AppVisualTokens.Muted
        )
        SelectionContainer(modifier = Modifier.weight(1f)) {
            Text(
                text = value.ifBlank { "-" },
                style = if (isMono) MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace) else MaterialTheme.typography.bodySmall,
                color = AppVisualTokens.Text,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PermissionDetailContent(appInfo: AppInfoData, onCopy: (String) -> Unit) {
    var selectedFilter by remember { mutableStateOf(PermissionFilter.ALL) }

    val dangerousKeywords = listOf(
        "CAMERA", "LOCATION", "RECORD_AUDIO", "CONTACTS", "SMS", "PHONE",
        "CALENDAR", "BODY_SENSORS", "STORAGE", "BLUETOOTH"
    )
    val privacyKeywords = listOf("CAMERA", "LOCATION", "RECORD_AUDIO", "CONTACTS", "SMS", "PHONE")

    val filteredPermissions = remember(appInfo.permissionDetails, selectedFilter) {
        when (selectedFilter) {
            PermissionFilter.DANGEROUS -> appInfo.permissionDetails.filter { permission ->
                dangerousKeywords.any { keyword -> permission.contains(keyword) }
            }
            PermissionFilter.PRIVACY -> appInfo.permissionDetails.filter { permission ->
                privacyKeywords.any { keyword -> permission.contains(keyword) }
            }
            PermissionFilter.NORMAL -> appInfo.permissionDetails.filter { permission ->
                dangerousKeywords.none { keyword -> permission.contains(keyword) }
            }
            PermissionFilter.ALL -> appInfo.permissionDetails
        }
    }

    DetailSectionCard(
        title = tr("app.permission_management"),
        subtitle = tr("app.declared_permissions_involve_sensitive_hardware_or_privacy", appInfo.totalPermissionCount, appInfo.dangerousPermissionCount),
        modifier = Modifier.fillMaxWidth()
    ) {
        // Summary metrics
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceMedium)
        ) {
            PermissionTile(tr("app.dangerous"), appInfo.dangerousPermissionCount, Icons.Default.GppMaybe, AppVisualTokens.Danger, Modifier.weight(1f))
            PermissionTile(tr("app.privacy"), appInfo.privacyPermissionCount, Icons.Default.Lock, AppVisualTokens.Primary, Modifier.weight(1f))
            PermissionTile(tr("app.normal"), appInfo.normalPermissionCount, IconParkIcons.Info, AppVisualTokens.Muted, Modifier.weight(1f))
        }

        // Filter pills
        Row(
            horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall),
            modifier = Modifier.fillMaxWidth()
        ) {
            PermissionFilter.entries.forEach { filter ->
                val selected = selectedFilter == filter
                val count = when (filter) {
                    PermissionFilter.ALL -> appInfo.totalPermissionCount
                    PermissionFilter.DANGEROUS -> appInfo.dangerousPermissionCount
                    PermissionFilter.PRIVACY -> appInfo.privacyPermissionCount
                    PermissionFilter.NORMAL -> appInfo.normalPermissionCount
                }
                val shape = RoundedCornerShape(UiTokens.RadiusMedium)
                Box(
                    modifier = Modifier
                        .height(32.dp)
                        .clip(shape)
                        .background(if (selected) AppVisualTokens.BrandSoft else AppVisualTokens.Soft.copy(alpha = 0.4f))
                        .border(
                            1.dp,
                            if (selected) AppVisualTokens.Primary.copy(alpha = 0.45f) else AppVisualTokens.Border,
                            shape
                        )
                        .clickable { selectedFilter = filter }
                        .padding(horizontal = UiTokens.SpaceMedium),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = when (filter) {
                                PermissionFilter.ALL -> tr("app.all_3")
                                PermissionFilter.DANGEROUS -> tr("app.dangerous")
                                PermissionFilter.PRIVACY -> tr("app.privacy")
                                PermissionFilter.NORMAL -> tr("app.normal")
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (selected) AppVisualTokens.Primary else AppVisualTokens.Text,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(UiTokens.BadgeRadius))
                                .background(if (selected) AppVisualTokens.Primary.copy(alpha = 0.15f) else AppVisualTokens.Soft)
                                .padding(horizontal = 5.dp, vertical = 0.5.dp)
                        ) {
                            Text(
                                text = count.toString(),
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) AppVisualTokens.Primary else AppVisualTokens.Muted
                            )
                        }
                    }
                }
            }
        }

        // Permissions items list or empty state
        if (filteredPermissions.isEmpty()) {
            DetailEmptyState(
                illustration = { EmptyPermissionIllustration() },
                title = tr("app.no_permissions_found"),
                subtitle = tr("app.no_permission_entries_matching_current_filter")
            )
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                filteredPermissions.forEach { permission ->
                    val isDangerous = dangerousKeywords.any { permission.contains(it) }
                    val isPrivacy = privacyKeywords.any { permission.contains(it) }
                    DetailPermissionRow(
                        permission = permission,
                        isDangerous = isDangerous,
                        isPrivacy = isPrivacy,
                        onCopy = onCopy
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailPermissionRow(
    permission: String,
    isDangerous: Boolean,
    isPrivacy: Boolean,
    onCopy: (String) -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    val shape = RoundedCornerShape(UiTokens.RadiusMedium)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .hoverable(interactionSource)
            .clip(shape)
            .background(if (isHovered) AppVisualTokens.Soft.copy(alpha = 0.6f) else AppVisualTokens.Soft.copy(alpha = 0.35f))
            .border(
                1.dp,
                if (isHovered) AppVisualTokens.Primary.copy(alpha = 0.35f) else AppVisualTokens.Border,
                shape
            )
            .padding(horizontal = UiTokens.SpaceMedium, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceMedium)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(UiTokens.RadiusSmall))
                    .background(
                        when {
                            isDangerous -> AppVisualTokens.Danger.copy(alpha = 0.12f)
                            isPrivacy -> AppVisualTokens.Primary.copy(alpha = 0.12f)
                            else -> AppVisualTokens.Soft
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when {
                        isDangerous -> Icons.Default.GppMaybe
                        isPrivacy -> Icons.Default.Lock
                        else -> IconParkIcons.Info
                    },
                    contentDescription = null,
                    tint = when {
                        isDangerous -> AppVisualTokens.Danger
                        isPrivacy -> AppVisualTokens.Primary
                        else -> AppVisualTokens.Muted
                    },
                    modifier = Modifier.size(14.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                SelectionContainer {
                    Text(
                        text = permission,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = AppVisualTokens.Text,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (isDangerous) {
                AppTypeTag(text = tr("app.dangerous_2"), accent = AppVisualTokens.Danger)
            } else if (isPrivacy) {
                AppTypeTag(text = tr("app.privacy_2"), accent = AppVisualTokens.Primary)
            }
            if (isHovered) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(RoundedCornerShape(UiTokens.RadiusSmall))
                        .background(AppVisualTokens.Soft)
                        .clickable { onCopy(permission) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.ContentCopy,
                        contentDescription = tr("app.copy"),
                        tint = AppVisualTokens.Primary,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ActivityDetailContent(appInfo: AppInfoData, onCopy: (String) -> Unit) {
    DetailSectionCard(
        title = tr("app.activities"),
        subtitle = tr("app.all_activity_ui_components_for_this_application", appInfo.activityDetails.size),
        modifier = Modifier.fillMaxWidth()
    ) {
        DetailComponentSection(
            items = appInfo.activityDetails,
            type = "Activity",
            icon = IconParkIcons.Application,
            emptyTitle = tr("app.no_activities_found"),
            emptySubtitle = tr("app.no_activity_component_definitions_detected_in_package"),
            onCopy = onCopy
        )
    }
}

@Composable
private fun ServiceDetailContent(appInfo: AppInfoData, onCopy: (String) -> Unit) {
    DetailSectionCard(
        title = tr("app.services"),
        subtitle = tr("app.background_and_bound_service_components_total", appInfo.serviceDetails.size),
        modifier = Modifier.fillMaxWidth()
    ) {
        DetailComponentSection(
            items = appInfo.serviceDetails,
            type = "Service",
            icon = IconParkIcons.Cpu,
            emptyTitle = tr("app.no_services_found"),
            emptySubtitle = tr("app.no_service_components_declared_by_this_application"),
            onCopy = onCopy
        )
    }
}

@Composable
private fun ReceiverDetailContent(appInfo: AppInfoData, onCopy: (String) -> Unit) {
    DetailSectionCard(
        title = tr("app.receivers"),
        subtitle = tr("app.statically_registered_broadcast_receivers_total", appInfo.receiverDetails.size),
        modifier = Modifier.fillMaxWidth()
    ) {
        DetailComponentSection(
            items = appInfo.receiverDetails,
            type = "Receiver",
            icon = IconParkIcons.Wifi,
            emptyTitle = tr("app.no_receivers_found"),
            emptySubtitle = tr("app.no_static_broadcast_receivers_declared_in_package"),
            onCopy = onCopy
        )
    }
}

@Composable
private fun ProviderDetailContent(appInfo: AppInfoData, onCopy: (String) -> Unit) {
    DetailSectionCard(
        title = tr("app.providers"),
        subtitle = tr("app.data_sharing_and_content_providers_total", appInfo.providerDetails.size),
        modifier = Modifier.fillMaxWidth()
    ) {
        DetailComponentSection(
            items = appInfo.providerDetails,
            type = "Provider",
            icon = IconParkIcons.HardDisk,
            emptyTitle = tr("app.no_providers_found"),
            emptySubtitle = tr("app.no_content_providers_declared_by_this_application"),
            onCopy = onCopy
        )
    }
}

@Composable
private fun DetailComponentSection(
    items: List<String>,
    type: String,
    icon: ImageVector,
    emptyTitle: String,
    emptySubtitle: String,
    onCopy: (String) -> Unit
) {
    if (items.isEmpty()) {
        DetailEmptyState(
            illustration = { EmptyComponentIllustration(type) },
            title = emptyTitle,
            subtitle = emptySubtitle
        )
    } else {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items.forEach { item ->
                DetailComponentCard(componentName = item, icon = icon, type = type, onCopy = onCopy)
            }
        }
    }
}

@Composable
private fun DetailComponentCard(
    componentName: String,
    icon: ImageVector,
    type: String,
    onCopy: (String) -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    val shape = RoundedCornerShape(UiTokens.RadiusMedium)
    val simpleName = componentName.substringAfterLast(".").ifBlank { componentName }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .hoverable(interactionSource)
            .clip(shape)
            .background(if (isHovered) AppVisualTokens.Soft.copy(alpha = 0.6f) else AppVisualTokens.Soft.copy(alpha = 0.35f))
            .border(
                1.dp,
                if (isHovered) AppVisualTokens.Primary.copy(alpha = 0.35f) else AppVisualTokens.Border,
                shape
            )
            .padding(horizontal = UiTokens.SpaceMedium, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceMedium)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(UiTokens.RadiusSmall))
                    .background(AppVisualTokens.Primary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = type,
                    tint = AppVisualTokens.Primary,
                    modifier = Modifier.size(14.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = simpleName,
                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.5.sp,
                    color = AppVisualTokens.Text,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                SelectionContainer {
                    Text(
                        text = componentName,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                        fontSize = 11.sp,
                        color = AppVisualTokens.Tertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        if (isHovered) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(RoundedCornerShape(UiTokens.RadiusSmall))
                    .background(AppVisualTokens.Soft)
                    .clickable { onCopy(componentName) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.ContentCopy,
                    contentDescription = tr("app.copy"),
                    tint = AppVisualTokens.Primary,
                    modifier = Modifier.size(13.dp)
                )
            }
        }
    }
}

@Composable
private fun SignatureDetailContent(appInfo: AppInfoData, onCopy: (String) -> Unit) {
    DetailSectionCard(
        title = tr("app.signature_certificates"),
        subtitle = tr("app.digital_signature_certificate_fingerprints_and_verification_data"),
        modifier = Modifier.fillMaxWidth()
    ) {
        if (appInfo.signatureDetails.isEmpty()) {
            DetailEmptyState(
                illustration = { EmptySignatureIllustration() },
                title = tr("app.no_signature_info"),
                subtitle = tr("app.device_did_not_return_signature_certificate_details")
            )
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceMedium)
            ) {
                // Code block for raw signature lines
                val shape = RoundedCornerShape(UiTokens.RadiusMedium)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .background(AppVisualTokens.Soft.copy(alpha = 0.45f))
                        .border(1.dp, AppVisualTokens.Border, shape)
                        .padding(UiTokens.SpaceMedium),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    appInfo.signatureDetails.forEach { line ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SelectionContainer(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = line,
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                                    fontSize = 11.5.sp,
                                    color = AppVisualTokens.Text,
                                    maxLines = 4,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(RoundedCornerShape(UiTokens.RadiusSmall))
                                    .background(AppVisualTokens.Soft)
                                    .clickable { onCopy(line) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.ContentCopy,
                                    contentDescription = tr("app.copy"),
                                    tint = AppVisualTokens.Muted,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ── Dedicated Canvas Illustrations ──────────────────────────────────────────

@Composable
private fun EmptyComponentIllustration(type: String) {
    val brand = AppVisualTokens.Primary
    val muted = AppVisualTokens.Muted

    Canvas(modifier = Modifier.size(88.dp, 68.dp)) {
        val w = size.width
        val h = size.height

        drawRoundRect(
            color = muted.copy(alpha = 0.25f),
            topLeft = Offset(w * 0.12f, h * 0.12f),
            size = Size(w * 0.76f, h * 0.76f),
            cornerRadius = CornerRadius(6f),
            style = Stroke(width = 1.5f)
        )

        drawLine(
            color = muted.copy(alpha = 0.25f),
            start = Offset(w * 0.12f, h * 0.32f),
            end = Offset(w * 0.88f, h * 0.32f),
            strokeWidth = 1.2f
        )

        drawCircle(color = muted.copy(alpha = 0.4f), radius = 2f, center = Offset(w * 0.22f, h * 0.22f))
        drawCircle(color = muted.copy(alpha = 0.3f), radius = 2f, center = Offset(w * 0.29f, h * 0.22f))
        drawCircle(color = muted.copy(alpha = 0.3f), radius = 2f, center = Offset(w * 0.36f, h * 0.22f))

        val cx = w * 0.50f
        val cy = h * 0.60f

        drawLine(
            color = brand.copy(alpha = 0.7f),
            start = Offset(cx - 16f, cy),
            end = Offset(cx - 8f, cy - 8f),
            strokeWidth = 2f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = brand.copy(alpha = 0.7f),
            start = Offset(cx - 16f, cy),
            end = Offset(cx - 8f, cy + 8f),
            strokeWidth = 2f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = muted.copy(alpha = 0.6f),
            start = Offset(cx - 2f, cy + 10f),
            end = Offset(cx + 2f, cy - 10f),
            strokeWidth = 1.8f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = brand.copy(alpha = 0.7f),
            start = Offset(cx + 16f, cy),
            end = Offset(cx + 8f, cy - 8f),
            strokeWidth = 2f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = brand.copy(alpha = 0.7f),
            start = Offset(cx + 16f, cy),
            end = Offset(cx + 8f, cy + 8f),
            strokeWidth = 2f,
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun EmptyPermissionIllustration() {
    val brand = AppVisualTokens.Primary

    Canvas(modifier = Modifier.size(80.dp, 68.dp)) {
        val w = size.width
        val h = size.height

        val cx = w * 0.5f
        val cy = h * 0.48f

        val path = androidx.compose.ui.graphics.Path().apply {
            moveTo(cx, cy - 24f)
            lineTo(cx + 22f, cy - 16f)
            cubicTo(cx + 22f, cy + 8f, cx + 12f, cy + 22f, cx, cy + 28f)
            cubicTo(cx - 12f, cy + 22f, cx - 22f, cy + 8f, cx - 22f, cy - 16f)
            close()
        }

        drawPath(
            path = path,
            color = brand.copy(alpha = 0.10f)
        )
        drawPath(
            path = path,
            color = brand.copy(alpha = 0.65f),
            style = Stroke(width = 1.8f, cap = StrokeCap.Round)
        )

        drawLine(
            color = brand,
            start = Offset(cx - 8f, cy + 2f),
            end = Offset(cx - 2f, cy + 8f),
            strokeWidth = 2.2f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = brand,
            start = Offset(cx - 2f, cy + 8f),
            end = Offset(cx + 9f, cy - 5f),
            strokeWidth = 2.2f,
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun EmptySignatureIllustration() {
    val warning = QadbTokens.warning
    val muted = AppVisualTokens.Muted

    Canvas(modifier = Modifier.size(80.dp, 68.dp)) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.45f

        drawRoundRect(
            color = muted.copy(alpha = 0.3f),
            topLeft = Offset(cx - 24f, cy - 22f),
            size = Size(48f, 44f),
            cornerRadius = CornerRadius(4f),
            style = Stroke(width = 1.5f)
        )

        drawLine(
            color = muted.copy(alpha = 0.4f),
            start = Offset(cx - 16f, cy - 12f),
            end = Offset(cx + 16f, cy - 12f),
            strokeWidth = 1.5f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = muted.copy(alpha = 0.4f),
            start = Offset(cx - 16f, cy - 4f),
            end = Offset(cx + 10f, cy - 4f),
            strokeWidth = 1.5f,
            cap = StrokeCap.Round
        )

        drawCircle(
            color = warning.copy(alpha = 0.8f),
            radius = 9f,
            center = Offset(cx + 14f, cy + 14f)
        )
        drawCircle(
            color = Color.White,
            radius = 4f,
            center = Offset(cx + 14f, cy + 14f)
        )
    }
}

@Composable
private fun DetailEmptyState(
    illustration: @Composable () -> Unit,
    title: String,
    subtitle: String
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = UiTokens.SpaceXXLarge),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall)
        ) {
            illustration()
            Spacer(Modifier.height(4.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = AppVisualTokens.Text,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = AppVisualTokens.Muted,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 340.dp)
            )
        }
    }
}

@Composable
private fun DetailPlaceholder(title: String) {
    DetailSectionCard(title = title, modifier = Modifier.fillMaxWidth().heightIn(min = 280.dp)) {
        Box(
            modifier = Modifier.fillMaxWidth().height(180.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = tr("app.this_category_is_not_parsed_in_current"),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
