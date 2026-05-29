package com.grau.tecnico.audit.service

import com.grau.tecnico.audit.entity.AdminAuditLogEntity
import com.grau.tecnico.audit.repository.AdminAuditLogRepository
import com.grau.tecnico.auth.dto.AuthenticatedUser
import java.util.UUID
import org.slf4j.LoggerFactory
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional

@Service
class AdminAuditService(
	private val auditLogRepository: AdminAuditLogRepository,
) {
	private val logger = LoggerFactory.getLogger(AdminAuditService::class.java)

	@Transactional(propagation = Propagation.REQUIRES_NEW)
	fun record(
		action: String,
		resourceType: String,
		resourceId: UUID?,
		summary: String? = null,
	) {
		val actor = SecurityContextHolder.getContext().authentication?.principal as? AuthenticatedUser
		val saved = auditLogRepository.save(
			AdminAuditLogEntity(
				actorUserId = actor?.id,
				actorEmail = actor?.email,
				action = action,
				resourceType = resourceType,
				resourceId = resourceId,
				summary = summary,
			)
		)
		logger.info(
			"admin_audit action={} resourceType={} resourceId={} actorUserId={} auditLogId={}",
			action,
			resourceType,
			resourceId,
			actor?.id,
			saved.id,
		)
	}
}
