package com.ludoven.adbtool.pages


import adbtool_desktop.composeapp.generated.resources.*
import adbtool_desktop.composeapp.generated.resources.Res
import adbtool_desktop.composeapp.generated.resources.agent_back_to_latest
import adbtool_desktop.composeapp.generated.resources.agent_badge_in_progress
import adbtool_desktop.composeapp.generated.resources.agent_collapse_panel
import adbtool_desktop.composeapp.generated.resources.agent_confirm_title
import adbtool_desktop.composeapp.generated.resources.agent_confirm_send
import adbtool_desktop.composeapp.generated.resources.agent_expand
import adbtool_desktop.composeapp.generated.resources.agent_collapse
import adbtool_desktop.composeapp.generated.resources.agent_obs_mode_title
import adbtool_desktop.composeapp.generated.resources.agent_open_settings
import adbtool_desktop.composeapp.generated.resources.agent_open_devices
import adbtool_desktop.composeapp.generated.resources.agent_preview_title
import adbtool_desktop.composeapp.generated.resources.agent_preview_unavailable
import adbtool_desktop.composeapp.generated.resources.agent_sensitive_reason
import adbtool_desktop.composeapp.generated.resources.agent_sensitive_desc
import adbtool_desktop.composeapp.generated.resources.agent_activity_progress
import adbtool_desktop.composeapp.generated.resources.agent_activity_steps_done
import adbtool_desktop.composeapp.generated.resources.agent_activity_budget_calls
import adbtool_desktop.composeapp.generated.resources.agent_activity_usage_calls
import adbtool_desktop.composeapp.generated.resources.agent_activity_budget_tokens
import adbtool_desktop.composeapp.generated.resources.agent_badge_completed
import adbtool_desktop.composeapp.generated.resources.agent_badge_waiting
import adbtool_desktop.composeapp.generated.resources.agent_badge_failed
import adbtool_desktop.composeapp.generated.resources.agent_badge_cancelled
import adbtool_desktop.composeapp.generated.resources.agent_tool_done
import adbtool_desktop.composeapp.generated.resources.agent_think_title
import adbtool_desktop.composeapp.generated.resources.agent_cmd_prefix
import adbtool_desktop.composeapp.generated.resources.agent_cmd_result
import adbtool_desktop.composeapp.generated.resources.agent_avatar_desc
import adbtool_desktop.composeapp.generated.resources.agent_page_id
import adbtool_desktop.composeapp.generated.resources.agent_changed
import adbtool_desktop.composeapp.generated.resources.agent_stable
import adbtool_desktop.composeapp.generated.resources.agent_token_title
import adbtool_desktop.composeapp.generated.resources.agent_token_compacted
import adbtool_desktop.composeapp.generated.resources.agent_obs_recent
import adbtool_desktop.composeapp.generated.resources.agent_obs_ago
import adbtool_desktop.composeapp.generated.resources.agent_prompt_recognize
import adbtool_desktop.composeapp.generated.resources.agent_action_observe
import adbtool_desktop.composeapp.generated.resources.agent_action_find_app
import adbtool_desktop.composeapp.generated.resources.agent_action_launch
import adbtool_desktop.composeapp.generated.resources.agent_action_tap
import adbtool_desktop.composeapp.generated.resources.agent_action_tap_element
import adbtool_desktop.composeapp.generated.resources.agent_action_swipe
import adbtool_desktop.composeapp.generated.resources.agent_action_input
import adbtool_desktop.composeapp.generated.resources.agent_action_key
import adbtool_desktop.composeapp.generated.resources.agent_action_wait
import adbtool_desktop.composeapp.generated.resources.agent_action_finish
import adbtool_desktop.composeapp.generated.resources.agent_action_force_stop
import adbtool_desktop.composeapp.generated.resources.agent_action_clear_data
import adbtool_desktop.composeapp.generated.resources.agent_action_uninstall
import adbtool_desktop.composeapp.generated.resources.agent_action_reboot
import adbtool_desktop.composeapp.generated.resources.agent_public_tool_input
import adbtool_desktop.composeapp.generated.resources.file_browser_retry
import adbtool_desktop.composeapp.generated.resources.cancel
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ludoven.adbtool.QadbTokens
import com.ludoven.adbtool.UiTokens
import com.ludoven.adbtool.agent.AgentAction
import com.ludoven.adbtool.agent.AgentFailure
import com.ludoven.adbtool.agent.AgentFailureAction
import com.ludoven.adbtool.agent.AgentFailureCategory
import com.ludoven.adbtool.agent.AgentFailureCode
import com.ludoven.adbtool.agent.AgentFailureStage
import com.ludoven.adbtool.agent.AgentFailureSubsystem
import com.ludoven.adbtool.agent.AgentFeatureRuntime
import com.ludoven.adbtool.agent.AgentApprovalRuntime
import com.ludoven.adbtool.agent.AgentMessage
import com.ludoven.adbtool.agent.AgentMessageRole
import com.ludoven.adbtool.agent.AgentReadiness
import com.ludoven.adbtool.agent.resolveAgentReadiness
import com.ludoven.adbtool.agent.AgentPublicActivityItem
import com.ludoven.adbtool.agent.AgentPublicActivityState
import com.ludoven.adbtool.agent.AgentPublicMetrics
import com.ludoven.adbtool.agent.AgentPublicRunStatus
import com.ludoven.adbtool.agent.AgentPublicStage
import com.ludoven.adbtool.agent.AgentPublicToolKind
import com.ludoven.adbtool.agent.AgentPublicToolResult
import com.ludoven.adbtool.agent.AgentPublicToolSummary
import com.ludoven.adbtool.agent.AgentRunPhase
import com.ludoven.adbtool.agent.AgentRunPresentation
import com.ludoven.adbtool.agent.AgentTaskOutcome
import com.ludoven.adbtool.agent.AgentVerificationLevel
import com.ludoven.adbtool.agent.AgentSessionHistoryRecord
import com.ludoven.adbtool.agent.AgentStep
import com.ludoven.adbtool.agent.AgentTaskMode
import com.ludoven.adbtool.agent.AgentStopOutcome
import com.ludoven.adbtool.agent.AgentUsage
import com.ludoven.adbtool.util.DesktopNotifier
import com.ludoven.adbtool.util.tr
import com.ludoven.adbtool.ui.icons.IconParkIcons
import com.ludoven.adbtool.ui.mac.AlertDialog
import com.ludoven.adbtool.ui.mac.Icon
import com.ludoven.adbtool.ui.mac.MaterialTheme
import com.ludoven.adbtool.ui.mac.OutlinedButton
import com.ludoven.adbtool.ui.mac.Surface
import com.ludoven.adbtool.ui.mac.Text
import com.ludoven.adbtool.ui.mac.TextButton
import com.ludoven.adbtool.viewmodel.AiAgentViewModel
import com.ludoven.adbtool.viewmodel.DevicesViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.skia.Image as SkiaImage
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/** Phases in which the task actively occupies the agent (used for notifications). */
private val RUNNING_PHASES = setOf(
    AgentRunPhase.OBSERVING,
    AgentRunPhase.THINKING,
    AgentRunPhase.RETRYING,
    AgentRunPhase.EXECUTING,
    AgentRunPhase.VERIFYING,
    AgentRunPhase.AWAITING_CONFIRMATION
)

internal enum class AgentScreenLayout {
    SINGLE_COLUMN,
    OVERLAY_DEVICE_PANEL,
    PERMANENT_DEVICE_PANEL
}

internal fun agentScreenLayout(widthDp: Float): AgentScreenLayout = when {
    widthDp >= 1280f -> AgentScreenLayout.PERMANENT_DEVICE_PANEL
    widthDp >= 1080f -> AgentScreenLayout.OVERLAY_DEVICE_PANEL
    else -> AgentScreenLayout.SINGLE_COLUMN
}

internal fun agentLatestItemScrollOffset(): Int = 0

internal fun agentContextFillFraction(lastRequestUsage: AgentUsage?, contextWindowTokens: Int?): Float? {
    val inputTokens = lastRequestUsage?.promptTokens?.takeIf { it > 0 } ?: return null
    val window = contextWindowTokens?.takeIf { it > 0 } ?: return null
    return (inputTokens.toFloat() / window).coerceIn(0f, 1f)
}

internal fun shouldSubmitAgentComposerOnEnter(
    keyDown: Boolean,
    enter: Boolean,
    shiftPressed: Boolean,
    composingText: Boolean
): Boolean = keyDown && enter && !shiftPressed && !composingText

internal fun shouldShowAgentGuide(messages: List<AgentMessage>): Boolean =
    messages.none { it.role != AgentMessageRole.SYSTEM }

