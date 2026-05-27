package com.grau.tecnico.category.dto

import com.grau.tecnico.category.entity.CategoryEntity
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.time.Instant
import java.util.UUID

data class CategoryCreateRequest(
	@field:NotBlank
	@field:Size(max = 120)
	val name: String,

	@field:Size(max = 1000)
	val description: String? = null,

	val active: Boolean = true,
)

data class CategoryUpdateRequest(
	@field:Size(max = 120)
	val name: String? = null,

	@field:Size(max = 1000)
	val description: String? = null,
)

data class CategoryResponse(
	val id: UUID,
	val name: String,
	val description: String?,
	val active: Boolean,
	val createdAt: Instant?,
	val updatedAt: Instant?,
)

fun CategoryEntity.toResponse(): CategoryResponse = CategoryResponse(
	id = requireNotNull(id),
	name = name,
	description = description,
	active = active,
	createdAt = createdAt,
	updatedAt = updatedAt,
)
