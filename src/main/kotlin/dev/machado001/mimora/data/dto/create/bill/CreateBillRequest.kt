package dev.machado001.mimora.data.dto.create.bill

import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.NotBlank
import java.math.BigDecimal

data class CreateBillRequest(
    @field:NotBlank
    val name: String,
    val dueDateEpochMillis: Long,
    @field:DecimalMin("0.1")
    val price: BigDecimal,
    val tags: List<String>?
) {

}
