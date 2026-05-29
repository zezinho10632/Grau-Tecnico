package com.grau.tecnico.drink.repository

import com.grau.tecnico.drink.dto.DrinkListRow
import com.grau.tecnico.drink.entity.DrinkEntity
import java.util.UUID
import java.util.Optional
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query

interface DrinkRepository : JpaRepository<DrinkEntity, UUID> {
	fun existsByCategoryIdAndNameIgnoreCase(categoryId: UUID, name: String): Boolean
	fun existsByCategoryIdAndNameIgnoreCaseAndIdNot(categoryId: UUID, name: String, id: UUID): Boolean
	fun findByIdAndActiveTrueAndCategoryActiveTrue(id: UUID): Optional<DrinkEntity>

	@Query(
		value = """
			select new com.grau.tecnico.drink.dto.DrinkListRow(
				d.id,
				d.name,
				d.description,
				d.price,
				c.id,
				c.name,
				c.active,
				d.active,
				d.volumeMl,
				d.ingredients,
				d.alcoholContent,
				d.imageContentType,
				d.imageOriginalName,
				d.imageSizeBytes,
				d.createdAt,
				d.updatedAt
			)
			from DrinkEntity d
			join d.category c
			where d.active = true and c.active = true
		""",
		countQuery = "select count(d) from DrinkEntity d join d.category c where d.active = true and c.active = true",
	)
	fun findCatalogRows(pageable: Pageable): Page<DrinkListRow>

	@Query(
		value = """
			select new com.grau.tecnico.drink.dto.DrinkListRow(
				d.id,
				d.name,
				d.description,
				d.price,
				c.id,
				c.name,
				c.active,
				d.active,
				d.volumeMl,
				d.ingredients,
				d.alcoholContent,
				d.imageContentType,
				d.imageOriginalName,
				d.imageSizeBytes,
				d.createdAt,
				d.updatedAt
			)
			from DrinkEntity d
			join d.category c
		""",
		countQuery = "select count(d) from DrinkEntity d",
	)
	fun findAllRows(pageable: Pageable): Page<DrinkListRow>
}
