package com.grau.tecnico.auth.exception

import com.grau.tecnico.common.error.UnauthorizedException

class InvalidCredentialsException : UnauthorizedException(
	code = "invalid_credentials",
	message = "Invalid credentials",
)

class InvalidTokenException : UnauthorizedException(
	code = "invalid_token",
	message = "Invalid token",
)
