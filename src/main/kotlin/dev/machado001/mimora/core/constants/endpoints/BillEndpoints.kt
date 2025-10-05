package dev.machado001.mimora.core.constants.endpoints

// API prefix
const val API_V1_PREFIX: String = "/v1"

// Bill resource paths (relative to prefix)
const val BILL_RESOURCE: String = "bill"
const val BILL_ID_PATH: String = "bill/{id}"

// Endpoint aliases for clarity/use in annotations
const val GET_ALL_BILLS_ENDPOINT: String = BILL_RESOURCE
const val CREATE_BILL_ENDPOINT: String = BILL_RESOURCE
const val GET_BILL_BY_ID_ENDPOINT: String = BILL_ID_PATH

// Full endpoint paths (including prefix) for use outside annotations (e.g., tests)
const val ALL_BILLS_ENDPOINT: String = "$API_V1_PREFIX/$BILL_RESOURCE"
const val UNIQUE_BILL_BY_ID_ENDPOINT: String = "$API_V1_PREFIX/$BILL_ID_PATH"