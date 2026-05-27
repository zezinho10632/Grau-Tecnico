package com.grau.tecnico.config

import org.springframework.amqp.core.TopicExchange
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter
import org.springframework.amqp.support.converter.MessageConverter
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration(proxyBeanMethods = false)
class RabbitMqConfig {

	@Bean
	fun drinkEventsExchange(properties: RabbitMqProperties): TopicExchange = TopicExchange(properties.exchange, true, false)

	@Bean
	fun rabbitMessageConverter(): MessageConverter = JacksonJsonMessageConverter()
}
