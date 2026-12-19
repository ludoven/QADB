package com.ludoven.adbtool.pages

import com.ludoven.adbtool.UiTokens
import com.ludoven.adbtool.QadbColors
import com.ludoven.adbtool.QadbPalette
import com.ludoven.adbtool.ui.icons.IconParkIcons

import com.ludoven.adbtool.ui.mac.*

import adbtool_desktop.composeapp.generated.resources.Res
import adbtool_desktop.composeapp.generated.resources.confirm
import adbtool_desktop.composeapp.generated.resources.tip_title
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.VerticalScrollbar
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollbarAdapter
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.InstallMobile
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.ScreenSearchDesktop
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Wifi
import com.ludoven.adbtool.ui.mac.AlertDialog
import com.ludoven.adbtool.ui.mac.Card
import com.ludoven.adbtool.ui.mac.CardDefaults
import com.ludoven.adbtool.ui.mac.Icon
import com.ludoven.adbtool.ui.mac.MaterialTheme
import com.ludoven.adbtool.ui.mac.OutlinedTextField
import com.ludoven.adbtool.ui.mac.OutlinedTextFieldDefaults
import com.ludoven.adbtool.ui.mac.Scaffold
import com.ludoven.adbtool.ui.mac.Text
import com.ludoven.adbtool.ui.mac.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ludoven.adbtool.entity.AdbFunctionType
import com.ludoven.adbtool.entity.MsgContent
import com.ludoven.adbtool.util.AdbTool
import com.ludoven.adbtool.util.CommandFavoritesManager
import com.ludoven.adbtool.util.CustomCommand
import com.ludoven.adbtool.util.CustomCommandManager
import com.ludoven.adbtool.util.copyPlainTextToClipboard
import com.ludoven.adbtool.util.tr
import com.ludoven.adbtool.util.LocalAppLanguage
import com.ludoven.adbtool.util.LanguageManager
import com.ludoven.adbtool.viewmodel.CommonModel
import com.ludoven.adbtool.viewmodel.BatchDeviceResult
import com.ludoven.adbtool.viewmodel.BatchDeviceStatus
import com.ludoven.adbtool.viewmodel.BatchExecutionUiState
import com.ludoven.adbtool.viewmodel.BatchExecutionViewModel
import com.ludoven.adbtool.widget.InlineStatusBanner
import com.ludoven.adbtool.widget.InlineStatusTone
import java.io.InputStreamReader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

private enum class CommandTrigger {
    DIRECT,
    PACKAGE_INPUT,
    SHELL_INPUT
}

private data class CommandCategoryUi(
    val key: String,
    val label: String,
    val icon: ImageVector
)

private data class CommandItemUi(
    val id: String,
    val title: String,
    val description: String,
    val commandPreview: String,
    val categoryKey: String,
    val icon: ImageVector,
    val iconTint: Color,
    val trigger: CommandTrigger,
    val actionType: AdbFunctionType?,
    val shellCommand: String? = null,
    val hints: List<String> = emptyList()
)

private fun displayCommandTitle(command: CommandItemUi): String {
    return if (command.categoryKey == "tv" && command.title.startsWith("TV ")) {
        command.title.removePrefix("TV ").trim()
    } else {
        command.title
    }
}

internal fun commonCommandRunEnabled(selectedDevice: String?): Boolean =
    !selectedDevice.isNullOrBlank()

internal fun commonBatchCommandSupported(actionType: AdbFunctionType?): Boolean =
    actionType !in setOf(
        AdbFunctionType.INSTALL_APK,
        AdbFunctionType.INSTALL_AND_LAUNCH,
        AdbFunctionType.DEVICE_MIRROR,
        AdbFunctionType.SCREENSHOT,
        AdbFunctionType.SCREEN_RECORD,
        AdbFunctionType.CAPTURE_LOGS
    )

internal fun commonBatchCommandIsDestructive(actionType: AdbFunctionType?): Boolean =
    actionType in setOf(
        AdbFunctionType.REBOOT_DEVICE,
        AdbFunctionType.CLEAR_CACHE_AND_RESTART
    )

private fun CommandItemUi.supportsBatchExecution(): Boolean =
    commonBatchCommandSupported(actionType) && (actionType != null || !shellCommand.isNullOrBlank())

