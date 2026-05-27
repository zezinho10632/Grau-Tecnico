package com.grau.tecnico.auth

import com.grau.tecnico.auth.controller.*
import com.grau.tecnico.auth.dto.*
import com.grau.tecnico.auth.exception.*
import com.grau.tecnico.auth.gateway.*
import com.grau.tecnico.auth.service.*
import com.grau.tecnico.auth.usecase.*
import com.grau.tecnico.user.entity.*
import com.grau.tecnico.user.repository.*

import kotlin.test.assertEquals
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`

class AuthControllerTests {

	private val authService: AuthService = mock(AuthService::class.java)
	private val controller = AuthController(authService)

	@Test
	fun `login delegates to auth service`() {
		val request = LoginRequest(email = "admin@example.com", password = "secret123")
		val expected = TokenResponse(accessToken = "token", expiresIn = 3600)
		`when`(authService.login(request)).thenReturn(expected)

		val response = controller.login(request)

		assertEquals(expected, response)
	}
}
