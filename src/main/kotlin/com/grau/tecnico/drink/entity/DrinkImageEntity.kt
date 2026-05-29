package com.grau.tecnico.drink.entity

import com.grau.tecnico.common.audit.AuditableEntity
import jakarta.persistence.Basic
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.util.UUID
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes

@Entity
@Table(name = "drink_images")
class DrinkImageEntity(
	@Id
	@Column(name = "id", nullable = false)
	var id: UUID? = null,

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "drink_id", nullable = false)
	var drink: DrinkEntity = DrinkEntity(),

	@Basic(fetch = FetchType.LAZY)
	@JdbcTypeCode(SqlTypes.BINARY)
	@Column(name = "image_bytes", nullable = false)
	var imageBytes: ByteArray = ByteArray(0),

	@Column(name = "image_content_type", nullable = false, length = 100)
	var imageContentType: String = "application/octet-stream",

	@Column(name = "image_original_name")
	var imageOriginalName: String? = null,

	@Column(name = "image_size_bytes", nullable = false)
	var imageSizeBytes: Long = 0,

	@Column(name = "sort_order", nullable = false)
	var sortOrder: Int = 0,

	@Column(name = "primary_image", nullable = false)
	var primaryImage: Boolean = false,
) : AuditableEntity()
