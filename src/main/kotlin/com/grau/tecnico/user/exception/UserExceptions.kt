package com.grau.tecnico.user.exception

import com.grau.tecnico.common.error.ConflictException
import com.grau.tecnico.common.error.DomainException
import com.grau.tecnico.common.error.NotFoundException
import org.springframework.http.HttpStatus

class UserNotFoundException : NotFoundException(
	code = "user_not_found",
	message = "User not found",
)

class UserEmailAlreadyExistsException : ConflictException(
	code = "user_email_already_exists",
	message = "User email already exists",
)

open class InvalidUserRolesException(
	message: String = "One or more roles are invalid",
	code: String = "invalid_user_roles",
) : DomainException(
	status = HttpStatus.UNPROCESSABLE_ENTITY,
	code = code,
	message = message,
)

class InvalidAdminUserRoleException : InvalidUserRolesException(
	message = "Admin-managed users must have exactly one internal role: ADMIN or EDITOR_DE_CATALOGO",
	code = "admin_user_role_must_be_single_internal",
)
