package dev.machado001.mimora.data.dto.get.all.bill

import dev.machado001.mimora.core.`interface`.MimoraHttpHandler
import dev.machado001.mimora.core.constants.errors.NO_BILLS_FOUND_FOR_USER_ERROR_CODE

data class NoBillsFoundResponse(
    override val message: String = "No bills found for this user",
    override val errorCode: Long = NO_BILLS_FOUND_FOR_USER_ERROR_CODE
) : MimoraHttpHandler
