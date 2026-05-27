package com.grau.tecnico.auth.service

import com.grau.tecnico.auth.dto.AuthenticatedUser
import com.grau.tecnico.auth.dto.LoginRequest
import com.grau.tecnico.auth.dto.TokenResponse
import com.grau.tecnico.auth.exception.InvalidCredentialsException
import com.grau.tecnico.auth.gateway.JwtTokenService
import com.grau.tecnico.auth.usecase.LoginUserUseCase
import com.grau.tecnico.user.entity.UserEntity
import com.grau.tecnico.user.repository.UserRepository
import org.slf4j.LoggerFactory
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class AuthService(
	private val userRepository: UserRepository,
	private val passwordEncoder: PasswordEncoder,
	private val jwtTokenService: JwtTokenService,
) : LoginUserUseCase {

	private val logger = LoggerFactory.getLogger(AuthService::class.java)

	@Transactional(readOnly = true)
	override fun login(request: LoginRequest): TokenResponse {
		val email = request.email.trim().lowercase()
		val user = userRepository.findByEmailIgnoreCase(email)

		if (user == null || !user.active || !passwordEncoder.matches(request.password, user.passwordHash)) {
			logger.info("Failed login attempt for email={}", email)
			throw InvalidCredentialsException()
		}

		val authenticatedUser = user.toAuthenticatedUser()
		logger.info(
			"Successful login for userId={} email={} roles={}",
			authenticatedUser.id,
			authenticatedUser.email,
			authenticatedUser.roles,
		)
		return jwtTokenService.issueToken(authenticatedUser)
	}

	private fun UserEntity.toAuthenticatedUser(): AuthenticatedUser = AuthenticatedUser(
		id = requireNotNull(id),
		email = email,
		roles = roles.map { it.name }.toSet(),
	)
}
