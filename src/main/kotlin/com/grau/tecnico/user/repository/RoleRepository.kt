package com.grau.tecnico.user.repository

import com.grau.tecnico.user.entity.RoleEntity
import com.grau.tecnico.user.entity.RoleName
import java.util.UUID
import org.springframework.data.jpa.repository.JpaRepository

interface RoleRepository : JpaRepository<RoleEntity, UUID> {
	fun findByNameIn(names: Collection<RoleName>): List<RoleEntity>
}
