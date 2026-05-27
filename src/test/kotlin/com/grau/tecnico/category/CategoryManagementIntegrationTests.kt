package com.grau.tecnico.category

import com.grau.tecnico.category.controller.*
import com.grau.tecnico.category.dto.*
import com.grau.tecnico.category.entity.*
import com.grau.tecnico.category.exception.*
import com.grau.tecnico.category.repository.*
import com.grau.tecnico.category.service.*
import com.grau.tecnico.category.usecase.*

import com.grau.tecnico.user.entity.RoleName
import com.grau.tecnico.user.repository.RoleRepository
import com.grau.tecnico.user.entity.UserEntity
import com.grau.tecnico.user.repository.UserRepository
import java.util.UUID
import kotlin.test.assertTrue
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
import org.springframework.test.web.servlet.patch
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
class CategoryManagementIntegrationTests(
	@Autowired private val mockMvc: MockMvc,
	@Autowired private val categoryRepository: CategoryRepository,
	@Autowired private val userRepository: UserRepository,
	@Autowired private val roleRepository: RoleRepository,
	@Autowired private val passwordEncoder: PasswordEncoder,
) {

	@Test
	fun `ADMIN can create and list categories`() {
		val token = loginTokenFor(RoleName.ADMIN)
		val name = "Admin Category ${UUID.randomUUID()}"

		mockMvc.post("/api/v1/admin/categories") {
			header(HttpHeaders.AUTHORIZATION, "Bearer $token")
			contentType = MediaType.APPLICATION_JSON
			content = categoryBody(name, "Admin-managed category")
		}
			.andExpect {
				status { isCreated() }
				jsonPath("$.name") { value(name) }
				jsonPath("$.active") { value(true) }
			}

		val listResponse = mockMvc.get("/api/v1/admin/categories?page=0&size=20") {
			header(HttpHeaders.AUTHORIZATION, "Bearer $token")
		}
			.andExpect {
				status { isOk() }
				jsonPath("$.items") { isArray() }
				jsonPath("$.page") { value(0) }
				jsonPath("$.size") { value(20) }
			}
			.andReturn().response.contentAsString

		assertTrue(listResponse.contains(name))
	}

	@Test
	fun `EDITOR_DE_CATALOGO can create and update categories`() {
		val token = loginTokenFor(RoleName.EDITOR_DE_CATALOGO)
		val name = "Editor Category ${UUID.randomUUID()}"
		val categoryId = createCategoryThroughApi(token, name)
		val updatedName = "$name Updated"

		mockMvc.patch("/api/v1/admin/categories/$categoryId") {
			header(HttpHeaders.AUTHORIZATION, "Bearer $token")
			contentType = MediaType.APPLICATION_JSON
			content = categoryUpdateBody(updatedName, "Updated by editor")
		}
			.andExpect {
				status { isOk() }
				jsonPath("$.id") { value(categoryId.toString()) }
				jsonPath("$.name") { value(updatedName) }
				jsonPath("$.description") { value("Updated by editor") }
			}
	}

	@Test
	fun `CLIENTE cannot access admin category routes`() {
		val token = loginTokenFor(RoleName.CLIENTE)

		mockMvc.get("/api/v1/admin/categories") {
			header(HttpHeaders.AUTHORIZATION, "Bearer $token")
		}
			.andExpect {
				status { isForbidden() }
				jsonPath("$.error.code") { value("forbidden") }
			}
	}

	@Test
	fun `unauthenticated users cannot access admin category routes`() {
		mockMvc.get("/api/v1/admin/categories")
			.andExpect {
				status { isUnauthorized() }
				jsonPath("$.error.code") { value("unauthorized") }
			}
	}

	@Test
	fun `deactivated category remains in admin list and is marked inactive`() {
		val token = loginTokenFor(RoleName.ADMIN)
		val name = "Inactive Category ${UUID.randomUUID()}"
		val categoryId = createCategoryThroughApi(token, name)

		mockMvc.patch("/api/v1/admin/categories/$categoryId/deactivate") {
			header(HttpHeaders.AUTHORIZATION, "Bearer $token")
		}
			.andExpect {
				status { isOk() }
				jsonPath("$.active") { value(false) }
			}

		val listResponse = mockMvc.get("/api/v1/admin/categories?page=0&size=50") {
			header(HttpHeaders.AUTHORIZATION, "Bearer $token")
		}
			.andExpect { status { isOk() } }
			.andReturn().response.contentAsString

		assertTrue(listResponse.contains(name))
		assertTrue(listResponse.contains("\"active\":false"))
		assertTrue(categoryRepository.findById(categoryId).orElseThrow().active.not())
	}

	private fun createCategoryThroughApi(token: String, name: String): UUID {
		val response = mockMvc.post("/api/v1/admin/categories") {
			header(HttpHeaders.AUTHORIZATION, "Bearer $token")
			contentType = MediaType.APPLICATION_JSON
			content = categoryBody(name, "Created through API")
		}
			.andExpect { status { isCreated() } }
			.andReturn().response.contentAsString

		return UUID.fromString(Regex("\"id\":\"([^\"]+)\"").find(response)?.groupValues?.get(1)
			?: error("Category id not found in response: $response"))
	}

	private fun loginTokenFor(roleName: RoleName): String {
		val email = "${roleName.name.lowercase()}-${UUID.randomUUID()}@example.com"
		createUser(email, "secret123", setOf(roleName))
		val response = mockMvc.post("/api/v1/auth/login") {
			contentType = MediaType.APPLICATION_JSON
			content = """{"email":"$email","password":"secret123"}"""
		}.andReturn().response.contentAsString

		return Regex("\"accessToken\":\"([^\"]+)\"").find(response)?.groupValues?.get(1)
			?: error("Token not found in login response: $response")
	}

	private fun categoryBody(name: String, description: String): String = """
		{
		  "name": "$name",
		  "description": "$description"
		}
	""".trimIndent()

	private fun categoryUpdateBody(name: String, description: String): String = """
		{
		  "name": "$name",
		  "description": "$description"
		}
	""".trimIndent()

	private fun createUser(email: String, password: String, roleNames: Set<RoleName>): UserEntity {
		val roles = roleRepository.findByNameIn(roleNames).toMutableSet()
		return userRepository.save(
			UserEntity(
				id = UUID.randomUUID(),
				name = "Category Test User",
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
