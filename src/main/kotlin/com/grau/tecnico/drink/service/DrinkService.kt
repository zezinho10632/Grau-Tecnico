package com.grau.tecnico.drink.service

import com.grau.tecnico.audit.service.AdminAuditService
import com.grau.tecnico.drink.dto.DrinkCreateRequest
import com.grau.tecnico.drink.dto.DrinkImageMetadataResponse
import com.grau.tecnico.drink.dto.DrinkImageResponse
import com.grau.tecnico.drink.dto.DrinkResponse
import com.grau.tecnico.drink.dto.DrinkUpdateRequest
import com.grau.tecnico.drink.dto.toMetadataResponse
import com.grau.tecnico.drink.dto.toResponse
import com.grau.tecnico.drink.entity.DrinkEntity
import com.grau.tecnico.drink.entity.DrinkImageEntity
import com.grau.tecnico.drink.event.DrinkCreatedApplicationEvent
import com.grau.tecnico.drink.event.DrinkCreatedEvent
import com.grau.tecnico.drink.exception.DrinkCategoryUnavailableException
import com.grau.tecnico.drink.exception.DrinkImageNotFoundException
import com.grau.tecnico.drink.exception.DrinkNameAlreadyExistsException
import com.grau.tecnico.drink.exception.DrinkNotFoundException
import com.grau.tecnico.drink.exception.InvalidDrinkFieldException
import com.grau.tecnico.drink.exception.InvalidDrinkImageException
import com.grau.tecnico.drink.repository.DrinkImageRepository
import com.grau.tecnico.drink.repository.DrinkRepository
import com.grau.tecnico.drink.usecase.DrinkManagementUseCase
import com.grau.tecnico.category.entity.CategoryEntity
import com.grau.tecnico.category.exception.CategoryNotFoundException
import com.grau.tecnico.category.repository.CategoryRepository
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Clock
import java.time.Instant
import java.util.UUID
import org.slf4j.LoggerFactory
import org.springframework.context.ApplicationEventPublisher
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile

