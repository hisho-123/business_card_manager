package com.business_card_manager.backend.domain.repository

import com.business_card_manager.backend.domain.model.EmailVerificationToken

interface EmailVerificationTokenRepository {
    fun save(token: EmailVerificationToken): EmailVerificationToken
    fun findByToken(token: String): EmailVerificationToken?
    fun deleteByEmail(email: String)
}
