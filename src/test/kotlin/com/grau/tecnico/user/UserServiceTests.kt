package com.grau.tecnico.user

import com.grau.tecnico.user.controller.*
import com.grau.tecnico.user.dto.*
import com.grau.tecnico.user.entity.*
import com.grau.tecnico.user.exception.*
import com.grau.tecnico.user.repository.*
import com.grau.tecnico.user.service.*
import com.grau.tecnico.user.usecase.*

import java.util.Optional
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.mockito.ArgumentCaptor
import org.mockito.Mockito.any
import org.mockito.Mockito.eq
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder

class UserServiceTests {

	private val userRepository: UserRepository = mock(UserRepository::class.java)
	private val roleRepository: RoleRepository = mock(RoleRepository::class.java)
	private val passwordEncoder = BCryptPasswordEncoder()
	private val service = UserService(userRepository, roleRepository, passwordEncoder)

	@Test
	fun `creating a user hashes the password and never stores the raw password`() {
		val roles = roles(RoleName.ADMIN)
		`when`(userRepository.existsByEmailIgnoreCase("admin@example.com")).thenReturn(false)
		`when`(roleRepository.findByNameIn(setOf(RoleName.ADMIN))).thenReturn(roles)
		`when`(userRepository.save(any(UserEntity::class.java))).thenAnswer { it.arguments[0] }

		service.createUser(
			UserCreateRequest(
				name = "Admin",
				email = "Admin@Example.com",
				password = "secret123",
				roles = setOf(RoleName.ADMIN),
			)
		)

		val captor = ArgumentCaptor.forClass(UserEntity::class.java)
		verify(userRepository).save(captor.capture())
		val saved = captor.value

		assertEquals("admin@example.com", saved.email)
		assertNotEquals("secret123", saved.passwordHash)
		assertTrue(passwordEncoder.matches("secret123", saved.passwordHash))
	}

	@Test
	fun `duplicate email creation is rejected with conflict-style domain error`() {
		`when`(userRepository.existsByEmailIgnoreCase("duplicate@example.com")).thenReturn(true)

		assertThrows<UserEmailAlreadyExistsException> {
			service.createUser(
				UserCreateRequest(
					name = "Duplicate",
					email = "duplicate@example.com",
					password = "secret123",
					roles = setOf(RoleName.CLIENTE),
				)
			)
		}
	}

	@Test
	fun `activation and deactivation update state without deleting the record`() {
		val userId = UUID.randomUUID()
		val user = user(id = userId, active = true)
		`when`(userRepository.findById(userId)).thenReturn(Optional.of(user))
		`when`(userRepository.save(any(UserEntity::class.java))).thenAnswer { it.arguments[0] }

		val deactivated = service.deactivateUser(userId)
		val activated = service.activateUser(userId)

		assertFalse(deactivated.active)
		assertTrue(activated.active)
		verify(userRepository, org.mockito.Mockito.times(2)).save(user)
	}

	@Test
	fun `responses never expose password hash`() {
		val user = user(passwordHash = "hash-value")
		`when`(userRepository.findAll(PageRequest.of(0, 20))).thenReturn(PageImpl(listOf(user)))

		val response = service.listUsers(PageRequest.of(0, 20)).content.single()

		assertFalse(UserResponse::class.members.any { it.name == "passwordHash" })
		assertEquals(user.email, response.email)
	}

	@Test
	fun `update changes password hash only when password is provided`() {
		val userId = UUID.randomUUID()
		val user = user(id = userId, passwordHash = passwordEncoder.encode("old-secret") ?: error("null hash"))
		`when`(userRepository.findById(userId)).thenReturn(Optional.of(user))
		`when`(userRepository.save(any(UserEntity::class.java))).thenAnswer { it.arguments[0] }

		val response = service.updateUser(userId, UserUpdateRequest(password = "new-secret"))

		assertEquals(user.email, response.email)
		assertTrue(passwordEncoder.matches("new-secret", user.passwordHash))
	}

	@Test
	fun `role assignment is rejected when requested role rows are unavailable`() {
		`when`(userRepository.existsByEmailIgnoreCase("editor@example.com")).thenReturn(false)
		`when`(roleRepository.findByNameIn(setOf(RoleName.EDITOR_DE_CATALOGO))).thenReturn(emptyList())

		assertThrows<InvalidUserRolesException> {
			service.createUser(
				UserCreateRequest(
					name = "Editor",
					email = "editor@example.com",
					password = "secret123",
					roles = setOf(RoleName.EDITOR_DE_CATALOGO),
				)
			)
		}
	}

	private fun roles(vararg names: RoleName): List<RoleEntity> = names.map { RoleEntity(id = UUID.randomUUID(), name = it) }

	private fun user(
		id: UUID = UUID.randomUUID(),
		active: Boolean = true,
		passwordHash: String = "hash",
	): UserEntity = UserEntity(
		id = id,
		name = "User",
		email = "user@example.com",
		passwordHash = passwordHash,
		active = active,
		roles = roles(RoleName.CLIENTE).toMutableSet(),
	)
}
