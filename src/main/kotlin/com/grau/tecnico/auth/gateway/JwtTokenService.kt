package com.grau.tecnico.auth.gateway

import com.grau.tecnico.auth.dto.AuthenticatedUser
import com.grau.tecnico.auth.dto.TokenResponse
import com.grau.tecnico.auth.exception.InvalidTokenException
import com.grau.tecnico.config.JwtProperties
import com.grau.tecnico.user.entity.RoleName
import com.nimbusds.jose.JWSAlgorithm
import com.nimbusds.jose.JWSHeader
import com.nimbusds.jose.crypto.MACSigner
import com.nimbusds.jose.crypto.MACVerifier
import com.nimbusds.jwt.JWTClaimsSet
import com.nimbusds.jwt.SignedJWT
import java.time.Clock
import java.time.Instant
import java.util.Date
import java.util.UUID
import org.springframework.stereotype.Service

interface JwtTokenService {
	fun issueToken(user: AuthenticatedUser): TokenResponse
	fun parseToken(token: String): AuthenticatedUser
}

@Service
class NimbusJwtTokenService(
	private val properties: JwtProperties,
	private val clock: Clock = Clock.systemUTC(),
) : JwtTokenService {

	override fun issueToken(user: AuthenticatedUser): TokenResponse {
		val now = Instant.now(clock)
		val expiresAt = now.plusSeconds(properties.expirationSeconds)
		val claims = JWTClaimsSet.Builder()
			.issuer(properties.issuer)
			.subject(user.id.toString())
			.issueTime(Date.from(now))
			.expirationTime(Date.from(expiresAt))
			.claim("email", user.email)
			.claim("roles", user.roles.map { it.name }.sorted())
			.build()

		val jwt = SignedJWT(JWSHeader(JWSAlgorithm.HS256), claims)
		jwt.sign(MACSigner(secretBytes()))

		return TokenResponse(
			accessToken = jwt.serialize(),
			expiresIn = properties.expirationSeconds,
		)
	}

	override fun parseToken(token: String): AuthenticatedUser {
		val jwt = runCatching { SignedJWT.parse(token) }.getOrElse { throw InvalidTokenException() }
		if (!jwt.verify(MACVerifier(secretBytes()))) {
			throw InvalidTokenException()
		}

		val claims = jwt.jwtClaimsSet
		if (claims.issuer != properties.issuer || claims.expirationTime.toInstant().isBefore(Instant.now(clock))) {
			throw InvalidTokenException()
		}

		return AuthenticatedUser(
			id = runCatching { UUID.fromString(claims.subject) }.getOrElse { throw InvalidTokenException() },
			email = claims.getStringClaim("email") ?: throw InvalidTokenException(),
			roles = claims.getStringListClaim("roles")
				?.map { runCatching { RoleName.valueOf(it) }.getOrElse { throw InvalidTokenException() } }
				?.toSet()
				?.takeIf { it.isNotEmpty() }
				?: throw InvalidTokenException(),
		)
	}

	private fun secretBytes(): ByteArray = properties.secret.toByteArray(Charsets.UTF_8)
}
