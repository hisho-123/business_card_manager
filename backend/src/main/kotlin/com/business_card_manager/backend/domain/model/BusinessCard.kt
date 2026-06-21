package com.business_card_manager.backend.domain.model

import java.time.LocalDateTime

data class BusinessCard(
    val id: Long? = null,
    val userId: Long,
    val companyName: String,
    val personName: String,
    val phoneNumber: String? = null,
    val email: String? = null,
    val filePath: String? = null,
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val updatedAt: LocalDateTime = LocalDateTime.now(),
    val deletedAt: LocalDateTime? = null
) {
    val isDeleted: Boolean
        get() = deletedAt != null
}
