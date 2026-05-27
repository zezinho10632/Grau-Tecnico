package com.grau.tecnico.user.controller

import com.grau.tecnico.user.dto.UserCreateRequest
import com.grau.tecnico.user.dto.UserResponse
import com.grau.tecnico.user.dto.UserUpdateRequest
import com.grau.tecnico.user.usecase.UserManagementUseCase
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
@RequestMapping("/api/v1/admin/users")
@PreAuthorize("hasRole('ADMIN')")
class UserController(
	private val userUseCase: UserManagementUseCase,
) {

	@GetMapping
	fun listUsers(@PageableDefault(size = 20) pageable: Pageable): PaginatedResponse<UserResponse> =
		PaginatedResponse.from(userUseCase.listUsers(pageable))

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	fun createUser(@Valid @RequestBody request: UserCreateRequest): UserResponse = userUseCase.createUser(request)

	@GetMapping("/{id}")
	fun getUser(@PathVariable id: UUID): UserResponse = userUseCase.getUser(id)

	@PatchMapping("/{id}")
	fun updateUser(
		@PathVariable id: UUID,
		@Valid @RequestBody request: UserUpdateRequest,
	): UserResponse = userUseCase.updateUser(id, request)

	@PatchMapping("/{id}/activate")
	fun activateUser(@PathVariable id: UUID): UserResponse = userUseCase.activateUser(id)

	@PatchMapping("/{id}/deactivate")
	fun deactivateUser(@PathVariable id: UUID): UserResponse = userUseCase.deactivateUser(id)
}
