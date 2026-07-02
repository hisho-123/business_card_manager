package com.business_card_manager.backend.infrastructure.database.repository

import com.business_card_manager.backend.infrastructure.database.entity.EmailVerificationTokenJpaEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface EmailVerificationTokenJpaRepository : JpaRepository<EmailVerificationTokenJpaEntity, String> {
    fun findByEmail(email: String): EmailVerificationTokenJpaEntity?
    fun deleteByEmail(email: String)
}
