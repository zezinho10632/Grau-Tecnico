package com.grau.tecnico.drink.usecase

import com.grau.tecnico.drink.dto.DrinkCreateRequest
import com.grau.tecnico.drink.dto.DrinkImageResponse
import com.grau.tecnico.drink.dto.DrinkResponse
import com.grau.tecnico.drink.dto.DrinkUpdateRequest
import java.util.UUID
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.web.multipart.MultipartFile

interface ListDrinksUseCase {
	fun listDrinks(pageable: Pageable): Page<DrinkResponse>
}

interface GetDrinkUseCase {
	fun getDrink(id: UUID): DrinkResponse
}

interface CreateDrinkUseCase {
	fun createDrink(request: DrinkCreateRequest): DrinkResponse
}

interface UpdateDrinkUseCase {
	fun updateDrink(id: UUID, request: DrinkUpdateRequest): DrinkResponse
}

interface ActivateDrinkUseCase {
	fun activateDrink(id: UUID): DrinkResponse
}

interface DeactivateDrinkUseCase {
	fun deactivateDrink(id: UUID): DrinkResponse
}

interface UploadDrinkImageUseCase {
	fun uploadDrinkImage(id: UUID, image: MultipartFile?): DrinkResponse
}

interface GetActiveDrinkImageUseCase {
	fun getActiveDrinkImage(id: UUID): DrinkImageResponse
}

interface DrinkManagementUseCase :
	ListDrinksUseCase,
	GetDrinkUseCase,
	CreateDrinkUseCase,
	UpdateDrinkUseCase,
	ActivateDrinkUseCase,
	DeactivateDrinkUseCase,
	UploadDrinkImageUseCase,
	GetActiveDrinkImageUseCase
