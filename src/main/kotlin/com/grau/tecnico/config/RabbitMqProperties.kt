package com.grau.tecnico.config

import jakarta.validation.constraints.NotBlank
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.validation.annotation.Validated

@Validated
@ConfigurationProperties(prefix = "app.messaging.drink")
data class RabbitMqProperties(
	@field:NotBlank
	val exchange: String = "drink.events",
	@field:NotBlank
	val createdRoutingKey: String = "drink.created",
)