@Composable
@Preview
fun CommonScreen(
    viewModel: CommonModel,
    batchViewModel: BatchExecutionViewModel,
    selectedDevice: String? = null,
    devices: List<String> = emptyList(),
    deviceDisplayNames: Map<String, String> = emptyMap()
) {
    val coroutineScope = rememberCoroutineScope()
    val batchState by batchViewModel.uiState.collectAsState()

    var favoriteIds by remember { mutableStateOf(CommandFavoritesManager.load()) }
    var customCommands by remember { mutableStateOf(CustomCommandManager.load()) }
    var showAddCommandDialog by remember { mutableStateOf(false) }
    var editingCommand by remember { mutableStateOf<CustomCommand?>(null) }

    val categories = remember(LocalAppLanguage.current) {
        listOf(
            CommandCategoryUi("all", tr("common.all"), Icons.Default.Tune),
            CommandCategoryUi("favorites", tr("common.favorites"), Icons.Default.Bookmark),
            CommandCategoryUi("device", tr("common.device"), IconParkIcons.Home),
            CommandCategoryUi("app", tr("common.apps"), Icons.Default.InstallMobile),
            CommandCategoryUi("file", tr("common.files"), IconParkIcons.Folder),
            CommandCategoryUi("input", tr("common.input"), Icons.Default.Edit),
            CommandCategoryUi("screen", tr("common.screen"), IconParkIcons.Camera),
            CommandCategoryUi("network", tr("common.network"), IconParkIcons.Wifi),
            CommandCategoryUi("log", tr("common.logs"), Icons.Default.Memory),
            CommandCategoryUi("tv", tr("common.tv"), IconParkIcons.CastScreen)
        )
    }

    val allCommands = rememberCommandLibrary()

    val mergedCommands = remember(allCommands, customCommands) {
        val builtin = allCommands
        val custom = customCommands.map { cmd ->
            CommandItemUi(
                id = cmd.id,
                title = cmd.title,
                description = cmd.description,
                commandPreview = cmd.commandPreview,
                categoryKey = cmd.categoryKey,
                icon = IconParkIcons.Code,
                iconTint = QadbPalette.Blue,
                trigger = if (cmd.shellCommand.isNotBlank()) CommandTrigger.SHELL_INPUT else CommandTrigger.DIRECT,
                actionType = null,
                shellCommand = cmd.shellCommand.takeIf { it.isNotBlank() },
                hints = emptyList()
            )
        }
        builtin + custom
    }

    var selectedCategory by remember { mutableStateOf("all") }
    var searchKeyword by remember { mutableStateOf("") }
    var selectedCommandId by remember { mutableStateOf(mergedCommands.firstOrNull()?.id.orEmpty()) }
    var packageNameInput by remember { mutableStateOf("com.example.app") }
    var shellCommandInput by remember { mutableStateOf("getprop") }
    var textInput by remember { mutableStateOf("hello") }
    var executionResult by remember { mutableStateOf<String?>(null) }
    var showRebootConfirm by remember { mutableStateOf(false) }
    var pendingRebootCommand by remember { mutableStateOf<CommandItemUi?>(null) }
    var batchMode by remember { mutableStateOf(false) }
    var batchDevicesExpanded by remember { mutableStateOf(true) }
    var selectedBatchDeviceIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var showBatchConfirm by remember { mutableStateOf(false) }
    var pendingBatchCommand by remember { mutableStateOf<CommandItemUi?>(null) }

    LaunchedEffect(devices) {
        selectedBatchDeviceIds = selectedBatchDeviceIds.intersect(devices.toSet())
    }

    val filteredCommands by remember(mergedCommands, selectedCategory, searchKeyword, favoriteIds) {
        derivedStateOf {
            val keyword = searchKeyword.trim().lowercase()
            mergedCommands.filter { command ->
                val matchCategory = when (selectedCategory) {
                    "all" -> true
                    "favorites" -> command.id in favoriteIds
                    else -> command.categoryKey == selectedCategory
                }
                val matchKeyword = keyword.isBlank() ||
                    command.title.lowercase().contains(keyword) ||
                    command.description.lowercase().contains(keyword) ||
                    command.commandPreview.lowercase().contains(keyword)
                matchCategory && matchKeyword
            }
        }
    }

    LaunchedEffect(filteredCommands, selectedCommandId) {
        if (filteredCommands.isEmpty()) {
            selectedCommandId = ""
        } else if (filteredCommands.none { it.id == selectedCommandId }) {
            selectedCommandId = filteredCommands.first().id
        }
    }

    val selectedCommand = filteredCommands.firstOrNull { it.id == selectedCommandId }
        ?: mergedCommands.firstOrNull { it.id == selectedCommandId }
        ?: filteredCommands.firstOrNull()
        ?: mergedCommands.firstOrNull()

    val resolvedCommandPreview by remember(selectedCommand, selectedDevice, packageNameInput, shellCommandInput, textInput) {
        derivedStateOf {
            if (selectedCommand == null) return@derivedStateOf ""
            when (selectedCommand.trigger) {
                CommandTrigger.PACKAGE_INPUT -> {
                    val pkg = packageNameInput.trim().ifEmpty { "com.example.app" }
                    when (selectedCommand.actionType) {
                        AdbFunctionType.LAUNCH_APP_BY_PACKAGE ->
                            "adb shell monkey -p $pkg -c android.intent.category.LAUNCHER 1"
                        AdbFunctionType.STOP_APP_BY_PACKAGE ->
                            "adb shell am force-stop $pkg"
                        AdbFunctionType.CLEAR_CACHE_AND_RESTART ->
                            "adb shell pm clear $pkg && adb shell monkey -p $pkg -c android.intent.category.LAUNCHER 1"
                        else -> selectedCommand.commandPreview
                            .replace("{package}", pkg)
                            .replace("{text}", textInput.trim())
                    }
                }

                CommandTrigger.SHELL_INPUT -> {
                    if (!selectedCommand.shellCommand.isNullOrBlank()) {
                        "adb shell ${selectedCommand.shellCommand
                            .replace("{package}", packageNameInput.trim())
                            .replace("{text}", textInput.trim())}"
                    } else {
                        val shell = shellCommandInput.trim().ifEmpty { "getprop" }
                        "adb shell $shell"
                    }
                }

                CommandTrigger.DIRECT -> {
                    if (selectedCommand.actionType == AdbFunctionType.INPUT_TEXT) {
                        val text = textInput.ifEmpty { "hello" }
                        "adb shell input text \"$text\""
                    } else if (selectedCommand.id.startsWith("custom_")) {
                        resolvedCustomAdbPreview(
                            rawCommand = selectedCommand.commandPreview,
                            deviceId = selectedDevice,
                            packageName = packageNameInput,
                            text = textInput
                        )
                    } else {
                        selectedCommand.commandPreview
                            .replace("{package}", packageNameInput.trim())
                            .replace("{text}", textInput.trim())
                    }
                }
            }
        }
    }

    fun copyCommand(command: String) {
        copyPlainTextToClipboard(command)
    }

    suspend fun executeCommandOnDevice(
        command: CommandItemUi,
        deviceId: String,
        packageNameInput: String,
        shellCommandInput: String,
        textInput: String
    ): AdbTool.AdbResult {
        return when (command.trigger) {
            CommandTrigger.PACKAGE_INPUT -> {
                val pkg = packageNameInput.trim()
                when (command.actionType) {
                    AdbFunctionType.LAUNCH_APP_BY_PACKAGE -> AdbTool.startAppAsync(pkg, deviceId)
                    AdbFunctionType.STOP_APP_BY_PACKAGE -> AdbTool.stopAppAsync(pkg, deviceId)
                    AdbFunctionType.CLEAR_CACHE_AND_RESTART -> {
                        val cleared = AdbTool.clearAppDataAsync(pkg, deviceId)
                        if (cleared.success) AdbTool.startAppAsync(pkg, deviceId) else cleared
                    }
                    else -> AdbTool.AdbResult(false, "", "Unsupported package action: ${command.actionType}")
                }
            }

            CommandTrigger.SHELL_INPUT -> {
                val shell = (command.shellCommand ?: shellCommandInput.trim())
                    .replace("{package}", packageNameInput.trim())
                    .replace("{text}", textInput.trim())
                AdbTool.execShellAsync(shell, deviceId)
            }

            CommandTrigger.DIRECT -> {
                if (!command.shellCommand.isNullOrBlank()) {
                    val shell = command.shellCommand
                        .replace("{package}", packageNameInput.trim())
                        .replace("{text}", textInput.trim())
                    return AdbTool.execShellAsync(shell, deviceId)
                }

                when (command.actionType) {
                    null -> {
                        val args = customAdbArgs(
                            rawCommand = command.commandPreview,
                            deviceId = deviceId,
                            packageName = packageNameInput,
                            text = textInput
                        )
                        if (args.isEmpty()) {
                            AdbTool.AdbResult(false, "", "ADB command cannot be empty")
                        } else {
                            AdbTool.execAdbAsync(*args.toTypedArray())
                        }
                    }

                    AdbFunctionType.INPUT_TEXT -> AdbTool.execShellAsync(
                        AdbTool.buildShellCommand("input", "text", textInput),
                        deviceId
                    )

                    else -> viewModel.executeAdbActionOnDevice(command.actionType, deviceId)
                }
            }
        }
    }

    fun executeCommand(command: CommandItemUi) {
        if (batchMode) {
            if (!command.supportsBatchExecution()) {
                executionResult = tr("common.this_command_is_not_supported_in_batch")
                return
            }
            if (selectedBatchDeviceIds.isEmpty()) {
                executionResult = tr("common.failed_select_at_least_one_device")
                return
            }
            if (command.trigger == CommandTrigger.PACKAGE_INPUT && packageNameInput.isBlank()) {
                executionResult = tr("common.failed_package_name_cannot_be_empty")
                return
            }
            if (command.trigger == CommandTrigger.SHELL_INPUT &&
                (command.shellCommand ?: shellCommandInput).isBlank()
            ) {
                executionResult = tr("common.failed_shell_command_cannot_be_empty")
                return
            }
            if (command.actionType == AdbFunctionType.INPUT_TEXT && textInput.isBlank()) {
                executionResult = tr("common.failed_input_text_cannot_be_empty")
                return
            }
            pendingBatchCommand = command
            showBatchConfirm = true
            executionResult = tr("common.awaiting_batch_confirmation")
            return
        }
        if (!commonCommandRunEnabled(selectedDevice)) {
            executionResult = tr("common.failed_no_device_selected")
            return
        }
        executionResult = tr("common.running")

        coroutineScope.launch {
            runCatching {
                when (command.trigger) {
                    CommandTrigger.PACKAGE_INPUT -> {
                        val pkg = packageNameInput.trim()
                        if (pkg.isBlank()) {
                            executionResult = tr("common.failed_package_name_cannot_be_empty")
                            return@launch
                        }
                        val success = withContext(Dispatchers.IO) {
                            when (command.actionType) {
                                AdbFunctionType.LAUNCH_APP_BY_PACKAGE -> AdbTool.startApp(pkg)
                                AdbFunctionType.STOP_APP_BY_PACKAGE -> AdbTool.stopApp(pkg)
                                AdbFunctionType.CLEAR_CACHE_AND_RESTART -> {
                                    val cleared = AdbTool.clearAppData(pkg)
                                    cleared && AdbTool.startApp(pkg)
                                }
                                else -> false
                            }
                        }
                        executionResult = if (success) {
                            "${tr("common.success")}：$resolvedCommandPreview"
                        } else {
                            "${tr("common.failed")}：$resolvedCommandPreview"
                        }
                    }

                    CommandTrigger.SHELL_INPUT -> {
                        val shell = (command.shellCommand ?: shellCommandInput.trim())
                            .replace("{package}", packageNameInput.trim())
                            .replace("{text}", textInput.trim())
                        if (shell.isBlank()) {
                            executionResult = tr("common.failed_shell_command_cannot_be_empty")
                            return@launch
                        }
                        val output = withContext(Dispatchers.IO) {
                            AdbTool.execShell(shell)
                        }
                        executionResult = output.ifBlank { tr("common.done_no_output") }
                    }

                    CommandTrigger.DIRECT -> {
                        if (!command.shellCommand.isNullOrBlank()) {
                            val resolvedShell = command.shellCommand
                                .replace("{package}", packageNameInput.trim())
                                .replace("{text}", textInput.trim())
                            val output = withContext(Dispatchers.IO) {
                                AdbTool.execShell(resolvedShell)
                            }
                            executionResult = output.ifBlank { tr("common.done_no_output") }
                            return@launch
                        }

                        when (command.actionType) {
                            null -> {
                                val args = customAdbArgs(
                                    rawCommand = command.commandPreview,
                                    deviceId = selectedDevice,
                                    packageName = packageNameInput,
                                    text = textInput
                                )
                                if (args.isEmpty()) {
                                    executionResult = tr("common.failed_adb_command_cannot_be_empty")
                                    return@launch
                                }
                                val result = withContext(Dispatchers.IO) {
                                    AdbTool.execAdbAsync(*args.toTypedArray())
                                }
                                executionResult = AdbTool.outputText(result).ifBlank {
                                    tr("common.done_no_output")
                                }
                            }

                            AdbFunctionType.INPUT_TEXT -> {
                                val input = textInput
                                if (input.isBlank()) {
                                    executionResult = tr("common.failed_input_text_cannot_be_empty")
                                    return@launch
                                }
                                val success = withContext(Dispatchers.IO) {
                                    AdbTool.inputText(input)
                                }
                                executionResult = if (success) {
                                    "${tr("common.success")}：$resolvedCommandPreview"
                                } else {
                                    "${tr("common.failed")}：$resolvedCommandPreview"
                                }
                            }

                            AdbFunctionType.VIEW_CURRENT_ACTIVITY -> {
                                val output = withContext(Dispatchers.IO) {
                                    AdbTool.execShell("dumpsys window | grep mCurrentFocus")
                                }
                                executionResult = output.ifBlank { tr("common.done_no_output") }
                            }

                            AdbFunctionType.KEY_BACK -> {
                                withContext(Dispatchers.IO) { AdbTool.execShell("input keyevent 4") }
                                executionResult = "${tr("common.success")}：$resolvedCommandPreview"
                            }

                            AdbFunctionType.KEY_HOME -> {
                                withContext(Dispatchers.IO) { AdbTool.execShell("input keyevent 3") }
                                executionResult = "${tr("common.success")}：$resolvedCommandPreview"
                            }

                            AdbFunctionType.NETWORK_STATUS -> {
                                val output = withContext(Dispatchers.IO) { AdbTool.execShell("dumpsys connectivity") }
                                executionResult = output.ifBlank { tr("common.done_no_output") }
                            }

                            AdbFunctionType.REBOOT_DEVICE -> {
                                showRebootConfirm = true
                                pendingRebootCommand = command
                                executionResult = tr("common.awaiting_confirmation")
                                return@launch
                            }

                            AdbFunctionType.DEVELOPER_OPTIONS -> {
                                withContext(Dispatchers.IO) {
                                    AdbTool.execShell("am start -a android.settings.APPLICATION_DEVELOPMENT_SETTINGS")
                                }
                                executionResult = "${tr("common.success")}：$resolvedCommandPreview"
                            }

                            else -> {
                                command.actionType?.let(viewModel::executeAdbAction)
                                executionResult = tr("common.triggered_nsee_the_bottom_notification_for_details", resolvedCommandPreview)
                            }
                        }
                    }
                }
            }.onFailure { error ->
                executionResult = tr("common.error") + "：${error.message ?: tr("common.unknown_error")}"
            }
        }
    }

    Scaffold(containerColor = Color.Transparent) { _ ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = UiTokens.PagePaddingCompact, vertical = UiTokens.SectionSpacingCompact),
            verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceMedium)
        ) {
            CommandCenterHeader(
                searchKeyword = searchKeyword,
                onSearchKeywordChange = { searchKeyword = it },
                categories = categories,
                selectedCategory = selectedCategory,
                onCategorySelected = { selectedCategory = it },
                onAddCommand = { showAddCommandDialog = true },
                batchMode = batchMode,
                onBatchModeChange = { enabled ->
                    batchMode = enabled
                    if (enabled && selectedBatchDeviceIds.isEmpty()) {
                        selectedBatchDeviceIds = selectedDevice?.takeIf { it in devices }?.let(::setOf).orEmpty()
                    }
                }
            )

            if (!batchMode && !commonCommandRunEnabled(selectedDevice)) {
                InlineStatusBanner(
                    text = tr("common.no_device_is_selected_commands_can_be"),
                    tone = InlineStatusTone.Warning,
                    icon = IconParkIcons.Info
                )
            }

            if (batchMode) {
                BatchDeviceSelector(
                    devices = devices,
                    deviceDisplayNames = deviceDisplayNames,
                    selectedDeviceIds = selectedBatchDeviceIds,
                    expanded = batchDevicesExpanded,
                    onExpandedChange = { batchDevicesExpanded = it },
                    onSelectionChange = { selectedBatchDeviceIds = it }
                )
            }

            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceMedium)
            ) {
                CommandLibraryPanel(
                    commands = filteredCommands,
                    selectedCommandId = selectedCommandId,
                    favoriteIds = favoriteIds,
                    onSelectCommand = { selectedCommandId = it.id },
                    onToggleFavorite = { cmd ->
                        favoriteIds = CommandFavoritesManager.toggle(cmd.id)
                    },
                    onEditCustomCommand = { cmd ->
                        val cc = customCommands.firstOrNull { it.id == cmd.id }
                        if (cc != null) editingCommand = cc
                    },
                    onDeleteCustomCommand = { cmd ->
                        customCommands = CustomCommandManager.remove(cmd.id)
                        if (selectedCommandId == cmd.id) {
                            selectedCommandId = mergedCommands.firstOrNull { it.id != cmd.id }?.id.orEmpty()
                        }
                    },
                    modifier = Modifier.width(330.dp)
                )

                CommandDetailPanel(
                    selectedCommand = selectedCommand,
                    resolvedCommandPreview = resolvedCommandPreview,
                    selectedDevice = selectedDevice,
                    packageNameInput = packageNameInput,
                    onPackageNameInputChange = { packageNameInput = it },
                    shellCommandInput = shellCommandInput,
                    onShellCommandInputChange = { shellCommandInput = it },
                    textInput = textInput,
                    onTextInputChange = { textInput = it },
                    executionResult = executionResult ?: tr("common.ready"),
                    onCopyCommand = ::copyCommand,
                    onClearResult = { executionResult = null },
                    onExecuteCommand = ::executeCommand,
                    canRunCommand = if (batchMode) {
                        selectedBatchDeviceIds.isNotEmpty() && selectedCommand?.supportsBatchExecution() == true
                    } else {
                        commonCommandRunEnabled(selectedDevice)
                    },
                    modifier = Modifier.weight(1f)
                )

                if (batchState.visible) {
                    BatchResultPanel(
                        state = batchState,
                        deviceDisplayNames = deviceDisplayNames,
                        onRetryFailed = batchViewModel::retryFailed,
                        onClose = batchViewModel::closePanel,
                        modifier = Modifier.widthIn(min = 320.dp, max = 400.dp)
                    )
                }
            }
        }
    }

    if (showBatchConfirm) {
        val command = pendingBatchCommand
        val destructive = commonBatchCommandIsDestructive(command?.actionType)
        AlertDialog(
            onDismissRequest = {
                showBatchConfirm = false
                pendingBatchCommand = null
            },
            title = {
                Text(command?.let(::displayCommandTitle) ?: tr("common.batch_execution"))
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall)) {
                    Text(
                        if (destructive) {
                            tr("common.this_cannot_be_undone_and_will_affect", selectedBatchDeviceIds.size)
                        } else {
                            tr("common.run_on_devices", selectedBatchDeviceIds.size)
                        },
                        color = if (destructive) QadbColors.danger else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        resolvedCommandPreview,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    selectedBatchDeviceIds.forEach { deviceId ->
                        Text("• ${deviceDisplayNames[deviceId] ?: deviceId}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val confirmedCommand = pendingBatchCommand ?: return@TextButton
                        val targets = selectedBatchDeviceIds.toList()
                        val confirmedPackageName = packageNameInput
                        val confirmedShellCommand = shellCommandInput
                        val confirmedText = textInput
                        showBatchConfirm = false
                        pendingBatchCommand = null
                        executionResult = tr("common.batch_running")
                        batchViewModel.execute(
                            commandTitle = displayCommandTitle(confirmedCommand),
                            commandPreview = resolvedCommandPreview,
                            deviceIds = targets
                        ) { deviceId ->
                            executeCommandOnDevice(
                                confirmedCommand, deviceId,
                                confirmedPackageName, confirmedShellCommand, confirmedText
                            )
                        }
                    },
                    modifier = if (destructive) {
                        Modifier.background(QadbColors.danger.copy(alpha = 0.12f), RoundedCornerShape(UiTokens.RadiusSmall))
                    } else Modifier
                ) {
                    Text(
                        tr("common.run"),
                        color = if (destructive) QadbColors.danger else MaterialTheme.colorScheme.primary
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showBatchConfirm = false
                    pendingBatchCommand = null
                    executionResult = tr("common.cancelled")
                }) { Text(tr("common.cancel")) }
            },
            containerColor = MaterialTheme.colorScheme.surface
        )
    }

    if (showRebootConfirm) {
        AlertDialog(
            onDismissRequest = {
                showRebootConfirm = false
                pendingRebootCommand = null
            },
            title = { Text(tr("common.confirm_device_reboot")) },
            text = {
                Text(
                    tr("common.the_connected_device_will_reboot_unsaved_data")
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val rebootShell = pendingRebootCommand?.shellCommand ?: "reboot"
                    val rebootPreview = pendingRebootCommand?.commandPreview ?: "adb shell reboot"
                    showRebootConfirm = false
                    executionResult = tr("common.running")
                    coroutineScope.launch {
                        runCatching {
                            withContext(Dispatchers.IO) { AdbTool.execShell(rebootShell) }
                        }.onSuccess {
                            executionResult = "${tr("common.success")}：$rebootPreview"
                        }.onFailure {
                            executionResult = "${tr("common.failed")}：${it.message}"
                        }
                        pendingRebootCommand = null
                    }
                }) { Text(tr("common.reboot")) }
            },
            dismissButton = {
                TextButton(onClick = {
                    showRebootConfirm = false
                    pendingRebootCommand = null
                    executionResult = tr("common.cancelled")
                }) {
                    Text(tr("common.cancel"))
                }
            },
            containerColor = MaterialTheme.colorScheme.surface
        )
    }

    if (showAddCommandDialog || editingCommand != null) {
        CustomCommandDialog(
            initialCommand = editingCommand,
            onDismiss = {
                showAddCommandDialog = false
                editingCommand = null
            },
            onConfirm = { cmd ->
                val savedCommands = if (editingCommand != null) {
                    CustomCommandManager.update(cmd)
                } else {
                    CustomCommandManager.add(cmd)
                }
                if (editingCommand != null) {
                    customCommands = savedCommands
                    selectedCommandId = cmd.id
                } else {
                    customCommands = savedCommands
                    selectedCommandId = cmd.id
                    selectedCategory = "all"
                }
                showAddCommandDialog = false
                editingCommand = null
            }
        )
    }

}

