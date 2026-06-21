package com.business_card_manager.backend.infrastructure.database.entity

import com.business_card_manager.backend.domain.model.BusinessCard
import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "business_cards")
class BusinessCardJpaEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @Column(name = "user_id", nullable = false)
    var userId: Long,

    @Column(name = "company_name", nullable = false)
    var companyName: String,

    @Column(name = "person_name", nullable = false)
    var personName: String,

    @Column(name = "phone_number")
    var phoneNumber: String? = null,

    @Column(name = "email")
    var email: String? = null,

    @Column(name = "file_path")
    var filePath: String? = null,

    @Column(name = "created_at", nullable = false, updatable = false)
    var createdAt: LocalDateTime = LocalDateTime.now(),

    @Column(name = "updated_at", nullable = false)
    var updatedAt: LocalDateTime = LocalDateTime.now(),

    @Column(name = "deleted_at")
    var deletedAt: LocalDateTime? = null
) {
    fun toDomain(): BusinessCard {
        return BusinessCard(
            id = id,
            userId = userId,
            companyName = companyName,
            personName = personName,
            phoneNumber = phoneNumber,
            email = email,
            filePath = filePath,
            createdAt = createdAt,
            updatedAt = updatedAt,
            deletedAt = deletedAt
        )
    }

    companion object {
        fun fromDomain(card: BusinessCard): BusinessCardJpaEntity {
            return BusinessCardJpaEntity(
                id = card.id,
                userId = card.userId,
                companyName = card.companyName,
                personName = card.personName,
                phoneNumber = card.phoneNumber,
                email = card.email,
                filePath = card.filePath,
                createdAt = card.createdAt,
                updatedAt = card.updatedAt,
                deletedAt = card.deletedAt
            )
        }
    }
}
