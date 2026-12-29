package com.roamrr.persistence

import com.roamrr.core.Mutation
import kotlinx.serialization.json.buildJsonObject
import org.junit.Assert.assertEquals
import org.junit.Test

class OutboxTest {
    private val sampleMutation = Mutation(
        mutationId = "00000000-0000-4000-8000-000000000001",
        entity = Mutation.Entity.EXPENSE,
        operation = Mutation.Operation.UPSERT,
        payload = buildJsonObject {}
    )

    @Test
    fun newEntryIsDueImmediately() {
        val entry = OutboxEntry(sampleMutation, createdAtMillis = 1_000L)
        assertEquals(1_000L, entry.nextAttemptMillis(RetryPolicy(), jitter = 1.0))
    }

    @Test
    fun retryBacksOffAndRespectsCap() {
        val policy = RetryPolicy(baseDelayMillis = 2_000L, maxDelayMillis = 10_000L)
        assertEquals(2_000L, policy.delayMillis(attempt = 0, jitter = 1.0))
        assertEquals(1_000L, policy.delayMillis(attempt = 0, jitter = 0.0))
        assertEquals(4_000L, policy.delayMillis(attempt = 1, jitter = 1.0))
        assertEquals(10_000L, policy.delayMillis(attempt = 10, jitter = 1.0))
    }

    @Test
    fun recordFailureAdvancesNextAttempt() {
        val policy = RetryPolicy(baseDelayMillis = 2_000L, maxDelayMillis = 300_000L)
        val entry = OutboxEntry(sampleMutation, createdAtMillis = 1_000L)
            .recordFailure(atMillis = 5_000L)
        assertEquals(1, entry.failures)
        assertEquals(7_000L, entry.nextAttemptMillis(policy, jitter = 1.0))
    }
}
