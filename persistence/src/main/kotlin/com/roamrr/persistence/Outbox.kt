package com.roamrr.persistence

import com.roamrr.core.Mutation
import kotlin.math.pow

enum class SyncState {
    SYNCED,
    PENDING,
    CONFLICT
}

/**
 * Exponential backoff with jitter for retrying a failed sync.
 */
data class RetryPolicy(
    val baseDelayMillis: Long = 2_000L,
    val maxDelayMillis: Long = 300_000L
) {
    /**
     * Returns the wait time in milliseconds before a retry.
     * `attempt` is 0 for the first retry. `jitter` is in `0.0..1.0`.
     */
    fun delayMillis(attempt: Int, jitter: Double): Long {
        val exponent = attempt.coerceIn(0, 60)
        val raw = baseDelayMillis * 2.0.pow(exponent.toDouble())
        val backoff = raw.coerceAtMost(maxDelayMillis.toDouble())
        val factor = 0.5 + 0.5 * jitter.coerceIn(0.0, 1.0)
        return (backoff * factor).toLong()
    }
}

/**
 * A mutation waiting in the local outbox, with its retry history.
 */
data class OutboxEntry(
    val mutation: Mutation,
    val createdAtMillis: Long,
    val failures: Int = 0,
    val lastFailureAtMillis: Long? = null
) {
    fun recordFailure(atMillis: Long): OutboxEntry =
        copy(failures = failures + 1, lastFailureAtMillis = atMillis)

    /**
     * When this entry may be sent again. A brand-new entry is due immediately.
     */
    fun nextAttemptMillis(policy: RetryPolicy, jitter: Double): Long {
        val failedAt = lastFailureAtMillis ?: return createdAtMillis
        return failedAt + policy.delayMillis(attempt = failures - 1, jitter = jitter)
    }
}
