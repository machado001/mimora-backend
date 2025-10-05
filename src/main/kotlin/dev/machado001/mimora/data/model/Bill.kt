@file:OptIn(ExperimentalTime::class, ExperimentalUuidApi::class)

package dev.machado001.mimora.data.model

import jakarta.persistence.Entity
import jakarta.persistence.Id
import java.math.BigDecimal
import kotlin.time.ExperimentalTime
import kotlin.time.Instant
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@Entity
data class Bill (
    @Id
    var id: Long? = null,
    val name: String,
    val createdAt: Instant,
    val dueDate: Instant,
    val price: BigDecimal,
    val tags: List<String>?
)