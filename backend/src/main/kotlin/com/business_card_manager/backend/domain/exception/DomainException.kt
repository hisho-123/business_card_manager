package com.business_card_manager.backend.domain.exception

sealed class DomainException(message: String, cause: Throwable? = null) : RuntimeException(message, cause)

class EntityNotFoundException(message: String) : DomainException(message)

class AlreadyExistsException(message: String) : DomainException(message)

class UnauthorizedException(message: String) : DomainException(message)

class InvalidInputException(message: String) : DomainException(message)
