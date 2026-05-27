package com.grau.tecnico.auth.usecase

import com.grau.tecnico.auth.dto.LoginRequest
import com.grau.tecnico.auth.dto.TokenResponse

interface LoginUserUseCase {
	fun login(request: LoginRequest): TokenResponse
}