@Composable
fun AiAgentScreen(
    viewModel: AiAgentViewModel,
    devicesViewModel: DevicesViewModel,
    onOpenDevices: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val taskState by viewModel.state.collectAsState()
    val sessionHistory by viewModel.sessionHistory.collectAsState()
    val externalStopCheckMessage by viewModel.externalStopCheckMessage.collectAsState()
    val modelConfig by viewModel.modelConfig.collectAsState()
    val apiKeyAvailable by viewModel.apiKeyAvailable.collectAsState()
    val configurationReady by viewModel.configurationReady.collectAsState()
    val advisoryReady by viewModel.advisoryReady.collectAsState()
    val modelConfigured by viewModel.modelConfigured.collectAsState()
    val externalEngineSelected by viewModel.externalEngineSelected.collectAsState()
    val configurationChecked by viewModel.configurationChecked.collectAsState()
    val selectedDevice by devicesViewModel.selectedDevice.collectAsState()
    val devices by devicesViewModel.devices.collectAsState()
    val deviceNames by devicesViewModel.deviceDisplayNames.collectAsState()
    val deviceInfo by devicesViewModel.deviceInfo.collectAsState()
    val centerInfo by devicesViewModel.centerInfo.collectAsState()
    val agentFeaturePreferences = remember { AgentFeatureRuntime.preferences }
    val reduceMotion by agentFeaturePreferences.reduceMotion.collectAsState()
    var prompt by remember { mutableStateOf("") }
    var selectedMode by remember { mutableStateOf(AgentTaskMode.EXECUTE) }
    var readDeviceEvidence by remember { mutableStateOf(false) }
    var continuationParent by remember { mutableStateOf<AgentSessionHistoryRecord?>(null) }
    var priorOutcomeChecked by remember { mutableStateOf(false) }
    val approvalPolicy by remember { AgentApprovalRuntime.preferences.policy }.collectAsState()
    var showModelDialog by remember { mutableStateOf(false) }
    var showNewTaskDialog by remember { mutableStateOf(false) }
    var showHistoryDialog by remember { mutableStateOf(false) }
    var devicePreviewOpen by remember { mutableStateOf(false) }
    val isConnected = selectedDevice != null && selectedDevice in devices
    val readiness = resolveAgentReadiness(
        deviceConnected = (selectedMode != AgentTaskMode.EXECUTE && !readDeviceEvidence) || isConnected,
        configurationChecked = configurationChecked,
        modelConfigured = if (selectedMode == AgentTaskMode.EXECUTE) modelConfigured else advisoryReady,
        executionReady = if (selectedMode == AgentTaskMode.EXECUTE) configurationReady else advisoryReady,
        externalEngineSelected = selectedMode == AgentTaskMode.EXECUTE && externalEngineSelected
    )
    val contextWindowTokens = modelConfig.contextWindowTokens.takeUnless { externalEngineSelected }

    val canSend = prompt.isNotBlank() && !taskState.isRunning && readiness == AgentReadiness.READY &&
        (continuationParent == null || priorOutcomeChecked)
    val recognizePrompt = stringResource(Res.string.agent_prompt_recognize)

    LaunchedEffect(Unit) {
        viewModel.refreshConfigurationStatus()
        devicesViewModel.refreshDevices()
    }

    // Tray notifications for state changes the user may miss while the window is in the background.
    val windowInfo = LocalWindowInfo.current
    LaunchedEffect(Unit) {
        var wasAwaitingConfirmation = false
        var wasRunning = false
        snapshotFlow {
                Pair(
                    taskState.pendingConfirmation != null,
                    taskState.phase
                )
            }
            .collect { (awaitingConfirmation, phase) ->
                val focused = windowInfo.isWindowFocused
                if (awaitingConfirmation && !wasAwaitingConfirmation) {
                    if (!focused) {
                        DesktopNotifier.notify(
                            caption = "QADB · AI Agent",
                            message = tr("ai_agent.a_task_is_waiting_for_your_confirmation")
                        )
                    }
                } else if (wasRunning && !awaitingConfirmation) {
                    when (phase) {
                        AgentRunPhase.COMPLETED -> if (!focused) {
                            DesktopNotifier.notify(
                                caption = "QADB · AI Agent",
                                message = tr("ai_agent.task_ended_check_the_device_outcome")
                            )
                        }
                        AgentRunPhase.FAILED -> if (!focused) {
                            DesktopNotifier.notify(
                                caption = "QADB · AI Agent",
                                message = tr("ai_agent.task_failed"),
                                isError = true
                            )
                        }
                        else -> Unit
                    }
                }
                wasAwaitingConfirmation = awaitingConfirmation
                wasRunning = phase in RUNNING_PHASES
            }
    }

    fun submit(task: String) {
        val trimmed = task.trim()
        if (trimmed.isEmpty() || taskState.isRunning) return
        when (readiness) {
            AgentReadiness.DEVICE_REQUIRED -> {
                onOpenDevices()
                return
            }
            AgentReadiness.MODEL_REQUIRED -> {
                if (selectedMode == AgentTaskMode.EXECUTE) showModelDialog = true else onOpenSettings()
                return
            }
            AgentReadiness.MODEL_TEST_REQUIRED -> {
                if (selectedMode == AgentTaskMode.EXECUTE) showModelDialog = true else onOpenSettings()
                return
            }
            AgentReadiness.ENGINE_UNAVAILABLE,
            AgentReadiness.ARTEMIS_REQUIRED,
            AgentReadiness.BRIDGE_REQUIRED -> {
                onOpenSettings()
                return
            }
            AgentReadiness.CHECKING -> return
            AgentReadiness.READY -> Unit
        }
        // startTask rejects the prompt with an inline error when no device is
        // selected; only clear the input when the task can actually be handed off.
        if (viewModel.startTask(trimmed, selectedDevice, selectedMode, continuationParent?.runId,
                priorOutcomeChecked = priorOutcomeChecked, readDeviceEvidence = readDeviceEvidence)) {
            prompt = ""
            continuationParent = null
            priorOutcomeChecked = false
            readDeviceEvidence = false
        }
    }

    fun handleQuickPrompt(task: String) {
        prompt = task
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AgentCanvas)
            .onPreviewKeyEvent { event ->
                // Escape aborts a running task regardless of which descendant holds focus.
                if (event.type == KeyEventType.KeyDown && event.key == Key.Escape && taskState.isRunning) {
                    viewModel.cancelTask()
                    true
                } else {
                    false
                }
            }
    ) {
        AgentWorkspaceHeader(
            onHistory = { viewModel.refreshSessionHistory(); showHistoryDialog = true },
            onNewTask = {
                if (taskState.messages.any { it.role != AgentMessageRole.SYSTEM }) showNewTaskDialog = true
                else { viewModel.newTask(); continuationParent = null; priorOutcomeChecked = false }
            },
            onPreview = { devicePreviewOpen = !devicePreviewOpen }
        )

        if (taskState.stopOutcome == AgentStopOutcome.UNCONFIRMED) {
            Row(
                modifier = Modifier.fillMaxWidth().background(QadbTokens.warningContainer).padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = externalStopCheckMessage
                        ?.takeIf { it.first == taskState.publicActivity.activeRunId }?.second
                        ?: tr("ai_agent.remote_stop_is_unconfirmed_this_device_remains"),
                    color = QadbTokens.warningText,
                    modifier = Modifier.weight(1f)
                )
                taskState.publicActivity.activeRunId?.let { runId ->
                    Row {
                        TextButton(onClick = { viewModel.recheckExternalStop(runId) }) {
                            Text(tr("ai_agent.recheck"))
                        }
                        TextButton(onClick = { viewModel.forceReleaseExternalBlock(runId) }) {
                            Text(tr("ai_agent.force_release"))
                        }
                    }
                }
            }
        } else if (taskState.stopOutcome == AgentStopOutcome.REQUESTED) {
            Text(
                text = tr("ai_agent.stop_requested_waiting_for_the_runner"),
                color = QadbTokens.infoText,
                modifier = Modifier.fillMaxWidth().background(QadbTokens.infoContainer).padding(12.dp)
            )
        } else if (taskState.phase == AgentRunPhase.COMPLETED) {
            Text(
                text = if (taskState.needsUser) tr("ai_agent.task_needs_your_help_capture_a_fresh") else tr("ai_agent.execution_ended_check_the_final_outcome_on"),
                color = QadbTokens.textSecondary,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp)
            )
        }

        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            val layout = agentScreenLayout(maxWidth.value)
            val panelWidth = devicePanelWidth(maxWidth.value)


            Row(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AgentConversation(
                        messages = taskState.messages,
                        selectedMode = selectedMode,
                        readiness = readiness,
                        errorMessage = taskState.errorMessage,
                        publicActivity = taskState.publicActivity,
                        pendingConfirmation = taskState.pendingConfirmation,
                        boundDeviceId = taskState.boundDeviceId,
                        reduceMotion = reduceMotion,
                        onRetry = ::submit,
                        onOpenSettings = {
                            if (selectedMode != AgentTaskMode.EXECUTE || externalEngineSelected) onOpenSettings() else showModelDialog = true
                        },
                        onOpenDevices = onOpenDevices,
                        canSubmitQuickPrompt = { !taskState.isRunning },
                        onQuickPrompt = ::handleQuickPrompt,
                        onConfirmApprove = { stepId ->
                            viewModel.respondToConfirmation(taskState.publicActivity.activeRunId.orEmpty(), stepId, true)
                        },
                        onConfirmReject = { stepId ->
                            viewModel.respondToConfirmation(taskState.publicActivity.activeRunId.orEmpty(), stepId, false)
                        },
                        onConfirmStop = viewModel::cancelTask,
                        modifier = Modifier.weight(1f)
                    )

                    continuationParent?.let { parent ->
                        Row(
                            modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                tr("ai_agent.new_segment_device_check_the_prior_outcome", parent.deviceId),
                                color = QadbTokens.textSecondary,
                                fontSize = 12.sp,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = {
                                continuationParent = null
                                priorOutcomeChecked = false
                            }) {
                                Text(tr("ai_agent.cancel_continuation"))
                            }
                        }
                        if (!priorOutcomeChecked) {
                            TextButton(onClick = { priorOutcomeChecked = true }) {
                                Text(tr("ai_agent.i_checked_the_previous_outcome_on_the"))
                            }
                        }
                    }
                    AgentWorkspaceComposer(
                        prompt = prompt,
                        onPromptChange = { prompt = it },
                        connected = isConnected,
                        deviceLabel = if (isConnected) (selectedDevice?.let(deviceNames::get) ?: selectedDevice.orEmpty()) + if (selectedDevice?.contains(":") == true) " · Wi-Fi" else " · USB" else tr("ai_agent.no_device_connected"),
                        modelLabel = if (externalEngineSelected) "Artemis" else modelConfig.model.ifBlank { tr("ai_agent.configure_model") },
                        canSend = canSend,
                        running = taskState.isRunning,
                        setupRequired = readiness != AgentReadiness.READY && readiness != AgentReadiness.CHECKING,
                        onSend = { submit(prompt) },
                        onCancel = viewModel::cancelTask,
                        onDevices = onOpenDevices,
                        onModel = { if (externalEngineSelected) onOpenSettings() else showModelDialog = true },
                        onNewTask = {
                            if (taskState.messages.any { it.role != AgentMessageRole.SYSTEM }) showNewTaskDialog = true
                            else { viewModel.newTask(); continuationParent = null; priorOutcomeChecked = false }
                        },
                        onHistory = { viewModel.refreshSessionHistory(); showHistoryDialog = true },
                        onSettings = onOpenSettings,
                        onInspect = { prompt = recognizePrompt }
                    )
                }

                if (layout == AgentScreenLayout.PERMANENT_DEVICE_PANEL && devicePreviewOpen) {
                    DevicePreviewPanel(
                        screenshot = taskState.latestScreenshot,
                        pageSignature = taskState.deviceState?.pageSignature?.value,
                        pageChanged = taskState.pageDiff?.changed,
                        totalTokens = taskState.usage.totalTokens.takeIf { taskState.usage.isKnown },
                        lastRequestUsage = taskState.lastRequestUsage,
                        contextWindowTokens = contextWindowTokens,
                        compactionCount = taskState.compactionCount,
                        lastObservedAtMs = taskState.deviceState?.capturedAt,
                        reduceMotion = reduceMotion,
                        running = taskState.isRunning,
                        onCollapse = { devicePreviewOpen = false },
                        modifier = Modifier
                            .width(panelWidth)
                            .fillMaxHeight()
                    )
                }
            }

            if (layout == AgentScreenLayout.OVERLAY_DEVICE_PANEL && devicePreviewOpen) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .width(320.dp)
                        .fillMaxHeight()
                        .shadow(8.dp, RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp)),
                    shape = RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp),
                    color = QadbTokens.bg1
                ) {
                    DevicePreviewPanel(
                        screenshot = taskState.latestScreenshot,
                        pageSignature = taskState.deviceState?.pageSignature?.value,
                        pageChanged = taskState.pageDiff?.changed,
                        totalTokens = taskState.usage.totalTokens.takeIf { taskState.usage.isKnown },
                        lastRequestUsage = taskState.lastRequestUsage,
                        contextWindowTokens = contextWindowTokens,
                        compactionCount = taskState.compactionCount,
                        lastObservedAtMs = taskState.deviceState?.capturedAt,
                        reduceMotion = reduceMotion,
                        running = taskState.isRunning,
                        onCollapse = { devicePreviewOpen = false },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            if (layout == AgentScreenLayout.SINGLE_COLUMN && devicePreviewOpen) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = QadbTokens.bg1
                ) {
                    DevicePreviewPanel(
                        screenshot = taskState.latestScreenshot,
                        pageSignature = taskState.deviceState?.pageSignature?.value,
                        pageChanged = taskState.pageDiff?.changed,
                        totalTokens = taskState.usage.totalTokens.takeIf { taskState.usage.isKnown },
                        lastRequestUsage = taskState.lastRequestUsage,
                        contextWindowTokens = contextWindowTokens,
                        compactionCount = taskState.compactionCount,
                        lastObservedAtMs = taskState.deviceState?.capturedAt,
                        reduceMotion = reduceMotion,
                        running = taskState.isRunning,
                        onCollapse = { devicePreviewOpen = false },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

        }
    }

    if (showModelDialog) {
        AiModelConfigDialog(
            initialConfig = modelConfig,
            hasSavedKey = apiKeyAvailable,
            onSaved = {
                viewModel.refreshConfigurationStatus()
                showModelDialog = false
            },
            onKeyCleared = viewModel::refreshConfigurationStatus,
            onDismiss = { showModelDialog = false }
        )
    }

    if (showNewTaskDialog) {
        AlertDialog(
            onDismissRequest = { showNewTaskDialog = false },
            title = {
                Text(
                    text = tr("ai_agent.start_a_new_session"),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )
            },
            text = {
                Text(
                    text = tr("ai_agent.the_current_conversation_will_be_cleared_saved"),
                    style = TextStyle(fontSize = 13.sp, lineHeight = 20.sp)
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showNewTaskDialog = false
                    viewModel.newTask()
                    continuationParent = null
                    priorOutcomeChecked = false
                }) {
                    Text(tr("ai_agent.clear_and_start"), color = QadbTokens.danger)
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewTaskDialog = false }) {
                    Text(tr("ai_agent.cancel"))
                }
            }
        )
    }
    if (showHistoryDialog) {
        AgentHistoryDialog(
            records = sessionHistory,
            checkMessage = externalStopCheckMessage,
            onRecheck = viewModel::recheckExternalStop,
            onForceRelease = viewModel::forceReleaseExternalBlock,
            onDelete = viewModel::deleteSessionHistory,
            onContinue = { record ->
                viewModel.newTask()
                continuationParent = record
                priorOutcomeChecked = false
                selectedMode = AgentTaskMode.EXECUTE
                prompt = ""
                showHistoryDialog = false
            },
            canContinue = !taskState.isRunning,
            onDismiss = { showHistoryDialog = false }
        )
    }
}

