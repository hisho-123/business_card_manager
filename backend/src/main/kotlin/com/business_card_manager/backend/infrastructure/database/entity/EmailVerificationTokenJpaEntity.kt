package com.business_card_manager.backend.infrastructure.database.entity

import com.business_card_manager.backend.domain.model.EmailVerificationToken
import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "email_verification_tokens")
class EmailVerificationTokenJpaEntity(
    @Id
    var token: String,

    @Column(nullable = false, unique = true)
    var email: String,

    @Column(name = "expired_at", nullable = false)
    var expiredAt: LocalDateTime,

    @Column(name = "created_at", nullable = false, updatable = false)
    var createdAt: LocalDateTime = LocalDateTime.now()
) {
    fun toDomain(): EmailVerificationToken {
        return EmailVerificationToken(
            token = token,
            email = email,
            expiredAt = expiredAt,
            createdAt = createdAt
        )
    }

    companion object {
        fun fromDomain(emailVerificationToken: EmailVerificationToken): EmailVerificationTokenJpaEntity {
            return EmailVerificationTokenJpaEntity(
                token = emailVerificationToken.token,
                email = emailVerificationToken.email,
                expiredAt = emailVerificationToken.expiredAt,
                createdAt = emailVerificationToken.createdAt
            )
        }
    }
}
