package com.grau.tecnico.user.dto

import com.grau.tecnico.user.entity.RoleName
import com.grau.tecnico.user.entity.UserEntity
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotEmpty
import jakarta.validation.constraints.Size
import java.time.Instant
import java.util.UUID

data class UserCreateRequest(
	@field:NotBlank
	@field:Size(max = 120)
	val name: String,

	@field:NotBlank
	@field:Email
	@field:Size(max = 320)
	val email: String,

	@field:NotBlank
	@field:Size(min = 8, max = 72)
	val password: String,

	@field:NotEmpty
	val roles: Set<RoleName>,

	val active: Boolean = true,
)

data class UserUpdateRequest(
	@field:Size(max = 120)
	val name: String? = null,

	@field:Email
	@field:Size(max = 320)
	val email: String? = null,

	@field:Size(min = 8, max = 72)
	val password: String? = null,

	val roles: Set<RoleName>? = null,
)

data class UserResponse(
	val id: UUID,
	val name: String,
	val email: String,
	val roles: Set<RoleName>,
	val active: Boolean,
	val createdAt: Instant?,
	val updatedAt: Instant?,
)

fun UserEntity.toResponse(): UserResponse = UserResponse(
	id = requireNotNull(id),
	name = name,
	email = email,
	roles = roles.map { it.name }.toSortedSet(compareBy { it.name }),
	active = active,
	createdAt = createdAt,
	updatedAt = updatedAt,
)
