package com.business_card_manager.backend.domain.model

import java.time.LocalDateTime

data class User(
    val id: Long? = null,
    val email: String,
    val passwordHash: String,
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val updatedAt: LocalDateTime = LocalDateTime.now(),
    val deletedAt: LocalDateTime? = null
) {
    val isDeleted: Boolean
        get() = deletedAt != null
}
