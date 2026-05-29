package com.grau.tecnico.drink

import com.grau.tecnico.drink.controller.*
import com.grau.tecnico.drink.dto.*
import com.grau.tecnico.drink.entity.*
import com.grau.tecnico.drink.event.*
import com.grau.tecnico.drink.exception.*
import com.grau.tecnico.drink.gateway.*
import com.grau.tecnico.drink.repository.*
import com.grau.tecnico.drink.service.*
import com.grau.tecnico.drink.usecase.*

import com.grau.tecnico.category.entity.CategoryEntity
import com.grau.tecnico.category.exception.CategoryNotFoundException
import com.grau.tecnico.category.repository.CategoryRepository
import java.math.BigDecimal
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import org.springframework.context.ApplicationEventPublisher
import java.util.Optional
import java.util.UUID
import kotlin.test.assertContentEquals
import kotlin.reflect.full.memberProperties
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.mockito.Mockito.times
import org.mockito.ArgumentCaptor
import org.mockito.Mockito.any
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.mock.web.MockMultipartFile

class DrinkServiceTests {

	private val drinkRepository: DrinkRepository = mock(DrinkRepository::class.java)
	private val categoryRepository: CategoryRepository = mock(CategoryRepository::class.java)
	private val applicationEventPublisher: ApplicationEventPublisher = mock(ApplicationEventPublisher::class.java)
	private val clock: Clock = Clock.fixed(Instant.parse("2026-02-15T10:30:00Z"), ZoneOffset.UTC)
	private val service = DrinkService(drinkRepository, categoryRepository, applicationEventPublisher, clock)

	@Test
	fun `creating a drink validates required fields`() {
		val category = category()
		`when`(categoryRepository.findById(requireNotNull(category.id))).thenReturn(Optional.of(category))
		`when`(drinkRepository.existsByCategoryIdAndNameIgnoreCase(requireNotNull(category.id), "Mojito")).thenReturn(false)
		`when`(drinkRepository.save(any(DrinkEntity::class.java))).thenAnswer { it.arguments[0] }

		val response = service.createDrink(validCreateRequest(categoryId = requireNotNull(category.id)))

		val captor = ArgumentCaptor.forClass(DrinkEntity::class.java)
		verify(drinkRepository).save(captor.capture())
		val saved = captor.value

		assertNotNull(response.id)
		assertEquals("Mojito", saved.name)
		assertEquals(BigDecimal("19.90"), saved.price)
		assertEquals(requireNotNull(category.id), saved.category.id)
		assertEquals(300, saved.volumeMl)
		assertEquals("Rum, hortela e limao", saved.ingredients)
		assertEquals(BigDecimal("12.50"), saved.alcoholContent)

		val eventCaptor = ArgumentCaptor.forClass(DrinkCreatedApplicationEvent::class.java)
		verify(applicationEventPublisher).publishEvent(eventCaptor.capture())
		val event = eventCaptor.value.payload
		assertEquals(requireNotNull(saved.id), event.drinkId)
		assertEquals("Mojito", event.name)
		assertEquals(requireNotNull(category.id), event.categoryId)
		assertEquals("Classicos", event.categoryName)
		assertEquals(BigDecimal("19.90"), event.price)
		assertEquals(Instant.parse("2026-02-15T10:30:00Z"), event.occurredAt)
	}

	@Test
	fun `creating a drink with an unknown category is rejected`() {
		val categoryId = UUID.randomUUID()
		`when`(categoryRepository.findById(categoryId)).thenReturn(Optional.empty())

		assertThrows<CategoryNotFoundException> {
			service.createDrink(validCreateRequest(categoryId = categoryId))
		}
	}

	@Test
	fun `creating a drink with an inactive category is rejected`() {
		val category = category(active = false)
		`when`(categoryRepository.findById(requireNotNull(category.id))).thenReturn(Optional.of(category))

		assertThrows<DrinkCategoryUnavailableException> {
			service.createDrink(validCreateRequest(categoryId = requireNotNull(category.id)))
		}
	}

	@Test
	fun `deactivating a drink sets inactive state without deleting it`() {
		val drinkId = UUID.randomUUID()
		val drink = drink(id = drinkId, active = true)
		`when`(drinkRepository.findById(drinkId)).thenReturn(Optional.of(drink))
		`when`(drinkRepository.save(any(DrinkEntity::class.java))).thenAnswer { it.arguments[0] }

		val response = service.deactivateDrink(drinkId)

		assertFalse(response.active)
		verify(drinkRepository).save(drink)
	}

