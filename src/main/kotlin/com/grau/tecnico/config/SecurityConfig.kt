package com.grau.tecnico.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpMethod
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter
import org.springframework.web.cors.CorsConfiguration
import org.springframework.web.cors.CorsConfigurationSource
import org.springframework.web.cors.UrlBasedCorsConfigurationSource

@Configuration(proxyBeanMethods = false)
@EnableMethodSecurity
class SecurityConfig(
	private val jwtAuthenticationFilter: JwtAuthenticationFilter,
	private val authenticationEntryPoint: RestAuthenticationEntryPoint,
	private val accessDeniedHandler: RestAccessDeniedHandler,
) {

	@Bean
	fun securityFilterChain(http: HttpSecurity): SecurityFilterChain = http
		.cors { }
		.csrf { it.disable() }
		.sessionManagement { it.sessionCreationPolicy(SessionCreationPolicy.STATELESS) }
		.exceptionHandling {
			it.authenticationEntryPoint(authenticationEntryPoint)
			it.accessDeniedHandler(accessDeniedHandler)
		}
		.authorizeHttpRequests {
			it.requestMatchers(HttpMethod.POST, "/api/v1/auth/login").permitAll()
			it.requestMatchers("/api/v1/catalog/**").permitAll()
			it.requestMatchers("/api/v1/admin/audit/**").hasRole("ADMIN")
			it.requestMatchers("/api/v1/admin/users/**").hasRole("ADMIN")
			it.requestMatchers("/api/v1/admin/categories/**").hasAnyRole("ADMIN", "EDITOR_DE_CATALOGO")
			it.requestMatchers("/api/v1/admin/drinks/**").hasAnyRole("ADMIN", "EDITOR_DE_CATALOGO")
			it.anyRequest().authenticated()
		}
		.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter::class.java)
		.build()

	@Bean
	fun corsConfigurationSource(): CorsConfigurationSource {
		val configuration = CorsConfiguration().apply {
			allowedOriginPatterns = listOf(
				"http://localhost:*",
				"http://127.0.0.1:*",
			)
			allowedMethods = listOf("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
			allowedHeaders = listOf("Authorization", "Content-Type")
			allowCredentials = true
			maxAge = 3600
		}
		return UrlBasedCorsConfigurationSource().apply {
			registerCorsConfiguration("/**", configuration)
		}
	}
}
