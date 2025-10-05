package dev.machado001.mimora.data.dto.get.unique.bill

import dev.machado001.mimora.core.`interface`.MimoraHttpHandler
import dev.machado001.mimora.core.constants.errors.BILL_NOT_FOUND_FOR_IDENTIFIER_ERROR_CODE


data class BillNotFoundResponse(
    override val message: String = "bill not found for this identifier",
    override val errorCode: Long = BILL_NOT_FOUND_FOR_IDENTIFIER_ERROR_CODE
) : MimoraHttpHandler
