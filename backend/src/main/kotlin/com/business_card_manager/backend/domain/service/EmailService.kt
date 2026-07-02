package com.business_card_manager.backend.domain.service

interface EmailService {
    fun sendRegistrationEmail(toEmail: String, verificationLink: String)
}
