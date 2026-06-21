package com.business_card_manager.backend.infrastructure.database.repository

import com.business_card_manager.backend.infrastructure.database.entity.SessionJpaEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface SessionJpaRepository : JpaRepository<SessionJpaEntity, String> {
    fun deleteByUserId(userId: Long)
}
