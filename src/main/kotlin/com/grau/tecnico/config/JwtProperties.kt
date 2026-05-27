package com.grau.tecnico.config

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Positive
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.validation.annotation.Validated

@Validated
@ConfigurationProperties(prefix = "app.jwt")
data class JwtProperties(
	@field:NotBlank
	val secret: String,
	@field:NotBlank
	val issuer: String = "tecnico",
	@field:Positive
	val expirationSeconds: Long = 3600,
)
