package com.grau.tecnico.drink.event

import com.grau.tecnico.drink.gateway.DrinkEventPublisher
import org.springframework.stereotype.Component
import org.springframework.transaction.event.TransactionPhase
import org.springframework.transaction.event.TransactionalEventListener

@Component
class DrinkCreatedEventListener(
	private val drinkEventPublisher: DrinkEventPublisher,
) {

	@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
	fun onDrinkCreated(event: DrinkCreatedApplicationEvent) {
		drinkEventPublisher.publishDrinkCreated(event.payload)
	}
}
