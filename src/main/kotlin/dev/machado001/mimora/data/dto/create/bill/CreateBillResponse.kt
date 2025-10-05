package dev.machado001.mimora.data.dto.create.bill

import dev.machado001.mimora.core.`interface`.MimoraHttpHandler
import dev.machado001.mimora.data.model.Bill
import java.math.BigDecimal
import kotlin.time.ExperimentalTime
import kotlin.uuid.ExperimentalUuidApi

data class CreateBillResponse(
    val name: String,
    val createdAtEpochMillis: Long,
    val dueDateEpochMillis: Long,
    val price: BigDecimal,
    val tags: List<String>,
    val id: String
) : MimoraHttpHandler {
    companion object {
        @OptIn(ExperimentalTime::class, ExperimentalUuidApi::class)
        fun from(bill: Bill): CreateBillResponse = CreateBillResponse(
            name = bill.name,
            createdAtEpochMillis = bill.createdAt.toEpochMilliseconds(),
            dueDateEpochMillis = bill.dueDate.toEpochMilliseconds(),
            price = bill.price,
            tags = bill.tags ?: listOf(),
            id = bill.id.toString()
        )
    }
}
