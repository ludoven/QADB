package com.ludoven.adbtool.domain.terminal

import com.ludoven.adbtool.domain.adb.AdbCommand
import com.ludoven.adbtool.domain.adb.AdbCommandExecutor
import com.ludoven.adbtool.domain.adb.AdbCommandParser
import com.ludoven.adbtool.domain.adb.BuiltInCommandType
import com.ludoven.adbtool.domain.adb.CommandOutput
import com.ludoven.adbtool.domain.adb.DeviceRepository
import com.ludoven.adbtool.domain.adb.ParsedCommand
import com.ludoven.adbtool.domain.adb.RunningProcess
import com.ludoven.adbtool.util.tr
import java.util.UUID
import java.util.concurrent.atomic.AtomicLong
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class TerminalController(
    private val parser: AdbCommandParser = AdbCommandParser(),
    private val executor: AdbCommandExecutor = AdbCommandExecutor(),
    private val deviceRepository: DeviceRepository = DeviceRepository(),
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
) {
    private val maxLines = 5000
    private val maxHistory = 200
    private val outputBatchSize = 40
    private val outputFlushDelayMs = 80L
    private val lineCounter = AtomicLong(0)
    private val outputBufferLock = Any()
    private val pendingOutputLines = ArrayDeque<TerminalLine>()

    private var historyCursor = -1
    private var historyDraft = ""
    private var runningProcess: RunningProcess? = null
    private var runningJob: Job? = null
    private var pendingOutputFlushJob: Job? = null

    private val _session = MutableStateFlow(
        TerminalSession(
            id = UUID.randomUUID().toString(),
            title = "ADB Console",
            deviceId = null,
            mode = TerminalMode.QADB,
            history = emptyList(),
            isRunning = false,
            runningCommand = null,
            lines = emptyList(),
            devices = emptyList(),
            deviceDisplayNames = emptyMap()
        )
    )
    val session: StateFlow<TerminalSession> = _session.asStateFlow()

    private val _input = MutableStateFlow("")
    val input: StateFlow<String> = _input.asStateFlow()

    @Synchronized
    fun bindDeviceState(devices: List<String>, displayNames: Map<String, String>, selectedDevice: String?) {
        deviceRepository.update(devices, displayNames)
        val boundDevice = selectedDevice?.takeIf { it in devices } ?: devices.singleOrNull()
        val previous = _session.value
        if (previous.deviceId != boundDevice && previous.isRunning) {
            // A process keeps its original serial even after the device picker changes.
            runningJob?.cancel()
            runningProcess?.cancel()
            runningProcess = null
            switchToQadbMode()
            appendLine(TerminalLineType.STATUS, tr("terminal.device_changed_stopped_the_previous_session"))
        }
        _session.update { current ->
            current.copy(
                deviceId = boundDevice,
                devices = devices,
                deviceDisplayNames = displayNames
            )
        }
    }

    fun updateInput(text: String) {
        _input.value = text
        historyCursor = -1
    }

    fun clearOutput() = synchronized(outputBufferLock) {
        clearPendingOutput()
        _session.update { it.copy(lines = emptyList()) }
    }

    fun clearInput() {
        _input.value = ""
        historyCursor = -1
        historyDraft = ""
    }

    fun updateSearchQuery(query: String) {
        _session.update { it.copy(searchQuery = query) }
    }

    fun setFollowOutput(enabled: Boolean) {
        _session.update { it.copy(followOutput = enabled) }
    }

    fun previousHistory() {
        val history = _session.value.history
        if (history.isEmpty()) return

        if (historyCursor == -1) {
            historyDraft = _input.value
            historyCursor = 0
        } else if (historyCursor < history.lastIndex) {
            historyCursor += 1
        }

        _input.value = history[historyCursor]
    }

    fun nextHistory() {
        val history = _session.value.history
        if (history.isEmpty() || historyCursor == -1) return

        if (historyCursor == 0) {
            historyCursor = -1
            _input.value = historyDraft
            return
        }

        historyCursor -= 1
        _input.value = history[historyCursor]
    }

    fun executeCurrentInput() {
        executeInput(_input.value)
    }

    @Synchronized
    fun executeInput(rawInput: String) {
        val input = rawInput.trim()
        if (input.isBlank()) return

        appendLine(TerminalLineType.INPUT, "${currentPrompt()} $input")
        addToHistory(input)
        _input.value = ""

        if (_session.value.mode == TerminalMode.ADB_SHELL) {
            val sent = runningProcess?.writeLine(input) == true
            if (!sent) {
                appendLine(TerminalLineType.ERROR, tr("terminal.shell_disconnected_run_shell_to_reconnect"))
                switchToQadbMode()
            }
            return
        }

        if (_session.value.isRunning) {
            appendLine(TerminalLineType.STATUS, tr("terminal.a_command_is_running_press_ctrl_c"))
            return
        }

        when (val parsed = parser.parse(input, _session.value.deviceId)) {
            ParsedCommand.Empty -> Unit
            is ParsedCommand.Invalid -> appendLine(TerminalLineType.ERROR, enrichErrorMessage(parsed))
            is ParsedCommand.BuiltIn -> executeBuiltIn(parsed)
            is ParsedCommand.External -> runExternalCommand(parsed.command)
            is ParsedCommand.ExternalSequence -> runExternalSequence(parsed.commands)
        }
    }

    @Synchronized
    fun interruptRunningCommand() {
        val current = _session.value
        if (!current.isRunning) return

        if (current.mode == TerminalMode.ADB_SHELL) {
            runningProcess?.interrupt()
            appendLine(TerminalLineType.STATUS, tr("terminal.sent_ctrl_c_to_the_shell"))
        } else {
            runningProcess?.cancel()
            runningJob?.cancel()
            runningProcess = null
            _session.update {
                it.copy(
                    isRunning = false,
                    runningCommand = null
                )
            }
            appendLine(TerminalLineType.STATUS, tr("terminal.command_interrupted"))
        }
    }

    fun dispose() {
        flushPendingOutput()
        runningProcess?.cancel()
        runningJob?.cancel()
        pendingOutputFlushJob?.cancel()
    }

    private fun executeBuiltIn(parsed: ParsedCommand.BuiltIn) {
        when (parsed.type) {
            BuiltInCommandType.HELP -> {
                appendLine(TerminalLineType.OUTPUT, helpText())
            }
            BuiltInCommandType.CLEAR -> {
                clearOutput()
            }
            BuiltInCommandType.HISTORY -> {
                if (_session.value.history.isEmpty()) {
                    appendLine(TerminalLineType.STATUS, tr("terminal.no_command_history_yet"))
                } else {
                    val text = _session.value.history.withIndex()
                        .joinToString("\n") { (index, cmd) -> "${index + 1}. $cmd" }
                    appendLine(TerminalLineType.OUTPUT, text)
                }
            }
            BuiltInCommandType.DEVICES -> {
                runExternalCommand(
                    AdbCommand(
                        rawInput = "devices",
                        displayCommand = "adb devices",
                        executable = "adb",
                        args = listOf("devices"),
                        requireDevice = false
                    ),
                    captureDevices = true,
                    onExit = { code, stdout ->
                        if (code == 0) {
                            val devices = DeviceRepository.parseDevices(stdout.joinToString("\n"))
                            val currentNames = _session.value.deviceDisplayNames
                            bindDeviceState(devices, currentNames, _session.value.deviceId)
                        }
                    }
                )
            }
            BuiltInCommandType.SELECT -> {
                val deviceId = parsed.args.firstOrNull().orEmpty()
                val devices = _session.value.devices
                if (deviceId !in devices) {
                    appendLine(TerminalLineType.ERROR, tr("terminal.device_not_found_nrun_devices_to_list", deviceId))
                } else {
                    _session.update { it.copy(deviceId = deviceId) }
                    appendLine(TerminalLineType.SUCCESS, tr("terminal.switched_to", deviceLabel(deviceId)))
                }
            }
            BuiltInCommandType.EXIT -> {
                if (_session.value.mode == TerminalMode.ADB_SHELL) {
                    val sent = runningProcess?.writeLine("exit") == true
                    if (!sent) {
                        switchToQadbMode()
                        appendLine(TerminalLineType.STATUS, tr("terminal.shell_session_closed"))
                    }
                } else {
                    appendLine(TerminalLineType.STATUS, tr("terminal.no_active_shell_session"))
                }
            }
        }
    }

    private fun runExternalSequence(commands: List<AdbCommand>) {
        if (commands.isEmpty()) return
        runExternalSequenceInternal(commands, index = 0)
    }

    private fun runExternalSequenceInternal(commands: List<AdbCommand>, index: Int) {
        if (index >= commands.size) return
        runExternalCommand(
            command = commands[index],
            onExit = { code, _ ->
                if (code == 0) {
                    runExternalSequenceInternal(commands, index + 1)
                }
            }
        )
    }

    private fun runExternalCommand(
        command: AdbCommand,
        captureDevices: Boolean = false,
        onExit: ((code: Int, stdout: List<String>) -> Unit)? = null
    ) {
        if (_session.value.isRunning) {
            appendLine(TerminalLineType.STATUS, tr("terminal.a_command_is_running_press_ctrl_c"))
            return
        }

        val timeoutMs = command.terminalTimeoutMs()
        val process = if (command.entersShell) {
            val currentDevice = _session.value.deviceId
            if (currentDevice.isNullOrBlank()) {
                appendLine(TerminalLineType.ERROR, tr("terminal.no_device_selected_connect_one_or_run"))
                return
            }
            executor.startInteractiveShell(currentDevice)
        } else {
            executor.start(command, timeoutMs = timeoutMs)
        }

        runningProcess = process
        _session.update { it.copy(isRunning = true, runningCommand = command.rawInput) }

        val deviceLines = if (captureDevices) mutableListOf<String>() else null

        if (command.entersShell) {
            _session.update { it.copy(mode = TerminalMode.ADB_SHELL) }
            appendLine(TerminalLineType.STATUS, tr("terminal.connected_to_adb_shell_type_exit_to"))
        }

        runningJob = scope.launch {
            try {
                process.outputs.collect { output ->
                    synchronized(this@TerminalController) {
                        if (runningProcess !== process) return@collect
                        when (output) {
                            is CommandOutput.Command -> appendLine(TerminalLineType.COMMAND, output.text)
                            is CommandOutput.Stdout -> {
                                deviceLines?.add(output.text)
                                appendLine(TerminalLineType.OUTPUT, output.text)
                            }
                            is CommandOutput.Stderr -> {
                                appendLine(TerminalLineType.ERROR, output.text)
                            }
                            is CommandOutput.Status -> appendLine(TerminalLineType.STATUS, output.text)
                            is CommandOutput.Exit -> {
                                _session.update {
                                    it.copy(
                                        isRunning = false,
                                        runningCommand = null
                                    )
                                }
                                runningProcess = null

                                val lineType = if (output.code == 0) TerminalLineType.SUCCESS else TerminalLineType.ERROR
                                appendLine(lineType, "[exit code: ${output.code}, ${output.durationMs}ms]")
                                if (output.code != 0 && shouldShowFailureHint(command.rawInput)) {
                                    appendLine(
                                        TerminalLineType.ERROR,
                                        tr("terminal.command_failed_check_device_authorization_the_package")
                                    )
                                }

                                if (command.entersShell) {
                                    switchToQadbMode()
                                    appendLine(TerminalLineType.STATUS, tr("terminal.shell_closed_returned_to_qadb"))
                                }

                                onExit?.invoke(output.code, deviceLines.orEmpty())
                            }
                        }
                    }
                }
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (error: java.io.IOException) {
                synchronized(this@TerminalController) {
                    if (runningProcess === process) appendLine(TerminalLineType.ERROR,
                        tr("terminal.cannot_start_adb_check_its_path_and"))
                }
            } finally {
                synchronized(this@TerminalController) {
                    if (_session.value.isRunning && runningProcess === process) {
                        runningProcess = null
                        if (command.entersShell || _session.value.mode == TerminalMode.ADB_SHELL) {
                            switchToQadbMode()
                            appendLine(TerminalLineType.STATUS, tr("terminal.shell_closed_returned_to_qadb"))
                        } else {
                            _session.update {
                                it.copy(
                                    isRunning = false,
                                    runningCommand = null
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    private fun switchToQadbMode() {
        _session.update { current ->
            current.copy(
                mode = TerminalMode.QADB,
                isRunning = false,
                runningCommand = null
            )
        }
    }

    private fun addToHistory(command: String) {
        _session.update { current ->
            val newHistory = (listOf(command) + current.history.filterNot { it == command }).take(maxHistory)
            current.copy(history = newHistory)
        }
        historyCursor = -1
        historyDraft = ""
    }

    private fun appendLine(type: TerminalLineType, text: String) = synchronized(outputBufferLock) {
        if (text.isBlank()) return@synchronized
        val line = TerminalLine(
            id = lineCounter.incrementAndGet().toString(),
            type = type,
            text = text
        )
        if (type.shouldBatchOutput()) {
            pendingOutputLines.addLast(line)
            if (pendingOutputLines.size >= outputBatchSize) {
                flushPendingOutput()
            } else if (pendingOutputFlushJob == null) {
                pendingOutputFlushJob = scope.launch {
                    delay(outputFlushDelayMs)
                    synchronized(outputBufferLock) {
                        if (pendingOutputFlushJob === coroutineContext[Job]) flushPendingOutput()
                    }
                }
            }
            return@synchronized
        }
        flushPendingOutput()
        publishLines(listOf(line))
    }

    private fun TerminalLineType.shouldBatchOutput() =
        this == TerminalLineType.OUTPUT || this == TerminalLineType.ERROR

    internal fun flushPendingOutput() = synchronized(outputBufferLock) {
        if (pendingOutputLines.isNotEmpty()) {
            val batch = pendingOutputLines.toList()
            clearPendingOutput()
            publishLines(batch)
        }
    }

    private fun clearPendingOutput() {
        pendingOutputFlushJob?.cancel()
        pendingOutputFlushJob = null
        pendingOutputLines.clear()
    }

    private fun publishLines(lines: List<TerminalLine>) {
        if (lines.isEmpty()) return
        _session.update { current ->
            val overflow = current.lines.size + lines.size - maxLines
            val retainedCurrentLines = if (overflow > 0) {
                current.lines.drop(overflow.coerceAtMost(current.lines.size))
            } else {
                current.lines
            }
            val newLines = ArrayList<TerminalLine>(
                (retainedCurrentLines.size + lines.size).coerceAtMost(maxLines)
            ).apply {
                addAll(retainedCurrentLines)
                if (size + lines.size <= maxLines) {
                    addAll(lines)
                } else {
                    addAll(lines.takeLast(maxLines - size))
                }
            }
            current.copy(lines = newLines)
        }
    }

    private fun currentPrompt(): String {
        val current = _session.value
        return when (current.mode) {
            TerminalMode.QADB -> "qadb:${deviceLabel(current.deviceId)}>"
            TerminalMode.ADB_SHELL -> "device:${deviceLabel(current.deviceId)}\$"
        }
    }

    private fun deviceLabel(deviceId: String?): String {
        if (deviceId.isNullOrBlank()) return "no-device"
        val display = deviceRepository.findBestName(deviceId)
        return if (display.isNullOrBlank()) deviceId else display
    }

    private fun helpText(): String {
        return buildString {
            appendLine(tr("terminal.qadb_built_in_commands"))
            appendLine("  help")
            appendLine("  clear")
            appendLine("  history")
            appendLine("  devices")
            appendLine("  select <deviceId>")
            appendLine("  exit")
            appendLine()
            appendLine(tr("terminal.adb_shortcuts"))
            appendLine("  shell")
            appendLine("  shell <cmd>")
            appendLine("  install <apkPath>")
            appendLine("  uninstall <packageName>")
            appendLine("  start <packageName>")
            appendLine("  stop <packageName>")
            appendLine("  clear <packageName>")
            appendLine("  restart <packageName>")
            appendLine("  logcat")
            appendLine("  logcat clear")
            appendLine("  logcat error")
            appendLine("  battery / size / density / activity / screenshot")
            appendLine()
            appendLine(tr("terminal.raw_adb_commands"))
            appendLine("  adb <args...>")
        }
    }

    private fun enrichErrorMessage(invalid: ParsedCommand.Invalid): String {
        val message = invalid.message
        if (!invalid.missingDevice) return message
        return if (_session.value.devices.size > 1) {
            tr("terminal.multiple_devices_connected_use_select_deviceid_to")
        } else {
            message
        }
    }

    private fun shouldShowFailureHint(rawInput: String): Boolean {
        val head = rawInput.trim().substringBefore(" ").lowercase()
        return head in setOf("clear", "uninstall", "reboot", "restart")
    }
}

internal fun AdbCommand.terminalTimeoutMs(): Long? {
    if (entersShell) return null
    val offset = when (args.firstOrNull()) {
        "-s", "-t" -> 2
        "-d", "-e" -> 1
        else -> 0
    }
    val stream = args.getOrNull(offset) == "logcat" &&
        args.drop(offset + 1).none { it in setOf("-c", "--clear", "-d", "--dump", "-t") }
    return if (stream) null else 120_000L
}