@Composable
private fun AgentHistoryDialog(
    records: List<AgentSessionHistoryRecord>,
    checkMessage: Pair<String, String>?,
    onRecheck: (String) -> Unit,
    onForceRelease: (String) -> Unit = {},
    onDelete: suspend (String) -> Boolean,
    onContinue: (AgentSessionHistoryRecord) -> Unit,
    canContinue: Boolean,
    onDismiss: () -> Unit
) {
    var search by remember { mutableStateOf("") }
    var selectedRunId by remember { mutableStateOf<String?>(null) }
    var deleteRunId by remember { mutableStateOf<String?>(null) }
    var deleteMessage by remember { mutableStateOf<String?>(null) }
    val coroutineScope = rememberCoroutineScope()
    val selected = records.firstOrNull { it.runId == selectedRunId }
    val filtered = remember(records, search) {
        records.filter {
            search.isBlank() || it.title.contains(search, ignoreCase = true) ||
                it.deviceId.contains(search, ignoreCase = true)
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (selected != null) {
                    TextButton(onClick = { selectedRunId = null }) { Text(tr("ai_agent.back")) }
                }
                Text(tr("ai_agent.task_history"), fontWeight = FontWeight.SemiBold)
            }
        },
        text = {
            Column(modifier = Modifier.widthIn(max = 620.dp).heightIn(max = 480.dp)) {
                if (selected == null) {
                    BasicTextField(
                        value = search,
                        onValueChange = { search = it },
                        singleLine = true,
                        textStyle = TextStyle(color = QadbTokens.textPrimary, fontSize = 14.sp),
                        modifier = Modifier.fillMaxWidth()
                            .border(1.dp, QadbTokens.border, RoundedCornerShape(UiTokens.RadiusSmall))
                            .padding(10.dp),
                        decorationBox = { inner ->
                            Box {
                                if (search.isEmpty()) Text(
                                    tr("ai_agent.search_title_or_device"),
                                    color = QadbTokens.textSecondary,
                                    fontSize = 14.sp
                                )
                                inner()
                            }
                        }
                    )
                    Spacer(Modifier.height(12.dp))
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(filtered, key = { it.runId }) { record ->
                            Surface(
                                onClick = { selectedRunId = record.runId },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(UiTokens.RadiusSmall),
                                color = QadbTokens.bg2
                            ) {
                                Column(Modifier.padding(10.dp)) {
                                    Text(record.title, color = QadbTokens.textPrimary, maxLines = 1,
                                        overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Medium)
                                    Text(
                                        "${formatClockTime(record.startedAtMs)} · ${record.deviceId.ifBlank { tr("ai_agent.no_device_access") }} · ${historyStatusLabel(record)}",
                                        color = QadbTokens.textSecondary, fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Text(selected.title, color = QadbTokens.textPrimary, fontWeight = FontWeight.SemiBold)
                    Text(
                        "${selected.deviceId.ifBlank { tr("ai_agent.no_device_access") }} · ${historyStatusLabel(selected)}",
                        color = QadbTokens.textSecondary, fontSize = 12.sp
                    )
                    Spacer(Modifier.height(10.dp))
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(selected.activities, key = { it.sequence }) { activity ->
                            val label = activity.tool?.let { publicToolLabel(it) }
                                ?: publicStageLabel(activity.stage)
                            Text(
                                "${formatClockTime(activity.occurredAtMs)} · $label" +
                                    (activity.result?.let { " · ${publicToolResultLabel(it)}" } ?: ""),
                                color = QadbTokens.textSecondary, fontSize = 12.sp
                            )
                        }
                    }
                    Text(
                        tr("ai_agent.public_activity_only_viewing_history_never_resumes"),
                        color = QadbTokens.textSecondary, fontSize = 11.sp
                    )
                    selected.parentRunId?.let {
                        Text(tr("ai_agent.linked_to_a_previous_segment"),
                            color = QadbTokens.textSecondary, fontSize = 11.sp)
                    }
                    if (canContinue && selected.finishedAtMs != null && selected.deviceId.isNotBlank() &&
                        selected.phase in setOf(AgentRunPhase.COMPLETED, AgentRunPhase.FAILED, AgentRunPhase.CANCELLED) &&
                        selected.stopOutcome != AgentStopOutcome.UNCONFIRMED &&
                        selected.stopOutcome != AgentStopOutcome.REQUESTED
                    ) {
                        TextButton(onClick = { onContinue(selected) }) {
                            Text(tr("ai_agent.create_new_segment"))
                        }
                    }
                    if (selected.stopOutcome == AgentStopOutcome.UNCONFIRMED) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = { onRecheck(selected.runId) }) {
                                Text(tr("ai_agent.recheck_owned_session_and_worker"))
                            }
                            TextButton(onClick = { onForceRelease(selected.runId) }) {
                                Text(tr("ai_agent.force_release_device"))
                            }
                        }
                        checkMessage?.takeIf { it.first == selected.runId }?.let {
                            Text(it.second, color = QadbTokens.warningText, fontSize = 12.sp)
                        }
                    }
                    if (canContinue && selected.finishedAtMs != null &&
                        selected.phase in setOf(AgentRunPhase.COMPLETED, AgentRunPhase.FAILED, AgentRunPhase.CANCELLED) &&
                        selected.stopOutcome in setOf(AgentStopOutcome.NONE, AgentStopOutcome.CONFIRMED) &&
                        records.none { it.parentRunId == selected.runId }
                    ) {
                        TextButton(onClick = { deleteRunId = selected.runId }) {
                            Text(tr("ai_agent.delete_this_history_record"))
                        }
                    }
                    deleteMessage?.let { Text(it, color = QadbTokens.warningText, fontSize = 12.sp) }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(tr("ai_agent.close")) } }
    )
    if (deleteRunId != null) {
        AlertDialog(
            onDismissRequest = { deleteRunId = null },
            title = { Text(tr("ai_agent.delete_task_history")) },
            text = { Text(tr("ai_agent.only_this_history_title_and_public_activity")) },
            confirmButton = {
                TextButton(onClick = {
                    val runId = deleteRunId ?: return@TextButton
                    deleteRunId = null
                    coroutineScope.launch {
                        if (onDelete(runId)) {
                            selectedRunId = null
                            deleteMessage = null
                        } else {
                            deleteMessage = tr("ai_agent.this_record_is_active_has_an_unconfirmed")
                        }
                    }
                }) { Text(tr("ai_agent.delete")) }
            },
            dismissButton = {
                TextButton(onClick = { deleteRunId = null }) { Text(tr("ai_agent.cancel")) }
            }
        )
    }
}

@Composable
private fun historyStatusLabel(record: AgentSessionHistoryRecord): String = when {
    record.stopOutcome == AgentStopOutcome.UNCONFIRMED -> tr("ai_agent.remote_stop_unconfirmed")
    record.finishedAtMs == null -> tr("ai_agent.interrupted_not_resumed")
    record.needsUser -> tr("ai_agent.needs_user")
    record.outcome == AgentTaskOutcome.ADVISORY_COMPLETED -> tr("ai_agent.response_generated_no_device_action")
    record.outcome == AgentTaskOutcome.VERIFIED_SUCCESS -> when (record.verificationLevel) {
        AgentVerificationLevel.DETERMINISTIC -> tr("ai_agent.system_state_verified")
        AgentVerificationLevel.VISUAL -> tr("ai_agent.visual_state_verified")
        AgentVerificationLevel.HUMAN_CONFIRMED -> tr("ai_agent.human_confirmed")
        else -> tr("ai_agent.verified_success")
    }
    record.outcome == AgentTaskOutcome.ENGINE_FINISHED -> tr("ai_agent.finished_outcome_unverified")
    record.outcome == AgentTaskOutcome.PARTIAL -> tr("ai_agent.partial")
    record.outcome == AgentTaskOutcome.NEEDS_USER -> tr("ai_agent.needs_user")
    record.phase == AgentRunPhase.COMPLETED -> tr("ai_agent.outcome_unverified")
    record.phase == AgentRunPhase.CANCELLED -> tr("ai_agent.stopped")
    record.phase == AgentRunPhase.FAILED -> tr("ai_agent.failed")
    else -> tr("ai_agent.status_unverified")
}

private fun devicePanelWidth(widthDp: Float): Dp =
    if (widthDp >= 1280f) 400.dp else 320.dp

// ============ Top device status bar (44dp full width) ============

