package com.grau.tecnico.config

import com.grau.tecnico.common.error.RequestIdFilter
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.core.AuthenticationException
import org.springframework.security.web.AuthenticationEntryPoint
import org.springframework.security.web.access.AccessDeniedHandler
import org.springframework.stereotype.Component

@Component
class RestAuthenticationEntryPoint : AuthenticationEntryPoint {

	private val logger = LoggerFactory.getLogger(RestAuthenticationEntryPoint::class.java)

	override fun commence(
		request: HttpServletRequest,
		response: HttpServletResponse,
		authException: AuthenticationException,
	) {
		logger.info("Unauthorized access attempt path={} requestId={}", request.requestURI, request.requestId())
		response.writeSecurityError(HttpStatus.UNAUTHORIZED, "unauthorized", "Unauthorized", request.requestId())
	}
}

@Component
class RestAccessDeniedHandler : AccessDeniedHandler {

	private val logger = LoggerFactory.getLogger(RestAccessDeniedHandler::class.java)

	override fun handle(
		request: HttpServletRequest,
		response: HttpServletResponse,
		accessDeniedException: AccessDeniedException,
	) {
		logger.info("Forbidden access attempt path={} requestId={}", request.requestURI, request.requestId())
		response.writeSecurityError(HttpStatus.FORBIDDEN, "forbidden", "Forbidden", request.requestId())
	}
}

private fun HttpServletRequest.requestId(): String =
	getAttribute(RequestIdFilter.REQUEST_ID_ATTRIBUTE) as? String
		?: getHeader(RequestIdFilter.REQUEST_ID_HEADER)?.takeIf { it.isNotBlank() }
		?: "req-unknown"

private fun HttpServletResponse.writeSecurityError(
	status: HttpStatus,
	code: String,
	message: String,
	requestId: String,
) {
	this.status = status.value()
	contentType = MediaType.APPLICATION_JSON_VALUE
	characterEncoding = Charsets.UTF_8.name()
	writer.write(
		"""{"error":{"code":"$code","message":"$message","details":{},"requestId":"$requestId"}}"""
	)
}
