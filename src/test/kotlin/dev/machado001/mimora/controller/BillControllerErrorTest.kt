package dev.machado001.mimora.controller

import com.fasterxml.jackson.databind.ObjectMapper
import dev.machado001.mimora.config.security.SecurityConfig
import dev.machado001.mimora.core.constants.endpoints.ALL_BILLS_ENDPOINT
import dev.machado001.mimora.core.constants.endpoints.UNIQUE_BILL_BY_ID_ENDPOINT
import dev.machado001.mimora.core.constants.errors.GENERAL_INVALID_PAYLOAD_ERROR_CODE
import dev.machado001.mimora.core.constants.errors.PRICE_NOT_POSITIVE_ERROR_CODE
import dev.machado001.mimora.core.constants.errors.TYPE_CONSTRAINT_VIOLATION
import dev.machado001.mimora.core.constants.errors.TYPE_MALFORMED_JSON
import dev.machado001.mimora.core.constants.errors.TYPE_PRICE_NOT_POSITIVE
import dev.machado001.mimora.core.constants.errors.TYPE_TYPE_MISMATCH
import dev.machado001.mimora.data.repository.BillRepository
import dev.machado001.mimora.service.BillService
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.context.annotation.Import
import org.springframework.http.MediaType
import org.springframework.security.test.context.support.WithMockUser
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post

@WebMvcTest(BillController::class, SecurityConfig::class)
@Import(BillService::class)
class BillControllerErrorTest {

    @Autowired
    lateinit var mockMvc: MockMvc

    @Autowired
    lateinit var objectMapper: ObjectMapper

    @Suppress("unused")
    @MockitoBean
    lateinit var billRepository: BillRepository

    @Test
    @WithMockUser
    fun `POST bill with non positive price returns 400 with custom error code`() {
        val payload = mapOf(
            "name" to "Internet",
            "dueDateEpochMillis" to 1_800_000_000_000,
            "price" to 0.0, // violates @DecimalMin("0.1")
            "tags" to listOf("home")
        )

        mockMvc.post(ALL_BILLS_ENDPOINT) {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(payload)
        }.andExpect {
            status { isBadRequest() }
            jsonPath("$.detail") { value("Validation failed") }
            jsonPath("$.errorCode") { value(PRICE_NOT_POSITIVE_ERROR_CODE) }
            jsonPath("$.type") { value(TYPE_PRICE_NOT_POSITIVE) }
            jsonPath("$.errors") { isArray() }
            jsonPath("$.errors[0].field") { value("price") }
        }
    }

    @Test
    @WithMockUser
    fun `POST bill with malformed JSON returns 400 with validation error code`() {
        val malformedJson = "{" // invalid JSON

        mockMvc.post(ALL_BILLS_ENDPOINT) {
            contentType = MediaType.APPLICATION_JSON
            content = malformedJson
        }.andExpect {
            status { isBadRequest() }
            jsonPath("$.detail") { value("Malformed JSON request") }
            jsonPath("$.errorCode") { value(GENERAL_INVALID_PAYLOAD_ERROR_CODE) }
            jsonPath("$.type") { value(TYPE_MALFORMED_JSON) }
        }
    }

    @Test
    @WithMockUser
    fun `GET bill with non numeric id returns 400 with type mismatch`() {
        mockMvc.get(UNIQUE_BILL_BY_ID_ENDPOINT, "abc")
            .andExpect {
                status { isBadRequest() }
                jsonPath("$.detail") { value("Invalid parameter type") }
                jsonPath("$.errorCode") { value(GENERAL_INVALID_PAYLOAD_ERROR_CODE) }
                jsonPath("$.type") { value(TYPE_TYPE_MISMATCH) }
                jsonPath("$.errors") { isArray() }
            }
    }

    @Test
    @WithMockUser
    fun `GET bill with negative id returns 400 due to constraint violation`() {
        mockMvc.get(UNIQUE_BILL_BY_ID_ENDPOINT, -5)
            .andExpect {
                status { isBadRequest() }
                jsonPath("$.detail") { value("Constraint violation") }
                jsonPath("$.errorCode") { value(GENERAL_INVALID_PAYLOAD_ERROR_CODE) }
                jsonPath("$.type") { value(TYPE_CONSTRAINT_VIOLATION) }
                jsonPath("$.errors") { isArray() }
            }
    }
}
