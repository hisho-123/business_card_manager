package com.business_card_manager.backend.infrastructure.security

import com.business_card_manager.backend.domain.service.TokenClaims
import com.business_card_manager.backend.domain.service.TokenService
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import java.util.Base64
import java.util.Date

@Component
class JwtTokenService(
    @Value("\${app.jwt.secret}") private val jwtSecret: String,
    @Value("\${app.jwt.expiration-ms}") private val jwtExpirationMs: Long
) : TokenService {

    private val key by lazy {
        val decodedKey = Base64.getDecoder().decode(jwtSecret)
        Keys.hmacShaKeyFor(decodedKey)
    }

    override fun generateToken(userId: Long, sessionId: String): String {
        val now = Date()
        val expiryDate = Date(now.time + jwtExpirationMs)

        return Jwts.builder()
            .subject(userId.toString())
            .claim("sessionId", sessionId)
            .issuedAt(now)
            .expiration(expiryDate)
            .signWith(key)
            .compact()
    }

    override fun parseToken(token: String): TokenClaims? {
        return try {
            val claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .payload

            val userId = claims.subject.toLong()
            val sessionId = claims.get("sessionId", String::class.java)
                ?: return null

            TokenClaims(userId, sessionId)
        } catch (e: Exception) {
            null
        }
    }
}
