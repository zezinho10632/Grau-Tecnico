package com.grau.tecnico.user

import com.grau.tecnico.user.controller.*
import com.grau.tecnico.user.dto.*
import com.grau.tecnico.user.entity.*
import com.grau.tecnico.user.exception.*
import com.grau.tecnico.user.repository.*
import com.grau.tecnico.user.service.*
import com.grau.tecnico.user.usecase.*

import kotlin.test.assertEquals
import org.junit.jupiter.api.Test

class RoleNameTests {

	@Test
	fun `role names match approved access model exactly`() {
		assertEquals(
			setOf("ADMIN", "EDITOR_DE_CATALOGO", "CLIENTE"),
			RoleName.entries.map { it.name }.toSet(),
		)
	}
}
