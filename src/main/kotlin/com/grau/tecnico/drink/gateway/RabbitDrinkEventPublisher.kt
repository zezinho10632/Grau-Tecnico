package com.grau.tecnico.drink.gateway

import com.grau.tecnico.config.RabbitMqProperties
import com.grau.tecnico.drink.event.DrinkCreatedEvent
import org.slf4j.LoggerFactory
import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.stereotype.Component

@Component
class RabbitDrinkEventPublisher(
	private val rabbitTemplate: RabbitTemplate,
	private val properties: RabbitMqProperties,
) : DrinkEventPublisher {

	private val logger = LoggerFactory.getLogger(RabbitDrinkEventPublisher::class.java)

	override fun publishDrinkCreated(event: DrinkCreatedEvent) {
		rabbitTemplate.convertAndSend(properties.exchange, properties.createdRoutingKey, event)
		logger.info(
			"drink event=created status=published eventId={} resourceType=drink resourceId={} exchange={} routingKey={}",
			event.eventId,
			event.drinkId,
			properties.exchange,
			properties.createdRoutingKey,
		)
	}
}
