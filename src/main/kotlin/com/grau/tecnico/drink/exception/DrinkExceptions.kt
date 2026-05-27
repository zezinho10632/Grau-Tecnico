package com.grau.tecnico.drink.exception

import com.grau.tecnico.common.error.ConflictException
import com.grau.tecnico.common.error.DomainException
import com.grau.tecnico.common.error.NotFoundException
import org.springframework.http.HttpStatus

class DrinkNotFoundException : NotFoundException(
	code = "drink_not_found",
	message = "Drink not found",
)

class DrinkNameAlreadyExistsException : ConflictException(
	code = "drink_name_already_exists",
	message = "Drink name already exists in this category",
)

class InvalidDrinkFieldException(message: String) : DomainException(
	status = HttpStatus.UNPROCESSABLE_ENTITY,
	code = "invalid_drink_field",
	message = message,
)

class InvalidDrinkImageException(message: String) : DomainException(
	status = HttpStatus.UNPROCESSABLE_ENTITY,
	code = "invalid_drink_image",
	message = message,
)

class DrinkImageNotFoundException : NotFoundException(
	code = "drink_image_not_found",
	message = "Drink image not found",
)

class DrinkCategoryUnavailableException : DomainException(
	status = HttpStatus.UNPROCESSABLE_ENTITY,
	code = "drink_category_unavailable",
	message = "Category must exist and be active to manage drinks",
)
