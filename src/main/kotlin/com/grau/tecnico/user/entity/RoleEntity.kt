package com.grau.tecnico.user.entity

import com.grau.tecnico.user.entity.RoleName
import com.grau.tecnico.common.audit.AuditableEntity
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.util.UUID

@Entity
@Table(name = "roles")
class RoleEntity(
	@Id
	@Column(name = "id", nullable = false)
	var id: UUID? = null,

	@Enumerated(EnumType.STRING)
	@Column(name = "name", nullable = false, unique = true, length = 32)
	var name: RoleName = RoleName.CLIENTE,
) : AuditableEntity()
