// backend/src/main/kotlin/dev/nexuscommerce/backend/infrastructure/web/controller/AuthController.kt
package dev.nexuscommerce.backend.infrastructure.web.controller

import dev.nexuscommerce.backend.application.port.incoming.AuthUseCase
import dev.nexuscommerce.backend.infrastructure.web.dto.*
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/auth")
class AuthController(
    private val authUseCase: AuthUseCase
) {

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    fun register(@Valid @RequestBody request: RegisterRequest): AuthResponse {
        val tokens = authUseCase.register(request.email, request.password, request.fullName)
        return AuthResponse.from(tokens)
    }

    @PostMapping("/login")
    fun login(@Valid @RequestBody request: LoginRequest): AuthResponse {
        val tokens = authUseCase.login(request.email, request.password)
        return AuthResponse.from(tokens)
    }

    @PostMapping("/refresh")
    fun refresh(@Valid @RequestBody request: RefreshTokenRequest): AuthResponse {
        val tokens = authUseCase.refresh(request.refreshToken)
        return AuthResponse.from(tokens)
    }
}
