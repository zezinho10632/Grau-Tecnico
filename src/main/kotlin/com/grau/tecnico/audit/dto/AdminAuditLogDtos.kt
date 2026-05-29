package com.grau.tecnico.audit.dto

import com.grau.tecnico.audit.entity.AdminAuditLogEntity
import java.time.Instant
import java.util.UUID

data class AdminAuditLogResponse(
	val id: UUID,
	val actorUserId: UUID?,
	val actorEmail: String?,
	val action: String,
	val resourceType: String,
	val resourceId: UUID?,
	val summary: String?,
	val createdAt: Instant,
)

fun AdminAuditLogEntity.toResponse(): AdminAuditLogResponse = AdminAuditLogResponse(
	id = requireNotNull(id),
	actorUserId = actorUserId,
	actorEmail = actorEmail,
	action = action,
	resourceType = resourceType,
	resourceId = resourceId,
	summary = summary,
	createdAt = requireNotNull(createdAt),
)
