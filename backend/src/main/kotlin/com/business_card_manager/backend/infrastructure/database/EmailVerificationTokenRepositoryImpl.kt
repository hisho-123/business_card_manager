package com.business_card_manager.backend.infrastructure.database

import com.business_card_manager.backend.domain.model.EmailVerificationToken
import com.business_card_manager.backend.domain.repository.EmailVerificationTokenRepository
import com.business_card_manager.backend.infrastructure.database.entity.EmailVerificationTokenJpaEntity
import com.business_card_manager.backend.infrastructure.database.repository.EmailVerificationTokenJpaRepository
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

@Component
class EmailVerificationTokenRepositoryImpl(
    private val emailVerificationTokenJpaRepository: EmailVerificationTokenJpaRepository
) : EmailVerificationTokenRepository {

    override fun save(token: EmailVerificationToken): EmailVerificationToken {
        val entity = EmailVerificationTokenJpaEntity.fromDomain(token)
        return emailVerificationTokenJpaRepository.save(entity).toDomain()
    }

    override fun findByToken(token: String): EmailVerificationToken? {
        return emailVerificationTokenJpaRepository.findById(token).orElse(null)?.toDomain()
    }

    @Transactional
    override fun deleteByEmail(email: String) {
        emailVerificationTokenJpaRepository.deleteByEmail(email)
    }
}
