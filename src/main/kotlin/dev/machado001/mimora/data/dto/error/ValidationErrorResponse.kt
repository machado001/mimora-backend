package dev.machado001.mimora.data.dto.error

import dev.machado001.mimora.core.`interface`.MimoraHttpHandler

data class ValidationErrorResponse(
    override val message: String,
    override val errorCode: Long,
    val path: String,
    val method: String,
    val timestamp: Long,
    val errors: List<ErrorField>
) : MimoraHttpHandler

