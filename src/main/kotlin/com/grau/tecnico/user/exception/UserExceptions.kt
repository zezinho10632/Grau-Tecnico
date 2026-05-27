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

class InvalidUserRolesException : DomainException(
	status = HttpStatus.UNPROCESSABLE_ENTITY,
	code = "invalid_user_roles",
	message = "One or more roles are invalid",
)