	@Test
	fun `deleting a drink removes the entity`() {
		val drinkId = UUID.randomUUID()
		val drink = drink(id = drinkId)
		`when`(drinkRepository.findById(drinkId)).thenReturn(Optional.of(drink))

		service.deleteDrink(drinkId)

		verify(drinkRepository).delete(drink)
	}

	@Test
	fun `activating a drink sets active state`() {
		val drinkId = UUID.randomUUID()
		val drink = drink(id = drinkId, active = false)
		`when`(drinkRepository.findById(drinkId)).thenReturn(Optional.of(drink))
		`when`(drinkRepository.save(any(DrinkEntity::class.java))).thenAnswer { it.arguments[0] }

		val response = service.activateDrink(drinkId)

		assertTrue(response.active)
		verify(drinkRepository).save(drink)
	}

	@Test
	fun `updating a drink changes all editable metadata and validates target category`() {
		val drinkId = UUID.randomUUID()
		val oldCategory = category()
		val newCategory = category(name = "Autorais")
		val drink = drink(id = drinkId, category = oldCategory)
		`when`(drinkRepository.findById(drinkId)).thenReturn(Optional.of(drink))
		`when`(categoryRepository.findById(requireNotNull(newCategory.id))).thenReturn(Optional.of(newCategory))
		`when`(
			drinkRepository.existsByCategoryIdAndNameIgnoreCaseAndIdNot(
				requireNotNull(newCategory.id),
				"Negroni",
				drinkId,
			)
		).thenReturn(false)
		`when`(drinkRepository.save(any(DrinkEntity::class.java))).thenAnswer { it.arguments[0] }

		val response = service.updateDrink(
			drinkId,
			DrinkUpdateRequest(
				name = "  Negroni  ",
				description = "  Atualizado  ",
				price = BigDecimal("29.999"),
				categoryId = requireNotNull(newCategory.id),
				active = false,
				volumeMl = 220,
				ingredients = "  Gin, vermute e campari  ",
				alcoholContent = BigDecimal("24.444"),
			)
		)

		assertEquals("Negroni", response.name)
		assertEquals("Atualizado", response.description)
		assertEquals(BigDecimal("30.00"), response.price)
		assertEquals(requireNotNull(newCategory.id), response.category.id)
		assertFalse(response.active)
		assertEquals(220, response.volumeMl)
		assertEquals("Gin, vermute e campari", response.ingredients)
		assertEquals(BigDecimal("24.44"), response.alcoholContent)
		verify(drinkRepository, times(2)).existsByCategoryIdAndNameIgnoreCaseAndIdNot(
			requireNotNull(newCategory.id),
			"Negroni",
			drinkId,
		)
	}

	@Test
	fun `moving a drink to a category with same name already used is rejected`() {
		val drinkId = UUID.randomUUID()
		val newCategory = category(name = "Autorais")
		val drink = drink(id = drinkId)
		`when`(drinkRepository.findById(drinkId)).thenReturn(Optional.of(drink))
		`when`(categoryRepository.findById(requireNotNull(newCategory.id))).thenReturn(Optional.of(newCategory))
		`when`(
			drinkRepository.existsByCategoryIdAndNameIgnoreCaseAndIdNot(
				requireNotNull(newCategory.id),
				"Mojito",
				drinkId,
			)
		).thenReturn(true)

		assertThrows<DrinkNameAlreadyExistsException> {
			service.updateDrink(drinkId, DrinkUpdateRequest(categoryId = requireNotNull(newCategory.id)))
		}
	}

	@Test
	fun `missing drink returns domain not found error`() {
		val drinkId = UUID.randomUUID()
		`when`(drinkRepository.findById(drinkId)).thenReturn(Optional.empty())

		assertThrows<DrinkNotFoundException> {
			service.getDrink(drinkId)
		}
	}

	@Test
	fun `blank drink name and ingredients are rejected by service normalization`() {
		val category = category()
		`when`(categoryRepository.findById(requireNotNull(category.id))).thenReturn(Optional.of(category))

		assertThrows<InvalidDrinkFieldException> {
			service.createDrink(validCreateRequest(requireNotNull(category.id)).copy(name = "   "))
		}
		assertThrows<InvalidDrinkFieldException> {
			service.createDrink(validCreateRequest(requireNotNull(category.id)).copy(ingredients = "   "))
		}
	}

