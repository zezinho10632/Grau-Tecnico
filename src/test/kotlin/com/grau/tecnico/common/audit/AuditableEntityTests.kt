package com.grau.tecnico.common.audit

import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import org.junit.jupiter.api.Test

class AuditableEntityTests {

	@Test
	fun `create audit initializes created and updated timestamps`() {
		val entity = TestAuditableEntity()

		entity.applyCreateAudit()

		assertNotNull(entity.createdAt)
		assertEquals(entity.createdAt, entity.updatedAt)
	}

	@Test
	fun `update audit changes only updated timestamp`() {
		val entity = TestAuditableEntity()
		entity.applyCreateAudit()
		val createdAt = entity.createdAt
		val initialUpdatedAt = entity.updatedAt

		Thread.sleep(2)
		entity.applyUpdateAudit()

		assertEquals(createdAt, entity.createdAt)
		assertNotNull(entity.updatedAt)
		assertTrue(entity.updatedAt!!.isAfter(initialUpdatedAt))
	}

	private class TestAuditableEntity : AuditableEntity()
}
