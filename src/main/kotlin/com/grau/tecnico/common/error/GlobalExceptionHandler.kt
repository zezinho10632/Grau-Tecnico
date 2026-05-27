package com.grau.tecnico.common.error

import jakarta.servlet.http.HttpServletRequest
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.method.annotation.HandlerMethodValidationException
import org.springframework.web.servlet.resource.NoResourceFoundException

@RestControllerAdvice
class GlobalExceptionHandler {

	@ExceptionHandler(DomainException::class)
	fun handleDomainException(
		exception: DomainException,
		request: HttpServletRequest,
	): ResponseEntity<ErrorResponse> = errorResponse(
		status = exception.status,
		code = exception.code,
		message = exception.message,
		request = request,
	)

	@ExceptionHandler(MethodArgumentNotValidException::class)
	fun handleMethodArgumentNotValid(
		exception: MethodArgumentNotValidException,
		request: HttpServletRequest,
	): ResponseEntity<ErrorResponse> {
		val fields = exception.bindingResult.fieldErrors.map {
			FieldValidationError(
				field = it.field,
				message = it.defaultMessage ?: "Invalid value",
			)
		}

		return errorResponse(
			status = HttpStatus.UNPROCESSABLE_ENTITY,
			code = "validation_failed",
			message = "Validation failed",
			details = mapOf("fields" to fields),
			request = request,
		)
	}

	@ExceptionHandler(HandlerMethodValidationException::class)
	fun handleHandlerMethodValidation(
		exception: HandlerMethodValidationException,
		request: HttpServletRequest,
	): ResponseEntity<ErrorResponse> {
		val fields = exception.parameterValidationResults.flatMap { result ->
			result.resolvableErrors.map { error ->
				FieldValidationError(
					field = result.methodParameter.parameterName ?: "request",
					message = error.defaultMessage ?: "Invalid value",
				)
			}
		}

		return errorResponse(
			status = HttpStatus.UNPROCESSABLE_ENTITY,
			code = "validation_failed",
			message = "Validation failed",
			details = mapOf("fields" to fields),
			request = request,
		)
	}

	@ExceptionHandler(HttpMessageNotReadableException::class)
	fun handleHttpMessageNotReadable(
		exception: HttpMessageNotReadableException,
		request: HttpServletRequest,
	): ResponseEntity<ErrorResponse> = errorResponse(
		status = HttpStatus.UNPROCESSABLE_ENTITY,
		code = "invalid_request_body",
		message = "Invalid request body",
		request = request,
	)

	@ExceptionHandler(NoResourceFoundException::class)
	fun handleNoResourceFound(
		exception: NoResourceFoundException,
		request: HttpServletRequest,
	): ResponseEntity<ErrorResponse> = errorResponse(
		status = HttpStatus.NOT_FOUND,
		code = "resource_not_found",
		message = "Resource not found",
		request = request,
	)

	private fun errorResponse(
		status: HttpStatus,
		code: String,
		message: String,
		details: Map<String, Any> = emptyMap(),
		request: HttpServletRequest,
	): ResponseEntity<ErrorResponse> = ResponseEntity
		.status(status)
		.body(
			ErrorResponse(
				error = ErrorBody(
					code = code,
					message = message,
					details = details,
					requestId = request.requestId(),
				),
			)
		)

	private fun HttpServletRequest.requestId(): String =
		getAttribute(RequestIdFilter.REQUEST_ID_ATTRIBUTE) as? String
			?: getHeader(RequestIdFilter.REQUEST_ID_HEADER)?.takeIf { it.isNotBlank() }
			?: "req-unknown"
}
