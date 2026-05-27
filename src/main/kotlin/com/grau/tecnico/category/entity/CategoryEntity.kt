package com.grau.tecnico.category.entity

import com.grau.tecnico.common.audit.AuditableEntity
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.util.UUID

@Entity
@Table(name = "categories")
class CategoryEntity(
	@Id
	@Column(name = "id", nullable = false)
	var id: UUID? = null,

	@Column(name = "name", nullable = false, length = 120)
	var name: String = "",

	@Column(name = "description")
	var description: String? = null,

	@Column(name = "active", nullable = false)
	var active: Boolean = true,
) : AuditableEntity() {

	fun activate() {
		active = true
	}

	fun deactivate() {
		active = false
	}
}