@Composable
private fun AgentConversation(
    messages: List<AgentMessage>,
    selectedMode: AgentTaskMode,
    readiness: AgentReadiness,
    errorMessage: String?,
    publicActivity: AgentPublicActivityState,
    pendingConfirmation: AgentStep?,
    boundDeviceId: String?,
    reduceMotion: Boolean,
    onRetry: (String) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenDevices: () -> Unit,
    canSubmitQuickPrompt: (String) -> Boolean,
    onQuickPrompt: (String) -> Unit,
    onConfirmApprove: (String) -> Unit,
    onConfirmReject: (String) -> Unit,
    onConfirmStop: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (shouldShowAgentGuide(messages) && errorMessage == null && pendingConfirmation == null) {
        AgentWorkspaceWelcome(onPrompt = onQuickPrompt, modifier = modifier.fillMaxSize())
        return
    }
    val listState = rememberLazyListState()
    val activeRun = publicActivity.activeRun
    val followThresholdPx = with(LocalDensity.current) { 64.dp.roundToPx() }
    val conversationItems = remember(messages, publicActivity, errorMessage, pendingConfirmation) {
        val visibleMessages = messages.filter { it.role != AgentMessageRole.SYSTEM }
        val assistantRunIds = visibleMessages.asSequence()
            .filter { it.role == AgentMessageRole.ASSISTANT }
            .mapNotNull { it.runId }
            .toSet()
        buildList<AgentConversationItem> {
            if (shouldShowAgentGuide(messages)) add(AgentConversationItem.Guide)
            visibleMessages.forEach { message ->
                add(AgentConversationItem.Message(message))
                if (message.role == AgentMessageRole.USER) {
                    message.runId?.let(publicActivity.runs::get)?.let { run ->
                        add(AgentConversationItem.Activity(message, run))
                        if (run.responseText.isNotBlank() && run.runId !in assistantRunIds) {
                            add(AgentConversationItem.Streaming(run.runId, run.responseText))
                        }
                    }
                }
            }
            errorMessage?.takeIf { activeRun?.failure == null }?.let {
                add(AgentConversationItem.Error(it))
            }
            pendingConfirmation?.let { add(AgentConversationItem.Confirmation(it)) }
        }
    }
    val isNearLatest by remember(listState, followThresholdPx) {
        derivedStateOf {
            val layout = listState.layoutInfo
            if (layout.totalItemsCount == 0) {
                true
            } else {
                val lastVisible = layout.visibleItemsInfo.lastOrNull()
                lastVisible != null &&
                    lastVisible.index == layout.totalItemsCount - 1 &&
                    lastVisible.offset + lastVisible.size - layout.viewportEndOffset <= followThresholdPx
            }
        }
    }
    var followsLatest by remember { mutableStateOf(true) }
    var programmaticScroll by remember { mutableStateOf(false) }

    LaunchedEffect(listState, followThresholdPx) {
        snapshotFlow { listState.isScrollInProgress to isNearLatest }
            .collect { (isScrolling, nearLatest) ->
                if (!programmaticScroll && isScrolling) {
                    followsLatest = nearLatest
                } else if (!isScrolling && nearLatest) {
                    followsLatest = true
                }
            }
    }
    LaunchedEffect(conversationItems, followsLatest) {
        if (followsLatest && conversationItems.isNotEmpty()) {
            programmaticScroll = true
            try {
                listState.scrollToItem(
                    conversationItems.lastIndex,
                    agentLatestItemScrollOffset()
                )
            } finally {
                programmaticScroll = false
            }
        }
    }

    Box(modifier = modifier.fillMaxWidth()) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 28.dp, end = 28.dp, top = 20.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            items(
                items = conversationItems,
                key = AgentConversationItem::stableKey,
                contentType = AgentConversationItem::contentType
            ) { item ->
                when (item) {
                    AgentConversationItem.Guide -> Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        AgentWorkspaceWelcome(onPrompt = onQuickPrompt,
                            modifier = Modifier.widthIn(max = 760.dp))
                    }
                    is AgentConversationItem.Message -> Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        AgentMessageBubble(item.message)
                    }
                    is AgentConversationItem.Activity -> Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        AgentRunCard(
                            run = item.run,
                            reduceMotion = reduceMotion,
                            onRetry = { onRetry(item.userMessage.text) },
                            onOpenSettings = onOpenSettings,
                            onOpenDevices = onOpenDevices,
                            modifier = Modifier
                                .widthIn(max = 720.dp)
                                .fillMaxWidth()
                        )
                    }
                    is AgentConversationItem.Streaming -> Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        AgentStreamingResponse(item.text)
                    }
                    is AgentConversationItem.Error -> Surface(
                        modifier = Modifier
                            .widthIn(max = 720.dp)
                            .fillMaxWidth()
                            .border(1.dp, QadbTokens.danger, RoundedCornerShape(UiTokens.RadiusLarge)),
                        shape = RoundedCornerShape(UiTokens.RadiusLarge),
                        color = QadbTokens.dangerContainer
                    ) {
                        Text(
                            text = item.text,
                            modifier = Modifier.padding(UiTokens.SpaceLarge),
                            color = QadbTokens.dangerText,
                            fontSize = UiTokens.TextBody
                        )
                    }
                    is AgentConversationItem.Confirmation -> Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        AgentInlineConfirmationCard(
                            step = item.step,
                            boundDeviceId = boundDeviceId,
                            onApprove = { onConfirmApprove(item.step.id) },
                            onReject = { onConfirmReject(item.step.id) },
                            onStop = onConfirmStop,
                            modifier = Modifier
                                .widthIn(max = 720.dp)
                                .fillMaxWidth()
                        )
                    }
                }
            }
        }

        if (!followsLatest && !isNearLatest) {
            OutlinedButton(
                onClick = { followsLatest = true },
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = UiTokens.SpaceSmall)
            ) {
                Text(stringResource(Res.string.agent_back_to_latest))
            }
        }
    }
}

private sealed interface AgentConversationItem {
    val stableKey: String
    val contentType: String

    data object Guide : AgentConversationItem {
        override val stableKey = "agent-guide"
        override val contentType = "guide"
    }

    data class Message(val message: AgentMessage) : AgentConversationItem {
        override val stableKey = "message:${message.id}"
        override val contentType = "message"
    }

    data class Activity(
        val userMessage: AgentMessage,
        val run: AgentRunPresentation
    ) : AgentConversationItem {
        override val stableKey = "activity:${run.runId}"
        override val contentType = "activity"
    }

    data class Streaming(val runId: String, val text: String) : AgentConversationItem {
        override val stableKey = "streaming:$runId"
        override val contentType = "streaming"
    }

    data class Error(val text: String) : AgentConversationItem {
        override val stableKey = "agent-error"
        override val contentType = "error"
    }

    data class Confirmation(val step: AgentStep) : AgentConversationItem {
        override val stableKey = "confirmation:${step.id}"
        override val contentType = "confirmation"
    }
}

// ============ Message bubbles ============

@Composable
private fun AgentMessageBubble(message: AgentMessage) {
    val isUser = message.role == AgentMessageRole.USER
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        if (isUser) {
            Surface(
                modifier = Modifier.widthIn(max = 560.dp),
                shape = RoundedCornerShape(
                    topStart = 14.dp,
                    topEnd = 14.dp,
                    bottomEnd = 4.dp,
                    bottomStart = 14.dp
                ),
                color = QadbTokens.bg2,
                border = BorderStroke(1.dp, QadbTokens.brand.copy(alpha = 0.45f))
            ) {
                SelectionContainer {
                    Text(
                        text = message.text,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        color = QadbTokens.textPrimary,
                        style = TextStyle(
                            fontSize = 13.5.sp,
                            lineHeight = 21.sp,
                            fontWeight = FontWeight.Normal
                        )
                    )
                }
            }
        } else {
            val avatarDesc = stringResource(Res.string.agent_avatar_desc)
            Row(
                modifier = Modifier.widthIn(max = 720.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(QadbTokens.ai)
                        .semantics { contentDescription = avatarDesc },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "✦",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = QadbTokens.bg1,
                        border = BorderStroke(1.dp, QadbTokens.border)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            AgentMarkdownText(message.text)
                        }
                    }
                    AgentCopyChip(text = message.text)
                }
            }
        }
    }
}

@Composable
private fun AgentCopyChip(text: String) {
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }
    LaunchedEffect(copied) {
        if (copied) {
            delay(1600)
            copied = false
        }
    }
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(UiTokens.RadiusSmall))
            .clickable {
                clipboard.setText(AnnotatedString(text))
                copied = true
            }
            .padding(horizontal = 4.dp, vertical = 2.dp)
            .semantics {
                contentDescription = if (copied) tr("ai_agent.copied") else tr("ai_agent.copy_reply")
            }
    ) {
        Text(
            text = if (copied) tr("ai_agent.copied") else tr("ai_agent.copy"),
            fontSize = 11.sp,
            color = if (copied) QadbTokens.success else QadbTokens.textSecondary
        )
    }
}

@Composable
private fun AgentStreamingResponse(text: String) {
    AgentMarkdownText(
        text = text,
        modifier = Modifier.widthIn(max = 680.dp)
    )
}

// ============ Onboarding and quick prompts ============

private data class ToolCallPresentation(
    val key: String,
    val tool: AgentPublicToolSummary,
    val startedAtMs: Long,
    val result: AgentPublicToolResult?,
    val stage: AgentPublicStage
)

private data class ThinkingPresentation(
    val key: String,
    val stage: AgentPublicStage,
    val occurredAtMs: Long
)

private data class TimelineStepPresentation(
    val key: String,
    val stage: AgentPublicStage,
    val occurredAtMs: Long,
    val tool: AgentPublicToolSummary?,
    val result: AgentPublicToolResult?
)

private enum class ToolCallStatus { DONE, PENDING, RUNNING, UNVERIFIED, FAILED }

/** Pairs ToolStarted and ToolFinished activity items into tool-call cards, favoring the later result. */
private fun buildToolCallPresentations(activities: List<AgentPublicActivityItem>): List<ToolCallPresentation> {
    val cards = mutableListOf<ToolCallPresentation>()
    activities.forEach { activity ->
        val tool = activity.tool ?: return@forEach
        val last = cards.lastOrNull()
        if (last != null && last.result == null && last.tool == tool) {
            cards[cards.size - 1] = last.copy(result = activity.result, stage = activity.stage)
        } else {
            cards.add(
                ToolCallPresentation("tool-${activity.sequence}", tool, activity.occurredAtMs, activity.result, activity.stage)
            )
        }
    }
    return cards
}

/** Collapses UNDERSTANDING and PLANNING activity into reasoning cards, merging adjacent stages and showing up to three. */
private fun buildThinkingPresentations(activities: List<AgentPublicActivityItem>): List<ThinkingPresentation> {
    val cards = mutableListOf<ThinkingPresentation>()
    activities.forEach { activity ->
        if (activity.tool == null && activity.stage in setOf(AgentPublicStage.UNDERSTANDING, AgentPublicStage.PLANNING)) {
            val last = cards.lastOrNull()
            if (last != null && last.stage == activity.stage) {
                cards[cards.size - 1] = last.copy(occurredAtMs = activity.occurredAtMs)
            } else {
                cards.add(ThinkingPresentation("think-${activity.sequence}", activity.stage, activity.occurredAtMs))
            }
        }
    }
    return cards.takeLast(3)
}

