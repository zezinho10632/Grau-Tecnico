package com.grau.tecnico.common.error

import org.springframework.http.HttpStatus

open class DomainException(
	val status: HttpStatus,
	val code: String,
	override val message: String,
) : RuntimeException(message)

open class NotFoundException(
	code: String,
	message: String,
) : DomainException(HttpStatus.NOT_FOUND, code, message)

open class ConflictException(
	code: String,
	message: String,
) : DomainException(HttpStatus.CONFLICT, code, message)

open class UnauthorizedException(
	code: String = "unauthorized",
	message: String = "Unauthorized",
) : DomainException(HttpStatus.UNAUTHORIZED, code, message)

open class ForbiddenException(
	code: String = "forbidden",
	message: String = "Forbidden",
) : DomainException(HttpStatus.FORBIDDEN, code, message)
