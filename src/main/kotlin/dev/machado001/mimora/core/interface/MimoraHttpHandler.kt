package dev.machado001.mimora.core.`interface`

import dev.machado001.mimora.core.constants.errors.SUCCESS_ERROR_CODE

interface MimoraHttpHandler {
    val message: String get() = "Success"
    val errorCode: Long get() = SUCCESS_ERROR_CODE
}