@Composable
private fun rememberCommandLibrary(): List<CommandItemUi> {
    val language = LocalAppLanguage.current
    return remember(language) {
        loadCommandLibraryFromConfig(language).ifEmpty { fallbackCommands() }
    }
}

private fun loadCommandLibraryFromConfig(language: LanguageManager.Language): List<CommandItemUi> {
    val fileName = if (language == LanguageManager.Language.ENGLISH) "adb_commands_en.json" else "adb_commands.json"
    val stream = CommonModel::class.java.classLoader?.getResourceAsStream(fileName)
        ?: CommonModel::class.java.getResourceAsStream("/$fileName")
        ?: Thread.currentThread().contextClassLoader?.getResourceAsStream(fileName)
        ?: ClassLoader.getSystemResourceAsStream(fileName)
        ?: return emptyList()

    val jsonText = InputStreamReader(stream, Charsets.UTF_8).use { it.readText() }
    val root = runCatching { Json.parseToJsonElement(jsonText).jsonArray }.getOrElse { return emptyList() }

    return root.mapNotNull { entry ->
        val obj = entry.jsonObject
        val id = obj["id"]?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null
        val title = obj["title"]?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null
        val description = obj["description"]?.jsonPrimitive?.contentOrNull ?: ""
        val commandPreview = obj["commandPreview"]?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null
        val categoryKey = obj["category"]?.jsonPrimitive?.contentOrNull ?: "device"
        val iconKey = obj["icon"]?.jsonPrimitive?.contentOrNull ?: "info"
        val color = parseColor(obj["color"]?.jsonPrimitive?.contentOrNull)
        val trigger = obj["trigger"]?.jsonPrimitive?.contentOrNull
            ?.let { runCatching { CommandTrigger.valueOf(it) }.getOrNull() }
            ?: CommandTrigger.DIRECT
        val actionType = obj["actionType"]?.jsonPrimitive?.contentOrNull
            ?.takeIf { it.isNotBlank() }
            ?.let { runCatching { AdbFunctionType.valueOf(it) }.getOrNull() }
        val shellCommand = obj["shellCommand"]?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() }
        val hints = obj["hints"]?.jsonArray?.mapNotNull { it.jsonPrimitive.contentOrNull } ?: emptyList()

        CommandItemUi(
            id = id,
            title = title,
            description = description,
            commandPreview = commandPreview,
            categoryKey = categoryKey,
            icon = resolveIcon(iconKey),
            iconTint = color,
            trigger = trigger,
            actionType = actionType,
            shellCommand = shellCommand,
            hints = hints
        )
    }
}

