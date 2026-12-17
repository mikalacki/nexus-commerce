package dev.nexuscommerce.backend.infrastructure.web.advice

import dev.nexuscommerce.backend.domain.exception.DomainException
import dev.nexuscommerce.backend.domain.exception.InvalidCredentialsException
import dev.nexuscommerce.backend.domain.exception.InvalidTokenException
import dev.nexuscommerce.backend.domain.exception.OutOfStockException
import dev.nexuscommerce.backend.domain.exception.ResourceNotFoundException
import dev.nexuscommerce.backend.domain.exception.UnauthorizedActionException
import org.springframework.dao.OptimisticLockingFailureException
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.http.ResponseEntity
import org.springframework.orm.ObjectOptimisticLockingFailureException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException::class)
    fun handleNotFound(ex: ResourceNotFoundException): ProblemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.message ?: "Resource not found").apply {
            title = "Resource Not Found"
        }

    @ExceptionHandler(OutOfStockException::class)
    fun handleOutOfStock(ex: OutOfStockException): ProblemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.message ?: "Out of stock").apply {
            title = "Insufficient Stock"
        }

    @ExceptionHandler(OptimisticLockingFailureException::class)
    fun handleOptimisticLock(ex: OptimisticLockingFailureException): ProblemDetail =
        ProblemDetail.forStatusAndDetail(
            HttpStatus.CONFLICT,
            "Product stock was updated by another concurrent transaction. Please retry."
        ).apply {
            title = "Concurrent Modification Conflict"
        }

    @ExceptionHandler(UnauthorizedActionException::class)
    fun handleUnauthorized(ex: UnauthorizedActionException): ProblemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, ex.message ?: "Access denied").apply {
            title = "Forbidden"
        }

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidation(ex: MethodArgumentNotValidException): ProblemDetail {
        val errors = ex.bindingResult.fieldErrors.associate { it.field to (it.defaultMessage ?: "Invalid value") }
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Request validation failed").apply {
            title = "Validation Error"
            setProperty("errors", errors)
        }
    }

    @ExceptionHandler(DomainException::class)
    fun handleGenericDomain(ex: DomainException): ProblemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.message ?: "Domain rule violation").apply {
            title = "Bad Request"
        }

    @ExceptionHandler(InvalidCredentialsException::class, InvalidTokenException::class)
    fun handleAuthExceptions(ex: DomainException): ProblemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, ex.message ?: "Authentication failed").apply {
            title = "Unauthorized"
        }

    @ExceptionHandler(ObjectOptimisticLockingFailureException::class)
    fun handleOptimisticLock(
        ex: ObjectOptimisticLockingFailureException
    ): ResponseEntity<ProblemDetail> {
        val problem = ProblemDetail.forStatusAndDetail(
            HttpStatus.CONFLICT,
            "The item stock was updated by another transaction. Please retry."
        )
        return ResponseEntity.status(HttpStatus.CONFLICT).body(problem)
    }



}
