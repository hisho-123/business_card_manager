package com.business_card_manager.backend.usecase

import com.business_card_manager.backend.domain.model.User

interface AuthUsecase {
    fun sendRegistrationEmail(email: String)
    fun completeRegistration(token: String, password: String): User
    fun login(email: String, password: String): String
    fun validateSession(token: String): User
    fun logout(token: String)
}
