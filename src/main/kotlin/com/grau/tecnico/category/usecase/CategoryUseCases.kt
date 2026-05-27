package com.grau.tecnico.category.usecase

import com.grau.tecnico.category.dto.CategoryCreateRequest
import com.grau.tecnico.category.dto.CategoryResponse
import com.grau.tecnico.category.dto.CategoryUpdateRequest
import java.util.UUID
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface ListCategoriesUseCase {
	fun listCategories(pageable: Pageable): Page<CategoryResponse>
}

interface GetCategoryUseCase {
	fun getCategory(id: UUID): CategoryResponse
}

interface CreateCategoryUseCase {
	fun createCategory(request: CategoryCreateRequest): CategoryResponse
}

interface UpdateCategoryUseCase {
	fun updateCategory(id: UUID, request: CategoryUpdateRequest): CategoryResponse
}

interface ActivateCategoryUseCase {
	fun activateCategory(id: UUID): CategoryResponse
}

interface DeactivateCategoryUseCase {
	fun deactivateCategory(id: UUID): CategoryResponse
}

interface CategoryManagementUseCase :
	ListCategoriesUseCase,
	GetCategoryUseCase,
	CreateCategoryUseCase,
	UpdateCategoryUseCase,
	ActivateCategoryUseCase,
	DeactivateCategoryUseCase
