package com.grau.tecnico.audit.controller

import com.grau.tecnico.audit.dto.AdminAuditLogResponse
import com.grau.tecnico.audit.dto.toResponse
import com.grau.tecnico.audit.repository.AdminAuditLogRepository
import com.grau.tecnico.common.pagination.PaginatedResponse
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/admin/audit")
@PreAuthorize("hasRole('ADMIN')")
class AdminAuditLogController(
	private val auditLogRepository: AdminAuditLogRepository,
) {
	@GetMapping
	fun listAuditLogs(@PageableDefault(size = 50, sort = ["createdAt"]) pageable: Pageable): PaginatedResponse<AdminAuditLogResponse> =
		PaginatedResponse.from(auditLogRepository.findAll(pageable).map { it.toResponse() })
}
