package com.business_card_manager.backend.domain.repository

import com.business_card_manager.backend.domain.model.BusinessCard
import com.business_card_manager.backend.domain.model.PageResult

interface BusinessCardRepository {
    fun save(businessCard: BusinessCard): BusinessCard
    fun findById(id: Long): BusinessCard?
    fun delete(id: Long)
    fun findAll(
        userId: Long,
        keyword: String?,
        sortBy: String?,
        sortOrder: String?,
        page: Int,
        size: Int
    ): PageResult<BusinessCard>
}
