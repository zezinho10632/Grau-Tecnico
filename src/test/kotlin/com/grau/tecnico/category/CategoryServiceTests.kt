package com.grau.tecnico.category

import com.grau.tecnico.category.controller.*
import com.grau.tecnico.category.dto.*
import com.grau.tecnico.category.entity.*
import com.grau.tecnico.category.exception.*
import com.grau.tecnico.category.repository.*
import com.grau.tecnico.category.service.*
import com.grau.tecnico.category.usecase.*

import java.util.Optional
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.mockito.ArgumentCaptor
import org.mockito.Mockito.any
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`

class CategoryServiceTests {

	private val categoryRepository: CategoryRepository = mock(CategoryRepository::class.java)
	private val service = CategoryService(categoryRepository)

	@Test
	fun `creating a category validates required fields`() {
		`when`(categoryRepository.existsByNameIgnoreCase("Classicos")).thenReturn(false)
		`when`(categoryRepository.save(any(CategoryEntity::class.java))).thenAnswer { it.arguments[0] }

		val response = service.createCategory(
			CategoryCreateRequest(
				name = "  Classicos  ",
				description = "  Drinks tradicionais  ",
			)
		)

		val captor = ArgumentCaptor.forClass(CategoryEntity::class.java)
		verify(categoryRepository).save(captor.capture())
		val saved = captor.value

		assertNotNull(response.id)
		assertEquals("Classicos", saved.name)
		assertEquals("Drinks tradicionais", saved.description)
	}

	@Test
	fun `blank category name is rejected`() {
		assertThrows<InvalidCategoryNameException> {
			service.createCategory(CategoryCreateRequest(name = "   "))
		}
	}

	@Test
	fun `updating a category preserves id and audit fields`() {
		val categoryId = UUID.randomUUID()
		val category = category(id = categoryId, name = "Old")
		category.applyCreateAudit()
		val createdAt = category.createdAt
		val updatedAt = category.updatedAt
		`when`(categoryRepository.findById(categoryId)).thenReturn(Optional.of(category))
		`when`(categoryRepository.existsByNameIgnoreCaseAndIdNot("New", categoryId)).thenReturn(false)
		`when`(categoryRepository.save(any(CategoryEntity::class.java))).thenAnswer { it.arguments[0] }

		val response = service.updateCategory(categoryId, CategoryUpdateRequest(name = "New"))

		assertEquals(categoryId, response.id)
		assertEquals(createdAt, category.createdAt)
		assertEquals(updatedAt, category.updatedAt)
		assertEquals("New", response.name)
	}

	@Test
	fun `deactivating a category sets inactive state without deleting it`() {
		val categoryId = UUID.randomUUID()
		val category = category(id = categoryId, active = true)
		`when`(categoryRepository.findById(categoryId)).thenReturn(Optional.of(category))
		`when`(categoryRepository.save(any(CategoryEntity::class.java))).thenAnswer { it.arguments[0] }

		val response = service.deactivateCategory(categoryId)

		assertFalse(response.active)
		verify(categoryRepository).save(category)
	}

	@Test
	fun `duplicate category name is rejected consistently`() {
		val categoryId = UUID.randomUUID()
		`when`(categoryRepository.existsByNameIgnoreCase("Classicos")).thenReturn(true)
		`when`(categoryRepository.findById(categoryId)).thenReturn(Optional.of(category(id = categoryId)))
		`when`(categoryRepository.existsByNameIgnoreCaseAndIdNot("Classicos", categoryId)).thenReturn(true)

		assertThrows<CategoryNameAlreadyExistsException> {
			service.createCategory(CategoryCreateRequest(name = "Classicos"))
		}
		assertThrows<CategoryNameAlreadyExistsException> {
			service.updateCategory(categoryId, CategoryUpdateRequest(name = "Classicos"))
		}
	}

	@Test
	fun `missing category returns domain not found error`() {
		val categoryId = UUID.randomUUID()
		`when`(categoryRepository.findById(categoryId)).thenReturn(Optional.empty())

		assertThrows<CategoryNotFoundException> {
			service.getCategory(categoryId)
		}
	}

	private fun category(
		id: UUID = UUID.randomUUID(),
		name: String = "Classicos",
		active: Boolean = true,
	): CategoryEntity = CategoryEntity(
		id = id,
		name = name,
		description = "Categoria de teste",
		active = active,
	)
}
