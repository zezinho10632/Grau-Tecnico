package com.grau.tecnico

import javax.sql.DataSource
import org.flywaydb.core.Flyway
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest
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
class TecnicoApplicationTests(
	private val dataSource: DataSource,
	private val flyway: Flyway,
) {

	@Test
	fun contextLoads() {
	}

	@Test
	fun contextStartsWithDatasourceAndFlywayConfigurationPresent() {
		assertNotNull(dataSource.connection.use { it.metaData.url })
		assertNotNull(flyway.configuration.dataSource)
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
