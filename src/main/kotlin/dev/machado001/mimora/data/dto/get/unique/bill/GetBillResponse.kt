package dev.machado001.mimora.data.dto.get.unique.bill

import dev.machado001.mimora.core.`interface`.MimoraHttpHandler
import dev.machado001.mimora.data.model.Bill

data class GetBillResponse(
    val bill: Bill
) : MimoraHttpHandler