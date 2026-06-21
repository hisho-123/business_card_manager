package com.business_card_manager.backend.infrastructure.database

import com.business_card_manager.backend.domain.model.BusinessCard
import com.business_card_manager.backend.domain.model.PageResult
import com.business_card_manager.backend.domain.repository.BusinessCardRepository
import com.business_card_manager.backend.infrastructure.database.entity.BusinessCardJpaEntity
import com.business_card_manager.backend.infrastructure.database.repository.BusinessCardJpaRepository
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Component

@Component
class BusinessCardRepositoryImpl(
    private val businessCardJpaRepository: BusinessCardJpaRepository
) : BusinessCardRepository {

    override fun save(businessCard: BusinessCard): BusinessCard {
        val entity = BusinessCardJpaEntity.fromDomain(businessCard)
        return businessCardJpaRepository.save(entity).toDomain()
    }

    override fun findById(id: Long): BusinessCard? {
        return businessCardJpaRepository.findById(id).orElse(null)?.toDomain()
    }

    override fun delete(id: Long) {
        // 論理削除はUsecase層で行うため、ここでは物理削除の実装
        businessCardJpaRepository.deleteById(id)
    }

    override fun findAll(
        userId: Long,
        keyword: String?,
        sortBy: String?,
        sortOrder: String?,
        page: Int,
        size: Int
    ): PageResult<BusinessCard> {
        // ソート方向の決定
        val direction = if (sortOrder?.lowercase() == "desc") {
            Sort.Direction.DESC
        } else {
            Sort.Direction.ASC
        }

        // ソートプロパティの決定
        val sortProperty = when (sortBy) {
            "companyName" -> "companyName"
            "personName" -> "personName"
            "phoneNumber" -> "phoneNumber"
            "email" -> "email"
            else -> "id" // デフォルトはID
        }

        // JPA ページングリクエストの作成 (Spring Data JPAは0始まりのため、page - 1)
        val jpaPage = page - 1
        val pageable = PageRequest.of(jpaPage.coerceAtLeast(0), size, Sort.by(direction, sortProperty))

        val resultPage = businessCardJpaRepository.findAllActive(userId, keyword, pageable)

        return PageResult(
            page = page,
            totalPages = resultPage.totalPages,
            size = size,
            total = resultPage.totalElements,
            items = resultPage.content.map { it.toDomain() }
        )
    }
}
