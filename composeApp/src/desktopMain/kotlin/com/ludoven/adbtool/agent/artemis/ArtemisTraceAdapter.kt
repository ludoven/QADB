package com.ludoven.adbtool.agent.artemis

import com.ludoven.adbtool.agent.*
import java.util.Base64
import java.util.UUID
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.intOrNull

/**
 * Maps upstream Artemis trace and SSE events into QADB's PublicActivity timeline and UI steps.
 */
class ArtemisTraceAdapter(
    private val runId: String,
    private val timeProvider: () -> Long = { System.currentTimeMillis() },
    private val sequenceProvider: () -> Long = { System.nanoTime() }
) {
    private var lastStage: AgentPublicStage? = null
    private var activeTool: AgentPublicToolSummary? = null
    private var activeStepId: String? = null
    private var activeAction: AgentAction? = null

    data class AdaptedTraceResult(
        val publicEvents: List<AgentPublicEvent> = emptyList(),
        val step: AgentStep? = null,
        val screenshotPng: ByteArray? = null,
        val summaryDetail: String? = null
    )

    fun adapt(event: ArtemisSseEvent): AdaptedTraceResult {
        val payload = runCatching { Json.parseToJsonElement(event.data).jsonObject }.getOrNull()
            ?: return AdaptedTraceResult(summaryDetail = event.type.ifBlank { null })

        val events = mutableListOf<AgentPublicEvent>()
        val occurredAt = timeProvider()

        // 1. Stage mapping
        val stageStr = payload.string("stage") ?: payload.string("module") ?: payload.string("role")
        val targetStage = stageStr?.let(::mapStage)
        if (targetStage != null && targetStage != lastStage) {
            lastStage = targetStage
            events += AgentPublicEvent(
                runId = runId,
                sequence = sequenceProvider(),
                occurredAtMs = occurredAt,
                payload = AgentPublicEventPayload.StageChanged(targetStage)
            )
        }

        // 2. Action / Tool mapping
        val actionKind = payload.string("action") ?: payload.string("tool")
        val isTerminalEvent = event.type in setOf("action_finished", "action_failed")
        val toolKind = actionKind?.let(::mapToolKind)
            ?: activeTool?.kind?.takeIf { actionKind == null && isTerminalEvent }
        val textParam = payload.string("text") ?: payload.string("input") ?: payload.string("query")
        val targetParam = payload.string("target") ?: payload.string("label") ?: payload.string("element")

        var generatedStep: AgentStep? = null

        if (toolKind != null) {
            val toolSummary = AgentPublicToolSummary(
                kind = toolKind,
                inputCharacterCount = textParam?.length
            )

            val action = toAgentAction(actionKind.orEmpty(), payload)
            val statusStr = payload.string("status")?.lowercase()
            val failed = event.type == "action_failed" || statusStr in setOf("failed", "failure", "error")
            val denied = statusStr in setOf("denied", "rejected", "cancelled", "canceled")
            val isFinished = failed || denied || event.type == "action_finished" ||
                statusStr == "success" || statusStr == "succeeded" || statusStr == "completed"

            if (isFinished) {
                events += AgentPublicEvent(
                    runId = runId,
                    sequence = sequenceProvider(),
                    occurredAtMs = occurredAt,
                    payload = AgentPublicEventPayload.ToolFinished(
                        tool = activeTool ?: toolSummary,
                        result = when {
                            failed -> AgentPublicToolResult.FAILED
                            denied -> AgentPublicToolResult.DENIED
                            else -> AgentPublicToolResult.SUCCEEDED
                        }
                    )
                )
                generatedStep = (activeAction ?: action)?.let { resolvedAction -> AgentStep(
                    id = activeStepId ?: UUID.randomUUID().toString(),
                    action = resolvedAction,
                    status = when {
                        failed -> AgentStepStatus.FAILED
                        denied -> AgentStepStatus.DENIED
                        else -> AgentStepStatus.COMPLETED
                    },
                    result = payload.string("message") ?: targetParam ?: statusStr.orEmpty()
                ) }
                activeTool = null
                activeStepId = null
                activeAction = null
            } else {
                activeTool = toolSummary
                activeAction = action
                val stepId = UUID.randomUUID().toString()
                activeStepId = stepId
                events += AgentPublicEvent(
                    runId = runId,
                    sequence = sequenceProvider(),
                    occurredAtMs = occurredAt,
                    payload = AgentPublicEventPayload.ToolStarted(toolSummary)
                )
                generatedStep = action?.let { resolvedAction -> AgentStep(
                    id = stepId,
                    action = resolvedAction,
                    status = AgentStepStatus.RUNNING,
                    result = payload.string("message") ?: targetParam.orEmpty()
                ) }
            }
        }

        // 3. Screenshot frame extraction
        val screenshotBase64 = payload.string("screenshot")
            ?: payload.string("image")
            ?: payload.string("screenshot_base64")
            ?: payload.string("frame")
        val screenshotBytes = screenshotBase64?.let { raw ->
            runCatching {
                val clean = raw.substringAfter("base64,").trim()
                Base64.getDecoder().decode(clean)
            }.getOrNull()
        }

        // 4. Detail message
        val detailMsg = payload.string("message")
            ?: payload.string("summary")
            ?: payload.string("detail")
            ?: actionKind?.let { "Artemis: $it" }

        return AdaptedTraceResult(
            publicEvents = events,
            step = generatedStep,
            screenshotPng = screenshotBytes,
            summaryDetail = detailMsg
        )
    }

    private fun mapStage(stage: String): AgentPublicStage? = when (stage.lowercase()) {
        "planner", "planning", "plan" -> AgentPublicStage.PLANNING
        "operator", "operating", "think", "thinking" -> AgentPublicStage.EXECUTING
        "explorer", "vision_search", "explore" -> AgentPublicStage.READING
        "safety_net", "validation", "checker", "verify", "verifying" -> AgentPublicStage.VERIFYING
        "recovery", "retry", "replan", "recovering" -> AgentPublicStage.RECOVERING
        else -> null
    }

    private fun mapToolKind(action: String): AgentPublicToolKind? = when (action.lowercase()) {
        "click", "tap" -> AgentPublicToolKind.TAP
        "input", "input_text", "type", "text" -> AgentPublicToolKind.INPUT_TEXT
        "swipe", "scroll" -> AgentPublicToolKind.SWIPE
        "observe", "screenshot", "read_screen" -> AgentPublicToolKind.OBSERVE_DEVICE
        "open", "open_app", "launch", "start_app", "launch_package" -> AgentPublicToolKind.OPEN_APP
        "key", "key_event", "back", "home", "enter" -> AgentPublicToolKind.KEY_EVENT
        "wait", "sleep" -> AgentPublicToolKind.WAIT
        "force_stop", "force_stop_package" -> AgentPublicToolKind.FORCE_STOP_APP
        "clear_app_data" -> AgentPublicToolKind.CLEAR_APP_DATA
        "uninstall", "uninstall_package" -> AgentPublicToolKind.UNINSTALL_APP
        "reboot", "reboot_device" -> AgentPublicToolKind.REBOOT_DEVICE
        else -> null
    }

    // Never fabricate coordinates, key presses or targets missing from a trace.
    private fun toAgentAction(action: String, payload: JsonObject): AgentAction? {
        val target = payload.string("target") ?: payload.string("package") ?: payload.string("query")
        return when (action.lowercase()) {
            "click", "tap" -> {
                val x = payload.integer("x") ?: return null
                val y = payload.integer("y") ?: return null
                AgentAction.Tap(x, y)
            }
            "input", "input_text", "type", "text" ->
                (payload.string("text") ?: payload.string("input"))?.let { AgentAction.InputText(it) }
            "swipe", "scroll" -> AgentAction.Swipe(
                payload.integer("start_x") ?: return null,
                payload.integer("start_y") ?: return null,
                payload.integer("end_x") ?: return null,
                payload.integer("end_y") ?: return null,
                payload.integer("duration_ms") ?: return null
            )
            "observe", "screenshot", "read_screen" -> AgentAction.Observe
            "back" -> AgentAction.KeyEvent(AgentKey.BACK)
            "home" -> AgentAction.KeyEvent(AgentKey.HOME)
            "enter" -> AgentAction.KeyEvent(AgentKey.ENTER)
            "key", "key_event" -> when ((payload.string("key") ?: payload.string("key_code"))?.uppercase()) {
                "BACK", "4" -> AgentAction.KeyEvent(AgentKey.BACK)
                "HOME", "3" -> AgentAction.KeyEvent(AgentKey.HOME)
                "ENTER", "66" -> AgentAction.KeyEvent(AgentKey.ENTER)
                else -> null
            }
            "open", "open_app", "launch", "start_app" -> target?.let { AgentAction.OpenApp(it) }
            "launch_package" -> target?.let { AgentAction.LaunchPackage(it) }
            "force_stop", "force_stop_package" -> target?.let { AgentAction.ForceStopPackage(it) }
            "clear_app_data" -> target?.let { AgentAction.ClearAppData(it) }
            "uninstall", "uninstall_package" -> target?.let { AgentAction.UninstallPackage(it) }
            "reboot", "reboot_device" -> AgentAction.RebootDevice
            "wait", "sleep" -> payload.integer("duration_ms")?.let { AgentAction.Wait(it) }
            else -> null
        }
    }

    private fun JsonObject.string(key: String): String? = (this[key] as? JsonPrimitive)?.contentOrNull
    private fun JsonObject.integer(key: String): Int? = (this[key] as? JsonPrimitive)?.intOrNull
}
