package com.grau.tecnico.config

import com.grau.tecnico.auth.exception.InvalidTokenException
import com.grau.tecnico.auth.gateway.JwtTokenService
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.web.AuthenticationEntryPoint
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

@Component
@ConditionalOnBean(JwtTokenService::class)
class JwtAuthenticationFilter(
	private val jwtTokenService: JwtTokenService,
	private val authenticationEntryPoint: AuthenticationEntryPoint,
) : OncePerRequestFilter() {

	override fun doFilterInternal(
		request: HttpServletRequest,
		response: HttpServletResponse,
		filterChain: FilterChain,
	) {
		val token = request.getHeader("Authorization")?.takeIf { it.startsWith("Bearer ") }?.removePrefix("Bearer ")
		if (token == null) {
			filterChain.doFilter(request, response)
			return
		}

		try {
			val user = jwtTokenService.parseToken(token)
			val authorities = user.roles.map { SimpleGrantedAuthority("ROLE_${it.name}") }
			SecurityContextHolder.getContext().authentication = UsernamePasswordAuthenticationToken(user, token, authorities)
			filterChain.doFilter(request, response)
		} catch (exception: InvalidTokenException) {
			SecurityContextHolder.clearContext()
			authenticationEntryPoint.commence(request, response, BadCredentialsException("Invalid bearer token", exception))
		}
	}
}
