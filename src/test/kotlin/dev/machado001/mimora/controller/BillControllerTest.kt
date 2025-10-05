@file:OptIn(ExperimentalUuidApi::class, ExperimentalTime::class)

package dev.machado001.mimora.controller

import com.fasterxml.jackson.databind.ObjectMapper
import dev.machado001.mimora.config.security.SecurityConfig
import dev.machado001.mimora.core.constants.endpoints.UNIQUE_BILL_BY_ID_ENDPOINT
import dev.machado001.mimora.core.constants.endpoints.ALL_BILLS_ENDPOINT
import dev.machado001.mimora.core.constants.errors.NO_BILLS_FOUND_FOR_USER_ERROR_CODE
import dev.machado001.mimora.core.constants.errors.SUCCESS_ERROR_CODE
import dev.machado001.mimora.data.repository.BillRepository
import dev.machado001.mimora.service.BillService
import org.junit.jupiter.api.Test
import org.mockito.BDDMockito.given
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.context.annotation.Import
import org.springframework.http.MediaType
import org.springframework.security.test.context.support.WithMockUser
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import java.math.BigDecimal
import kotlin.time.ExperimentalTime
import kotlin.time.Instant
import kotlin.uuid.ExperimentalUuidApi

@WebMvcTest(BillController::class, SecurityConfig::class)
@Import(BillService::class)
class BillControllerTest {

    @Autowired
    lateinit var mockMvc: MockMvc

    @Autowired
    lateinit var objectMapper: ObjectMapper

    // Declared to satisfy BillService dependency in the application context
    // It is injected by Spring and used indirectly, so IntelliJ marks it as unused.
    @Suppress("unused")
    @MockitoBean
    lateinit var billRepository: BillRepository

    val fakeBill = dev.machado001.mimora.data.model.Bill(
        id = 123,
        name = "Internet",
        createdAt = Instant.fromEpochMilliseconds(1_700_000_000_000),
        dueDate = Instant.fromEpochMilliseconds(1_800_000_000_000),
        price = BigDecimal("79.90"),
        tags = listOf("utilities", "home")
    )

    @OptIn(ExperimentalTime::class, ExperimentalUuidApi::class)
    @Test
    @WithMockUser
    fun `create bill with valid request dto returns 200 `() {
        val due = Instant.fromEpochMilliseconds(1_800_000_000_000)

        val payload = mapOf(
            "name" to "Internet",
            "dueDateEpochMillis" to due.toEpochMilliseconds(),
            "price" to BigDecimal("79.90"),
            "tags" to listOf("utilities", "home")
        )
        given(billRepository.findBillById(123)).willReturn(fakeBill)

        mockMvc.post(ALL_BILLS_ENDPOINT, 123) {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(payload)
        }
            .andExpect {
                status { isOk() }
                jsonPath("$.name") { value("Internet") }
                jsonPath("$.createdAtEpochMillis") { isNumber() }
                jsonPath("$.dueDateEpochMillis") { isNumber() }
                jsonPath("$.price") { isNumber() }
                jsonPath("$.tags") { isArray() }
                jsonPath("$.tags.length()") { value(2) }
                jsonPath("$.id") { isNumber() }
                jsonPath("$.errorCode") { value(SUCCESS_ERROR_CODE) }
            }
    }

    @Test
    @WithMockUser
    fun `create bill with empty name returns 400`() {
        val payload = mapOf(
            "name" to "", // NotBlank
            "dueDateEpochMillis" to 1_800_000_000_000,
            "price" to 5.9,
            "tags" to listOf("home")
        )

        mockMvc.post(ALL_BILLS_ENDPOINT) {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(payload)
        }.andExpect {
            status { isBadRequest() }
        }
    }

    @Test
    @WithMockUser
    fun `create bill with price equals 0,0 name returns 400`() {
        val payload = mapOf(
            "name" to "Internet", // NotBlank
            "dueDateEpochMillis" to 1_800_000_000_000,
            "price" to 0.0,
            "tags" to listOf("home")
        )

        mockMvc.post(ALL_BILLS_ENDPOINT) {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(payload)
        }.andExpect {
            status { isBadRequest() }
        }
    }


    @Test
    @WithMockUser
    fun `create bill with empty tags returns 200`() {
        val payload = mapOf(
            "name" to "Internet", // NotBlank
            "dueDateEpochMillis" to 1_800_000_000_000,
            "price" to 77.0,
            "tags" to emptyList<String>() // NotEmpty
        )

        mockMvc.post(ALL_BILLS_ENDPOINT) {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(payload)
        }.andExpect {
            status { isOk() }
            jsonPath("$.errorCode") { value(SUCCESS_ERROR_CODE) }
        }
    }

    @Test
    @WithMockUser
    fun `create bill with empty payload should return 400`() {
        val payload = mapOf<String, Any>()

        mockMvc.post(ALL_BILLS_ENDPOINT) {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(payload).also(::println)
        }.andExpect {
            status { isBadRequest() }
        }
    }

    @Test
    fun `get all bills with no unauthenticated user returns 401`() {
        mockMvc.get(ALL_BILLS_ENDPOINT).andExpect {
            status { isUnauthorized() }
        }
    }

    @Test
    @WithMockUser
    fun `get all bills with empty bills returns 200 and dto`() {
        mockMvc.get(ALL_BILLS_ENDPOINT).andExpect {
            status { isOk() }
            jsonPath("$.message") { value("No bills found for this user") }
            jsonPath("$.errorCode") { value(NO_BILLS_FOUND_FOR_USER_ERROR_CODE) }
        }
    }


    @Test
    @WithMockUser
    fun `get bill with valid resource id returns 200`() {
        given(billRepository.findBillById(123)).willReturn(fakeBill)

        mockMvc.get(UNIQUE_BILL_BY_ID_ENDPOINT, 123)
            .andExpect {
                status { isOk() }
                jsonPath("$.bill.name") { value("Internet") }
                jsonPath("$.bill.price") { isNumber() }
                jsonPath("$.bill.tags") { isArray() }
                jsonPath("$.errorCode") { value(SUCCESS_ERROR_CODE) }
            }
    }
}
