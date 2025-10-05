@file:OptIn(ExperimentalUuidApi::class, ExperimentalTime::class)

package dev.machado001.mimora.service

import dev.machado001.mimora.data.model.Bill
import dev.machado001.mimora.data.repository.BillRepository
import org.springframework.stereotype.Service
import kotlin.time.ExperimentalTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


@Service
class BillService(private val repository: BillRepository) {

    fun createBill(bill: Bill): Bill {
        repository.save<Bill>(bill)
        return bill
    }

    fun deleteBill(bill: Bill): Bill {
        bill.id?.let { id -> repository.deleteBillById(id) }
        return bill
    }

    fun updateBill(bill: Bill): Bill {
        val billFromDatabase = bill.id?.let { id -> repository.findBillById(id) }
        val newBill = billFromDatabase?.copy(
            name = bill.name,
            price = bill.price,
            tags = bill.tags
        ) ?: bill

        repository.save(newBill)
        return newBill
    }

    fun getAllBills(): Iterable<Bill> {
        val bills = repository.findAll()
        return bills
    }

    fun getUniqueBill(id: Long): Bill? {
        return repository.findBillById(id)
    }

}