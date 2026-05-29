package com.grau.tecnico.drink.controller

import com.grau.tecnico.drink.dto.DrinkCreateRequest
import com.grau.tecnico.drink.dto.DrinkResponse
import com.grau.tecnico.drink.dto.DrinkUpdateRequest
import com.grau.tecnico.drink.usecase.DrinkManagementUseCase
import com.grau.tecnico.common.pagination.PaginatedResponse
import jakarta.validation.Valid
import java.util.UUID
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestPart
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile

@RestController
@RequestMapping("/api/v1/admin/drinks")
@PreAuthorize("hasAnyRole('ADMIN', 'EDITOR_DE_CATALOGO')")
class DrinkController(
	private val drinkUseCase: DrinkManagementUseCase,
) {

	@GetMapping
	fun listDrinks(@PageableDefault(size = 20) pageable: Pageable): PaginatedResponse<DrinkResponse> =
		PaginatedResponse.from(drinkUseCase.listDrinks(pageable))

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	fun createDrink(@Valid @RequestBody request: DrinkCreateRequest): DrinkResponse = drinkUseCase.createDrink(request)

	@GetMapping("/{id}")
	fun getDrink(@PathVariable id: UUID): DrinkResponse = drinkUseCase.getDrink(id)

	@PatchMapping("/{id}")
	fun updateDrink(
		@PathVariable id: UUID,
		@Valid @RequestBody request: DrinkUpdateRequest,
	): DrinkResponse = drinkUseCase.updateDrink(id, request)

	@PatchMapping("/{id}/activate")
	fun activateDrink(@PathVariable id: UUID): DrinkResponse = drinkUseCase.activateDrink(id)

	@PatchMapping("/{id}/deactivate")
	fun deactivateDrink(@PathVariable id: UUID): DrinkResponse = drinkUseCase.deactivateDrink(id)

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	fun deleteDrink(@PathVariable id: UUID) = drinkUseCase.deleteDrink(id)

	@PutMapping("/{id}/image", consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
	fun uploadDrinkImage(
		@PathVariable id: UUID,
		@RequestPart("image", required = false) image: MultipartFile?,
	): DrinkResponse = drinkUseCase.uploadDrinkImage(id, image)

	@PostMapping("/{id}/images", consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
	@ResponseStatus(HttpStatus.CREATED)
	fun addDrinkImage(
		@PathVariable id: UUID,
		@RequestPart("image", required = false) image: MultipartFile?,
	): DrinkResponse = drinkUseCase.addDrinkImage(id, image)

	@DeleteMapping("/{id}/images/{imageId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	fun deleteDrinkImage(
		@PathVariable id: UUID,
		@PathVariable imageId: UUID,
	) = drinkUseCase.deleteDrinkImage(id, imageId)
}

@RestController
@RequestMapping("/api/v1/catalog/drinks")
class CatalogDrinkImageController(
	private val drinkUseCase: DrinkManagementUseCase,
) {

	@GetMapping
	fun listCatalogDrinks(@PageableDefault(size = 50) pageable: Pageable): PaginatedResponse<DrinkResponse> =
		PaginatedResponse.from(drinkUseCase.listCatalogDrinks(pageable))

	@GetMapping("/{id}")
	fun getCatalogDrink(@PathVariable id: UUID): DrinkResponse = drinkUseCase.getCatalogDrink(id)

	@GetMapping("/{id}/image")
	fun getDrinkImage(@PathVariable id: UUID): ResponseEntity<ByteArray> {
		val image = drinkUseCase.getActiveDrinkImage(id)
		return ResponseEntity.ok()
			.contentType(MediaType.parseMediaType(image.contentType))
			.contentLength(image.sizeBytes)
			.body(image.bytes)
	}

	@GetMapping("/{id}/images/{imageId}")
	fun getDrinkImage(
		@PathVariable id: UUID,
		@PathVariable imageId: UUID,
	): ResponseEntity<ByteArray> {
		val image = drinkUseCase.getActiveDrinkImage(id, imageId)
		return ResponseEntity.ok()
			.contentType(MediaType.parseMediaType(image.contentType))
			.contentLength(image.sizeBytes)
			.body(image.bytes)
	}
}
