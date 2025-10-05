package dev.machado001.mimora.data.dto.get.all.bill

import dev.machado001.mimora.core.`interface`.MimoraHttpHandler
import dev.machado001.mimora.data.model.Bill

data class GetAllBillsResponse(
    val bills: List<Bill>,
) : MimoraHttpHandler