private fun parseColor(raw: String?): Color {
    if (raw.isNullOrBlank()) return QadbPalette.Blue
    return runCatching {
        val hex = raw.removePrefix("#")
        val value = when (hex.length) {
            6 -> 0xFF000000 or hex.toLong(16)
            8 -> hex.toLong(16)
            else -> 0xFF3D73FF
        }
        Color(value)
    }.getOrDefault(QadbPalette.Blue)
}

private fun resolveIcon(iconKey: String): ImageVector = when (iconKey) {
    "visibility" -> Icons.Default.Visibility
    "install" -> Icons.Default.InstallMobile
    "play" -> Icons.Default.PlayArrow
    "stop" -> Icons.Default.Stop
    "delete" -> Icons.Default.DeleteSweep
    "code" -> IconParkIcons.Code
    "edit" -> Icons.Default.Edit
    "back" -> IconParkIcons.Close
    "home" -> IconParkIcons.Home
    "camera" -> IconParkIcons.Camera
    "screen" -> IconParkIcons.CastScreen
    "log" -> Icons.Default.Memory
    "folder" -> IconParkIcons.Folder
    "wifi" -> IconParkIcons.Wifi
    "reboot" -> Icons.Default.RestartAlt
    else -> IconParkIcons.Info
}

private fun categoryIconFor(categoryKey: String): ImageVector = when (categoryKey) {
    "device" -> IconParkIcons.Home
    "app" -> Icons.Default.InstallMobile
    "file" -> IconParkIcons.Folder
    "input" -> Icons.Default.Edit
    "screen" -> IconParkIcons.Camera
    "network" -> IconParkIcons.Wifi
    "log" -> Icons.Default.Memory
    "tv" -> IconParkIcons.CastScreen
    else -> IconParkIcons.Info
}

