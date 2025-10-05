@file:OptIn(ExperimentalUuidApi::class, ExperimentalTime::class)

package dev.machado001.mimora.controller

import dev.machado001.mimora.core.constants.endpoints.API_V1_PREFIX
import dev.machado001.mimora.core.constants.endpoints.CREATE_BILL_ENDPOINT
import dev.machado001.mimora.core.constants.endpoints.GET_ALL_BILLS_ENDPOINT
import dev.machado001.mimora.core.constants.endpoints.GET_BILL_BY_ID_ENDPOINT
import dev.machado001.mimora.core.`interface`.MimoraHttpHandler
import dev.machado001.mimora.data.dto.create.bill.CreateBillRequest
import dev.machado001.mimora.data.dto.create.bill.CreateBillResponse
import dev.machado001.mimora.data.dto.get.all.bill.GetAllBillsResponse
import dev.machado001.mimora.data.dto.get.all.bill.NoBillsFoundResponse
import dev.machado001.mimora.data.dto.get.unique.bill.BillNotFoundResponse
import dev.machado001.mimora.data.dto.get.unique.bill.GetBillResponse
import dev.machado001.mimora.data.model.Bill
import dev.machado001.mimora.service.BillService
import jakarta.validation.Valid
import jakarta.validation.constraints.Positive
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.*
import kotlin.time.ExperimentalTime
import kotlin.time.Instant
import kotlin.uuid.ExperimentalUuidApi

@RestController
@Validated
@RequestMapping(API_V1_PREFIX)
class BillController(private val billService: BillService) {

    @GetMapping(GET_ALL_BILLS_ENDPOINT)
    fun getAllNotesByUser(): MimoraHttpHandler {
        val bills = billService.getAllBills()
        if (bills.none()) return NoBillsFoundResponse()
        return GetAllBillsResponse(bills.toList())
    }

    @PostMapping(CREATE_BILL_ENDPOINT)
    fun createBill(
        @RequestBody @Valid body: CreateBillRequest
    ): CreateBillResponse {

        val bill = Bill(
            name = body.name,
            createdAt = Instant.fromEpochMilliseconds(System.currentTimeMillis()),
            dueDate = Instant.fromEpochMilliseconds(body.dueDateEpochMillis),
            price = body.price,
            tags = body.tags ?: emptyList(),
        )
        val saved = billService.createBill(bill)
        return CreateBillResponse.from(saved)
    }


    @GetMapping(GET_BILL_BY_ID_ENDPOINT)
    fun getBill(@PathVariable @Positive id: Long): MimoraHttpHandler {
        val bill = billService.getUniqueBill(id)
        return if (bill != null) GetBillResponse(bill) else BillNotFoundResponse()
    }
}
