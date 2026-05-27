package com.grau.tecnico.auth.controller

import com.grau.tecnico.auth.dto.LoginRequest
import com.grau.tecnico.auth.dto.TokenResponse
import com.grau.tecnico.auth.usecase.LoginUserUseCase
import jakarta.validation.Valid
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/auth")
class AuthController(
	private val loginUserUseCase: LoginUserUseCase,
) {

	@PostMapping("/login")
	fun login(@Valid @RequestBody request: LoginRequest): TokenResponse = loginUserUseCase.login(request)
}