	@Test
	fun `listing drinks maps projection rows without image bytes`() {
		val row = drinkListRow()
		`when`(drinkRepository.findAllRows(Pageable.unpaged())).thenReturn(PageImpl(listOf(row)))

		val response = service.listDrinks(Pageable.unpaged()).content.single()

		assertEquals(row.id, response.id)
		assertEquals(row.categoryId, response.category.id)
		assertEquals(row.imageOriginalName, response.imageOriginalName)
		assertTrue(response::class.memberProperties.none { it.name == "imageBytes" })
	}

	@Test
	fun `catalog listing returns only repository catalog rows`() {
		val row = drinkListRow()
		`when`(drinkRepository.findCatalogRows(Pageable.unpaged())).thenReturn(PageImpl(listOf(row)))

		val response = service.listCatalogDrinks(Pageable.unpaged()).content.single()

		assertEquals(row.id, response.id)
		assertEquals(row.name, response.name)
		assertTrue(response.active)
		assertTrue(response.category.active)
	}

	@Test
	fun `catalog detail rejects unavailable drink`() {
		val drinkId = UUID.randomUUID()
		`when`(drinkRepository.findByIdAndActiveTrueAndCategoryActiveTrue(drinkId)).thenReturn(Optional.empty())

		assertThrows<DrinkNotFoundException> {
			service.getCatalogDrink(drinkId)
		}
	}

	@Test
	fun `controller delegates management endpoints`() {
		val controllerUseCase = mock(DrinkManagementUseCase::class.java)
		val controller = DrinkController(controllerUseCase)
		val drinkId = UUID.randomUUID()
		val categoryId = UUID.randomUUID()
		val response = drinkListRow(id = drinkId, categoryId = categoryId).toResponse()
		val createRequest = validCreateRequest(categoryId)
		val updateRequest = DrinkUpdateRequest(name = "Updated")
		`when`(controllerUseCase.listDrinks(Pageable.unpaged())).thenReturn(PageImpl(listOf(response)))
		`when`(controllerUseCase.createDrink(createRequest)).thenReturn(response)
		`when`(controllerUseCase.getDrink(drinkId)).thenReturn(response)
		`when`(controllerUseCase.updateDrink(drinkId, updateRequest)).thenReturn(response)
		`when`(controllerUseCase.activateDrink(drinkId)).thenReturn(response)
		`when`(controllerUseCase.deactivateDrink(drinkId)).thenReturn(response)

		assertEquals(1, controller.listDrinks(Pageable.unpaged()).items.size)
		assertEquals(response, controller.createDrink(createRequest))
		assertEquals(response, controller.getDrink(drinkId))
		assertEquals(response, controller.updateDrink(drinkId, updateRequest))
		assertEquals(response, controller.activateDrink(drinkId))
		assertEquals(response, controller.deactivateDrink(drinkId))
		controller.deleteDrink(drinkId)
		verify(controllerUseCase).deleteDrink(drinkId)
	}

	@Test
	fun `drink list DTOs do not expose imageBytes`() {
		assertTrue(DrinkResponse::class.memberProperties.none { it.name == "imageBytes" })
		assertTrue(DrinkListRow::class.memberProperties.none { it.name == "imageBytes" })
	}

	@Test
	fun `empty image upload is rejected with validation error`() {
		val drinkId = UUID.randomUUID()
		`when`(drinkRepository.findById(drinkId)).thenReturn(Optional.of(drink(id = drinkId)))

		assertThrows<InvalidDrinkImageException> {
			service.uploadDrinkImage(drinkId, MockMultipartFile("image", "empty.png", "image/png", byteArrayOf()))
		}
	}

	@Test
	fun `missing image upload part is rejected with validation error`() {
		val drinkId = UUID.randomUUID()
		`when`(drinkRepository.findById(drinkId)).thenReturn(Optional.of(drink(id = drinkId)))

		assertThrows<InvalidDrinkImageException> {
			service.uploadDrinkImage(drinkId, null)
		}
	}

	@Test
	fun `image metadata is captured from multipart upload`() {
		val drinkId = UUID.randomUUID()
		val drink = drink(id = drinkId)
		val bytes = byteArrayOf(10, 20, 30)
		`when`(drinkRepository.findById(drinkId)).thenReturn(Optional.of(drink))
		`when`(drinkRepository.save(any(DrinkEntity::class.java))).thenAnswer { it.arguments[0] }

		val response = service.uploadDrinkImage(
			drinkId,
			MockMultipartFile("image", "mojito.png", "image/png", bytes),
		)

		assertContentEquals(bytes, drink.imageBytes)
		assertEquals("image/png", response.imageContentType)
		assertEquals("mojito.png", response.imageOriginalName)
		assertEquals(bytes.size.toLong(), response.imageSizeBytes)
	}

