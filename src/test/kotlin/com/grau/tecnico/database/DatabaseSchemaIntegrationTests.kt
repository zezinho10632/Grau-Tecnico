package com.grau.tecnico.database

import com.grau.tecnico.category.entity.*
import com.grau.tecnico.drink.entity.*
import com.grau.tecnico.user.entity.*

import java.math.BigDecimal
import java.util.UUID
import javax.sql.DataSource
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import org.flywaydb.core.Flyway
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.dao.DuplicateKeyException
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.testcontainers.containers.PostgreSQLContainer
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers

@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest(
	properties = [
		"app.jwt.secret=test-development-secret-change-me-32-chars",
	]
)
class DatabaseSchemaIntegrationTests(
	private val dataSource: DataSource,
	private val flyway: Flyway,
) {

	private val jdbcTemplate = JdbcTemplate(dataSource)

	@Test
	fun `flyway applies catalog schema migrations`() {
		val appliedMigrations = flyway.info().applied().map { it.script }

		assertEquals(listOf("V1__create_catalog_schema.sql"), appliedMigrations)
		assertNotNull(jdbcTemplate.queryForObject("SELECT to_regclass('public.drinks')", String::class.java))
		assertEquals(3, jdbcTemplate.queryForObject("SELECT count(*) FROM roles", Int::class.java))
		assertEquals(1, jdbcTemplate.queryForObject("SELECT count(*) FROM users WHERE email = 'admin@example.com'", Int::class.java))
	}

	@Test
	fun `schema rejects duplicate user emails case-insensitively`() {
		insertUser("duplicate@example.com")

		assertThrows<DuplicateKeyException> {
			insertUser("DUPLICATE@example.com")
		}
	}

	@Test
	fun `schema stores and retrieves drink image bytes without truncation`() {
		val categoryId = insertCategory("Cocktails ${UUID.randomUUID()}")
		val drinkId = UUID.randomUUID()
		val imageBytes = ByteArray(4096) { index -> (index % 256).toByte() }

		jdbcTemplate.update(
			"""
			INSERT INTO drinks (
			    id, name, description, price, category_id, active, volume_ml, ingredients,
			    alcohol_content, image_bytes, image_content_type, image_original_name, image_size_bytes
			)
			VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
			""".trimIndent(),
			drinkId,
			"Mojito ${UUID.randomUUID()}",
			"Fresh mint drink",
			BigDecimal("29.90"),
			categoryId,
			true,
			300,
			"Mint, lime, rum",
			BigDecimal("12.50"),
			imageBytes,
			"image/png",
			"mojito.png",
			imageBytes.size.toLong(),
		)

		val stored = jdbcTemplate.queryForObject(
			"SELECT image_bytes FROM drinks WHERE id = ?",
			ByteArray::class.java,
			drinkId,
		)
		val imageSize = jdbcTemplate.queryForObject(
			"SELECT image_size_bytes FROM drinks WHERE id = ?",
			Long::class.java,
			drinkId,
		)

		assertContentEquals(imageBytes, stored)
		assertEquals(imageBytes.size.toLong(), imageSize)
	}

	private fun insertUser(email: String) {
		jdbcTemplate.update(
			"INSERT INTO users (name, email, password_hash) VALUES (?, ?, ?)",
			"Duplicate User",
			email,
			"password-hash",
		)
	}

	private fun insertCategory(name: String): UUID {
		val id = UUID.randomUUID()
		jdbcTemplate.update(
			"INSERT INTO categories (id, name, description) VALUES (?, ?, ?)",
			id,
			name,
			"Test category",
		)
		return id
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
