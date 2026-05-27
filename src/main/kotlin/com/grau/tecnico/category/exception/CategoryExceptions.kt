package com.grau.tecnico.category.exception

import com.grau.tecnico.common.error.ConflictException
import com.grau.tecnico.common.error.DomainException
import com.grau.tecnico.common.error.NotFoundException
import org.springframework.http.HttpStatus

class CategoryNotFoundException : NotFoundException(
	code = "category_not_found",
	message = "Category not found",
)

class CategoryNameAlreadyExistsException : ConflictException(
	code = "category_name_already_exists",
	message = "Category name already exists",
)

class InvalidCategoryNameException : DomainException(
	status = HttpStatus.UNPROCESSABLE_ENTITY,
	code = "invalid_category_name",
	message = "Category name must not be blank",
)
