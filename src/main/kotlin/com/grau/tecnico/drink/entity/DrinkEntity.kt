package com.grau.tecnico.drink.entity

import com.grau.tecnico.category.entity.CategoryEntity
import com.grau.tecnico.common.audit.AuditableEntity
import jakarta.persistence.Basic
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.math.BigDecimal
import java.util.UUID
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes

@Entity
@Table(name = "drinks")
class DrinkEntity(
	@Id
	@Column(name = "id", nullable = false)
	var id: UUID? = null,

	@Column(name = "name", nullable = false, length = 160)
	var name: String = "",

	@Column(name = "description")
	var description: String? = null,

	@Column(name = "price", nullable = false, precision = 10, scale = 2)
	var price: BigDecimal = BigDecimal.ZERO,

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "category_id", nullable = false)
	var category: CategoryEntity = CategoryEntity(),

	@Column(name = "active", nullable = false)
	var active: Boolean = true,

	@Column(name = "volume_ml", nullable = false)
	var volumeMl: Int = 0,

	@Column(name = "ingredients", nullable = false)
	var ingredients: String = "",

	@Column(name = "alcohol_content", nullable = false, precision = 5, scale = 2)
	var alcoholContent: BigDecimal = BigDecimal.ZERO,

	@Basic(fetch = FetchType.LAZY)
	@JdbcTypeCode(SqlTypes.BINARY)
	@Column(name = "image_bytes")
	var imageBytes: ByteArray? = null,

	@Column(name = "image_content_type", length = 100)
	var imageContentType: String? = null,

	@Column(name = "image_original_name")
	var imageOriginalName: String? = null,

	@Column(name = "image_size_bytes")
	var imageSizeBytes: Long? = null,
) : AuditableEntity() {

	fun activate() {
		active = true
	}

	fun deactivate() {
		active = false
	}
}
