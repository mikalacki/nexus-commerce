// backend/src/main/kotlin/dev/nexuscommerce/backend/application/port/incoming/AuthUseCase.kt
package dev.nexuscommerce.backend.application.port.incoming

import dev.nexuscommerce.backend.domain.model.User

data class AuthTokens(
    val accessToken: String,
    val refreshToken: String,
    val user: User
)

interface AuthUseCase {
    fun register(email: String, rawPassword: String, fullName: String): AuthTokens
    fun login(email: String, rawPassword: String): AuthTokens
    fun refresh(rawRefreshToken: String): AuthTokens
}