private fun timelineStepsFrom(
    run: AgentRunPresentation,
    toolCards: List<ToolCallPresentation>
): List<TimelineStepPresentation> {
    if (toolCards.isNotEmpty()) {
        return toolCards.map {
            TimelineStepPresentation(it.key, it.stage, it.startedAtMs, it.tool, it.result)
        }
    }
    // Fallback: de-duplicate the stage sequence.
    val steps = mutableListOf<TimelineStepPresentation>()
    run.activities.forEach { activity ->
        if (activity.tool == null) {
            val last = steps.lastOrNull()
            if (last == null || last.stage != activity.stage) {
                steps.add(
                    TimelineStepPresentation("stage-${activity.sequence}", activity.stage, activity.occurredAtMs, null, null)
                )
            }
        }
    }
    return steps.takeLast(8)
}

@Composable
private fun AgentRunCard(
    run: AgentRunPresentation,
    reduceMotion: Boolean,
    onRetry: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenDevices: () -> Unit,
    modifier: Modifier = Modifier
) {
    val thinkingCards = remember(run.runId, run.activities) { buildThinkingPresentations(run.activities) }
    val toolCards = remember(run.runId, run.activities) { buildToolCallPresentations(run.activities) }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        thinkingCards.forEach { card ->
            AgentThinkingCard(
                stage = card.stage,
                occurredAtMs = card.occurredAtMs
            )
        }
        toolCards.forEach { card ->
            AgentToolCallCard(
                entry = card,
                runStatus = run.status,
                reduceMotion = reduceMotion
            )
        }
        AgentActivityProgressCard(
            run = run,
            toolCards = toolCards
        )
        run.failure?.let { failure ->
            AgentRunFailureCard(
                failure = failure,
                onRetry = onRetry,
                onOpenSettings = onOpenSettings,
                onOpenDevices = onOpenDevices
            )
        }
    }
}

@Composable
private fun AgentThinkingCard(
    stage: AgentPublicStage,
    occurredAtMs: Long,
    modifier: Modifier = Modifier
) {
    var expanded by remember(stage, occurredAtMs) { mutableStateOf(false) }
    val toggleDesc = stringResource(if (expanded) Res.string.agent_collapse else Res.string.agent_expand)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, QadbTokens.aiBorder, RoundedCornerShape(UiTokens.RadiusMedium)),
        shape = RoundedCornerShape(UiTokens.RadiusMedium),
        color = QadbTokens.aiContainer
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = IconParkIcons.Star,
                    contentDescription = null,
                    tint = QadbTokens.ai,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = stringResource(Res.string.agent_think_title),
                    color = QadbTokens.textPrimary,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = publicStageLabel(stage),
                    color = QadbTokens.textSecondary,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = IconParkIcons.ArrowDown,
                    contentDescription = toggleDesc,
                    tint = QadbTokens.textSecondary,
                    modifier = Modifier
                        .size(14.dp)
                        .rotate(if (expanded) 180f else 0f)
                )
            }
            if (expanded) {
                Text(
                    text = publicStageLabel(stage),
                    color = QadbTokens.textPrimary,
                    style = TextStyle(fontSize = 13.sp, lineHeight = 21.sp),
                    modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 12.dp)
                )
            }
        }
    }
}

@Composable
private fun AgentToolCallCard(
    entry: ToolCallPresentation,
    runStatus: AgentPublicRunStatus,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier
) {
    var expanded by remember(entry.key) { mutableStateOf(false) }
    val status = when {
        entry.result == null && runStatus == AgentPublicRunStatus.WAITING_CONFIRMATION -> ToolCallStatus.PENDING
        entry.result == null -> ToolCallStatus.RUNNING
        entry.result == AgentPublicToolResult.SUCCEEDED ||
            entry.result == AgentPublicToolResult.RECOVERED -> ToolCallStatus.DONE
        entry.result == AgentPublicToolResult.UNVERIFIED -> ToolCallStatus.UNVERIFIED
        else -> ToolCallStatus.FAILED
    }
    val statusLabel = when (status) {
        ToolCallStatus.DONE -> stringResource(Res.string.agent_tool_done)
        ToolCallStatus.PENDING -> stringResource(Res.string.agent_step_confirm)
        ToolCallStatus.RUNNING -> stringResource(Res.string.agent_step_running)
        ToolCallStatus.UNVERIFIED -> stringResource(Res.string.agent_step_unverified)
        ToolCallStatus.FAILED -> stringResource(Res.string.agent_step_failed)
    }
    val statusColor = when (status) {
        ToolCallStatus.DONE -> QadbTokens.success
        ToolCallStatus.PENDING -> QadbTokens.warning
        ToolCallStatus.RUNNING -> QadbTokens.brand
        ToolCallStatus.UNVERIFIED -> QadbTokens.warning
        ToolCallStatus.FAILED -> QadbTokens.danger
    }
    val toggleDesc = stringResource(if (expanded) Res.string.agent_collapse else Res.string.agent_expand)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, QadbTokens.aiBorder, RoundedCornerShape(UiTokens.RadiusMedium)),
        shape = RoundedCornerShape(UiTokens.RadiusMedium),
        color = QadbTokens.aiContainer
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = IconParkIcons.Terminal,
                    contentDescription = null,
                    tint = QadbTokens.ai,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = toolCommandName(entry.tool.kind),
                    color = QadbTokens.textPrimary,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
                Text(
                    text = toolArgsSummary(entry.tool),
                    color = QadbTokens.textSecondary,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                AgentStatusDot(
                    color = statusColor,
                    breathing = status == ToolCallStatus.RUNNING,
                    reduceMotion = reduceMotion
                )
                Text(
                    text = statusLabel,
                    color = statusColor,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = formatClockTime(entry.startedAtMs),
                    color = QadbTokens.textSecondary,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp
                )
                Icon(
                    imageVector = IconParkIcons.ArrowDown,
                    contentDescription = toggleDesc,
                    tint = QadbTokens.textSecondary,
                    modifier = Modifier
                        .size(14.dp)
                        .rotate(if (expanded) 180f else 0f)
                )
            }
            if (expanded) {
                Column(
                    modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = stringResource(Res.string.agent_cmd_prefix, toolCommandWithArgs(entry.tool)),
                        color = QadbTokens.textPrimary,
                        fontFamily = FontFamily.Monospace,
                        style = TextStyle(fontSize = 12.sp, lineHeight = 19.sp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(QadbTokens.bg3, RoundedCornerShape(UiTokens.RadiusSmall))
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                    entry.result?.let { result ->
                        Text(
                            text = stringResource(Res.string.agent_cmd_result, publicToolResultLabel(result)),
                            color = QadbTokens.textSecondary,
                            fontFamily = FontFamily.Monospace,
                            style = TextStyle(fontSize = 11.5.sp, lineHeight = 17.sp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AgentActivityProgressCard(
    run: AgentRunPresentation,
    toolCards: List<ToolCallPresentation>,
    modifier: Modifier = Modifier
) {
    val statusBadge = runStatusBadge(run)
    val steps = remember(run.runId, run.activities, toolCards) { timelineStepsFrom(run, toolCards) }
    val doneCount = steps.count {
        it.result == AgentPublicToolResult.SUCCEEDED || it.result == AgentPublicToolResult.RECOVERED
    }
    val metrics = run.metrics
    val stageLiveRegion = if (
        run.status == AgentPublicRunStatus.FAILED ||
        run.status == AgentPublicRunStatus.WAITING_CONFIRMATION
    ) {
        LiveRegionMode.Assertive
    } else {
        LiveRegionMode.Polite
    }
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, QadbTokens.border, RoundedCornerShape(UiTokens.RadiusMedium))
            .semantics { liveRegion = stageLiveRegion },
        shape = RoundedCornerShape(UiTokens.RadiusMedium),
        color = QadbTokens.bg1
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(Res.string.agent_activity_progress),
                    color = QadbTokens.textPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                AgentBadge(statusBadge)
                Spacer(Modifier.weight(1f))
                Text(
                    text = if (metrics.deviceActionLimit > 0) {
                        tr("ai_agent.steps_1_d_2_d_3_d").format(metrics.deviceActions, metrics.deviceActionLimit, doneCount)
                    } else {
                        stringResource(Res.string.agent_activity_steps_done, steps.size, doneCount)
                    },
                    color = QadbTokens.textSecondary,
                    fontSize = UiTokens.TextCaption
                )
            }
            if (steps.isEmpty()) {
                Text(
                    text = stringResource(Res.string.agent_stage_understanding),
                    color = QadbTokens.textSecondary,
                    fontSize = UiTokens.TextCaption,
                    modifier = Modifier.padding(top = 4.dp, bottom = 4.dp)
                )
            } else {
                steps.forEachIndexed { index, step ->
                    AgentTimelineStepRow(
                        step = step,
                        isLast = index == steps.lastIndex,
                        runStatus = run.status
                    )
                }
            }
            if (metrics.modelCalls > 0 || metrics.totalTokens > 0) {
                Box(Modifier.fillMaxWidth().height(1.dp).background(QadbTokens.divider))
                Text(
                    text = metricsCallsLine(metrics),
                    color = QadbTokens.textSecondary,
                    fontFamily = FontFamily.Monospace,
                    fontSize = UiTokens.TextCaption,
                    modifier = Modifier.padding(top = 4.dp)
                )
                Text(
                    text = if (!metrics.tokenUsageKnown) tr("ai_agent.token_usage_unknown") else stringResource(
                        Res.string.agent_activity_budget_tokens,
                        metrics.promptTokens,
                        metrics.completionTokens,
                        metrics.cachedTokens,
                        metrics.totalTokens
                    ),
                    color = QadbTokens.textSecondary,
                    fontFamily = FontFamily.Monospace,
                    fontSize = UiTokens.TextCaption
                )
            }
        }
    }
}

@Composable
private fun metricsCallsLine(metrics: AgentPublicMetrics): String = if (metrics.modelCallLimit > 0) {
    stringResource(
        Res.string.agent_activity_budget_calls,
        metrics.modelCalls,
        metrics.modelCallLimit,
        metrics.visionCalls,
        metrics.visionCallLimit,
        metrics.replans,
        metrics.replanLimit
    )
} else {
    stringResource(
        Res.string.agent_activity_usage_calls,
        metrics.modelCalls,
        metrics.visionCalls,
        metrics.replans
    )
}

@Composable
private fun AgentTimelineStepRow(
    step: TimelineStepPresentation,
    isLast: Boolean,
    runStatus: AgentPublicRunStatus,
    modifier: Modifier = Modifier
) {
    val stepColor = when {
        step.result == AgentPublicToolResult.SUCCEEDED ||
            step.result == AgentPublicToolResult.RECOVERED -> QadbTokens.success
        step.result == AgentPublicToolResult.FAILED ||
            step.result == AgentPublicToolResult.DENIED -> QadbTokens.danger
        step.result == AgentPublicToolResult.UNVERIFIED -> QadbTokens.warning
        step.result == null && isLast &&
            runStatus == AgentPublicRunStatus.WAITING_CONFIRMATION -> QadbTokens.warning
        step.result == null && isLast &&
            (runStatus == AgentPublicRunStatus.RUNNING || runStatus == AgentPublicRunStatus.CANCELLING) ->
            QadbTokens.brand
        else -> QadbTokens.textMuted
    }
    val stepText = step.tool?.let { publicToolLabel(it) } ?: publicStageLabel(step.stage)
    val stepSub = when {
        step.result == null && isLast &&
            runStatus == AgentPublicRunStatus.WAITING_CONFIRMATION ->
            stringResource(Res.string.agent_step_confirm)
        step.tool != null -> formatClockTime(step.occurredAtMs) + " · " + toolCommandName(step.tool.kind)
        else -> formatClockTime(step.occurredAtMs) + " · " + publicStageLabel(step.stage)
    }
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(
            modifier = Modifier.width(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                Modifier
                    .padding(top = 4.dp)
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(stepColor)
            )
            if (!isLast) {
                Box(
                    Modifier
                        .width(1.dp)
                        .height(24.dp)
                        .background(QadbTokens.divider)
                )
            }
        }
        Column(modifier = Modifier.padding(bottom = 12.dp)) {
            Text(
                text = stepText,
                color = QadbTokens.textPrimary,
                fontSize = 13.sp
            )
            Text(
                text = stepSub,
                color = QadbTokens.textSecondary,
                fontFamily = FontFamily.Monospace,
                fontSize = 11.5.sp
            )
        }
    }
}

@Composable
private fun AgentRunFailureCard(
    failure: AgentFailure,
    onRetry: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenDevices: () -> Unit,
    modifier: Modifier = Modifier
) {
    val actionLabel = when (failure.suggestedAction) {
        AgentFailureAction.RETRY -> stringResource(Res.string.file_browser_retry)
        AgentFailureAction.OPEN_MODEL_SETTINGS -> stringResource(Res.string.agent_open_settings)
        AgentFailureAction.OPEN_DEVICES -> stringResource(Res.string.agent_open_devices)
        AgentFailureAction.NONE -> null
    }
    val failureDetailText = buildString {
        append(publicFailureLabel(failure))
        appendLine()
        appendLine(
            tr("ai_agent.stage_subsystem_code", publicFailureStageLabel(failure), publicFailureSubsystemLabel(failure), failure.code.name.lowercase())
        )
        failure.technicalDetail?.takeIf { it.isNotBlank() }?.let { appendLine(it) }
    }
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, QadbTokens.danger, RoundedCornerShape(UiTokens.RadiusMedium)),
        shape = RoundedCornerShape(UiTokens.RadiusMedium),
        color = QadbTokens.dangerContainer
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = IconParkIcons.ShieldAlert,
                    contentDescription = null,
                    tint = QadbTokens.danger,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = publicFailureLabel(failure),
                    color = QadbTokens.dangerText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Text(
                text = tr("ai_agent.stage_subsystem_code", publicFailureStageLabel(failure), publicFailureSubsystemLabel(failure), failure.code.name.lowercase()),
                color = QadbTokens.dangerText.copy(alpha = 0.85f),
                fontSize = UiTokens.TextCaption
            )
            if (actionLabel != null || failure.technicalDetail != null) {
                val clipboard = LocalClipboardManager.current
                var copied by remember { mutableStateOf(false) }
                LaunchedEffect(copied) {
                    if (copied) {
                        delay(1600)
                        copied = false
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (actionLabel != null) {
                        OutlinedButton(
                            onClick = when (failure.suggestedAction) {
                                AgentFailureAction.RETRY -> onRetry
                                AgentFailureAction.OPEN_MODEL_SETTINGS -> onOpenSettings
                                AgentFailureAction.OPEN_DEVICES -> onOpenDevices
                                AgentFailureAction.NONE -> ({})
                            }
                        ) {
                            Text(actionLabel)
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(failureDetailText))
                            copied = true
                        }
                    ) {
                        Text(if (copied) tr("ai_agent.copied") else tr("ai_agent.copy_details"))
                    }
                }
            }
        }
    }
}

