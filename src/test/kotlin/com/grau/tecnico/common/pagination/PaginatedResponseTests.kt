package com.grau.tecnico.common.pagination

import kotlin.test.assertEquals
import org.junit.jupiter.api.Test
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest

class PaginatedResponseTests {

	@Test
	fun `pagination dto reports page size total items and total pages correctly`() {
		val page = PageImpl(
			listOf("mojito", "caipirinha"),
			PageRequest.of(1, 2),
			5,
		)

		val response = PaginatedResponse.from(page)

		assertEquals(listOf("mojito", "caipirinha"), response.items)
		assertEquals(1, response.page)
		assertEquals(2, response.size)
		assertEquals(5, response.totalItems)
		assertEquals(3, response.totalPages)
	}
}
