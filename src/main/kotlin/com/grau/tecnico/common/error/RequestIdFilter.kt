package com.grau.tecnico.common.error

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import java.util.UUID
import org.springframework.core.Ordered
import org.springframework.core.annotation.Order
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
class RequestIdFilter : OncePerRequestFilter() {

	override fun doFilterInternal(
		request: HttpServletRequest,
		response: HttpServletResponse,
		filterChain: FilterChain,
	) {
		val requestId = request.getHeader(REQUEST_ID_HEADER)
			?.takeIf { it.isNotBlank() }
			?: "req-${UUID.randomUUID()}"

		request.setAttribute(REQUEST_ID_ATTRIBUTE, requestId)
		response.setHeader(REQUEST_ID_HEADER, requestId)
		filterChain.doFilter(request, response)
	}

	companion object {
		const val REQUEST_ID_HEADER = "X-Request-Id"
		const val REQUEST_ID_ATTRIBUTE = "requestId"
	}
}