// ============ Inline confirmation card for sensitive actions (replaces AlertDialog) ============

@Composable
private fun AgentInlineConfirmationCard(
    step: AgentStep,
    boundDeviceId: String?,
    onApprove: () -> Unit,
    onReject: () -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier
) {
    val actionName = actionDisplayName(step.action)
    val description = if (step.confirmationReason.isNotBlank()) {
        stringResource(Res.string.agent_sensitive_reason, actionName, step.confirmationReason)
    } else {
        stringResource(Res.string.agent_sensitive_desc, actionName)
    }
    val confirmLabel = if (
        step.confirmationReason.contains("发送", ignoreCase = true) ||
        step.confirmationReason.contains("send", ignoreCase = true)
    ) {
        stringResource(Res.string.agent_confirm_send)
    } else {
        tr("ai_agent.allow_once")
    }
    val impact = when (val action = step.action) {
        is AgentAction.ClearAppData -> tr("ai_agent.will_clear_app_data_for", action.packageName)
        is AgentAction.UninstallPackage -> tr("ai_agent.will_uninstall", action.packageName)
        is AgentAction.ExternalApproval -> when (action.actionKind) {
            "manage_app_clear", "manage_app_clear_data" -> tr("ai_agent.will_clear_data_for_the_target_app")
            "manage_app_uninstall" -> tr("ai_agent.will_uninstall_the_target_app")
            "manage_app_stop", "manage_app_force_stop" -> tr("ai_agent.will_stop_the_target_app")
            else -> tr("ai_agent.will_perform_the_shown_device_action")
        }
        else -> tr("ai_agent.will_perform_the_shown_device_action")
    }
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, QadbTokens.danger, RoundedCornerShape(UiTokens.RadiusMedium)),
        shape = RoundedCornerShape(UiTokens.RadiusMedium),
        color = QadbTokens.dangerContainer
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = IconParkIcons.ShieldAlert,
                    contentDescription = null,
                    tint = QadbTokens.danger,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = stringResource(Res.string.agent_confirm_title, actionName),
                    color = QadbTokens.dangerText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.weight(1f))
                AgentBadge(BadgeSpec(stringResource(Res.string.agent_badge_waiting), QadbTokens.warningContainer, QadbTokens.warningText))
            }
            Text(
                text = description,
                color = QadbTokens.dangerText,
                style = MaterialTheme.typography.body1.copy(fontSize = 13.sp, lineHeight = 20.sp)
            )
            Text(
                text = if (step.action is AgentAction.ExternalApproval) {
                    tr("ai_agent.impact", impact)
                } else {
                    tr("ai_agent.device_impact", boundDeviceId ?: tr("agent.unknown"), impact)
                },
                color = QadbTokens.dangerText,
                style = MaterialTheme.typography.body2.copy(fontSize = 12.sp, lineHeight = 18.sp)
            )
            (step.action as? AgentAction.ExternalApproval)?.let { approval ->
                Text(
                    text = tr("ai_agent.device_target_none_use_only_version_binding", approval.deviceId, approval.actionTarget, approval.taskVersion, approval.actionDigest.take(12), approval.expiresInMs / 1000),
                    color = QadbTokens.dangerText,
                    style = MaterialTheme.typography.body2.copy(fontSize = 12.sp, lineHeight = 18.sp)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AgentActionButton(
                    label = confirmLabel,
                    containerColor = QadbTokens.danger,
                    contentColor = Color.White,
                    onClick = onApprove
                )
                AgentActionButton(
                    label = stringResource(Res.string.cancel),
                    containerColor = QadbTokens.bg1,
                    contentColor = QadbTokens.textPrimary,
                    borderColor = QadbTokens.border,
                    onClick = onReject
                )
                AgentActionButton(
                    label = tr("ai_agent.stop_task"),
                    containerColor = QadbTokens.bg1,
                    contentColor = QadbTokens.dangerText,
                    borderColor = QadbTokens.danger,
                    onClick = onStop
                )
            }
        }
    }
}

// ============ Bottom input area ============

// ============ Right-side device panel ============

@Composable
private fun DevicePreviewPanel(
    screenshot: ByteArray?,
    pageSignature: String?,
    pageChanged: Boolean?,
    totalTokens: Int?,
    lastRequestUsage: AgentUsage?,
    contextWindowTokens: Int?,
    compactionCount: Int,
    lastObservedAtMs: Long?,
    reduceMotion: Boolean,
    running: Boolean,
    onCollapse: () -> Unit,
    modifier: Modifier = Modifier
) {
    val deviceImage = remember(screenshot) {
        screenshot?.let { bytes -> runCatching { SkiaImage.makeFromEncoded(bytes).toComposeImageBitmap() }.getOrNull() }
    }
    val collapseDesc = stringResource(Res.string.agent_collapse_panel)
    Row(modifier = modifier) {
        Box(Modifier.width(1.dp).fillMaxHeight().background(QadbTokens.divider))
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(QadbTokens.bg1)
        ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 14.dp, end = 8.dp, bottom = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(Res.string.agent_preview_title),
                color = QadbTokens.textPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onCollapse)
                    .semantics { contentDescription = collapseDesc },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = IconParkIcons.ChevronUp,
                    contentDescription = null,
                    tint = QadbTokens.textSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(QadbTokens.bg1, RoundedCornerShape(UiTokens.RadiusLarge))
                    .border(1.dp, QadbTokens.border, RoundedCornerShape(UiTokens.RadiusLarge))
                    .padding(12.dp)
            ) {
                if (deviceImage != null) {
                    Image(
                        bitmap = deviceImage,
                        contentDescription = stringResource(Res.string.agent_preview_title),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 300.dp),
                        contentScale = ContentScale.Fit
                    )
                } else {
                    Image(
                        painter = painterResource(Res.drawable.agent_device_placeholder),
                        contentDescription = stringResource(Res.string.agent_preview_unavailable),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp),
                        contentScale = ContentScale.Fit
                    )
                }
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(2.dp)
                        .background(Color(0xD10F1219), RoundedCornerShape(UiTokens.RadiusSmall))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .widthIn(max = 210.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(Res.string.agent_page_id, pageSignature?.take(28) ?: "—"),
                        color = Color(0xFFE8EAED),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (pageChanged != null) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(2.dp),
                        shape = RoundedCornerShape(UiTokens.BadgeRadius),
                        color = if (pageChanged) QadbTokens.infoContainer else QadbTokens.bg2
                    ) {
                        Text(
                            text = stringResource(if (pageChanged) Res.string.agent_changed else Res.string.agent_stable),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            color = if (pageChanged) QadbTokens.infoText else QadbTokens.textSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            AgentObservationCard(
                running = running,
                lastObservedAtMs = lastObservedAtMs,
                pageSignature = pageSignature,
                pageChanged = pageChanged,
                reduceMotion = reduceMotion
            )
            AgentTokenCard(
                totalTokens = totalTokens,
                lastRequestUsage = lastRequestUsage,
                contextWindowTokens = contextWindowTokens,
                compactionCount = compactionCount
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = 14.dp)
        ) {
            Surface(
                onClick = onCollapse,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(UiTokens.RadiusSmall),
                color = QadbTokens.bg1,
                border = BorderStroke(1.dp, QadbTokens.border)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(Res.string.agent_collapse_panel),
                        color = QadbTokens.textPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
        }
    }
}

