package com.grau.tecnico.user.usecase

import com.grau.tecnico.user.dto.UserCreateRequest
import com.grau.tecnico.user.dto.UserResponse
import com.grau.tecnico.user.dto.UserUpdateRequest
import java.util.UUID
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface ListUsersUseCase {
	fun listUsers(pageable: Pageable): Page<UserResponse>
}

interface GetUserUseCase {
	fun getUser(id: UUID): UserResponse
}

interface CreateUserUseCase {
	fun createUser(request: UserCreateRequest): UserResponse
}

interface UpdateUserUseCase {
	fun updateUser(id: UUID, request: UserUpdateRequest): UserResponse
}

interface ActivateUserUseCase {
	fun activateUser(id: UUID): UserResponse
}

interface DeactivateUserUseCase {
	fun deactivateUser(id: UUID): UserResponse
}

interface UserManagementUseCase :
	ListUsersUseCase,
	GetUserUseCase,
	CreateUserUseCase,
	UpdateUserUseCase,
	ActivateUserUseCase,
	DeactivateUserUseCase
