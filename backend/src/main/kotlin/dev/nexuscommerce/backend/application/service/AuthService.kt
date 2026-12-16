package dev.nexuscommerce.backend.application.service

import dev.nexuscommerce.backend.application.port.incoming.AuthTokens
import dev.nexuscommerce.backend.application.port.incoming.AuthUseCase
import dev.nexuscommerce.backend.application.port.outgoing.*
import dev.nexuscommerce.backend.domain.exception.DuplicateEmailException
import dev.nexuscommerce.backend.domain.exception.InvalidCredentialsException
import dev.nexuscommerce.backend.domain.exception.InvalidTokenException
import dev.nexuscommerce.backend.domain.model.RefreshToken
import dev.nexuscommerce.backend.domain.model.Role
import dev.nexuscommerce.backend.domain.model.User
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant

@Service
class AuthService(
    private val userRepository: UserRepositoryPort,
    private val refreshTokenRepository: RefreshTokenRepositoryPort,
    private val passwordHasher: PasswordHasherPort,
    private val tokenProvider: TokenProviderPort
) : AuthUseCase {

    @Transactional
    override fun register(email: String, rawPassword: String, fullName: String): AuthTokens {
        val normalizedEmail = email.trim().lowercase()
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw DuplicateEmailException(normalizedEmail)
        }

        val newUser = User(
            email = normalizedEmail,
            passwordHash = passwordHasher.hash(rawPassword),
            fullName = fullName.trim(),
            role = Role.CUSTOMER
        )
        val savedUser = userRepository.save(newUser)
        return issueTokenPair(savedUser)
    }

    @Transactional
    override fun login(email: String, rawPassword: String): AuthTokens {
        val normalizedEmail = email.trim().lowercase()
        val user = userRepository.findByEmail(normalizedEmail)
            ?: throw InvalidCredentialsException()

        if (!passwordHasher.matches(rawPassword, user.passwordHash)) {
            throw InvalidCredentialsException()
        }

        return issueTokenPair(user)
    }

    @Transactional
    override fun refresh(rawRefreshToken: String): AuthTokens {
        val tokenHash = tokenProvider.hashToken(rawRefreshToken)
        val storedToken = refreshTokenRepository.findByTokenHash(tokenHash)
            ?: throw InvalidTokenException("Refresh token not found")

        if (storedToken.revoked) {
            // Detektovana ponovna upotreba poništenog tokena -> obori sve sesije korisnika
            refreshTokenRepository.revokeAllForUser(storedToken.userId)
            throw InvalidTokenException("Refresh token was already revoked. All sessions terminated.")
        }

        if (storedToken.expiresAt.isBefore(Instant.now())) {
            throw InvalidTokenException("Refresh token has expired")
        }

        // Poništi stari token (Rotacija)
        refreshTokenRepository.save(storedToken.copy(revoked = true))

        val user = userRepository.findById(storedToken.userId)
            ?: throw InvalidTokenException("User associated with token not found")

        return issueTokenPair(user)
    }

    private fun issueTokenPair(user: User): AuthTokens {
        val accessToken = tokenProvider.generateAccessToken(user)
        val rawRefresh = tokenProvider.generateRawRefreshToken()
        val refreshHash = tokenProvider.hashToken(rawRefresh)

        val refreshTokenEntity = RefreshToken(
            userId = user.id,
            tokenHash = refreshHash,
            expiresAt = Instant.now().plusSeconds(tokenProvider.getRefreshTokenExpirationSeconds())
        )
        refreshTokenRepository.save(refreshTokenEntity)

        return AuthTokens(
            accessToken = accessToken,
            refreshToken = rawRefresh,
            user = user
        )
    }
}