	@Test
	fun `unknown drink image upload is rejected as not found`() {
		val drinkId = UUID.randomUUID()
		`when`(drinkRepository.findById(drinkId)).thenReturn(Optional.empty())

		assertThrows<DrinkNotFoundException> {
			service.uploadDrinkImage(
				drinkId,
				MockMultipartFile("image", "mojito.png", "image/png", byteArrayOf(1)),
			)
		}
	}

	@Test
	fun `image retrieval response includes stored content type`() {
		val drinkId = UUID.randomUUID()
		val drink = drink(id = drinkId).apply {
			imageBytes = byteArrayOf(1, 2, 3)
			imageContentType = "image/jpeg"
			imageOriginalName = "drink.jpg"
			imageSizeBytes = 3
		}
		`when`(drinkRepository.findByIdAndActiveTrueAndCategoryActiveTrue(drinkId)).thenReturn(Optional.of(drink))

		val response = service.getActiveDrinkImage(drinkId)

		assertEquals("image/jpeg", response.contentType)
		assertEquals("drink.jpg", response.originalName)
		assertEquals(3, response.sizeBytes)
		assertContentEquals(byteArrayOf(1, 2, 3), response.bytes)
	}

	@Test
	fun `catalog image controller returns binary response with stored content type`() {
		val controllerUseCase = mock(DrinkManagementUseCase::class.java)
		val controller = CatalogDrinkImageController(controllerUseCase)
		val drinkId = UUID.randomUUID()
		val bytes = byteArrayOf(7, 8, 9)
		`when`(controllerUseCase.getActiveDrinkImage(drinkId)).thenReturn(
			DrinkImageResponse(
				bytes = bytes,
				contentType = "image/png",
				originalName = "drink.png",
				sizeBytes = bytes.size.toLong(),
			)
		)

		val response = controller.getDrinkImage(drinkId)

		assertEquals("image/png", response.headers.contentType?.toString())
		assertContentEquals(bytes, response.body)
	}

	@Test
	fun `catalog controller delegates public list and detail`() {
		val controllerUseCase = mock(DrinkManagementUseCase::class.java)
		val controller = CatalogDrinkImageController(controllerUseCase)
		val drinkId = UUID.randomUUID()
		val response = drinkListRow(id = drinkId).toResponse()
		`when`(controllerUseCase.listCatalogDrinks(Pageable.unpaged())).thenReturn(PageImpl(listOf(response)))
		`when`(controllerUseCase.getCatalogDrink(drinkId)).thenReturn(response)

		assertEquals(1, controller.listCatalogDrinks(Pageable.unpaged()).items.size)
		assertEquals(response, controller.getCatalogDrink(drinkId))
	}

	private fun validCreateRequest(categoryId: UUID): DrinkCreateRequest = DrinkCreateRequest(
		name = "  Mojito  ",
		description = "  Drink refrescante  ",
		price = BigDecimal("19.90"),
		categoryId = categoryId,
		volumeMl = 300,
		ingredients = "  Rum, hortela e limao  ",
		alcoholContent = BigDecimal("12.50"),
	)

	private fun category(
		id: UUID = UUID.randomUUID(),
		name: String = "Classicos",
		active: Boolean = true,
	): CategoryEntity = CategoryEntity(
		id = id,
		name = name,
		description = "Categoria de teste",
		active = active,
	)

	private fun drink(
		id: UUID = UUID.randomUUID(),
		category: CategoryEntity = category(),
		active: Boolean = true,
	): DrinkEntity = DrinkEntity(
		id = id,
		name = "Mojito",
		description = "Drink refrescante",
		price = BigDecimal("19.90"),
		category = category,
		active = active,
		volumeMl = 300,
		ingredients = "Rum, hortela e limao",
		alcoholContent = BigDecimal("12.50"),
	)

	private fun drinkListRow(
		id: UUID = UUID.randomUUID(),
		categoryId: UUID = UUID.randomUUID(),
	): DrinkListRow = DrinkListRow(
		id = id,
		name = "Mojito",
		description = "Drink refrescante",
		price = BigDecimal("19.90"),
		categoryId = categoryId,
		categoryName = "Classicos",
		categoryActive = true,
		active = true,
		volumeMl = 300,
		ingredients = "Rum, hortela e limao",
		alcoholContent = BigDecimal("12.50"),
		imageContentType = "image/png",
		imageOriginalName = "mojito.png",
		imageSizeBytes = 4,
		createdAt = null,
		updatedAt = null,
	)
}
