package dev.machado001.mimora.controller

import dev.machado001.mimora.core.constants.errors.GENERAL_INVALID_PAYLOAD_ERROR_CODE
import dev.machado001.mimora.core.constants.errors.PRICE_NOT_POSITIVE_ERROR_CODE
import dev.machado001.mimora.core.constants.errors.TYPE_CONSTRAINT_VIOLATION
import dev.machado001.mimora.core.constants.errors.TYPE_MALFORMED_JSON
import dev.machado001.mimora.core.constants.errors.TYPE_PRICE_NOT_POSITIVE
import dev.machado001.mimora.core.constants.errors.TYPE_TYPE_MISMATCH
import dev.machado001.mimora.core.constants.errors.TYPE_VALIDATION
import dev.machado001.mimora.data.dto.error.ErrorField
import jakarta.servlet.http.HttpServletRequest
import jakarta.validation.ConstraintViolationException
import org.springframework.http.HttpStatus
import org.springframework.http.HttpStatus.BAD_REQUEST
import org.springframework.http.ProblemDetail
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException
import java.net.URI

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleMethodArgumentNotValid(
        ex: MethodArgumentNotValidException,
        request: HttpServletRequest
    ): ProblemDetail {
        val fields = ex.bindingResult.fieldErrors.map { fe ->
            ErrorField(
                field = fe.field,
                message = fe.defaultMessage ?: fe.code ?: "Invalid",
                rejectedValue = fe.rejectedValue
            )
        }
        val errorCode =
            if (fields.any { it.field == "price" }) PRICE_NOT_POSITIVE_ERROR_CODE else GENERAL_INVALID_PAYLOAD_ERROR_CODE

        return problem(
            status = BAD_REQUEST,
            title = "Validation failed",
            detail = "Validation failed",
            type = if (errorCode == PRICE_NOT_POSITIVE_ERROR_CODE) TYPE_PRICE_NOT_POSITIVE else TYPE_VALIDATION,
            request = request,
            props = mapOf(
                "errorCode" to errorCode,
                "method" to request.method,
                "timestamp" to System.currentTimeMillis(),
                "errors" to fields
            )
        )
    }

    @ExceptionHandler(ConstraintViolationException::class)
    fun handleConstraintViolation(
        ex: ConstraintViolationException,
        request: HttpServletRequest
    ): ProblemDetail {
        val fields = ex.constraintViolations.map { cv ->
            ErrorField(
                field = cv.propertyPath.toString(),
                message = cv.message,
                rejectedValue = cv.invalidValue
            )
        }
        return problem(
            status = BAD_REQUEST,
            title = "Constraint violation",
            detail = "Constraint violation",
            type = TYPE_CONSTRAINT_VIOLATION,
            request = request,
            props = mapOf(
                "errorCode" to GENERAL_INVALID_PAYLOAD_ERROR_CODE,
                "method" to request.method,
                "timestamp" to System.currentTimeMillis(),
                "errors" to fields
            )
        )
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException::class)
    fun handleTypeMismatch(
        ex: MethodArgumentTypeMismatchException,
        request: HttpServletRequest
    ): ProblemDetail {
        val field = ex.name
        return problem(
            status = BAD_REQUEST,
            title = "Invalid parameter type",
            detail = "Invalid parameter type",
            type = TYPE_TYPE_MISMATCH,
            request = request,
            props = mapOf(
                "errorCode" to GENERAL_INVALID_PAYLOAD_ERROR_CODE,
                "method" to request.method,
                "timestamp" to System.currentTimeMillis(),
                "errors" to listOf(ErrorField(field = field, message = ex.message, rejectedValue = ex.value))
            )
        )
    }

    @ExceptionHandler(HttpMessageNotReadableException::class)
    fun handleUnreadable(request: HttpServletRequest): ProblemDetail = problem(
        status = BAD_REQUEST,
        title = "Malformed JSON request",
        detail = "Malformed JSON request",
        type = TYPE_MALFORMED_JSON,
        request = request,
        props = mapOf(
            "errorCode" to GENERAL_INVALID_PAYLOAD_ERROR_CODE,
            "method" to request.method,
            "timestamp" to System.currentTimeMillis(),
            "errors" to emptyList<Any>()
        )
    )

    private fun problem(
        status: HttpStatus,
        title: String,
        detail: String? = null,
        type: String,
        request: HttpServletRequest,
        props: Map<String, Any?> = emptyMap()
    ): ProblemDetail = ProblemDetail.forStatusAndDetail(status, detail ?: title).apply {
        this.title = title
        this.instance = URI.create(request.requestURI)
        this.type = URI.create(type)
        props.forEach { (k, v) -> setProperty(k, v) }
    }
}
