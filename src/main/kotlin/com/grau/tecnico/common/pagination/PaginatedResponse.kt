package com.grau.tecnico.common.pagination

import org.springframework.data.domain.Page

data class PaginatedResponse<T : Any>(
	val items: List<T>,
	val page: Int,
	val size: Int,
	val totalItems: Long,
	val totalPages: Int,
) {
	companion object {
		fun <T : Any> from(page: Page<T>): PaginatedResponse<T> = PaginatedResponse(
			items = page.content,
			page = page.number,
			size = page.size,
			totalItems = page.totalElements,
			totalPages = page.totalPages,
		)
	}
}
