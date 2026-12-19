package com.ludoven.adbtool.agent.artemis

import com.ludoven.adbtool.agent.AgentBudgetStatus
import com.ludoven.adbtool.agent.AgentPublicActivityReducer
import com.ludoven.adbtool.agent.AgentPublicEvent
import com.ludoven.adbtool.agent.AgentPublicEventPayload
import com.ludoven.adbtool.agent.AgentPublicMetrics
import com.ludoven.adbtool.agent.AgentStepStatus
import com.ludoven.adbtool.agent.AgentTaskUiState
import com.ludoven.adbtool.agent.AgentUsage

/**
 * Converts Artemis usage snapshots into QADB AgentUsage, PublicMetrics and BudgetStatus.
 */
object ArtemisUsageAdapter {
    private fun Long?.tokenCount(): Int? = this?.takeIf { it >= 0 }
        ?.coerceAtMost(Int.MAX_VALUE.toLong())?.toInt()

    fun toAgentUsage(snapshot: ArtemisUsageSnapshot): AgentUsage {
        val prompt = snapshot.promptTokens.tokenCount()
        val completion = snapshot.completionTokens.tokenCount()
        val total = snapshot.totalTokens.tokenCount() ?: if (prompt != null && completion != null) {
            (prompt.toLong() + completion).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
        } else null
        return AgentUsage(
            promptTokens = prompt ?: 0,
            completionTokens = completion ?: 0,
            totalTokens = total ?: 0,
            isKnown = total != null
        )
    }

    fun toPublicMetrics(snapshot: ArtemisUsageSnapshot, deviceActions: Int = 0): AgentPublicMetrics {
        val usage = toAgentUsage(snapshot)
        return AgentPublicMetrics(
            promptTokens = usage.promptTokens,
            completionTokens = usage.completionTokens,
            totalTokens = usage.totalTokens,
            tokenUsageKnown = usage.isKnown,
            modelCalls = snapshot.llmCalls ?: 0,
            deviceActions = deviceActions,
            deviceActionLimit = 0
        )
    }

    fun updateStateWithUsage(
        state: AgentTaskUiState,
        snapshot: ArtemisUsageSnapshot,
        runId: String,
        sequence: Long = System.nanoTime(),
        occurredAtMs: Long = System.currentTimeMillis()
    ): AgentTaskUiState {
        val usage = toAgentUsage(snapshot)
        val deviceActions = state.steps.count { it.status == AgentStepStatus.COMPLETED }
        val metrics = toPublicMetrics(snapshot, deviceActions = deviceActions)
        val budgetStatus = state.budgetStatus.copy(
            usage = usage,
            modelCalls = snapshot.llmCalls ?: state.budgetStatus.modelCalls,
            deviceActions = deviceActions
        )
        val publicEvent = AgentPublicEvent(
            runId = runId,
            sequence = sequence,
            occurredAtMs = occurredAtMs,
            payload = AgentPublicEventPayload.MetricsUpdated(metrics)
        )
        val updatedPublicActivity = AgentPublicActivityReducer.reduce(state.publicActivity, publicEvent)
        return state.copy(
            usage = usage,
            budgetStatus = budgetStatus,
            publicActivity = updatedPublicActivity
        )
    }
}
