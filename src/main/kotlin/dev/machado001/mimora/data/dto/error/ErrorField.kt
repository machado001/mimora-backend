package dev.machado001.mimora.data.dto.error

data class ErrorField(
    val field: String,
    val message: String,
    val rejectedValue: Any?
)

