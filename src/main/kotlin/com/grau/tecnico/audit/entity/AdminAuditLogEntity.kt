package com.grau.tecnico.audit.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.PrePersist
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "admin_audit_logs")
class AdminAuditLogEntity(
	@Id
	@Column(name = "id", nullable = false)
	var id: UUID? = null,

	@Column(name = "actor_user_id")
	var actorUserId: UUID? = null,

	@Column(name = "actor_email", length = 320)
	var actorEmail: String? = null,

	@Column(name = "action", nullable = false, length = 80)
	var action: String = "",

	@Column(name = "resource_type", nullable = false, length = 80)
	var resourceType: String = "",

	@Column(name = "resource_id")
	var resourceId: UUID? = null,

	@Column(name = "summary")
	var summary: String? = null,

	@Column(name = "created_at", nullable = false, updatable = false)
	var createdAt: Instant? = null,
) {
	@PrePersist
	fun applyCreateAudit() {
		if (id == null) {
			id = UUID.randomUUID()
		}
		if (createdAt == null) {
			createdAt = Instant.now()
		}
	}
}
