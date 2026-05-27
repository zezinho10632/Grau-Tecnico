package com.grau.tecnico.user.repository

import com.grau.tecnico.user.entity.UserEntity
import java.util.UUID
import org.springframework.data.jpa.repository.JpaRepository

interface UserRepository : JpaRepository<UserEntity, UUID> {
	fun existsByEmailIgnoreCase(email: String): Boolean
	fun existsByEmailIgnoreCaseAndIdNot(email: String, id: UUID): Boolean
	fun findByEmailIgnoreCase(email: String): UserEntity?
}
