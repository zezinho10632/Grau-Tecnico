package com.grau.tecnico.drink.dto

import com.grau.tecnico.drink.entity.DrinkEntity
import jakarta.validation.constraints.DecimalMax
import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive
import jakarta.validation.constraints.Size
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

data class DrinkCreateRequest(
	@field:NotBlank
	@field:Size(max = 160)
	val name: String,

	@field:Size(max = 2000)
	val description: String? = null,

	@field:NotNull
	@field:DecimalMin(value = "0.00")
	val price: BigDecimal,

	@field:NotNull
	val categoryId: UUID,

	val active: Boolean = true,

	@field:NotNull
	@field:Positive
	val volumeMl: Int,

	@field:NotBlank
	@field:Size(max = 4000)
	val ingredients: String,

	@field:NotNull
	@field:DecimalMin(value = "0.00")
	@field:DecimalMax(value = "100.00")
	val alcoholContent: BigDecimal,
)

data class DrinkUpdateRequest(
	@field:Size(max = 160)
	val name: String? = null,

	@field:Size(max = 2000)
	val description: String? = null,

	@field:DecimalMin(value = "0.00")
	val price: BigDecimal? = null,

	val categoryId: UUID? = null,

	val active: Boolean? = null,

	@field:Positive
	val volumeMl: Int? = null,

	@field:Size(max = 4000)
	val ingredients: String? = null,

	@field:DecimalMin(value = "0.00")
	@field:DecimalMax(value = "100.00")
	val alcoholContent: BigDecimal? = null,
)

data class DrinkCategoryResponse(
	val id: UUID,
	val name: String,
	val active: Boolean,
)

data class DrinkResponse(
	val id: UUID,
	val name: String,
	val description: String?,
	val price: BigDecimal,
	val category: DrinkCategoryResponse,
	val active: Boolean,
	val volumeMl: Int,
	val ingredients: String,
	val alcoholContent: BigDecimal,
	val imageContentType: String?,
	val imageOriginalName: String?,
	val imageSizeBytes: Long?,
	val createdAt: Instant?,
	val updatedAt: Instant?,
)

data class DrinkListRow(
	val id: UUID,
	val name: String,
	val description: String?,
	val price: BigDecimal,
	val categoryId: UUID,
	val categoryName: String,
	val categoryActive: Boolean,
	val active: Boolean,
	val volumeMl: Int,
	val ingredients: String,
	val alcoholContent: BigDecimal,
	val imageContentType: String?,
	val imageOriginalName: String?,
	val imageSizeBytes: Long?,
	val createdAt: Instant?,
	val updatedAt: Instant?,
)

data class DrinkImageResponse(
	val bytes: ByteArray,
	val contentType: String,
	val originalName: String?,
	val sizeBytes: Long,
)

fun DrinkEntity.toResponse(): DrinkResponse = DrinkResponse(
	id = requireNotNull(id),
	name = name,
	description = description,
	price = price,
	category = DrinkCategoryResponse(
		id = requireNotNull(category.id),
		name = category.name,
		active = category.active,
	),
	active = active,
	volumeMl = volumeMl,
	ingredients = ingredients,
	alcoholContent = alcoholContent,
	imageContentType = imageContentType,
	imageOriginalName = imageOriginalName,
	imageSizeBytes = imageSizeBytes,
	createdAt = createdAt,
	updatedAt = updatedAt,
)

fun DrinkListRow.toResponse(): DrinkResponse = DrinkResponse(
	id = id,
	name = name,
	description = description,
	price = price,
	category = DrinkCategoryResponse(
		id = categoryId,
		name = categoryName,
		active = categoryActive,
	),
	active = active,
	volumeMl = volumeMl,
	ingredients = ingredients,
	alcoholContent = alcoholContent,
	imageContentType = imageContentType,
	imageOriginalName = imageOriginalName,
	imageSizeBytes = imageSizeBytes,
	createdAt = createdAt,
	updatedAt = updatedAt,
)
