package com.grau.tecnico.user.entity

import com.grau.tecnico.user.entity.RoleEntity
import com.grau.tecnico.common.audit.AuditableEntity
import jakarta.persistence.CascadeType
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.JoinTable
import jakarta.persistence.ManyToMany
import jakarta.persistence.Table
import java.util.UUID

@Entity
@Table(name = "users")
class UserEntity(
	@Id
	@Column(name = "id", nullable = false)
	var id: UUID? = null,

	@Column(name = "name", nullable = false, length = 120)
	var name: String = "",

	@Column(name = "email", nullable = false, length = 320)
	var email: String = "",

	@Column(name = "password_hash", nullable = false)
	var passwordHash: String = "",

	@Column(name = "active", nullable = false)
	var active: Boolean = true,

	@ManyToMany(fetch = FetchType.EAGER, cascade = [CascadeType.MERGE])
	@JoinTable(
		name = "user_roles",
		joinColumns = [JoinColumn(name = "user_id")],
		inverseJoinColumns = [JoinColumn(name = "role_id")],
	)
	var roles: MutableSet<RoleEntity> = mutableSetOf(),
) : AuditableEntity() {

	fun activate() {
		active = true
	}

	fun deactivate() {
		active = false
	}
}
