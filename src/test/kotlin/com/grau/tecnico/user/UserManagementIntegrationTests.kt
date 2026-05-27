package com.grau.tecnico.user

import com.grau.tecnico.user.controller.*
import com.grau.tecnico.user.dto.*
import com.grau.tecnico.user.entity.*
import com.grau.tecnico.user.exception.*
import com.grau.tecnico.user.repository.*
import com.grau.tecnico.user.service.*
import com.grau.tecnico.user.usecase.*

import java.util.UUID
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.MediaType
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.test.context.support.WithMockUser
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
@AutoConfigureMockMvc(addFilters = false)
class UserManagementIntegrationTests(
	@Autowired private val mockMvc: MockMvc,
	@Autowired private val userRepository: UserRepository,
	@Autowired private val roleRepository: RoleRepository,
	@Autowired private val passwordEncoder: PasswordEncoder,
) {

	@Test
	@WithMockUser(roles = ["ADMIN"])
	fun `POST admin users persists a valid user with roles`() {
		val email = "editor-${UUID.randomUUID()}@example.com"

		mockMvc.post("/api/v1/admin/users") {
			contentType = MediaType.APPLICATION_JSON
			content = """
				{
				  "name": "Catalog Editor",
				  "email": "$email",
				  "password": "secret123",
				  "roles": ["EDITOR_DE_CATALOGO"]
				}
			""".trimIndent()
		}
			.andExpect {
				status { isCreated() }
				jsonPath("$.email") { value(email) }
				jsonPath("$.roles[0]") { value("EDITOR_DE_CATALOGO") }
				jsonPath("$.passwordHash") { doesNotExist() }
			}

		val saved = userRepository.findAll().single { it.email == email }
		assertNotNull(saved.id)
		assertNotEquals("secret123", saved.passwordHash)
		assertTrue(passwordEncoder.matches("secret123", saved.passwordHash))
		assertTrue(saved.roles.map { it.name }.contains(RoleName.EDITOR_DE_CATALOGO))
	}

	@Test
	@WithMockUser(roles = ["ADMIN"])
	fun `PATCH admin users deactivate deactivates the user`() {
		val user = createUser("client-${UUID.randomUUID()}@example.com", setOf(RoleName.CLIENTE))

		mockMvc.patch("/api/v1/admin/users/${user.id}/deactivate")
			.andExpect {
				status { isOk() }
				jsonPath("$.active") { value(false) }
				jsonPath("$.passwordHash") { doesNotExist() }
			}

		val saved = userRepository.findById(requireNotNull(user.id)).orElseThrow()
		assertTrue(!saved.active)
	}

	@Test
	@WithMockUser(roles = ["ADMIN"])
	fun `listing users returns paginated user data without password hash fields`() {
		createUser("list-${UUID.randomUUID()}@example.com", setOf(RoleName.ADMIN, RoleName.CLIENTE))

		mockMvc.get("/api/v1/admin/users?page=0&size=20")
			.andExpect {
				status { isOk() }
				jsonPath("$.items") { isArray() }
				jsonPath("$.page") { value(0) }
				jsonPath("$.size") { value(20) }
				jsonPath("$.items[0].passwordHash") { doesNotExist() }
			}
	}

	private fun createUser(email: String, roleNames: Set<RoleName>): UserEntity {
		val roles = roleRepository.findByNameIn(roleNames).toMutableSet()
		return userRepository.save(
			UserEntity(
				id = UUID.randomUUID(),
				name = "Test User",
				email = email,
				passwordHash = passwordEncoder.encode("secret123") ?: error("null hash"),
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
