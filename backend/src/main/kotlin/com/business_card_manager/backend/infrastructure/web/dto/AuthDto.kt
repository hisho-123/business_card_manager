package com.business_card_manager.backend.infrastructure.web.dto

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.Size

data class RegisterRequest(
    @field:Email(message = "Invalid email format")
    @field:Size(min = 3, max = 100, message = "Email length must be between 3 and 100")
    val email: String
)

data class RegisterPasswordRequest(
    val token: String,

    @field:Size(min = 8, max = 100, message = "Password length must be between 8 and 100")
    val password: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class LoginResponse(
    val token: String
)