private fun deviceDisplayLabel(selectedDevice: String?): String {
    return selectedDevice?.takeIf { it.isNotBlank() }
        ?: tr("common.no_device_selected")
}

internal fun customAdbArgs(
    rawCommand: String,
    deviceId: String?,
    packageName: String,
    text: String
): List<String> {
    val resolved = rawCommand
        .replace("{package}", packageName.trim())
        .replace("{text}", text.trim())
        .trim()
    if (resolved.isBlank()) return emptyList()

    val tokens = tokenizeCommandLine(resolved).let { parts ->
        if (parts.firstOrNull() == "adb") parts.drop(1) else parts
    }
    if (tokens.isEmpty()) return emptyList()

    val hasExplicitDevice = tokens.withIndex().any { (index, token) ->
        token == "-d" ||
            token == "-e" ||
            token == "--one-device" ||
            token == "--serial" ||
            token.startsWith("--serial=") ||
            (token == "-s" && index + 1 < tokens.size)
    }

    return if (!hasExplicitDevice && customAdbSubcommandUsesSelectedDevice(tokens) && !deviceId.isNullOrBlank()) {
        listOf("-s", deviceId.trim()) + tokens
    } else {
        tokens
    }
}

internal fun resolvedCustomAdbPreview(
    rawCommand: String,
    deviceId: String?,
    packageName: String,
    text: String
): String {
    val args = customAdbArgs(rawCommand, deviceId, packageName, text)
    return if (args.isEmpty()) {
        "adb"
    } else {
        "adb ${args.joinToString(" ")}"
    }
}

private fun customAdbSubcommandUsesSelectedDevice(args: List<String>): Boolean {
    val firstCommand = args.firstOrNull { !it.startsWith("-") } ?: return true
    return firstCommand !in setOf(
        "connect",
        "disconnect",
        "devices",
        "help",
        "kill-server",
        "reconnect",
        "start-server",
        "version"
    )
}

private fun tokenizeCommandLine(input: String): List<String> {
    val regex = Regex("\"([^\"]*)\"|'([^']*)'|([^\\s]+)")
    return regex.findAll(input)
        .mapNotNull { match ->
            match.groups[1]?.value
                ?: match.groups[2]?.value
                ?: match.groups[3]?.value
        }
        .toList()
}

private fun commandItemAccentColor(index: Int): Color = listOf(
    QadbPalette.Blue,
    QadbPalette.Purple,
    QadbPalette.Orange,
    QadbPalette.Green
)[index.mod(4)]

private fun fallbackCommands(): List<CommandItemUi> = listOf(
    CommandItemUi(
        id = "fallback_shell",
        title = tr("common.run_shell_command"),
        description = tr("common.fallback_command_when_config_loading_fails"),
        commandPreview = "adb shell getprop",
        categoryKey = "device",
        icon = IconParkIcons.Code,
        iconTint = QadbPalette.Blue,
        trigger = CommandTrigger.SHELL_INPUT,
        actionType = AdbFunctionType.OPEN_SHELL
    )
)

