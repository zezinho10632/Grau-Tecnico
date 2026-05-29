package com.grau.tecnico.user.service

import com.grau.tecnico.audit.service.AdminAuditService
import com.grau.tecnico.user.dto.UserCreateRequest
import com.grau.tecnico.user.dto.UserResponse
import com.grau.tecnico.user.dto.UserUpdateRequest
import com.grau.tecnico.user.dto.toResponse
import com.grau.tecnico.user.entity.RoleEntity
import com.grau.tecnico.user.entity.RoleName
import com.grau.tecnico.user.entity.UserEntity
import com.grau.tecnico.user.exception.InvalidAdminUserRoleException
import com.grau.tecnico.user.exception.InvalidUserRolesException
import com.grau.tecnico.user.exception.UserEmailAlreadyExistsException
import com.grau.tecnico.user.exception.UserNotFoundException
import com.grau.tecnico.user.repository.RoleRepository
import com.grau.tecnico.user.repository.UserRepository
import com.grau.tecnico.user.usecase.UserManagementUseCase
import java.util.UUID
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class UserService(
	private val userRepository: UserRepository,
	private val roleRepository: RoleRepository,
	private val passwordEncoder: PasswordEncoder,
	private val adminAuditService: AdminAuditService? = null,
) : UserManagementUseCase {

	@Transactional(readOnly = true)
	override fun listUsers(pageable: Pageable): Page<UserResponse> = userRepository.findAll(pageable).map { it.toResponse() }

	@Transactional(readOnly = true)
	override fun getUser(id: UUID): UserResponse = findUser(id).toResponse()

	@Transactional
	override fun createUser(request: UserCreateRequest): UserResponse {
		val email = request.email.normalizedEmail()
		if (userRepository.existsByEmailIgnoreCase(email)) {
			throw UserEmailAlreadyExistsException()
		}

		val roles = resolveAdminManagedRole(request.roles)
		val user = UserEntity(
			id = UUID.randomUUID(),
			name = request.name.trim(),
			email = email,
			passwordHash = passwordEncoder.encode(request.password) ?: error("Password encoder returned null"),
			active = request.active,
			roles = roles.toMutableSet(),
		)

		val saved = userRepository.save(user)
		adminAuditService?.record(
			action = "user.create",
			resourceType = "user",
			resourceId = saved.id,
			summary = "Created admin-managed user email=$email roles=${saved.roles.map { it.name }.sorted()}",
		)
		return saved.toResponse()
	}

	@Transactional
	override fun updateUser(id: UUID, request: UserUpdateRequest): UserResponse {
		val user = findUser(id)
		request.name?.trim()?.takeIf { it.isNotBlank() }?.let { user.name = it }

		request.email?.normalizedEmail()?.let { email ->
			if (userRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
				throw UserEmailAlreadyExistsException()
			}
			user.email = email
		}

		request.password?.let { user.passwordHash = passwordEncoder.encode(it) ?: error("Password encoder returned null") }
		request.roles?.let { user.roles = resolveAdminManagedRole(it).toMutableSet() }

		val saved = userRepository.save(user)
		adminAuditService?.record(
			action = "user.update",
			resourceType = "user",
			resourceId = saved.id,
			summary = "Updated admin-managed user email=${saved.email} roles=${saved.roles.map { it.name }.sorted()}",
		)
		return saved.toResponse()
	}

	@Transactional
	override fun activateUser(id: UUID): UserResponse {
		val user = findUser(id)
		user.activate()
		val saved = userRepository.save(user)
		adminAuditService?.record(
			action = "user.activate",
			resourceType = "user",
			resourceId = saved.id,
			summary = "Activated user email=${saved.email}",
		)
		return saved.toResponse()
	}

	@Transactional
	override fun deactivateUser(id: UUID): UserResponse {
		val user = findUser(id)
		user.deactivate()
		val saved = userRepository.save(user)
		adminAuditService?.record(
			action = "user.deactivate",
			resourceType = "user",
			resourceId = saved.id,
			summary = "Deactivated user email=${saved.email}",
		)
		return saved.toResponse()
	}

	private fun findUser(id: UUID): UserEntity = userRepository.findById(id).orElseThrow { UserNotFoundException() }

	private fun resolveAdminManagedRole(roleNames: Set<RoleName>): Set<RoleEntity> {
		if (roleNames.size != 1 || roleNames.any { it == RoleName.CLIENTE }) {
			throw InvalidAdminUserRoleException()
		}
		return resolveRoles(roleNames)
	}

	private fun resolveRoles(roleNames: Set<RoleName>): Set<RoleEntity> {
		if (roleNames.isEmpty()) {
			throw InvalidUserRolesException()
		}

		val roles = roleRepository.findByNameIn(roleNames).toSet()
		if (roles.map { it.name }.toSet() != roleNames) {
			throw InvalidUserRolesException()
		}
		return roles
	}

	private fun String.normalizedEmail(): String = trim().lowercase()
}
