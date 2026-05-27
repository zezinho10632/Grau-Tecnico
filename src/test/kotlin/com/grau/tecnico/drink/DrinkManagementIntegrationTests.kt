package com.grau.tecnico.drink

import com.grau.tecnico.drink.controller.*
import com.grau.tecnico.drink.dto.*
import com.grau.tecnico.drink.entity.*
import com.grau.tecnico.drink.event.*
import com.grau.tecnico.drink.exception.*
import com.grau.tecnico.drink.gateway.*
import com.grau.tecnico.drink.repository.*
import com.grau.tecnico.drink.service.*
import com.grau.tecnico.drink.usecase.*

import com.grau.tecnico.category.entity.CategoryEntity
import com.grau.tecnico.category.repository.CategoryRepository
import com.grau.tecnico.user.entity.RoleName
import com.grau.tecnico.user.repository.RoleRepository
import com.grau.tecnico.user.entity.UserEntity
import com.grau.tecnico.user.repository.UserRepository
import com.grau.tecnico.config.RabbitMqProperties
import org.springframework.amqp.core.AmqpAdmin
import org.springframework.amqp.core.BindingBuilder
import org.springframework.amqp.core.Queue
import org.springframework.amqp.core.TopicExchange
import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.testcontainers.containers.RabbitMQContainer
import java.math.BigDecimal
import java.util.UUID
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.mock.web.MockMultipartFile
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.patch
import org.springframework.test.web.servlet.post
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart
import org.springframework.test.web.servlet.request.RequestPostProcessor
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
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
class DrinkManagementIntegrationTests(
	@Autowired private val mockMvc: MockMvc,
	@Autowired private val drinkRepository: DrinkRepository,
	@Autowired private val categoryRepository: CategoryRepository,
	@Autowired private val userRepository: UserRepository,
	@Autowired private val roleRepository: RoleRepository,
	@Autowired private val passwordEncoder: PasswordEncoder,
	@Autowired private val rabbitTemplate: RabbitTemplate,
	@Autowired private val amqpAdmin: AmqpAdmin,
	@Autowired private val rabbitMqProperties: RabbitMqProperties,
) {

	@Test
	fun `creating a drink publishes created event to RabbitMQ`() {
		val token = loginTokenFor(RoleName.ADMIN)
		val category = createCategory()
		val queue = Queue("test.drink.created.${UUID.randomUUID()}", false, true, true)
		amqpAdmin.declareQueue(queue)
		amqpAdmin.declareBinding(
			BindingBuilder.bind(queue)
				.to(TopicExchange(rabbitMqProperties.exchange))
				.with(rabbitMqProperties.createdRoutingKey)
		)

		val drinkName = "Rabbit Drink ${UUID.randomUUID()}"
		val drinkId = createDrinkThroughApi(token, drinkName, requireNotNull(category.id))

		val message = rabbitTemplate.receiveAndConvert(queue.name, 5000) as DrinkCreatedEvent

		assertEquals(drinkId, message.drinkId)
		assertEquals(drinkName, message.name)
		assertEquals(category.id, message.categoryId)
		assertEquals(category.name, message.categoryName)
		assertEquals(BigDecimal("21.90"), message.price)
		assertTrue(message.active)
		assertEquals(300, message.volumeMl)
	}

	@Test
	fun `ADMIN can create and list drinks`() {
		val token = loginTokenFor(RoleName.ADMIN)
		val category = createCategory()
		val name = "Admin Drink ${UUID.randomUUID()}"

		mockMvc.post("/api/v1/admin/drinks") {
			header(HttpHeaders.AUTHORIZATION, "Bearer $token")
			contentType = MediaType.APPLICATION_JSON
			content = drinkBody(name, requireNotNull(category.id))
		}
			.andExpect {
				status { isCreated() }
				jsonPath("$.name") { value(name) }
				jsonPath("$.category.id") { value(category.id.toString()) }
				jsonPath("$.active") { value(true) }
				jsonPath("$.imageBytes") { doesNotExist() }
			}

		val listResponse = mockMvc.get("/api/v1/admin/drinks?page=0&size=20") {
			header(HttpHeaders.AUTHORIZATION, "Bearer $token")
		}
			.andExpect {
				status { isOk() }
				jsonPath("$.items") { isArray() }
				jsonPath("$.page") { value(0) }
				jsonPath("$.size") { value(20) }
				jsonPath("$.items[0].imageBytes") { doesNotExist() }
			}
			.andReturn().response.contentAsString

		assertTrue(listResponse.contains(name))
		assertFalse(listResponse.contains("imageBytes"))
	}

	@Test
	fun `EDITOR_DE_CATALOGO can update drinks`() {
		val token = loginTokenFor(RoleName.EDITOR_DE_CATALOGO)
		val category = createCategory()
		val drinkId = createDrinkThroughApi(token, "Editor Drink ${UUID.randomUUID()}", requireNotNull(category.id))
		val updatedName = "Updated Drink ${UUID.randomUUID()}"

		mockMvc.patch("/api/v1/admin/drinks/$drinkId") {
			header(HttpHeaders.AUTHORIZATION, "Bearer $token")
			contentType = MediaType.APPLICATION_JSON
			content = drinkUpdateBody(updatedName)
		}
			.andExpect {
				status { isOk() }
				jsonPath("$.id") { value(drinkId.toString()) }
				jsonPath("$.name") { value(updatedName) }
				jsonPath("$.description") { value("Updated by editor") }
			}
	}

	@Test
	fun `CLIENTE cannot access admin drink routes`() {
		val token = loginTokenFor(RoleName.CLIENTE)

		mockMvc.get("/api/v1/admin/drinks") {
			header(HttpHeaders.AUTHORIZATION, "Bearer $token")
		}
			.andExpect {
				status { isForbidden() }
				jsonPath("$.error.code") { value("forbidden") }
			}
	}

	@Test
	fun `drink list response omits binary image data when database row has image bytes`() {
		val token = loginTokenFor(RoleName.ADMIN)
		val category = createCategory()
		val drink = drinkRepository.save(
			DrinkEntity(
				id = UUID.randomUUID(),
				name = "Image Drink ${UUID.randomUUID()}",
				description = "Has image bytes",
				price = BigDecimal("22.90"),
				category = category,
				active = true,
				volumeMl = 250,
				ingredients = "Gin e tonica",
				alcoholContent = BigDecimal("14.00"),
				imageBytes = byteArrayOf(1, 2, 3, 4),
				imageContentType = "image/png",
				imageOriginalName = "drink.png",
				imageSizeBytes = 4,
			)
		)

		val response = mockMvc.get("/api/v1/admin/drinks?page=0&size=50") {
			header(HttpHeaders.AUTHORIZATION, "Bearer $token")
		}
			.andExpect {
				status { isOk() }
				jsonPath("$.items[?(@.id=='${drink.id}')].imageBytes") { doesNotExist() }
			}
			.andReturn().response.contentAsString

		assertTrue(response.contains("drink.png"))
		assertFalse(response.contains("imageBytes"))
	}

	@Test
	fun `image upload stores bytes and metadata in PostgreSQL`() {
		val token = loginTokenFor(RoleName.ADMIN)
		val category = createCategory()
		val drinkId = createDrinkThroughApi(token, "Upload Drink ${UUID.randomUUID()}", requireNotNull(category.id))
		val bytes = byteArrayOf(1, 3, 5, 7)
		val file = MockMultipartFile("image", "upload.png", "image/png", bytes)

		mockMvc.perform(
			multipart("/api/v1/admin/drinks/{id}/image", drinkId)
				.file(file)
				.header(HttpHeaders.AUTHORIZATION, "Bearer $token")
				.with(putMethod())
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.imageContentType").value("image/png"))
			.andExpect(jsonPath("$.imageOriginalName").value("upload.png"))
			.andExpect(jsonPath("$.imageSizeBytes").value(bytes.size))
			.andExpect(jsonPath("$.imageBytes").doesNotExist())

		val stored = drinkRepository.findById(drinkId).orElseThrow()
		assertContentEquals(bytes, stored.imageBytes)
		assertEquals("image/png", stored.imageContentType)
		assertEquals("upload.png", stored.imageOriginalName)
		assertEquals(bytes.size.toLong(), stored.imageSizeBytes)
	}

	@Test
	fun `image retrieval returns the same bytes uploaded`() {
		val token = loginTokenFor(RoleName.ADMIN)
		val category = createCategory()
		val drinkId = createDrinkThroughApi(token, "Retrieve Drink ${UUID.randomUUID()}", requireNotNull(category.id))
		val bytes = byteArrayOf(2, 4, 6, 8)
		val file = MockMultipartFile("image", "retrieve.jpg", "image/jpeg", bytes)

		mockMvc.perform(
			multipart("/api/v1/admin/drinks/{id}/image", drinkId)
				.file(file)
				.header(HttpHeaders.AUTHORIZATION, "Bearer $token")
				.with(putMethod())
		).andExpect(status().isOk)

		val response = mockMvc.get("/api/v1/catalog/drinks/$drinkId/image")
			.andExpect {
				status { isOk() }
				header { string(HttpHeaders.CONTENT_TYPE, "image/jpeg") }
			}
			.andReturn().response

		assertContentEquals(bytes, response.contentAsByteArray)
	}

	@Test
	fun `image retrieval for an unknown drink returns the standard error envelope`() {
		mockMvc.get("/api/v1/catalog/drinks/${UUID.randomUUID()}/image")
			.andExpect {
				status { isNotFound() }
				jsonPath("$.error.code") { value("drink_not_found") }
				jsonPath("$.error.requestId") { exists() }
			}
	}

	@Test
	fun `drink list response still omits image bytes after image upload`() {
		val token = loginTokenFor(RoleName.ADMIN)
		val category = createCategory()
		val drinkId = createDrinkThroughApi(token, "List Upload Drink ${UUID.randomUUID()}", requireNotNull(category.id))
		val file = MockMultipartFile("image", "list.png", "image/png", byteArrayOf(9, 8, 7))

		mockMvc.perform(
			multipart("/api/v1/admin/drinks/{id}/image", drinkId)
				.file(file)
				.header(HttpHeaders.AUTHORIZATION, "Bearer $token")
				.with(putMethod())
		).andExpect(status().isOk)

		val response = mockMvc.get("/api/v1/admin/drinks?page=0&size=50") {
			header(HttpHeaders.AUTHORIZATION, "Bearer $token")
		}
			.andExpect {
				status { isOk() }
				jsonPath("$.items[?(@.id=='$drinkId')].imageBytes") { doesNotExist() }
			}
			.andReturn().response.contentAsString

		assertTrue(response.contains("list.png"))
		assertFalse(response.contains("imageBytes"))
	}

	private fun createDrinkThroughApi(token: String, name: String, categoryId: UUID): UUID {
		val response = mockMvc.post("/api/v1/admin/drinks") {
			header(HttpHeaders.AUTHORIZATION, "Bearer $token")
			contentType = MediaType.APPLICATION_JSON
			content = drinkBody(name, categoryId)
		}
			.andExpect { status { isCreated() } }
			.andReturn().response.contentAsString

		return UUID.fromString(Regex("\"id\":\"([^\"]+)\"").find(response)?.groupValues?.get(1)
			?: error("Drink id not found in response: $response"))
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

	private fun createCategory(active: Boolean = true): CategoryEntity = categoryRepository.save(
		CategoryEntity(
			id = UUID.randomUUID(),
			name = "Drink Category ${UUID.randomUUID()}",
			description = "Integration category",
			active = active,
		)
	)

	private fun createUser(email: String, password: String, roleNames: Set<RoleName>): UserEntity {
		val roles = roleRepository.findByNameIn(roleNames).toMutableSet()
		return userRepository.save(
			UserEntity(
				id = UUID.randomUUID(),
				name = "Drink Test User",
				email = email,
				passwordHash = passwordEncoder.encode(password) ?: error("null hash"),
				active = true,
				roles = roles,
			)
		)
	}

	private fun drinkBody(name: String, categoryId: UUID): String = """
		{
		  "name": "$name",
		  "description": "Created through API",
		  "price": 21.90,
		  "categoryId": "$categoryId",
		  "volumeMl": 300,
		  "ingredients": "Rum, hortela e limao",
		  "alcoholContent": 12.50
		}
	""".trimIndent()

	private fun drinkUpdateBody(name: String): String = """
		{
		  "name": "$name",
		  "description": "Updated by editor"
		}
	""".trimIndent()

	private fun putMethod(): RequestPostProcessor = RequestPostProcessor { request ->
		request.method = "PUT"
		request
	}

	companion object {
		@Container
		@JvmStatic
		private val postgres: TestPostgreSQLContainer = TestPostgreSQLContainer("postgres:17.6-alpine")

		@Container
		@JvmStatic
		private val rabbitmq: RabbitMQContainer = RabbitMQContainer("rabbitmq:3.13-management-alpine")

		@DynamicPropertySource
		@JvmStatic
		fun postgresProperties(registry: DynamicPropertyRegistry) {
			registry.add("spring.datasource.url", postgres::getJdbcUrl)
			registry.add("spring.datasource.username", postgres::getUsername)
			registry.add("spring.datasource.password", postgres::getPassword)
			registry.add("spring.rabbitmq.host", rabbitmq::getHost)
			registry.add("spring.rabbitmq.port", rabbitmq::getAmqpPort)
			registry.add("spring.rabbitmq.username", rabbitmq::getAdminUsername)
			registry.add("spring.rabbitmq.password", rabbitmq::getAdminPassword)
		}
	}
}

private class TestPostgreSQLContainer(imageName: String) : PostgreSQLContainer<TestPostgreSQLContainer>(imageName)
