package com.grau.tecnico.auth

import com.grau.tecnico.auth.controller.*
import com.grau.tecnico.auth.dto.*
import com.grau.tecnico.auth.exception.*
import com.grau.tecnico.auth.gateway.*
import com.grau.tecnico.auth.service.*
import com.grau.tecnico.auth.usecase.*
import com.grau.tecnico.user.entity.*
import com.grau.tecnico.user.repository.*

import com.grau.tecnico.user.entity.RoleEntity
import com.grau.tecnico.user.entity.RoleName
import com.grau.tecnico.user.entity.UserEntity
import com.grau.tecnico.user.repository.UserRepository
import java.util.UUID
import kotlin.test.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoInteractions
import org.mockito.Mockito.`when`
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder

class AuthServiceTests {

	private val userRepository: UserRepository = mock(UserRepository::class.java)
	private val passwordEncoder = BCryptPasswordEncoder()
	private val jwtTokenService: JwtTokenService = mock(JwtTokenService::class.java)
	private val service = AuthService(userRepository, passwordEncoder, jwtTokenService)

	@Test
	fun `valid active user credentials produce a token response`() {
		val user = user(passwordHash = passwordEncoder.encode("secret123") ?: error("null hash"))
		val expected = TokenResponse(accessToken = "token", expiresIn = 3600)
		`when`(userRepository.findByEmailIgnoreCase("admin@example.com")).thenReturn(user)
		`when`(jwtTokenService.issueToken(user.toAuthenticatedUser())).thenReturn(expected)

		val response = service.login(LoginRequest(email = " Admin@Example.com ", password = "secret123"))

		assertEquals(expected, response)
	}

	@Test
	fun `invalid password is rejected without issuing a token`() {
		val user = user(passwordHash = passwordEncoder.encode("secret123") ?: error("null hash"))
		`when`(userRepository.findByEmailIgnoreCase("admin@example.com")).thenReturn(user)

		assertThrows<InvalidCredentialsException> {
			service.login(LoginRequest(email = "admin@example.com", password = "wrong-password"))
		}
		verifyNoInteractions(jwtTokenService)
	}

	@Test
	fun `inactive user is rejected without issuing a token`() {
		val user = user(active = false, passwordHash = passwordEncoder.encode("secret123") ?: error("null hash"))
		`when`(userRepository.findByEmailIgnoreCase("admin@example.com")).thenReturn(user)

		assertThrows<InvalidCredentialsException> {
			service.login(LoginRequest(email = "admin@example.com", password = "secret123"))
		}
		verifyNoInteractions(jwtTokenService)
	}

	@Test
	fun `unknown user is rejected without issuing a token`() {
		`when`(userRepository.findByEmailIgnoreCase("missing@example.com")).thenReturn(null)

		assertThrows<InvalidCredentialsException> {
			service.login(LoginRequest(email = "missing@example.com", password = "secret123"))
		}
		verifyNoInteractions(jwtTokenService)
	}

	private fun user(
		id: UUID = UUID.randomUUID(),
		active: Boolean = true,
		passwordHash: String,
	): UserEntity = UserEntity(
		id = id,
		name = "Admin",
		email = "admin@example.com",
		passwordHash = passwordHash,
		active = active,
		roles = mutableSetOf(RoleEntity(id = UUID.randomUUID(), name = RoleName.ADMIN)),
	)

	private fun UserEntity.toAuthenticatedUser(): AuthenticatedUser = AuthenticatedUser(
		id = requireNotNull(id),
		email = email,
		roles = roles.map { it.name }.toSet(),
	)
}
