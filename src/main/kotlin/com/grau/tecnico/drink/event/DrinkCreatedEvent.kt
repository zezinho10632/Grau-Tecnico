package com.grau.tecnico.drink.event

import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

data class DrinkCreatedEvent(
	val eventId: UUID,
	val occurredAt: Instant,
	val drinkId: UUID,
	val name: String,
	val categoryId: UUID,
	val categoryName: String,
	val price: BigDecimal,
	val active: Boolean,
	val volumeMl: Int,
)
