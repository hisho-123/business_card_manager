package com.business_card_manager.backend.infrastructure.security

data class AuthenticatedUser(
    val id: Long,
    val email: String
)
