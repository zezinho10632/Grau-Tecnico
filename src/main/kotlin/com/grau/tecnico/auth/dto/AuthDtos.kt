package com.grau.tecnico.auth.dto

import com.grau.tecnico.user.entity.RoleName
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import java.util.UUID

data class LoginRequest(
	@field:NotBlank
	@field:Email
	val email: String,

	@field:NotBlank
	val password: String,
)

data class TokenResponse(
	val accessToken: String,
	val tokenType: String = "Bearer",
	val expiresIn: Long,
)

data class AuthenticatedUser(
	val id: UUID,
	val email: String,
	val roles: Set<RoleName>,
)
