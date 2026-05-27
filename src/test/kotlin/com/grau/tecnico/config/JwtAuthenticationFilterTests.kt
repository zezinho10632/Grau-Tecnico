package com.grau.tecnico.config

import com.grau.tecnico.auth.dto.*
import com.grau.tecnico.auth.exception.*
import com.grau.tecnico.auth.gateway.*
import com.grau.tecnico.user.entity.*

import com.grau.tecnico.auth.dto.AuthenticatedUser
import com.grau.tecnico.auth.exception.InvalidTokenException
import com.grau.tecnico.auth.gateway.JwtTokenService
import com.grau.tecnico.user.entity.RoleName
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`
import org.springframework.mock.web.MockFilterChain
import org.springframework.mock.web.MockHttpServletRequest
import org.springframework.mock.web.MockHttpServletResponse
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.web.AuthenticationEntryPoint

class JwtAuthenticationFilterTests {

	private val tokenService: JwtTokenService = mock(JwtTokenService::class.java)
	private val entryPoint: AuthenticationEntryPoint = mock(AuthenticationEntryPoint::class.java)
	private val filter = JwtAuthenticationFilter(tokenService, entryPoint)

	@AfterEach
	fun clearSecurityContext() {
		SecurityContextHolder.clearContext()
	}

	@Test
	fun `valid bearer token populates security context`() {
		val user = AuthenticatedUser(
			id = UUID.randomUUID(),
			email = "admin@example.com",
			roles = setOf(RoleName.ADMIN),
		)
		`when`(tokenService.parseToken("valid-token")).thenReturn(user)
		val request = MockHttpServletRequest("GET", "/api/v1/admin/users").apply {
			addHeader("Authorization", "Bearer valid-token")
		}

		filter.doFilter(request, MockHttpServletResponse(), MockFilterChain())

		val authentication = SecurityContextHolder.getContext().authentication
		assertNotNull(authentication)
		assertEquals(user, authentication.principal)
		assertEquals(setOf("ROLE_ADMIN"), authentication.authorities.map { it.authority }.toSet())
	}

	@Test
	fun `invalid bearer token delegates to authentication entry point`() {
		`when`(tokenService.parseToken("bad-token")).thenThrow(InvalidTokenException())
		val request = MockHttpServletRequest("GET", "/api/v1/admin/users").apply {
			addHeader("Authorization", "Bearer bad-token")
		}
		val response = MockHttpServletResponse()

		filter.doFilter(request, response, MockFilterChain())

		verify(entryPoint).commence(
			org.mockito.Mockito.eq(request),
			org.mockito.Mockito.eq(response),
			org.mockito.Mockito.any(BadCredentialsException::class.java),
		)
	}

	@Test
	fun `request without bearer token keeps security context empty`() {
		filter.doFilter(MockHttpServletRequest("GET", "/api/v1/catalog/drinks"), MockHttpServletResponse(), MockFilterChain())

		assertEquals(null, SecurityContextHolder.getContext().authentication)
	}
}
