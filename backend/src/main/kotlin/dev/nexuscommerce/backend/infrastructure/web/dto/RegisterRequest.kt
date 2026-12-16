// backend/src/main/kotlin/dev/nexuscommerce/backend/infrastructure/web/dto/AuthDtos.kt
package dev.nexuscommerce.backend.infrastructure.web.dto

import dev.nexuscommerce.backend.application.port.incoming.AuthTokens
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.util.UUID

data class RegisterRequest(
    @field:Email(message = "Must be a valid email address")
    @field:NotBlank
    val email: String,

    @field:NotBlank
    @field:Size(min = 8, max = 100, message = "Password must be between 8 and 100 characters")
    val password: String,

    @field:NotBlank
    @field:Size(min = 2, max = 150)
    val fullName: String
)

data class LoginRequest(
    @field:Email
    @field:NotBlank
    val email: String,

    @field:NotBlank
    val password: String
)

data class RefreshTokenRequest(
    @field:NotBlank
    val refreshToken: String
)

data class UserProfileResponse(
    val id: UUID,
    val email: String,
    val fullName: String,
    val role: String
)

data class AuthResponse(
    val accessToken: String,
    val refreshToken: String,
    val tokenType: String = "Bearer",
    val user: UserProfileResponse
) {
    companion object {
        fun from(tokens: AuthTokens) = AuthResponse(
            accessToken = tokens.accessToken,
            refreshToken = tokens.refreshToken,
            user = UserProfileResponse(
                id = tokens.user.id,
                email = tokens.user.email,
                fullName = tokens.user.fullName,
                role = tokens.user.role.name
            )
        )
    }
}