@Composable
private fun AgentObservationCard(
    running: Boolean,
    lastObservedAtMs: Long?,
    pageSignature: String?,
    pageChanged: Boolean?,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier
) {
    val caption = if (lastObservedAtMs != null) {
        stringResource(
            Res.string.agent_obs_recent,
            formatClockTime(lastObservedAtMs),
            relativeAgoLabel(lastObservedAtMs)
        )
    } else {
        tr("ai_agent.no_device_frame_yet")
    }
    val pageState = when (pageChanged) {
        true -> stringResource(Res.string.agent_changed)
        false -> stringResource(Res.string.agent_stable)
        null -> tr("ai_agent.unavailable")
    }
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(
                1.dp,
                QadbTokens.border,
                RoundedCornerShape(UiTokens.RadiusMedium)
            ),
        shape = RoundedCornerShape(UiTokens.RadiusMedium),
        color = QadbTokens.bg1
    ) {
        Column(
            modifier = Modifier.padding(start = 14.dp, top = 12.dp, end = 14.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(Res.string.agent_obs_mode_title),
                        color = QadbTokens.textPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    AgentBadge(BadgeSpec("BETA", QadbTokens.aiContainer, QadbTokens.aiText))
                }
                Text(
                    text = tr("ai_agent.read_only"),
                    color = QadbTokens.textSecondary,
                    fontSize = 11.sp
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AgentStatusDot(
                        color = if (running) QadbTokens.brand else QadbTokens.textMuted,
                        breathing = running,
                        reduceMotion = reduceMotion
                    )
                    Text(
                        text = if (running) tr("ai_agent.task_running_captures_frames_as_needed") else tr("ai_agent.not_observing_last_frame_is_not_live"),
                        color = QadbTokens.textSecondary,
                        fontSize = 12.sp
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = caption,
                    color = QadbTokens.textSecondary,
                    fontFamily = FontFamily.Monospace,
                    style = TextStyle(fontSize = 11.sp, lineHeight = 17.sp)
                )
                Text(
                    text = stringResource(Res.string.agent_page_id, pageSignature?.take(24) ?: "—") + " · " + pageState,
                    color = QadbTokens.textSecondary,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun AgentTokenCard(
    totalTokens: Int?,
    lastRequestUsage: AgentUsage?,
    contextWindowTokens: Int?,
    compactionCount: Int,
    modifier: Modifier = Modifier
) {
    val ratio = agentContextFillFraction(lastRequestUsage, contextWindowTokens)
    val contextLabel = lastRequestUsage?.promptTokens?.takeIf { it > 0 }
        ?.let(::formatNumber) ?: tr("ai_agent.unavailable")
    val windowLabel = contextWindowTokens?.takeIf { it > 0 }
        ?.let(::formatNumber) ?: tr("ai_agent.unavailable")
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, QadbTokens.border, RoundedCornerShape(UiTokens.RadiusMedium)),
        shape = RoundedCornerShape(UiTokens.RadiusMedium),
        color = QadbTokens.bg1
    ) {
        Column(
            modifier = Modifier.padding(start = 14.dp, top = 12.dp, end = 14.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(Res.string.agent_token_title),
                    color = QadbTokens.textPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                if (compactionCount > 0) {
                    AgentBadge(
                        BadgeSpec(
                            stringResource(Res.string.agent_token_compacted, compactionCount),
                            QadbTokens.warningContainer,
                            QadbTokens.warningText
                        )
                    )
                }
            }
            if (ratio != null) {
                val meterColor = when {
                    ratio >= 0.9f -> QadbTokens.danger
                    ratio >= 0.75f -> QadbTokens.warning
                    else -> QadbTokens.brand
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(UiTokens.BadgeRadius))
                        .background(QadbTokens.bg3)
                        .semantics {
                            contentDescription = tr("ai_agent.last_request_input_context_window", contextLabel, windowLabel)
                        }
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth(ratio)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(UiTokens.BadgeRadius))
                            .background(meterColor)
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = tr("ai_agent.task_total_tokens", totalTokens?.let(::formatNumber) ?: "--"),
                    color = QadbTokens.textSecondary,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.5.sp
                )
                Text(
                    text = tr("ai_agent.last_input_window", contextLabel, windowLabel),
                    color = QadbTokens.textSecondary,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.5.sp
                )
            }
        }
    }
}

// ============ Shared widgets ============

private data class BadgeSpec(val text: String, val container: Color, val textColor: Color)

