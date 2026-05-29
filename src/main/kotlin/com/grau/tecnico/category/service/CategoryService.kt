package com.grau.tecnico.category.service

import com.grau.tecnico.audit.service.AdminAuditService
import com.grau.tecnico.category.dto.CategoryCreateRequest
import com.grau.tecnico.category.dto.CategoryResponse
import com.grau.tecnico.category.dto.CategoryUpdateRequest
import com.grau.tecnico.category.dto.toResponse
import com.grau.tecnico.category.entity.CategoryEntity
import com.grau.tecnico.category.exception.CategoryNameAlreadyExistsException
import com.grau.tecnico.category.exception.CategoryNotFoundException
import com.grau.tecnico.category.exception.InvalidCategoryNameException
import com.grau.tecnico.category.repository.CategoryRepository
import com.grau.tecnico.category.usecase.CategoryManagementUseCase
import java.util.UUID
import org.slf4j.LoggerFactory
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class CategoryService(
	private val categoryRepository: CategoryRepository,
	private val adminAuditService: AdminAuditService? = null,
) : CategoryManagementUseCase {

	private val logger = LoggerFactory.getLogger(CategoryService::class.java)

	@Transactional(readOnly = true)
	override fun listCategories(pageable: Pageable): Page<CategoryResponse> = categoryRepository.findAll(pageable).map { it.toResponse() }

	@Transactional(readOnly = true)
	override fun getCategory(id: UUID): CategoryResponse = findCategory(id).toResponse()

	@Transactional
	override fun createCategory(request: CategoryCreateRequest): CategoryResponse {
		val name = request.name.normalizedName()
		if (categoryRepository.existsByNameIgnoreCase(name)) {
			throw CategoryNameAlreadyExistsException()
		}

		val category = CategoryEntity(
			id = UUID.randomUUID(),
			name = name,
			description = request.description?.trimToNull(),
			active = request.active,
		)

		val saved = categoryRepository.save(category)
		adminAuditService?.record(
			action = "category.create",
			resourceType = "category",
			resourceId = saved.id,
			summary = "Created category name=${saved.name}",
		)
		logger.info("category action=create status=success resourceType=category resourceId={}", saved.id)
		return saved.toResponse()
	}

	@Transactional
	override fun updateCategory(id: UUID, request: CategoryUpdateRequest): CategoryResponse {
		val category = findCategory(id)

		request.name?.let { newName ->
			val name = newName.normalizedName()
			if (categoryRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
				throw CategoryNameAlreadyExistsException()
			}
			category.name = name
		}

		if (request.description != null) {
			category.description = request.description.trimToNull()
		}

		val saved = categoryRepository.save(category)
		adminAuditService?.record(
			action = "category.update",
			resourceType = "category",
			resourceId = saved.id,
			summary = "Updated category name=${saved.name}",
		)
		logger.info("category action=update status=success resourceType=category resourceId={}", saved.id)
		return saved.toResponse()
	}

	@Transactional
	override fun activateCategory(id: UUID): CategoryResponse {
		val category = findCategory(id)
		category.activate()
		val saved = categoryRepository.save(category)
		adminAuditService?.record(
			action = "category.activate",
			resourceType = "category",
			resourceId = saved.id,
			summary = "Activated category name=${saved.name}",
		)
		logger.info("category action=activate status=success resourceType=category resourceId={}", saved.id)
		return saved.toResponse()
	}

	@Transactional
	override fun deactivateCategory(id: UUID): CategoryResponse {
		val category = findCategory(id)
		category.deactivate()
		val saved = categoryRepository.save(category)
		adminAuditService?.record(
			action = "category.deactivate",
			resourceType = "category",
			resourceId = saved.id,
			summary = "Deactivated category name=${saved.name}",
		)
		logger.info("category action=deactivate status=success resourceType=category resourceId={}", saved.id)
		return saved.toResponse()
	}

	private fun findCategory(id: UUID): CategoryEntity = categoryRepository.findById(id).orElseThrow { CategoryNotFoundException() }

	private fun String.normalizedName(): String = trim().ifBlank { throw InvalidCategoryNameException() }

	private fun String.trimToNull(): String? = trim().ifBlank { null }
}
