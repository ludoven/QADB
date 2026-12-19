package com.ludoven.adbtool.agent

data class CachedSelector(
    val pageSignature: String,
    val actionName: String,
    val selector: Selector,
    val appVersion: String = "",
    val successCount: Int = 0,
    val failureCount: Int = 0
) {
    val successRate: Double get() = successCount.toDouble() / (successCount + failureCount).coerceAtLeast(1)
    fun reusable(): Boolean = successCount >= 3 && successRate >= 0.95
}
