package com.business_card_manager.backend.domain.model

import java.time.LocalDateTime

data class EmailVerificationToken(
    val token: String,
    val email: String,
    val expiredAt: LocalDateTime,
    val createdAt: LocalDateTime = LocalDateTime.now()
) {
    val isExpired: Boolean
        get() = LocalDateTime.now().isAfter(expiredAt)
}
