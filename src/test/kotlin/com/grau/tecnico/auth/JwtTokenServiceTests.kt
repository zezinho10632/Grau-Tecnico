package com.grau.tecnico.auth

import com.grau.tecnico.auth.controller.*
import com.grau.tecnico.auth.dto.*
import com.grau.tecnico.auth.exception.*
import com.grau.tecnico.auth.gateway.*
import com.grau.tecnico.auth.service.*
import com.grau.tecnico.auth.usecase.*
import com.grau.tecnico.user.entity.*
import com.grau.tecnico.user.repository.*

import com.grau.tecnico.config.JwtProperties
import com.grau.tecnico.user.entity.RoleName
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import java.util.UUID
import kotlin.test.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class JwtTokenServiceTests {

	private val clock = Clock.fixed(Instant.parse("2026-05-25T12:00:00Z"), ZoneOffset.UTC)
	private val service = NimbusJwtTokenService(
		properties = JwtProperties(
			secret = "unit-test-secret-change-me-32-chars",
			issuer = "tecnico-test",
			expirationSeconds = 900,
		),
		clock = clock,
	)

	@Test
	fun `token parsing returns user id email and roles`() {
		val user = AuthenticatedUser(
			id = UUID.randomUUID(),
			email = "editor@example.com",
			roles = setOf(RoleName.ADMIN, RoleName.EDITOR_DE_CATALOGO),
		)

		val token = service.issueToken(user)
		val parsed = service.parseToken(token.accessToken)

		assertEquals("Bearer", token.tokenType)
		assertEquals(900, token.expiresIn)
		assertEquals(user, parsed)
	}

	@Test
	fun `invalid token is rejected`() {
		assertThrows<InvalidTokenException> {
			service.parseToken("not-a-jwt")
		}
	}
}
