// backend/src/main/kotlin/dev/nexuscommerce/backend/infrastructure/config/JwtSecurityAdapters.kt
package dev.nexuscommerce.backend.infrastructure.config

import dev.nexuscommerce.backend.application.port.outgoing.PasswordHasherPort
import dev.nexuscommerce.backend.application.port.outgoing.TokenProviderPort
import dev.nexuscommerce.backend.domain.model.Role
import dev.nexuscommerce.backend.domain.model.User
import io.jsonwebtoken.Claims
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.springframework.beans.factory.annotation.Value
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.stereotype.Component
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import java.util.Date
import java.util.UUID
import javax.crypto.SecretKey

@Component
class BCryptPasswordHasherAdapter : PasswordHasherPort {
    private val encoder = BCryptPasswordEncoder()
    override fun hash(rawPassword: String): String = encoder.encode(rawPassword)
    override fun matches(rawPassword: String, hashedPassword: String): Boolean = encoder.matches(rawPassword, hashedPassword)
}

@Component
class JwtTokenProviderAdapter(
    @Value("\${app.jwt.secret}") private val secret: String,
    @Value("\${app.jwt.access-token-expiration-ms}") private val accessExpirationMs: Long,
    @Value("\${app.jwt.refresh-token-expiration-ms}") private val refreshExpirationMs: Long
) : TokenProviderPort {

    private val signingKey: SecretKey by lazy {
        Keys.hmacShaKeyFor(secret.toByteArray(StandardCharsets.UTF_8))
    }
    private val secureRandom = SecureRandom()

    override fun generateAccessToken(user: User): String {
        val now = Date()
        val expiry = Date(now.time + accessExpirationMs)
        return Jwts.builder()
            .subject(user.id.toString())
            .claim("email", user.email)
            .claim("role", user.role.name)
            .issuedAt(now)
            .expiration(expiry)
            .signWith(signingKey)
            .compact()
    }

    override fun generateRawRefreshToken(): String {
        val randomBytes = ByteArray(48)
        secureRandom.nextBytes(randomBytes)
        return Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes)
    }

    override fun hashToken(rawToken: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hashBytes = digest.digest(rawToken.toByteArray(StandardCharsets.UTF_8))
        return Base64.getEncoder().encodeToString(hashBytes)
    }

    override fun getRefreshTokenExpirationSeconds(): Long = refreshExpirationMs / 1000

    fun parseAndValidateAccessToken(token: String): AuthenticatedUser? {
        return try {
            val claims: Claims = Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .payload

            AuthenticatedUser(
                userId = UUID.fromString(claims.subject),
                email = claims["email"] as String,
                role = Role.valueOf(claims["role"] as String)
            )
        } catch (ex: Exception) {
            null
        }
    }
}

data class AuthenticatedUser(
    val userId: UUID,
    val email: String,
    val role: Role
)
