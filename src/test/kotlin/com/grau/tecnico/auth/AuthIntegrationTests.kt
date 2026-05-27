package com.grau.tecnico.auth

import com.grau.tecnico.auth.controller.*
import com.grau.tecnico.auth.dto.*
import com.grau.tecnico.auth.exception.*
import com.grau.tecnico.auth.gateway.*
import com.grau.tecnico.auth.service.*
import com.grau.tecnico.auth.usecase.*
import com.grau.tecnico.user.entity.*
import com.grau.tecnico.user.repository.*

import com.grau.tecnico.user.entity.RoleName
import com.grau.tecnico.user.repository.RoleRepository
import com.grau.tecnico.user.entity.UserEntity
import com.grau.tecnico.user.repository.UserRepository
import java.util.UUID
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import org.testcontainers.containers.PostgreSQLContainer
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers

@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest(
	properties = [
		"app.jwt.secret=test-development-secret-change-me-32-chars",
	]
)
@AutoConfigureMockMvc
class AuthIntegrationTests(
	@Autowired private val mockMvc: MockMvc,
	@Autowired private val userRepository: UserRepository,
	@Autowired private val roleRepository: RoleRepository,
	@Autowired private val passwordEncoder: PasswordEncoder,
) {

	@Test
	fun `POST auth login returns bearer token for valid credentials`() {
		val email = "admin-${UUID.randomUUID()}@example.com"
		createUser(email, "secret123", setOf(RoleName.ADMIN))

		mockMvc.post("/api/v1/auth/login") {
			contentType = MediaType.APPLICATION_JSON
			content = loginBody(email, "secret123")
		}
			.andExpect {
				status { isOk() }
				jsonPath("$.accessToken") { isNotEmpty() }
				jsonPath("$.tokenType") { value("Bearer") }
				jsonPath("$.expiresIn") { value(3600) }
			}
	}

	@Test
	fun `invalid credentials return 401 using standard error envelope`() {
		val email = "invalid-${UUID.randomUUID()}@example.com"
		createUser(email, "secret123", setOf(RoleName.ADMIN))

		mockMvc.post("/api/v1/auth/login") {
			contentType = MediaType.APPLICATION_JSON
			content = loginBody(email, "wrong-password")
		}
			.andExpect {
				status { isUnauthorized() }
				jsonPath("$.error.code") { value("invalid_credentials") }
				jsonPath("$.error.message") { value("Invalid credentials") }
				jsonPath("$.error.requestId") { isNotEmpty() }
			}
	}

	@Test
	fun `user management endpoint rejects unauthenticated requests`() {
		mockMvc.get("/api/v1/admin/users")
			.andExpect {
				status { isUnauthorized() }
				jsonPath("$.error.code") { value("unauthorized") }
			}
	}

	@Test
	fun `user management endpoint rejects EDITOR_DE_CATALOGO access`() {
		val email = "editor-${UUID.randomUUID()}@example.com"
		createUser(email, "secret123", setOf(RoleName.EDITOR_DE_CATALOGO))
		val token = loginToken(email, "secret123")

		mockMvc.get("/api/v1/admin/users") {
			header(HttpHeaders.AUTHORIZATION, "Bearer $token")
		}
			.andExpect {
				status { isForbidden() }
				jsonPath("$.error.code") { value("forbidden") }
			}
	}

	private fun loginToken(email: String, password: String): String {
		val response = mockMvc.post("/api/v1/auth/login") {
			contentType = MediaType.APPLICATION_JSON
			content = loginBody(email, password)
		}.andReturn().response.contentAsString

		return Regex("\"accessToken\":\"([^\"]+)\"").find(response)?.groupValues?.get(1)
			?: error("Token not found in login response: $response")
	}

	private fun loginBody(email: String, password: String): String =
		"""{"email":"$email","password":"$password"}"""

	private fun createUser(email: String, password: String, roleNames: Set<RoleName>): UserEntity {
		val roles = roleRepository.findByNameIn(roleNames).toMutableSet()
		return userRepository.save(
			UserEntity(
				id = UUID.randomUUID(),
				name = "Security Test User",
				email = email,
				passwordHash = passwordEncoder.encode(password) ?: error("null hash"),
				active = true,
				roles = roles,
			)
		)
	}

	companion object {
		@Container
		@JvmStatic
		private val postgres: TestPostgreSQLContainer = TestPostgreSQLContainer("postgres:17.6-alpine")

		@DynamicPropertySource
		@JvmStatic
		fun postgresProperties(registry: DynamicPropertyRegistry) {
			registry.add("spring.datasource.url", postgres::getJdbcUrl)
			registry.add("spring.datasource.username", postgres::getUsername)
			registry.add("spring.datasource.password", postgres::getPassword)
		}
	}
}

private class TestPostgreSQLContainer(imageName: String) : PostgreSQLContainer<TestPostgreSQLContainer>(imageName)
