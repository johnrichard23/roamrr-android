package com.roamrr.core

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

/**
 * One change waiting to be sent to the server via `apply_mutations`.
 */
@Serializable
data class Mutation(
    @SerialName("mutation_id") val mutationId: String,
    val entity: Entity,
    @SerialName("op") val operation: Operation,
    val payload: JsonObject
) {
    @Serializable
    enum class Entity {
        @SerialName("expense") EXPENSE,
        @SerialName("settlement") SETTLEMENT,
        @SerialName("place") PLACE,
        @SerialName("album_link") ALBUM_LINK
    }

    @Serializable
    enum class Operation {
        @SerialName("upsert") UPSERT,
        @SerialName("delete") DELETE
    }
}
