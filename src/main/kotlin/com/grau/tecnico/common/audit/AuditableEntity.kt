package com.grau.tecnico.common.audit

import jakarta.persistence.Column
import jakarta.persistence.EntityListeners
import jakarta.persistence.MappedSuperclass
import jakarta.persistence.PrePersist
import jakarta.persistence.PreUpdate
import java.time.Instant
import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.LastModifiedDate
import org.springframework.data.jpa.domain.support.AuditingEntityListener

@MappedSuperclass
@EntityListeners(AuditingEntityListener::class)
abstract class AuditableEntity {

	@CreatedDate
	@Column(name = "created_at", nullable = false, updatable = false)
	var createdAt: Instant? = null
		protected set

	@LastModifiedDate
	@Column(name = "updated_at", nullable = false)
	var updatedAt: Instant? = null
		protected set

	@PrePersist
	fun applyCreateAudit() {
		val now = Instant.now()
		if (createdAt == null) {
			createdAt = now
		}
		if (updatedAt == null) {
			updatedAt = createdAt
		}
	}

	@PreUpdate
	fun applyUpdateAudit() {
		updatedAt = Instant.now()
	}
}
