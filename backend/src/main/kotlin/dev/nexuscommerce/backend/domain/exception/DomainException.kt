package dev.nexuscommerce.backend.domain.exception

sealed class DomainException(message: String) : RuntimeException(message)

class ResourceNotFoundException(resource: String, identifier: Any) :
    DomainException("$resource not found with identifier: $identifier")

class OutOfStockException(productName: String, requested: Int, available: Int) :
    DomainException("Insufficient stock for '$productName': requested $requested, available $available")

class DuplicateIdempotencyKeyException(key: String) :
    DomainException("Order with Idempotency-Key '$key' is already being processed")

class UnauthorizedActionException(message: String) : DomainException(message)
// Dodaj u backend/src/main/kotlin/dev/nexuscommerce/backend/domain/exception/DomainException.kt
class InvalidCredentialsException(message: String = "Invalid email or password") : DomainException(message)
class InvalidTokenException(message: String = "Invalid or expired token") : DomainException(message)
class DuplicateEmailException(email: String) :
    DomainException("Email '$email' is already registered")
// Dodaj u DomainException.kt
class DuplicateResourceException(resource: String, identifier: String) :
    DomainException("$resource already exists with identifier: $identifier")