@Composable
private fun BatchDeviceSelector(
    devices: List<String>,
    deviceDisplayNames: Map<String, String>,
    selectedDeviceIds: Set<String>,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onSelectionChange: (Set<String>) -> Unit
) {
    Card(
        shape = RoundedCornerShape(UiTokens.RadiusMedium),
        colors = CardDefaults.cardColors(containerColor = QadbColors.surfaceSelected),
        border = BorderStroke(1.dp, QadbColors.selectedBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(UiTokens.SpaceMedium)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onExpandedChange(!expanded) },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall)
                ) {
                    Icon(
                        imageVector = Icons.Default.ScreenSearchDesktop,
                        contentDescription = null,
                        tint = QadbColors.primary,
                        modifier = Modifier.size(UiTokens.IconMedium)
                    )
                    Text(
                        tr("common.devices_selected", selectedDeviceIds.size),
                        fontWeight = FontWeight.SemiBold,
                        color = QadbColors.primary
                    )
                }
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = QadbColors.primary,
                    modifier = Modifier.size(UiTokens.IconMedium)
                )
            }

            if (expanded) {
                Spacer(Modifier.height(UiTokens.SpaceSmall))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall)
                ) {
                    TextButton(
                        onClick = { onSelectionChange(devices.toSet()) },
                        enabled = devices.isNotEmpty()
                    ) { Text(tr("common.select_all_online"), color = QadbColors.primary) }
                    TextButton(
                        onClick = { onSelectionChange(emptySet()) },
                        enabled = selectedDeviceIds.isNotEmpty()
                    ) { Text(tr("common.clear")) }
                }

                if (devices.isEmpty()) {
                    Text(
                        tr("common.no_online_devices"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall),
                        verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall)
                    ) {
                        devices.forEach { deviceId ->
                            val checked = deviceId in selectedDeviceIds
                            Row(
                                modifier = Modifier
                                    .widthIn(min = 210.dp)
                                    .background(
                                        if (checked) MaterialTheme.colorScheme.surface else Color.Transparent,
                                        RoundedCornerShape(UiTokens.RadiusSmall)
                                    )
                                    .clickable {
                                        onSelectionChange(
                                            if (checked) selectedDeviceIds - deviceId else selectedDeviceIds + deviceId
                                        )
                                    }
                                    .padding(horizontal = UiTokens.SpaceSmall, vertical = UiTokens.SpaceXSmall),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall)
                            ) {
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = { isChecked ->
                                        onSelectionChange(
                                            if (isChecked) selectedDeviceIds + deviceId else selectedDeviceIds - deviceId
                                        )
                                    }
                                )
                                Box(
                                    Modifier.size(8.dp).background(QadbColors.success, RoundedCornerShape(UiTokens.BadgeRadius))
                                )
                                Column {
                                    Text(
                                        deviceDisplayNames[deviceId] ?: deviceId,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (deviceDisplayNames.containsKey(deviceId)) {
                                        Text(
                                            deviceId,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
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
        }
    }
}

@Composable
private fun BatchResultPanel(
    state: BatchExecutionUiState,
    deviceDisplayNames: Map<String, String>,
    onRetryFailed: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expandedDeviceIds by remember(state.commandTitle, state.commandPreview) { mutableStateOf(emptySet<String>()) }
    Card(
        shape = RoundedCornerShape(UiTokens.RadiusMedium),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier.fillMaxHeight()
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(UiTokens.SpaceMedium),
            verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceMedium)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(state.commandTitle, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        tr("common.complete", state.completedCount, state.devices.size),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextButton(onClick = onClose, enabled = !state.isRunning) { Text(tr("common.close")) }
            }

            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall)
            ) {
                itemsIndexed(state.devices.values.toList(), key = { _, item -> item.deviceId }) { _, result ->
                    BatchResultRow(
                        result = result,
                        displayName = deviceDisplayNames[result.deviceId] ?: result.deviceId,
                        expanded = result.deviceId in expandedDeviceIds,
                        onToggleExpanded = {
                            expandedDeviceIds = if (result.deviceId in expandedDeviceIds) {
                                expandedDeviceIds - result.deviceId
                            } else {
                                expandedDeviceIds + result.deviceId
                            }
                        }
                    )
                }
            }

            if (!state.isRunning && state.failedCount > 0) {
                CommandActionButton(
                    text = tr("common.retry_failed", state.failedCount),
                    icon = Icons.Default.RestartAlt,
                    onClick = onRetryFailed,
                    primary = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun BatchResultRow(
    result: BatchDeviceResult,
    displayName: String,
    expanded: Boolean,
    onToggleExpanded: () -> Unit
) {
    val statusColor = when (result.status) {
        BatchDeviceStatus.PENDING, BatchDeviceStatus.RUNNING -> QadbColors.primary
        BatchDeviceStatus.SUCCESS -> QadbColors.success
        BatchDeviceStatus.FAILED -> QadbColors.danger
    }
    val statusMark = when (result.status) {
        BatchDeviceStatus.PENDING -> "…"
        BatchDeviceStatus.RUNNING -> "↻"
        BatchDeviceStatus.SUCCESS -> "✓"
        BatchDeviceStatus.FAILED -> "×"
    }
    val summary = when (result.status) {
        BatchDeviceStatus.PENDING -> tr("common.pending")
        BatchDeviceStatus.RUNNING -> tr("common.running_2")
        BatchDeviceStatus.SUCCESS -> tr("common.success_ms", result.durationMillis ?: 0)
        BatchDeviceStatus.FAILED -> result.errorMessage ?: result.output.ifBlank { tr("common.command_failed") }
    }
    val details = listOf(result.output, result.errorMessage.orEmpty()).filter(String::isNotBlank).distinct().joinToString("\n")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f), RoundedCornerShape(UiTokens.RadiusSmall))
            .clickable(enabled = details.isNotBlank()) { onToggleExpanded() }
            .padding(UiTokens.SpaceSmall),
        verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceXSmall)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall)) {
            Text(statusMark, color = statusColor, fontWeight = FontWeight.Bold)
            Column(modifier = Modifier.weight(1f)) {
                Text(displayName, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = statusColor,
                    maxLines = if (expanded) Int.MAX_VALUE else 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (expanded && details.isNotBlank()) {
            SelectionContainer {
                Text(
                    details,
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun CommandCenterHeader(
    searchKeyword: String,
    onSearchKeywordChange: (String) -> Unit,
    categories: List<CommandCategoryUi>,
    selectedCategory: String,
    onCategorySelected: (String) -> Unit,
    onAddCommand: () -> Unit,
    batchMode: Boolean,
    onBatchModeChange: (Boolean) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceMedium)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceMedium),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceXSmall)
            ) {
                Text(
                    text = tr("common.command_center"),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = tr("common.browse_favorite_edit_and_run_common_adb"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            OutlinedTextField(
                value = searchKeyword,
                onValueChange = onSearchKeywordChange,
                leadingIcon = {
                    Icon(
                        imageVector = IconParkIcons.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(UiTokens.IconMedium)
                    )
                },
                trailingIcon = {
                    Box(
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(UiTokens.RadiusSmall))
                            .padding(horizontal = UiTokens.SpaceSmall, vertical = UiTokens.SpaceXSmall)
                    ) {
                        Text(
                            text = "⌘K",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                },
                singleLine = true,
                placeholder = { Text(tr("common.search_commands_categories_packages_or_args")) },
                textStyle = MaterialTheme.typography.bodyMedium,
                shape = RoundedCornerShape(UiTokens.RadiusMedium),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier
                    .widthIn(min = 380.dp, max = 520.dp)
                    .heightIn(min = 44.dp)
            )

            CommandActionButton(
                text = tr("common.new_command"),
                icon = Icons.Default.Add,
                onClick = onAddCommand,
                primary = true,
                modifier = Modifier.height(38.dp)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            CommandActionButton(
                text = tr("common.batch"),
                icon = Icons.Default.ScreenSearchDesktop,
                onClick = { onBatchModeChange(!batchMode) },
                primary = batchMode,
                modifier = Modifier.width(120.dp).height(32.dp)
            )
        }

        CategoryTabs(
            categories = categories,
            selectedCategory = selectedCategory,
            onCategorySelected = onCategorySelected
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(MaterialTheme.colorScheme.outlineVariant)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CategoryTabs(
    categories: List<CommandCategoryUi>,
    selectedCategory: String,
    onCategorySelected: (String) -> Unit
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceLarge),
        verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall),
        maxItemsInEachRow = Int.MAX_VALUE
    ) {
        categories.forEach { category ->
            val selected = category.key == selectedCategory
            val chipBg = if (selected) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
            } else {
                Color.Transparent
            }
            val chipColor = if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurface
            }

            Row(
                modifier = Modifier
                    .background(chipBg, RoundedCornerShape(UiTokens.RadiusMedium))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onCategorySelected(category.key) }
                    .padding(horizontal = UiTokens.SpaceMedium, vertical = UiTokens.SpaceSmall),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall)
            ) {
                Text(
                    text = category.label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = chipColor,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun CommandLibraryPanel(
    commands: List<CommandItemUi>,
    selectedCommandId: String,
    favoriteIds: Set<String>,
    onSelectCommand: (CommandItemUi) -> Unit,
    onToggleFavorite: (CommandItemUi) -> Unit,
    onEditCustomCommand: (CommandItemUi) -> Unit,
    onDeleteCustomCommand: (CommandItemUi) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxHeight(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = UiTokens.SpaceXSmall, top = UiTokens.SpaceXSmall, end = UiTokens.SpaceMedium, bottom = UiTokens.SpaceXSmall),
            verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall)
        ) {
            Box(modifier = Modifier.weight(1f)) {
                val listState = rememberLazyListState()
                if (commands.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tr("common.no_matching_commands"),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall),
                        contentPadding = PaddingValues(bottom = UiTokens.SpaceXSmall),
                        modifier = Modifier.fillMaxSize().padding(end = UiTokens.SpaceSmall)
                    ) {
                        itemsIndexed(commands, key = { _, item -> item.id }) { index, command ->
                            CommandListItem(
                                command = command,
                                itemIndex = index,
                                selected = selectedCommandId == command.id,
                                isFavorite = command.id in favoriteIds,
                                onSelect = { onSelectCommand(command) },
                                onToggleFavorite = { onToggleFavorite(command) },
                                onEditCustom = if (command.id.startsWith("custom_")) {
                                    { onEditCustomCommand(command) }
                                } else null,
                                onDeleteCustom = if (command.id.startsWith("custom_")) {
                                    { onDeleteCustomCommand(command) }
                                } else null
                            )
                        }
                    }
                }

                VerticalScrollbar(
                    adapter = rememberScrollbarAdapter(listState),
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .fillMaxHeight()
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = UiTokens.SpaceXSmall),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = tr("common.more_commands"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = tr("common.total", commands.size),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight()
                .width(1.dp)
                .background(MaterialTheme.colorScheme.outlineVariant)
        )
    }
}

@Composable
private fun CommandListItem(
    command: CommandItemUi,
    itemIndex: Int,
    selected: Boolean,
    isFavorite: Boolean,
    onSelect: () -> Unit,
    onToggleFavorite: () -> Unit,
    onEditCustom: (() -> Unit)? = null,
    onDeleteCustom: (() -> Unit)? = null
) {
    val accent = commandItemAccentColor(itemIndex)
    val borderColor = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
    }
    val containerColor = if (selected) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.06f)
    } else {
        MaterialTheme.colorScheme.surface
    }
    var showContextMenu by remember { mutableStateOf(false) }

    Box {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(containerColor, RoundedCornerShape(UiTokens.RadiusMedium))
                .border(1.dp, borderColor, RoundedCornerShape(UiTokens.RadiusMedium))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { onSelect() }
                .padding(horizontal = UiTokens.SpaceSmall, vertical = UiTokens.SpaceSmall),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall)
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .background(Brush.linearGradient(listOf(accent, accent.copy(alpha = 0.82f))), RoundedCornerShape(UiTokens.RadiusMedium)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = command.icon,
                    contentDescription = command.title,
                    tint = QadbColors.onPrimary,
                    modifier = Modifier.size(17.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceXSmall)
            ) {
                Text(
                    text = displayCommandTitle(command),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = command.description,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            com.ludoven.adbtool.ui.mac.IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.size(26.dp)
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                    contentDescription = if (isFavorite) tr("common.unfavorite") else tr("common.favorite"),
                    tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.size(17.dp)
                )
            }

            if (onEditCustom != null || onDeleteCustom != null) {
                com.ludoven.adbtool.ui.mac.IconButton(
                    onClick = { showContextMenu = true },
                    modifier = Modifier.size(26.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = tr("common.more_actions"),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.size(UiTokens.IconSmall)
                    )
                }
            }
        }

        com.ludoven.adbtool.ui.mac.DropdownMenu(
            expanded = showContextMenu,
            onDismissRequest = { showContextMenu = false }
        ) {
            if (onEditCustom != null) {
                com.ludoven.adbtool.ui.mac.DropdownMenuItem(
                    text = { Text(tr("common.edit_command")) },
                    onClick = {
                        showContextMenu = false
                        onEditCustom()
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(UiTokens.IconSmall)
                        )
                    }
                )
            }
            if (onDeleteCustom != null) {
                com.ludoven.adbtool.ui.mac.DropdownMenuItem(
                    text = { Text(tr("common.delete_command")) },
                    onClick = {
                        showContextMenu = false
                        onDeleteCustom()
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(UiTokens.IconSmall)
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun CommandDetailPanel(
    selectedCommand: CommandItemUi?,
    resolvedCommandPreview: String,
    selectedDevice: String?,
    packageNameInput: String,
    onPackageNameInputChange: (String) -> Unit,
    shellCommandInput: String,
    onShellCommandInputChange: (String) -> Unit,
    textInput: String,
    onTextInputChange: (String) -> Unit,
    executionResult: String,
    onCopyCommand: (String) -> Unit,
    onClearResult: () -> Unit,
    onExecuteCommand: (CommandItemUi) -> Unit,
    canRunCommand: Boolean,
    modifier: Modifier = Modifier
) {
    if (selectedCommand == null) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = tr("common.select_a_command_from_the_left"),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    Column(
        modifier = modifier.fillMaxHeight(),
        verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceMedium)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = UiTokens.SpaceXSmall, top = UiTokens.SpaceXSmall, end = UiTokens.SpaceXSmall, bottom = UiTokens.SpaceXSmall),
            verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceMedium)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = tr("common.command_details"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall)) {
                    CommandActionButton(
                        text = tr("common.copy"),
                        icon = Icons.Default.ContentCopy,
                        onClick = { onCopyCommand(resolvedCommandPreview) }
                    )
                    CommandActionButton(
                        text = tr("common.run_2"),
                        icon = Icons.Default.PlayArrow,
                        onClick = { onExecuteCommand(selectedCommand) },
                        enabled = canRunCommand,
                        primary = true
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = UiTokens.SpaceXSmall),
                verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceMedium)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(
                                Brush.linearGradient(
                                    listOf(selectedCommand.iconTint, selectedCommand.iconTint.copy(alpha = 0.8f))
                                ),
                                RoundedCornerShape(UiTokens.RadiusMedium)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = selectedCommand.icon,
                            contentDescription = selectedCommand.title,
                            tint = QadbColors.onPrimary,
                            modifier = Modifier.size(UiTokens.IconLarge)
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceXSmall)
                    ) {
                        Text(
                            text = displayCommandTitle(selectedCommand),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = selectedCommand.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall)) {
                Text(
                    text = tr("common.full_command_preview"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.58f), RoundedCornerShape(UiTokens.RadiusMedium))
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(UiTokens.RadiusMedium))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onCopyCommand(resolvedCommandPreview) }
                        .padding(horizontal = UiTokens.SpaceSmall, vertical = UiTokens.SpaceSmall)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall)
                    ) {
                        Text(
                            text = "adb",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = resolvedCommandPreview.removePrefix("adb").trimStart(),
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontFamily = FontFamily.Monospace,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = tr("common.copy_command"),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(UiTokens.IconMedium)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceLarge)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall)
                ) {
                    Text(
                        text = when (selectedCommand.trigger) {
                            CommandTrigger.PACKAGE_INPUT -> tr("common.package_name")
                            CommandTrigger.SHELL_INPUT -> tr("common.shell_args")
                            CommandTrigger.DIRECT -> if (selectedCommand.actionType == AdbFunctionType.INPUT_TEXT) {
                                tr("common.input_text")
                            } else {
                                tr("common.command_args")
                            }
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )

                    when (selectedCommand.trigger) {
                        CommandTrigger.PACKAGE_INPUT -> {
                            OutlinedTextField(
                                value = packageNameInput,
                                onValueChange = onPackageNameInputChange,
                                singleLine = true,
                                placeholder = { Text("com.example.app") },
                                shape = RoundedCornerShape(UiTokens.RadiusMedium),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 44.dp)
                            )
                        }

                        CommandTrigger.SHELL_INPUT -> {
                            OutlinedTextField(
                                value = shellCommandInput,
                                onValueChange = onShellCommandInputChange,
                                singleLine = true,
                                placeholder = { Text("getprop") },
                                shape = RoundedCornerShape(UiTokens.RadiusMedium),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 44.dp)
                            )
                        }

                        CommandTrigger.DIRECT -> {
                            if (selectedCommand.actionType == AdbFunctionType.INPUT_TEXT) {
                                OutlinedTextField(
                                    value = textInput,
                                    onValueChange = onTextInputChange,
                                    singleLine = true,
                                    placeholder = { Text("hello") },
                                    shape = RoundedCornerShape(UiTokens.RadiusMedium),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 44.dp)
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(UiTokens.ListRowHeight)
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(UiTokens.RadiusMedium))
                                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(UiTokens.RadiusMedium))
                                        .padding(horizontal = UiTokens.SpaceMedium),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    Text(
                                        text = tr("common.no_extra_args"),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall)
                ) {
                    Text(
                        text = tr("common.target_device"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(UiTokens.ListRowHeight)
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(UiTokens.RadiusMedium))
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(UiTokens.RadiusMedium))
                            .padding(horizontal = UiTokens.SpaceMedium),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .background(
                                        if (canRunCommand) QadbColors.success else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                                        RoundedCornerShape(UiTokens.BadgeRadius)
                                    )
                            )
                            Text(
                                text = deviceDisplayLabel(selectedDevice),
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Icon(
                                imageVector = IconParkIcons.ArrowDown,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(UiTokens.IconMedium)
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall)
            ) {
                Text(
                    text = tr("common.execution_result"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Card(
                    shape = RoundedCornerShape(UiTokens.RadiusMedium),
                    colors = CardDefaults.cardColors(containerColor = QadbPalette.TerminalBackground),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    border = BorderStroke(1.dp, QadbPalette.TerminalBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .heightIn(min = 240.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(UiTokens.SpaceMedium),
                        verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .background(QadbPalette.Green, RoundedCornerShape(UiTokens.BadgeRadius))
                                )
                                Text(
                                    text = tr("common.status"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = QadbPalette.TerminalSuccess,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall)) {
                                TerminalActionButton(tr("common.clear"), Icons.Default.Delete, onClearResult)
                                TerminalActionButton(tr("common.copy"), Icons.Default.ContentCopy) {
                                    onCopyCommand(executionResult)
                                }
                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(QadbPalette.TerminalText.copy(alpha = 0.08f))
                        )
                        val resultScroll = rememberScrollState()
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(end = UiTokens.SpaceSmall)
                                    .verticalScroll(resultScroll)
                            ) {
                                SelectionContainer {
                                    Text(
                                        text = terminalResultText(resolvedCommandPreview, executionResult),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = QadbPalette.TerminalText,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                            VerticalScrollbar(
                                adapter = rememberScrollbarAdapter(resultScroll),
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .fillMaxHeight()
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun terminalResultText(
    commandPreview: String,
    executionResult: String
): AnnotatedString = buildAnnotatedString {
    appendStyledLine("${'$'} $commandPreview", QadbPalette.TerminalBlue, FontWeight.SemiBold)
    executionResult.lines().forEachIndexed { index, line ->
        if (index > 0) append('\n')
        val color = when {
            line.contains("执行成功") || line.contains("Success", ignoreCase = true) -> QadbPalette.TerminalSuccess
            line.contains("执行失败") ||
                line.contains("执行异常") ||
                line.contains("Failed", ignoreCase = true) ||
                line.contains("Error", ignoreCase = true) -> QadbPalette.TerminalError
            line.contains("执行中") || line.contains("Running", ignoreCase = true) -> QadbPalette.TerminalWarning
            else -> QadbPalette.TerminalText
        }
        appendStyled(line, color)
    }
}

private fun AnnotatedString.Builder.appendStyledLine(
    text: String,
    color: Color,
    fontWeight: FontWeight? = null
) {
    appendStyled(text, color, fontWeight)
    append('\n')
}

private fun AnnotatedString.Builder.appendStyled(
    text: String,
    color: Color,
    fontWeight: FontWeight? = null
) {
    pushStyle(SpanStyle(color = color, fontWeight = fontWeight))
    append(text)
    pop()
}

@Composable
private fun TerminalActionButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    TextButton(
        onClick = onClick,
        modifier = Modifier
            .height(28.dp)
            .widthIn(min = 58.dp),
        contentPadding = PaddingValues(horizontal = UiTokens.SpaceSmall, vertical = 0.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceXSmall)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = text,
                tint = QadbPalette.TerminalText.copy(alpha = 0.9f),
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = text,
                color = QadbPalette.TerminalText.copy(alpha = 0.9f),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun CommandActionButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    primary: Boolean = false
) {
    val contentColor = when {
        !enabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
        primary -> MaterialTheme.colorScheme.onPrimary
        else -> MaterialTheme.colorScheme.onSurface
    }
    val backgroundColor = when {
        !enabled -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f)
        primary -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.68f)
    }
    val borderColor = when {
        !enabled -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
        primary -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f)
    }

    TextButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .height(32.dp)
            .background(backgroundColor, RoundedCornerShape(UiTokens.RadiusMedium))
            .border(BorderStroke(1.dp, borderColor), RoundedCornerShape(UiTokens.RadiusMedium))
            .padding(horizontal = UiTokens.SpaceSmall, vertical = 0.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = text,
                tint = contentColor,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = text,
                color = contentColor,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun TipDialog(dialogText: String, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.tip_title)) },
        text = { Text(dialogText) },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(Res.string.confirm))
            }
        },
        containerColor = MaterialTheme.colorScheme.surface
    )
}

