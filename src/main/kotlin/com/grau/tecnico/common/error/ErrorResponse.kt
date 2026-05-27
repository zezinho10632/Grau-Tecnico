package com.grau.tecnico.common.error

data class ErrorResponse(
	val error: ErrorBody,
)

data class ErrorBody(
	val code: String,
	val message: String,
	val details: Map<String, Any> = emptyMap(),
	val requestId: String,
)

data class FieldValidationError(
	val field: String,
	val message: String,
)
