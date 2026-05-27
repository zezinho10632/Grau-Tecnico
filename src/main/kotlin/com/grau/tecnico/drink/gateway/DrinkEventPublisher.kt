package com.grau.tecnico.drink.gateway

import com.grau.tecnico.drink.event.DrinkCreatedEvent

interface DrinkEventPublisher {
	fun publishDrinkCreated(event: DrinkCreatedEvent)
}
