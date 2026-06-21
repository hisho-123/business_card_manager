package com.business_card_manager.backend.infrastructure.database

import com.business_card_manager.backend.domain.model.Session
import com.business_card_manager.backend.domain.repository.SessionRepository
import com.business_card_manager.backend.infrastructure.database.entity.SessionJpaEntity
import com.business_card_manager.backend.infrastructure.database.repository.SessionJpaRepository
import org.springframework.stereotype.Component

@Component
class SessionRepositoryImpl(
    private val sessionJpaRepository: SessionJpaRepository
) : SessionRepository {

    override fun save(session: Session): Session {
        val entity = SessionJpaEntity.fromDomain(session)
        return sessionJpaRepository.save(entity).toDomain()
    }

    override fun findById(id: String): Session? {
        return sessionJpaRepository.findById(id).orElse(null)?.toDomain()
    }

    override fun deleteById(id: String) {
        sessionJpaRepository.deleteById(id)
    }

    override fun deleteByUserId(userId: Long) {
        sessionJpaRepository.deleteByUserId(userId)
    }
}
