package com.grau.tecnico.drink.service

import com.grau.tecnico.drink.dto.DrinkCreateRequest
import com.grau.tecnico.drink.dto.DrinkImageResponse
import com.grau.tecnico.drink.dto.DrinkResponse
import com.grau.tecnico.drink.dto.DrinkUpdateRequest
import com.grau.tecnico.drink.dto.toResponse
import com.grau.tecnico.drink.entity.DrinkEntity
import com.grau.tecnico.drink.event.DrinkCreatedApplicationEvent
import com.grau.tecnico.drink.event.DrinkCreatedEvent
import com.grau.tecnico.drink.exception.DrinkCategoryUnavailableException
import com.grau.tecnico.drink.exception.DrinkImageNotFoundException
import com.grau.tecnico.drink.exception.DrinkNameAlreadyExistsException
import com.grau.tecnico.drink.exception.DrinkNotFoundException
import com.grau.tecnico.drink.exception.InvalidDrinkFieldException
import com.grau.tecnico.drink.exception.InvalidDrinkImageException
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
	private val categoryRepository: CategoryRepository,
	private val applicationEventPublisher: ApplicationEventPublisher,
	private val clock: Clock,
) : DrinkManagementUseCase {

	private val logger = LoggerFactory.getLogger(DrinkService::class.java)

	@Transactional(readOnly = true)
	override fun listDrinks(pageable: Pageable): Page<DrinkResponse> = drinkRepository.findAllRows(pageable).map { it.toResponse() }

	@Transactional(readOnly = true)
	override fun getDrink(id: UUID): DrinkResponse = findDrink(id).toResponse()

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
		logger.info("drink action=update status=success resourceType=drink resourceId={}", saved.id)
		return saved.toResponse()
	}

	@Transactional
	override fun activateDrink(id: UUID): DrinkResponse {
		val drink = findDrink(id)
		drink.activate()
		val saved = drinkRepository.save(drink)
		logger.info("drink action=activate status=success resourceType=drink resourceId={}", saved.id)
		return saved.toResponse()
	}

	@Transactional
	override fun deactivateDrink(id: UUID): DrinkResponse {
		val drink = findDrink(id)
		drink.deactivate()
		val saved = drinkRepository.save(drink)
		logger.info("drink action=deactivate status=success resourceType=drink resourceId={}", saved.id)
		return saved.toResponse()
	}

	@Transactional
	override fun uploadDrinkImage(id: UUID, image: MultipartFile?): DrinkResponse {
		val drink = findDrink(id)
		if (image == null || image.isEmpty) {
			throw InvalidDrinkImageException("Drink image must not be empty")
		}

		drink.imageBytes = image.bytes
		drink.imageContentType = image.contentType?.ifBlank { null } ?: "application/octet-stream"
		drink.imageOriginalName = image.originalFilename?.trimToNull()
		drink.imageSizeBytes = image.size

		val saved = drinkRepository.save(drink)
		logger.info(
			"drink action=upload_image status=success resourceType=drink resourceId={} imageSizeBytes={}",
			saved.id,
			saved.imageSizeBytes,
		)
		return saved.toResponse()
	}

	@Transactional(readOnly = true)
	override fun getActiveDrinkImage(id: UUID): DrinkImageResponse {
		val drink = drinkRepository.findByIdAndActiveTrueAndCategoryActiveTrue(id).orElseThrow { DrinkNotFoundException() }
		val bytes = drink.imageBytes ?: throw DrinkImageNotFoundException()
		return DrinkImageResponse(
			bytes = bytes,
			contentType = drink.imageContentType ?: "application/octet-stream",
			originalName = drink.imageOriginalName,
			sizeBytes = drink.imageSizeBytes ?: bytes.size.toLong(),
		)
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

	private fun String.normalizedName(): String = trim().ifBlank { throw InvalidDrinkFieldException("Drink name must not be blank") }

	private fun String.normalizedIngredients(): String = trim().ifBlank { throw InvalidDrinkFieldException("Drink ingredients must not be blank") }

	private fun String.trimToNull(): String? = trim().ifBlank { null }

	private fun BigDecimal.normalizedMoney(): BigDecimal = setScale(2, RoundingMode.HALF_UP)

	private fun BigDecimal.normalizedPercent(): BigDecimal = setScale(2, RoundingMode.HALF_UP)
}
