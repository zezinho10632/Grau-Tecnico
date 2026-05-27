package com.grau.tecnico.category.repository

import com.grau.tecnico.category.entity.CategoryEntity
import java.util.UUID
import org.springframework.data.jpa.repository.JpaRepository

interface CategoryRepository : JpaRepository<CategoryEntity, UUID> {
	fun existsByNameIgnoreCase(name: String): Boolean
	fun existsByNameIgnoreCaseAndIdNot(name: String, id: UUID): Boolean
}
