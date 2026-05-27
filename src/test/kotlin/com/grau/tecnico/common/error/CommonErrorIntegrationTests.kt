package com.grau.tecnico.common.error

import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import org.hamcrest.Matchers.startsWith
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.security.autoconfigure.SecurityAutoConfiguration
import org.springframework.boot.security.autoconfigure.UserDetailsServiceAutoConfiguration
import org.springframework.boot.security.autoconfigure.web.servlet.SecurityFilterAutoConfiguration
import org.springframework.boot.security.autoconfigure.web.servlet.ServletWebSecurityAutoConfiguration
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.context.annotation.Import
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@WebMvcTest(
	controllers = [CommonErrorTestController::class],
	excludeAutoConfiguration = [
		SecurityAutoConfiguration::class,
		SecurityFilterAutoConfiguration::class,
		ServletWebSecurityAutoConfiguration::class,
		UserDetailsServiceAutoConfiguration::class,
	],
)
@Import(GlobalExceptionHandler::class, RequestIdFilter::class)
class CommonErrorIntegrationTests(
	@Autowired private val mockMvc: MockMvc,
) {

	@Test
	fun `validation failure returns standard error envelope`() {
		mockMvc.post("/api/v1/test/validated") {
			contentType = MediaType.APPLICATION_JSON
			content = """{"name":""}"""
			header(RequestIdFilter.REQUEST_ID_HEADER, "req-validation-integration")
		}
			.andExpect {
				status { isUnprocessableContent() }
				jsonPath("$.error.code") { value("validation_failed") }
				jsonPath("$.error.message") { value("Validation failed") }
				jsonPath("$.error.requestId") { value("req-validation-integration") }
				jsonPath("$.error.details.fields[0].field") { value("name") }
			}
	}

	@Test
	fun `invalid json returns standard error envelope`() {
		mockMvc.post("/api/v1/test/validated") {
			contentType = MediaType.APPLICATION_JSON
			content = "{"
		}
			.andExpect {
				status { isUnprocessableContent() }
				jsonPath("$.error.code") { value("invalid_request_body") }
				jsonPath("$.error.requestId") { value(startsWith("req-")) }
			}
	}

	@Test
	fun `unknown resource returns standard error envelope with request id`() {
		mockMvc.get("/missing-resource") {
			header(RequestIdFilter.REQUEST_ID_HEADER, "req-missing-resource")
		}
			.andExpect {
				status { isNotFound() }
				jsonPath("$.error.code") { value("resource_not_found") }
				jsonPath("$.error.message") { value("Resource not found") }
				jsonPath("$.error.requestId") { value("req-missing-resource") }
			}
	}

}

@RestController
@RequestMapping("/api/v1/test")
class CommonErrorTestController {

	@PostMapping("/validated")
	fun validateRequest(@Valid @RequestBody request: TestRequest): TestRequest = request
}

data class TestRequest(
	@field:NotBlank
	val name: String,
)
