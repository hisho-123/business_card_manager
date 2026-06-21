package com.business_card_manager.backend.infrastructure.security

import com.business_card_manager.backend.domain.service.PasswordHasher
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.stereotype.Component

@Component
class SpringSecurityPasswordHasher : PasswordHasher {
    private val encoder = BCryptPasswordEncoder()

    override fun hash(password: String): String {
        return encoder.encode(password) ?: ""
    }

    override fun matches(password: String, hash: String): Boolean {
        return encoder.matches(password, hash)
    }
}
