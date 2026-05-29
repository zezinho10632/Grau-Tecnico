package com.grau.tecnico.drink.repository

import com.grau.tecnico.drink.entity.DrinkImageEntity
import java.util.Optional
import java.util.UUID
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param

interface DrinkImageRepository : JpaRepository<DrinkImageEntity, UUID> {
	@Query(
		"""
			select i
			from DrinkImageEntity i
			where i.drink.id = :drinkId
			order by i.sortOrder asc, i.createdAt asc
		""",
	)
	fun findAllByDrinkId(@Param("drinkId") drinkId: UUID): List<DrinkImageEntity>

	@Query(
		"""
			select i
			from DrinkImageEntity i
			where i.drink.id in :drinkIds
			order by i.drink.id asc, i.sortOrder asc, i.createdAt asc
		""",
	)
	fun findAllByDrinkIds(@Param("drinkIds") drinkIds: Collection<UUID>): List<DrinkImageEntity>

	@Query(
		"""
			select i
			from DrinkImageEntity i
			join fetch i.drink d
			where d.id = :drinkId and i.id = :imageId
		""",
	)
	fun findAdminImage(
		@Param("drinkId") drinkId: UUID,
		@Param("imageId") imageId: UUID,
	): Optional<DrinkImageEntity>

	@Query(
		"""
			select i
			from DrinkImageEntity i
			join fetch i.drink d
			join fetch d.category c
			where d.id = :drinkId
			and i.id = :imageId
			and d.active = true
			and c.active = true
		""",
	)
	fun findCatalogImage(
		@Param("drinkId") drinkId: UUID,
		@Param("imageId") imageId: UUID,
	): Optional<DrinkImageEntity>

	@Query("select coalesce(max(i.sortOrder), -1) from DrinkImageEntity i where i.drink.id = :drinkId")
	fun findMaxSortOrder(@Param("drinkId") drinkId: UUID): Int
}
