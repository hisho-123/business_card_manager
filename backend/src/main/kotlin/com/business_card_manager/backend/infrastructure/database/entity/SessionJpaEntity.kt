package com.business_card_manager.backend.infrastructure.database.entity

import com.business_card_manager.backend.domain.model.Session
import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "sessions")
class SessionJpaEntity(
    @Id
    var id: String,

    @Column(name = "user_id", nullable = false)
    var userId: Long,

    @Column(name = "expired_at", nullable = false)
    var expiredAt: LocalDateTime,

    @Column(name = "created_at", nullable = false, updatable = false)
    var createdAt: LocalDateTime = LocalDateTime.now()
) {
    fun toDomain(): Session {
        return Session(
            id = id,
            userId = userId,
            expiredAt = expiredAt,
            createdAt = createdAt
        )
    }

    companion object {
        fun fromDomain(session: Session): SessionJpaEntity {
            return SessionJpaEntity(
                id = session.id,
                userId = session.userId,
                expiredAt = session.expiredAt,
                createdAt = session.createdAt
            )
        }
    }
}
