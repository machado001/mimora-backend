@file:OptIn(ExperimentalUuidApi::class)

package dev.machado001.mimora.data.model

import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

data class User(
    val username: String,
    val email: String,
    val password: String,
    val id: Uuid = Uuid.random(),
    val billsRegistered: List<Bill>
)