package com.grau.tecnico.common.error

import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.core.MethodParameter
import org.springframework.http.HttpStatus
import org.springframework.mock.web.MockHttpServletRequest
import org.springframework.validation.BeanPropertyBindingResult
import org.springframework.validation.FieldError
import org.springframework.web.bind.MethodArgumentNotValidException

class GlobalExceptionHandlerTests {

	private val handler = GlobalExceptionHandler()

	@Test
	fun `domain not found exception maps to expected error code and message`() {
		val request = requestWithId("req-unit-test")

		val response = handler.handleDomainException(
			NotFoundException(code = "drink_not_found", message = "Drink not found"),
			request,
		)

		assertEquals(HttpStatus.NOT_FOUND, response.statusCode)
		assertEquals("drink_not_found", response.body!!.error.code)
		assertEquals("Drink not found", response.body!!.error.message)
		assertEquals("req-unit-test", response.body!!.error.requestId)
	}

	@Test
	fun `domain exceptions expose standard status mappings`() {
		val request = requestWithId("req-domain-status")
		val cases = listOf(
			ConflictException("email_conflict", "Email already exists") to HttpStatus.CONFLICT,
			UnauthorizedException() to HttpStatus.UNAUTHORIZED,
			ForbiddenException() to HttpStatus.FORBIDDEN,
		)

		cases.forEach { (exception, status) ->
			val response = handler.handleDomainException(exception, request)

			assertEquals(status, response.statusCode)
			assertEquals(exception.code, response.body!!.error.code)
			assertEquals(exception.message, response.body!!.error.message)
		}
	}

	@Test
	fun `validation error details include field-level information`() {
		val request = requestWithId("req-validation-test")
		val bindingResult = BeanPropertyBindingResult(ValidationSample(name = ""), "sample")
		bindingResult.addError(FieldError("sample", "name", "must not be blank"))
		val exception = MethodArgumentNotValidException(validationMethodParameter(), bindingResult)

		val response = handler.handleMethodArgumentNotValid(exception, request)

		assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, response.statusCode)
		assertEquals("validation_failed", response.body!!.error.code)
		val fields = response.body!!.error.details["fields"] as? List<*>
		assertNotNull(fields)
		assertTrue(fields.any { it == FieldValidationError("name", "must not be blank") })
	}

	private fun requestWithId(requestId: String): MockHttpServletRequest = MockHttpServletRequest().apply {
		setAttribute(RequestIdFilter.REQUEST_ID_ATTRIBUTE, requestId)
	}

	private fun validationMethodParameter(): MethodParameter = MethodParameter(
		this::class.java.getDeclaredMethod("validationTarget", ValidationSample::class.java),
		0,
	)

	@Suppress("unused")
	private fun validationTarget(sample: ValidationSample) = sample

	private data class ValidationSample(val name: String)
}
