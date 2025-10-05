@file:OptIn(ExperimentalUuidApi::class)

package dev.machado001.mimora.data.repository

import dev.machado001.mimora.data.model.Bill
import org.springframework.data.repository.CrudRepository
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

interface BillRepository : CrudRepository<Bill, Uuid> {
    fun deleteBillById(id: Long)
    fun findBillById(id: Long): Bill
}