@Composable
private fun AgentBadge(spec: BadgeSpec, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(UiTokens.BadgeRadius),
        color = spec.container
    ) {
        Text(
            text = spec.text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            color = spec.textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun AgentStatusDot(
    color: Color,
    breathing: Boolean = false,
    reduceMotion: Boolean = true,
    modifier: Modifier = Modifier,
    size: Dp = 8.dp
) {
    val alpha = if (breathing && !reduceMotion) {
        val transition = rememberInfiniteTransition()
        val animatedAlpha by transition.animateFloat(
            initialValue = 1f,
            targetValue = 0.35f,
            animationSpec = infiniteRepeatable(tween(durationMillis = 1200), RepeatMode.Reverse)
        )
        animatedAlpha
    } else {
        1f
    }
    Box(
        modifier
            .size(size)
            .clip(CircleShape)
            .background(color.copy(alpha = alpha))
    )
}

@Composable
private fun AgentActionButton(
    label: String,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    borderColor: Color? = null,
    enabled: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = RoundedCornerShape(UiTokens.RadiusSmall),
        color = containerColor,
        border = borderColor?.let { BorderStroke(1.dp, it) }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            leadingIcon?.invoke()
            Text(
                text = label,
                color = contentColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

// ============ Copy mapping and formatting ============

@Composable
private fun runStatusBadge(run: AgentRunPresentation): BadgeSpec = if (run.outcome == AgentTaskOutcome.ADVISORY_COMPLETED) {
    BadgeSpec(tr("ai_agent.response_generated"), QadbTokens.successContainer, QadbTokens.successText)
} else when (run.status) {
    AgentPublicRunStatus.COMPLETED -> when (run.verification.level) {
        AgentVerificationLevel.DETERMINISTIC -> BadgeSpec(
            tr("ai_agent.system_state_verified"),
            QadbTokens.successContainer,
            QadbTokens.successText
        )
        AgentVerificationLevel.VISUAL -> BadgeSpec(
            tr("ai_agent.visual_state_verified_2"),
            QadbTokens.successContainer,
            QadbTokens.successText
        )
        AgentVerificationLevel.HUMAN_CONFIRMED -> BadgeSpec(
            tr("ai_agent.human_confirmed"),
            QadbTokens.successContainer,
            QadbTokens.successText
        )
        else -> BadgeSpec(
            stringResource(Res.string.agent_badge_completed),
            QadbTokens.successContainer,
            QadbTokens.successText
        )
    }
    AgentPublicRunStatus.ENGINE_FINISHED -> BadgeSpec(
        tr("ai_agent.finished_outcome_unverified"),
        QadbTokens.warningContainer,
        QadbTokens.warningText
    )
    AgentPublicRunStatus.FAILED -> BadgeSpec(
        stringResource(Res.string.agent_badge_failed),
        QadbTokens.dangerContainer,
        QadbTokens.dangerText
    )
    AgentPublicRunStatus.CANCELLED -> BadgeSpec(
        stringResource(Res.string.agent_badge_cancelled),
        QadbTokens.bg3,
        QadbTokens.textTertiary
    )
    AgentPublicRunStatus.WAITING_CONFIRMATION -> BadgeSpec(
        stringResource(Res.string.agent_badge_waiting),
        QadbTokens.warningContainer,
        QadbTokens.warningText
    )
    AgentPublicRunStatus.CANCELLING -> BadgeSpec(
        tr("ai_agent.stopping"),
        QadbTokens.infoContainer,
        QadbTokens.infoText
    )
    AgentPublicRunStatus.RUNNING -> BadgeSpec(
        stringResource(Res.string.agent_badge_in_progress),
        QadbTokens.infoContainer,
        QadbTokens.infoText
    )
}

@Composable
private fun runStatusBadge(status: AgentPublicRunStatus): BadgeSpec = when (status) {
    AgentPublicRunStatus.COMPLETED -> BadgeSpec(
        stringResource(Res.string.agent_badge_completed),
        QadbTokens.successContainer,
        QadbTokens.successText
    )
    AgentPublicRunStatus.ENGINE_FINISHED -> BadgeSpec(
        tr("ai_agent.finished_outcome_unverified"),
        QadbTokens.warningContainer,
        QadbTokens.warningText
    )
    AgentPublicRunStatus.FAILED -> BadgeSpec(
        stringResource(Res.string.agent_badge_failed),
        QadbTokens.dangerContainer,
        QadbTokens.dangerText
    )
    AgentPublicRunStatus.CANCELLED -> BadgeSpec(
        stringResource(Res.string.agent_badge_cancelled),
        QadbTokens.bg3,
        QadbTokens.textTertiary
    )
    AgentPublicRunStatus.WAITING_CONFIRMATION -> BadgeSpec(
        stringResource(Res.string.agent_badge_waiting),
        QadbTokens.warningContainer,
        QadbTokens.warningText
    )
    AgentPublicRunStatus.CANCELLING -> BadgeSpec(
        tr("ai_agent.stopping"),
        QadbTokens.infoContainer,
        QadbTokens.infoText
    )
    AgentPublicRunStatus.RUNNING -> BadgeSpec(
        stringResource(Res.string.agent_badge_in_progress),
        QadbTokens.infoContainer,
        QadbTokens.infoText
    )
}

/** Monospaced, language-neutral tool command name mapped directly from the tool kind. */
private fun toolCommandName(kind: AgentPublicToolKind): String = when (kind) {
    AgentPublicToolKind.SEMANTIC_GOAL -> "semantic"
    AgentPublicToolKind.OBSERVE_DEVICE -> "observe"
    AgentPublicToolKind.FIND_APP -> "pm list packages"
    AgentPublicToolKind.OPEN_APP -> "am start"
    AgentPublicToolKind.TAP -> "input tap"
    AgentPublicToolKind.SWIPE -> "input swipe"
    AgentPublicToolKind.INPUT_TEXT -> "input text"
    AgentPublicToolKind.KEY_EVENT -> "input keyevent"
    AgentPublicToolKind.WAIT -> "sleep"
    AgentPublicToolKind.FINISH -> "finish"
    AgentPublicToolKind.FORCE_STOP_APP -> "am force-stop"
    AgentPublicToolKind.CLEAR_APP_DATA -> "pm clear"
    AgentPublicToolKind.UNINSTALL_APP -> "pm uninstall"
    AgentPublicToolKind.REBOOT_DEVICE -> "reboot"
}

/**
 * Displays the command shape with omitted arguments. The public activity model deliberately excludes
 * private details such as coordinates, text, and package names, so the expanded code block never invents them.
 */
private fun toolCommandWithArgs(tool: AgentPublicToolSummary): String = when (tool.kind) {
    AgentPublicToolKind.SEMANTIC_GOAL -> "semantic …"
    AgentPublicToolKind.OBSERVE_DEVICE -> "observe"
    AgentPublicToolKind.FIND_APP -> "pm list packages …"
    AgentPublicToolKind.OPEN_APP -> "am start …"
    AgentPublicToolKind.TAP -> "input tap …"
    AgentPublicToolKind.SWIPE -> "input swipe …"
    AgentPublicToolKind.INPUT_TEXT -> "input text \"…\""
    AgentPublicToolKind.KEY_EVENT -> "input keyevent …"
    AgentPublicToolKind.WAIT -> "sleep …"
    AgentPublicToolKind.FINISH -> "finish"
    AgentPublicToolKind.FORCE_STOP_APP -> "am force-stop …"
    AgentPublicToolKind.CLEAR_APP_DATA -> "pm clear …"
    AgentPublicToolKind.UNINSTALL_APP -> "pm uninstall …"
    AgentPublicToolKind.REBOOT_DEVICE -> "reboot"
}

@Composable
private fun toolArgsSummary(tool: AgentPublicToolSummary): String = when (tool.kind) {
    AgentPublicToolKind.INPUT_TEXT -> stringResource(Res.string.agent_public_tool_input, tool.inputCharacterCount ?: 0)
    else -> publicToolLabel(tool)
}

private val CLOCK_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")

private fun formatClockTime(epochMs: Long): String =
    Instant.ofEpochMilli(epochMs).atZone(ZoneId.systemDefault()).format(CLOCK_FORMAT)

private fun formatNumber(value: Int): String = "%,d".format(value)

@Composable
private fun relativeAgoLabel(epochMs: Long): String {
    val seconds = ((System.currentTimeMillis() - epochMs) / 1000).coerceAtLeast(0)
    val compact = when {
        seconds < 60 -> "${seconds}s"
        seconds < 3600 -> "${seconds / 60}m"
        else -> "${seconds / 3600}h"
    }
    return stringResource(Res.string.agent_obs_ago, compact)
}

@Composable
private fun publicStageLabel(stage: AgentPublicStage): String = stringResource(
    when (stage) {
        AgentPublicStage.UNDERSTANDING -> Res.string.agent_stage_understanding
        AgentPublicStage.READING -> Res.string.agent_stage_reading
        AgentPublicStage.PLANNING -> Res.string.agent_stage_planning
        AgentPublicStage.EXECUTING -> Res.string.agent_stage_executing
        AgentPublicStage.VERIFYING -> Res.string.agent_stage_verifying
        AgentPublicStage.RECOVERING -> Res.string.agent_stage_recovering
        AgentPublicStage.WAITING_CONFIRMATION -> Res.string.agent_stage_waiting_confirmation
        AgentPublicStage.RESPONDING -> Res.string.agent_stage_responding
        AgentPublicStage.CANCELLING -> Res.string.agent_stage_cancelling
        AgentPublicStage.COMPLETED -> Res.string.agent_stage_completed
        AgentPublicStage.FAILED -> Res.string.agent_stage_failed
        AgentPublicStage.CANCELLED -> Res.string.agent_stage_cancelled
    }
)

@Composable
private fun publicToolLabel(tool: AgentPublicToolSummary): String = when (tool.kind) {
    AgentPublicToolKind.SEMANTIC_GOAL -> tr("ai_agent.execute_semantic_device_task")
    AgentPublicToolKind.OBSERVE_DEVICE -> stringResource(Res.string.agent_public_tool_observe)
    AgentPublicToolKind.FIND_APP -> stringResource(Res.string.agent_public_tool_find_app)
    AgentPublicToolKind.OPEN_APP -> stringResource(Res.string.agent_public_tool_open_app)
    AgentPublicToolKind.TAP -> stringResource(Res.string.agent_public_tool_tap)
    AgentPublicToolKind.SWIPE -> stringResource(Res.string.agent_public_tool_swipe)
    AgentPublicToolKind.INPUT_TEXT -> stringResource(
        Res.string.agent_public_tool_input,
        tool.inputCharacterCount ?: 0
    )
    AgentPublicToolKind.KEY_EVENT -> stringResource(Res.string.agent_public_tool_key)
    AgentPublicToolKind.WAIT -> stringResource(Res.string.agent_public_tool_wait)
    AgentPublicToolKind.FINISH -> stringResource(Res.string.agent_public_tool_finish)
    AgentPublicToolKind.FORCE_STOP_APP -> stringResource(Res.string.agent_public_tool_force_stop)
    AgentPublicToolKind.CLEAR_APP_DATA -> stringResource(Res.string.agent_public_tool_clear_data)
    AgentPublicToolKind.UNINSTALL_APP -> stringResource(Res.string.agent_public_tool_uninstall)
    AgentPublicToolKind.REBOOT_DEVICE -> stringResource(Res.string.agent_public_tool_reboot)
}

@Composable
private fun publicToolResultLabel(result: AgentPublicToolResult): String = stringResource(
    when (result) {
        AgentPublicToolResult.SUCCEEDED -> Res.string.agent_public_result_succeeded
        AgentPublicToolResult.RECOVERED -> Res.string.agent_public_result_recovered
        AgentPublicToolResult.UNVERIFIED -> Res.string.agent_public_result_unverified
        AgentPublicToolResult.FAILED -> Res.string.agent_public_result_failed
        AgentPublicToolResult.DENIED -> Res.string.agent_public_result_denied
    }
)

@Composable
private fun publicFailureLabel(failure: AgentFailure): String = stringResource(
    if (failure.code == AgentFailureCode.ENGINE_UNAVAILABLE) {
        Res.string.agent_failure_engine
    } else if (failure.code == AgentFailureCode.OUTCOME_UNCERTAIN) {
        Res.string.agent_failure_outcome_uncertain
    } else if (failure.code == AgentFailureCode.MODEL_CALL_TIMED_OUT) {
        Res.string.agent_failure_model_timeout
    } else when (failure.category) {
        AgentFailureCategory.PROTOCOL -> Res.string.agent_failure_protocol
        AgentFailureCategory.NETWORK -> Res.string.agent_failure_network
        AgentFailureCategory.RATE_LIMIT -> Res.string.agent_failure_rate_limit
        AgentFailureCategory.AUTHENTICATION -> Res.string.agent_failure_authentication
        AgentFailureCategory.DEVICE_DISCONNECTED -> Res.string.agent_failure_device
        AgentFailureCategory.DEVICE_EXECUTION -> Res.string.agent_failure_device_execution
        AgentFailureCategory.OBSERVATION -> Res.string.agent_failure_observation
        AgentFailureCategory.VERIFICATION -> Res.string.agent_failure_verification
        AgentFailureCategory.SAFETY_BLOCKED -> Res.string.agent_failure_safety
        AgentFailureCategory.BUDGET_EXHAUSTED -> Res.string.agent_failure_budget
        AgentFailureCategory.UNKNOWN -> Res.string.agent_failure_unknown
    }
)

private fun publicFailureStageLabel(failure: AgentFailure): String = when (failure.stage) {
    AgentFailureStage.CONFIGURATION -> tr("ai_agent.configuration")
    AgentFailureStage.UNDERSTANDING -> tr("ai_agent.understanding")
    AgentFailureStage.OBSERVING -> tr("ai_agent.observing")
    AgentFailureStage.PLANNING -> tr("ai_agent.planning")
    AgentFailureStage.EXECUTING -> tr("ai_agent.executing")
    AgentFailureStage.VERIFYING -> tr("ai_agent.verifying")
    AgentFailureStage.RECOVERING -> tr("ai_agent.recovering")
    AgentFailureStage.UNKNOWN -> tr("ai_agent.unknown")
}

private fun publicFailureSubsystemLabel(failure: AgentFailure): String = when (failure.subsystem) {
    AgentFailureSubsystem.PROVIDER -> "Provider"
    AgentFailureSubsystem.DEVICE_TRANSPORT -> tr("ai_agent.device_transport")
    AgentFailureSubsystem.OBSERVATION -> tr("ai_agent.observation")
    AgentFailureSubsystem.DEVICE_ACTION -> tr("ai_agent.device_action")
    AgentFailureSubsystem.VERIFICATION -> tr("ai_agent.verification")
    AgentFailureSubsystem.SAFETY_POLICY -> tr("ai_agent.safety_policy")
    AgentFailureSubsystem.ORCHESTRATOR -> tr("ai_agent.orchestrator")
    AgentFailureSubsystem.UNKNOWN -> tr("ai_agent.unknown")
}

@Composable
private fun actionDisplayName(action: AgentAction): String = when (action) {
    AgentAction.Observe -> stringResource(Res.string.agent_action_observe)
    is AgentAction.FindApp -> stringResource(Res.string.agent_action_find_app, action.query)
    is AgentAction.OpenApp -> stringResource(Res.string.agent_action_launch, action.query)
    is AgentAction.Tap -> stringResource(Res.string.agent_action_tap, action.x, action.y)
    is AgentAction.TapElement -> stringResource(Res.string.agent_action_tap_element, action.elementId)
    is AgentAction.Swipe -> stringResource(Res.string.agent_action_swipe)
    is AgentAction.InputText -> stringResource(Res.string.agent_action_input)
    is AgentAction.KeyEvent -> stringResource(Res.string.agent_action_key, action.key.name)
    is AgentAction.LaunchPackage -> stringResource(Res.string.agent_action_launch, action.packageName)
    is AgentAction.Wait -> stringResource(Res.string.agent_action_wait, action.durationMs)
    is AgentAction.Finish -> stringResource(Res.string.agent_action_finish)
    is AgentAction.ForceStopPackage -> stringResource(Res.string.agent_action_force_stop, action.packageName)
    is AgentAction.ClearAppData -> stringResource(Res.string.agent_action_clear_data, action.packageName)
    is AgentAction.UninstallPackage -> stringResource(Res.string.agent_action_uninstall, action.packageName)
    is AgentAction.ExternalApproval -> when (action.actionKind) {
        "manage_app_stop", "manage_app_force_stop" -> tr("ai_agent.stop_app")
        "manage_app_clear", "manage_app_clear_data" -> tr("ai_agent.clear_app_data")
        "manage_app_uninstall" -> tr("ai_agent.uninstall_app")
        else -> tr("ai_agent.external_device_action")
    }
    AgentAction.RebootDevice -> stringResource(Res.string.agent_action_reboot)
}
