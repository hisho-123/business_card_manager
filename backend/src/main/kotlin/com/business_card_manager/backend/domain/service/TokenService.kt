package com.business_card_manager.backend.domain.service

data class TokenClaims(
    val userId: Long,
    val sessionId: String
)

interface TokenService {
    fun generateToken(userId: Long, sessionId: String): String
    fun parseToken(token: String): TokenClaims?
}