@Service
class DrinkService(
	private val drinkRepository: DrinkRepository,
	private val drinkImageRepository: DrinkImageRepository,
	private val categoryRepository: CategoryRepository,
	private val applicationEventPublisher: ApplicationEventPublisher,
	private val clock: Clock,
	private val adminAuditService: AdminAuditService? = null,
) : DrinkManagementUseCase {

	private val logger = LoggerFactory.getLogger(DrinkService::class.java)

	@Transactional(readOnly = true)
	override fun listDrinks(pageable: Pageable): Page<DrinkResponse> {
		val page = drinkRepository.findAllRows(pageable)
		val imagesByDrinkId = imageMetadataByDrinkIds(page.content.map { it.id })
		return page.map { row -> row.toResponse(imagesByDrinkId[row.id].orEmpty()) }
	}

	@Transactional(readOnly = true)
	override fun getDrink(id: UUID): DrinkResponse = findDrink(id).toResponse(imageMetadataForDrink(id))

	@Transactional
	override fun createDrink(request: DrinkCreateRequest): DrinkResponse {
		val name = request.name.normalizedName()
		val ingredients = request.ingredients.normalizedIngredients()
		val category = findUsableCategory(request.categoryId)
		ensureNameAvailable(categoryId = request.categoryId, name = name)

		val drink = DrinkEntity(
			id = UUID.randomUUID(),
			name = name,
			description = request.description?.trimToNull(),
			price = request.price.normalizedMoney(),
			category = category,
			active = request.active,
			volumeMl = request.volumeMl,
			ingredients = ingredients,
			alcoholContent = request.alcoholContent.normalizedPercent(),
		)

		val saved = drinkRepository.save(drink)
		adminAuditService?.record(
			action = "drink.create",
			resourceType = "drink",
			resourceId = saved.id,
			summary = "Created drink name=${saved.name}",
		)
		applicationEventPublisher.publishEvent(saved.toDrinkCreatedApplicationEvent())
		logger.info("drink action=create status=success resourceType=drink resourceId={}", saved.id)
		return saved.toResponse()
	}

	@Transactional
	override fun updateDrink(id: UUID, request: DrinkUpdateRequest): DrinkResponse {
		val drink = findDrink(id)
		var category = drink.category

		request.categoryId?.let { categoryId ->
			category = findUsableCategory(categoryId)
			ensureNameAvailable(categoryId = categoryId, name = request.name?.normalizedName() ?: drink.name, currentDrinkId = id)
			drink.category = category
		}

		request.name?.let { newName ->
			val name = newName.normalizedName()
			ensureNameAvailable(categoryId = requireNotNull(category.id), name = name, currentDrinkId = id)
			drink.name = name
		}

		if (request.description != null) {
			drink.description = request.description.trimToNull()
		}
		request.price?.let { drink.price = it.normalizedMoney() }
		request.active?.let { drink.active = it }
		request.volumeMl?.let { drink.volumeMl = it }
		request.ingredients?.let { drink.ingredients = it.normalizedIngredients() }
		request.alcoholContent?.let { drink.alcoholContent = it.normalizedPercent() }

		val saved = drinkRepository.save(drink)
		adminAuditService?.record(
			action = "drink.update",
			resourceType = "drink",
			resourceId = saved.id,
			summary = "Updated drink name=${saved.name}",
		)
		logger.info("drink action=update status=success resourceType=drink resourceId={}", saved.id)
		return saved.toResponse(imageMetadataForDrink(id))
	}

	@Transactional
	override fun activateDrink(id: UUID): DrinkResponse {
		val drink = findDrink(id)
		drink.activate()
		val saved = drinkRepository.save(drink)
		adminAuditService?.record(
			action = "drink.activate",
			resourceType = "drink",
			resourceId = saved.id,
			summary = "Activated drink name=${saved.name}",
		)
		logger.info("drink action=activate status=success resourceType=drink resourceId={}", saved.id)
		return saved.toResponse(imageMetadataForDrink(id))
	}

	@Transactional
	override fun deactivateDrink(id: UUID): DrinkResponse {
		val drink = findDrink(id)
		drink.deactivate()
		val saved = drinkRepository.save(drink)
		adminAuditService?.record(
			action = "drink.deactivate",
			resourceType = "drink",
			resourceId = saved.id,
			summary = "Deactivated drink name=${saved.name}",
		)
		logger.info("drink action=deactivate status=success resourceType=drink resourceId={}", saved.id)
		return saved.toResponse(imageMetadataForDrink(id))
	}

	@Transactional
	override fun deleteDrink(id: UUID) {
		val drink = findDrink(id)
		drinkRepository.delete(drink)
		adminAuditService?.record(
			action = "drink.delete",
			resourceType = "drink",
			resourceId = drink.id,
			summary = "Deleted drink name=${drink.name}",
		)
		logger.info("drink action=delete status=success resourceType=drink resourceId={}", drink.id)
	}

	@Transactional
	override fun uploadDrinkImage(id: UUID, image: MultipartFile?): DrinkResponse {
		val drink = findDrink(id)
		val file = image.requireValidImage()
		val existingImages = drinkImageRepository.findAllByDrinkId(id)
		val primary = existingImages.firstOrNull { it.primaryImage }

		val savedPrimary = if (primary != null) {
			primary.applyImage(file)
			drinkImageRepository.save(primary)
		} else {
			drinkImageRepository.save(file.toImageEntity(
				drink = drink,
				primaryImage = true,
				sortOrder = if (existingImages.isEmpty()) 0 else drinkImageRepository.findMaxSortOrder(id) + 1,
			))
		}

		syncLegacyImageFields(drink, savedPrimary)
		val savedDrink = drinkRepository.save(drink)
		adminAuditService?.record(
			action = "drink.upload_image",
			resourceType = "drink",
			resourceId = savedDrink.id,
			summary = "Uploaded primary image for drink name=${savedDrink.name} imageSizeBytes=${savedDrink.imageSizeBytes}",
		)
		logger.info(
			"drink action=upload_image status=success resourceType=drink resourceId={} imageSizeBytes={}",
			savedDrink.id,
			savedDrink.imageSizeBytes,
		)
		return savedDrink.toResponse(imageMetadataForDrink(id))
	}

	@Transactional
	override fun addDrinkImage(id: UUID, image: MultipartFile?): DrinkResponse {
		val drink = findDrink(id)
		val file = image.requireValidImage()
		val existingImages = drinkImageRepository.findAllByDrinkId(id)
		val shouldBePrimary = existingImages.isEmpty()
		val savedImage = drinkImageRepository.save(file.toImageEntity(
			drink = drink,
			primaryImage = shouldBePrimary,
			sortOrder = drinkImageRepository.findMaxSortOrder(id) + 1,
		))

		if (shouldBePrimary) {
			syncLegacyImageFields(drink, savedImage)
			drinkRepository.save(drink)
		}

		adminAuditService?.record(
			action = "drink.add_image",
			resourceType = "drink",
			resourceId = drink.id,
			summary = "Added image for drink name=${drink.name} imageId=${savedImage.id} imageSizeBytes=${savedImage.imageSizeBytes}",
		)
		logger.info(
			"drink action=add_image status=success resourceType=drink resourceId={} imageId={} imageSizeBytes={}",
			drink.id,
			savedImage.id,
			savedImage.imageSizeBytes,
		)
		return drink.toResponse(imageMetadataForDrink(id))
	}

	@Transactional
	override fun deleteDrinkImage(id: UUID, imageId: UUID) {
		findDrink(id)
		val image = drinkImageRepository.findAdminImage(id, imageId).orElseThrow { DrinkImageNotFoundException() }
		val wasPrimary = image.primaryImage

		if (wasPrimary) {
			image.primaryImage = false
			drinkImageRepository.saveAndFlush(image)
		}

		drinkImageRepository.delete(image)
		drinkImageRepository.flush()

		val drink = findDrink(id)
		val remainingImages = drinkImageRepository.findAllByDrinkId(id)
		if (remainingImages.isEmpty()) {
			syncLegacyImageFields(drink, null)
		} else if (wasPrimary) {
			val nextPrimary = remainingImages.first()
			nextPrimary.primaryImage = true
			drinkImageRepository.save(nextPrimary)
			syncLegacyImageFields(drink, nextPrimary)
		}
		drinkRepository.save(drink)

		adminAuditService?.record(
			action = "drink.delete_image",
			resourceType = "drink",
			resourceId = id,
			summary = "Deleted image for drink imageId=$imageId",
		)
		logger.info("drink action=delete_image status=success resourceType=drink resourceId={} imageId={}", id, imageId)
	}

	@Transactional(readOnly = true)
	override fun getActiveDrinkImage(id: UUID): DrinkImageResponse {
		val images = drinkImageRepository.findAllByDrinkId(id)
		val primary = images.firstOrNull { it.primaryImage } ?: images.firstOrNull()
		if (primary != null) {
			val drink = primary.drink
			if (!drink.active || !drink.category.active) throw DrinkNotFoundException()
			return primary.toImageResponse()
		}

		val drink = drinkRepository.findByIdAndActiveTrueAndCategoryActiveTrue(id).orElseThrow { DrinkNotFoundException() }
		val bytes = drink.imageBytes ?: throw DrinkImageNotFoundException()
		return DrinkImageResponse(
			bytes = bytes,
			contentType = drink.imageContentType ?: "application/octet-stream",
			originalName = drink.imageOriginalName,
			sizeBytes = drink.imageSizeBytes ?: bytes.size.toLong(),
		)
	}

	@Transactional(readOnly = true)
	override fun getActiveDrinkImage(id: UUID, imageId: UUID): DrinkImageResponse =
		drinkImageRepository.findCatalogImage(id, imageId)
			.orElseThrow { DrinkImageNotFoundException() }
			.toImageResponse()

	@Transactional(readOnly = true)
	override fun listCatalogDrinks(pageable: Pageable): Page<DrinkResponse> {
		val page = drinkRepository.findCatalogRows(pageable)
		val imagesByDrinkId = imageMetadataByDrinkIds(page.content.map { it.id })
		return page.map { row -> row.toResponse(imagesByDrinkId[row.id].orEmpty()) }
	}

	@Transactional(readOnly = true)
	override fun getCatalogDrink(id: UUID): DrinkResponse {
		val drink = drinkRepository.findByIdAndActiveTrueAndCategoryActiveTrue(id)
			.orElseThrow { DrinkNotFoundException() }
		return drink.toResponse(imageMetadataForDrink(id))
	}

	private fun findDrink(id: UUID): DrinkEntity = drinkRepository.findById(id).orElseThrow { DrinkNotFoundException() }

	private fun DrinkEntity.toDrinkCreatedApplicationEvent(): DrinkCreatedApplicationEvent = DrinkCreatedApplicationEvent(
		payload = DrinkCreatedEvent(
			eventId = UUID.randomUUID(),
			occurredAt = Instant.now(clock),
			drinkId = requireNotNull(id),
			name = name,
			categoryId = requireNotNull(category.id),
			categoryName = category.name,
			price = price,
			active = active,
			volumeMl = volumeMl,
		),
	)

	private fun findUsableCategory(id: UUID): CategoryEntity {
		val category = categoryRepository.findById(id).orElseThrow { CategoryNotFoundException() }
		if (!category.active) {
			throw DrinkCategoryUnavailableException()
		}
		return category
	}

	private fun ensureNameAvailable(categoryId: UUID, name: String, currentDrinkId: UUID? = null) {
		val exists = if (currentDrinkId == null) {
			drinkRepository.existsByCategoryIdAndNameIgnoreCase(categoryId, name)
		} else {
			drinkRepository.existsByCategoryIdAndNameIgnoreCaseAndIdNot(categoryId, name, currentDrinkId)
		}
		if (exists) {
			throw DrinkNameAlreadyExistsException()
		}
	}

	private fun imageMetadataForDrink(drinkId: UUID): List<DrinkImageMetadataResponse> =
		drinkImageRepository.findAllByDrinkId(drinkId).map { it.toMetadataResponse() }

	private fun imageMetadataByDrinkIds(drinkIds: Collection<UUID>): Map<UUID, List<DrinkImageMetadataResponse>> {
		if (drinkIds.isEmpty()) return emptyMap()
		return drinkImageRepository.findAllByDrinkIds(drinkIds)
			.groupBy { requireNotNull(it.drink.id) }
			.mapValues { (_, images) -> images.map { it.toMetadataResponse() } }
	}

	private fun MultipartFile?.requireValidImage(): MultipartFile {
		if (this == null || isEmpty) {
			throw InvalidDrinkImageException("Drink image must not be empty")
		}
		val type = contentType?.trimToNull() ?: "application/octet-stream"
		if (!type.startsWith("image/")) {
			throw InvalidDrinkImageException("Drink image content type must be image/*")
		}
		return this
	}

	private fun MultipartFile.toImageEntity(
		drink: DrinkEntity,
		primaryImage: Boolean,
		sortOrder: Int,
	): DrinkImageEntity = DrinkImageEntity(
		id = UUID.randomUUID(),
		drink = drink,
		imageBytes = bytes,
		imageContentType = contentType?.trimToNull() ?: "application/octet-stream",
		imageOriginalName = originalFilename?.trimToNull(),
		imageSizeBytes = size,
		sortOrder = sortOrder.coerceAtLeast(0),
		primaryImage = primaryImage,
	)

	private fun DrinkImageEntity.applyImage(file: MultipartFile): DrinkImageEntity {
		imageBytes = file.bytes
		imageContentType = file.contentType?.trimToNull() ?: "application/octet-stream"
		imageOriginalName = file.originalFilename?.trimToNull()
		imageSizeBytes = file.size
		return this
	}

	private fun syncLegacyImageFields(drink: DrinkEntity, image: DrinkImageEntity?) {
		drink.imageBytes = image?.imageBytes
		drink.imageContentType = image?.imageContentType
		drink.imageOriginalName = image?.imageOriginalName
		drink.imageSizeBytes = image?.imageSizeBytes
	}

	private fun DrinkImageEntity.toImageResponse(): DrinkImageResponse = DrinkImageResponse(
		bytes = imageBytes,
		contentType = imageContentType,
		originalName = imageOriginalName,
		sizeBytes = imageSizeBytes,
	)

	private fun String.normalizedName(): String = trim().ifBlank { throw InvalidDrinkFieldException("Drink name must not be blank") }

	private fun String.normalizedIngredients(): String = trim().ifBlank { throw InvalidDrinkFieldException("Drink ingredients must not be blank") }

	private fun String.trimToNull(): String? = trim().ifBlank { null }

	private fun BigDecimal.normalizedMoney(): BigDecimal = setScale(2, RoundingMode.HALF_UP)

	private fun BigDecimal.normalizedPercent(): BigDecimal = setScale(2, RoundingMode.HALF_UP)
}
