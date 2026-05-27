package com.grau.tecnico.config

import com.grau.tecnico.auth.dto.*
import com.grau.tecnico.auth.exception.*
import com.grau.tecnico.auth.gateway.*
import com.grau.tecnico.user.entity.*

import com.grau.tecnico.common.error.RequestIdFilter
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.mock.web.MockHttpServletRequest
import org.springframework.mock.web.MockHttpServletResponse
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.authentication.BadCredentialsException

class SecurityErrorHandlersTests {

	@Test
	fun `authentication entry point writes standard unauthorized envelope`() {
		val request = MockHttpServletRequest("GET", "/api/v1/admin/users").apply {
			setAttribute(RequestIdFilter.REQUEST_ID_ATTRIBUTE, "req-auth-test")
		}
		val response = MockHttpServletResponse()

		RestAuthenticationEntryPoint().commence(request, response, BadCredentialsException("missing"))

		assertEquals(401, response.status)
		assertTrue(response.contentType.orEmpty().startsWith("application/json"))
		assertTrue(response.contentAsString.contains("\"code\":\"unauthorized\""))
		assertTrue(response.contentAsString.contains("\"requestId\":\"req-auth-test\""))
	}

	@Test
	fun `access denied handler writes standard forbidden envelope`() {
		val request = MockHttpServletRequest("GET", "/api/v1/admin/users").apply {
			setAttribute(RequestIdFilter.REQUEST_ID_ATTRIBUTE, "req-forbidden-test")
		}
		val response = MockHttpServletResponse()

		RestAccessDeniedHandler().handle(request, response, AccessDeniedException("denied"))

		assertEquals(403, response.status)
		assertTrue(response.contentType.orEmpty().startsWith("application/json"))
		assertTrue(response.contentAsString.contains("\"code\":\"forbidden\""))
		assertTrue(response.contentAsString.contains("\"requestId\":\"req-forbidden-test\""))
	}
}
