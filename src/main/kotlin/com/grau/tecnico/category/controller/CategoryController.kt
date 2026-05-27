package com.grau.tecnico.category.controller

import com.grau.tecnico.category.dto.CategoryCreateRequest
import com.grau.tecnico.category.dto.CategoryResponse
import com.grau.tecnico.category.dto.CategoryUpdateRequest
import com.grau.tecnico.category.usecase.CategoryManagementUseCase
import com.grau.tecnico.common.pagination.PaginatedResponse
import jakarta.validation.Valid
import java.util.UUID
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import org.springframework.http.HttpStatus
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/admin/categories")
@PreAuthorize("hasAnyRole('ADMIN', 'EDITOR_DE_CATALOGO')")
class CategoryController(
	private val categoryUseCase: CategoryManagementUseCase,
) {

	@GetMapping
	fun listCategories(@PageableDefault(size = 20) pageable: Pageable): PaginatedResponse<CategoryResponse> =
		PaginatedResponse.from(categoryUseCase.listCategories(pageable))

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	fun createCategory(@Valid @RequestBody request: CategoryCreateRequest): CategoryResponse =
		categoryUseCase.createCategory(request)

	@GetMapping("/{id}")
	fun getCategory(@PathVariable id: UUID): CategoryResponse = categoryUseCase.getCategory(id)

	@PatchMapping("/{id}")
	fun updateCategory(
		@PathVariable id: UUID,
		@Valid @RequestBody request: CategoryUpdateRequest,
	): CategoryResponse = categoryUseCase.updateCategory(id, request)

	@PatchMapping("/{id}/activate")
	fun activateCategory(@PathVariable id: UUID): CategoryResponse = categoryUseCase.activateCategory(id)

	@PatchMapping("/{id}/deactivate")
	fun deactivateCategory(@PathVariable id: UUID): CategoryResponse = categoryUseCase.deactivateCategory(id)
}