@Composable
private fun CustomCommandDialog(
    initialCommand: CustomCommand?,
    onDismiss: () -> Unit,
    onConfirm: (CustomCommand) -> Unit
) {
    val isEditing = initialCommand != null
    var title by remember { mutableStateOf(initialCommand?.title.orEmpty()) }
    var commandPreview by remember { mutableStateOf(initialCommand?.commandPreview.orEmpty()) }
    var shellCommand by remember { mutableStateOf(initialCommand?.shellCommand.orEmpty()) }
    var description by remember { mutableStateOf(initialCommand?.description.orEmpty()) }
    var categoryKey by remember { mutableStateOf(initialCommand?.categoryKey ?: "device") }
    var categoryExpanded by remember { mutableStateOf(false) }

    val categoryOptions = listOf(
        "device" to tr("common.device"),
        "app" to tr("common.apps"),
        "file" to tr("common.files"),
        "input" to tr("common.input"),
        "screen" to tr("common.screen"),
        "network" to tr("common.network"),
        "log" to tr("common.logs"),
        "tv" to tr("common.tv")
    )
    val selectedCategoryLabel = categoryOptions.firstOrNull { it.first == categoryKey }?.second ?: categoryOptions[0].second

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall)) {
                Row(
                    modifier = Modifier.widthIn(min = 520.dp, max = 560.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f), RoundedCornerShape(UiTokens.RadiusMedium)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(UiTokens.IconMedium)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceXSmall)) {
                        Text(
                            text = if (isEditing) tr("common.edit_custom_command")
                            else tr("common.add_custom_command"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = tr("common.configure_title_command_body_and_category"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .widthIn(min = 520.dp, max = 560.dp)
                        .height(1.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant)
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .widthIn(min = 520.dp, max = 560.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceMedium)
            ) {
                CustomCommandDialogField(
                    label = tr("common.command_title"),
                    value = title,
                    onValueChange = { title = it },
                    placeholder = tr("common.e_g_show_device_info"),
                    required = true
                )

                CustomCommandDialogField(
                    label = tr("common.adb_command"),
                    value = commandPreview,
                    onValueChange = { commandPreview = it },
                    placeholder = tr("common.e_g_adb_shell_getprop_ro_build"),
                    required = true
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceMedium)
                ) {
                    CustomCommandDialogField(
                        label = tr("common.shell_command"),
                        value = shellCommand,
                        onValueChange = { shellCommand = it },
                        placeholder = tr("common.optional_leave_empty_to_run_adb_command"),
                        modifier = Modifier.weight(1f)
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall)
                    ) {
                        Text(
                            text = tr("common.category"),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold
                        )
                        Box {
                            OutlinedTextField(
                                value = selectedCategoryLabel,
                                onValueChange = {},
                                readOnly = true,
                                singleLine = true,
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded)
                                },
                                shape = RoundedCornerShape(UiTokens.RadiusMedium),
                                textStyle = MaterialTheme.typography.bodySmall.copy(
                                    color = MaterialTheme.colorScheme.onSurface
                                ),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 42.dp)
                                    .clickable { categoryExpanded = !categoryExpanded }
                            )
                            com.ludoven.adbtool.ui.mac.DropdownMenu(
                                expanded = categoryExpanded,
                                onDismissRequest = { categoryExpanded = false }
                            ) {
                                categoryOptions.forEach { (key, label) ->
                                    com.ludoven.adbtool.ui.mac.DropdownMenuItem(
                                        text = { Text(label) },
                                        onClick = {
                                            categoryKey = key
                                            categoryExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                CustomCommandDialogField(
                    label = tr("common.description"),
                    value = description,
                    onValueChange = { description = it },
                    placeholder = tr("common.optional_brief_description_of_the_command")
                )

                Text(
                    text = tr("common.you_can_use_package_and_text_as"),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            CommandActionButton(
                text = if (isEditing) tr("common.save") else tr("common.add"),
                icon = Icons.Default.Add,
                onClick = {
                    val finalTitle = title.trim()
                    val finalCommand = commandPreview.trim()
                    if (finalTitle.isNotBlank() && finalCommand.isNotBlank()) {
                        val cmd = CustomCommand(
                            id = initialCommand?.id ?: "custom_${java.util.UUID.randomUUID()}",
                            title = finalTitle,
                            description = description.trim(),
                            commandPreview = finalCommand,
                            categoryKey = categoryKey,
                            shellCommand = shellCommand.trim()
                        )
                        onConfirm(cmd)
                    }
                },
                enabled = title.trim().isNotBlank() && commandPreview.trim().isNotBlank(),
                primary = true,
                modifier = Modifier.height(32.dp)
            )
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.height(32.dp),
                contentPadding = PaddingValues(horizontal = UiTokens.SpaceMedium, vertical = 0.dp)
            ) {
                Text(tr("common.cancel"))
            }
        },
        containerColor = MaterialTheme.colorScheme.surface
    )
}

@Composable
private fun CustomCommandDialogField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    required: Boolean = false
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(UiTokens.SpaceSmall)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(UiTokens.SpaceXSmall)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold
            )
            if (required) {
                Text(
                    text = "*",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            placeholder = {
                Text(
                    text = placeholder,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                    style = MaterialTheme.typography.bodySmall
                )
            },
            textStyle = MaterialTheme.typography.bodySmall.copy(
                color = MaterialTheme.colorScheme.onSurface
            ),
            shape = RoundedCornerShape(UiTokens.RadiusMedium),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
            ),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 42.dp)
        )
    }
}
