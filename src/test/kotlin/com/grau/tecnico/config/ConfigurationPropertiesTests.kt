package com.grau.tecnico.config

import com.grau.tecnico.auth.dto.*
import com.grau.tecnico.auth.exception.*
import com.grau.tecnico.auth.gateway.*
import com.grau.tecnico.user.entity.*

import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.boot.context.properties.bind.Binder
import org.springframework.boot.test.context.runner.ApplicationContextRunner
import org.springframework.context.annotation.Configuration
import org.springframework.mock.env.MockEnvironment
import org.springframework.util.unit.DataSize

class ConfigurationPropertiesTests {

	private val contextRunner = ApplicationContextRunner()
		.withUserConfiguration(JwtPropertiesTestConfiguration::class.java)

	@Test
	fun `jwt binding rejects missing secret`() {
		contextRunner.run { context ->
			assertTrue(context.startupFailure != null)
			assertTrue(context.startupFailure!!.message.orEmpty().contains("app.jwt"))
		}
	}

	@Test
	fun `jwt binding exposes configured values`() {
		contextRunner
			.withPropertyValues(
				"app.jwt.secret=test-development-secret-change-me-32-chars",
				"app.jwt.issuer=tecnico-test",
				"app.jwt.expiration-seconds=900",
			)
			.run { context ->
				val properties = context.getBean(JwtProperties::class.java)

				assertEquals("test-development-secret-change-me-32-chars", properties.secret)
				assertEquals("tecnico-test", properties.issuer)
				assertEquals(900, properties.expirationSeconds)
			}
	}

	@Test
	fun `jwt properties expose safe local defaults except required secret`() {
		val properties = JwtProperties(secret = "unit-test-secret-change-me-32-chars")

		assertEquals("unit-test-secret-change-me-32-chars", properties.secret)
		assertEquals("tecnico", properties.issuer)
		assertEquals(3600, properties.expirationSeconds)
	}

	@Test
	fun `multipart configuration values are bindable as data sizes`() {
		val environment = MockEnvironment()
			.withProperty("spring.servlet.multipart.max-file-size", "5MB")
			.withProperty("spring.servlet.multipart.max-request-size", "6MB")

		val binder = Binder.get(environment)
		val maxFileSize = binder.bind("spring.servlet.multipart.max-file-size", DataSize::class.java)
		val maxRequestSize = binder.bind("spring.servlet.multipart.max-request-size", DataSize::class.java)

		assertTrue(maxFileSize.isBound)
		assertTrue(maxRequestSize.isBound)
		assertEquals(DataSize.ofMegabytes(5), maxFileSize.get())
		assertEquals(DataSize.ofMegabytes(6), maxRequestSize.get())
	}

	@Configuration(proxyBeanMethods = false)
	@EnableConfigurationProperties(JwtProperties::class)
	private class JwtPropertiesTestConfiguration
}
