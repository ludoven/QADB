package com.ludoven.adbtool.agent

import com.ludoven.adbtool.util.tr
import com.ludoven.adbtool.util.AdbProcessTimeoutContext
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

internal class AgentOperationTimeoutException : AgentException(AGENT_OPERATION_TIMEOUT_MESSAGE)
internal class AgentModelCallTimeoutException : AgentException("V2 model call timed out")
internal class AgentModelWallClockBudgetException : AgentException("V2 model wall-clock budget exhausted")

/** Monotonic operation budget shared by adaptive, batch, and workflow execution. */
internal class AgentOperationDeadline(
    durationMillis: Long,
    private val nanoTime: () -> Long = System::nanoTime
) {
    private val lock = Any()
    private val budgetNanos = durationMillis
        .coerceAtLeast(1L)
        .coerceAtMost(Long.MAX_VALUE / NANOS_PER_MILLISECOND) * NANOS_PER_MILLISECOND
    private var lastObservedNanos = nanoTime()
    private val startedAtNanos = lastObservedNanos
    private var pausedAtNanos: Long? = null
    private var accumulatedPausedNanos = 0L
    private var pauseDepth = 0

    fun check() {
        remainingMillisOrThrow()
    }

    suspend fun <T> runWithin(block: suspend () -> T): T {
        val timeoutMillis = remainingMillisOrThrow()
        val result = withContext(AdbProcessTimeoutContext.asContextElement(timeoutMillis)) {
            withTimeoutOrNull(timeoutMillis) {
                DeadlineResult(block())
            }
        } ?: throw AgentOperationTimeoutException()
        check()
        return result.value
    }

    suspend fun <T> pauseForConfirmation(block: suspend () -> T): T {
        pause()
        return try {
            block()
        } finally {
            resume()
        }
    }

    private fun pause() = synchronized(lock) {
        val now = monotonicNowLocked()
        if (remainingNanosLocked(now) <= 0L) throw AgentOperationTimeoutException()
        if (pauseDepth++ == 0) pausedAtNanos = now
    }

    private fun resume() = synchronized(lock) {
        if (pauseDepth <= 0) return@synchronized
        pauseDepth -= 1
        if (pauseDepth == 0) {
            val pausedAt = pausedAtNanos ?: return@synchronized
            accumulatedPausedNanos += (monotonicNowLocked() - pausedAt).coerceAtLeast(0L)
            pausedAtNanos = null
        }
    }

    private fun remainingMillisOrThrow(): Long = synchronized(lock) {
        val remainingNanos = remainingNanosLocked(monotonicNowLocked())
        if (remainingNanos <= 0L) throw AgentOperationTimeoutException()
        (remainingNanos / NANOS_PER_MILLISECOND +
            if (remainingNanos % NANOS_PER_MILLISECOND == 0L) 0L else 1L)
            .coerceAtLeast(1L)
    }

    private fun remainingNanosLocked(now: Long): Long {
        val effectiveNow = pausedAtNanos ?: now
        val activeElapsed = (effectiveNow - startedAtNanos - accumulatedPausedNanos).coerceAtLeast(0L)
        return budgetNanos - activeElapsed
    }

    private fun monotonicNowLocked(): Long {
        val observed = nanoTime()
        if (observed > lastObservedNanos) lastObservedNanos = observed
        return lastObservedNanos
    }

    private data class DeadlineResult<T>(val value: T)

    private companion object {
        const val NANOS_PER_MILLISECOND = 1_000_000L
    }
}

internal suspend fun <T> AgentOperationDeadline?.runWithinDeadline(block: suspend () -> T): T =
    this?.runWithin(block) ?: block()

internal suspend fun <T> AgentOperationDeadline?.pauseForConfirmationDeadline(block: suspend () -> T): T =
    this?.pauseForConfirmation(block) ?: block()

internal fun AgentOperationDeadline?.checkDeadline() {
    this?.check()
}

internal val AGENT_OPERATION_TIMEOUT_MESSAGE get() =
    tr("agent_task_planning.time_limit_reached_no_further_actions_will")
