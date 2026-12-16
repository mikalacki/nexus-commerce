// backend/src/main/kotlin/dev/nexuscommerce/backend/application/port/outgoing/AuthPorts.kt
package dev.nexuscommerce.backend.application.port.outgoing

import dev.nexuscommerce.backend.domain.model.RefreshToken
import dev.nexuscommerce.backend.domain.model.User
import java.util.UUID

interface UserRepositoryPort {
    fun existsByEmail(email: String): Boolean
    fun findByEmail(email: String): User?
    fun findById(id: UUID): User?
    fun save(user: User): User
}

interface RefreshTokenRepositoryPort {
    fun save(refreshToken: RefreshToken): RefreshToken
    fun findByTokenHash(tokenHash: String): RefreshToken?
    fun revokeAllForUser(userId: UUID)
}

interface PasswordHasherPort {
    fun hash(rawPassword: String): String
    fun matches(rawPassword: String, hashedPassword: String): Boolean
}

interface TokenProviderPort {
    fun generateAccessToken(user: User): String
    fun generateRawRefreshToken(): String
    fun hashToken(rawToken: String): String
    fun getRefreshTokenExpirationSeconds(): Long
}
